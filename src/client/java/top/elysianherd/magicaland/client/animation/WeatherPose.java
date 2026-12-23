package top.elysianherd.magicaland.client.animation;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.joml.Quaternionf;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.keyframe.BoneAnimationQueue;
import software.bernie.geckolib.animation.keyframe.AnimationPoint;
import software.bernie.geckolib.animation.keyframe.AnimationPointQueue;
import top.elysianherd.magicaland.idle.WeatherSchedule;
import top.elysianherd.magicaland.idle.WeatherSchedule.Action;
import static top.elysianherd.magicaland.client.emote.EmoteMotion.smooth;

public final class WeatherPose {
    private WeatherPose() {}

    private record Cue(int frame, String mode) {}

    private static final Cue[] RAIN = {
            new Cue(0, "normal"), new Cue(17, "wink"), new Cue(24, "doubt"), new Cue(38, "normal"),
            new Cue(41, "up"), new Cue(62, "scared"), new Cue(73, "pinch"), new Cue(87, "closed"),
            new Cue(99, "peek"), new Cue(117, "squint"), new Cue(135, "closed"), new Cue(142, "pinch"),
            new Cue(177, "closed"), new Cue(190, "half"), new Cue(202, "up"), new Cue(217, "pinch"),
            new Cue(224, "squint"), new Cue(234, "half"), new Cue(242, "sad"), new Cue(279, "closed"),
            new Cue(284, "normal")};
    private static final Cue[] WIPE = {
            new Cue(0, "normal"), new Cue(11, "wink"), new Cue(17, "squint"), new Cue(32, "half"),
            new Cue(42, "squint"), new Cue(54, "closed"), new Cue(65, "pinch"), new Cue(78, "closed"),
            new Cue(87, "peek"), new Cue(94, "closed"), new Cue(99, "pinch"), new Cue(112, "closed"),
            new Cue(123, "half"), new Cue(134, "normal"), new Cue(151, "wink"), new Cue(157, "half"),
            new Cue(166, "sad"), new Cue(181, "closed"), new Cue(186, "normal")};
    private static final Cue[] SHAKE = {
            new Cue(0, "normal"), new Cue(7, "half"), new Cue(20, "squint"), new Cue(27, "closed"),
            new Cue(37, "pinch"), new Cue(85, "closed"), new Cue(99, "peek"), new Cue(110, "half"),
            new Cue(121, "normal"), new Cue(137, "closed"), new Cue(143, "normal")};
    private static final Cue[] FRONT = {
            new Cue(0, "normal"), new Cue(47, "half"), new Cue(49, "scared"), new Cue(55, "pinch"),
            new Cue(72, "closed"), new Cue(81, "peek"), new Cue(93, "squint"), new Cue(102, "doubt"),
            new Cue(134, "half"), new Cue(141, "closed"), new Cue(146, "normal")};
    private static final Cue[] SIDE = {
            new Cue(0, "normal"), new Cue(46, "doubt"), new Cue(52, "scared"), new Cue(55, "pinch"),
            new Cue(70, "closed"), new Cue(78, "peek"), new Cue(90, "squint"), new Cue(102, "doubt"),
            new Cue(133, "half"), new Cue(142, "closed"), new Cue(147, "normal")};
    private static final Cue[] REAR = {
            new Cue(0, "normal"), new Cue(55, "scared"), new Cue(61, "pinch"), new Cue(68, "scared"),
            new Cue(79, "half"), new Cue(83, "normal"), new Cue(98, "squint"), new Cue(107, "normal"),
            new Cue(124, "closed"), new Cue(130, "normal"), new Cue(145, "half"), new Cue(151, "doubt"),
            new Cue(182, "half"), new Cue(192, "closed"), new Cue(198, "half"), new Cue(203, "normal")};
    private static final Cue[] BEHIND = {
            new Cue(0, "normal"), new Cue(55, "scared"), new Cue(60, "pinch"), new Cue(72, "closed"),
            new Cue(79, "peek"), new Cue(90, "squint"), new Cue(101, "doubt"), new Cue(134, "half"),
            new Cue(140, "closed"), new Cue(144, "normal")};
    private static final Cue[] LIGHT = {
            new Cue(0, "normal"), new Cue(55, "closed"), new Cue(62, "half"), new Cue(67, "normal")};
    private static final Cue[] ENTER = {
            new Cue(0, "squint"), new Cue(11, "closed"), new Cue(16, "half"), new Cue(25, "squint"),
            new Cue(31, "half"), new Cue(40, "normal")};

    public record Frame(Action action, int angle, int strength, double age, int cut) {
        public String clip() { return action.clip(angle); }
        public boolean overlay() { return action == Action.ENTER || cut >= 0; }

        ClientWeather.Face face() {
            int d = Math.abs(angle);
            float gaze = 0;
            double time = cut < 0 ? age : cut;
            Cue[] cues = switch (action) {
                case RAIN -> RAIN;
                case WIPE -> WIPE;
                case SHAKE -> SHAKE;
                case LIGHT -> LIGHT;
                case ENTER -> ENTER;
                default -> d < 48 ? FRONT : d < 117 ? SIDE : BEHIND;
            };
            if (action.splash() && action != Action.LIGHT) {
                if (d <= 90) {
                    gaze = -smooth(d / 90.) * (.68f * window(age, 22.2, 24.6, 27.4, 31)
                            + .92f * window(age, 38, 40.8, 65.8, 70.6));
                } else {
                    gaze = -.98f * window(age, 38, 40.4, 65.8, 70.4);
                    if (d > 153) {
                        var look = new Look(angle, age);
                        if (look.scan > .15) {
                            cues = REAR;
                            time = age < look.cross ? look.first() : look.last();
                        }
                        float glance = window(age, 37.28, 39.64, look.cross - 6.28, look.cross - 3.58)
                                - window(age, look.cross - 3.58, look.cross - .28, look.end - 17.4, look.end - 10.6);
                        gaze += (glance - gaze) * smooth(look.scan / .38);
                    }
                }
                float k = smooth((strength - 31) / 61.);
                if (k < .86f) gaze *= .24f + .76f * k;
            }
            int frame = (int) Math.floor(time * 2 + 1.e-6);
            int i = cues.length - 1;
            while (i > 0 && frame < cues[i].frame) i--;
            String mode = cues[i].mode;
            if (cut >= 0 && age - cut >= 1.5) {
                double dt = age - cut;
                mode = dt < 3.5 && cut > 10 && cut < 49 ? "closed" : dt < 6 && cut > 3 && cut < 66 ? "half" : "normal";
            }
            return new ClientWeather.Face(mode, angle < 0, angle < 0 ? -gaze : gaze);
        }
    }

    // 水花越靠近正后方，小马越容易先看错一边。眼神跟着两次回头的节奏走。
    private record Look(double age, double scan, double cross, double peak, double end) {
        Look(int angle, double age) { this(age, WeatherSchedule.scan(angle)); }
        Look(double age, double scan) { this(age, scan, 45.4 + 18.68 * scan, 54.4 + 17.33 * scan, 80 + 28 * scan); }

        double first() {
            return age < 40.8 ? age : 40.8 + (age - 40.8) * 23.28 / (cross - 40.8);
        }

        double last() {
            if (age <= cross) return 64.08 + (age - cross) * (.85 + .15 * scan);
            if (age <= peak) return 64.08 + 7.65 * (age - cross) / (peak - cross);
            return Math.min(108, 71.73 + 36.27 * (age - peak) / (end - peak));
        }
    }

    private static float window(double t, double a, double b, double c, double d) {
        return smooth((t - a) / (b - a)) * (1 - smooth((t - c) / (d - c)));
    }

    static void apply(Frame frame, Function<String, Animation> clips, Map<String, BoneAnimationQueue> queues) {
        if (frame.action == Action.ENTER) enter(queues, frame.age);
        else if (frame.cut >= 0) follow(queues, clips.apply(frame.clip()), frame);
        else if (frame.action.splash()) splash(queues, clips, frame);
    }

    private static void splash(Map<String, BoneAnimationQueue> queues, Function<String, Animation> clips, Frame f) {
        int d = Math.abs(f.angle);
        if (f.action == Action.LIGHT) return;
        float power = smooth((f.strength - 31) / 61.);
        float enter = smooth((f.age - WeatherSchedule.RELEASE) / 3.);
        if (power == 1 && enter == 1 && (d % 45 == 0 || d >= 176)) return;
        var pose = PonyReactionPose.sample(clips.apply(f.clip()), f.age);
        if (pose == null) return;
        if (d % 45 != 0 && d < 176) {
            if (d <= 90) {
                var front = PonyReactionPose.sample(clips.apply(Action.FRONT.clip(f.angle)), f.age);
                var side = PonyReactionPose.sample(clips.apply(Action.SIDE.clip(f.angle)), f.age);
                if (front != null && side != null) {
                    pose = blend(front, side, smooth(d / 90.));
                    turn(pose, f, 19.2 * Math.sin(Math.PI * d / 90), true);
                }
            } else {
                var behind = behind(clips.apply(Action.REAR.clip(f.angle)), f);
                if (behind != null) {
                    float k = smooth((d - 90) / 64.);
                    var side = k < 1 ? PonyReactionPose.sample(clips.apply(Action.SIDE.clip(f.angle)), f.age) : null;
                    pose = side == null ? behind : blend(side, behind, k);
                    if (d < 153) turn(pose, f, 19 * Math.sin(Math.PI * (d - 90) / 63) * (1 - k), false);
                }
            }
        }
        if (power < 1) {
            var light = PonyReactionPose.sample(clips.apply(Action.LIGHT.clip(f.angle)), Math.min(44, f.age));
            if (light != null) pose = blend(pose, light, 1 - power);
        }
        if (enter < 1) pose = blend(pose, Map.of(), 1 - enter);
        PonyGaitFeet.pinStanding(pose);
        PonyGaitTurn.write(pose, queues);
    }

    private static void turn(Map<String, float[]> pose, Frame f, double degrees, boolean front) {
        double angle = Math.copySign(Math.toRadians(degrees), f.angle);
        float[] head = pose.get("Head"), neck = pose.get("Neck");
        if (head != null) head[1] -= (float) (angle * (front ? .67 : .79) * window(f.age, 44.7, 53.8, 66.2, 74.8));
        if (neck != null) neck[1] -= (float) (angle * (front ? .33 * window(f.age, 46, 55.4, 67.2, 76)
                : .21 * window(f.age, 45.4, 55.8, 66.2, 75.8)));
    }

    private static Map<String, float[]> behind(Animation clip, Frame f) {
        if (clip == null) return null;
        var look = new Look(f.angle, f.age);
        float weight = smooth((f.age - look.cross + 3) / 4.72);
        if (weight >= 1) return PonyReactionPose.sample(clip, look.last());
        var pose = PonyReactionPose.sample(clip, Math.min(40.8, f.age));
        if (look.scan > 0 && f.age > 40.8)
            pose = blend(pose, PonyReactionPose.sample(clip, Math.min(64.08, look.first())), (float) look.scan);
        if (weight > 0) pose = blend(pose, PonyReactionPose.sample(clip, look.last()), weight);
        int sign = f.angle < 0 ? -1 : 1;
        double ear = (1 - look.scan) * window(f.age, 24.34, 26.9, 28.2, 31);
        double deflect = (1 - look.scan) * window(f.age, 25.6, 29.6, 34.2, 44.4);
        float[] e = pose.get(sign > 0 ? "RightEar" : "LeftEar"), h = pose.get("Head");
        if (e != null) {
            e[0] += (float) Math.toRadians(16 * ear);
            e[2] -= (float) Math.toRadians(sign * 15 * ear);
        }
        if (h != null) {
            h[2] += (float) Math.toRadians(sign * 6 * deflect);
            h[1] += (float) Math.toRadians(sign * 7 * deflect);
        }
        return pose;
    }

    private static final float[] REST = {0, 0, 0, 0, 0, 0, 1, 1, 1};

    private static Map<String, float[]> blend(Map<String, float[]> a, Map<String, float[]> b, float weight) {
        if (b == null) return a;
        a.forEach((name, p) -> {
            if (name.endsWith("Wing")) return;
            float[] v = b.getOrDefault(name, REST);
            if ("Head".equals(name)) {
                var r = new Quaternionf().rotationZYX(p[2], p[1], p[0]);
                var goal = new Quaternionf().rotationZYX(v[2], v[1], v[0]);
                r.nlerp(goal, weight);
                // 与模型的 ZYX 顺序一致，避免大幅回头时俯仰角翻转。
                p[0] = (float) Math.atan2(r.w * r.x + r.y * r.z, .5 - r.x * r.x - r.y * r.y);
                p[1] = (float) Math.asin(Math.clamp(2. * (r.w * r.y - r.z * r.x), -1, 1));
                p[2] = (float) Math.atan2(r.w * r.z + r.x * r.y, .5 - r.y * r.y - r.z * r.z);
            } else {
                for (int i = 0; i < 3; i++) p[i] += (v[i] - p[i]) * weight;
            }
            for (int i = 3; i < 6; i++) p[i] += (v[i] - p[i]) * weight;
        });
        return a;
    }

    // 步态过渡会带入上一帧的甩头角度。把这部分留给 follow 计算，避免重复叠加。
    static void clearShakeStart(Map<String, BoneAnimationQueue> queues) {
        for (String name : List.of("Head", "Neck", "LeftEar", "RightEar", "FrontMane", "BackMane", "Tail")) {
            var q = queues.get(name);
            if (q == null) continue;
            for (var axis : List.of(q.rotationXQueue(), q.rotationYQueue(), q.rotationZQueue(),
                    q.positionXQueue(), q.positionYQueue(), q.positionZQueue())) {
                var p = axis.poll();
                if (p != null) axis.add(new AnimationPoint(p.keyFrame(), p.currentTick(), p.transitionLength(),
                        0, p.animationEndValue()));
            }
        }
    }

    private static void add(AnimationPointQueue q, float amount) {
        PonyGaitTurn.set(q, amount + (q.isEmpty() ? 0 : PonyGaitTurn.value(q)));
    }

    private static void rotate(BoneAnimationQueue q, double x, double y, double z) {
        if (q == null) return;
        add(q.rotationXQueue(), (float) -Math.toRadians(x));
        add(q.rotationYQueue(), (float) -Math.toRadians(y));
        add(q.rotationZQueue(), (float) Math.toRadians(z));
    }

    private static double curve(double t, double... keys) {
        for (int i = 2; i < keys.length; i += 2)
            if (t <= keys[i]) return keys[i - 1] + (keys[i + 1] - keys[i - 1]) * smooth((t - keys[i - 2]) / (keys[i] - keys[i - 2]));
        return keys[keys.length - 1];
    }

    private static void enter(Map<String, BoneAnimationQueue> queues, double tick) {
        double t = tick / 20;
        double k = smooth(tick / 2);
        double roll = curve(t, 0, 3.5, .16, 4.5, .32, -3.3, .435, .64, .61, -2, .72, 1.8, .82, -.71, 1.15, .85, 1.38, 0) * k;
        double pitch = curve(t, 0, 5.7, .14, 6.3, .306, 9.7, .49, 5.6, .648, 8.1, .876, 2.2, 1.07, -1.05, 1.38, 0) * k;
        rotate(queues.get("Head"), .66 * pitch, -.53 * roll, roll);
        rotate(queues.get("Neck"), .34 * pitch, -.17 * roll, .25 * roll);
        for (int s = -1; s <= 1; s += 2) {
            double x = t - (s < 0 ? .064 : 0);
            double fold = curve(x, 0, 25, .11, 28, .195, 18, .315, 61, .414, 3, .51, 17, .582, 12,
                    .68, 47, .778, -5, .88, 14, 1.05, 8, 1.305, 0) * k;
            double flick = curve(x, .05, 0, .29, 20, .422, -14, .51, 4, .616, -3, .689, 16, .809, -8, .956, 2, 1.15, 0);
            rotate(queues.get(s > 0 ? "LeftEar" : "RightEar"), .29 * fold + .8 * flick, -s * (.14 * fold - .5 * flick), s * fold);
        }
        rotate(queues.get("FrontMane"), -.11 * pitch, .12 * roll, -.17 * roll);
        rotate(queues.get("BackMane"), -.13 * pitch, .2 * roll, -.36 * roll);
    }

    // 迈步后腿立刻跟随位移，头、耳和鬃毛分开消掉甩水时的惯性。
    private static void follow(Map<String, BoneAnimationQueue> queues, Animation shake, Frame f) {
        double t = (f.age - f.cut) / 20;
        if (t < 0 || t > .53) return;
        var pose = PonyReactionPose.sample(shake, Math.min(80, f.cut + 1.86 * (1 - Math.exp(-t / .093))));
        if (pose == null) return;
        pose.forEach((name, p) -> {
            double span = switch (name) {
                case "LeftEar", "RightEar" -> .525;
                case "Head" -> .385;
                case "Neck" -> .30;
                case "FrontMane", "BackMane" -> .44;
                case "Tail" -> .225;
                default -> 0;
            };
            var q = queues.get(name);
            if (q == null || span == 0 || t >= span) return;
            float weight = 1 - smooth(t / span);
            if (!"Tail".equals(name)) weight -= (float) (.129 * Math.sin(Math.PI * smooth((t / span - .60) / .4)));
            add(q.rotationXQueue(), p[0] * weight);
            add(q.rotationYQueue(), p[1] * weight);
            add(q.rotationZQueue(), p[2] * weight);
            if (p[3] != 0 || p[4] != 0 || p[5] != 0) {
                add(q.positionXQueue(), p[3] * weight);
                add(q.positionYQueue(), p[4] * weight);
                add(q.positionZQueue(), p[5] * weight);
            }
        });
        double amp = curve(t, 0, 0, .093, .48, .18, -1, .295, .45, .415, -.15, .53, 0)
                * smooth(f.cut / 10.2) * smooth((80 - f.cut) / 17.);
        rotate(queues.get("Head"), 1.2 * amp, -2.3 * amp, 2.46 * amp);
        rotate(queues.get("LeftEar"), 5.6 * amp, -2.8 * amp, 8.7 * amp);
        rotate(queues.get("RightEar"), 5.6 * amp, 2.8 * amp, -1.3 * amp);
    }
}
