package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import org.joml.Matrix4d;
import org.joml.Vector3d;

/** 转向时短暂固定着地蹄，抬蹄后逐渐交给新步态。 */
final class PonyGaitFeet {
    private record Leg(String upper, String calf, String hoof, int side, boolean front) {}

    private static final Leg[] LEGS = {
            new Leg("LForeLeg", "LFrontCalf", "LFrontHoof", 1, true),
            new Leg("RForeLeg", "RFrontCalf", "RFrontHoof", -1, true),
            new Leg("LHindLeg", "LHindCalf", "LHindHoof", 1, false),
            new Leg("RHindLeg", "RHindCalf", "RHindHoof", -1, false)
    };

    private final Vector3d[] anchors = new Vector3d[LEGS.length];
    private final Matrix4d chain = new Matrix4d();
    private final Vector3d point = new Vector3d();

    private final float[] heights = new float[2], rises = new float[2];

    void begin(Map<String, float[]> pose, float yaw) {
        var body = body(pose);
        for (int i = 0; i < LEGS.length; i++) {
            planted(body, pose, LEGS[i]);
            anchors[i] = point.y < .18 ? new Vector3d(point).rotateY(Math.toRadians(yaw)) : null;
        }
    }

    void correct(Map<String, float[]> from, Map<String, float[]> to, Map<String, float[]> out,
                 float progress, float yaw, float dx, float dz, boolean walk, boolean sideToFront) {
        if (progress >= 1) return;
        float weight = smooth(progress);
        float release = 1 - smooth((progress - .20f) / .68f);
        float low = Float.POSITIVE_INFINITY, lowFrom = low, lowTo = low;
        var source = body(from);
        var target = body(to);
        var mixed = body(out);
        var inverse = new Matrix4d(mixed).invertAffine();
        for (int i = 0; i < LEGS.length; i++) {
            Leg leg = LEGS[i];
            planted(source, from, leg);
            float start = (float) point.y;
            planted(target, to, leg);
            lowFrom = Math.min(lowFrom, start);
            lowTo = Math.min(lowTo, (float) point.y);
            float height = start + weight * ((float) point.y - start);
            low = Math.min(low, height);
            if (sideToFront && leg.front) {
                var calf = out.get(leg.calf);
                var hoof = out.get(leg.hoof);
                float reach = 4 * weight * (1 - weight) * smooth((degrees(-calf[0]) - 27) / 15)
                        * smooth((degrees(-hoof[0]) - 18) / 9) * smooth((degrees(Math.abs(hoof[2])) - 1) / 7);
                calf[7] += .136f * reach;
            }
            planted(mixed, out, leg);
            float offsetY = height - (float) point.y;
            if (leg.front) {
                heights[i] = height;
                rises[i] = offsetY;
            }
            if (anchors[i] != null && release > 0) {
                double x = point.x, z = point.z;
                point.set(anchors[i]).add(dx, 0, dz).rotateY(Math.toRadians(-yaw));
                point.set(point.x - x, 0, point.z - z);
                float hold = release * (1 - smooth((height - .12f) / .54f));
                point.mul(hold / (float) Math.sqrt(1 + point.lengthSquared() / (1.35f * 1.35f)));
                // 限制向内滑动，避免左右蹄在交叉步时相撞。
                point.x = leg.side * Math.max(-.025f, leg.side * point.x);
            } else {
                point.zero();
            }
            point.y = offsetY;
            shift(inverse, out.get(leg.upper));
        }
        // 蹲行始终贴地，普通走路保留两段步态原有的腾空高度。
        float floor = walk ? lowFrom + weight * (lowTo - lowFrom) + .04f : .064f;
        out.get("Body")[4] -= Math.max(0, low - floor);
        if (walk) for (int i = 0; i < 2; i++) {
            if (rises[i] <= 0) continue;
            point.set(0, -Math.min(.6, rises[i] * .76) * smooth((heights[i] - low) / 1.5f), 0);
            shift(inverse, out.get(LEGS[i].upper));
        }
    }

    void brace(Map<String, float[]> from, Map<String, float[]> to, Map<String, float[]> out, float weight, boolean landing) {
        var source = body(from);
        var target = body(to);
        var mixed = body(out);
        var inverse = new Matrix4d(mixed).invertAffine();
        for (Leg leg : LEGS) {
            planted(source, from, leg);
            double height = point.y;
            planted(target, to, leg);
            height += (point.y - height) * weight;
            planted(mixed, out, leg);
            // 落地时先让小腿吸收部分下压，避免整条腿被抬出背部。
            if (landing && point.y < height) {
                float compression = (float) Math.min(.17, (height - point.y) / (leg.front ? 10 : 9));
                out.get(leg.calf)[7] *= 1 - compression;
                planted(mixed, out, leg);
            }
            point.set(0, height - point.y, 0);
            shift(inverse, out.get(leg.upper));
        }
    }

    private static float degrees(float angle) { return (float) Math.toDegrees(angle); }

    private void shift(Matrix4d inverse, float[] upper) {
        inverse.transformDirection(point);
        upper[3] += point.x;
        upper[4] += point.y;
        upper[5] += point.z;
    }

    // 混合不同来向的躲水动作后，让四只蹄子的枢轴留在原地。
    static void pinStanding(Map<String, float[]> pose) {
        if (!pose.containsKey("Body")) return;
        var body = new Matrix4d();
        joint(body, pose.get("Body"), 0, 14, 0);
        var chain = new Matrix4d();
        var point = new Vector3d();
        for (var leg : LEGS) {
            int s = leg.side;
            float x = s * (leg.front ? 2.5f : 3), y = leg.front ? 3 : 2, z = leg.front ? -5.5f : 8;
            float[] upper = pose.get(leg.upper), calf = pose.get(leg.calf), hoof = pose.get(leg.hoof);
            if (upper == null || calf == null || hoof == null) continue;
            joint(chain.set(body), upper, 3 * s, 13, leg.front ? -4 : s > 0 ? 6 : 5.5f);
            joint(chain, calf, x, leg.front ? 8 : 10, leg.front ? -4 : 7);
            chain.invertAffine().transformPosition(point.set(x, y, z));
            hoof[3] = (float) point.x - x;
            hoof[4] = (float) point.y - y;
            hoof[5] = (float) point.z - z;
        }
    }

    private static Matrix4d body(Map<String, float[]> pose) {
        var matrix = new Matrix4d().translation(0, .16f, 0);
        joint(matrix, pose.get("Body"), 0, 14, 0);
        return matrix;
    }

    private static void joint(Matrix4d matrix, float[] p, float x, float y, float z) {
        // 在模型坐标里还原 Gecko 旋转，X 镜像会反转 Y、Z 的旋向。
        matrix.translate(x + p[3], y + p[4], z + p[5]).rotateZYX(-p[2], -p[1], p[0])
                .scale(p[6], p[7], p[8]).translate(-x, -y, -z);
    }

    private void planted(Matrix4d body, Map<String, float[]> pose, Leg leg) {
        chain.set(body);
        int side = leg.side;
        if (leg.front) {
            joint(chain, pose.get(leg.upper), 3 * side, 13, -4);
            joint(chain, pose.get(leg.calf), 2.5f * side, 8, -4);
            joint(chain, pose.get(leg.hoof), 2.5f * side, 3, -5.5f);
            point.set(2.5f * side, 0, -3.5f);
        } else {
            joint(chain, pose.get(leg.upper), 3 * side, 13, side > 0 ? 6 : 5.5f);
            joint(chain, pose.get(leg.calf), 3 * side, 10, 7);
            joint(chain, pose.get(leg.hoof), 3 * side, 2, 8);
            point.set(2.9f * side, 0, 7.5f);
        }
        chain.transformPosition(point);
        // 4×3×4 蹄块取底面中心的水平位置和八个角中最低的高度。
        point.y += Math.min(0, 3 * chain.m11()) - 2 * (Math.abs(chain.m01()) + Math.abs(chain.m21()));
    }

    // 提前收势时，右前蹄留在原位，后蹄从实际滑到的位置收回。
    static void recover(Map<String, float[]> from, Map<String, float[]> mixed, Map<String, float[]> goal,
                        Map<String, float[]> base, float weight) {
        var body = new Matrix4d();
        if (!mixed.containsKey("Body")) return;
        joint(body, mixed.get("Body"), 0, 14, 0);
        for (int i = 1; i < LEGS.length; i++) {
            var leg = LEGS[i];
            if (!mixed.containsKey(leg.upper) || !mixed.containsKey(leg.calf) || !mixed.containsKey(leg.hoof)
                    || !base.keySet().containsAll(mixed.keySet())) continue;
            var parent = new Matrix4d(body);
            int side = leg.side;
            joint(parent, mixed.get(leg.upper), 3 * side, 13, leg.front ? -4 : side > 0 ? 6 : 5.5f);
            var chain = new Matrix4d(parent);
            Vector3d shift = new Vector3d();
            if (leg.front) {
                joint(chain, mixed.get(leg.calf), -2.5f, 8, -4);
                joint(chain, mixed.get(leg.hoof), -2.5f, 3, -5.5f);
                chain.transformPosition(shift.set(-2.5, 0, -3.5));
                shift.set(0, -shift.y, -3.5 - shift.z);
                parent.set(body);
            } else {
                joint(chain, mixed.get(leg.calf), 3 * side, 10, 7);
                double y = bottom(chain, 2.9 * side, 5.5, 4.5);
                joint(chain, mixed.get(leg.hoof), 3 * side, 2, 8);
                y = Math.min(y, bottom(chain, 2.9 * side, 1.5, 1.5));
                double start = hindZ(from, leg), reference = hindZ(base, leg), target = hindZ(goal, leg);
                double retract = Math.min(1, Math.max(0, (target - reference) / Math.max(.001, 7.5 - reference)));
                double z = start > reference ? start + (7.5 - start) * retract : start + weight * (target - start);
                shift.set(0, -y, z - chain.transformPosition(new Vector3d(2.9 * side, 1.5, 7.5)).z);
            }
            parent.invertAffine().transformDirection(shift);
            var p = mixed.get(leg.front ? leg.upper : leg.calf);
            p[3] += shift.x;
            p[4] += shift.y;
            p[5] += shift.z;
        }
    }

    private static double bottom(Matrix4d chain, double x, double y, double halfHeight) {
        return chain.transformPosition(new Vector3d(x, y, 7.5)).y - halfHeight * Math.abs(chain.m11())
                - 2 * (Math.abs(chain.m01()) + Math.abs(chain.m21()));
    }

    private static double hindZ(Map<String, float[]> pose, Leg leg) {
        var chain = new Matrix4d();
        int side = leg.side;
        joint(chain, pose.get("Body"), 0, 14, 0);
        joint(chain, pose.get(leg.upper), 3 * side, 13, side > 0 ? 6 : 5.5f);
        joint(chain, pose.get(leg.calf), 3 * side, 10, 7);
        joint(chain, pose.get(leg.hoof), 3 * side, 2, 8);
        return chain.transformPosition(new Vector3d(2.9 * side, 1.5, 7.5)).z;
    }

    private static float smooth(float t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }
}
