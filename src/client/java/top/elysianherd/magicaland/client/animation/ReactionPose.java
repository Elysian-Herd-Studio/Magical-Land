package top.elysianherd.magicaland.client.animation;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.keyframe.AnimationPointQueue;
import software.bernie.geckolib.animation.keyframe.BoneAnimationQueue;
import static top.elysianherd.magicaland.client.animation.ReactionMotion.ramp;

/** 在已完成转向和接步的姿势上叠加反应，保留正在迈步的蹄子。 */
final class ReactionPose {
    private final PonyGaitFeet feet = new PonyGaitFeet();

    void apply(ReactionMotion.Sample sample, String gait, Function<String, Animation> clips,
               Map<String, BoneAnimationQueue> queues) {
        boolean hit = sample.hit();
        double time = sample.time();
        var clip = clips.apply(sample.clip());
        var target = PonyReactionPose.sample(clip, time * 20);
        if (!PonyGaitTurn.hasLegs(target)) return;
        if (sample.crossFade() > 0) {
            var next = PonyReactionPose.sample(clip, (time - ReactionMotion.SWAY_CYCLE) * 20);
            target = PonyGaitTurn.blend(target, next, sample.crossFade());
        }
        boolean idle = "idle".equals(gait);
        boolean moving = PonyDirectionalGait.moving(gait) || PonyGroundGait.referenceSpeed(gait) > 0;
        boolean full = hit ? sample.lift() && (idle || moving || "sneaking".equals(gait)) : idle;
        float weight = sample.weight();
        float body = full ? weight * sample.bodyWeight() : 0;
        float legs = body;
        float head = weight;
        if (!idle && hit && sample.lift()) {
            legs *= 1 - ramp(time, sample.land() - .13, sample.land() + .19);
            body *= 1 - ramp(time, sample.land() - .04, sample.land() + .36);
            head *= 1 - ramp(time, sample.land() + .02, sample.land() + .72);
        } else if (!idle && !hit) {
            head *= moving ? .82f : .55f;
        }

        var base = new HashMap<String, float[]>();
        for (var name : target.keySet()) {
            if (!full && !upper(name)) continue;
            var queue = queues.get(name);
            if (queue == null) return;
            base.put(name, read(queue));
        }
        var mixed = PonyGaitTurn.blendGaits(base, target, body, legs);
        for (var entry : mixed.entrySet()) {
            String name = entry.getKey();
            if (upper(name)) blend(entry.getValue(), base.get(name), target.get(name), head);
        }
        if (sample.beat() != 0) {
            var impulse = PonyReactionPose.sample(clips.apply("food_hiccup"), sample.hiccup() * 20);
            if (impulse != null) addImpulse(mixed, impulse, sample.strength() / .96f, idle && !hit);
        }
        if (sample.shakeWeight() > 0) {
            var shake = clips.apply("food_recover");
            if (shake != null) {
                var impulse = PonyReactionPose.sample(shake, sample.recovery() * shake.length());
                addImpulse(mixed, impulse, sample.shakeWeight() * (idle ? .92f : .8f), false);
            }
        }
        if (body != 0 && (body != 1 || legs != 1) || idle && !hit && (sample.beat() != 0 || sample.crossFade() > 0))
            feet.brace(base, target, mixed, legs, true);
        PonyGaitTurn.write(mixed, queues);
        var parts = queues.get("BodyParts");
        if (parts != null && body > 0) {
            // 试稿已将待机呼吸缩放合入躯干。
            attenuate(parts.scaleXQueue(), body);
            attenuate(parts.scaleYQueue(), body);
            attenuate(parts.scaleZQueue(), body);
        }
    }

    private static boolean upper(String bone) {
        return switch (bone) {
            case "Head", "Neck", "LeftEar", "RightEar", "FrontMane", "BackMane", "Tail" -> true;
            default -> false;
        };
    }

    private static void blend(float[] out, float[] from, float[] to, float weight) {
        for (int i = 0; i < out.length; i++) out[i] = from[i] + weight * (to[i] - from[i]);
    }

    private static void addImpulse(Map<String, float[]> pose, Map<String, float[]> impulse, float gain, boolean full) {
        impulse.forEach((name, delta) -> {
            float[] p = pose.get(name);
            if (p == null || !full && !upper(name)) return;
            for (int i = 0; i < p.length; i++) p[i] += gain * (delta[i] - (i >= 6 ? 1 : 0));
        });
    }

    static float[] read(BoneAnimationQueue q) {
        return new float[]{value(q.rotationXQueue(), 0), value(q.rotationYQueue(), 0), value(q.rotationZQueue(), 0),
                value(q.positionXQueue(), 0), value(q.positionYQueue(), 0), value(q.positionZQueue(), 0),
                value(q.scaleXQueue(), 1), value(q.scaleYQueue(), 1), value(q.scaleZQueue(), 1)};
    }

    private static float value(AnimationPointQueue q, float rest) {
        return q.isEmpty() ? rest : PonyGaitTurn.value(q);
    }

    private static void attenuate(AnimationPointQueue q, float weight) {
        if (!q.isEmpty()) PonyGaitTurn.set(q, 1 + (PonyGaitTurn.value(q) - 1) * (1 - weight));
    }
}
