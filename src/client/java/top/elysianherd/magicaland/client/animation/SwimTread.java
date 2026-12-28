package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.core.animation.Animation;

import static top.elysianherd.magicaland.client.animation.PonyDirectionalGait.smooth;

final class SwimTread {
    private static final float RAD = (float) (Math.PI / 180);
    private int backing, glanceSide;
    private double phase = 3.0 / 27, step = 1.0 / 32;
    private float cadence = 1f / 32, tailSpeed;
    private Sway previous = new Sway(), current = new Sway();

    private static final class Sway {
        float attention, gaze, follow, lag, eyes, look, neck, lookLag;
        float lean, sideLag, turn, shoulder, tail;
    }

    void tick(float forward, float left, float turn, float high, float urgency) {
        // 停下、前游和横游分别用 32、18 和 27 刻划一轮。换向时保留同一条腿的划水进度。
        float motion = smooth((float) Math.sqrt(forward * forward + left * left + turn * turn));
        float drive = Math.max(0, forward) / Math.max(1, Math.abs(forward) + .71f * Math.abs(left) + .56f * Math.abs(turn));
        float rate = mix(1f / 32, mix(1f / 27, 1f / 18, drive), motion);
        cadence = mix(cadence, rate, .35f);
        phase = (phase + step) % 12;
        step = mix(cadence, 1f / 27, smooth(high)) * (1 + .48f * urgency);

        backing = forward < -.15f ? backing + 1 : 0;
        int elapsed = (backing - 19) % 87;
        if (elapsed == 0) {
            glanceSide = Math.abs(left) > .15f ? (left > 0 ? 1 : -1) : (backing / 87 % 2 == 0 ? 1 : -1);
        }
        if (backing == 0 || Math.abs(turn) > .12f || left * glanceSide < -.15f) glanceSide = 0;
        float focus = glanceSide * (smooth(elapsed / 1.75f) - smooth((elapsed - 24.75f) / 3));
        float glance = glanceSide * (smooth((elapsed - 1.5f) / 6.25f) - smooth((elapsed - 26) / 8.75f));
        Sway p = current, q = previous;
        previous = p;
        current = q;
        q.attention = mix(p.attention, focus, .76f);
        q.gaze = mix(p.gaze, glance, glanceSide == 0 ? .292f : .449f);
        q.follow = mix(p.follow, q.gaze, .397f);
        q.lag = mix(p.lag, q.follow, .341f);
        q.eyes = mix(p.eyes, .50f * left + 1.03f * turn, .77f);
        q.look = mix(p.look, .353f * left + turn, .491f);
        q.neck = mix(p.neck, q.look, .445f);
        q.lookLag = mix(p.lookLag, q.neck, .33f);
        q.lean = mix(p.lean, left, .203f);
        q.sideLag = mix(p.sideLag, q.lean, .355f);
        q.turn = mix(p.turn, turn, .19f);
        q.shoulder = mix(p.shoulder, q.turn, .445f);
        float sway = MathHelper.clamp(.79f * q.turn - .6f * q.lean, -1.12f, 1.12f);
        tailSpeed += ((sway - p.tail) * 123 - 14 * tailSpeed) / 20;
        q.tail = p.tail + tailSpeed / 20;
    }

    Map<String, float[]> sample(Function<String, Animation> clip, double ageTicks,
                                float forward, float left, float turn, float high) {
        float partial = (float) (ageTicks - Math.floor(ageTicks));
        double beat = phase + step * partial;
        float side = Math.abs(left), pivot = Math.abs(turn), straight = Math.abs(forward);
        float moving = smooth(1.14f * (float) Math.sqrt(side * side + pivot * pivot + straight * straight));
        float line = moving * straight / Math.max(.00001f, straight + side * .71f + pivot * .56f);
        float turning = (moving - line) * pivot / Math.max(.00001f, side + pivot);
        float sliding = moving - line - turning;
        float rise = smooth(high);
        float low = 1 - rise;
        double time = (beat % 1) * 27;
        // 侧划片段从收蹄开始，低位踩水和前游的同一姿势在第 0.58 圈。
        double lake = beat + .58;
        var blend = new Blend(clip);
        blend.add("lake_rest", lake * 32 % 96, low * (1 - moving));
        blend.add("surge_press", time, rise * (1 - moving));
        if (forward > 0) {
            blend.add("lake_stroke", lake * 18 % 72, low * line);
            blend.add("surge_drive", time, rise * line);
        } else {
            blend.add("rev_low", time, low * line);
            blend.add("rev_high", time, rise * line);
        }
        blend.add(left > 0 ? "eddy_low_side_left" : "eddy_low_side_right", time, low * sliding);
        blend.add(left > 0 ? "eddy_high_side_left" : "eddy_high_side_right", time, rise * sliding);
        blend.add(turn > 0 ? "eddy_low_turn_left" : "eddy_low_turn_right", time, low * turning);
        blend.add(turn > 0 ? "eddy_high_turn_left" : "eddy_high_turn_right", time, rise * turning);
        var pose = blend.pose;
        if (pose == null) return null;
        // 前游收腿幅度更大，多让半格，避免后小腿扫入腹部。
        float drop = low * (1.17f * (1 - moving) + (forward > 0 ? 1.74f * line : 0));
        if (pose.containsKey("LHindLeg")) pose.get("LHindLeg")[4] -= drop;
        if (pose.containsKey("RHindLeg")) pose.get("RHindLeg")[4] -= drop;
        float bob = .15f * low * (sliding + turning + (forward < 0 ? line : 0)) * (float) Math.sin(4 * Math.PI * beat + .11);
        float bank = Math.signum(left) * sliding * 5.3f + Math.signum(turn) * turning * 4.15f;
        steer(pose, partial, left, turn, bank, bob);
        return pose;
    }

    private void steer(Map<String, float[]> pose, float f, float side, float twist, float bank, float bob) {
        Sway p = previous, q = current;
        float gaze = mix(p.gaze, q.gaze, f), follow = mix(p.follow, q.follow, f), lag = mix(p.lag, q.lag, f);
        float look = mix(p.look, q.look, f), neck = mix(p.neck, q.neck, f), delayed = mix(p.lookLag, q.lookLag, f);
        float lean = mix(p.lean, q.lean, f), turn = mix(p.turn, q.turn, f), shoulder = mix(p.shoulder, q.shoulder, f);
        float swing = look - delayed, reach = gaze - lag;
        float roll = MathHelper.clamp(lean + .68f * turn, -1.21f, 1.21f) * 4.96f + 1.97f * lag - bank;
        var body = pose.get("Body");
        if (body != null) {
            body[2] += RAD * roll;
            body[1] += RAD * (2.9f * (twist - shoulder) + .93f * side + 2.65f * lag);
            body[3] += .21f * (side - mix(p.sideLag, q.sideLag, f));
            body[4] += bob;
        }
        var throat = pose.get("Neck");
        if (throat != null) {
            throat[1] += RAD * (21 * follow + MathHelper.clamp(7.9f * neck + 4.1f * (neck - shoulder), -12.5f, 12.5f));
            throat[2] -= RAD * .37f * roll;
        }
        var head = pose.get("Head");
        if (head != null) {
            head[0] -= RAD * (2.85f * Math.abs(gaze) - 3.95f * Math.abs(reach) - 2.32f * Math.abs(swing));
            head[1] += RAD * (48 * gaze + 8.2f * reach + MathHelper.clamp(18.5f * look + 9.2f * swing + 3.1f * (side - lean), -29, 29));
            head[2] += RAD * (-.55f * roll + 5.3f * gaze + 1.71f * swing);
        }
        float attention = mix(p.attention, q.attention, f), eyes = mix(p.eyes, q.eyes, f);
        float focus = MathHelper.clamp(.343f * attention + .11f * (attention - follow) + .29f * eyes + .14f * (eyes - neck), -.345f, .345f);
        for (int s = 1; s >= -1; s -= 2) {
            var ear = pose.get(s == 1 ? "LeftEar" : "RightEar");
            if (ear != null) {
                ear[0] -= RAD * (6.3f * s * (swing + 1.22f * reach) - 3.2f * Math.abs(turn));
                ear[1] -= RAD * (3.8f * neck + 6.2f * follow);
                ear[2] += RAD * (4.38f * delayed + 5.26f * lag + 1.75f * turn);
            }
            var eye = pose.get(s == 1 ? "leye" : "reye");
            if (eye != null) eye[3] += focus;
        }
        mane(pose.get("FrontMane"), (swing + 1.05f * reach) * .21f);
        mane(pose.get("BackMane"), (swing + 1.05f * reach) * .7f);
        var tail = pose.get("Tail");
        if (tail != null) {
            float drift = mix(p.tail, q.tail, f);
            tail[0] -= RAD * 2.36f * Math.abs(drift);
            tail[1] -= RAD * (17 * drift + 2.48f * (turn - drift));
            tail[2] += RAD * (3.12f * drift - 1.06f * lean);
        }
    }

    private static void mane(float[] hair, float sway) {
        if (hair == null) return;
        hair[1] -= RAD * 4.21f * sway;
        hair[2] -= RAD * 2.24f * sway;
    }

    private static float mix(float a, float b, float weight) {
        return a + (b - a) * weight;
    }

    // 一帧只分配一份骨骼姿势，其他方向逐骨采样后直接混入。
    private static final class Blend {
        private final Function<String, Animation> clip;
        private final float[] sample = new float[9];
        private Map<String, float[]> pose;
        private float total;

        Blend(Function<String, Animation> clip) { this.clip = clip; }

        void add(String name, double time, float weight) {
            if (weight < .0005f) return;
            Animation animation = clip.apply(name);
            if (animation == null) return;
            total += weight;
            if (pose == null) {
                pose = PonyReactionPose.sample(animation, time);
                return;
            }
            float share = weight / total;
            for (var bone : animation.boneAnimations()) {
                var target = pose.get(bone.boneName());
                if (target == null) continue;
                PonyGaitTurn.sample(sample, 0, bone.rotationKeyFrames(), time);
                PonyGaitTurn.sample(sample, 3, bone.positionKeyFrames(), time);
                PonyGaitTurn.sample(sample, 6, bone.scaleKeyFrames(), time);
                for (int i = 0; i < target.length; i++) target[i] = mix(target[i], sample[i], share);
            }
        }
    }
}
