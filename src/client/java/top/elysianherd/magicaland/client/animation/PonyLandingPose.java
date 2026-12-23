package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.function.Function;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.keyframe.BoneAnimationQueue;
import top.elysianherd.magicaland.animation.AirAction;

final class PonyLandingPose {
    private final PonyGaitFeet feet = new PonyGaitFeet();

    void apply(Animation air, double airTime, LandingStride stride, float partial, Function<String, Animation> clip,
               Map<String, BoneAnimationQueue> queues) {
        if (air == null || !Double.isFinite(airTime)) return;
        float legs = stride == null ? 0 : stride.weight(partial, true);
        float body = stride == null ? 0 : stride.weight(partial, false);
        float stop = AirAction.SNEAK_STEP_LAND.clip.equals(air.name())
                ? PonyDirectionalGait.smooth((float) airTime / 4.5f) * (stride == null ? 1 : 1 - stride.movement(partial)) : 0;
        if (legs == 0 && body == 0 && stop == 0) return;
        var from = PonyReactionPose.sample(air, airTime);
        if (!PonyGaitTurn.hasLegs(from)) return;
        if (stop > 0) {
            var rest = PonyReactionPose.sample(clip.apply(AirAction.SNEAK_LAND.clip), airTime);
            if (PonyGaitTurn.hasLegs(rest)) {
                var settled = PonyGaitTurn.blendGaits(from, rest, stop, stop);
                feet.brace(from, rest, settled, stop, true);
                from = settled;
            }
        }
        if (stride == null || legs == 0 && body == 0) {
            PonyGaitTurn.write(from, queues);
            return;
        }
        double phase = stride.phase(partial);
        if (!Double.isFinite(phase)) return;
        var to = PonyReactionPose.sample(clip.apply(stride.gait()), phase);
        if (!PonyGaitTurn.hasLegs(to)) return;

        if (stride.previous() != null) {
            var previous = PonyReactionPose.sample(clip.apply(stride.previous()), stride.previousPhase(partial));
            if (PonyGaitTurn.hasLegs(previous)) {
                float turn = stride.turnWeight(partial);
                var turning = PonyGaitTurn.blendGaits(previous, to, turn, turn);
                feet.brace(previous, to, turning, turn, true);
                to = turning;
            }
        }

        // 四肢先接步，身体保留落地缓冲，蹄底跟随两套动作的实际高度。
        var mixed = PonyGaitTurn.blendGaits(from, to, body, legs);
        if (legs != 1 || body != 1) feet.brace(from, to, mixed, legs, true);
        PonyGaitTurn.write(mixed, queues);
    }
}
