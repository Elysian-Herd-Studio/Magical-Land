package top.elysianherd.magicaland.client.gui.ponycustom;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;
import org.slf4j.LoggerFactory;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;

public final class PreviewLandscape {
    private static final PreviewTerrain PLAINS = new PreviewTerrain(false);
    private static final PreviewTerrain SNOW = new PreviewTerrain(true);

    private PreviewLandscape() {}

    public static void clear() {
        PLAINS.close();
        SNOW.close();
    }

    public static void drawFrame(DrawContext context, Rect area) {
        int border = CustomizationLayout.PREVIEW_BORDER;
        context.fill(area.x() - border, area.y() - border, area.right() + border, area.bottom() + border, 0xFF1C191F);
    }

    public static void draw(DrawContext context, Rect area, PreviewCamera.Pose pose,
            boolean perspective, String scene, String time) {
        drawFrame(context, area);
        boolean night = "night".equals(time);
        boolean snow = "snow".equals(scene), outdoors = snow || "plains".equals(scene);
        if (outdoors) sky(context, area, night, snow);
        else if ("dark".equals(scene)) context.fill(area.x(), area.y(), area.right(), area.bottom(), 0xFF19191D);
        else context.fillGradient(area.x(), area.y(), area.right(), area.bottom(),
                night ? 0xFF141A28 : 0xFF292D35, night ? 0xFF303A51 : 0xFF48525E);
        try (var ignored = PreviewProjection.begin(context, area, pose, perspective, true)) {
            var view = context.getMatrices().peek().getPositionMatrix();
            float elevation = view.m12() + (perspective ? pose.y() / PreviewCamera.DISTANCE : 0);
            if (outdoors) {
                if (night) RenderSystem.setShaderColor(.29f, .37f, .56f, 1);
                var terrain = snow ? SNOW : PLAINS;
                try {
                    terrain.draw(view);
                } catch (RuntimeException error) {
                    terrain.disable();
                    LoggerFactory.getLogger(PreviewLandscape.class).warn("Failed to draw preview terrain", error);
                } finally {
                    RenderSystem.setShaderColor(1, 1, 1, 1);
                }
            }
            if (elevation > .005f) {
                var layer = RenderLayer.getGui();
                var vertices = context.getVertexConsumers().getBuffer(layer);
                if ("grid".equals(scene)) grid(vertices, view, pose.scale());
                shadow(vertices, view);
                context.getVertexConsumers().draw(layer);
            }
        }
    }

    private static void sky(DrawContext context, Rect area, boolean night, boolean snow) {
        int x = area.x(), y = area.y(), w = area.width(), h = area.height();
        int top = night ? 0xFF0D1534 : snow ? 0xFF6C98CA : 0xFF629EE8;
        int low = night ? 0xFF485E87 : snow ? 0xFFE2F0FC : 0xFFC0E2FF;
        context.fillGradient(x, y, area.right(), area.bottom(), top, low);
        var layer = RenderLayer.getGui();
        var vertices = context.getVertexConsumers().getBuffer(layer);
        var matrix = context.getMatrices().peek().getPositionMatrix();
        int unit = Math.max(1, Math.min(w, h) / 55);
        if (night) {
            for (int i = 0; i < w / 4; i++) {
                int sx = x + Math.floorMod(73 * i + 13 * i * i, w);
                int sy = y + Math.floorMod(31 * i + 5 * i * i, h);
                skyQuad(vertices, matrix, sx, sy, 1, 1, i % 3 == 0 ? 0xF0F2EBFF : 0x88E0EFFF);
            }
        }
        int sx = x + w * 3 / 4, sy = y + h / 8;
        skyQuad(vertices, matrix, sx - unit, sy - unit, 6 * unit, 6 * unit, 0x26FFF5D1);
        skyQuad(vertices, matrix, sx, sy, 4 * unit, 4 * unit, night ? 0xFFD6E5FF : 0xFFFFFBE1);
        if (night) skyQuad(vertices, matrix, sx + unit, sy + unit, unit, unit, 0xFFAEC9E8);
        int cloud = night ? 0x403A4A68 : 0x9EFFFFFF;
        skyQuad(vertices, matrix, x + w / 12, y + h / 6, 9 * unit, unit, cloud);
        skyQuad(vertices, matrix, x + w / 12 + unit * 2, y + h / 6 - unit, 4 * unit, unit, cloud);
        skyQuad(vertices, matrix, x + w * 2 / 3, y + h / 4, 12 * unit, unit, cloud);
        context.getVertexConsumers().draw(layer);
    }

    private static void skyQuad(VertexConsumer vertices, Matrix4f m, int x, int y, int w, int h, int color) {
        vertices.vertex(m, x, y, 0).color(color).next();
        vertices.vertex(m, x, y + h, 0).color(color).next();
        vertices.vertex(m, x + w, y + h, 0).color(color).next();
        vertices.vertex(m, x + w, y, 0).color(color).next();
    }

    private static void grid(VertexConsumer vertices, Matrix4f m, float scale) {
        float half = Math.min(.012f, .35f / Math.max(1, scale));
        for (int i = -20; i <= 20; i++) {
            boolean major = i % 4 == 0;
            if (!major && scale < 32) continue;
            int color = major ? 0x537D9CB7 : 0x2F99A8BF;
            float p = i / 8f;
            flat(vertices, m, p, 0, half, 2.5f, 0, i == 0 ? 0xCE668AC8 : color);
            flat(vertices, m, 0, p, 2.5f, half, 0, i == 0 ? 0xCECC766E : color);
        }
    }

    private static void shadow(VertexConsumer vertices, Matrix4f m) {
        flat(vertices, m, 0, .12f, .38f, .61f, .002f, 0x240A1320);
        flat(vertices, m, 0, .12f, .31f, .54f, .003f, 0x200A1320);
        for (int side = -1; side <= 1; side += 2) {
            flat(vertices, m, side * 2.5f / 16, -3.5f / 16, .14f, .14f, .004f, 0x40101824);
            flat(vertices, m, side * 2.9f / 16, 7.5f / 16, .14f, .14f, .004f, 0x40101824);
        }
    }

    private static void flat(VertexConsumer vertices, Matrix4f m, float x, float z,
            float rx, float rz, float y, int color) {
        vertices.vertex(m, x - rx, y, z - rz).color(color).next();
        vertices.vertex(m, x - rx, y, z + rz).color(color).next();
        vertices.vertex(m, x + rx, y, z + rz).color(color).next();
        vertices.vertex(m, x + rx, y, z - rz).color(color).next();
    }
}
