package top.elysianherd.magicaland.client.animation;

/** 时间单位为游戏刻。升空和刹车的位移曲线只影响模型。 */
public final class WingFlightMotion {
    public record Frame(String clip, double time, int start, float blend, float back, float side, float turn,
                        float yaw, double x, double y, double z) {}

    private enum Stage {
        LAUNCH("wing_launch", 20), RUN_LAUNCH("wing_run_launch", 19),
        HOVER("wing_hover", 48), CRUISE("wing_cruise", 48),
        ACCELERATE("wing_accelerate", 9), DASH("wing_dash", 27),
        BRAKE("wing_brake", 16), DASH_BRAKE("wing_dash_brake", 38);

        final String clip;
        final int ticks;
        Stage(String clip, int ticks) { this.clip = clip; this.ticks = ticks; }
    }

    private static final double[] LIFT = {0, -.061, -.186, -.295, -.303, -.215, -.086, .017, .109,
            .188, .195, .171, .128, .062, .007, -.037, -.055, -.045, -.031, -.011, 0};
    private static final double[] RUN_LIFT = {0, -.061, -.186, -.241, -.205, -.091, .011, .1,
            .194, .214, .194, .137, .073, .009, -.037, -.055, -.045, -.031, -.011, 0};
    private static final double[] STOP = {0, .018, .145, .203, .187, .152, .113, .061, .018,
            -.002, -.015, -.017, -.01, -.003, 0, 0, 0};
    private static final double[] COAST = {0, .048, .265, .511, .679, .836, .987, 1.127, 1.249,
            1.357, 1.46, 1.559, 1.654, 1.746, 1.826, 1.888, 1.925, 1.938, 1.914, 1.859, 1.78,
            1.644, 1.473, 1.293, 1.08, .849, .628, .446, .285, .139, .026, -.048, -.092, -.083,
            -.043, 0, .018, .009, 0};

    private Stage stage;
    private int start, tick, advancing;
    private double phase, blendTicks, brakeX, brakeZ, residualX, residualZ;
    private float beforeYaw, yaw, oldSide, side, oldBack, back, oldTurn, turn;
    private boolean steering;

    WingFlightMotion(int now, float heading, boolean launch, boolean running) {
        tick = start = now;
        yaw = beforeYaw = heading;
        stage = launch ? (running ? Stage.RUN_LAUNCH : Stage.LAUNCH) : Stage.HOVER;
        blendTicks = launch ? 1.5 : 3;
    }

    boolean dashing() { return stage == Stage.ACCELERATE || stage == Stage.DASH; }

    void update(int now, float head, float forward, float left, boolean sprint, double speed) {
        tick = now;
        boolean moving = Math.hypot(forward, left) > .08;
        boolean ahead = forward > .08;
        boolean fast = sprint && ahead;
        int age = now - start;
        if (age >= stage.ticks) {
            // 循环相位取自各片段接缝处的翼尖和身体姿态。
            switch (stage) {
                case LAUNCH -> enter(Stage.HOVER, 0, 0);
                case RUN_LAUNCH -> enter(Stage.CRUISE, 0, 0);
                case ACCELERATE -> enter(Stage.DASH, 0, 0);
                case BRAKE -> enter(Stage.HOVER, 20, 0);
                case DASH_BRAKE -> enter(Stage.HOVER, 39.25, 0);
                default -> {}
            }
        }
        if (stage != Stage.LAUNCH && stage != Stage.RUN_LAUNCH) {
            if (!moving && (stage == Stage.CRUISE || dashing()) && advancing >= 3) {
                boolean hard = stage == Stage.DASH || stage == Stage.ACCELERATE && tick - start >= 5;
                enter(hard ? Stage.DASH_BRAKE : Stage.BRAKE, 0, 3);
                double power = Math.min(1, speed / (hard ? .6 : .3));
                brakeX = -Math.sin(Math.toRadians(yaw)) * power;
                brakeZ = Math.cos(Math.toRadians(yaw)) * power;
            } else if (moving || !braking()) {
                if (fast && !dashing()) enter(Stage.ACCELERATE, 0, 3);
                else if (!fast && ahead && stage != Stage.CRUISE) enter(Stage.CRUISE, cycle(), 4);
                else if (!ahead && stage != Stage.HOVER) enter(Stage.HOVER, cycle(), 4);
            }
        }
        advancing = ahead ? Math.min(20, advancing + 1) : 0;

        beforeYaw = yaw;
        // 蹬地时沿用身体朝向，离地后用六刻逐渐恢复转向速度。
        float control = switch (stage) {
            case LAUNCH -> smooth((age - 6.5) / 6);
            case RUN_LAUNCH -> smooth((age - 5.5) / 6);
            default -> 1;
        };
        if (control > 0) {
            float error = (float) Math.IEEEremainder(head - yaw, 360);
            if (moving || Math.abs(error) > 28) steering = true;
            if (Math.abs(error) < 1.25 && !moving) steering = false;
            float limit = moving ? 19 : 9;
            if (steering) yaw += control * Math.clamp(error * (moving ? .57f : .34f), -limit, limit);
        }

        oldTurn = turn;
        oldSide = side;
        oldBack = back;
        boolean hover = stage == Stage.HOVER;
        float pivot = !moving && hover ? (beforeYaw - yaw) / 8 : 0;
        turn = approach(turn, Math.clamp(pivot, -1f, 1f), .24f);
        float total = Math.max(1, Math.abs(forward) + Math.abs(left));
        side = approach(side, hover || stage == Stage.CRUISE ? left / total : 0, .18f);
        back = approach(back, hover ? Math.max(0, -forward) / total : 0, .15f);
    }

    private boolean braking() { return stage == Stage.BRAKE || stage == Stage.DASH_BRAKE; }

    private double cycle() {
        return (stage == Stage.HOVER || stage == Stage.CRUISE) ? (tick - start + phase) % 48 : 0;
    }

    private void enter(Stage target, double offset, double blend) {
        var previous = frame(0);
        residualX = previous.x;
        residualZ = previous.z;
        stage = target;
        start = tick;
        phase = offset;
        blendTicks = blend;
    }

    Frame frame(float partial) {
        double age = tick - start + (double) partial;
        double time = switch (stage) {
            case HOVER, CRUISE, DASH -> (phase + age) % stage.ticks;
            default -> Math.min(age, stage.ticks);
        };
        float weight = blendTicks == 0 ? 1 : smooth(age / blendTicks);
        double rebound = 1 - smooth(age / 7);
        double forward = braking() ? curve(stage == Stage.BRAKE ? STOP : COAST, age) : 0;
        double up = switch (stage) {
            case LAUNCH -> curve(LIFT, age);
            case RUN_LAUNCH -> curve(RUN_LIFT, age);
            default -> 0;
        };
        return new Frame(stage.clip, time, start, weight, lerp(oldBack, back, partial), lerp(oldSide, side, partial),
                lerp(oldTurn, turn, partial), lerp(beforeYaw, yaw, partial),
                residualX * rebound + brakeX * forward, up, residualZ * rebound + brakeZ * forward);
    }

    private static float approach(float value, float target, float step) {
        return value + Math.clamp(target - value, -step, step);
    }

    private static float lerp(float a, float b, float p) { return a + (b - a) * p; }

    private static float smooth(double t) {
        t = Math.clamp(t, 0, 1);
        return (float) (t * t * (3 - 2 * t));
    }

    private static double curve(double[] values, double t) {
        int i = Math.min((int) t, values.length - 1);
        return i + 1 == values.length ? values[i] : values[i] + (values[i + 1] - values[i]) * (t - i);
    }
}
