package top.elysianherd.magicaland.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoQuad;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.emote.EmoteSymbol;

final class PonyEmoteMark {
    private final Matrix4f view = new Matrix4f(RenderSystem.getModelViewMatrix());
    private final Vector3f point = new Vector3f();
    private final EmoteSymbol glyph;
    private final float unit, gap, angle;
    private float top = Float.NEGATIVE_INFINITY;

    private PonyEmoteMark(boolean question, double time, double scale) {
        glyph = question ? EmoteSymbol.QUESTION : EmoteSymbol.ALERT;
        unit = (float) (scale * (question ? .742 : .752) / 16);
        gap = (float) ((question ? 2.78 + .31 * Math.sin(3.1 * time) + .68 * (scale - 1)
                : 2.32 + .27 * Math.sin(11 * time)) / 16);
        angle = (float) (question ? .068 - .31 * clamp((.53 - time) / .34)
                : -.08 - .21 * Math.cos(20 * time) * Math.exp(-4 * time));
    }

    static PonyEmoteMark begin(AbstractClientPlayerEntity player, float partialTick) {
        String action = EmoteClient.action(player);
        boolean question = "curious".equals(action) || "curious_out".equals(action);
        if (!question && !"surprise".equals(action) && !"surprise_quick".equals(action)) return null;
        double elapsed = EmoteClient.elapsedTicks(player, partialTick) / 20;
        boolean exiting = "curious_out".equals(action) || "surprise_quick".equals(action);
        double time = exiting ? EmoteClient.releaseTick(player) / 20.0 : elapsed;
        double x = question ? clamp((.437 - time) / .24) : clamp((.175 - time) / .163);
        double scale = 1 + x * x * (question ? 1.83 - 2.83 * x : 1.5 - 2.5 * x);
        if (!question) scale *= fade((time - 1.48) / .31);
        if (exiting) scale *= fade(elapsed / (question ? .122 : .15));
        return scale > .005 ? new PonyEmoteMark(question, exiting ? time + elapsed : time, scale) : null;
    }

    private static double clamp(double t) { return Math.max(0, Math.min(1, t)); }

    private static double fade(double t) {
        double s = clamp(t);
        return 1 - s * s * (3 - 2 * s);
    }

    // 以实际绘制的头部轮廓为准，包含当前鬃毛、耳朵、角和头盔。
    void include(GeoQuad quad, Matrix4f matrix) {
        for (var vertex : quad.vertices()) {
            matrix.transformPosition(vertex.position(), point);
            view.transformPosition(point);
            if (point.z < -.1f) top = Math.max(top, point.y / -point.z);
        }
    }

    void draw(AbstractClientPlayerEntity player, Matrix4f head, Matrix4f origin, VertexConsumerProvider buffers) {
        if (!Float.isFinite(top)) return;
        if (player != MinecraftClient.getInstance().player) {
            origin.transformPosition(point.set(0, player.getHeight() + .5f, 0));
            view.transformPosition(point);
            if (point.z < -.1f) top = Math.max(top, point.y / -point.z);
        }
        head.transformPosition(point.set(0, 26.65f / 16, -5f / 16));
        view.transformPosition(point);
        if (point.z >= -.1f) return;
        point.y = top * -point.z + gap;
        Matrix4f matrix = view.invert().translate(point).rotateZ(angle).scale(unit);
        glyph.draw(buffers.getBuffer(RenderLayer.getTextBackground()), matrix, true);
    }
}
