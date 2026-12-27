package top.elysianherd.magicaland.client.animation;

import top.elysianherd.magicaland.animation.AirAction;

/** 蹲跳的蹬地时间包含在原版跳跃的十二刻内。 */
final class SneakJumpMotion {
    private static final double[] JUMP = new double[AirAction.SNEAK_JUMP.ticks + 1];
    static final double SECONDS_PER_TICK = .677 / AirAction.SNEAK_JUMP.ticks;

    static {
        double velocity = .42;
        for (int i = 1; i < JUMP.length; i++) {
            JUMP[i] = Math.max(0, JUMP[i - 1] + velocity);
            velocity = (velocity - .08) * .98;
        }
    }

    private SneakJumpMotion() {}

    static double vanillaHeight(double time) {
        if (time <= 0 || time >= JUMP.length - 1) return 0;
        int i = (int) time;
        return JUMP[i] + (JUMP[i + 1] - JUMP[i]) * (time - i);
    }

    static double offset(double time) {
        if (time <= 0 || time >= JUMP.length - 1) return 0;
        double s = time * SECONDS_PER_TICK;
        double u = Math.max(0, Math.min(1, (ramp(s - .103, .066) - ramp(s - .643, .034)) / .524));
        double arc = 20.03 / 16 * 4 * u * (1 - u) * (1 + .124 * (.5 - u));
        return arc - vanillaHeight(time);
    }

    private static double ramp(double t, double width) {
        return t <= 0 ? 0 : t < width ? .5 * t * t / width : t - .5 * width;
    }
}
