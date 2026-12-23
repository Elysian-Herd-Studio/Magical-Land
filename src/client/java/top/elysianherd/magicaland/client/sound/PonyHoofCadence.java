package top.elysianherd.magicaland.client.sound;

import java.util.Arrays;
import java.util.List;

/** 动画触地标记与有界的客户端 tick 调度；不访问实体、渲染或音频设备。 */
public final class PonyHoofCadence {
    public static final int LEFT_FRONT = 1, RIGHT_FRONT = 2, LEFT_HIND = 4, RIGHT_HIND = 8, ALL = 15;
    public static final double MAX_GAP_TICKS = 4, TRANSITION_TICKS = 3;
    private static final double EPSILON = 1e-7, HOOF_COOLDOWN = 2, MAX_CORRECTION = 2;
    public record Contact(int hoofMask, double seconds, float intensity) {
        public Contact(int hoofMask, double seconds) { this(hoofMask, seconds, 1); }
    }
    public record Profile(String action, double lengthSeconds, boolean loop, List<Contact> contacts) {
        public Profile { contacts = List.copyOf(contacts); }
        public double lengthTicks() { return lengthSeconds * 20; }
        private double beat(int index) { return contacts.get(index).seconds() * 20; }
        private double span(int index) {
            double end = index + 1 < contacts.size() ? beat(index + 1) : lengthTicks() + beat(0);
            return end - beat(index);
        }
    }
    public record Impact(int hoofMask, boolean landing, float intensity) {
        public Impact(int hoofMask, boolean landing) { this(hoofMask, landing, 1); }
    }

    private static final List<Profile> PROFILES = List.of(
            // 两秒内走三轮。对角双蹄合到后蹄接地的时刻。
            new Profile("walk", 2, true, List.of(
                    new Contact(LEFT_FRONT | RIGHT_HIND, 15 / 48.0), new Contact(RIGHT_FRONT | LEFT_HIND, 31 / 48.0),
                    new Contact(LEFT_FRONT | RIGHT_HIND, 47 / 48.0), new Contact(RIGHT_FRONT | LEFT_HIND, 63 / 48.0),
                    new Contact(LEFT_FRONT | RIGHT_HIND, 79 / 48.0), new Contact(RIGHT_FRONT | LEFT_HIND, 95 / 48.0))),
            new Profile("walk_left", .56, true, List.of(new Contact(LEFT_FRONT | RIGHT_HIND, .23),
                    new Contact(RIGHT_FRONT | LEFT_HIND, .5098))),
            new Profile("walk_right", .56, true, List.of(new Contact(LEFT_FRONT | RIGHT_HIND, .2299),
                    new Contact(RIGHT_FRONT | LEFT_HIND, .51))),
            fourBeat("slow_walk", .75),
            fourBeat("slow_walk_earsdown", .75),
            fourBeat("weary_walk", .6),
            fourBeat("slowed_walk", .6),
            fourBeat("slowed_walk_earsdown", .6),
            new Profile("run", .375, true, List.of(new Contact(RIGHT_HIND, 0), new Contact(RIGHT_FRONT, .0375),
                    new Contact(LEFT_FRONT | LEFT_HIND, .25))),
            new Profile("backward_walk", .6, true, List.of(new Contact(LEFT_HIND, .1167),
                    new Contact(RIGHT_FRONT, .2668), new Contact(RIGHT_HIND, .4167), new Contact(LEFT_FRONT, .5668))),
            new Profile("slowed_backward_walk", 1, true, List.of(new Contact(LEFT_HIND, .1937),
                    new Contact(RIGHT_FRONT, .4438), new Contact(RIGHT_HIND, .6937), new Contact(LEFT_FRONT, .9438))),
            new Profile("sneak", .88, true, List.of(new Contact(RIGHT_HIND, .0039), new Contact(RIGHT_FRONT, .2079),
                    new Contact(LEFT_HIND, .4437), new Contact(LEFT_FRONT, .6477))),
            new Profile("sneak_back", .84, true, List.of(new Contact(RIGHT_HIND, .2204), new Contact(LEFT_FRONT, .4128),
                    new Contact(LEFT_HIND, .6405), new Contact(RIGHT_FRONT, .8334))),
            new Profile("sneak_left", .56, true, List.of(new Contact(LEFT_HIND, .0084), new Contact(RIGHT_FRONT, .1447),
                    new Contact(RIGHT_HIND, .2795), new Contact(LEFT_FRONT, .4252))),
            new Profile("sneak_right", .56, true, List.of(new Contact(RIGHT_HIND, .0085), new Contact(LEFT_FRONT, .1447),
                    new Contact(LEFT_HIND, .2795), new Contact(RIGHT_FRONT, .4252))),
            brake("brake_settle", true), brake("brake_settle", false),
            brake("brake_bounce", true), brake("brake_bounce", false),
            brake("brake_pant", true), brake("brake_pant", false),
            new Profile("jump_land", .75, false, List.of(new Contact(ALL, 0, .48f))),
            new Profile("sneak_land", .50, false, List.of(new Contact(ALL, 0, .48f))),
            new Profile("sneak_step_land", .50, false, List.of(new Contact(ALL, 0, .48f))),
            new Profile("land", .90, false, List.of(new Contact(ALL, 0, .52f))),
            new Profile("medium_land", .95, false, List.of(new Contact(ALL, 0, .66f))),
            new Profile("larger_land", 1.30, false, List.of(new Contact(ALL, 0, .85f), new Contact(ALL, .5, .56f))),
            new Profile("run_land", .25, false, List.of(new Contact(LEFT_FRONT | LEFT_HIND, 0, .91f),
                    new Contact(RIGHT_FRONT | RIGHT_HIND, .1625, .95f))));
    private static final List<Contact> RUN_IMPACTS = List.of(new Contact(RIGHT_FRONT | RIGHT_HIND, .0375),
            new Contact(LEFT_FRONT | LEFT_HIND, .25));

    private double previousTick = Double.NaN, airStarted = Double.NaN, phase, previousSpeed = 1;
    private Profile current;
    private boolean wasGrounded, wasMoving;
    private final double[] lastHoofTick = new double[4], lastHoofPhase = new double[4];

    public PonyHoofCadence() { reset(); }
    private static Profile fourBeat(String action, double length) {
        return new Profile(action, length, true, List.of(new Contact(RIGHT_FRONT, 0),
                new Contact(LEFT_HIND, length / 4), new Contact(LEFT_FRONT, length / 2),
                new Contact(RIGHT_HIND, length * 3 / 4)));
    }
    private static Profile brake(String action, boolean left) {
        int front = left ? LEFT_FRONT : RIGHT_FRONT, hind = left ? LEFT_HIND : RIGHT_HIND;
        int other = left ? RIGHT_FRONT : LEFT_FRONT;
        String clip = action + (left ? "_left" : "_right");
        // 先撑地的一侧接疾跑末拍，另一侧前后蹄相差一刻，合在较晚的触地帧。
        var brace = new Contact(front | hind, 0, 1.18f);
        var catchUp = new Contact(ALL ^ (front | hind), left ? .15 : .20, .95f);
        var plant = new Contact(hind, left ? .3625 : .325, .63f);
        return switch (action) {
            case "brake_settle" -> new Profile(clip, 1.075, false, List.of(brace, catchUp, plant,
                    new Contact(front, .7125, .48f)));
            case "brake_pant" -> new Profile(clip, 3.875, false, List.of(brace, catchUp, plant,
                    new Contact(front, .5875, .53f), new Contact(other, 3.0375, .42f),
                    new Contact(front, 3.4125, .38f)));
            // 每次腾空取第一只蹄接地的时刻，四蹄合为一声。
            case "brake_bounce" -> new Profile(clip, 2.425, false, List.of(brace, catchUp,
                    new Contact(hind, left ? .30 : .2875, .74f), new Contact(ALL, .65, .97f),
                    new Contact(ALL, 1.1625, .80f), new Contact(ALL, 1.625, .61f)));
            default -> throw new IllegalArgumentException(action);
        };
    }

    public static List<Profile> profiles() { return PROFILES; }
    public static Profile profile(String action) {
        for (var profile : PROFILES) if (profile.action().equals(action)) return profile;
        return null;
    }
    public static double strideTicks(String action) {
        Profile p = profile(action);
        if (p == null) return Double.NaN;
        return "walk".equals(action) ? p.lengthTicks() / 3 : p.lengthTicks();
    }
    private static boolean sneaking(Profile profile) {
        return profile != null && profile.loop() && profile.action().startsWith("sneak");
    }

    public static boolean walking(String action) {
        return "walk".equals(action) || "backward_walk".equals(action)
                || "walk_left".equals(action) || "walk_right".equals(action);
    }

    private static double walkOffset(String action) {
        return "backward_walk".equals(action) ? .258 * 20 : 0;
    }

    /** 普通步行对齐迈腿进度，蹲行对齐刚落地的蹄子和拍内进度。 */
    public static double matchPhase(String from, double phaseTicks, String to) {
        Profile source = profile(from), target = profile(to);
        if (source == target || !validPhase(phaseTicks)) return phaseTicks;
        if (walking(from) && walking(to)) {
            double cycle = (phaseTicks - walkOffset(from)) / strideTicks(from);
            double targetStride = strideTicks(to);
            double position = wrap(cycle * targetStride + walkOffset(to), targetStride);
            return position + EPSILON >= targetStride ? 0 : position;
        }
        if (!sneaking(source) || !sneaking(target)) return phaseTicks;
        double tick = wrap(phaseTicks, source.lengthTicks());
        if (tick + EPSILON < source.beat(0)) tick += source.lengthTicks();
        int index = source.contacts().size() - 1;
        while (index > 0 && tick + EPSILON < source.beat(index)) index--;
        int hoof = source.contacts().get(index).hoofMask();
        double progress = Math.max(0, tick - source.beat(index)) / source.span(index);
        for (int i = 0; i < target.contacts().size(); i++) {
            if (target.contacts().get(i).hoofMask() == hoof)
                return wrap(target.beat(i) + progress * target.span(i), target.lengthTicks());
        }
        return phaseTicks;
    }

    /** 无实体地速时按原版蹲行的 limbSpeed 估算倍率。 */
    public static double speed(String action, double limbSpeed) {
        return sneaking(profile(action)) && Double.isFinite(limbSpeed) ? Math.max(0, limbSpeed / .2590308) : 1;
    }
    public void reset() {
        previousTick = airStarted = Double.NaN; current = null; phase = 0; previousSpeed = 1;
        wasGrounded = wasMoving = false;
        Arrays.fill(lastHoofTick, Double.NEGATIVE_INFINITY);
        Arrays.fill(lastHoofPhase, Double.NEGATIVE_INFINITY);
    }

    double runPhase(double tick, double observedPhase, double observedTick) {
        double elapsed = tick - previousTick;
        if (current == null || !"run".equals(current.action()) || !wasMoving || !wasGrounded
                || elapsed < 0 || elapsed > MAX_GAP_TICKS) return Double.NaN;
        double age = tick - observedTick;
        double now = validPhase(observedPhase) && age >= 0 && age <= 3
                ? observedPhase + age * previousSpeed : phase + elapsed * previousSpeed;
        return validPhase(now) ? wrap(now, current.lengthTicks()) : Double.NaN;
    }

    /** controllerPhaseTicks 是本动作的局部 tick，可循环回零；无近期世界渲染观测时传 NaN。 */
    public List<Impact> update(String action, double gameTick, double limbSpeed, boolean onGround,
                               boolean moving, double controllerPhaseTicks) {
        return updateAtRate(action, gameTick, speed(action, limbSpeed), onGround, moving, controllerPhaseTicks);
    }

    List<Impact> updateAtRate(String action, double gameTick, double rate, boolean onGround,
                              boolean moving, double controllerPhaseTicks) {
        if (!Double.isFinite(gameTick)) { reset(); return List.of(); }
        if (!Double.isFinite(rate) || rate <= 0) { rate = 0; moving = false; }
        var next = profile(action);
        if (!Double.isFinite(previousTick) || gameTick < previousTick) {
            reset(); baseline(next, gameTick, rate, onGround, moving, controllerPhaseTicks); return List.of();
        }
        if (gameTick == previousTick) return List.of();
        double elapsed = gameTick - previousTick;
        boolean landing = next != null && ("land".equals(action) || action.endsWith("_land"));
        boolean landed = !wasGrounded && onGround && (landing || Double.isFinite(airStarted)
                && gameTick - airStarted >= 3 && !airborne(action));
        if (onGround) airStarted = Double.NaN;
        else if (wasGrounded || !Double.isFinite(airStarted)) airStarted = gameTick;
        boolean turning = current != null && current != next && wasMoving && moving && wasGrounded && onGround
                && (sneaking(current) && sneaking(next) || walking(current.action()) && walking(action));
        boolean braking = next != null && action.startsWith("brake_");
        boolean changed = current != next || !braking && !landing && !wasMoving && moving;
        boolean brace = braking && changed && wasGrounded && controllerPhaseTicks == 0
                && !repeatsRunStep(next.contacts().get(0).hoofMask(), gameTick);
        previousTick = gameTick; wasGrounded = onGround; wasMoving = moving;
        double advance = elapsed * previousSpeed; previousSpeed = rate;
        if (elapsed > MAX_GAP_TICKS) {
            airStarted = onGround ? Double.NaN : gameTick;
            baseline(next, gameTick, rate, onGround, moving, controllerPhaseTicks); return List.of();
        }
        if (turning) {
            // 切向前的最后一段仍按旧步序落蹄，随后与画面一起切入新相位。
            double observed = matchPhase(action, controllerPhaseTicks, current.action());
            if ("walk".equals(current.action()) && validPhase(observed)) {
                // 反推只得到一轮内的进度，按切换前的步序找回原来的那一轮。
                double stride = strideTicks("walk");
                observed += Math.rint((phase + advance - observed) / stride) * stride;
                observed = wrap(observed, current.lengthTicks());
            }
            var impacts = step(current, gameTick, advance, true, observed);
            phase = matchPhase(current.action(), phase, action);
            current = next;
            Arrays.fill(lastHoofPhase, phase);
            if (walking(action)) {
                // 两拍与四拍交接时，同一次落地可能换成另一组蹄子。
                double recent = Double.NEGATIVE_INFINITY;
                for (double tick : lastHoofTick) recent = Math.max(recent, tick);
                Arrays.fill(lastHoofTick, recent);
            }
            return impacts;
        }
        if (changed) {
            if ("run".equals(action) && current != null && "run_land".equals(current.action())
                    && !validPhase(controllerPhaseTicks)) controllerPhaseTicks = 2.5;
            baseline(next, gameTick, rate, onGround, moving, controllerPhaseTicks);
        }
        if (landed) {
            // 接地当刻合并前后蹄。没有指定落地动作时沿用通用落地声。
            var hit = landing ? next.contacts().get(0) : new Contact(ALL, 0);
            for (int hoof = 0; hoof < 4; hoof++)
                if ((hit.hoofMask() & (1 << hoof)) != 0) lastHoofTick[hoof] = gameTick;
            Arrays.fill(lastHoofPhase, phase);
            return List.of(new Impact(hit.hoofMask(), true, hit.intensity()));
        }
        if (braking || landing) {
            if (brace) phase = -1;
            return timedStep(next, gameTick, onGround, controllerPhaseTicks);
        }
        if (changed || next == null || !next.loop()) return List.of();
        return step(next, gameTick, advance, moving && onGround, controllerPhaseTicks);
    }

    private static boolean airborne(String action) {
        return "jump1".equals(action) || "run_jump".equals(action) || "run_jump_chain".equals(action)
                || "sneak_jump".equals(action) || "sneak_step_jump".equals(action)
                || "drop_light".equals(action) || "drop_medium".equals(action) || "drop_heavy".equals(action);
    }

    private boolean repeatsRunStep(int side, double gameTick) {
        if (current == null || !"run".equals(current.action())) return false;
        double left = Math.max(lastHoofTick[0], lastHoofTick[2]);
        double right = Math.max(lastHoofTick[1], lastHoofTick[3]);
        double last = Math.max(left, right);
        return gameTick - last <= MAX_GAP_TICKS && last == ((side & LEFT_FRONT) != 0 ? left : right);
    }

    private List<Impact> timedStep(Profile next, double gameTick, boolean onGround, double observed) {
        // 刹车和落地余拍按动作自身时间触发，玩家位置可以完全不动。
        if (!validPhase(observed)) { phase = Double.NaN; return List.of(); }
        if (observed <= phase) return List.of();
        double before = phase;
        phase = observed;
        if (!onGround || !Double.isFinite(before) || observed - before > MAX_GAP_TICKS) return List.of();
        int due = 0;
        float intensity = 0;
        for (var contact : next.contacts()) {
            double t = contact.seconds() * 20;
            if (t <= before + EPSILON || t > observed + EPSILON) continue;
            for (int hoof = 0; hoof < 4; hoof++) {
                if ((contact.hoofMask() & (1 << hoof)) == 0 || gameTick - lastHoofTick[hoof] < HOOF_COOLDOWN) continue;
                due |= 1 << hoof;
                lastHoofTick[hoof] = gameTick;
                intensity = Math.max(intensity, contact.intensity());
            }
        }
        return due == 0 ? List.of() : List.of(new Impact(due, false, intensity));
    }

    private List<Impact> step(Profile next, double gameTick, double advance, boolean audible, double controllerPhaseTicks) {
        double before = phase, after = phase + advance;
        if (validPhase(controllerPhaseTicks)) {
            double observed = wrap(controllerPhaseTicks, next.lengthTicks());
            observed += Math.rint((after - observed) / next.lengthTicks()) * next.lengthTicks();
            if (Math.abs(observed - after) > MAX_CORRECTION) {
                phase = observed;
                for (int i = 0; i < 4; i++) lastHoofPhase[i] = Math.max(lastHoofPhase[i], phase);
                return List.of();
            }
            // 临界帧在 loop 两侧抖动时不倒播，不重复跨过同一只蹄的标记。
            after = Math.max(before, observed);
        }
        phase = after;
        if (!audible) {
            for (int i = 0; i < 4; i++) lastHoofPhase[i] = Math.max(lastHoofPhase[i], after);
            return List.of();
        }
        int due = 0;
        for (var contact : mergedContacts(next)) {
            double time = contact.seconds() * 20, length = next.lengthTicks();
            long first = Math.max(0, (long)Math.floor((before - time + EPSILON) / length) + 1);
            for (long cycle = first; cycle <= first + 1; cycle++) {
                double crossing = cycle * length + time;
                if (crossing > after + EPSILON) break;
                if (crossing <= before + EPSILON) continue;
                for (int hoof = 0; hoof < 4; hoof++) if ((contact.hoofMask() & (1 << hoof)) != 0
                        && crossing > lastHoofPhase[hoof] + EPSILON) {
                    lastHoofPhase[hoof] = crossing;
                    if (gameTick - lastHoofTick[hoof] >= HOOF_COOLDOWN - EPSILON) {
                        due |= 1 << hoof; lastHoofTick[hoof] = gameTick;
                    }
                }
            }
        }
        // 同 tick 的多蹄接触只发一声；音量由调用方限幅，不按蹄数线性叠加。
        return due == 0 ? List.of() : List.of(new Impact(due, false));
    }
    private void baseline(Profile profile, double tick, double rate, boolean grounded, boolean moving, double observed) {
        current = profile; previousTick = tick; previousSpeed = rate; wasGrounded = grounded; wasMoving = moving;
        if (grounded) airStarted = Double.NaN;
        else if (!Double.isFinite(airStarted)) airStarted = tick;
        if (profile != null && !profile.loop()) phase = validPhase(observed) ? observed : Double.NaN;
        else phase = profile != null && validPhase(observed) ? wrap(observed, profile.lengthTicks()) : -TRANSITION_TICKS;
        Arrays.fill(lastHoofPhase, phase);
    }
    private static boolean validPhase(double phase) { return Double.isFinite(phase) && phase >= 0 && phase < 1e9; }
    private static double wrap(double value, double length) { return value - Math.floor(value / length) * length; }
    private static List<Contact> mergedContacts(Profile profile) {
        // 疾跑时相隔一帧的两次落蹄合并到较晚一帧。
        return "run".equals(profile.action()) ? RUN_IMPACTS : profile.contacts();
    }
}
