package top.elysianherd.magicaland.idle;

import java.util.Random;
import java.util.random.RandomGenerator;

/** 每名玩家每游戏刻推进一次，站立时长和冷却分别计时。 */
public final class IdleSchedule {
    public static final int TRANSITION_TICKS = 3;

    public enum Action {
        STRETCH("idle_stretch", 118, 45, 3, 5),
        SCRATCH("idle_scratch", 151, 90, 5, 8),
        DROWSY("idle_drowsy", 120, 120, 5, 10);

        private final String clip;
        private final int duration, waitTicks, minCooldown, maxCooldown;

        Action(String clip, int clipTicks, int seconds, int minMinutes, int maxMinutes) {
            this.clip = clip;
            duration = clipTicks + TRANSITION_TICKS;
            waitTicks = seconds * 20;
            minCooldown = minMinutes * 1200;
            maxCooldown = maxMinutes * 1200;
        }

        public String clip() { return clip; }
        public int duration() { return duration; }

        public static Action fromClip(String name) {
            for (Action action : values()) if (action.clip.equals(name)) return action;
            return null;
        }
    }

    private static final int[] DAY = {0, 5, 15, 30}, NIGHT = {10, 25, 45, 65};
    private final RandomGenerator random;
    private final long[] readyAt = new long[Action.values().length];
    private long now, nextRoll, started;
    private int standingTicks;
    private Action active;

    public IdleSchedule() { this(new Random()); }

    IdleSchedule(RandomGenerator random) { this.random = random; }

    public int elapsed() { return active == null ? 0 : (int) (now - started); }

    static int sleepyChance(boolean night, int rest) {
        if (rest < 3 * 1200) return 0;
        return (night ? NIGHT : DAY)[Math.min(3, rest / 24000)];
    }

    private boolean ready(Action action) {
        return standingTicks >= action.waitTicks && now >= readyAt[action.ordinal()];
    }

    public Action tick(boolean standing, boolean night, int ticksSinceRest) {
        now++;
        if (!standing) standingTicks = 0;
        else if (standingTicks < Action.DROWSY.waitTicks) standingTicks++;
        if (active != null) {
            if (standing && elapsed() < active.duration) return active;
            readyAt[active.ordinal()] = now + random.nextInt(active.minCooldown, active.maxCooldown + 1);
            nextRoll = now + random.nextInt(90 * 20, 180 * 20 + 1);
            active = null;
        }
        if (!standing) return null;
        if (standingTicks == 1)
            nextRoll = Math.max(nextRoll, now + Action.STRETCH.waitTicks - 1 + random.nextInt(301));
        if (now < nextRoll) return null;

        nextRoll = now + random.nextInt(20 * 20, 35 * 20 + 1);
        if (ready(Action.DROWSY) && random.nextInt(100) < sleepyChance(night, ticksSinceRest)) {
            active = Action.DROWSY;
        } else {
            // 未到时间的动作留空，避免刚站稳就总是先伸展。
            int choice = random.nextInt(4);
            if (choice == 0 && ready(Action.STRETCH)) active = Action.STRETCH;
            if (choice == 1 && ready(Action.SCRATCH)) active = Action.SCRATCH;
        }
        if (active != null) started = now;
        return active;
    }
}
