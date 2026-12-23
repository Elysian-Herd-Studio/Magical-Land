package top.elysianherd.magicaland.client.animation;

import static top.elysianherd.magicaland.animation.AirAction.*;
import top.elysianherd.magicaland.animation.AirAction;

final class PonyLandingAnimation {
    private static final double KICK_PERIOD = 7.5;

    private PonyLandingAnimation() {}

    static AirAction drop(double height) {
        return height >= 12 ? HIGH : height >= 6 ? MEDIUM : LOW;
    }

    static AirAction contact(double distance, boolean jump, boolean sprint) {
        if (jump && distance < 3) return sprint ? RUN_LAND : JUMP_LAND;
        if (distance <= .5) return null;
        return distance >= 8 ? HEAVY : distance >= 3 ? FIRM : LIGHT;
    }

    static int recovery(AirAction action, boolean moving) {
        if (!moving || action == RUN_LAND) return action.ticks;
        if (action.sneakLand()) return 6;
        return action == HEAVY ? 7 : action == FIRM ? 5 : 4;
    }

    static double probeDepth(double velocity) {
        return Math.max(16, Math.min(32, -10 * velocity));
    }

    static int remaining(double gap, double velocity) {
        double dy = Math.min(-.001, velocity);
        for (int i = 1; i <= 24; i++) {
            gap += dy;
            if (gap <= 1e-5) return i;
            dy = (dy - .08) * .98;
        }
        return 25;
    }

    static double advance(AirAction action, double time, int left) {
        if (left >= 25) return time + 1;
        // 剩余时间均分给空中动作，最后三刻按原速伸蹄。
        int available = left - 3;
        double need = action.ticks - 3 - time;
        if (action == HIGH && available > 0 && need >= 0) {
            double extra = Math.rint((available - need) / KICK_PERIOD);
            need += Math.max(0, extra) * KICK_PERIOD;
        }
        if (available > 0 && need > 0) return time + need / available;
        // 伸蹄时跨过台阶，沿当前姿势继续接近触地帧。
        return time + Math.max(0, (action.ticks - 1 - time) / (left - 1));
    }

    static double kickPhase(double time) {
        int end = HIGH.ticks - 3;
        return time > end ? end - KICK_PERIOD + (time - end) % KICK_PERIOD : time;
    }
}
