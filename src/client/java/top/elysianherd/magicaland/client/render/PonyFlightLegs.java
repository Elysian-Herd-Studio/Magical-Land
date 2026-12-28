package top.elysianherd.magicaland.client.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;

/** 在 Body 的模型像素坐标中按方块接缝定位三段前腿和持物点。 */
final class PonyFlightLegs {
    private static final float DEG = (float) (Math.PI / 180);
    private final Arm left, right;
    private final Vector3f center;

    private record Arm(Matrix4f upper, Matrix4f calf, Matrix4f hoof, Vector3f palm) {}

    PonyFlightLegs(boolean wings, float wave, float u, float half, float free, float up,
                   float reach, float dx, float dy, PonySprintCarry.Pose sprint) {
        var pose = new Grip(wings, wave, u, half, free, up, reach, dx, dy);
        left = pose.arm(true, sprint);
        right = pose.arm(false, sprint);
        center = new Vector3f(left.palm).lerp(right.palm, .5f);
    }

    private PonyFlightLegs(boolean leftHand, Arm support, Arm spare) {
        left = leftHand ? support : spare;
        right = leftHand ? spare : support;
        center = support.palm;
    }

    private record Grip(boolean wings, float wave, float u, float half, float free, float up,
                        float reach, float dx, float dy) {
        Arm arm(boolean left, PonySprintCarry.Pose sprint) {
            float swing = wings ? wave : 0;
            float bend = (float) Math.sin(u * Math.PI);
            float a0 = (wings ? -68 : -53) - (left ? 4 : 0) + .57f * swing;
            float b0 = (wings ? 9 : 21) - (left ? 1 : 0) + .51f * swing;
            float a = lerp(left ? 5 : 2.5f, lerp(a0, (left ? -72.0955f : -77) - 44 * up, u) + 3 * bend, reach);
            float b = reach * lerp(b0, (left ? -147 : -150) - 1.8f * up, u);
            float c = reach * lerp(b0 + (left ? 34 : 28), (left ? 55 : 43) - 5.8f * up, u);
            float upper = 5 + reach * (.66f - 1.47f * bend - .04f * up);
            float lower = 5 + reach * (.92f + .1f * (1 - smooth(u, .32f, .76f))
                    + smooth(u, .54f, 1) * (left ? 1.25f : .94f) + .90f * up - .69f * bend);
            float x = lerp(2.75f, 2 + half - .062f + free * (left ? 1.05f : .92f), reach);
            float y = lerp(13, 12.09f + .91f * u + 1.08f * bend, reach);
            float z = -3.5f - reach * (1.23f + .32f * bend + .08f * up);
            var shoulder = new Vector3f((left ? -x : x) + dx, y + dy, z);
            float side = left ? -1 : 1;
            if (sprint.weight() == 0) return solve(side * 2.5f, shoulder, a, b, c, upper, lower);
            float high = smooth(u, .56f, 1) * sprint.dash() * sprint.weight();
            boolean block = half > 1;
            shoulder.y += (block ? .82f * smooth(u, .72f, 1) * sprint.weight() : 0) - .66f * high;
            a += 4.5f * high;
            b += 10.4f * high;
            c += 9 * high;
            lower -= .60f * high;
            if (sprint.release() <= 0) return solve(side * 2.5f, shoulder, a, b, c, upper, lower);

            var target = left ? LEFT : RIGHT;
            float extend = sprint.extend(), flare = sprint.release() * (1 - extend);
            shoulder.lerp(target.shoulder, extend).add(side * flare * (block ? .38f : .45f), 0, 0);
            var arm = solve(side * 2.5f, shoulder, lerp(a, target.a, extend), lerp(b, target.b, extend),
                    lerp(c, target.c, extend), lerp(upper, left ? 5.30f : 5.17f, extend), lerp(lower, 4.84f, extend));
            var turn = new Matrix4f().translation(shoulder).rotateZ(target.roll * extend * DEG)
                    .rotateY((-target.yaw * extend - side * flare * (block ? 5.1f : 6.8f)) * DEG)
                    .translate(-shoulder.x, -shoulder.y, -shoulder.z);
            float finish = smooth(extend, .57f, 1);
            arm.upper.mulLocal(turn).lerp(target.upper, finish);
            arm.calf.mulLocal(turn).lerp(target.calf, finish);
            arm.hoof.mulLocal(turn).lerp(target.hoof, finish);
            return arm;
        }
    }

    // elytra_fly 的固定前腿姿势。蹄块绕自身中心翻半圈，避免交接时反向扭转。
    private static final Extended LEFT = new Extended(-1, -94.93623f, -8.55346f, -16.81028f, 10, -2.5f);
    private static final Extended RIGHT = new Extended(1, -90, 7.5f, 15, 5, 0);

    private static final class Extended {
        final float a, b, c, yaw, roll;
        final Vector3f shoulder;
        final Matrix4f upper, calf, hoof;

        Extended(float side, float pitch, float yaw, float roll, float knee, float ankle) {
            this.yaw = yaw;
            this.roll = roll;
            a = pitch;
            b = pitch + knee;
            c = b + ankle + 180;
            float x = side * 2.5f;
            upper = new Matrix4f().translation(side * 3, 13, -4).rotateZYX(roll * DEG, -yaw * DEG, -pitch * DEG)
                    .translate(-side * 3, -13, 4);
            shoulder = upper.transformPosition(new Vector3f(x, 13, -3.5f));
            calf = new Matrix4f(upper).translate(x, 8, -4).rotateX(-knee * DEG).translate(-x, -8, 4);
            hoof = new Matrix4f(calf).translate(x, 3, -5.5f).rotateX(-ankle * DEG).translate(-x, -3, 5.5f)
                    .translate(0, 3, -7).scale(1, -1, -1);
        }
    }

    private static Arm solve(float x, Vector3f shoulder, float a, float b, float c, float upper, float lower) {
        // 共用弯折外侧的棱，直腿附近平滑换边。
        float edge = -2 * Math.max(-1, Math.min(1, (b - a) / 3));
        var elbow = new Vector3f(shoulder).fma(upper + .08f * smooth(Math.abs(b - a), .15f, 2), down(a))
                .fma(edge, normal(a).sub(normal(b)));
        var palm = new Vector3f(elbow).fma(lower + .08f, down(b));

        // 蹄块截面为 3 × 4，翻折到侧面时连续交换贴合边。
        float sin = (float) Math.sin((c - b) * DEG), cos = (float) Math.cos((c - b) * DEG);
        float turn = Math.abs(sin), tilt = Math.abs(cos);
        float swap = smooth(turn, .49f, .654f);
        float half = lerp(1.5f, 2 * turn, swap);
        float depth = lerp(2, 2 * tilt, swap * (1 - smooth(turn, .66f, .99f)));
        float side = turn < .66f ? 1 : -1;
        var axis = down(c);
        palm.fma(side * (half - 2 * turn) * Math.signum(cos), axis)
                .fma(side * (depth - 2 * tilt) * Math.signum(sin), normal(c));
        var wrist = new Vector3f(palm).fma(-half, axis);
        return new Arm(section(shoulder, x, 13, a, (upper + .08f) / 6, 1),
                section(elbow, x, 8, b, (lower + .08f) / 6, 1),
                section(wrist, x, 3, c, 2 * half / 3, .5f * depth), palm);
    }

    private static Matrix4f section(Vector3f anchor, float x, float y, float angle, float sy, float sz) {
        float sin = (float) Math.sin(angle * DEG), cos = (float) Math.cos(angle * DEG);
        return new Matrix4f().translation(anchor).m11(cos * sy).m12(-sin * sy).m21(sin * sz).m22(cos * sz)
                .translate(-x, -y, 3.5f);
    }

    static PonyFlightLegs scope(boolean wings, float wave, boolean left, float u, float nod,
                                float scale, Vector3f eye) {
        float side = left ? -1 : 1, x = side * 2.5f;
        var shoulder = new Vector3f(side * 3.46f, 13.72f, -3.1f);
        var edge = new Vector3f(side * 3.46f, 16.625f, -13.54f);
        var shift = new Vector3f(eye).add(contact(side, 1, nod, scale))
                .sub(raise(shoulder, side, 1).transformPosition(new Vector3f(edge)));
        var lift = raise(shoulder, side, u).translateLocal(shift.mul(u))
                .translateLocal(0, 0, -.82f * 4 * u * (1 - u));

        // 以上臂和小腿相接的外棱为轴，举镜时肩部仍贴住身体。
        float b = -133.4f;
        var corner = new Vector3f(edge).sub(0, 3, 0);
        var elbow = new Vector3f(corner).fma(-6, down(b));
        var delta = new Vector3f(elbow).sub(shoulder);
        float length = (float) Math.sqrt(delta.lengthSquared() - 4);
        float a = (float) Math.toDegrees(Math.atan2(delta.z, -delta.y) - Math.atan2(2, length)) - 22 * u;
        var joint = new Vector3f(elbow).fma(-2, normal(a));
        var upper = new Matrix4f(lift).mul(section(joint, x, 7, a, .985f + .22f * u, 1));
        var calf = new Matrix4f(lift).mul(section(elbow.fma(-2, normal(b)), x, 8, b, 1, 1));
        var hoof = new Matrix4f(lift).translate(corner.add(0, 0, 2)).rotateX((float) Math.PI).translate(-x, -3, 3.5f);
        var item = lift.transformPosition(edge).sub(contact(side, u, nod, scale));
        var spare = new Grip(wings, wave, 0, .225f, 1, 0, 1, 0, 0).arm(!left, PonySprintCarry.Pose.NONE);
        return new PonyFlightLegs(left, new Arm(upper, calf, hoof, item), spare);
    }

    private static Matrix4f raise(Vector3f shoulder, float side, float u) {
        return new Matrix4f().translation(shoulder).rotateY(side * 5 * u * DEG).rotateX(28 * u * DEG)
                .translate(-shoulder.x, -shoulder.y, -shoulder.z);
    }

    private static Vector3f contact(float side, float u, float nod, float scale) {
        float x = 1.43f * u - .52f * u * u * (1 - u);
        return new Vector3f(side * x, -1.1f * scale + .108f, (-6.1f + .78f * u) * scale).rotateX(-u * nod * DEG);
    }

    private static Vector3f down(float angle) {
        return new Vector3f(0, -(float) Math.cos(angle * DEG), (float) Math.sin(angle * DEG));
    }

    private static Vector3f normal(float angle) {
        return new Vector3f(0, (float) Math.sin(angle * DEG), (float) Math.cos(angle * DEG));
    }

    private static float lerp(float a, float b, float u) { return a + (b - a) * u; }

    private static float smooth(float x, float a, float b) {
        float t = Math.max(0, Math.min(1, (x - a) / (b - a)));
        return t * t * (3 - 2 * t);
    }

    void rotate(Matrix4f turn) {
        rotate(left, turn);
        rotate(right, turn);
        turn.transformPosition(center);
    }

    private static void rotate(Arm arm, Matrix4f turn) {
        arm.upper.mulLocal(turn);
        arm.calf.mulLocal(turn);
        arm.hoof.mulLocal(turn);
    }

    Vector3f center() { return center; }

    Matrix4f transform(String name) {
        return switch (name) {
            case "LForeLeg" -> left.upper;
            case "RForeLeg" -> right.upper;
            case "LFrontCalf" -> left.calf;
            case "RFrontCalf" -> right.calf;
            case "LFrontHoof" -> left.hoof;
            case "RFrontHoof" -> right.hoof;
            default -> null;
        };
    }
}
