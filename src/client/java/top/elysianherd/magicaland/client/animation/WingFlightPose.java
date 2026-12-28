package top.elysianherd.magicaland.client.animation;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.keyframe.BoneAnimationQueue;
import software.bernie.geckolib.core.state.BoneSnapshot;

final class WingFlightPose {
    private Map<String, float[]> previous, start;
    private int segment;

    void reset() { previous = start = null; }

    void apply(WingFlightMotion.Frame frame, Function<String, Animation> clip, Map<String, BoneSnapshot> snapshots,
               Map<String, BoneAnimationQueue> queues) {
        var pose = PonyReactionPose.sample(clip.apply(frame.clip()), frame.time());
        if (pose == null) return;
        if (frame.clip().equals("wing_hover") || frame.clip().equals("wing_cruise")) {
            double phase = frame.time();
            layer(pose, clip, "wing_back", phase, 24, 24, 10, frame.back(), false);
            layer(pose, clip, "wing_strafe", phase, frame.side() > 0 ? 18 : 53, 12, 3,
                    Math.abs(frame.side()), false);
            layer(pose, clip, "wing_pivot", phase, 51, 12, 6, Math.abs(frame.turn()), frame.turn() < 0);
        }

        alignShoulder(pose.get("LOpendWing"), 1);
        alignShoulder(pose.get("ROpendWing"), -1);
        if (segment != frame.start() || previous == null) {
            start = previous == null ? PonyGaitTurn.captureBrake(snapshots) : previous;
            segment = frame.start();
        }
        if (frame.blend() < 1 && start != null) pose.putAll(PonyGaitTurn.blend(start, pose, frame.blend()));
        else start = null;

        // 仅在左右翼根切换显隐，持物交接可单独接管一侧翅膀。
        boolean folded = frame.clip().equals("wing_launch") && frame.time() < 1;
        scale(pose, "Opend", 1);
        scale(pose, "Closed", 1);
        scale(pose, "LClosedWing", folded ? 1 : 0);
        scale(pose, "RClosedWing", folded ? 1 : 0);
        if (folded) {
            scale(pose, "LOpendWing", 0);
            scale(pose, "ROpendWing", 0);
        }
        previous = pose;
        PonyGaitTurn.write(pose, queues);
    }

    private static void alignShoulder(float[] wing, int side) {
        if (wing == null) return;
        // 翼根下移半格，下拍时按内角抬起的幅度再让开背部。
        float down = MathHelper.clamp((1 + side * wing[2] - wing[0]) * .5f, 0f, 1f);
        wing[4] -= .5f + .95f * down * down * (3 - 2 * down);
        float travel = wing[5] - 1.25f;
        if (travel > 0) wing[5] = 1.25f + travel / (1 + travel);
    }

    private static void scale(Map<String, float[]> pose, String bone, float value) {
        var p = pose.get(bone);
        if (p != null) Arrays.fill(p, 6, 9, value);
    }

    // 保持同一拍翼相位，只叠加持续动作相对悬停的差值。循环交界处重叠采样。
    private static void layer(Map<String, float[]> pose, Function<String, Animation> clip, String name,
                              double phase, int begin, int period, int overlap, float weight, boolean mirror) {
        if (weight <= 0) return;
        double t = phase - begin;
        t -= period * Math.floor(t / period);
        float u = (float) Math.min(1, t / overlap);
        u = u * u * (3 - 2 * u);
        var action = clip.apply(name);
        var idle = clip.apply("wing_hover");
        if (action == null || idle == null) return;
        add(pose, action, idle, begin + t, weight * u, mirror);
        if (u < 1) add(pose, action, idle, begin + t + period, weight * (1 - u), mirror);
    }

    private static void add(Map<String, float[]> pose, Animation action, Animation idle,
                            double time, float weight, boolean mirror) {
        addDelta(pose, action, idle, time, time % 48, weight, mirror);
    }

    static void addDelta(Map<String, float[]> pose, Animation action, Animation idle,
                         double time, double baseTime, float weight, boolean mirror) {
        var hover = PonyReactionPose.sample(idle, baseTime);
        PonyReactionPose.sample(action, time).forEach((name, a) -> {
            float[] b = hover.get(name), p = pose.get(mirror ? opposite(name) : name);
            if (p == null || b == null) return;
            for (int i = 0; i < p.length; i++) {
                float sign = mirror && i >= 1 && i <= 3 ? -1 : 1;
                p[i] += sign * (a[i] - b[i]) * weight;
            }
        });
    }

    private static String opposite(String name) {
        return switch (name) {
            case "LeftEar" -> "RightEar";
            case "RightEar" -> "LeftEar";
            case "leye" -> "reye";
            case "reye" -> "leye";
            default -> name.startsWith("L") ? "R" + name.substring(1)
                    : name.startsWith("R") ? "L" + name.substring(1) : name;
        };
    }
}
