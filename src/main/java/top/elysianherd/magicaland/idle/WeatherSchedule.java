package top.elysianherd.magicaland.idle;

import java.util.random.RandomGenerator;

public final class WeatherSchedule {
    public enum Action {
        RAIN("idle_rain", 150), WIPE("idle_wipe", 99), ENTER("shelter_enter", 28), SHAKE("idle_shake", 80),
        FRONT("splash_front", 80), DIAGONAL("splash_front_angle", 80), SIDE("splash_side", 80),
        BEHIND("splash_back_angle", 80), REAR("splash_rear", 108), LIGHT("splash_light", 44);

        public final String clip;
        public final int ticks;

        Action(String clip, int ticks) {
            this.clip = clip;
            this.ticks = ticks;
        }

        public int duration(int angle) {
            return this == REAR ? (int) Math.ceil(80 + 28 * scan(angle)) : ticks;
        }

        public boolean splash() { return clip.startsWith("splash_"); }
        public String clip(int angle) { return splash() && angle < 0 ? clip + "_mirror" : clip; }
    }

    public static final int RELEASE = 17;
    public static final int WAIT = 14;
    private static final int SOAK = 100, DRY = 120;
    public static final double RANGE = 3.7;
    private final RandomGenerator random;
    private int wetTicks, dryTicks, still, rainAt, wipeAt;
    private long now, start, nextRain, nextEnter, nextShake, nextWipe, nextSplash;
    private boolean soaked;
    private Action action;
    private int angle, strength;
    private int source = -1;

    public WeatherSchedule(RandomGenerator random) { this.random = random; }

    public Action action() { return action; }
    public int elapsed() { return action == null ? 0 : (int) (now - start); }
    public int angle() { return angle; }
    public int strength() { return strength; }
    public int source() { return source; }
    public boolean releasing() { return action == Action.SHAKE && elapsed() == RELEASE; }

    private void play(Action next) {
        action = next;
        start = now;
        strength = 100;
        angle = 0;
        source = -1;
    }

    public void tick(boolean raining, boolean available, boolean standing) {
        now++;
        if (action != null && (elapsed() >= action.duration(angle) || !available
                || action != Action.ENTER && !standing
                || (action == Action.RAIN || action == Action.WIPE) && !raining
                || (action == Action.SHAKE || action == Action.ENTER) && raining)) play(null);
        if (raining) {
            if (wetTicks == 0) {
                rainAt = random.nextInt(60, 121);
                wipeAt = random.nextInt(600, 1001);
            }
            dryTicks = 0;
            if (wetTicks < 1200) wetTicks++;
            if (wetTicks >= SOAK && now >= nextShake) soaked = true;
            still = standing ? Math.min(still + 1, WAIT) : 0;
            if (action != null || !available || still < WAIT) return;
            if (wetTicks >= wipeAt && now >= nextWipe) {
                play(Action.WIPE);
                nextWipe = now + random.nextInt(2400, 6001);
                rainAt = Integer.MAX_VALUE;
            } else if (wetTicks >= rainAt && wetTicks < 300 && now >= nextRain) {
                play(Action.RAIN);
                rainAt = Integer.MAX_VALUE;
                nextRain = now + 2400;
            }
            return;
        }

        if (!soaked) {
            wetTicks = still = 0;
            return;
        }
        if (++dryTicks >= DRY) {
            soaked = false;
            wetTicks = still = 0;
            return;
        }
        if (dryTicks == 1) {
            still = 0;
            if (available && action == null && now >= nextEnter) {
                play(Action.ENTER);
                nextEnter = now + DRY;
            }
        }
        if (!standing || !available || action != null && action != Action.ENTER) {
            still = 0;
            return;
        }
        if (++still > WAIT) {
            play(Action.SHAKE);
            soaked = false;
            wetTicks = still = 0;
            nextShake = now + 600;
        }
    }

    public static double scan(int angle) {
        double u = Math.clamp((Math.abs(angle) - 153) / 23., 0, 1);
        return u * u * (3 - 2 * u);
    }

    public static boolean walking(String main) {
        return main != null && switch (main) {
            case "walk", "walk_left", "walk_right", "backward_walk", "slow_walk", "slow_walk_earsdown",
                    "slowed_walk", "slowed_walk_earsdown", "weary_walk", "slowed_backward_walk" -> true;
            default -> false;
        };
    }

    boolean canReact() {
        return action == null && now >= nextSplash;
    }

    // 每次甩水只在水滴脱离鬃毛时判定一次，受溅不增加淋雨时间。
    boolean splash(int entityId, double distance, double side, int degrees) {
        if (!canReact() || !(distance > 0 && distance < RANGE)) return false;
        double t = Math.clamp((distance - 2.25) / (RANGE - 2.25), 0, 1);
        double power = 1 - t * t * (3 - 2 * t);
        if (random.nextDouble() >= (.22 + .78 * side) * (.35 + .65 * power)) return false;
        int d = Math.abs(degrees);
        play(power < .575 ? Action.LIGHT : d < 23 ? Action.FRONT : d < 68 ? Action.DIAGONAL
                : d < 113 ? Action.SIDE : d <= 153 ? Action.BEHIND : Action.REAR);
        start = now - RELEASE;
        angle = degrees;
        strength = (int) Math.round(power * 100);
        source = entityId;
        nextSplash = now + 300;
        return true;
    }

    static int bearing(double dx, double dz, float yaw) {
        double a = Math.toRadians(yaw);
        return (int) Math.round(Math.toDegrees(Math.atan2(-dx * Math.cos(a) - dz * Math.sin(a),
                -dx * Math.sin(a) + dz * Math.cos(a))));
    }

    static double lateral(double dx, double dz, float yaw) {
        double a = Math.toRadians(yaw);
        return Math.min(1, Math.abs(dx * Math.cos(a) + dz * Math.sin(a)) / Math.hypot(dx, dz));
    }
}
