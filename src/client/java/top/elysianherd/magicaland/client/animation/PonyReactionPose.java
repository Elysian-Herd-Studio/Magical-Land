package top.elysianherd.magicaland.client.animation;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.keyframe.BoneAnimationQueue;
import top.elysianherd.magicaland.client.emote.EmoteMotion;

import static top.elysianherd.magicaland.client.emote.EmoteMotion.smooth;

final class PonyReactionPose {
    private PonyReactionPose() {}

    static void apply(EmoteMotion.Frame current, EmoteMotion.Frame release, boolean face,
                      Function<String, Animation> clip, Map<String, BoneAnimationQueue> queues) {
        double time = current.time();
        boolean mirror = "surprise_exit".equals(current.clip()) && release != null && release.look() > 4;
        double span = switch (current.clip()) {
            case "curious_exit" -> 5;
            case "surprise_short" -> 9.4;
            case "surprise_exit" -> 3.44;
            default -> 0;
        };
        boolean starting = release != null && time < span;
        float weight = starting ? smooth(time / span) : 1;
        if (face) {
            float offset = eyeOffset(current);
            if (starting) offset += eyeOffset(release) * (1 - weight);
            if (offset == 0 && !mirror) return;
            for (String eye : new String[]{"leye", "reye"}) {
                var q = queues.get(eye);
                if (q == null || q.positionXQueue().isEmpty()) continue;
                float x = PonyGaitTurn.value(q.positionXQueue());
                if (mirror && !q.scaleXQueue().isEmpty()) {
                    float pivot = eye.equals("leye") ? .58f : -.76f;
                    x = 2 * pivot * (1 - PonyGaitTurn.value(q.scaleXQueue())) - x;
                }
                PonyGaitTurn.set(q.positionXQueue(), x + offset);
            }
            return;
        }
        if (!starting && !mirror && current.weight() == 1) {
            if (current.look() != 0) {
                addLook(queues.get("Head"), current.look(), headShare(current));
                addLook(queues.get("Neck"), current.look(), 1 - headShare(current));
            }
            return;
        }
        double targetTime = starting && current.clip().equals("curious_exit") ? 5 : time;
        var goal = pose(clip, current, targetTime);
        if (goal == null) return;
        if (mirror) {
            for (String part : new String[]{"Head", "Neck"}) {
                float[] p = goal.get(part);
                if (p == null) continue;
                p[1] *= -1;
                p[2] *= 1 - 2 * smooth(time / 3.6) * (1 - smooth((time - 18) / 4));
            }
        }
        if (starting) {
            var from = pose(clip, release, release.time());
            if (from != null) {
                var mixed = PonyGaitTurn.blend(from, goal, weight);
                if (current.clip().equals("surprise_short")) {
                    var base = sample(clip.apply("surprise_short"), 0);
                    if (base != null) PonyGaitFeet.recover(from, mixed, goal, base, weight);
                }
                goal = mixed;
            }
        }
        PonyGaitTurn.write(goal, queues);
    }

    private static float headShare(EmoteMotion.Frame frame) {
        return frame.clip().startsWith("curious") ? .66f : .74f;
    }

    private static float eyeOffset(EmoteMotion.Frame frame) {
        boolean curious = frame.clip().startsWith("curious");
        float limit = curious ? .22f : .39f;
        return Math.min(limit, Math.max(-limit, -frame.look() * (curious ? .014f : .013f)));
    }

    private static void addLook(BoneAnimationQueue q, float look, float share) {
        if (q != null && !q.rotationYQueue().isEmpty()) {
            float angle = PonyGaitTurn.value(q.rotationYQueue()) - (float) Math.toRadians(look * share);
            PonyGaitTurn.set(q.rotationYQueue(), angle);
        }
    }

    private static Map<String, float[]> pose(Function<String, Animation> clip, EmoteMotion.Frame frame, double time) {
        var pose = sample(clip.apply(frame.clip()), time);
        if (pose == null) return null;
        if (frame.weight() < 1) {
            var rest = sample(clip.apply("curious_loop"), 0);
            if (rest != null) pose = PonyGaitTurn.blend(rest, pose, frame.weight());
        }
        float look = (float) Math.toRadians(frame.look());
        if (pose.containsKey("Head")) pose.get("Head")[1] -= look * headShare(frame);
        if (pose.containsKey("Neck")) pose.get("Neck")[1] -= look * (1 - headShare(frame));
        return pose;
    }

    private static Map<String, float[]> sample(Animation animation, double tick) {
        if (animation == null) return null;
        var pose = new HashMap<String, float[]>();
        for (var bone : animation.boneAnimations()) {
            var p = new float[9];
            PonyGaitTurn.sample(p, 0, bone.rotationKeyFrames(), tick);
            PonyGaitTurn.sample(p, 3, bone.positionKeyFrames(), tick);
            PonyGaitTurn.sample(p, 6, bone.scaleKeyFrames(), tick);
            pose.put(bone.boneName(), p);
        }
        return pose;
    }
}
