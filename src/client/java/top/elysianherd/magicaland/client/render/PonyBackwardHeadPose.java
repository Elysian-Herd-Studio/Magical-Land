package top.elysianherd.magicaland.client.render;

import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import top.elysianherd.magicaland.client.animation.PonyBackwardLook;
import top.elysianherd.magicaland.client.animation.PonyDirectionalGait;

final class PonyBackwardHeadPose {
    private static final float DEG = (float) (Math.PI / 180);
    private static final double LAG = 1.8, CONFIRM = 3.1, SWAP = 12.6;
    // 作者回望第一帧决定头颈合计的转向上限。
    private static final Rotation NECK = degrees(-12.49105f, 42.50216f, .01324f);
    private static final Rotation HEAD = degrees(97.27481f, 69.8507f, 96.83392f);
    private static final float LIMIT = yaw(new Matrix3f().set(NECK.quat().mul(HEAD.quat())));

    record Rotation(float x, float y, float z) {
        Quaternionf quat() { return new Quaternionf().rotationZYX(z, y, x); }
        Rotation add(Rotation r) { return new Rotation(x + r.x, y + r.y, z + r.z); }
        Rotation view(PonyHeadLookMath.Rotation view) { return new Rotation(x + view.pitch(), y + view.yaw(), z); }
        Rotation turn(float side, float factor, float dip) {
            var q = new Quaternionf().slerp(new Quaternionf().rotationZYX(z * side, y * side, x), factor);
            return angles(q.rotateX(-dip * DEG));
        }
    }

    record Rotations(Rotation neck, Rotation head) {}
    record Pose(Rotations rotations, float neckX, float neckZ, float eyes) {}
    private Object owner;
    private double lastTick = Double.NaN, swappedAt;
    private float previousYaw, filtered, side;

    Pose sample(Object player, GeoBone neck, GeoBone head, PonyBackwardLook.Frame frame,
                PonyHeadLookMath.Rotation view, PonyDirectionalGait.Turn turn, double ticks) {
        boolean fresh = player != owner || !Double.isFinite(lastTick) || ticks < lastTick;
        owner = player;
        if (!frame.active()) {
            lastTick = Double.NaN;
            return null;
        }
        if (fresh) {
            filtered = turn.yaw();
            side = 1;
            swappedAt = Double.NEGATIVE_INFINITY;
        } else if (ticks > lastTick) {
            double rate = (ticks - lastTick) / LAG;
            double decay = Math.exp(-rate);
            filtered = (float) (turn.yaw() + (filtered - previousYaw) * decay
                    - (turn.yaw() - previousYaw) * (1 - decay) / rate);
        }
        previousYaw = turn.yaw();
        lastTick = ticks;
        boolean returning = frame.phase() == PonyBackwardLook.Phase.RETURNING;
        if (!returning && turn.target() * side < 0) {
            double start = Math.max(Math.max(turn.since(), ticks - frame.elapsed()), swappedAt + SWAP);
            if (ticks >= start + CONFIRM) {
                swappedAt = start + CONFIRM;
                side = -side;
            }
        }

        var gait = new Rotations(current(neck), current(head));
        var base = new Rotations(gait.neck, gait.head.view(view));
        if (frame.amount() == 0) return new Pose(base, 0, 0, Float.NaN);

        float swap = smooth((ticks - swappedAt) / SWAP);
        float relative = side * (2 * swap - 1);
        float sign = relative < 0 ? -1 : 1;
        float aligned = smooth(sign * filtered / 45);
        float lag = clamp(sign * (filtered - turn.yaw()), -35, 20);
        float factor = clamp((lerp(120, LIMIT, aligned) + lag) / LIMIT, 0, 1) * Math.abs(relative);
        float dip = (float) Math.sin(swap * Math.PI);
        dip *= dip;
        var target = new Rotations(initial(neck).add(NECK.turn(sign, factor, 3 * dip)),
                initial(head).add(HEAD.turn(sign, factor, 4 * dip)));
        float amount = frame.amount();
        var result = balance(blend(base, target, amount), gait, amount, dip);
        return seat(neck, result, amount, amount * relative * (1 - aligned));
    }

    private static Rotations balance(Rotations pose, Rotations gait, float amount, float dip) {
        var face = new Matrix3f().set(pose.neck.quat().mul(pose.head.quat()));
        float yaw = yaw(face);
        float weight = smooth(amount) * lerp(smooth((Math.abs(yaw) - 5) / 82), 1, smooth(dip / .28));
        if (weight < 1e-7f) return pose;
        float reach = yaw / LIMIT;
        var lift = new Rotation(gait.neck.x * .38f, 0, gait.neck.z * .35f);
        var neck = blend(pose.neck, degrees(2.5f * dip + 7 * reach * reach, 47 * reach, 0).add(lift), weight);
        float down = (float) Math.asin(clamp(face.m21(), -1, 1));
        float roll = (float) Math.atan2(face.m01(), face.m11());
        // 先定整张脸的朝向，再扣除脖子的旋转。
        var head = neck.quat().conjugate().rotateY(-yaw * DEG)
                .rotateX(-lerp(down, (2.3f + 4.7f * dip) * DEG - gait.head.x * .23f, weight))
                .rotateZ(lerp(roll, 3.5f * reach * DEG + gait.head.z * .30f, weight));
        return new Rotations(neck, angles(head));
    }

    static void detail(GeoBone bone, PonyBackwardLook.Frame frame) {
        float x = bone.getRotX(), y = bone.getRotY(), z = bone.getRotZ();
        switch (bone.getName()) {
            case "LeftEar" -> bone.updateRotation(x, y - 12 * DEG * frame.perk(), z);
            case "RightEar" -> bone.updateRotation(x, y, z - 9 * DEG * frame.perk());
            case "FrontMane", "BackMane" -> {
                if (frame.maneSwing() == 0) return;
                // 围绕发根摆动，保持头顶接缝的位置。
                float depth = "FrontMane".equals(bone.getName()) ? -2.5f : 2.5f;
                float yaw = y + frame.maneSwing();
                var anchor = new Vector3f(0, 9, depth);
                var delta = new Quaternionf().rotationZYX(-z, -y, x).transform(new Vector3f(anchor))
                        .sub(new Quaternionf().rotationZYX(-z, -yaw, x).transform(anchor));
                bone.updatePosition(bone.getPosX() + delta.x, bone.getPosY() + delta.y, bone.getPosZ() + delta.z);
                bone.updateRotation(x, yaw, z);
            }
        }
    }

    private static Pose seat(GeoBone neck, Rotations pose, float amount, float eyes) {
        var r = new Matrix3f().set(pose.neck.quat());
        if (r.m11() < .5f) return new Pose(pose, 0, 0, eyes);
        float lo = Float.POSITIVE_INFINITY, hi = Float.NEGATIVE_INFINITY, front = Float.POSITIVE_INFINITY;
        // 检查颈根四角和它们与肩面相交的位置。模型局部 X 与 Gecko 的 X 相反。
        for (int i = 0; i < 4; i++) {
            float x = ((i & 1) == 0 ? -3 : 3) * neck.getScaleX();
            float z = ((i & 2) == 0 ? -3.8f : 1.2f) * neck.getScaleZ();
            float px = -(r.m00() * x + r.m20() * z);
            float py = r.m01() * x + r.m21() * z;
            float pz = r.m02() * x + r.m22() * z;
            float rise = Math.max(0, (1 - neck.getPosY() - py) / r.m11());
            lo = Math.min(lo, px + Math.min(0, -r.m10() * rise));
            hi = Math.max(hi, px + Math.max(0, -r.m10() * rise));
            front = Math.min(front, pz + Math.min(0, r.m12() * rise));
        }
        float pad = Math.min(.04f, (8 - hi + lo) * .48f);
        float min = -4 - lo - neck.getPosX() + pad, max = 4 - hi - neck.getPosX() - pad;
        float fade = smooth(amount / .08);
        float dx = clamp(ease(min) - ease(-max), min, max);
        return new Pose(pose, fade * dx, fade * ease(-3.96f - front - neck.getPosZ()), eyes);
    }

    private static float ease(float v) {
        return v < -.19f ? 0 : v > .19f ? v : (v + .19f) * (v + .19f) / .76f;
    }

    private static float yaw(Matrix3f rotation) {
        return (float) Math.atan2(-rotation.m20(), rotation.m22()) / DEG;
    }

    private static Rotation current(GeoBone bone) {
        return new Rotation(bone.getRotX(), bone.getRotY(), bone.getRotZ());
    }

    private static Rotation initial(GeoBone bone) {
        var snapshot = bone.getInitialSnapshot();
        return snapshot == null ? new Rotation(0, 0, 0)
                : new Rotation(snapshot.getRotX(), snapshot.getRotY(), snapshot.getRotZ());
    }

    private static Rotation degrees(float x, float y, float z) {
        return new Rotation(-x * DEG, -y * DEG, z * DEG);
    }

    private static Rotations blend(Rotations from, Rotations to, float amount) {
        return new Rotations(blend(from.neck, to.neck, amount), blend(from.head, to.head, amount));
    }

    private static Rotation blend(Rotation from, Rotation to, float amount) {
        if (amount <= 0) return from;
        if (amount >= 1) return to;
        return angles(from.quat().slerp(to.quat(), amount));
    }

    private static Rotation angles(Quaternionf q) {
        var r = new Matrix3f().set(q.normalize());
        return new Rotation((float) Math.atan2(r.m12(), r.m22()),
                (float) Math.atan2(-r.m02(), Math.hypot(r.m00(), r.m01())),
                (float) Math.atan2(r.m01(), r.m00()));
    }

    private static float smooth(double amount) {
        double t = Math.max(0, Math.min(1, amount));
        return (float) (t * t * (3 - 2 * t));
    }

    private static float lerp(float a, float b, float t) { return a + (b - a) * t; }
    private static float clamp(float v, float min, float max) { return Math.max(min, Math.min(max, v)); }
}
