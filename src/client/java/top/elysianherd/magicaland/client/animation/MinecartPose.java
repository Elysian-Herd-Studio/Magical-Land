package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.keyframe.BoneAnimationQueue;
import top.elysianherd.magicaland.client.animation.MinecartMotion.Frame;
import top.elysianherd.magicaland.client.animation.MinecartSupport.Grip;

import static java.lang.Math.*;
import static top.elysianherd.magicaland.client.animation.MinecartMotion.mix;
import static top.elysianherd.magicaland.client.animation.MinecartMotion.ramp;
import static top.elysianherd.magicaland.client.animation.MinecartMotion.span;

final class MinecartPose {
    private final Map<String, float[]> pose;
    private final Frame f;

    private MinecartPose(Animation idle, Frame frame) {
        f = frame;
        pose = PonyReactionPose.sample(idle, f.idleTime() * 20);
    }

    static void apply(Animation idle, Frame frame, float headYaw, float headPitch, Map<String, BoneAnimationQueue> queues) {
        var cart = new MinecartPose(idle, frame);
        if (!cart.pose.containsKey("Body") || !cart.pose.containsKey("Head") || !cart.pose.containsKey("Tail")) return;
        cart.animate(headYaw, headPitch);
        PonyGaitTurn.write(cart.pose, queues);
    }

    // 先混合躯干和支点，最后一次求解四肢，切换时前臂仍贴合车沿。
    private void animate(float headYaw, float headPitch) {
        double t = f.time(), w = f.riding(), v = f.speed(), lean = f.bank(), back = f.reverse();
        double low = f.duck(), start = f.start(), stop = f.brake(), up = f.up(), down = f.down();
        double crest = f.crest(), land = f.land(), restart = f.restart(), settle = f.settle();
        double phase = t * 2 * PI / 21, breath = breath(t) * (1 - .62 * v);
        double flow = (.23 * shake(t) + .24 * sin(4.5 * t)) * v;
        double angle = -61.4 - 1.38 * breath - 9.2 * start + 10.15 * stop + 2.6 * v - 5.75 * up
                + 2.3 * down + .76 * flow + 3.4 * low - 3.7 * back + 4.28 * restart - 3.21 * settle + 1.4 * land;
        double roll = 11.2 * lean + .44 * v * sin(5.13 * t) + 2.03 * back;
        double y = -4.08 + .16 * breath + .27 * start + .67 * stop - .19 * v + .81 * crest
                - .419 * land - (.35 + .31 * (1 - v)) * low + .151 * back + .44 * flow;
        double z = .06 + .045 * breath + .9 * start - 1.46 * stop - .32 * v + .72 * up
                - .48 * down - .55 * low + .20 * back - .5 * restart + .43 * settle;
        blend("Body", angle, 0, roll, .68 * lean + .03 * sin(phase * 3) + .12 * back, y - .24 * lean * lean, z);

        double turn = 18 * f.glance() * (1 - back) + 9 * lean - 101.4 * back + 1.6 * sin(phase * 2);
        double lateTurn = 18 * f.lateGlance() * (1 - back) + 9 * f.lateBank() - 101.4 * back + 1.6 * sin(phase * 2);
        double neckTurn = .28 * lateTurn;
        double look = 5.3 - .93 * breath - 12.62 * f.headStart() + 22.2 * f.headBrake() - 2.9 * v
                + 13.3 * up - 13.26 * down - 4.2 * crest + 4.95 * land + 19.9 * low + 2.15 * back
                + 4.64 * restart - 4.1 * settle + .74 * shake(t - .055) * v;
        double neck = 18.4 - 1.16 * breath - 7.52 * start + 17.65 * stop + 1.96 * v + 3.46 * up
                - 4.18 * down + 29.5 * low - 7.62 * back + 2.3 * restart - 2.8 * settle + 2.62 * land;
        double cant = 7.39 * f.lateBank() - 4.08 * back + 2.64 * stop + .8 * sin(phase * 3) + .54 * flow;
        blend("Neck", neck - angle, neckTurn * .53, cant * .14 + neckTurn * .84,
                .49 * lean + .66 * back, -1.75 - .41 * stop - .66 * low,
                -2.34 + .116 * breath + .14 * start - .21 * stop - .65 * low + .225 * back);
        blend("Head", look - neck, turn - neckTurn, cant * .86, 0, .061 * breath(t - .16) - .38 * low - .17 * stop, 0);
        double peer = span(f.idleTime(), 6.27, 7.44, 8.52, 9.76) * (1 - w);
        double follow = (1 - low) * (1 - back) * (1 - .72 * abs(stop)) * (1 - .91 * peer);
        float[] head = pose.get("Head");
        head[0] -= (float) toRadians(max(-14, min(17, headPitch * .32)) * follow);
        head[1] -= (float) toRadians(24 * sin(toRadians(headYaw - f.yaw())) * follow);

        double lag = 12.62 * (f.headStart() - start) + 22.2 * (stop - f.headBrake());
        double drift = lateTurn - turn;
        for (int side = -1; side <= 1; side += 2) {
            double u = t - (side > 0 ? .066 : .103);
            double wind = v * (.86 + .098 * shake(u) + .1 * sin(u * 7)) + .29 * back;
            double spread = 10 + .95 * breath(u) + 9.42 * wind + 5.7 * down - 6.5 * crest
                    + 14.3 * stop + side * (5.7 * lean + 7.9 * back);
            blend(side > 0 ? "LeftEar" : "RightEar", -6.5 - 22.2 * wind - 43 * low + .54 * lag + 10.1 * crest,
                    -side * (2.8 + .24 * spread) - 12.34 * back + .31 * drift, side * spread + 4.7 * lean, 0, 0, 0);
        }
        blend("FrontMane", lag * .147 + 1.18 * v * (1 - .82 * low) + 9.2 * low, .11 * drift, .27 * flow, 0, 0, 0);
        blend("BackMane", lag * .23 - 7.6 * low + 2.35 * v + .78 * flow, .25 * drift + .91 * lean, .59 * flow, 0, 0, 0);
        // 高发髻随低头动作压向后脑。
        float[] bun = pose.get("Style08BackMane");
        if (bun != null) {
            blend("Style08BackMane", -8 * low, 0, 0, 0, -.48 * low, -.10 * low);
            bun[7] = (float) (1 - .10 * low * w);
        }

        double swing = 1.45 * sin(phase * 4) + .84 * sin(phase * 2) + 7.6 * f.lateBank()
                + 2.16 * v * sin(t * 6) - 4.7 * back + 2.85 * f.regrip();
        double kick = f.headStart() - f.headBrake();
        double lift = 3.9 * v + 2.9 * kick + 2.7 * down + .95 * flow + 5.1 * crest + 2.75 * low;
        blend("Tail", 27.4 - angle + lift, .36 * swing, .47 * roll, 0, 0, 0);
        blend("Style01Tail01", 1.16 * v + 1.31 * flow + 1.9 * kick, .45 * swing, .32 * swing, 0, 0, 0);
        blend("Style01Tail02", 1.48 * v * sin(8.21 * t - .95) + .69 * sin(phase * 5 - .92) + 3.21 * abs(kick),
                swing * .87, -swing * .71, 0, 0, 0);

        float[] body = pose.get("Body"), tail = pose.get("Tail");
        Grip left = grip(1), right = grip(-1);
        double commonLift = min(left.lift(), right.lift());
        MinecartSupport.solve(this::set, -toDegrees(body[0]), toDegrees(body[2]), body[3], body[4], body[5],
                plant(left, commonLift), plant(right, commonLift), mix(body[3], .19 * lean, w),
                mix(9.05 + .075 * idleBreath(.38), 9.05 + .065 * breath(t - .25) + .16 * v + .45 * crest + .38 * stop - .23 * low, w),
                mix(5.26 + .06 * idleBreath(0), 5.26 + .061 * breath + .28 * v - .22 * stop - .18 * low, w),
                -toDegrees(tail[0]), -toDegrees(tail[1]), toDegrees(tail[2]));
    }

    private static Grip plant(Grip grip, double lift) {
        if (lift <= 0) return grip;
        return new Grip(grip.bend(), grip.lift() - lift, grip.slide(), grip.spread(), grip.yaw(), grip.tuck());
    }

    private Grip grip(int side) {
        boolean left = side > 0;
        double t = f.idleTime() - (left ? .023 : .072);
        double glance = span(t, 1.28, 1.91, 3.16, 4.16), peer = span(t, 6.27, 7.44, 8.52, 9.76);
        double loose = left ? span(t, 1.53, 1.81, 1.81, 2.18) : span(t, 9.15, 9.51, 9.51, 9.93);
        double shift = left ? span(t, 1.63, 2.06, 6.21, 7.57) : span(t, 6.35, 7.5, 9.27, 9.78);
        Grip parked = new Grip(1.45 * sin((t - .4) * PI * .5) + 1.15 * side + (left ? -6 : 1.9) * glance - 6.8 * peer - 5.4 * loose,
                loose * (left ? 1.24 : .82), -.21 * side + .52 * shift + .32 * loose - .23 * peer,
                .12 + .39 * shift + .18 * loose, -side * 2.3 + 3.65 * glance - 2.2 * peer + side * 2.8 * loose,
                4.4 * loose + 1.7 * side * glance);
        if (f.riding() == 0) return parked;
        double u = f.time() - (left ? .023 : .072);
        double rattle = f.speed() * (.58 * sin(12.36 * u - .62) + .26 * sin(18.6 * u) + .16 * sin(6.7 * u));
        double start = f.start(), stop = f.brake(), low = f.duck(), back = f.reverse();
        double bank = ramp(.12, .95, -side * f.lateBank());
        double grip = left ? f.regrip() : max(0, f.restart());
        double hop = f.crest() * (left ? f.down() : 1 - f.down());
        double bounce = left ? max(0, start) : 0;
        double coast = max(0, f.headBrake());
        Grip driving = new Grip(1.28 * sin(u * 10 * PI / 21 - .79) + side * 1.3 - 2.7 * f.speed() + 1.72 * rattle
                + 8.4 * start - 6.4 * side * f.bank() - 10.5 * bank + 6.93 * f.up() + 7.6 * f.crest() - 7.61 * f.land()
                - 1.31 * f.down() - 6.56 * hop - 5.34 * low - 11.5 * stop - 8.25 * grip
                + (left ? -3.1 : 2.84) * back - 4.9 * f.restart() + 4.27 * f.settle() - 4.7 * bounce,
                1.94 * bank + 1.12 * grip + .81 * hop + .78 * bounce,
                -.21 * side + .43 * start + .7 * bank + .21 * f.up() + .22 * hop - .18 * low - .59 * coast
                        - .33 * stop + .49 * grip - .23 * f.restart() + .22 * f.settle(),
                .17 + .63 * bank + .12 * hop + .25 * coast + .38 * grip + side * .19 * back + .27 * stop,
                -side * 2.6 + 6.7 * f.bank() + side * (2.21 * start - .8 * f.speed() - .6 * low - .92 * stop)
                        + 3.6 * back + .73 * rattle,
                3.45 * bank + 3.9 * grip - 1.4 * start + .73 * rattle + 1.9 * hop - 2.53 * stop);
        return parked.interpolate(driving, f.riding());
    }

    private double idleBreath(double delay) {
        double phase = f.idleTime() * PI / 6;
        return .87 * sin(phase * 3 - .6 - delay + .192 * sin(2 * phase)) + .13 * sin(6 * phase - .7 - 2 * delay);
    }

    private static double breath(double t) {
        return .85 * sin(t * 10 * PI / 21 - .62) + .15 * sin(t * 20 * PI / 21 - .2);
    }

    private static double shake(double t) {
        return .59 * sin(12.36 * t) + .3 * sin(18.6 * t + .73) + .11 * sin(26.63 * t + .25);
    }

    private void blend(String key, double rx, double ry, double rz, double x, double y, double z) {
        float[] p = pose.get(key);
        if (p == null) return;
        double w = f.riding();
        p[0] = (float) mix(p[0], -toRadians(rx), w);
        p[1] = (float) mix(p[1], -toRadians(ry), w);
        p[2] = (float) mix(p[2], toRadians(rz), w);
        p[3] = (float) mix(p[3], x, w);
        p[4] = (float) mix(p[4], y, w);
        p[5] = (float) mix(p[5], z, w);
    }

    private void set(String key, double rx, double ry, double rz, double x, double y, double z) {
        pose.put(key, new float[]{(float) -toRadians(rx), (float) -toRadians(ry), (float) toRadians(rz),
                (float) x, (float) y, (float) z, 1, 1, 1});
    }
}
