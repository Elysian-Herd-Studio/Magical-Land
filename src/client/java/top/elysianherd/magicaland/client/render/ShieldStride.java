package top.elysianherd.magicaland.client.render;

import static java.lang.Math.*;
import static top.elysianherd.magicaland.client.render.ShieldLegs.Foot;

/** 防守步用世界坐标锁住支撑蹄。左右手共用左盾坐标系。 */
final class ShieldStride {
    private final boolean wings;
    private final Plant[] legs = {new Plant(), new Plant(), new Plant(), new Plant()};
    static final double PERIOD = .69;
    private static final double[] START = {.578, -.207, .078, .293};
    private static final double[] REJOIN = {.675, .69, .647, .695};
    private static final double[] RESUME = {.742, .795, .759, .843};
    private double cycle, strength, rate, cadence, forward, side;
    private double x, z, yaw;
    private boolean stepping;
    private int contacts;

    record Step(Foot[] feet, double phase, double strength, double rate, double forward, double side) {}

    ShieldStride(boolean wings) {
        this.wings = wings;
    }

    static double clamp(double x, double bound) { return max(-bound, min(bound, x)); }
    static double smooth(double u) {
        u = max(0, min(1, u));
        return u * u * (3 - 2 * u);
    }
    static double ramp(double t, double a, double b) { return smooth((t - a) / (b - a)); }
    static double lerp(double a, double b, double f) { return a + f * (b - a); }
    static double wrap(double a) { return a - 360 * floor((a + 180) / 360); }

    void reset(double px, double pz, double angle) {
        x = px; z = pz; yaw = angle;
        stepping = false;
        strength = rate = forward = side = cycle = 0;
        for (int i = 0; i < 4; i++) {
            var leg = legs[i];
            leg.goal = leg.from = anchor(i, 0, 0, 0, 0);
            leg.landed = true;
            leg.fraction = 1;
        }
    }

    // 预估摆蹄结束到下一次抬蹄之间的支撑中心，急转时限制前探距离。
    private Foot anchor(int i, double dx, double dz, double turn, double active) {
        Foot rest = ShieldLegs.stance(wings, i, active);
        double lx = rest.x(), lz = rest.z();
        double b = toRadians(yaw + turn);
        return new Foot(x + dx + lx * cos(b) + lz * sin(b), z + dz + lz * cos(b) - lx * sin(b), 0, yaw + turn);
    }

    static final int SUBSTEPS = 6;
    private static final double HZ = 20 * SUBSTEPS;

    int takeContacts() {
        int result = contacts;
        contacts = 0;
        return result;
    }

    void advance(double px, double pz, double angle) {
        advance(px, pz, angle, -1);
    }

    void advance(double px, double pz, double angle, double airTime) {
        double dx = px - x, dz = pz - z, turn = wrap(angle - yaw);
        if (hypot(dx, dz) > 5.0 / SUBSTEPS || abs(turn) > 36.0 / SUBSTEPS) {
            reset(px, pz, angle);
            return;
        }
        double distance = hypot(dx, dz);
        double speed = HZ * (distance + .139 * abs(turn));
        boolean moving = speed > .54;
        if (!stepping) {
            if (!moving) {
                x = px; z = pz; yaw = angle;
                return;
            }
            for (int i = 0; i < 4; i++) legs[i].goal = legs[i].from = anchor(i, 0, 0, 0, 0);
        }
        x = px; z = pz; yaw = angle;
        double ahead = -dx * sin(toRadians(yaw)) - dz * cos(toRadians(yaw));
        double lateral = dx * cos(toRadians(yaw)) - dz * sin(toRadians(yaw));
        if (!stepping) {
            cycle = ahead + lateral + turn * .04 >= 0 ? 0 : .5;
            stepping = true;
        }
        forward = lerp(forward, clamp(ahead * HZ, 16), .085);
        side = lerp(side, clamp(lateral * HZ, 16), .085);
        rate = lerp(rate, clamp(HZ * turn, 150), .13);
        strength = max(0, min(1, strength + (moving ? .19 : -.2) / SUBSTEPS));
        double active = min(1, speed / 10);
        cadence = moving ? min(3.8, max(1 / PERIOD, speed / 9.54)) : max(2.1, cadence);
        cycle += cadence / HZ;
        // 四蹄腾空时调整步相，让前蹄准备落地，后蹄接下一步。
        boolean airborne = airTime >= .24 && airTime <= ShieldJump.CONTACT && moving;
        if (airborne)
            cycle = .41 + (airTime - ShieldJump.CONTACT) / PERIOD;
        boolean done = !moving && strength == 0;
        for (int i = 0; i < 4; i++) {
            Plant leg = legs[i];
            double u = cycle - START[i];
            u -= floor(u);
            double duration = i % 2 == 0 ? .418 : .405;
            boolean lift = u < duration;
            if (airborne) {
                double stride = PERIOD * HZ;
                double frames = (.5 * (1 + duration) - u) * stride;
                double travel = min(1, 10 / max(.001, distance * stride));
                leg.goal = anchor(i, dx * travel * frames, dz * travel * frames, 0, active);
                leg.from = anchor(i, dx * travel * (frames - stride), dz * travel * (frames - stride), 0, active);
            } else if (lift && leg.landed) {
                leg.from = leg.goal;
                double frames = (.5 * (1 + duration) - u) * HZ / cadence;
                double gain = min(frames, 6.8 / max(.001, distance));
                leg.goal = anchor(i, dx * gain, dz * gain, clamp(turn * frames, 21), active);
            }
            // 对角双蹄合在稍晚的后蹄落地时发声。
            if (!lift && !leg.landed && i % 2 == 1 && leg.span() > .75)
                contacts |= i == 1 ? 1 : 2;
            leg.landed = !lift;
            leg.fraction = lift ? u / duration : 1;
            if (done) {
                Foot rest = anchor(i, 0, 0, 0, 0);
                if (hypot(rest.x() - leg.goal.x(), rest.z() - leg.goal.z()) > .015 || lift && leg.span() > .015)
                    done = false;
            }
        }
        if (done) reset(px, pz, angle);
    }

    private static final class Plant {
        Foot from, goal;
        double fraction;
        boolean landed;
        double span() { return hypot(from.x() - goal.x(), from.z() - goal.z()); }
        Foot sample(double x, double z, double yaw) {
            double w = ramp(fraction, .038, .963);
            double dx = lerp(from.x(), goal.x(), w) - x, dz = lerp(from.z(), goal.z(), w) - z;
            double a = toRadians(yaw);
            double lift = sin(PI * fraction);
            return new Foot(clamp(dx * cos(a) - dz * sin(a), 13), clamp(dz * cos(a) + dx * sin(a), 14),
                    lift * lift * min(1, span() / 4.25), clamp(wrap(lerp(from.diff(), goal.diff(), w) - yaw), 28));
        }
    }

    Step sample() {
        Foot[] feet = new Foot[4];
        for (int i = 0; i < 4; i++) feet[i] = stepping ? legs[i].sample(x, z, yaw) : ShieldLegs.rest(wings, i);
        return new Step(feet, cycle, smooth(strength), rate, forward, side);
    }

    static Foot[] targets(boolean wings, Step a, Step b, double partial, double phase, double strength,
                          ShieldJump jump) {
        Foot[] feet = new Foot[4];
        double t = jump.seconds(), approach = ramp(t, 0, .053), arrival = ramp(t, .227, .403);
        double forward = lerp(a.forward, b.forward, partial), side = lerp(a.side, b.side, partial);
        for (int i = 0; i < 4; i++) {
            Foot from = a.feet[i], to = b.feet[i];
            double x = lerp(from.x(), to.x(), partial), z = lerp(from.z(), to.z(), partial);
            double diff = lerp(from.diff(), to.diff(), partial);
            boolean front = i % 2 == 0;
            double duration = front ? .418 : .405;
            double u = phase - START[i];
            double part = min(1, (u - floor(u)) / duration);
            double load = lerp(from.lift(), to.lift(), partial);
            if (t >= 0 && t < RESUME[i]) {
                Foot start = jump.launch() == null ? from : jump.launch().feet[i];
                double rejoin = ramp(t, REJOIN[i], RESUME[i]);
                double air = approach - rejoin;
                Foot base = ShieldLegs.stance(wings, i, strength);
                double end = .41 - START[i];
                double offset = i == 3 ? .01 : (end - floor(end) - .5 * (1 + duration)) * PERIOD;
                double lead = strength * offset + max(-.105, t - ShieldJump.CONTACT);
                double push = min(.164, t);
                x = lerp(x, lerp(start.x() - side * push, base.x() - side * lead, arrival), air);
                z = lerp(z, lerp(start.z() + forward * push, base.z() + forward * lead, arrival), air);
                diff *= 1 - air;
                load = load * (1 - air) + start.lift() * approach * (1 - ramp(t, .04, .123));
                if (i == 3 && t > .674) load = .86 * pow(sin(PI * min(1, (t - .678) / .171)), 2);
                if (i == 2 && t > .47 && t < .705) load = 0;
            }
            double height = (front ? 1.97 : 1.67) * load * (.88 + .19 * cos(PI * part)) * strength;
            x += (i == 1 || i == 2 ? .32 : -.32) * load * strength;
            feet[i] = new Foot(x, z, load, diff, height);
        }
        return feet;
    }
}
