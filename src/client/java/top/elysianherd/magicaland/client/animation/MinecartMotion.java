package top.elysianherd.magicaland.client.animation;

import static java.lang.Math.*;

/** 车头随轨道连续转向。倒车改变乘客的视线，保留上车时选定的支撑边。 */
public final class MinecartMotion {
    private final int cartId;
    private int last = -1;
    private double heading, speed, grade, reverse, duck, ride, peak, glance;
    private final double[] turns = new double[18];
    private int still;
    private boolean backing, rolling;
    private double time;
    private final Pulse start = new Pulse(), brake = new Pulse(), restart = new Pulse(), settle = new Pulse();
    private final Pulse crest = new Pulse(), land = new Pulse(), smile = new Pulse();
    private Frame previous, current;

    public MinecartMotion(int cartId, double yawHint) {
        this.cartId = cartId;
        heading = yawHint;
    }

    public int cartId() { return cartId; }

    public void tick(int tick, double dx, double dz, double yaw, double pitch, boolean tunnel, double upcomingTurn) {
        if (tick == last) return;
        boolean first = current == null;
        if (!first) time += .05;
        last = tick;
        double distance = hypot(dx, dz);
        if (distance > 1.5) distance = 0;
        if (first && distance > .025) heading = toDegrees(atan2(-dx, dz));
        double turn = IEEEremainder(yaw - heading, 180);
        heading += turn;
        double forward = dz * cos(toRadians(heading)) - dx * sin(toRadians(heading));
        double rawGrade = clamp(pitch / 45 * (opposite(yaw, heading) ? -1 : 1), -1, 1);
        double velocity = min(1, distance / .4);
        boolean moving = distance > (rolling ? .009 : .022);
        boolean reversed = moving && abs(forward) > .005 ? forward < 0 : backing;
        if (rolling && (!moving || reversed != backing) && peak > 0) {
            stop();
        } else if (rolling && peak > .52 && velocity < .29 * peak) {
            stop();
            peak = 0;
        }
        if (moving && (!rolling || reversed != backing)) {
            if (!first) (reversed ? restart : start).trigger(time, min(1, .54 + velocity));
            peak = 0;
        }
        if (moving) {
            still = 0;
            backing = reversed;
            peak = max(velocity, peak * .96);
        } else if (++still > 4) backing = false;
        rolling = moving;

        if (!first && moving && abs(grade) > .32 && abs(rawGrade) < .25) {
            if (grade * (backing ? -1 : 1) > 0) crest.trigger(time, speed);
            else land.trigger(time, speed);
        }
        if (!first && moving && rawGrade * (backing ? -1 : 1) < -.35 && abs(grade) < .32) {
            crest.trigger(time, .78 * speed);
            smile.trigger(time, speed);
        }
        double force = moving && !first ? sqrt(velocity) * (backing ? -1 : 1) : 0;
        double bank = corner(turn * force);
        double target = clamp(upcomingTurn / 64, -1, 1) * force;
        glance += (target - glance) * (abs(target) > abs(glance) ? .53 : .31);
        grade += (rawGrade - grade) * (first ? 1 : .38);
        speed += (velocity - speed) * (first ? 1 : .27);
        reverse = approach(reverse, backing ? 1 : 0, first ? 1 : .071);
        duck = approach(duck, tunnel ? 1 : 0, first ? 1 : tunnel ? .128 : .087);
        boolean active = moving || (still < 24 && !first && ride > 0) || duck > 0 || abs(grade) > .05;
        ride = approach(ride, active ? 1 : 0, first ? 1 : active ? .23 : .085);

        double low = ease(duck), free = 1 - low;
        double drift = bank * free;
        double up = max(grade, 0) * free, down = max(-grade, 0) * free;
        previous = current;
        current = new Frame(time, heading, ease(ride), speed, drift, up, down, low,
                ease(reverse) * free, start.impact(time) * free, brake.impact(time) * free,
                restart.impact(time) * free, settle.wave(time, .42, .99) * free,
                crest.wave(time, .2, .52) * free, land.wave(time, .18, .49) * free,
                brake.wave(time - .51, .21, .53) * free, smile.wave(time, .24, .88) * free,
                start.impact(time - .085) * free, brake.impact(time - .08) * free,
                current == null ? drift : current.bank, glance * free, current == null ? 0 : current.glance);
        if (previous == null) previous = current;
    }

    // 每刻的转角分别带动身体，出弯后撑回、轻微回弹。反向弯会自然抵消上一弯的余力。
    private double corner(double degrees) {
        System.arraycopy(turns, 0, turns, 1, turns.length - 1);
        turns[0] = degrees / 90;
        double lean = 0;
        for (int i = 0; i < turns.length; i++) {
            double response = span(i, -1, 4.5, 5.5, 13) - .13 * span(i, 11, 14, 14, 18);
            lean += turns[i] * response;
        }
        return clamp(lean, -1, 1);
    }

    private void stop() {
        if (backing || peak < .46) settle.trigger(time, max(.25, peak));
        else brake.trigger(time, peak);
    }

    public Frame frame(float partial) {
        return previous.interpolate(current, clamp(partial, 0, 1));
    }

    private static boolean opposite(double yaw, double reference) {
        return abs(IEEEremainder(yaw - reference, 360)) > 90;
    }

    private static double approach(double value, double goal, double delta) {
        return value + clamp(goal - value, -delta, delta);
    }

    static double clamp(double v, double lo, double hi) { return max(lo, min(hi, v)); }
    static double ease(double t) { return t * t * (3 - 2 * t); }
    static double ramp(double a, double b, double t) { return ease(clamp((t - a) / (b - a), 0, 1)); }
    static double span(double t, double a, double b, double c, double d) { return ramp(a, b, t) - ramp(c, d, t); }
    static double mix(double a, double b, double u) { return a + (b - a) * u; }

    private static final class Pulse {
        double at = -10, strength;

        void trigger(double now, double amount) {
            if (now - at < .42) return;
            at = now;
            strength = amount;
        }

        double wave(double now, double peak, double duration) {
            return strength * (ramp(0, peak, now - at) - ramp(peak, duration, now - at));
        }

        double impact(double now) {
            return wave(now, .235, .67) - .26 * wave(now - .48, .26, .585) + .054 * wave(now - .91, .18, .39);
        }
    }

    public record Frame(double time, double yaw, double riding, double speed, double bank, double up,
                        double down, double duck, double reverse, double start, double brake, double restart,
                        double settle, double crest, double land, double regrip, double smile,
                        double headStart, double headBrake, double lateBank, double glance, double lateGlance) {
        public boolean reversed(float cartYaw) { return opposite(cartYaw, yaw); }
        public double idleTime() { return time % 12; }

        public String eyes() {
            if (brake > .54 || headBrake > .55) return "scrunched";
            if (brake > .14 || headBrake > .14 || duck > .32 && duck < .98) return "half";
            return smile > .58 ? "happy" : null;
        }

        public float eyeX() {
            double t = idleTime();
            double parked = .315 * span(t, 1.24, 1.342, 1.88, 2.27) - .20 * span(t, 3.22, 3.295, 3.77, 4.12)
                    - .194 * span(t, 6.25, 6.367, 6.97, 7.7) + .172 * span(t, 8.52, 8.62, 9.38, 9.98);
            return (float) mix(parked, .09 * bank + .12 * reverse - .28 * glance * (1 - reverse), riding);
        }

        public float eyeY() {
            double t = idleTime();
            double parked = .12 * span(t, 1.17, 1.84, 1.84, 3.66) - .36 * span(t, 6.24, 6.36, 7.55, 7.94)
                    - .081 * span(t, 6.45, 7.53, 8.54, 9.68) + .21 * span(t, 8.75, 8.84, 9.35, 9.84);
            return (float) mix(parked, .19 * up - .25 * down + .17 * duck - .27 * brake, riding);
        }

        Frame interpolate(Frame b, double u) {
            return new Frame(mix(time, b.time, u), mix(yaw, b.yaw, u), mix(riding, b.riding, u),
                    mix(speed, b.speed, u), mix(bank, b.bank, u), mix(up, b.up, u), mix(down, b.down, u),
                    mix(duck, b.duck, u), mix(reverse, b.reverse, u), mix(start, b.start, u),
                    mix(brake, b.brake, u), mix(restart, b.restart, u), mix(settle, b.settle, u),
                    mix(crest, b.crest, u), mix(land, b.land, u), mix(regrip, b.regrip, u),
                    mix(smile, b.smile, u), mix(headStart, b.headStart, u), mix(headBrake, b.headBrake, u),
                    mix(lateBank, b.lateBank, u), mix(glance, b.glance, u), mix(lateGlance, b.lateGlance, u));
        }
    }
}
