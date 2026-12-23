package top.elysianherd.magicaland.client.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;

/** 以 Body 为基准，所有坐标均为烘焙后的模型像素。 */
final class PonyCarryWing {
    private static final float DEG = (float) (Math.PI / 180);
    private final boolean left;
    private final Matrix4f folded, arm, tip;
    private final float trim;

    // 翼根仍贴着身体，前端张开到方块外缘。
    PonyCarryWing(boolean left, float armor, float mouth) {
        this.left = left;
        trim = 0;
        arm = tip = null;
        float spread = 1 - PonyCarryMotion.smooth(mouth, .15f, .75f);
        folded = mirror(new Matrix4f().translation(4.83f + armor, 15.76f, 2.95f)
                .rotateY(-(5 + 24 * spread) * DEG).translate(-4, -15.5f, -4));
    }

    PonyCarryWing(boolean left, Vector3f end, float reach, float open) {
        this.left = left;
        open = end == null || !end.isFinite() ? 0 : clamp(open);
        trim = clamp(reach) * open;
        Matrix4f rest = new Matrix4f().translation(4.91f, 15.76f, 2.95f)
                .rotateY(-5 * DEG).translate(-4, -15.5f, -4);
        float scale = 1 - smooth(open / .43f);
        folded = scale < .005f ? null : mirror(new Matrix4f(rest).scaleAround(scale, 3.74f, 15.8f, 2.65f));
        if (open == 0) {
            arm = tip = null;
            return;
        }

        // 先按右翅求腕关节，左翅在绑定空间镜像。
        Vector3f shoulder = new Vector3f(6, 15.56f, -.42f);
        Vector3f delta = new Vector3f(left ? -end.x : end.x, end.y, Math.min(-3.5f, end.z)).sub(shoulder);
        float d = Math.min(24, delta.length());
        Vector3f n = delta.normalize();
        Vector3f target = new Vector3f(shoulder).fma(d, n);
        Vector3f out = new Vector3f(1, -.086f, .025f);
        out.fma(-out.dot(n), n).normalize();
        float excess = d - 13.98f;
        float stretch = 1 + (excess + (float) Math.hypot(excess, .45)) / 27.96f;
        float a = 6.7f * stretch, b = 9.36f * stretch;
        float along = (d * d + a * a - b * b) / (2 * d);
        float bend = (float) Math.sqrt(Math.max(0, a * a - along * along));
        Vector3f wrist = new Vector3f(shoulder).fma(along, n).fma(bend, out);
        Vector3f up = out.cross(n, new Vector3f()).mul(.9f).add(0, .1f, 0);
        Matrix4f inner = segment(shoulder, wrist, up, 6.25f, -.2f).translate(-3.65f, -16.6f, .36f);
        Matrix4f outer = segment(wrist, target, up, 8.39f, .06f).translate(-10.68f, -17.68f, .55f);
        if (open < 1) {
            // 折翼时沿体侧拢起羽片，与闭翼模型短暂搭接。
            float taper = (1.47f - 1.54f * smooth(open / .62f)) / 14;
            Matrix4f flat = rest.mul(new Matrix4f(
                    -taper, 0, -.373f, 0,
                    .88f, 0, 0, 0,
                    0, -.45f, 0, 0,
                    4.05f + 4 * taper - 17.03f * .88f, 16.455f, 4.809f, 1));
            float dz = -.27f * (float) Math.sin(Math.PI * open);
            inner.lerp(flat, 1 - open).translateLocal(0, 0, dz);
            outer.lerp(flat, 1 - open).translateLocal(0, 0, dz);
        }
        arm = mirror(inner);
        tip = mirror(outer);
    }

    Matrix4f transform(String boneName) {
        if (boneName.startsWith("L") != left) return null;
        return switch (boneName) {
            case "RClosedWing", "LClosedWing" -> folded;
            case "ROpendWing", "LOpendWing" -> arm;
            case "ROpendWing01", "LOpendWing01" -> tip;
            default -> null;
        };
    }

    private static Matrix4f segment(Vector3f start, Vector3f end, Vector3f up, float length, float roll) {
        Vector3f x = new Vector3f(end).sub(start).div(length);
        Vector3f y = x.cross(up, new Vector3f()).normalize();
        Vector3f z = x.cross(y, new Vector3f()).normalize();
        return new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0,
                start.x, start.y, start.z, 1).rotateX(roll);
    }

    private Matrix4f mirror(Matrix4f m) {
        return left ? m.scaleLocal(-1, 1, 1).scale(-1, 1, 1) : m;
    }

    private static float clamp(float f) { return Float.isFinite(f) ? Math.max(0, Math.min(1, f)) : 0; }

    private static float smooth(float t) {
        t = clamp(t);
        return t * t * (3 - 2 * t);
    }

    // 每片羽毛沿用原来的 UV，仅在递送时避开翼腕和下巴。
    private record Feather(Matrix4f shape, float fixed, float trim) {
        Feather(float x, float z, float yaw, float newYaw, float dx, float dy, float dz,
                float sx, float sz, float fixed, float trim) {
            this(adjust(x, z, yaw, newYaw, dx, dy, dz, sx, sz), fixed, trim);
        }

        private static Matrix4f adjust(float x, float z, float yaw, float newYaw, float dx, float dy, float dz,
                                       float sx, float sz) {
            float y = x == 4 ? 16 : 18;
            return new Matrix4f().translation(x, y, z).rotateZ(5 * DEG).rotateY(newYaw * DEG)
                    .translate(-x, -y, -z).translate(dx, dy, dz).scale(sx, 1, sz)
                    .translate(x, y, z).rotateY(-yaw * DEG).rotateZ(-5 * DEG).translate(-x, -y, -z);
        }
    }

    private static final Feather[] INNER = {
            new Feather(4, -1, 7.5f, 3, 1.9f - 3 * 8.68f / 9, 0, -1.6f + 2 * 2.6f / 3, 8.68f / 9, 2.6f / 3, 1.9f, .077f),
            new Feather(4, 1, 0, 0, -.11f, 0, 0, 1, 1, 2.85f, .03f),
            new Feather(4, 3, -17.5f, -4, 1.67f, 0, 0, 1, 1, 4.6f, .012f)
    };
    private static final Feather[] OUTER = {
            new Feather(12, -2, 7.5f, 4.5f, 0, 0, 0, 1, 1.37f / 2.5f, 18, 0),
            new Feather(10, 0, 0, 0, 0, .079f, 0, 1, 1, 19, .09f),
            new Feather(8, 2, -7.5f, -2, 0, .095f, -.12f, 1, 1, 17, .266f),
            new Feather(8, 4, -15, -6.5f, 0, -.114f, -.12f, 1, 1, 12, .534f)
    };

    Matrix4f feather(String boneName, int cubeIndex) {
        if (arm == null || boneName.startsWith("L") != left || !boneName.contains("OpendWing")) return null;
        Feather[] row = boneName.endsWith("01") ? OUTER : INNER;
        if (cubeIndex < 0 || cubeIndex >= row.length) return null;
        Feather part = row[cubeIndex];
        float amount = trim * part.trim;
        return mirror(new Matrix4f().translation(part.fixed * amount, 0, 0)
                .scale(1 - amount, 1, 1).mul(part.shape));
    }
}
