package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.keyframe.BoneAnimationQueue;
import software.bernie.geckolib.core.state.BoneSnapshot;

final class AetherPose {
    private Map<String, float[]> previous, start;
    private int segment;
    private boolean hoisted;
    private double fallingSince = Double.NaN;

    void reset() { previous = start = null; fallingSince = Double.NaN; }

    void release(PonyJumpAnimation.Frame air, Animation clip, double tick, Map<String, BoneAnimationQueue> queues) {
        if (previous == null) return;
        if (air == null || clip == null || air.action().grounded() || tick - fallingSince >= 6) {
            reset();
            return;
        }
        if (!Double.isFinite(fallingSince)) fallingSince = tick;
        float v = (float) MathHelper.clamp((tick - fallingSince) / 6, 0, 1);
        var pose = PonyGaitTurn.blend(previous, PonyReactionPose.sample(clip, air.time()), v * v * (3 - 2 * v));
        fit(pose);
        PonyGaitTurn.write(pose, queues);
    }

    void apply(WinglessFrame frame, Function<String, Animation> clip, Map<String, BoneSnapshot> snapshots,
               Map<String, BoneAnimationQueue> queues) {
        Animation source = clip.apply(frame.clip());
        var pose = PonyReactionPose.sample(source, frame.time());
        if (pose == null) return;
        if (frame instanceof AetherMotion.Frame magic) {
            if (magic.loopBlend() > 0) {
                var end = PonyReactionPose.sample(source, magic.time() + 14);
                pose = PonyGaitTurn.blend(pose, end, magic.loopBlend());
            }
            if (magic.glide() != null) layer(pose, source, clip.apply("aether_glide"), magic.glide());
            if (magic.strafe() != null) layer(pose, source, clip.apply("aether_side"), magic.strafe());
        } else if (frame instanceof HoistMotion.Frame hoist) {
            hoist.apply(pose);
        }

        if (previous == null || segment != frame.start() || hoisted != frame.hoisted()) {
            start = previous == null ? PonyGaitTurn.captureBrake(snapshots) : previous;
            segment = frame.start();
            hoisted = frame.hoisted();
        }
        if (frame.blend() < 1 && start != null) pose.putAll(PonyGaitTurn.blend(start, pose, frame.blend()));
        else start = null;
        fallingSince = Double.NaN;
        fit(pose);
        previous = pose;
        PonyGaitTurn.write(pose, queues);
    }

    private static void fit(Map<String, float[]> pose) {
        fitCalf(pose.get("LFrontCalf"));
        fitCalf(pose.get("RFrontCalf"));
        fitHoof(pose.get("LFrontHoof"));
        fitHoof(pose.get("RFrontHoof"));
    }

    private static void layer(Map<String, float[]> pose, Animation hover, Animation clip, AetherMotion.Layer layer) {
        if (clip == null) return;
        // 方向片段从悬停循环的第 40 刻开始。
        if (layer.weight() > 0)
            WingFlightPose.addDelta(pose, clip, hover, layer.time(), (layer.time() + 40) % 72, layer.weight(), false);
        if (layer.settling() > 0)
            WingFlightPose.addDelta(pose, clip, hover, layer.offset(), (layer.offset() + 40) % 72, layer.settling(), layer.mirror());
    }

    // 小腿枢轴比上臂底面高一格，前沿距轴 1.5 格。补齐混合时外侧张开的夹角。
    private static void fitCalf(float[] leg) {
        if (leg == null || leg[0] >= 0 || Math.abs(leg[1]) + Math.abs(leg[2]) > .001) return;
        double s = Math.sin(leg[0]), c = Math.cos(leg[0]);
        if (c <= .1) return;
        double top = -1 - 1.5 * s * leg[8];
        double bottom = -1 - (1.5 + leg[5]) * s / c;
        leg[4] = (float) Math.max(leg[4], Math.max(top, bottom));
    }

    // 前蹄枢轴在后沿，混合收蹄与伸展时让小腿底边留在四像素厚的蹄内。
    private static void fitHoof(float[] h) {
        if (h == null || h[0] > 0 || Math.abs(h[1]) + Math.abs(h[2]) > .001) return;
        double c = Math.cos(h[0]);
        if (c <= .1) return;
        double edge = (1 + h[4]) * Math.tan(h[0]);
        h[5] = (float) MathHelper.clamp((double) h[5], edge - (4 / c - 4), edge);
    }
}
