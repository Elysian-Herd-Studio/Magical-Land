package top.elysianherd.magicaland.client.render;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import top.elysianherd.magicaland.client.ClientEvents;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.network.TransformationMessage;

public final class TransformationParticles {
    private static final Map<UUID, Long> LAST_PLAYED = new LinkedHashMap<>();
    private static final ByteBufferBuilder BUFFER = new ByteBufferBuilder(4096);
    private static final ResourceLocation DOT = ResourceLocation.fromNamespaceAndPath("minecraft", "generic_0");
    private static final ResourceLocation STAR = ResourceLocation.fromNamespaceAndPath("minecraft", "glitter_3");
    private static boolean initialized;
    private static long budgetStart;
    private static int budgetUsed;

    private TransformationParticles() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        ClientEvents.onDisconnect(client -> {
            LAST_PLAYED.clear();
            budgetStart = 0;
            budgetUsed = 0;
        });
    }

    public static void play(Player player, ModelConfig config) {
        init();
        Minecraft client = Minecraft.getInstance();
        if (config == null || !visible(client, player)) return;
        long now = System.nanoTime();
        Long last = LAST_PLAYED.get(player.getUUID());
        if (last != null && now - last < TransformationMessage.COOLDOWN_NANOS) return;
        if (budgetStart == 0 || now - budgetStart >= 500_000_000L) {
            budgetStart = now;
            budgetUsed = 0;
        }
        if (budgetUsed >= 8) return;
        var texture = client.getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
        if (!(texture instanceof TextureAtlas atlas)) return;
        TextureAtlasSprite dot = atlas.getSprite(DOT), star = atlas.getSprite(STAR);
        LAST_PLAYED.put(player.getUUID(), now);
        while (LAST_PLAYED.size() > 256) LAST_PLAYED.remove(LAST_PLAYED.keySet().iterator().next());
        budgetUsed++;
        client.particleEngine.add(new Burst(client.level, player, dot, star,
                TransformationBurstMath.sample(player.getUUID().getLeastSignificantBits() ^ now,
                        config.bodyColor, config.magicGlowColor, player.yBodyRot)));
    }

    private static boolean visible(Minecraft client, Player player) {
        if (client.level == null || client.player == null || player == null
                || player.level() != client.level || player.isRemoved() || !player.isAlive()
                || player.isInvisible() || player.isSpectator() || !Config.getInstance().replacePlayerModel
                || client.options.particles().get() == ParticleStatus.MINIMAL) return false;
        return player == client.player || (client.player.distanceToSqr(player) <= 32 * 32
                && client.player.hasLineOfSight(player) && !player.isInvisibleTo(client.player));
    }

    private static final class Burst extends Particle {
        private final Player owner;
        private final TextureAtlasSprite dot, star;
        private final List<TransformationBurstMath.Speck> specks;

        private Burst(ClientLevel world, Player owner, TextureAtlasSprite dot, TextureAtlasSprite star,
                List<TransformationBurstMath.Speck> specks) {
            super(world, owner.getX(), owner.getY(), owner.getZ());
            this.owner = owner;
            this.dot = dot;
            this.star = star;
            this.specks = specks;
            lifetime = TransformationBurstMath.LIFETIME_TICKS;
            hasPhysics = false;
        }

        @Override public void tick() {
            if (++age >= lifetime || !visible(Minecraft.getInstance(), owner)) remove();
        }

        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.CUSTOM; }

        @Override public void render(VertexConsumer unused, Camera camera, float tickDelta) {
            if (!visible(Minecraft.getInstance(), owner)) return;
            float t = age + tickDelta;
            float opacity = TransformationBurstMath.opacity(t);
            if (opacity <= .001f) return;
            boolean oldDepthWrite = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
            boolean oldBlend = GL11.glIsEnabled(GL11.GL_BLEND);
            int srcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
            int dstRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
            int srcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
            int dstAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
            int oldTexture = RenderSystem.getShaderTexture(0);
            var oldShader = RenderSystem.getShader();
            float[] oldColor = RenderSystem.getShaderColor().clone();
            try {
                var client = Minecraft.getInstance();
                var particleTarget = client.levelRenderer.getParticlesTarget();
                boolean isolatedParticleTarget = particleTarget != null
                        && particleTarget.frameBufferId != client.getMainRenderTarget().frameBufferId
                        && particleTarget.frameBufferId == GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
                // Fabulous 用独立粒子深度排序；只写该目标，绝不写主世界深度。
                RenderSystem.depthMask(isolatedParticleTarget);
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                RenderSystem.setShader(GameRenderer::getParticleShader);
                RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
                RenderSystem.setShaderColor(1, 1, 1, 1);
                var buffer = new BufferBuilder(BUFFER, VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
                Vec3 cameraPosition = camera.getPosition();
                double travel = TransformationBurstMath.displacement(t);
                int index = 0;
                boolean reduced = Minecraft.getInstance().options.particles().get() == ParticleStatus.DECREASED;
                for (var speck : specks) {
                    if (reduced && !speck.star() && ++index % 2 == 0) continue;
                    TextureAtlasSprite sprite = speck.star() ? star : dot;
                    float px = (float) (x + speck.x() + speck.vx() * travel - cameraPosition.x);
                    float py = (float) (y + speck.y() + speck.vy() * travel - cameraPosition.y);
                    float pz = (float) (z + speck.z() + speck.vz() * travel - cameraPosition.z);
                    float size = speck.size() * (1 - .35f * t / lifetime);
                    float rotation = speck.star() ? speck.angle() + t * .035f : 0;
                    var facing = new org.joml.Quaternionf(camera.rotation()).rotateZ(rotation);
                    Vector3f right = new Vector3f(size, 0, 0).rotate(facing);
                    Vector3f up = new Vector3f(0, size, 0).rotate(facing);
                    // generic_0 只有中心一个实像素，直接采其中心，避免点被透明边距缩成不可见。
                    float uvLow = speck.star() ? .25f : .5625f;
                    float uvHigh = speck.star() ? .875f : .5625f;
                    float minU = sprite.getU0() + (sprite.getU1() - sprite.getU0()) * uvLow;
                    float maxU = sprite.getU0() + (sprite.getU1() - sprite.getU0()) * uvHigh;
                    float minV = sprite.getV0() + (sprite.getV1() - sprite.getV0()) * uvLow;
                    float maxV = sprite.getV0() + (sprite.getV1() - sprite.getV0()) * uvHigh;
                    vertex(buffer, px, py, pz, right, up, -1, -1, maxU, maxV, speck.rgb(), opacity);
                    vertex(buffer, px, py, pz, right, up, -1, 1, maxU, minV, speck.rgb(), opacity);
                    vertex(buffer, px, py, pz, right, up, 1, 1, minU, minV, speck.rgb(), opacity);
                    vertex(buffer, px, py, pz, right, up, 1, -1, minU, maxV, speck.rgb(), opacity);
                }
                var mesh = buffer.build();
                if (mesh != null) BufferUploader.drawWithShader(mesh);
            } finally {
                BUFFER.clear();
                RenderSystem.depthMask(oldDepthWrite);
                RenderSystem.blendFuncSeparate(srcRgb, dstRgb, srcAlpha, dstAlpha);
                if (oldBlend) RenderSystem.enableBlend(); else RenderSystem.disableBlend();
                RenderSystem.setShaderTexture(0, oldTexture);
                RenderSystem.setShader(() -> oldShader);
                RenderSystem.setShaderColor(oldColor[0], oldColor[1], oldColor[2], oldColor[3]);
            }
        }

        private static void vertex(VertexConsumer buffer, float x, float y, float z, Vector3f right, Vector3f up,
                int sx, int sy, float u, float v, int rgb, float alpha) {
            buffer.addVertex(x + right.x * sx + up.x * sy, y + right.y * sx + up.y * sy,
                    z + right.z * sx + up.z * sy).setUv(u, v)
                    .setColor(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f, alpha)
                    .setLight(0xE000E0);
        }
    }
}
