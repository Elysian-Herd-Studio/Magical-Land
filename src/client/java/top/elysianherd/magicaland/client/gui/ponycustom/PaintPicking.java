package top.elysianherd.magicaland.client.gui.ponycustom;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import net.minecraft.client.renderer.GameRenderer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoQuad;
import top.elysianherd.magicaland.client.render.BodyPaintSurface;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;

final class PaintPicking implements BodyPaintSurface.Observer {
    record Hit(String bone, BodyPaintSurface surface, int x, int y, Face face) {
        int index() { return surface.index(x, y); }
        int left(int size) { return Math.max(0, x - (size - 1) / 2); }
        int top(int size) { return Math.max(0, y - (size - 1) / 2); }
        int right(int size) { return Math.min(surface.width(), x + size / 2 + 1); }
        int bottom(int size) { return Math.min(surface.height(), y + size / 2 + 1); }
    }

    private static final class Face {
        final Vector3f origin = new Vector3f(), a = new Vector3f(), b = new Vector3f();
        float u, v, au, av, bu, bv, x0, x1, y0, y1;
        String bone;
        BodyPaintSurface surface;

        void vertex(BufferBuilder out, float s, float t, int color) {
            float du = s - u, dv = t - v, det = au * bv - av * bu;
            float m = (du * bv - dv * bu) / det, n = (dv * au - du * av) / det;
            out.addVertex(origin.x + a.x * m + b.x * n, origin.y + a.y * m + b.y * n,
                    origin.z + a.z * m + b.z * n).setColor(color);
        }

        void rect(BufferBuilder out, float x, float y, float right, float bottom, int color) {
            vertex(out, x, y, color);
            vertex(out, right, y, color);
            vertex(out, right, bottom, color);
            vertex(out, x, bottom, color);
        }
    }

    private final List<Face> faces = new ArrayList<>();
    private static final ByteBufferBuilder STORAGE = new ByteBufferBuilder(16384);
    private int count;
    private float cx, cy, scale, inv;
    private final Vector3f tmp = new Vector3f();

    void clear() { count = 0; }

    void begin(Rect area, PreviewCamera.Pose pose, boolean perspective) {
        clear();
        cx = area.x() + area.width() / 2f + pose.offsetX();
        cy = area.y() + area.height() / 2f + pose.offsetY();
        scale = pose.scale();
        inv = perspective ? 1 / PreviewCamera.DISTANCE : 0;
    }

    @Override public void face(String bone, GeoQuad quad, Matrix4f matrix, BodyPaintSurface surface) {
        if (count == faces.size()) faces.add(new Face());
        Face f = faces.get(count);
        var points = quad.vertices();
        f.x0 = f.y0 = Float.POSITIVE_INFINITY;
        f.x1 = f.y1 = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < 4; i++) {
            matrix.transformPosition(tmp.set(points[i].position()));
            if (i == 0) f.origin.set(tmp);
            if (i == 1) f.a.set(tmp).sub(f.origin);
            if (i == 3) f.b.set(tmp).sub(f.origin);
            float w = 1 - tmp.z * inv;
            if (w <= 0) return;
            float x = cx + scale * tmp.x / w, y = cy + scale * tmp.y / w;
            f.x0 = Math.min(f.x0, x); f.x1 = Math.max(f.x1, x);
            f.y0 = Math.min(f.y0, y); f.y1 = Math.max(f.y1, y);
        }
        f.u = points[0].texU(); f.v = points[0].texV();
        f.au = points[1].texU() - f.u; f.av = points[1].texV() - f.v;
        f.bu = points[3].texU() - f.u; f.bv = points[3].texV() - f.v;
        f.bone = bone;
        f.surface = surface;
        count++;
    }

    Hit pick(double x, double y) {
        if (count == 0) return null;
        float rx = ((float) x - cx) / scale, ry = ((float) y - cy) / scale;
        float best = -Float.MAX_VALUE;
        Hit result = null;
        for (int i = 0; i < count; i++) {
            Face f = faces.get(i);
            if (x < f.x0 || y < f.y0 || x > f.x1 || y > f.y1) continue;
            // 投影后反求面内坐标，保留透视下的深度差。
            float ax = f.a.x + rx * inv * f.a.z, ay = f.a.y + ry * inv * f.a.z;
            float bx = f.b.x + rx * inv * f.b.z, by = f.b.y + ry * inv * f.b.z;
            float det = ax * by - ay * bx;
            if (Math.abs(det) < 1e-9f) continue;
            float dx = rx * (1 - inv * f.origin.z) - f.origin.x;
            float dy = ry * (1 - inv * f.origin.z) - f.origin.y;
            float m = (dx * by - dy * bx) / det, n = (dy * ax - dx * ay) / det;
            if (m < 0 || n < 0 || m > 1 || n > 1) continue;
            float z = f.origin.z + f.a.z * m + f.b.z * n;
            if (z < best) continue;
            best = z;
            result = null;
            if (f.surface == null) continue;
            int col = f.surface.x(f.u + m * f.au + n * f.bu);
            int row = f.surface.y(f.v + m * f.av + n * f.bv);
            if (f.surface.index(col, row) >= 0) result = new Hit(f.bone, f.surface, col, row, f);
        }
        return result;
    }

    void overlay(Hit hit, BodyPaintTools tools) {
        if (!tools.grid() && hit == null) return;
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(-1f, -2f);
        try {
            var buffer = new BufferBuilder(STORAGE, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            if (tools.grid()) for (int i = 0; i < count; i++) {
                Face f = faces.get(i);
                var s = f.surface;
                if (s == null || Math.abs(f.au * f.bv - f.av * f.bu) < 1e-12f) continue;
                float du = (s.u(1) - s.u(0)) * .06f, dv = (s.v(1) - s.v(0)) * .06f;
                for (int x = 1; x < s.width(); x++)
                    f.rect(buffer, s.u(x) - du, s.v(0), s.u(x) + du, s.v(s.height()), 0x650e1723);
                for (int y = 1; y < s.height(); y++)
                    f.rect(buffer, s.u(0), s.v(y) - dv, s.u(s.width()), s.v(y) + dv, 0x650e1723);
            }
            if (hit != null) {
                int size = tools.tool() == BodyPaintTools.Tool.SAMPLE ? 1 : tools.size();
                var s = hit.surface;
                int color = switch (tools.tool()) {
                    case ERASE -> 0x8eff7684;
                    case SAMPLE -> 0x55ffffff;
                    case BRUSH -> 0x96000000 | (tools.color() & 0xffffff);
                };
                for (int x = hit.left(size); x < hit.right(size); x++) {
                    for (int y = hit.top(size); y < hit.bottom(size); y++) {
                        if (tools.protectMark() && s.isMark(x, y)) continue;
                        float l = s.u(x), t = s.v(y), r = s.u(x + 1), b = s.v(y + 1);
                        float u = (r - l) * .09f, v = (b - t) * .09f;
                        Face f = hit.face;
                        f.rect(buffer, l, t, r, b, color);
                        f.rect(buffer, l, t, r, t + v, 0xeaffffff);
                        f.rect(buffer, l, b - v, r, b, 0xeaffffff);
                        f.rect(buffer, l, t, l + u, b, 0xeaffffff);
                        f.rect(buffer, r - u, t, r, b, 0xeaffffff);
                    }
                }
            }
            var built = buffer.build();
            if (built != null) BufferUploader.drawWithShader(built);
        } finally {
            STORAGE.clear();
            RenderSystem.polygonOffset(0, 0);
            RenderSystem.disablePolygonOffset();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
        }
    }
}
