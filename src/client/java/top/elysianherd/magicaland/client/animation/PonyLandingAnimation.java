package top.elysianherd.magicaland.client.animation;

import static top.elysianherd.magicaland.animation.AirAction.*;
import top.elysianherd.magicaland.animation.AirAction;

final class PonyLandingAnimation {
    private PonyLandingAnimation() {}

    static AirAction drop(double height) {
        return height >= 8 ? HIGH : height >= 3 ? MEDIUM : LOW;
    }

    static AirAction contact(double distance, boolean jump, boolean sprint) {
        if (jump && distance < 1.8) return sprint ? RUN_LAND : JUMP_LAND;
        if (distance <= .5) return null;
        return switch (drop(distance)) {
            case HIGH -> HEAVY;
            case MEDIUM -> FIRM;
            default -> LIGHT;
        };
    }

    static int recovery(AirAction action, boolean moving) {
        if (!moving || action == RUN_LAND) return action.ticks;
        return action == HEAVY ? 6 : action == FIRM ? 4 : 3;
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

    static double sample(AirAction action, double elapsed, int left, double partial) {
        // 远离地面时重复空中蹬腿，最后三刻留给伸蹄。
        double time = elapsed + partial;
        if (left <= 3) return Math.max(0, action.ticks - left + partial);
        double approach = action.ticks - left + partial;
        if (action == HIGH) approach += Math.max(0, Math.rint((time - approach) / 7.5)) * 7.5;
        double weight = Math.clamp((7 - left + partial) / 4, 0, 1);
        time += (approach - time) * weight;
        if (action == HIGH && time > 17) time = 9.5 + (time - 9.5) % 7.5;
        return Math.clamp(time, 0, action.ticks - .001);
    }
}
