package top.elysianherd.magicaland.client.gui.ponycustom;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import top.elysianherd.magicaland.client.ClientEvents;
import com.mojang.blaze3d.pipeline.TextureTarget;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;
import com.mojang.math.Axis;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.animation.AnimatableManager;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.style.PonyStylePart;
import top.elysianherd.magicaland.client.model.GeckoPlayerAnimatable;
import top.elysianherd.magicaland.client.render.PonyRenderer;
import top.elysianherd.magicaland.client.render.ManeMirror;

/** 真实模型的静止试穿图；只在内存保留，最多每帧更新两张。 */
public final class PonyStyleThumbnails {
    private static final Logger LOGGER = LoggerFactory.getLogger(PonyStyleThumbnails.class);
    private static final int MAX_ENTRIES = 40;
    private static final int MAX_MODELS = 96;
    private static final Map<Key, Tile> CACHE = new LinkedHashMap<>(16, .75f, true);
    private static final Map<Key, Boolean> FAILED = new LinkedHashMap<>();
    private static final Map<ModelKey, Tile> MODELS = new LinkedHashMap<>(16, .75f, true);
    private static final Map<ModelKey, Boolean> FAILED_MODELS = new LinkedHashMap<>();
    private static boolean initialized;
    private static GuiGraphics lastContext;
    private static int remaining;
    private static FrozenRenderer renderer;
    private static final ByteBufferBuilder IMAGE_BUFFER = new ByteBufferBuilder(32768);
    private static final ByteBufferBuilder BLIT_BUFFER = new ByteBufferBuilder(256);
    private static final GeckoPlayerAnimatable DUMMY = new GeckoPlayerAnimatable() {
        @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}
    };

    private PonyStyleThumbnails() {}

    public static void render(GuiGraphics context, ModelConfig active, PonyStylePart part, String styleId,
            int x, int y, int width, int height) {
        if (active == null || part == null || width < 4 || height < 4) return;
        init();
        if (lastContext != context) { lastContext = context; remaining = 2; }
        ThumbnailSize size = ThumbnailSize.of(width, height);
        Key key = new Key(part, styleId, size.width(), size.height(), ManeMirror.enabled(active, part));
        Tile tile = CACHE.get(key);
        if (tile == null && remaining > 0 && !FAILED.containsKey(key)) {
            remaining--;
            try {
                context.flush();
                ModelConfig preview = previewConfig(active, part, styleId);
                tile = create(preview, part, size.width(), size.height());
                cache(key, tile);
            } catch (RuntimeException failure) {
                if (FAILED.size() >= MAX_ENTRIES) FAILED.remove(FAILED.keySet().iterator().next());
                FAILED.put(key, true);
                LOGGER.warn("Unable to render pony style thumbnail {} {}", part, styleId, failure);
            }
        }
        if (tile != null) blit(context, tile, x, y, width, height);
    }

    public static void renderModel(GuiGraphics context, ModelConfig snapshot, int x, int y, int width, int height) {
        if (snapshot == null || width < 4 || height < 4) return;
        init();
        if (lastContext != context) { lastContext = context; remaining = 2; }
        ThumbnailSize size = ThumbnailSize.of(width, height);
        ModelKey key = new ModelKey(snapshot, size.width(), size.height());
        Tile tile = MODELS.get(key);
        if (tile == null && remaining > 0 && !FAILED_MODELS.containsKey(key)) {
            remaining--;
            try {
                context.flush();
                tile = create(snapshot, null, size.width(), size.height());
                if (MODELS.size() >= MAX_MODELS) delete(MODELS.remove(MODELS.keySet().iterator().next()));
                MODELS.put(key, tile);
            } catch (RuntimeException failure) {
                if (FAILED_MODELS.size() >= MAX_MODELS) FAILED_MODELS.remove(FAILED_MODELS.keySet().iterator().next());
                FAILED_MODELS.put(key, true);
                LOGGER.warn("Unable to render pony model thumbnail {}", snapshot.name, failure);
            }
        }
        if (tile != null) blit(context, tile, x, y, width, height);
    }

    public static void clearModels() {
        for (Tile tile : MODELS.values()) delete(tile);
        MODELS.clear();
        FAILED_MODELS.clear();
    }

    public static void clear() {
        for (Tile tile : CACHE.values()) delete(tile);
        CACHE.clear();
        FAILED.clear();
        clearModels();
        lastContext = null;
        renderer = null;
        PreviewGeometryBounds.clear();
    }

    private static void cache(Key key, Tile tile) {
        if (CACHE.size() >= MAX_ENTRIES) {
            Key oldest = CACHE.keySet().iterator().next();
            delete(CACHE.remove(oldest));
        }
        CACHE.put(key, tile);
    }

    private static void delete(Tile tile) {
        try (var state = ThumbnailRenderState.capture(1)) {
            RenderSystem.activeTexture(GL13.GL_TEXTURE0);
            tile.framebuffer.destroyBuffers();
        }
    }

    private static void init() {
        if (initialized) return;
        initialized = true;
        ClientEvents.onReload(ResourceLocation.fromNamespaceAndPath("magicaland", "style_thumbnails"), manager -> clear());
        ClientEvents.onDisconnect(client -> clear());
        ClientEvents.onStopping(client -> clear());
    }

    static ModelConfig previewConfig(ModelConfig source, PonyStylePart part, String styleId) {
        // 缩略图暂用固定示例色；玩家草稿只由左侧主预览实时显示。
        ModelConfig config = new ModelConfig();
        config.bodyShadingMode = "legacy";
        config.showHorn = false;
        config.showWings = false;
        config.frontManeColor = config.backManeColor = config.tailColor = "#75659C";
        config.maneColorLinkVersion = 1;
        config.maneDyeEnabled = false;
        ManeMirror.set(config, part, ManeMirror.enabled(source, part));
        switch (part) {
            case FRONT_MANE -> config.frontManeStyle = styleId;
            case BACK_MANE -> config.backManeStyle = styleId;
            case TAIL -> config.tailStyle = styleId;
            case EYE -> config.eyeStyle = styleId;
        }
        return ModelConfig.sanitize(config);
    }

    private static Tile create(ModelConfig config, PonyStylePart part, int width, int height) {
        var view = RenderSystem.getModelViewStack();
        TextureTarget framebuffer = null;
        boolean success = false;
        try (var state = ThumbnailRenderState.capture(3)) {
            view.pushMatrix();
            try {
                RenderSystem.disableScissor();
                RenderSystem.activeTexture(GL13.GL_TEXTURE0);
                framebuffer = new TextureTarget(width, height, true, Minecraft.ON_OSX);
                RenderSystem.colorMask(true, true, true, true);
                RenderSystem.depthMask(true);
                framebuffer.setClearColor(0, 0, 0, 0);
                framebuffer.clear(Minecraft.ON_OSX);
                framebuffer.bindWrite(true);
                view.identity();
                RenderSystem.applyModelViewMatrix();
                RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, width, height, 0, -1000, 1000), VertexSorting.ORTHOGRAPHIC_Z);
                RenderSystem.setShaderColor(1, 1, 1, 1);
                if (renderer == null) renderer = new FrozenRenderer();
                var bounds = part == null ? portraitBounds(config) : PreviewGeometryBounds.bounds(config, part);
                float yaw = part == PonyStylePart.BACK_MANE || part == PonyStylePart.TAIL ? 35 : 155;
                if (part == null) PreviewLightingRig.apply();
                PoseStack stack = frame(bounds, yaw, width, height);
                var buffers = MultiBufferSource.immediate(IMAGE_BUFFER);
                renderer.draw(stack, config, part, buffers);
                buffers.endBatch();
                success = true;
                return new Tile(framebuffer);
            } finally {
                try {
                    if (part == null) com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
                    IMAGE_BUFFER.clear();
                    if (!success && framebuffer != null) framebuffer.destroyBuffers();
                } finally {
                    view.popMatrix();
                    RenderSystem.applyModelViewMatrix();
                }
            }
        }
    }

    private static PreviewGeometryBounds.Bounds portraitBounds(ModelConfig config) {
        // 用脸部确定头像大小，长发垂过颈部时仍能看清五官。
        var head = PreviewGeometryBounds.bounds(config, PonyStylePart.EYE);
        float crown = Math.max(head.maxY(), PreviewGeometryBounds.bounds(config, PonyStylePart.FRONT_MANE).maxY());
        return new PreviewGeometryBounds.Bounds(head.minX(), head.minY() + .125f, head.minZ(),
                head.maxX(), crown + .0625f, head.maxZ());
    }

    private static PoseStack frame(PreviewGeometryBounds.Bounds bounds, float yaw, int width, int height) {
        Matrix4f rotation = new Matrix4f().scaling(1, -1, 1)
                .rotateY((float) Math.toRadians(yaw)).rotateX((float) Math.toRadians(-8));
        Vector3f center = bounds.center();
        float projectedWidth = 0, projectedHeight = 0;
        for (float x : new float[] {bounds.minX(), bounds.maxX()})
            for (float y : new float[] {bounds.minY(), bounds.maxY()})
                for (float z : new float[] {bounds.minZ(), bounds.maxZ()}) {
                    Vector3f point = rotation.transformPosition(new Vector3f(x, y, z).sub(center));
                    projectedWidth = Math.max(projectedWidth, Math.abs(point.x) * 2);
                    projectedHeight = Math.max(projectedHeight, Math.abs(point.y) * 2);
                }
        float scale = .89f * Math.min(width / Math.max(.1f, projectedWidth), height / Math.max(.1f, projectedHeight));
        PoseStack stack = new PoseStack();
        stack.translate(width / 2f, height / 2f, 0);
        stack.scale(scale, scale, scale);
        PreviewProjection.screenAxes(stack);
        stack.mulPose(Axis.YP.rotationDegrees(yaw));
        stack.mulPose(Axis.XP.rotationDegrees(-8));
        stack.translate(-center.x, -center.y, -center.z);
        return stack;
    }

    private static void blit(GuiGraphics context, Tile tile, int x, int y, int width, int height) {
        context.flush();
        try (var state = ThumbnailRenderState.capture(1)) {
            try {
                var area = new ThumbnailSize(tile.framebuffer.width, tile.framebuffer.height).fit(width, height);
                float left = x + area.x(), top = y + area.y();
                var shader = GameRenderer.getPositionTexShader();
                shader.setSampler("Sampler0", tile.framebuffer.getColorTextureId());
                if (shader.MODEL_VIEW_MATRIX != null) shader.MODEL_VIEW_MATRIX.set(RenderSystem.getModelViewMatrix());
                if (shader.PROJECTION_MATRIX != null) shader.PROJECTION_MATRIX.set(RenderSystem.getProjectionMatrix());
                if (shader.COLOR_MODULATOR != null) shader.COLOR_MODULATOR.set(1f, 1f, 1f, 1f);
                shader.apply();
                try {
                    RenderSystem.enableBlend();
                    RenderSystem.blendEquation(GL14.GL_FUNC_ADD);
                    RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                    RenderSystem.disableDepthTest();
                    RenderSystem.depthMask(false);
                    RenderSystem.disableCull();
                    var builder = new BufferBuilder(BLIT_BUFFER, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                    var matrix = context.pose().last().pose();
                    builder.addVertex(matrix, left, top + area.height(), 0).setUv(0, 0);
                    builder.addVertex(matrix, left + area.width(), top + area.height(), 0).setUv(1, 0);
                    builder.addVertex(matrix, left + area.width(), top, 0).setUv(1, 1);
                    builder.addVertex(matrix, left, top, 0).setUv(0, 1);
                    BufferUploader.draw(builder.buildOrThrow());
                } finally { shader.clear(); }
            } finally {
                BLIT_BUFFER.clear();
            }
        }
    }

    private record Key(PonyStylePart part, String style, int width, int height, boolean mirrored) {}
    private record ModelKey(ModelConfig snapshot, int width, int height) {}
    private record Tile(TextureTarget framebuffer) {}

    private static final class FrozenRenderer extends PonyRenderer {
        private ModelConfig selected;
        private PonyStylePart part;

        void draw(PoseStack stack, ModelConfig config, PonyStylePart target, MultiBufferSource buffers) {
            selected = config;
            part = target;
            setOverrideConfig(config);
            try {
                RenderType layer = getRenderType(DUMMY, ResourceLocation.fromNamespaceAndPath("magicaland", "textures/entity/base.png"), buffers, 0);
                for (GeoBone root : PreviewGeometryBounds.model(config).topLevelBones())
                    renderRecursively(stack, DUMMY, root, layer, buffers, buffers.getBuffer(layer), true, 0,
                            0xF000F0, OverlayTexture.NO_OVERLAY, -1);
            } finally { clearOverride(); selected = null; part = null; }
        }

        @Override
        public void renderCubesOfBone(PoseStack stack, GeoBone bone, VertexConsumer buffer, int light, int overlay,
                int color) {
            if (part == null && !inPortrait(bone)) return;
            if (PreviewGeometryBounds.visible(bone, selected, part))
                super.renderCubesOfBone(stack, bone, buffer, light, overlay, color);
        }

        private static boolean inPortrait(GeoBone bone) {
            for (GeoBone current = bone; current != null; current = current.getParent())
                if ("Neck".equals(current.getName())) return true;
            return false;
        }

        @Override
        public RenderType getRenderType(GeckoPlayerAnimatable animatable, ResourceLocation texture, MultiBufferSource buffers, float tick) {
            return RenderType.entityTranslucent(texture);
        }
    }
}
