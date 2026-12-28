package top.elysianherd.magicaland.client.animation;

import net.minecraft.util.math.MathHelper;

/** 独角兽的飞行时间线。片段时间以刻为单位，位移只作用于模型。 */
public final class AetherMotion {
    public record Frame(String clip, double time, int start, float blend, float loopBlend, Layer glide, Layer strafe,
                        float yaw, double x, double y, double z, float horn, float aura, boolean blink) implements WinglessFrame {
        public double hindContact() { return 17.76; }
        public double frontContact() { return 20.78; }
        public float headFollow(boolean moving) {
            float view = landing() ? (float) MathHelper.clamp((time - (moving ? 18 : 25)) / (moving ? 6 : 18), 0, 1) : 0;
            return .2f + .8f * view;
        }
        public boolean landing() { return clip.equals("aether_land"); }
    }
    record Layer(double time, float weight, double offset, float settling, boolean mirror) {}
    private enum Stage { LIFT, HOVER, DASH, STOP, LAND }

    private static final double[] RISE = {0,0,0,0,.0001,.0105,.0364,.1305,.2768,.4237,.593,.7757,.9365,
            1.0405,1.1122,1.1693,1.2001,1.1945,1.1578,1.1029,1.0427,.9901,.9581,.9552,.9645,.9794,
            .9962,1.0112,1.0209,1.0215,1.014,1.0046,1};
    private static final double[] DESCENT = {1,1.0049,1.0158,1.0269,1.0325,1.0209,.9869,.9387,.8843,
            .8199,.7297,.6298,.5373,.451,.3659,.2846,.2084,.133,.0748,.037,.0081,0};

    private final Axis glide = new Axis(false), strafe = new Axis(true);
    private Stage stage;
    private int tick, start;
    private float oldYaw, yaw;
    private double transition, phase, gap, oldGap, brakeX, brakeZ, carryX, carryZ, carryY;
    private double landTime, landStep;
    private float walking, oldWalking;
    private float fromHorn, fromAura;
    private boolean touched;

    AetherMotion(int now, float heading, double clearance, boolean launch) {
        tick = start = now;
        oldYaw = yaw = heading;
        stage = launch ? Stage.LIFT : Stage.HOVER;
        transition = launch ? 2 : 9;
        fromHorn = fromAura = launch ? 0 : 1;
        gap = oldGap = Math.min(1, clearance);
    }

    private boolean landing() { return stage == Stage.LAND; }

    boolean update(int now, float heading, float forward, float left, boolean sprint, double speed,
                   boolean flying, boolean ground, double clearance) {
        tick = now;
        oldGap = gap;
        // 横跨台阶时限制每刻的高度变化。
        gap = MathHelper.clamp(Math.min(clearance, 1), Math.max(0, oldGap - .24), Math.min(1, oldGap + .16));
        boolean moving = Math.hypot(forward, left) > .08;
        boolean dash = sprint && forward > .08;
        oldWalking = walking;
        walking = !flying && ground && moving ? Math.min(1, walking + .15f) : Math.max(0, walking - .15f);
        int age = tick - start;
        if (!flying) {
            if (ground) gap = 0;
            if (clearance > 2 || touched && !ground || stage == Stage.LIFT && age < 6) return false;
            if (!landing()) {
                double skip = stage == Stage.LIFT ? Math.max(0, 17 - age) : 0;
                enter(Stage.LAND, skip, Math.min(16 - skip, stage == Stage.HOVER ? 6 : 14));
            } else landTime += landStep;
            touched |= ground;
            if (landTime >= 43 || ground && moving && landTime >= 24) return false;
            // 地面已开始行走时加快收蹄，静止时保留完整的缓冲与回弹。
            landStep = ground && moving ? 1 + 1.15 * smooth(landTime / 8) : 1;
            if (!ground) landStep = MathHelper.clamp(17.75 - landTime, 0, 1);
        } else {
            if (landing()) {
                if (landTime >= 17) enter(Stage.LIFT, 0, 4);
                else enter(Stage.HOVER, 40, 7);
                touched = false;
            }
            if (stage == Stage.LIFT && tick - start >= 32) enter(Stage.HOVER, 0, 0);
            if (stage != Stage.LIFT) {
                if (dash && stage != Stage.DASH) {
                    enter(Stage.DASH, 3, 6);
                } else if (!dash && stage == Stage.DASH) {
                    if (age >= 18 && !moving) {
                        enter(Stage.STOP, 60, 7);
                        double power = Math.min(1, speed / .52);
                        brakeX = -Math.sin(Math.toRadians(yaw)) * power;
                        brakeZ = Math.cos(Math.toRadians(yaw)) * power;
                    } else enter(Stage.HOVER, 40, age < 9 ? 6 : 13);
                } else if (stage == Stage.STOP && (moving || age >= 66)) {
                    enter(Stage.HOVER, (40 + 60 + age) % 72, 7);
                }
            }
        }
        oldYaw = yaw;
        yaw = FlightHeading.turn(yaw, heading, moving, stage == Stage.LIFT ? tick - start : -1, false, false);
        if (stage == Stage.HOVER) {
            float length = Math.max(1, (float) Math.hypot(forward, left));
            glide.update(forward / length);
            strafe.update(left / length);
        }
        return true;
    }

    private void enter(Stage next, double offset, double blend) {
        var last = frame(0);
        fromHorn = last.horn;
        fromAura = last.aura;
        carryX = last.x;
        carryZ = last.z;
        stage = next;
        start = tick;
        phase = landTime = offset;
        landStep = 0;
        transition = blend;
        glide.clear();
        strafe.clear();
        carryY = last.y - altitude(offset, oldGap);
    }

    private double altitude(double time, double floor) {
        if (stage == Stage.LIFT) return Math.max(-.38, curve(RISE, time) - floor);
        if (stage == Stage.LAND) return Math.max(0, curve(DESCENT, time) - floor);
        return 1 - floor;
    }

    Frame frame(float partial) {
        double age = tick - start + (double) partial;
        float blend = transition == 0 ? 1 : smooth((landing() ? landTime + landStep * partial - phase : age) / transition);
        double time = switch (stage) {
            case LIFT -> Math.min(age, 32);
            case HOVER -> (phase + age) % 72;
            case DASH -> age + phase < 46 ? age + phase : 32 + (age + phase - 46) % 14;
            case STOP -> Math.min(126, phase + age);
            case LAND -> Math.min(43, landTime + landStep * partial);
        };
        String name = switch (stage) {
            case LIFT -> "aether_lift";
            case HOVER -> "aether_hover";
            case DASH, STOP -> "aether_dash";
            case LAND -> "aether_land";
        };
        float horn = stage == Stage.LIFT ? smooth((time - .8) / 3.6)
                : landing() ? 1 - smooth((time - 25.74) / 9.26) : 1;
        float aura = stage == Stage.LIFT ? smooth((time - 2.8) / 6.8)
                : landing() ? 1 - smooth((time - 22.64) / 9.7) : 1;
        if (landing()) {
            float walk = oldWalking + (walking - oldWalking) * partial;
            horn *= 1 - walk * smooth((time - 18) / 6);
            aura *= 1 - walk * smooth((time - 14) / 8);
        }
        if (stage != Stage.LIFT || fromHorn > 0) {
            horn = fromHorn + (horn - fromHorn) * blend;
            aura = fromAura + (aura - fromAura) * blend;
        }
        boolean blink = switch (stage) {
            case LIFT -> time >= 2.25 && time < 5.5 || time >= 6.5 && time < 8.5;
            case HOVER -> time >= 46.5 && time < 48.5;
            case LAND -> time >= 21.75 && time < 24.5;
            case DASH, STOP -> time >= 6.5 && time < 8.5 || time >= 78.5 && time < 80.5;
        };
        double coast = stage == Stage.STOP ? .52 * smooth(age / 17) - .58 * smooth((age - 16) / 15)
                + .06 * smooth((age - 31) / 11) : 0;
        double y = altitude(time, oldGap + (gap - oldGap) * partial);
        float loop = stage == Stage.DASH && age + phase >= 46 ? 1 - smooth((time - 32) / 10) : 0;
        return new Frame(name, time, start, blend, loop, glide.layer(partial), strafe.layer(partial),
                oldYaw + (yaw - oldYaw) * partial, carryX * (1 - blend) + brakeX * coast,
                y + carryY * (1 - blend), carryZ * (1 - blend) + brakeZ * coast, horn, aura, blink);
    }

    private static float smooth(double v) {
        v = MathHelper.clamp(v, 0, 1);
        return (float) (v * v * (3 - 2 * v));
    }

    private static double curve(double[] values, double time) {
        int i = (int) time;
        if (i >= values.length - 1) return values[values.length - 1];
        return values[i] + (values[i + 1] - values[i]) * (time - i);
    }

    // 每条试稿包含相反的两个方向。按住时保留该方向的偏移，让悬停继续呼吸。
    private static final class Axis {
        final boolean lateral;
        float from, value;
        int direction, age, release, lastDirection;
        float released;
        Axis(boolean lateral) { this.lateral = lateral; }

        void clear() { from = value = direction = age = release = 0; }

        void update(float input) {
            int sign = Math.abs(input) <= .08 ? 0 : input > 0 ? 1 : -1;
            if (release > 0) {
                release++;
                if (release > 27) release = 0;
            }
            if (sign == 0 && age >= 18 && value > .42f && release == 0) {
                release = 1;
                lastDirection = direction;
                released = smooth(value);
            }
            from = value;
            if (value == 0) {
                direction = sign;
                age = 0;
            } else age++;
            float target = sign == direction ? Math.abs(input) : 0;
            float step = target >= value ? .155f : sign == 0 && release == 0 ? .085f : .21f;
            value += MathHelper.clamp(target - value, -step, step);
        }

        Layer layer(float partial) {
            if (value == 0 && from == 0 && release == 0) return null;
            double t = age + partial;
            double time;
            if (lateral) time = direction > 0 ? Math.min(42 + t, 66) : Math.min(t, 29);
            else time = direction > 0 ? Math.min(t, 36) : Math.min(68 + t, 101);
            float weight = smooth(from + (value - from) * partial);
            if (release == 0) return new Layer(time, weight, 0, 0, false);
            // 松键时沿原片段收势。侧飘末尾只有一侧回摆，另一侧镜像这一小段。
            double end = release - 1 + partial;
            float settling = Math.max(0, released - weight);
            if (!lateral && lastDirection > 0) {
                // 第 64 刻后已开始后飘的转头。前飘收势在 58～64 刻减速淡回悬停。
                double fade = MathHelper.clamp((end - 8) / 12, 0, 1);
                double offset = 50 + Math.min(end, 20) - 6 * fade * fade;
                return new Layer(time, weight, offset, settling * (1 - smooth(fade)), false);
            }
            return new Layer(time, weight, (lateral ? 110 : 112) + end,
                    settling * (1 - smooth((end - 17) / 10)), lateral && lastDirection > 0);
        }
    }
}
