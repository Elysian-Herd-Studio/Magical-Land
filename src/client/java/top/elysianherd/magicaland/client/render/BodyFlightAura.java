package top.elysianherd.magicaland.client.render;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import java.io.IOException;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import top.elysianherd.magicaland.client.ClientEvents;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.ShaderInstance;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

/** 整帧共用剪影；光晕只向独立目标写深度，不改身体深度。 */
public final class BodyFlightAura {
    static final int MAX_CAPTURES = 24, MAX_VERTICES = 65536, MAX_EDGE = 1024;
    private static final List<Capture> PENDING = new ArrayList<>();
    private static final ByteBufferBuilder BUFFER = new ByteBufferBuilder(65536);
    private static ShaderInstance maskShader, softenShader, compositeShader;
    private static RenderTarget mask, scene, glow;
    private static boolean initialized, accepting, disabled;
    private static int vertices;

    private BodyFlightAura() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        ClientEvents.onDisconnect(client -> release());
        ClientEvents.onStopping(client -> release());
    }

    static void registerShaders(RegisterShadersEvent event) throws IOException {
        release();
        disabled = false;
        var resources = event.getResourceProvider();
        event.registerShader(new ShaderInstance(resources, id("body_aura_mask"), DefaultVertexFormat.POSITION_TEX_COLOR),
                shader -> maskShader = shader);
        event.registerShader(new ShaderInstance(resources, id("body_aura_soften"), DefaultVertexFormat.POSITION_TEX_COLOR),
                shader -> softenShader = shader);
        event.registerShader(new ShaderInstance(resources, id("body_aura_composite"), DefaultVertexFormat.POSITION_TEX_COLOR),
                shader -> compositeShader = shader);
    }

    private static ResourceLocation id(String name) { return ResourceLocation.fromNamespaceAndPath("magicaland", name); }

    static void beginWorld() {
        clear();
        accepting = true;
    }

    static void drawWorld(boolean fabulous) {
        accepting = false;
        try { if (!disabled) draw(fabulous); }
        catch (RuntimeException failure) {
            disabled = true;
            org.slf4j.LoggerFactory.getLogger("Magical-Land/BodyFlightAura")
                    .warn("飞行包身光已暂停，重新加载资源后重试", failure);
        }
        finally { clear(); }
    }

    /** 仅世界中可见的无翼独角兽调用；预览与第一人称不创建 capture。 */
    public static Capture begin(float progress, int color, double ticks) {
        if (disabled || !accepting || PENDING.size() >= MAX_CAPTURES || vertices >= MAX_VERTICES
                || !Float.isFinite(progress) || progress <= .001f || !Double.isFinite(ticks)) return null;
        return new Capture(Math.min(1, progress), color, (float) ((ticks % 24000) / 20));
    }

    public static final class Capture {
        private final Map<ResourceLocation, List<Vertex>> batches = new LinkedHashMap<>();
        private final Matrix4f view = new Matrix4f(RenderSystem.getModelViewMatrix());
        private final Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
        private final float red, green, blue, progress, time;
        private boolean finished;

        private Capture(float progress, int color, float time) {
            red = (color >>> 16 & 255) / 255f;
            green = (color >>> 8 & 255) / 255f;
            blue = (color & 255) / 255f;
            this.progress = progress;
            this.time = time;
        }

        public VertexConsumer wrap(VertexConsumer original, ResourceLocation texture) {
            if (finished || texture == null) return original;
            List<Vertex> target = batches.computeIfAbsent(texture, ignored -> new ArrayList<>());
            return new VertexConsumer() {
                private float x, y, z, u, v, alpha = 1;
                @Override public VertexConsumer addVertex(float x, float y, float z) {
                    original.addVertex(x, y, z);
                    this.x = x; this.y = y; this.z = z;
                    return this;
                }
                @Override public VertexConsumer setColor(int r, int g, int b, int a) {
                    original.setColor(r, g, b, a); alpha = a / 255f; return this;
                }
                @Override public VertexConsumer setUv(float u, float v) {
                    original.setUv(u, v); this.u = u; this.v = v; return this;
                }
                @Override public VertexConsumer setUv1(int u, int v) { original.setUv1(u, v); return this; }
                @Override public VertexConsumer setUv2(int u, int v) { original.setUv2(u, v); return this; }
                @Override public VertexConsumer setNormal(float nx, float ny, float nz) {
                    original.setNormal(nx, ny, nz);
                    if (finished || !accepting || vertices >= MAX_VERTICES) return this;
                    target.add(new Vertex(x, y, z, u, v, alpha));
                    vertices++;
                    return this;
                }
            };
        }

        public void finish() {
            if (finished) return;
            finished = true;
            if (accepting && PENDING.size() < MAX_CAPTURES && !batches.isEmpty()) PENDING.add(this);
        }
    }

    private record Vertex(float x, float y, float z, float u, float v, float alpha) {
        boolean finite() {
            return Float.isFinite(x) && Float.isFinite(y) && Float.isFinite(z)
                    && Float.isFinite(u) && Float.isFinite(v) && Float.isFinite(alpha);
        }
    }

    private static void draw(boolean fabulous) {
        if (PENDING.isEmpty() || maskShader == null || softenShader == null || compositeShader == null) return;
        Minecraft client = Minecraft.getInstance();
        RenderTarget main = client.getMainRenderTarget();
        RenderTarget target = fabulous ? client.levelRenderer.getItemEntityTarget() : main;
        if (target == null || main.getDepthTextureId() < 0 || main.width < 1 || main.height < 1) return;
        // 非原版的多重采样目标交给兼容层，不能向不支持的 depth blit 继续提交。
        if (GL11.glGetInteger(GL13.GL_SAMPLES) > 0) return;
        try (State previous = new State()) {
            RenderSystem.disableScissor();
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.depthMask(true);
            RenderSystem.clearDepth(1);
            RenderSystem.activeTexture(GL13.GL_TEXTURE0);
            resize(main.width, main.height);
            scene.copyDepthFrom(main);
            mask.setClearColor(0, 0, 0, 0);
            mask.clear(Minecraft.ON_OSX);
            mask.bindWrite(true);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.depthMask(true);
            RenderSystem.disableCull();
            RenderSystem.disableBlend();
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShaderTexture(1, scene.getDepthTextureId());
            maskShader.safeGetUniform("MaskSize").set((float) mask.width, (float) mask.height);
            RenderSystem.setShader(() -> maskShader);
            var viewStack = RenderSystem.getModelViewStack();
            for (Capture capture : PENDING) {
                viewStack.set(capture.view);
                RenderSystem.applyModelViewMatrix();
                RenderSystem.setProjectionMatrix(capture.projection, RenderSystem.getVertexSorting());
                for (var batch : capture.batches.entrySet()) {
                    RenderSystem.setShaderTexture(0, batch.getKey());
                    var buffer = new BufferBuilder(BUFFER, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
                    List<Vertex> data = batch.getValue();
                    for (int index = 0; index + 3 < data.size(); index += 4) {
                        if (!data.get(index).finite() || !data.get(index + 1).finite()
                                || !data.get(index + 2).finite() || !data.get(index + 3).finite()) continue;
                        for (int corner = 0; corner < 4; corner++) {
                            Vertex vertex = data.get(index + corner);
                            buffer.addVertex(vertex.x, vertex.y, vertex.z)
                                    .setUv(vertex.u, vertex.v).setColor(capture.red, capture.green, capture.blue, capture.progress * vertex.alpha);
                        }
                    }
                    submit(buffer);
                }
            }
            glow.setClearColor(0, 0, 0, 0);
            glow.clear(Minecraft.ON_OSX);
            glow.bindWrite(true);
            RenderSystem.depthFunc(GL11.GL_ALWAYS);
            RenderSystem.setShaderTexture(0, mask.getColorTextureId());
            RenderSystem.setShaderTexture(1, mask.getDepthTextureId());
            RenderSystem.setShaderTexture(2, scene.getDepthTextureId());
            Capture first = PENDING.get(0);
            softenShader.safeGetUniform("MaskSize").set((float) mask.width, (float) mask.height);
            softenShader.safeGetUniform("ProjectionDepth").set(first.projection.m22(), first.projection.m32());
            softenShader.safeGetUniform("ProjectionScale").set(Math.abs(first.projection.m11()));
            softenShader.safeGetUniform("FlowTime").set(first.time);
            RenderSystem.setShader(() -> softenShader);
            screen();

            target.bindWrite(true);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.depthMask(fabulous);
            RenderSystem.enableBlend();
            RenderSystem.blendEquation(GL14.GL_FUNC_ADD);
            RenderSystem.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
            RenderSystem.setShaderTexture(0, glow.getColorTextureId());
            RenderSystem.setShaderTexture(1, glow.getDepthTextureId());
            RenderSystem.setShader(() -> compositeShader);
            screen();
        } finally {
            BUFFER.clear();
        }
    }

    private static void submit(BufferBuilder buffer) {
        var built = buffer.build();
        if (built != null) BufferUploader.drawWithShader(built);
    }

    private static void screen() {
        var buffer = new BufferBuilder(BUFFER, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        buffer.addVertex(-1, -1, 0).setUv(0, 0).setColor(255, 255, 255, 255);
        buffer.addVertex(1, -1, 0).setUv(1, 0).setColor(255, 255, 255, 255);
        buffer.addVertex(1, 1, 0).setUv(1, 1).setColor(255, 255, 255, 255);
        buffer.addVertex(-1, 1, 0).setUv(0, 1).setColor(255, 255, 255, 255);
        submit(buffer);
    }

    static int[] targetSize(int width, int height) {
        double scale = Math.min(1, MAX_EDGE / (double) Math.max(1, Math.max(width, height)));
        return new int[] {Math.max(1, (int) Math.round(width * scale)), Math.max(1, (int) Math.round(height * scale))};
    }

    private static void resize(int width, int height) {
        int[] size = targetSize(width, height);
        if (mask != null && mask.width == size[0] && mask.height == size[1]) return;
        deleteTargets();
        try {
            mask = new TextureTarget(size[0], size[1], true, Minecraft.ON_OSX);
            scene = new TextureTarget(size[0], size[1], true, Minecraft.ON_OSX);
            glow = new TextureTarget(size[0], size[1], true, Minecraft.ON_OSX);
            mask.setFilterMode(GL11.GL_LINEAR);
            glow.setFilterMode(GL11.GL_LINEAR);
        } catch (RuntimeException | Error failure) {
            deleteTargets();
            throw failure;
        }
    }

    static void clear() { PENDING.clear(); accepting = false; vertices = 0; }

    private static void deleteTargets() {
        if (mask != null) { mask.destroyBuffers(); mask = null; }
        if (scene != null) { scene.destroyBuffers(); scene = null; }
        if (glow != null) { glow.destroyBuffers(); glow = null; }
    }

    private static void release() { clear(); deleteTargets(); }

    private static final class State implements AutoCloseable {
        private final int read = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        private final int draw = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        private final int[] viewport = integers(GL11.GL_VIEWPORT), scissorBox = integers(GL11.GL_SCISSOR_BOX);
        private final boolean depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST), cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        private final boolean blend = GL11.glIsEnabled(GL11.GL_BLEND), scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        private final boolean depthWrite = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        private final int depthFunction = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
        private final int sourceRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB), destRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        private final int sourceAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA), destAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        private final int equation = GL11.glGetInteger(GL20.GL_BLEND_EQUATION_RGB);
        private final int alphaEquation = GL11.glGetInteger(GL20.GL_BLEND_EQUATION_ALPHA);
        private final int activeTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        private final int program = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        private final int[] textures = {RenderSystem.getShaderTexture(0), RenderSystem.getShaderTexture(1), RenderSystem.getShaderTexture(2)};
        private final int[] bindings = new int[3];
        private final ShaderInstance shader = RenderSystem.getShader();
        private final float[] color = RenderSystem.getShaderColor().clone();
        private final float[] clearColor = new float[4];
        private final double clearDepth = GL11.glGetDouble(GL11.GL_DEPTH_CLEAR_VALUE);
        private final Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
        private final com.mojang.blaze3d.vertex.VertexSorting sorting = RenderSystem.getVertexSorting();
        private final boolean[] colorWrite = new boolean[4];

        State() {
            GL11.glGetFloatv(GL11.GL_COLOR_CLEAR_VALUE, clearColor);
            var maskBits = org.lwjgl.BufferUtils.createByteBuffer(4);
            GL11.glGetBooleanv(GL11.GL_COLOR_WRITEMASK, maskBits);
            for (int i = 0; i < 4; i++) colorWrite[i] = maskBits.get(i) != 0;
            for (int i = 0; i < bindings.length; i++) {
                RenderSystem.activeTexture(GL13.GL_TEXTURE0 + i);
                bindings[i] = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            }
            RenderSystem.activeTexture(activeTexture);
            RenderSystem.getModelViewStack().pushMatrix();
        }

        @Override public void close() {
            RenderSystem.getModelViewStack().popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(projection, sorting);
            RenderSystem.setShaderColor(color[0], color[1], color[2], color[3]);
            RenderSystem.setShader(() -> shader);
            for (int i = 0; i < textures.length; i++) RenderSystem.setShaderTexture(i, textures[i]);
            GlStateManager._glUseProgram(program);
            for (int i = 0; i < bindings.length; i++) {
                RenderSystem.activeTexture(GL13.GL_TEXTURE0 + i);
                RenderSystem.bindTexture(bindings[i]);
            }
            RenderSystem.activeTexture(activeTexture);
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, read);
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, draw);
            RenderSystem.viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
            if (scissor) RenderSystem.enableScissor(scissorBox[0], scissorBox[1], scissorBox[2], scissorBox[3]);
            else RenderSystem.disableScissor();
            if (depth) RenderSystem.enableDepthTest(); else RenderSystem.disableDepthTest();
            RenderSystem.depthFunc(depthFunction);
            RenderSystem.depthMask(depthWrite);
            if (cull) RenderSystem.enableCull(); else RenderSystem.disableCull();
            RenderSystem.blendFuncSeparate(sourceRgb, destRgb, sourceAlpha, destAlpha);
            RenderSystem.blendEquation(equation);
            if (alphaEquation != equation) GL20.glBlendEquationSeparate(equation, alphaEquation);
            if (blend) RenderSystem.enableBlend(); else RenderSystem.disableBlend();
            RenderSystem.colorMask(colorWrite[0], colorWrite[1], colorWrite[2], colorWrite[3]);
            RenderSystem.clearColor(clearColor[0], clearColor[1], clearColor[2], clearColor[3]);
            RenderSystem.clearDepth(clearDepth);
        }

        private static int[] integers(int key) { int[] value = new int[4]; GL11.glGetIntegerv(key, value); return value; }
    }
}
