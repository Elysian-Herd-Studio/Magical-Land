package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.function.Function;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.keyframe.BoneAnimationQueue;
import static top.elysianherd.magicaland.client.animation.ReactionMotion.ramp;

final class WakePose {
    void apply(SleepMotion.Frame frame, String gait, Function<String, Animation> clips,
               Map<String, BoneAnimationQueue> queues) {
        if (!"idle".equals(gait) && PonyGroundGait.referenceSpeed(gait) == 0) return;
        double t = frame.seconds(), moving = frame.movingFor();
        if (moving >= 0 && t < 3.15) {
            var yawn = PonyReactionPose.sample(clips.apply("wake_yawn"), t * 20);
            if (yawn != null) {
                yawn.forEach((name, pose) -> {
                    var q = queues.get(name);
                    if (q == null) return;
                    var base = ReactionPose.read(q);
                    float keep = switch (name) {
                        case "Head" -> .34f + .66f * ramp(t, 2.01, 2.63);
                        case "Neck" -> .63f + .37f * ramp(t, 2.01, 2.63);
                        case "LeftEar", "RightEar" -> ramp(t, 2.29, 2.825);
                        default -> 1;
                    };
                    for (int i = 0; i < pose.length; i++)
                        pose[i] += base[i] * (i < 3 ? keep : 1) - (i >= 6 ? 1 : 0);
                });
                PonyGaitTurn.write(yawn, queues);
            }
        }
        if (moving >= .48 || moving >= 0 && t - moving < .001) return;

        // 踏出第一步时先交还重心，再放下擦眼的左前蹄。
        double rubTime = t - Math.max(0, moving - .05);
        var rub = PonyReactionPose.sample(clips.apply("wake_rub"), rubTime * 20);
        if (rub == null) return;
        if (moving >= 0 || t > 5.76) {
            rub.forEach((name, pose) -> {
                var q = queues.get(name);
                if (q == null) return;
                var gaitPose = ReactionPose.read(q);
                float release = switch (name) {
                    case "LForeLeg", "LFrontCalf", "LFrontHoof" -> ramp(moving, .10, .46);
                    case "Head", "Neck", "FrontMane", "BackMane", "LeftEar", "RightEar" -> ramp(moving, .06, .48);
                    default -> ramp(moving, 0, .3);
                };
                float fade = ramp(t, 5.76, 6.25);
                for (int i = 0; i < pose.length; i++) {
                    float rest = i >= 6 ? 1 : 0;
                    pose[i] += (gaitPose[i] - rest) * fade;
                    pose[i] += (gaitPose[i] - pose[i]) * release;
                }
            });
        }
        PonyGaitTurn.write(rub, queues);
    }
}
