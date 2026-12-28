package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.Random;
import net.minecraft.util.math.MathHelper;

/** 陆马从胸前提起。片段和离地曲线共用游戏刻，位移只作用于模型。 */
final class HoistMotion {
    private enum Stage {
        LIFT("hoist_lift"), SWAY("hoist_sway"), HANG("hoist_hang"), PEEK("hoist_peek"), KICK("hoist_kick"),
        PULL("hoist_pull"), GLIDE("hoist_glide"), BRAKE("hoist_brake"), LAND("hoist_land");

        final String clip;
        Stage(String clip) { this.clip = clip; }
        boolean hovering() { return this == SWAY || this == HANG || this == PEEK || this == KICK; }

        boolean blink(double t) {
            return switch (this) {
                case LIFT -> t >= 1.75 && t < 4 || t >= 15.25 && t < 17.25;
                case SWAY -> t >= 60.25 && t < 62.25;
                case HANG -> t >= 21.25 && t < 23.25 || t >= 59 && t < 60.75;
                case PEEK -> t >= 19 && t < 20.75 || t >= 58.25 && t < 60;
                case KICK -> t >= 30 && t < 32 || t >= 49.25 && t < 51;
                case BRAKE -> t >= 7.75 && t < 11 || t >= 31 && t < 33;
                case LAND -> t >= 22.5 && t < 25.5;
                default -> false;
            };
        }
    }

    record Frame(String clip, double time, int start, float blend, float yaw, double x, double y, double z,
                 boolean blink, float tailLift, float bank, float drift) implements WinglessFrame {
        void apply(Map<String, float[]> pose) {
            float[] tail = pose.get("Tail");
            if (tail != null) tail[0] -= (float) Math.toRadians(tailLift);
            float[] body = pose.get("Body");
            if (body == null) return;
            // 侧移时肩膀先走，后半身落在移动方向的反侧。
            body[2] += (float) Math.toRadians(5 * bank);
            body[0] += (float) Math.toRadians(4 * drift);
            float[] head = pose.get("Head");
            if (head != null) {
                head[2] -= (float) Math.toRadians(4 * bank);
                head[0] -= (float) Math.toRadians(4 * drift);
            }
        }

        public boolean landing() { return clip.equals("hoist_land"); }
        public double hindContact() { return 15.6; }
        public double frontContact() { return 21.6; }
        public float headFollow(boolean moving) {
            return landing() ? .2f + .8f * smooth((time - (moving ? 16 : 23)) / (moving ? 8 : 14)) : .2f;
        }
    }

    private static final double[] RISE = {0,0,0,.0534,.1298,.2065,.2943,.4,.531,.6708,.8017,.94,1.0699,1.154,
            1.1968,1.2209,1.2135,1.1752,1.1178,1.0535,.9945,.9528,.9402,.9475,.9629,.9821,.9996,1.007,
            1.0021,.991,.9823,.9796,.9833,.9911};
    private static final double[] DESCENT = {.9911,1.0003,1.0131,1.0313,1.0443,1.0277,.984,.9293,.8696,.7872,
            .6906,.5935,.5082,.4259,.3479,.2825,.2348,.1976,.1633,.1244,.0764,.0277,0,0,0,0,0,0,.0124,.0121,.0057,0};
    private static final double[] ACCEL = {.9911,.9986,.9913,.9695,.9609,.9691,.9826,.999,1.0162,1.0317,1.0435,
            1.0492,1.0462,1.0348,1.0188,1.0022,.989,.9833,.9849,.9874,.9889,.9894,.9904,.9933};
    private static final double[] STOP = {.9933,.9972,.9883,.9698,.9604,.96,.9699,.987,1.008,1.0297,1.0487,
            1.0632,1.0781,1.091,1.0982,1.0961,1.0843,1.0655,1.043,1.0196,.9986,.9827,.9752,.976,.9796,.985,
            .9916,.9985,1.0049,1.0101,1.0132,1.0136,1.0116,1.0082,1.0041,.9999,.9965,.9946,.9944,.9942,
            .9918,.9874,.9822,.9774,.9743,.974,.977,.983,.9911};

    private final Random random;
    private Stage stage, lastTrick;
    private int tick, start, quiet, transition;
    private float yaw, oldYaw, bank, oldBank, drift, oldDrift;
    private int offset;
    private double gap, oldGap, landTime, landStep, carryX, carryY, carryZ;
    private boolean touched, longTail;

    HoistMotion(long seed, int now, float heading, double clearance, boolean launch) {
        random = new Random(seed);
        tick = start = now;
        yaw = oldYaw = heading;
        stage = launch ? Stage.LIFT : Stage.SWAY;
        transition = launch ? 2 : 7;
        gap = oldGap = Math.min(1, clearance);
    }

    // 双击空格时已经收腿离地，保留当前高度和腿姿，直接接到后蹄悬垂的阶段。
    void fromJump() {
        transition = 8;
        carryY = -altitude(0, gap);
    }

    boolean update(int now, float heading, float forward, float left, boolean flying, boolean ground,
                   double clearance, boolean vertical, boolean longTail) {
        tick = now;
        this.longTail = longTail;
        oldGap = gap;
        gap = ground ? 0 : MathHelper.clamp(Math.min(clearance, 1), oldGap - .24, oldGap + .16);
        int age = tick - start;
        boolean moving = Math.hypot(forward, left) > .08;
        boolean pull = forward > .12;
        if (!flying) {
            if (clearance > 2 || touched && !ground || stage == Stage.LIFT && age < 4) return false;
            if (stage != Stage.LAND) {
                int skip = stage == Stage.LIFT ? Math.max(0, 16 - age) : 0;
                enter(Stage.LAND, skip, Math.min(15 - skip, stage.hovering() ? 6 : 11));
            } else landTime += landStep;
            touched |= ground;
            if (landTime >= 37 || ground && moving && landTime >= 24) return false;
            // 未触地时停在后蹄将落未落的位置。
            landStep = !ground ? MathHelper.clamp(15.45 - landTime, 0, 1)
                    : moving ? 1 + 1.1 * smooth(landTime / 8) : 1;
        } else if (stage == Stage.LAND) {
            if (touched) enter(Stage.LIFT, 0, 5);
            else enter(pull ? Stage.PULL : Stage.SWAY, 0, 7);
            touched = false;
        } else if (stage == Stage.LIFT) {
            if (pull && age >= 14) enter(Stage.PULL, 0, 7);
            else if (age >= 33) hover(moving || vertical);
        } else if (stage.hovering()) {
            if (pull) enter(Stage.PULL, 0, 6);
            else if (moving || vertical) {
                if (stage != Stage.SWAY) enter(Stage.SWAY, (age + offset) % 96, 6);
                quiet = 1;
            } else if (age > 0 && (age + offset) % 96 == 0) hover(false);
        } else if (stage == Stage.PULL) {
            if (!pull) enter(age >= 10 ? Stage.BRAKE : Stage.SWAY, 0, 6);
            else if (age >= 23) enter(Stage.GLIDE, 0, 0);
        } else if (stage == Stage.GLIDE) {
            if (!pull) enter(Stage.BRAKE, 0, 4);
        } else if (stage == Stage.BRAKE) {
            if (pull) enter(Stage.PULL, 0, 8);
            else if (age >= 48) hover(moving || vertical);
        }
        oldYaw = yaw;
        yaw = FlightHeading.turn(yaw, heading, moving, stage == Stage.LIFT ? tick - start : -1, false, false);
        oldBank = bank;
        oldDrift = drift;
        bank += MathHelper.clamp((flying ? left : 0) - bank, -.14f, .14f);
        drift += MathHelper.clamp((flying ? Math.max(-forward, 0) : 0) - drift, -.12f, .12f);
        return true;
    }

    private void hover(boolean moving) {
        Stage next = Stage.SWAY;
        if (!moving && quiet == 0) {
            next = switch (random.nextInt(6)) {
                case 0, 1 -> Stage.HANG;
                case 2 -> Stage.PEEK;
                case 3 -> Stage.KICK;
                default -> Stage.SWAY;
            };
            if (next == lastTrick) next = Stage.SWAY;
        }
        if (next != Stage.SWAY) {
            lastTrick = next;
            quiet = 1 + random.nextInt(2);
        } else if (quiet > 0) quiet--;
        enter(next, 0, 0);
    }

    private void enter(Stage next, int skip, int ticks) {
        var last = frame(0);
        stage = next;
        start = tick;
        transition = ticks;
        offset = skip;
        landTime = skip;
        landStep = 0;
        carryX = last.x;
        carryZ = last.z;
        carryY = last.y - altitude(skip, oldGap);
    }

    private double altitude(double t, double floor) {
        double a = t * Math.PI / 24;
        double height = switch (stage) {
            case LIFT -> curve(RISE, t);
            case LAND -> curve(DESCENT, t);
            case PULL -> curve(ACCEL, t);
            case BRAKE -> curve(STOP, t);
            case GLIDE -> 1 + (.42 * Math.sin(2 * a - .82) + .21 * Math.cos(a + .3)) / 16;
            default -> 1 + (.59 * Math.sin(a - .32) + .26 * Math.sin(2 * a + .17)) / 16;
        };
        return Math.max(stage == Stage.LIFT ? -.38 : stage == Stage.LAND ? 0 : -.1, height - floor);
    }

    Frame frame(float partial) {
        double age = tick - start + (double) partial;
        double time = switch (stage) {
            case LAND -> Math.min(37, landTime + landStep * partial);
            case GLIDE -> age % 48;
            case LIFT -> Math.min(age, 33);
            case PULL -> Math.min(age, 23);
            case BRAKE -> Math.min(age, 48);
            default -> (age + offset) % 96;
        };
        float blend = transition == 0 ? 1 : smooth((stage == Stage.LAND ? time - offset : age) / transition);
        float heading = oldYaw + (yaw - oldYaw) * partial;
        double face = Math.toRadians(heading);
        double ahead = switch (stage) {
            case PULL -> (2.45 * smooth(time / 13.34) - .45 * smooth((time - 13.34) / 9.66)) / 16;
            case GLIDE -> .125;
            case BRAKE -> (2 + 4 * smooth(time / 13.92) - 7.1 * smooth((time - 13.92) / 11.42)
                    + 1.65 * smooth((time - 25.34) / 8.64) - .55 * smooth((time - 33.98) / 11.04)) / 16;
            default -> 0;
        };
        double y = altitude(time, oldGap + (gap - oldGap) * partial);
        // 06 的长尾在提起和急刹的最低点容易扫地。
        float tail = !longTail ? 0 : switch (stage) {
            case LIFT -> smooth((time - 7.6) / 7) + 6.5f * bump(time, 8.8, 15.2);
            case LAND -> 1 - smooth((time - 30) / 7);
            case BRAKE -> 1 + 11.5f * bump(time, 6.4, 14.8) + 7.25f * bump(time, 25.4, 34.2);
            default -> 1;
        };
        float sway = stage == Stage.LIFT ? smooth((time - 9) / 6)
                : stage == Stage.LAND ? 1 - smooth(time / 9) : 1;
        float roll = sway * (oldBank + (bank - oldBank) * partial);
        float back = sway * (oldDrift + (drift - oldDrift) * partial);
        if (longTail) tail += 6 * back + 1.5f * Math.abs(roll);
        return new Frame(stage.clip, time, start, blend, heading,
                carryX * (1 - blend) - Math.sin(face) * ahead * blend, y + carryY * (1 - blend),
                carryZ * (1 - blend) + Math.cos(face) * ahead * blend, stage.blink(time), tail,
                roll, back);
    }

    private static float bump(double t, double a, double b) {
        double u = MathHelper.clamp((t - a) / (b - a), 0, 1);
        return (float) (16 * u * u * (1 - u) * (1 - u));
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
}
