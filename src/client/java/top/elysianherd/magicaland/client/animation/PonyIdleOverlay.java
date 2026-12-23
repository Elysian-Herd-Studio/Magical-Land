package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animatable.model.CoreGeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.keyframe.AnimationPointQueue;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.state.BoneSnapshot;

/** 耳朵和尾巴的短动作叠加在本帧的站姿上。 */
public final class PonyIdleOverlay<T extends GeoAnimatable> extends PonyTimedAnimationController<T> {
    private PonyIdleSchedule.Event active;
    private float gain, lateral, spread;

    public PonyIdleOverlay(T animatable, String name, AnimationStateHandler<T> handler) {
        super(animatable, name, 0, handler);
    }

    public static PlayState stopMotion(AnimationState<?> state) {
        var controller = (PonyIdleOverlay<?>) state.getController();
        controller.active = null;
        controller.stop();
        return PlayState.STOP;
    }

    public static PlayState flick(AnimationState<?> state, PonyIdleSchedule.Event event, double ticks,
                                  RawAnimation animation, float spread) {
        var result = play(state, event, ticks, animation, 1, false);
        ((PonyIdleOverlay<?>) state.getController()).spread = spread;
        return result;
    }

    static PlayState play(AnimationState<?> state, PonyIdleSchedule.Event event, double ticks,
                          RawAnimation animation, float gain, boolean mirror) {
        var controller = (PonyIdleOverlay<?>) state.getController();
        if (controller.active != event) {
            controller.active = event;
            controller.forceAnimationReset();
        } else if (controller.hasAnimationFinished()) {
            return PlayState.STOP;
        }
        controller.gain = gain;
        controller.lateral = controller.spread = mirror ? -gain : gain;
        controller.setAnimation(animation);
        controller.seekAnimation(ticks - event.at());
        return PlayState.CONTINUE;
    }

    @Override
    public void process(CoreGeoModel<T> model, AnimationState<T> state, Map<String, CoreGeoBone> bones,
                        Map<String, BoneSnapshot> snapshots, double tick, boolean crashOnMissingBone) {
        super.process(model, state, bones, snapshots, tick, crashOnMissingBone);
        // hold_on_last_frame 进入 PAUSED 后仍有末帧队列。
        if (active == null || currentAnimation == null) return;
        for (var track : currentAnimation.animation().boneAnimations()) {
            var q = boneAnimationQueues.get(track.boneName());
            CoreGeoBone bone = bones.get(track.boneName());
            if (q == null || bone == null) continue;
            if (bone.hasRotationChanged()) {
                var rest = bone.getInitialSnapshot();
                add(q.rotationXQueue(), bone.getRotX() - rest.getRotX(), gain);
                add(q.rotationYQueue(), bone.getRotY() - rest.getRotY(), lateral);
                add(q.rotationZQueue(), bone.getRotZ() - rest.getRotZ(), spread);
            }
            if (bone.hasPositionChanged()) {
                add(q.positionXQueue(), bone.getPosX(), lateral);
                add(q.positionYQueue(), bone.getPosY(), gain);
                add(q.positionZQueue(), bone.getPosZ(), gain);
            }
        }
    }

    private static void add(AnimationPointQueue queue, float base, float weight) {
        if (!queue.isEmpty()) PonyGaitTurn.set(queue, base + weight * PonyGaitTurn.value(queue));
    }
}
