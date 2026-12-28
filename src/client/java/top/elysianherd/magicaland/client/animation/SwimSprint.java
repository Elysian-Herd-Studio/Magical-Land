package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.SplittableRandom;
import java.util.function.Function;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.core.animation.Animation;

import static top.elysianherd.magicaland.client.emote.EmoteMotion.smooth;

final class SwimSprint {
    private static final float RAD = (float) Math.toRadians(1);
    private final int[] cues = new int[32];
    private final int period;

    SwimSprint(long seed) {
        var random = new SplittableRandom(seed);
        int first = 2 + random.nextInt(3);
        for (int i = 0; i < cues.length; i += 2) {
            cues[i] = first;
            cues[i + 1] = first + 4 + random.nextInt(3);
            first = cues[i + 1] + 3 + random.nextInt(4);
        }
        period = (cues[cues.length - 1] / 2 + 2) * 80;
    }

    // 每秒 80 帧，左右前蹄各自划到胸前时才收拢或放开。
    private static int stroke(int i) {
        return 80 * (i / 2) + (i % 2 == 0 ? 37 : 64);
    }

    private record Rhythm(float left, float right, float chest, float thrust, float open) {
        private static final Rhythm PULL = new Rhythm(0, 0, 0, 0, 0);
    }

    private Rhythm rhythm(double frame) {
        frame = (frame - 122) % period;
        for (int i = 0; i < cues.length; i += 2) {
            int start = cues[i], end = cues[i + 1];
            int a = stroke(start), b = stroke(end), lastIn = stroke(start + 1), lastOut = stroke(end + 1);
            if (frame < a - 13) break;
            if (frame > lastOut + 26) continue;
            return new Rhythm(
                    fold(frame, stroke(start + start % 2), stroke(end + end % 2)),
                    fold(frame, stroke(start | 1), stroke(end | 1)),
                    wave(frame, a - 5, lastIn + 18, b - 8, lastOut + 12),
                    wave(frame, a - 6, lastIn + 25, b - 5, lastOut + 26),
                    wave(frame, b - 11, b + 9, b + 13, b + 42));
        }
        return Rhythm.PULL;
    }

    private static float fold(double frame, int on, int off) {
        return wave(frame, on - 13, on + 6, off - 11, off + 10);
    }

    private static float wave(double t, double a, double b, double c, double d) {
        return smooth((t - a) / (b - a)) - smooth((t - c) / (d - c));
    }

    Map<String, float[]> sample(Function<String, Animation> clip, double ageTicks, double releasedTicks,
                                float pitchDegrees, float surface) {
        double phase = (ageTicks * 4 + 38) % 80;
        double release = Math.max(0, releasedTicks);
        Rhythm r = rhythm(ageTicks * 4);
        var pose = PonyReactionPose.sample(clip.apply("dart_pull"), phase / 4);
        var tuck = clip.apply("dart_tuck");
        float drift = smooth(release / 7.6);
        var launch = drift < 1 ? PonyReactionPose.sample(clip.apply("dart_launch"), 0) : null;
        var coast = drift > 0 ? PonyReactionPose.sample(clip.apply("dart_drift"), 0) : null;
        if (pose == null || tuck == null || drift < 1 && launch == null || drift > 0 && coast == null) return null;
        var reach = drift == 0 ? launch : drift == 1 ? coast : PonyGaitTurn.blend(launch, coast, drift);
        float slip = wave((phase / 80 + .126) % 1, .027, .099, .13, .232);
        float[] target = new float[9];
        for (var bone : tuck.boneAnimations()) {
            String name = bone.boneName();
            float[] p = pose.get(name), extension = reach.get(name);
            if (p == null || extension == null) continue;
            boolean front = name.contains("ForeLeg") || name.contains("FrontCalf") || name.contains("FrontHoof");
            boolean hind = name.contains("Hind"), left = name.startsWith("L");
            float weight = front ? (left ? r.left : r.right) : hind ? r.thrust : r.chest;
            if (weight > 0) {
                // 收前蹄时仍让后腿连续蹬水，逐渐把两侧的节奏错开半拍。
                double t = phase;
                if (hind) t += left ? -32.96 + 5.96 * r.thrust : -21.04 - 5.96 * r.thrust;
                t = (t + 80) % 80 / 4;
                PonyGaitTurn.sample(target, 0, bone.rotationKeyFrames(), t);
                PonyGaitTurn.sample(target, 3, bone.positionKeyFrames(), t);
                PonyGaitTurn.sample(target, 6, bone.scaleKeyFrames(), t);
            }
            double lag = front ? -.78 : hind ? 1.284 : switch (name) {
                case "Tail" -> 2.52;
                case "FrontMane", "BackMane" -> 1.2;
                case "Head", "Neck", "leye", "reye" -> -.576;
                default -> 0;
            };
            float kick = smooth((ageTicks - 6.8 - lag) / 8.6) * (1 - smooth((release - Math.max(0, lag)) / 6.4));
            kick *= 1 - (1 - weight) * slip * (hind ? .04f : front ? .16f : .27f);
            for (int i = 0; i < p.length; i++) {
                float cycle = p[i] + (target[i] - p[i]) * weight;
                p[i] = extension[i] + (cycle - extension[i]) * kick;
            }
        }
        float[] body = pose.get("Body"), neck = pose.get("Neck"), head = pose.get("Head");
        if (body == null || neck == null || head == null) return null;
        float dip = 1 - smooth((ageTicks + 1.12) / 5.4);
        float angle = (12.75f - 8.55f * surface) * wave(ageTicks, -3.8, 7.2, 9.4, 24.4);
        float trim = surface * smooth((ageTicks - 7.6) / 18) * (1 - smooth((release - .8) / 14.2));
        float glide = wave(release, 0, 6.4, 9, 17.6);
        float bank = r.left - r.right;
        body[0] -= RAD * (.83f * pitchDegrees + 8 * dip + angle - 6.5f * glide - 4 * trim
                + 1.45f * r.chest - 2.45f * r.open);
        neck[0] -= RAD * (.05f * pitchDegrees + 5.61f * dip - 2 * glide);
        head[0] -= RAD * (.12f * pitchDegrees + 9.33f * (1 - smooth((ageTicks + 1.8) / 8))
                - .32f * angle - 3.6f * glide - 4.6f * trim - 1.68f * r.chest + 1.67f * r.open);
        body[5] -= .92f * wave(ageTicks, 2.4, 7.4, 7.8, 18) + .31f * r.open;
        body[2] += 1.32f * RAD * bank;
        neck[2] -= .43f * RAD * bank;
        head[2] -= .78f * RAD * bank;
        flex(pose.get("LeftEar"), 1, ageTicks, release);
        flex(pose.get("RightEar"), -1, ageTicks, release);
        return pose;
    }

    private static void flex(float[] ear, int side, double age, double release) {
        if (ear == null) return;
        float angle = 11 * wave(age - .44 * side, -2.8, 2.8, 5, 11) + 8.97f * smooth((release - 7.2) / 7.2);
        ear[0] += .79f * RAD * angle;
        ear[2] += .61f * RAD * angle * side;
    }

    static void fit(Map<String, float[]> pose) {
        fit(pose.get("LFrontCalf"), pose.get("LFrontHoof"));
        fit(pose.get("RFrontCalf"), pose.get("RFrontHoof"));
    }

    private static void fit(float[] calf, float[] hoof) {
        if (calf != null && calf[0] < 0) {
            calf[4] = (float) Math.max(calf[4], -1 - 1.5 * Math.sin(calf[0]) * calf[8]);
            calf[5] = (float) Math.min(calf[5], -(1 + calf[4]) / Math.tan(calf[0]) - 1.5);
        }
        if (hoof != null && Math.cos(hoof[0]) > .1) {
            double edge = (1 + hoof[4]) * Math.tan(hoof[0]);
            hoof[5] = (float) MathHelper.clamp((double) hoof[5], edge - (4 / Math.cos(hoof[0]) - 4), edge);
        }
    }
}
