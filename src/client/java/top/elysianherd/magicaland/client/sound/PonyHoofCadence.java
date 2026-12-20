package top.elysianherd.magicaland.client.sound;

import java.util.Arrays;
import java.util.List;

/** 动画触地标记与有界的客户端 tick 调度；不访问实体、渲染或音频设备。 */
public final class PonyHoofCadence {
    public static final int LEFT_FRONT = 1, RIGHT_FRONT = 2, LEFT_HIND = 4, RIGHT_HIND = 8, ALL = 15;
    public static final double MAX_GAP_TICKS = 4, TRANSITION_TICKS = 3;
    private static final double EPSILON = 1e-7, HOOF_COOLDOWN = 2, MAX_CORRECTION = 2;
    public record Contact(int hoofMask, double seconds) {}
    public record Profile(String action, double lengthSeconds, boolean loop, List<Contact> contacts) {
        public Profile { contacts = List.copyOf(contacts); }
        public double lengthTicks() { return lengthSeconds * 20; }
        private double beat(int index) { return contacts.get(index).seconds() * 20; }
        private double span(int index) {
            double end = index + 1 < contacts.size() ? beat(index + 1) : lengthTicks() + beat(0);
            return end - beat(index);
        }
    }
    public record Impact(int hoofMask, boolean landing) {}

    private static final List<Profile> PROFILES = List.of(
            new Profile("walk", .6667, true, List.of(new Contact(RIGHT_FRONT | LEFT_HIND, 0),
                    new Contact(LEFT_FRONT | RIGHT_HIND, .3333))),
            new Profile("walk_left", .56, true, List.of(new Contact(LEFT_FRONT | RIGHT_HIND, .23),
                    new Contact(RIGHT_FRONT | LEFT_HIND, .5098))),
            new Profile("walk_right", .56, true, List.of(new Contact(LEFT_FRONT | RIGHT_HIND, .2299),
                    new Contact(RIGHT_FRONT | LEFT_HIND, .51))),
            fourBeat("slow_walk", .75),
            fourBeat("slow_walk_earsdown", .75),
            fourBeat("weary_walk", .6),
            fourBeat("slowed_walk", .6),
            fourBeat("slowed_walk_earsdown", .6),
            new Profile("run", .375, true, List.of(new Contact(RIGHT_HIND, 0), new Contact(RIGHT_FRONT, .0417),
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
            new Profile("land", .5, false, List.of(new Contact(ALL, 0))),
            new Profile("larger_land", 1, false, List.of(new Contact(ALL, 0))));
    private static final List<Contact> RUN_IMPACTS = List.of(new Contact(RIGHT_FRONT | RIGHT_HIND, .0417),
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
    public static List<Profile> profiles() { return PROFILES; }
    public static Profile profile(String action) {
        for (var profile : PROFILES) if (profile.action().equals(action)) return profile;
        return null;
    }
    private static boolean sneaking(Profile profile) {
        return profile != null && profile.action().startsWith("sneak");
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
            double cycle = (phaseTicks - walkOffset(from)) / source.lengthTicks();
            return wrap(cycle * target.lengthTicks() + walkOffset(to), target.lengthTicks());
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
        boolean landed = !wasGrounded && onGround && (Double.isFinite(airStarted) && gameTick - airStarted >= 3
                || "land".equals(action) || "larger_land".equals(action));
        if (onGround) airStarted = Double.NaN;
        else if (wasGrounded || !Double.isFinite(airStarted)) airStarted = gameTick;
        boolean turning = current != null && current != next && wasMoving && moving && wasGrounded && onGround
                && (sneaking(current) && sneaking(next) || walking(current.action()) && walking(action));
        boolean changed = current != next || !wasMoving && moving;
        previousTick = gameTick; wasGrounded = onGround; wasMoving = moving;
        double advance = elapsed * previousSpeed; previousSpeed = rate;
        if (elapsed > MAX_GAP_TICKS) {
            airStarted = onGround ? Double.NaN : gameTick;
            baseline(next, gameTick, rate, onGround, moving, controllerPhaseTicks); return List.of();
        }
        if (turning) {
            // 切向前的最后一段仍按旧步序落蹄，随后与画面一起切入新相位。
            double observed = matchPhase(action, controllerPhaseTicks, current.action());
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
            baseline(next, gameTick, rate, onGround, moving, controllerPhaseTicks);
        }
        if (landed) {
            Arrays.fill(lastHoofTick, gameTick);
            Arrays.fill(lastHoofPhase, phase);
            return List.of(new Impact(ALL, true));
        }
        if (changed || next == null || !next.loop()) return List.of();
        return step(next, gameTick, advance, moving && onGround, controllerPhaseTicks);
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
                // 普通走路起步时对角双蹄已着地。
                if (crossing <= before + EPSILON || crossing == 0 && "walk".equals(next.action())) continue;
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
        phase = profile != null && validPhase(observed) ? wrap(observed, profile.lengthTicks()) : -TRANSITION_TICKS;
        Arrays.fill(lastHoofPhase, phase);
    }
    private static boolean validPhase(double phase) { return Double.isFinite(phase) && phase >= 0 && phase < 1e9; }
    private static double wrap(double value, double length) { return value - Math.floor(value / length) * length; }
    private static List<Contact> mergedContacts(Profile profile) {
        // 疾跑时相隔一帧的两次落蹄合并到较晚一帧。
        return "run".equals(profile.action()) ? RUN_IMPACTS : profile.contacts();
    }
}
