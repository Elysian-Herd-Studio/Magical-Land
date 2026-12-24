package top.elysianherd.magicaland.client.animation;

import java.util.Random;
import static top.elysianherd.magicaland.client.animation.ReactionMotion.ramp;

/** 用游戏刻记录睡眠和起床，离开镜头期间也继续计时。 */
public final class SleepMotion {
    private static final int ENTER = 40, BREATH = 80, YAWN = 63, RUB = 125, RELEASE = 10;
    private enum Dream {
        RUN("sleep_dream_run", 120), TWITCH("sleep_twitch", 80), STRETCH("sleep_stretch", 140);
        final String clip;
        final int ticks;

        Dream(String clip, int ticks) {
            this.clip = clip;
            this.ticks = ticks;
        }
    }

    public record Frame(String clip, double seconds, double movingFor) {
        public float eyelidLift() {
            if (!clip.startsWith("wake_")) return 0;
            return .355f * (ramp(seconds, .24, 1.215) - ramp(seconds, 1.215, 2.23));
        }

        public String eyes() {
            double t = seconds;
            return switch (clip) {
                case "sleep_enter" -> t < .093 ? "half" : t >= .166 && t < .344 ? "scrunched" : "closed";
                case "sleep_twitch" -> t >= 1.015 && t < 1.251 ? "scrunched" : "closed";
                case "sleep_stretch" -> t >= 1.69 && t < 3.2 ? "scrunched" : "closed";
                case "wake_rub", "wake_yawn" -> wakeEyes(t);
                default -> "closed";
            };
        }

        private String wakeEyes(double t) {
            if (t < 2.085) return t < .11 ? "closed" : t < .397 ? "half" : t < .89 ? "closed"
                    : t < 1.535 ? "scrunched" : "closed";
            if (movingFor >= 0 && t - movingFor < 2.4)
                return t < 2.581 ? "half" : t < 2.742 ? "closed" : t < 2.994 ? "half" : null;
            if (movingFor >= .06) return movingFor < .36 && t < 5.75 ? "half" : null;
            return t < 3.03 ? "half" : t < 4.878 ? "closed" : t < 5.268 ? "half"
                    : t < 5.431 ? "closed" : t < 5.75 ? "half" : null;
        }

        float viewWeight() {
            float normal = ramp(seconds, 5.35, 6.25);
            if (movingFor < 0) return normal;
            return Math.max(normal, ramp(seconds, 2.15, 3.15) * ramp(movingFor, .06, .48));
        }
    }

    private final Random random;
    private final int start;
    private int nextDream, wake = -1, move = -1;
    private Dream dream;

    SleepMotion(int start, long seed) {
        this.start = start;
        random = new Random(seed);
        nextDream = start + ENTER;
        var options = Dream.values();
        dream = options[random.nextInt(options.length)];
    }

    boolean waking() { return wake >= 0; }

    void sleep(int tick) {
        while (tick >= nextDream + dream.ticks) {
            nextDream += dream.ticks + (2 + random.nextInt(4)) * BREATH;
            var options = Dream.values();
            dream = options[(dream.ordinal() + 1 + random.nextInt(options.length - 1)) % options.length];
        }
    }

    Frame sleepingFrame(int tick, float partial) {
        double fraction = Math.max(0, Math.min(.9999, partial));
        if (tick < start + ENTER) return new Frame("sleep_enter", (tick - start + fraction) / 20.0, -1);
        if (tick >= nextDream) return new Frame(dream.clip, (tick - nextDream + fraction) / 20.0, -1);
        double phase = Math.floorMod(tick - nextDream, BREATH) + fraction;
        return new Frame("sleep", phase / 20.0, -1);
    }

    int awakeTicks(int tick) { return waking() ? tick - wake : 0; }

    boolean advanceWake(int tick, boolean walking) {
        if (!waking()) wake = tick;
        // 一旦迈步，只收回前蹄；中途停下也不再重播揉眼。
        if (move < 0 && walking) move = tick;
        return tick < wake + RUB && (move < 0 || tick < Math.max(wake + YAWN, move + RELEASE));
    }

    Frame wakeFrame(int tick, float partial) {
        return new Frame(move < 0 ? "wake_rub" : "wake_yawn", (tick - wake + partial) / 20.0,
                move < 0 ? -1 : (tick - move + partial) / 20.0);
    }
}
