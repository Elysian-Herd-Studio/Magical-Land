package top.elysianherd.magicaland.client.render;

import top.elysianherd.magicaland.client.animation.ShieldClips;

import static java.lang.Math.*;

/** 以蹄底为落点，关节旋转用角度，位移用模型像素。 */
final class ShieldLegs {
    static final double SCALE_X = .9964228571428572, SCALE_Y = .9956742857142857, SCALE_Z = .9991257142857143;

    @FunctionalInterface
    interface Sink {
        void set(String name, double rx, double ry, double rz, double x, double y, double z,
                 double sx, double sy, double sz);
    }

    record Foot(double x, double z, double lift, double diff, double height) {
        Foot(double x, double z, double lift, double diff) {
            this(x, z, lift, diff, 0);
        }
    }

    private record Leg(String upper, String calf, String hoof, boolean front, int side, double hipZ,
                       double start, double fold, double descend, double arrive, double lift, double contact, double reach) {}
    private record Step(double x, double z, double pitch, double roll, double bend,
                        double lift, double plant, double release, double home) {}

    private static final Leg[] LEGS = {
            new Leg("RForeLeg", "RFrontCalf", "RFrontHoof", true, -1, -4, .05, .172, .416, .589, .04, .628, .10),
            new Leg("LHindLeg", "LHindCalf", "LHindHoof", false, 1, 6, .065, .177, .427, .637, .068, .655, 1.02),
            new Leg("LForeLeg", "LFrontCalf", "LFrontHoof", true, 1, -4, .009, .144, .391, .573, .004, .62, -.43),
            new Leg("RHindLeg", "RHindCalf", "RHindHoof", false, -1, 5.5, .058, .157, .461, .646, .065, .673, 1.55)
    };
    private static final Step[] EARTH = {
            new Step(-3.18, -3.47, -9, 7, 19, .324, .564, 2.86, 3.19),
            new Step(3.39, 6.66, 7, -5, -10, .342, .579, 2.88, 3.213),
            new Step(3.86, -5.87, -17, -5, 17, .571, .826, 2.52, 2.835),
            new Step(-3.59, 8.95, 11, 5, -17, .584, .844, 2.55, 2.87)
    };
    private static final Step[] WING = {
            new Step(-4.227, -1.529, -11, 7, 21, .541, .755, 2.526, 2.802),
            new Step(5.971, 6.701, 5, -3, -6, .558, .759, 2.548, 2.814),
            new Step(1.545, -6.044, -18, -8, 9, .356, .546, 2.808, 3.035),
            new Step(-1.424, 8.138, 10, 3, -19, .366, .55, 2.83, 3.06)
    };

    private static final Foot[] EARTH_REST = rest(EARTH, 59), WING_REST = rest(WING, 0);

    private static Foot[] rest(Step[] steps, double yaw) {
        Foot[] rest = new Foot[steps.length];
        for (int i = 0; i < steps.length; i++) rest[i] = landing(steps[i].x, steps[i].z, yaw, 0);
        return rest;
    }

    static Foot rest(boolean wings, int i) {
        return (wings ? WING_REST : EARTH_REST)[i];
    }

    static Foot stance(boolean wings, int i, double strength) {
        Step base = (wings ? WING : EARTH)[i];
        Leg leg = LEGS[i];
        boolean left = leg.side > 0;
        double spread = leg.front ? (left ? (wings ? -.33 : -.31) : wings ? .62 : 1.76)
                : wings ? .82 : left ? .36 : 1.19;
        double x = base.x + leg.side * strength * spread;
        double z = base.z + (leg.front && left ? (wings ? 1 : .78) * strength : 0);
        if (wings) return new Foot(x - .08 * strength * cos(toRadians(20 - strength)), z, 0, 0);
        return landing(x, z, 59 - 5 * strength, 0);
    }

    private static Foot landing(double x, double z, double yaw, double lift) {
        double c = cos(toRadians(yaw)), s = sin(toRadians(yaw));
        return new Foot(x * c + z * s, z * c - x * s, lift, 0);
    }

    private static Foot plant(Leg leg, Step step, double t, boolean wings) {
        double u = phase(t, step.lift, step.plant) - phase(t, step.release, step.home);
        double f = smooth(u), lift = sin(PI * u);
        double x = leg.side * (leg.front ? 2.5 : 2.9), z = leg.front ? -3.5 : 7.5;
        return landing(x + f * (step.x - x), z + f * (step.z - z), wings ? 0 : 59 * f, lift * lift);
    }

    private static double phase(double t, double a, double b) {
        return min(1, max(0, (t - a) / (b - a)));
    }

    private static double smooth(double f) {
        return f * f * (3 - 2 * f);
    }

    private static double pulse(double t, double a, double b, double c) {
        return smooth(phase(t, a, b)) * (1 - smooth(phase(t, b, c)));
    }

    static void apply(Sink sink, boolean wings, double time, double shock, double strength,
                      double[] body, Foot[] feet, ShieldJump jump) {
        var solver = new ShieldLegs(body);
        double weight = wings
                ? curve(time, .346, .762) - curve(time, 2.52, 3.094)
                : curve(time, .337, .833) - curve(time, 2.51, 3.18);
        for (int i = 0; i < LEGS.length; i++) {
            Leg leg = LEGS[i];
            Step step = (wings ? WING : EARTH)[i];
            if (feet == null) solver.transition(leg, step, wings, time, weight, shock);
            else solver.stride(leg, step, feet[i], wings, strength, jump);
            solver.upper.write(sink, leg.upper);
            solver.calf.write(sink, leg.calf);
            solver.hoof.write(sink, leg.hoof);
        }
    }

    private static double curve(double t, double a, double b) {
        return smooth(phase(t, a, b));
    }

    private final double[] body;
    private final double sx, sy, sz;
    private final Rotation root = new Rotation(), goal = new Rotation();
    private final Bone upper = new Bone(), calf = new Bone(), hoof = new Bone();
    private final Point point = new Point();
    private final float[] sample = new float[9];

    private ShieldLegs(double[] body) {
        this.body = body;
        root.set(body[0], body[1], body[2]);
        sx = SCALE_X * body[6];
        sy = SCALE_Y * body[7];
        sz = SCALE_Z * body[8];
    }

    private void transition(Leg leg, Step step, boolean wings, double time, double weight, double shock) {
        Foot foot = plant(leg, step, time, wings);
        boolean front = leg.front;
        int side = leg.side;
        double lift = foot.lift;
        double swing = wings ? (front ? 1.16 : .73) * (time > 2 ? .82 : 1)
                : (front ? 1.48 : 1.24) * (time > 2 ? .8 : 1);
        double bend = wings ? (front ? 19 : 22) : (front ? 16 : 13);
        double curl = front ? lift * bend + 7 * shock : -lift * bend - 8 * shock;
        double flex = lift * (!front ? -6 : side > 0 ? -3 : wings ? 9 : 8);
        double spread = wings || front ? 0 : .18 * side * (pulse(time, .404, .572, .741) + pulse(time, 2.67, 2.88, 3.1));
        double rx = step.pitch * weight - .48 * curl, rz = step.roll * weight;
        double mx = step.bend * weight + curl, mz = -.5 * rz;
        double dx = 0, dz = 0, targetX = foot.x + lift * .18 * side;
        double cy = cos(toRadians(body[1])), syaw = sin(toRadians(body[1]));
        upper.reset(spread);
        calf.reset(0);
        hoof.reset(0);
        calf.set(mx, 0, mz);
        if (!front) {
            double top = 10 - .1 * side * calf.yx + .5 * calf.yz - 2 * (abs(calf.yx) + abs(calf.yz));
            extend((10.015 - top) / calf.yy);
        }
        for (int i = 3; i >= 0; i--) {
            if (front && !wings) {
                mx = min(21, max(0, min(mx, 14 - rx - body[0] + flex)));
                calf.set(mx, 0, mz);
            }
            upper.set(rx, 0, rz);
            hoof.set(-rx - mx - body[0] + flex, 0, -rz - mz - body[2]);
            if (front) hoof.y = max(0, 2.036 - hoofTop());
            locate(leg, 0, 1.5, 0);
            double x = targetX - point.x, z = foot.z - point.z;
            dx = x * cy - z * syaw;
            dz = z * cy + x * syaw;
            if (i > 0) {
                rx += toDegrees(dz / (front ? 12 : 11.5));
                rz -= toDegrees(dx / (front ? 12 : 11.5));
            }
        }
        double shift = lift * swing - floor(leg), cp = cos(toRadians(body[0])), sp = sin(toRadians(body[0]));
        upper.x += dx / sx;
        upper.y = (shift * cp - dz * sp) / sy;
        upper.z = (dz * cp + shift * sp) / sz;
    }

    private void stride(Leg leg, Step step, Foot foot, boolean wings, double strength, ShieldJump jump) {
        boolean front = leg.front, left = leg.side > 0;
        int side = leg.side;
        double t = jump.seconds(), load = foot.lift;
        double bend = wings && front && !left ? 18 : step.bend;
        double preload = pulse(t, .001, .043, .102);
        double mid = front ? bend + load * strength * 18 + jump.pressure() * (14 - 7 * load) + preload * 12
                : bend - load * strength * 8 - jump.pressure() * 8 - preload * 10;
        double spread = wings ? (left ? (front ? -.44 : .18) : -.18)
                : left ? (front ? -.34 - .85 * curve(t, .388, .567) * (1 - curve(t, .606, .744)) : -.16)
                : front ? -.68 : -.48;
        upper.reset(spread * strength);
        calf.reset(0);
        hoof.reset(0);
        if (front) {
            double flex = curve(mid, 17, 44);
            calf.y = .11 * flex;
            calf.z = -.53 * flex;
        } else {
            calf.set(mid, 0, side * 1.5);
            extend((.08 + 2.58 * abs(sin(toRadians(mid)))) / cos(toRadians(mid)));
        }
        goal.set((front ? 17 : -14) * load * strength,
                (wings ? 20 - strength : 59 - 5 * strength) + foot.diff, 0);

        double pitch = -mid * .53, roll = -side * 5;
        for (int i = 0; i <= 6; i++) {
            upper.set(pitch, front ? .011 * roll * mid : 0, roll);
            if (front) calf.set(mid, 0, side * 2.5 - .21 * (roll + side * 5));
            orient(front, load);
            locate(leg, 0, 0, 0);
            if (i == 6) break;
            localDelta(foot.x - point.x, -point.y, foot.z - point.z);
            pitch += toDegrees(point.z / (front ? 12 : 11.5));
            roll -= toDegrees(point.x / 12);
        }
        double dx = foot.x - point.x, dz = foot.z - point.z;
        shift(dx, foot.height - floor(leg), dz);
        if (t >= 0) airborne(leg, wings, jump);
    }

    private void extend(double amount) {
        calf.x = calf.xy * amount;
        calf.y = calf.yy * amount;
        calf.z = calf.zy * amount;
        calf.sy = 1 + amount / 8;
        hoof.sy = 1 / calf.sy;
    }

    private double hoofTop() {
        return 3 + 2 * hoof.yz - 2 * (abs(hoof.yx) + abs(hoof.yz));
    }

    private void orient(boolean front, double load) {
        axis(0, 0, 1);
        double pitch = toDegrees(atan2(-point.dotY(goal), point.dotZ(goal)));
        double yaw = toDegrees(asin(max(-1, min(1, -point.dotX(goal)))));
        double y = axis(0, 1, 0).dotX(goal);
        hoof.set(pitch, yaw, toDegrees(atan2(-y, axis(1, 0, 0).dotX(goal))));
        if (front) {
            hoof.x = -1.86 * hoof.xz;
            hoof.y = max(0, 2.05 - hoofTop()) - .4 * load;
            hoof.z = 1.82 * (1 - hoof.zz);
        }
    }

    private void airborne(Leg leg, boolean wings, ShieldJump jump) {
        double t = jump.seconds(), altitude = jump.altitude();
        boolean front = leg.front, left = leg.side > 0;
        double blend = curve(t, leg.start, leg.fold) * (1 - curve(t, leg.descend, leg.arrive));
        if (blend > 0) {
            double elapsed = min(.6, t + (front ? .016 * (1 - jump.swing()) : .028 * jump.kick()));
            ShieldClips.jump(leg.upper, elapsed, sample);
            sample[0] = (float) (front ? sample[0] * .82 - 6 : sample[0] * (wings ? .73 : .59) - 2 - 1.2 * jump.swing());
            sample[2] = (float) (sample[2] * .82 - leg.side * (front ? 5.5 : 5));
            sample[3] += leg.side * .035;
            sample[4] += front ? -.14 : .10;
            sample[5] -= .04;
            upper.blend(sample, blend);
            ShieldClips.jump(leg.calf, elapsed, sample);
            sample[2] += leg.side * .76;
            sample[0] = (float) (front ? sample[0] * .86 + 4 : sample[0] * .94 - 3);
            if (front) sample[5] *= .91;
            calf.blend(sample, blend);
            ShieldClips.jump(leg.hoof, elapsed, sample);
            sample[0] *= front ? .84 : .82;
            if (front) sample[4] *= .86;
            hoof.blend(sample, blend);
        }

        // 从当前步相起跳，四蹄分别离地和着地。
        double bottom = floor(leg) + altitude, dy = 0;
        if (t < .187) {
            if (front && left) {
                double target = 2.62 - 2.8 * curve(t, .018, .16);
                dy = (target - upper.y) * curve(t, 0, .067) * (1 - curve(t, .125, .164));
            } else if (front) {
                double target = max(.38 * curve(t, leg.lift, leg.lift + .1), altitude - .52);
                dy = (target - bottom) * curve(t, .001, .045) * (1 - curve(t, .072, .14));
            } else {
                double target = altitude * curve(t, leg.lift, leg.lift + .068);
                dy = (target - bottom) * curve(t, .001, .04) * (1 - curve(t, leg.lift, leg.lift + .05));
            }
        } else if (t > .42 && t < .697) {
            double target = altitude + leg.reach * (1 - curve(t, .56, leg.contact));
            dy = (target - bottom) * curve(t, .463, .581) * (1 - curve(t, leg.contact, leg.contact + .038));
        }
        dy = max(dy, -bottom);
        if (abs(dy) > 1e-5) shift(0, dy, 0);
    }

    private void localDelta(double x, double y, double z) {
        point.set(x, y, z);
        point.set(point.dotX(root) / sx, point.dotY(root) / sy, point.dotZ(root) / sz);
    }

    private void shift(double x, double y, double z) {
        localDelta(x, y, z);
        upper.x += point.x;
        upper.y += point.y;
        upper.z += point.z;
    }

    private Point axis(double x, double y, double z) {
        point.set(x, y, z);
        point.rotate(calf);
        point.rotate(upper);
        point.rotate(root);
        return point;
    }

    private double floor(Leg leg) {
        double floor = Double.POSITIVE_INFINITY;
        for (int i = 0; i < 4; i++) {
            locate(leg, (i & 1) == 0 ? -2 : 2, 0, (i & 2) == 0 ? -2 : 2);
            floor = min(floor, point.y);
        }
        return floor;
    }

    private void locate(Leg leg, double x, double y, double z) {
        boolean front = leg.front;
        int side = leg.side;
        point.set(front ? x : x - .1 * side, y - (front ? 3 : 2), z + (front ? 2 : -.5));
        hoof.transform(point);
        point.set(point.x, point.y - (front ? 5 : 8), point.z + (front ? -1.5 : 1));
        calf.transform(point);
        point.set(point.x - (front ? .5 * side : 0), point.y - (front ? 5 : 3),
                point.z + (front ? 0 : 7 - leg.hipZ));
        upper.transform(point);
        point.set((point.x + 3 * side) * sx, (point.y - 1) * sy, (point.z + leg.hipZ) * sz);
        point.rotate(root);
        point.set(point.x + body[3], point.y + body[4] + 14, point.z + body[5]);
    }

    private static final class Bone extends Rotation {
        double rx, ry, rz, x, y, z, sx, sy, sz;

        void reset(double spread) {
            x = spread;
            y = z = 0;
            sx = sy = sz = 1;
        }

        @Override
        void set(double pitch, double yaw, double roll) {
            rx = pitch;
            ry = yaw;
            rz = roll;
            super.set(pitch, yaw, roll);
        }

        void blend(float[] pose, double k) {
            set(rx + (pose[0] - rx) * k, ry + (pose[1] - ry) * k, rz + (pose[2] - rz) * k);
            x += (pose[3] - x) * k;
            y += (pose[4] - y) * k;
            z += (pose[5] - z) * k;
            sx += (pose[6] - sx) * k;
            sy += (pose[7] - sy) * k;
            sz += (pose[8] - sz) * k;
        }

        void transform(Point p) {
            p.set(p.x * sx, p.y * sy, p.z * sz);
            p.rotate(this);
            p.set(p.x + x, p.y + y, p.z + z);
        }

        void write(Sink sink, String name) {
            sink.set(name, rx, ry, rz, x, y, z, sx, sy, sz);
        }
    }

    private static final class Point {
        double x, y, z;
        void set(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
        void rotate(Rotation r) {
            set(r.xx * x + r.xy * y + r.xz * z, r.yx * x + r.yy * y + r.yz * z, r.zx * x + r.zy * y + r.zz * z);
        }
        double dotX(Rotation r) { return x * r.xx + y * r.yx + z * r.zx; }
        double dotY(Rotation r) { return x * r.xy + y * r.yy + z * r.zy; }
        double dotZ(Rotation r) { return x * r.xz + y * r.yz + z * r.zz; }
    }

    private static class Rotation {
        double xx, xy, xz, yx, yy, yz, zx, zy, zz;
        void set(double pitch, double yaw, double roll) {
            double a = toRadians(pitch), b = toRadians(yaw), c = toRadians(roll);
            double u = cos(a), v = cos(b), w = cos(c), i = sin(a), j = sin(b), k = sin(c);
            xx = w * v; xy = k * u - w * j * i; xz = k * i + w * j * u;
            yx = -k * v; yy = w * u + k * j * i; yz = w * i - k * j * u;
            zx = -j; zy = -v * i; zz = v * u;
        }
    }
}
