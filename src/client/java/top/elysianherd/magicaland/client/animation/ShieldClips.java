package top.elysianherd.magicaland.client.animation;

import java.util.HashMap;
import java.util.Map;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.keyframe.BoneAnimation;

/** 在原动画的角度、位置和缩放坐标下采样，供举盾动作混合。 */
public final class ShieldClips {
    private static final Clip WALK = new Clip(), JUMP = new Clip(), LAND = new Clip();
    private static final float[] REST = {0, 0, 0, 0, 0, 0, 1, 1, 1};

    private ShieldClips() {}

    public static void resolve(Animation walk, Animation jump, Animation land) {
        WALK.resolve(walk);
        JUMP.resolve(jump);
        LAND.resolve(land);
    }

    public static boolean ready() {
        return WALK.source != null && JUMP.source != null && LAND.source != null;
    }

    public static void walk(String bone, double phase, float[] dest) {
        WALK.sample(bone, (phase - Math.floor(phase)) * WALK.length, dest);
    }

    public static void jump(String bone, double seconds, float[] dest) {
        double tick = Math.max(0, seconds * 20);
        if (tick <= JUMP.length) JUMP.sample(bone, tick, dest);
        else LAND.sample(bone, Math.min(tick - JUMP.length, LAND.length), dest);
    }

    private static final class Clip {
        private final Map<String, BoneAnimation> tracks = new HashMap<>();
        private Animation source;
        private double length;

        void resolve(Animation animation) {
            if (source == animation) return;
            source = animation;
            tracks.clear();
            length = animation == null ? 0 : animation.length();
            if (animation != null) {
                for (var bone : animation.boneAnimations()) tracks.put(bone.boneName(), bone);
            }
        }

        void sample(String name, double tick, float[] dest) {
            var bone = tracks.get(name);
            if (bone == null) {
                System.arraycopy(REST, 0, dest, 0, REST.length);
                return;
            }
            PonyGaitTurn.sample(dest, 0, bone.rotationKeyFrames(), tick);
            PonyGaitTurn.sample(dest, 3, bone.positionKeyFrames(), tick);
            PonyGaitTurn.sample(dest, 6, bone.scaleKeyFrames(), tick);
            dest[0] = (float) -Math.toDegrees(dest[0]);
            dest[1] = (float) -Math.toDegrees(dest[1]);
            dest[2] = (float) Math.toDegrees(dest[2]);
        }
    }
}
