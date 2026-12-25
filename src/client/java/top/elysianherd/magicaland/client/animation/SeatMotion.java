package top.elysianherd.magicaland.client.animation;

import java.util.UUID;

import static top.elysianherd.magicaland.client.emote.EmoteMotion.smooth;

/** 通用座位上的小动作。按世界时间选取动作，久坐后才会打盹。 */
public final class SeatMotion {
    public static final int BLEND = 4;
    private static final int SWING = 144, DOZE = 216;
    private static final int DOZE_DELAY = 3 * 60 * 20;
    // 每次有 40% 晃蹄、10% 打盹，未坐满时长时跳过打盹。
    private final PonyIdleSchedule schedule = new PonyIdleSchedule(900, 100, DOZE, 50, 24, 201,
            0x716e43b2L, seed -> Math.floorMod(seed, 5));

    public record Frame(String clip, double tick, double faceTick, float viewWeight, boolean halfClosed) {}

    public static boolean isSeat(String name) {
        return "sit".equals(name) || "sit_swing".equals(name) || "sit_doze".equals(name);
    }

    public Frame sample(Object seat, Object world, UUID id, double ticks, long seatedSince, boolean relaxed) {
        var event = schedule.sample(seat, world, id, ticks, relaxed);
        if (event == null) return null;
        boolean doze = event.variant() == 0;
        if (doze && event.at() - seatedSince < DOZE_DELAY) return null;
        double age = ticks - event.at();
        int length = doze ? DOZE : SWING;
        if (age >= length) return null;
        float look = 1 - smooth(age / 12) + smooth((age - length + 19) / 19);
        // 眼型切换与表情轨道使用同一采样点。
        double faceTick = Math.floor(age * 8) / 8;
        double t = faceTick / 20;
        boolean half = doze
                ? blink(t, 1.27) || t > 1.65 && t <= 2.25 || blink(t, 7.39) || blink(t, 9.44)
                : blink(t, .46) || blink(t, 2.15) || (t <= 5.81 && blink(t, 5.77)) || (t >= 6.52 && blink(t, 6.56));
        return new Frame(doze ? "sit_doze" : "sit_swing", age, faceTick, look, half);
    }

    private static boolean blink(double t, double center) {
        double distance = Math.abs(t - center);
        return distance >= .048 && distance < .096;
    }

    public void reset() {
        schedule.reset();
    }
}
