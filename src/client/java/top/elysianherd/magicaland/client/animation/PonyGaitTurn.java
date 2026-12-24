package top.elysianherd.magicaland.client.animation;

import software.bernie.geckolib.loading.math.MathValue;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.animation.EasingType;
import top.elysianherd.magicaland.client.sound.PonyHoofCadence;
import software.bernie.geckolib.animation.keyframe.AnimationPoint;
import software.bernie.geckolib.animation.keyframe.AnimationPointQueue;
import software.bernie.geckolib.animation.keyframe.BoneAnimationQueue;
import software.bernie.geckolib.animation.keyframe.Keyframe;
import software.bernie.geckolib.animation.keyframe.KeyframeStack;

/** 转向时让两套步态同时迈步，在混合后修正落蹄位置。 */
final class PonyGaitTurn {
    private static final Set<String> JOINTS = Set.of("Body",
            "LForeLeg", "LFrontCalf", "LFrontHoof", "RForeLeg", "RFrontCalf", "RFrontHoof",
            "LHindLeg", "LHindCalf", "LHindHoof", "RHindLeg", "RHindCalf", "RHindHoof");
    private static final float[] REST = {0, 0, 0, 0, 0, 0, 1, 1, 1};
    private int changed = Integer.MIN_VALUE;
    private final PonyGaitFeet feet = new PonyGaitFeet();
    private PonyDirectionalGait.Motion owner;
    private Map<String, float[]> carry, last;

    static boolean hasLegs(Map<String, float[]> pose) {
        return pose != null && pose.keySet().containsAll(JOINTS);
    }

    void reset() {
        owner = null;
        carry = last = null;
    }

    void apply(PonyDirectionalGait.Motion m, float partial, Animation source, Animation target,
               Map<String, BoneAnimationQueue> queues) {
        float progress = m.progress(partial);
        boolean walk = PonyHoofCadence.walking(m.action);
        if (source == null || progress >= 1) {
            reset();
            return;
        }
        if (owner != m || changed != m.changed) {
            carry = owner == m ? last : null;
            owner = m;
            changed = m.changed;
            var start = carry != null ? carry : PonyReactionPose.sample(source, m.sourceOffset);
            if (!hasLegs(start)) {
                reset();
                return;
            }
            feet.begin(start, m.startYaw);
        }
        var from = PonyReactionPose.sample(source, (m.sourceOffset + m.step * partial * m.strideRatio) % m.sourceLength);
        var to = PonyReactionPose.sample(target, m.phase(partial));
        if (!hasLegs(from) || !hasLegs(to)) return;
        if (carry != null && progress < 1 / 1.8f)
            from = blendGaits(carry, from, PonyDirectionalGait.smooth(progress * 1.8f));
        last = blendGaits(from, to, PonyDirectionalGait.smooth(progress));
        boolean sideToFront = "walk".equals(m.action) && m.previous.startsWith("walk_")
                || "walk".equals(m.previous) && m.action.startsWith("walk_");
        feet.correct(from, to, last, progress, m.angle(partial), (float) (m.x + partial * m.stepX),
                (float) (m.z + partial * m.stepZ), walk, sideToFront);
        write(last, queues);
    }

    // 某些步态只为长尾巴加了避让角度，换向时从默认角度平滑接入。
    private static Map<String, float[]> blendGaits(Map<String, float[]> from, Map<String, float[]> to, float weight) {
        return blendGaits(from, to, weight, weight);
    }

    static Map<String, float[]> blendGaits(Map<String, float[]> from, Map<String, float[]> to, float body, float legs) {
        for (String bone : from.keySet()) if (bone.startsWith("Style")) to.putIfAbsent(bone, REST);
        for (String bone : to.keySet()) if (bone.startsWith("Style")) from.putIfAbsent(bone, REST);
        return blend(from, to, body, legs);
    }

    // 松键时保留上一帧实际跑姿，直接混入正在推进的刹车片段。
    static Map<String, float[]> captureBrake(Map<String, BoneSnapshot> snapshots) {
        var pose = new HashMap<String, float[]>();
        for (String name : JOINTS) {
            var s = snapshots.get(name);
            if (s == null) return null;
            pose.put(name, snapshot(s));
        }
        for (String name : List.of("Head", "Neck", "Tail", "FrontMane", "BackMane", "LeftEar", "RightEar")) {
            var s = snapshots.get(name);
            if (s != null) pose.put(name, snapshot(s));
        }
        return pose;
    }

    private static float[] snapshot(BoneSnapshot s) {
        return new float[]{s.getRotX(), s.getRotY(), s.getRotZ(), s.getOffsetX(), s.getOffsetY(), s.getOffsetZ(),
                s.getScaleX(), s.getScaleY(), s.getScaleZ()};
    }

    void blendLaunch(Map<String, float[]> start, Map<String, float[]> target, float weight,
                     Map<String, BoneAnimationQueue> queues) {
        var mixed = blend(start, target, weight);
        if (hasLegs(mixed)) feet.brace(start, target, mixed, weight, false);
        write(mixed, queues);
    }

    void blendBrake(Map<String, float[]> start, Animation clip, double time, Map<String, BoneAnimationQueue> queues) {
        var target = PonyReactionPose.sample(clip, time);
        if (!hasLegs(target)) return;
        float weight = PonyDirectionalGait.smooth((float) (time / 1.5));
        blendLaunch(start, target, weight, queues);
    }

    static float value(AnimationPointQueue queue) {
        return (float) EasingType.lerpWithOverride(queue.peek(), null);
    }

    private static void rotation(BoneAnimationQueue q, float[] p) {
        set(q.rotationXQueue(), p[0]);
        set(q.rotationYQueue(), p[1]);
        set(q.rotationZQueue(), p[2]);
    }

    // 下车或下床时立即复位下一段动作未使用的通道。
    static void releaseUnused(Animation previous, Map<String, BoneAnimationQueue> queues) {
        for (var track : previous.boneAnimations()) {
            var q = queues.get(track.boneName());
            if (q == null) continue;
            if (q.rotationXQueue().isEmpty() && !track.rotationKeyFrames().xKeyframes().isEmpty()) {
                PonyGaitTurn.set(q.rotationXQueue(), 0);
                PonyGaitTurn.set(q.rotationYQueue(), 0);
                PonyGaitTurn.set(q.rotationZQueue(), 0);
            }
            if (q.positionXQueue().isEmpty() && !track.positionKeyFrames().xKeyframes().isEmpty()) {
                PonyGaitTurn.set(q.positionXQueue(), 0);
                PonyGaitTurn.set(q.positionYQueue(), 0);
                PonyGaitTurn.set(q.positionZQueue(), 0);
            }
            if (q.scaleXQueue().isEmpty() && !track.scaleKeyFrames().xKeyframes().isEmpty()) {
                float rest = track.boneName().endsWith("OpendWing") ? 0 : 1;
                PonyGaitTurn.set(q.scaleXQueue(), rest);
                PonyGaitTurn.set(q.scaleYQueue(), rest);
                PonyGaitTurn.set(q.scaleZQueue(), rest);
            }
        }
    }

    static void write(Map<String, float[]> pose, Map<String, BoneAnimationQueue> queues) {
        pose.forEach((name, p) -> {
            var q = queues.get(name);
            if (q == null) return;
            rotation(q, p);
            set(q.positionXQueue(), p[3]);
            set(q.positionYQueue(), p[4]);
            set(q.positionZQueue(), p[5]);
            set(q.scaleXQueue(), p[6]);
            set(q.scaleYQueue(), p[7]);
            set(q.scaleZQueue(), p[8]);
        });
    }

    static void set(AnimationPointQueue queue, float value) {
        queue.clear();
        queue.add(new AnimationPoint(null, 0, 1, value, value));
    }

    static Map<String, float[]> blend(Map<String, float[]> from, Map<String, float[]> to, float weight) {
        return blend(from, to, weight, weight);
    }

    private static Map<String, float[]> blend(Map<String, float[]> from, Map<String, float[]> to, float body, float legs) {
        var pose = new HashMap<String, float[]>();
        from.forEach((name, a) -> {
            var b = to.get(name);
            if (b == null) return;
            float weight = body != legs && JOINTS.contains(name) && !"Body".equals(name) ? legs : body;
            var p = new float[9];
            for (int i = 0; i < p.length; i++) p[i] = a[i] + (b[i] - a[i]) * weight;
            pose.put(name, p);
        });
        return pose;
    }

    static void sample(float[] pose, int offset, KeyframeStack<Keyframe<MathValue>> keys, double tick) {
        float rest = offset == 6 ? 1 : 0;
        pose[offset] = axis(keys.xKeyframes(), tick, rest);
        pose[offset + 1] = axis(keys.yKeyframes(), tick, rest);
        pose[offset + 2] = axis(keys.zKeyframes(), tick, rest);
    }

    private static float axis(List<Keyframe<MathValue>> frames, double tick, float rest) {
        for (var key : frames) {
            if (key.length() > 0 && tick <= key.length()) {
                double a = key.startValue().get();
                return (float) (a + (key.endValue().get() - a) * tick / key.length());
            }
            tick -= key.length();
        }
        return frames.isEmpty() ? rest : (float) frames.get(frames.size() - 1).endValue().get();
    }
}
