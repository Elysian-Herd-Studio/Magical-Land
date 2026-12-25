package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.function.Function;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.keyframe.BoneAnimationQueue;
import software.bernie.geckolib.animation.state.BoneSnapshot;

import static top.elysianherd.magicaland.client.emote.EmoteMotion.smooth;

final class SwimPose {
    private static final float RAD = (float) (Math.PI / 180);
    private static final float[] REST = {0, 0, 0, 0, 0, 0, 1, 1, 1};
    private static final float[] HIDDEN = new float[9];
    private static final Map<String, float[]> FOLDED_WINGS = Map.of(
            "Opend", REST, "Closed", REST,
            "LOpendWing", HIDDEN, "ROpendWing", HIDDEN,
            "LClosedWing", REST, "RClosedWing", REST);

    private SwimMotion owner;
    private Map<String, float[]> start, last;
    private double lastTick;

    void leave(PonyJumpAnimation.Frame air, Animation clip, double tick, Map<String, BoneAnimationQueue> queues) {
        owner = null;
        start = null;
        if (last == null) return;
        double t = tick - lastTick;
        if (air == null || clip == null || air.action().grounded() || t < 0 || t >= 12) {
            last = null;
            return;
        }
        var pose = PonyReactionPose.sample(clip, air.time());
        if (t < 4) pose.putAll(PonyGaitTurn.blend(last, pose, smooth(t / 4)));
        if (!air.action().drop()) {
            float drag = 21 * SwimBreath.bump(t / 12);
            var tail = pose.get("Tail");
            if (tail != null) {
                tail[0] -= RAD * drag;
                tail[5] += .31f * drag / 21;
            }
            float lift = .56f * SwimBreath.bump((t - .68) / 8.34) + .53f * SwimBreath.bump((t - 6.2) / 4.16);
            for (String leg : new String[]{"LForeLeg", "RForeLeg"})
                if (pose.containsKey(leg)) pose.get(leg)[4] -= lift;
        }
        SwimSprint.fit(pose);
        PonyGaitTurn.write(pose, queues);
    }

    void apply(SwimMotion.Frame f, boolean automatic, double tick, Function<String, Animation> clip,
               Map<String, BoneSnapshot> snapshots, Map<String, BoneAnimationQueue> queues) {
        var pose = sample(f, automatic, clip);
        if (pose == null) return;
        if (owner != f.motion()) {
            owner = f.motion();
            start = f.age() < 4 ? PonyGaitTurn.captureBrake(snapshots) : null;
        }
        if (start != null) {
            var target = pose.get("Body");
            if (f.age() < 4) pose.putAll(PonyGaitTurn.blend(start, pose, smooth(f.age() / 4)));
            if (f.entering() && target != null) pose.get("Body")[4] = f.entryHeight(start.get("Body")[4], target[4]);
            else if (f.age() >= 4) start = null;
        }
        last = pose;
        lastTick = tick;
        SwimSprint.fit(pose);
        PonyGaitTurn.write(pose, queues);
        // 水中动作没有翼骨轨道，显式收翼以免展开翼恢复默认大小。
        PonyGaitTurn.write(FOLDED_WINGS, queues);
    }

    static Map<String, float[]> sample(SwimMotion.Frame f, boolean automatic, Function<String, Animation> clip) {
        var fast = f.sprint() == null ? null
                : f.sprint().sample(clip, f.sinceLaunch(), f.released(), f.pitch(), f.near());
        boolean steady = fast != null && f.sinceLaunch() - f.released() >= 12.6 && f.released() <= 5.3;
        var pose = steady ? fast : f.motion().tread.sample(clip, f.age(), f.forward(), f.left(), f.turn(), f.high());
        if (pose == null) return null;
        if (fast != null && !steady) {
            pose.forEach((name, p) -> {
                float[] q = fast.get(name);
                if (q == null) return;
                float weight = f.blend(name);
                for (int i = 0; i < p.length; i++) p[i] += (q[i] - p[i]) * weight;
            });
        }
        surface(f, pose);
        var breath = f.motion().breath;
        float partial = (float) (f.age() % 1);
        breath.apply(pose, f.age(), partial, automatic);
        if (breath.recoiling()) {
            var impulse = clip.apply("food_hiccup");
            if (impulse != null) recoil(pose, impulse, breath.recoilTime(partial), breath.recoilWeight(partial));
        }
        if (!automatic) {
            for (String name : new String[]{"leye", "reye"}) {
                var p = pose.get(name);
                if (p != null) {
                    p[3] = p[4] = p[5] = 0;
                    p[6] = p[7] = p[8] = 1;
                }
            }
        }
        return pose;
    }

    // 只取打嗝的上身冲量。保留泳姿的蹬腿、蹄子补偿和身体缩放。
    private static void recoil(Map<String, float[]> pose, Animation impulse, float time, float weight) {
        if (weight <= 0 || time >= impulse.length()) return;
        float[] delta = new float[6];
        for (var bone : impulse.boneAnimations()) {
            String name = bone.boneName();
            float gain = weight * switch (name) {
                case "Head", "Neck" -> .95f;
                case "Body" -> .65f;
                case "LeftEar", "RightEar" -> .55f;
                case "FrontMane", "BackMane" -> .8f;
                default -> 0;
            };
            var part = pose.get(name);
            if (gain == 0 || part == null) continue;
            PonyGaitTurn.sample(delta, 0, bone.rotationKeyFrames(), time);
            PonyGaitTurn.sample(delta, 3, bone.positionKeyFrames(), time);
            for (int i = 0; i < 3; i++) part[i] += gain * delta[i];
            if ("Body".equals(name)) gain = .4f * weight;
            for (int i = 3; i < 6; i++) part[i] += gain * delta[i];
        }
    }

    private static void surface(SwimMotion.Frame f, Map<String, float[]> pose) {
        var body = pose.get("Body");
        var neck = pose.get("Neck");
        var head = pose.get("Head");
        if (body == null || neck == null || head == null) return;
        float w = 1 - f.fast(), deep = w * f.deep(), up = w * f.rise();
        float crest = w * f.crest(), wave = w * f.wave();
        body[4] += f.lift() + 3.65f * crest - .91f * wave;
        body[0] -= RAD * (2.5f * wave + 6.9f * deep - 3.5f * crest - 13.2f * up);
        body[7] += .026f * crest;
        neck[0] -= RAD * (2.65f * crest + 3.1f * up - 1.83f * wave - 2.42f * deep);
        neck[4] += .26f * crest;
        head[0] -= RAD * (2.81f * wave + 1.63f * deep - 13.3f * crest - 8.2f * up);
        head[4] += .35f * crest;
        for (int s = 1; s >= -1; s -= 2) {
            var ear = pose.get(s > 0 ? "LeftEar" : "RightEar");
            if (ear != null) {
                ear[0] += RAD * 7 * (wave + deep + up);
                ear[0] -= Math.max(0, crest) * (ear[0] + 2 * RAD);
            }
            var eye = pose.get(s > 0 ? "leye" : "reye");
            if (eye != null) eye[4] += .24f * up;
        }
        var tail = pose.get("Tail");
        if (tail != null) tail[0] -= RAD * (4.6f * crest + 6.2f * up);
    }
}
