package top.elysianherd.magicaland.client.animation;

import com.eliotlash.mclib.math.IValue;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.EasingType;
import top.elysianherd.magicaland.client.sound.PonyHoofCadence;
import software.bernie.geckolib.core.keyframe.AnimationPoint;
import software.bernie.geckolib.core.keyframe.AnimationPointQueue;
import software.bernie.geckolib.core.keyframe.BoneAnimationQueue;
import software.bernie.geckolib.core.keyframe.Keyframe;
import software.bernie.geckolib.core.keyframe.KeyframeStack;

/** 转向时让两套步态同时迈步，在混合后修正落蹄位置。 */
final class PonyGaitTurn {
    private static final Set<String> JOINTS = Set.of("Body",
            "LForeLeg", "LFrontCalf", "LFrontHoof", "RForeLeg", "RFrontCalf", "RFrontHoof",
            "LHindLeg", "LHindCalf", "LHindHoof", "RHindLeg", "RHindCalf", "RHindHoof");
    private int changed = Integer.MIN_VALUE;
    private final PonyGaitFeet feet = new PonyGaitFeet();
    private final Map<String, float[]> steady = new HashMap<>();
    private PonyDirectionalGait.Motion owner;
    private Map<String, float[]> carry, last;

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
            if (walk && readPose(queues)) {
                feet.fitWalk(steady);
                write(steady, queues);
            }
            return;
        }
        if (owner != m || changed != m.changed) {
            carry = owner == m ? last : null;
            owner = m;
            changed = m.changed;
            var start = carry != null ? carry : sample(source, m.sourceOffset, walk);
            if (!start.keySet().containsAll(JOINTS)) {
                reset();
                return;
            }
            feet.begin(start, m.startYaw);
        }
        var from = sample(source, (m.sourceOffset + m.step * partial * m.sourceLength / m.length) % m.sourceLength, walk);
        var to = sample(target, m.phase(partial), walk);
        if (!from.keySet().containsAll(JOINTS) || !from.keySet().equals(to.keySet())) return;
        if (carry != null && progress < 1 / 1.8f) from = blend(carry, from, PonyDirectionalGait.smooth(progress * 1.8f));
        last = blend(from, to, PonyDirectionalGait.smooth(progress));
        boolean sideToFront = "walk".equals(m.action) && m.previous.startsWith("walk_")
                || "walk".equals(m.previous) && m.action.startsWith("walk_");
        feet.correct(from, to, last, progress, m.angle(partial), (float) (m.x + partial * m.stepX),
                (float) (m.z + partial * m.stepZ), walk, sideToFront);
        // 连续换向时保留补偿前的姿势，避免同一帧二次补偿。
        if (walk) {
            last.forEach((key, value) -> {
                if (JOINTS.contains(key)) System.arraycopy(value, 0, joint(key), 0, 9);
            });
            feet.fitWalk(steady);
            write(steady, queues);
            for (String key : List.of("Neck", "Head")) {
                var q = queues.get(key);
                var p = last.get(key);
                if (q != null && p != null) rotation(q, p);
            }
        } else write(last, queues);
    }

    private float[] joint(String name) {
        return steady.computeIfAbsent(name, key -> new float[9]);
    }

    private boolean readPose(Map<String, BoneAnimationQueue> queues) {
        for (String name : JOINTS) {
            var q = queues.get(name);
            if (q == null || q.rotationXQueue().isEmpty() || q.positionXQueue().isEmpty() || q.scaleXQueue().isEmpty())
                return false;
            var p = joint(name);
            p[0] = value(q.rotationXQueue());
            p[1] = value(q.rotationYQueue());
            p[2] = value(q.rotationZQueue());
            p[3] = value(q.positionXQueue());
            p[4] = value(q.positionYQueue());
            p[5] = value(q.positionZQueue());
            p[6] = value(q.scaleXQueue());
            p[7] = value(q.scaleYQueue());
            p[8] = value(q.scaleZQueue());
        }
        return true;
    }

    private static float value(AnimationPointQueue queue) {
        return (float) EasingType.lerpWithOverride(queue.peek(), null);
    }

    private static void rotation(BoneAnimationQueue q, float[] p) {
        set(q.rotationXQueue(), p[0]);
        set(q.rotationYQueue(), p[1]);
        set(q.rotationZQueue(), p[2]);
    }

    private static void write(Map<String, float[]> pose, Map<String, BoneAnimationQueue> queues) {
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

    private static void set(AnimationPointQueue queue, float value) {
        queue.clear();
        queue.add(new AnimationPoint(null, 0, 1, value, value));
    }

    private static Map<String, float[]> blend(Map<String, float[]> from, Map<String, float[]> to, float weight) {
        var pose = new HashMap<String, float[]>();
        from.forEach((name, a) -> {
            var b = to.get(name);
            var p = new float[9];
            for (int i = 0; i < p.length; i++) p[i] = a[i] + (b[i] - a[i]) * weight;
            pose.put(name, p);
        });
        return pose;
    }

    private static Map<String, float[]> sample(Animation animation, double tick, boolean walk) {
        var pose = new HashMap<String, float[]>();
        for (var bone : animation.boneAnimations()) {
            String name = bone.boneName();
            boolean head = walk && ("Neck".equals(name) || "Head".equals(name));
            if (!head && !JOINTS.contains(name)) continue;
            var p = new float[9];
            if (!head || !"backward_walk".equals(animation.name())) sample(p, 0, bone.rotationKeyFrames(), tick);
            sample(p, 3, bone.positionKeyFrames(), tick);
            sample(p, 6, bone.scaleKeyFrames(), tick);
            pose.put(name, p);
        }
        return pose;
    }

    private static void sample(float[] pose, int offset, KeyframeStack<Keyframe<IValue>> keys, double tick) {
        float rest = offset == 6 ? 1 : 0;
        pose[offset] = axis(keys.xKeyframes(), tick, rest);
        pose[offset + 1] = axis(keys.yKeyframes(), tick, rest);
        pose[offset + 2] = axis(keys.zKeyframes(), tick, rest);
    }

    private static float axis(List<Keyframe<IValue>> frames, double tick, float rest) {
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
