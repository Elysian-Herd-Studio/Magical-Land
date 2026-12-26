package top.elysianherd.magicaland.client.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static java.lang.Math.*;

/** 一艘船共用动作时钟，前后座的反应延迟已包含在各自片段里。 */
public final class BoatMotion {
    public static final String RAFT_BASE = "raft_solo_rest";

    public record Layer(String clip, double seconds, double weight, boolean mirror) {}
    public record Frame(float yaw, double roll, double pitch, double bob, int seat, boolean raft, double dipTime,
                        double idleWeight, double lookWeight, List<Layer> layers) {}

    private enum Cue {
        REST(0, 1), DIP(0, 0), WATCH(0, 0), PEEK(0, 0), NAP(0, 0),
        DRIVE(.8, .45), LEFT(2.88, .22), RIGHT(4.46, .22), COAST(6.4, .3),
        PIVOT_LEFT(8.6, .2), PIVOT_RIGHT(8.6, .2), REVERSE(10.65, .09),
        BACK_TURN(11.75, .09), SETTLE(13.55, .15), BRAKE(17.2, .33), HIT(21.2, 0);

        final double start, look;
        Cue(double start, double look) { this.start = start; this.look = look; }

        String clip(int seat, boolean raft) {
            if (raft) {
                return raftBase(seat) + switch (this) {
                    case REST -> "_rest";
                    case PEEK -> "_peek";
                    case NAP -> "_nap";
                    case PIVOT_RIGHT -> "_pivot";
                    default -> "_sail";
                };
            }
            String base = seat == 0 ? "boat" : seat == 1 ? "boat_front" : "boat_back";
            return switch (this) {
                case REST -> base;
                case DIP -> "boat_dip";
                case WATCH -> "boat_watch";
                case PEEK -> base + "_peek";
                case NAP -> base + "_nap";
                default -> base + "_sail";
            };
        }

        double seconds(double age, int seat, boolean raft) {
            return switch (this) {
                case REST -> age % (seat == 0 && !raft ? 4 : 10);
                case DIP, WATCH -> min(age, 13.2);
                case NAP, PEEK -> min(age, 10);
                case LEFT -> hold(age, .55, .10);
                case RIGHT -> hold(age, .72, .11);
                case PIVOT_LEFT, PIVOT_RIGHT -> hold(age, .66, .15) - (raft && this == PIVOT_RIGHT ? start : 0);
                case REVERSE -> hold(age, .81, .22);
                case BACK_TURN -> hold(age, .72, .17);
                case SETTLE -> min(start + age, 14.7);
                case COAST -> min(start + age, 8.45);
                case BRAKE -> min(start + age, 18.69);
                case HIT -> min(start + age, 24);
                case DRIVE -> start + age;
            };
        }

        private double hold(double age, double lead, double span) {
            return start + (age < lead ? age : lead + span * sin((age - lead) / span));
        }
    }

    private static String raftBase(int seat) {
        return seat == 0 ? "raft_solo" : seat == 1 ? "raft_front" : "raft_back";
    }

    static boolean riding(String name) {
        return "boat".equals(name) || RAFT_BASE.equals(name);
    }

    private static final class Track {
        final Cue cue;
        final int since;
        double before, weight;
        int fade = 6;
        Track(Cue cue, int since) { this.cue = cue; this.since = since; }
    }

    private final List<Track> tracks = new ArrayList<>();
    private final long seed;
    private final boolean raft;
    private int last = Integer.MIN_VALUE, still, since, impact = -100, launch;
    private double speed, forward;
    private float yaw, priorYaw;
    private boolean rowing, paired, singleSeat;
    private Cue active = Cue.REST;

    public BoatMotion(UUID id, boolean raft) {
        this.raft = raft;
        seed = id.getMostSignificantBits() ^ id.getLeastSignificantBits();
    }

    boolean raft() { return raft; }
    boolean sampled(int tick) { return tick == last; }

    public void tick(int tick, long worldTime, float oldYaw, float newYaw, double dx, double dz,
                     boolean leftPaddle, boolean rightPaddle, boolean collision, boolean solo,
                     boolean pair, boolean water, boolean relaxed) {
        if (tick == last) return;
        double distance = hypot(dx, dz);
        boolean fresh = last != tick - 1 || distance > 2.5 || pair != paired || solo != singleSeat;
        last = tick;
        paired = pair;
        singleSeat = solo;
        priorYaw = oldYaw;
        yaw = newYaw;
        double angle = toRadians(yaw);
        double along = dz * cos(angle) - dx * sin(angle);
        double turn = IEEEremainder(yaw - priorYaw, 360);
        if (fresh) {
            tracks.clear();
            active = Cue.REST;
            speed = forward = 0;
            still = 0;
            rowing = false;
            impact = tick - 100;
            if (distance > 2.5) distance = along = 0;
        }
        boolean both = leftPaddle && rightPaddle;
        boolean single = leftPaddle != rightPaddle;
        boolean backing = !both && along < -.004;
        boolean stopped = !both && !single && distance < .005 && abs(turn) < .24;
        still = stopped && relaxed ? still + 1 : 0;
        if (both && !rowing) launch = tick;
        if (!fresh && tick - impact > 28 && speed > .115 && distance < speed * (collision ? .74 : .31))
            impact = tick;
        int age = tick - since;
        Cue next;
        if (tick == impact || active == Cue.HIT && (tick - impact < 15
                || tick - impact < (paired ? 54 : singleSeat ? 49 : 16) && distance < .036)) {
            next = Cue.HIT;
        } else if (both) {
            boolean turning = abs(turn) > (active == Cue.LEFT || active == Cue.RIGHT ? 1.1 : 2.2);
            next = turning ? (turn < 0 ? Cue.LEFT : Cue.RIGHT) : Cue.DRIVE;
        } else if (backing) {
            next = single ? Cue.BACK_TURN : Cue.REVERSE;
        } else if (single) {
            next = rightPaddle ? Cue.PIVOT_LEFT : Cue.PIVOT_RIGHT;
        } else if (active == Cue.REVERSE || active == Cue.BACK_TURN || active == Cue.SETTLE && age < 19) {
            next = Cue.SETTLE;
        } else if (rowing && forward > .075 && along < forward * .9 - .003
                || active == Cue.BRAKE && age < 25) {
            next = Cue.BRAKE;
        } else if (rowing && speed > .035 || active == Cue.COAST && age < 36) {
            next = Cue.COAST;
        } else if (distance > .045 && !collision) {
            next = Cue.DRIVE;
        } else {
            next = idle(worldTime, solo, water, age);
        }
        tracks.removeIf(track -> track.weight == 0);
        if (fresh || next != active) {
            active = next;
            since = tick;
            if (next == Cue.DRIVE && !fresh) since -= min(tick - launch, 48 + (tick - launch) % 16);
            tracks.add(new Track(next, since));
        }
        speed = distance;
        forward = along;
        rowing = both;
        blend(fresh);
    }

    private Cue idle(long now, boolean solo, boolean water, int age) {
        if (still < 20 * 30) return Cue.REST;
        if (active == Cue.PEEK || active == Cue.NAP) return (paired || raft) && age < 194 ? active : Cue.REST;
        if (active == Cue.DIP || active == Cue.WATCH) return solo && water && age < 258 ? active : Cue.REST;
        // 以船的 UUID 和世界时间确定机会，前后座及观察者使用同一时间点。
        long window = Math.floorDiv(now, 1200);
        long hash = seed ^ (window * 0x9e3779b97f4a7c15L);
        hash = (hash ^ hash >>> 30) * 0xbf58476d1ce4e5b9L;
        hash ^= hash >>> 27;
        if (Math.floorMod(now, 1200) != 180 + Math.floorMod(hash, 680)) return Cue.REST;
        int roll = Math.floorMod(hash >>> 14, 100);
        if (!raft && solo && water) return roll < 18 ? Cue.DIP : roll < 44 ? Cue.WATCH : Cue.REST;
        if (!paired && !raft) return Cue.REST;
        if (still >= 3600 && roll < 15) return Cue.NAP;
        return roll >= 15 && roll < 43 ? Cue.PEEK : Cue.REST;
    }

    private void blend(boolean fresh) {
        // 各段最多再保留六刻，快速交替按键也能在限定时间内收完上一段。
        Track target = tracks.get(tracks.size() - 1);
        int ticks = active == Cue.HIT ? 2 : active == Cue.REST ? 6 : 5;
        double remaining = 1;
        for (Track track : tracks) {
            track.before = track.weight;
            if (track == target) continue;
            track.fade = min(track.fade, ticks);
            track.weight -= track.weight / track.fade--;
            remaining -= track.weight;
        }
        target.weight = remaining;
        if (fresh) target.before = remaining;
    }

    public Frame frame(int seat, float partial) {
        double u = max(0, min(1, partial));
        double look = 0, idle = 0, dip = -1;
        List<Layer> layers = new ArrayList<>(tracks.size() + 1);
        for (Track track : tracks) {
            double weight = track.before + (track.weight - track.before) * u;
            if (weight <= 0) continue;
            Cue cue = track.cue;
            double age = max(0, (last - track.since - 1 + u) * .05);
            if (cue == Cue.HIT && !paired && !singleSeat) age = min(age, .85);
            if (cue.start == 0) idle += weight;
            if (cue == Cue.DIP && active == Cue.DIP) dip = age;
            look += weight * cue.look;
            String clip = cue.clip(seat, raft);
            if (cue == Cue.DRIVE && age > 1.8) {
                // 直行每桨 16 刻。衔接同相位，跳过起步笑脸和后座眨眼。
                double phase = (age - 1.8) % .8;
                double x = min(1, phase / .14);
                x = x * x * (3 - 2 * x);
                if (raft && age >= 2.6) x = 1;
                if (x < 1) layers.add(new Layer(clip, (age < 2.6 ? 2.6 : 21.0) + phase, weight * (1 - x), false));
                if (x > 0) layers.add(new Layer(raft ? raftBase(seat) + "_cruise" : clip,
                        raft ? phase : 20.2 + phase, weight * x, false));
            } else {
                // 横卧的乘客始终朝同一侧，原地右转使用独立动作。
                layers.add(new Layer(clip, cue.seconds(age, seat, raft), weight, !raft && cue == Cue.PIVOT_RIGHT));
            }
        }
        var rock = BoatRock.sample(layers);
        float heading = (float) (priorYaw + u * IEEEremainder(yaw - priorYaw, 360));
        if (raft) look *= .45;
        return new Frame(heading, rock.roll(), rock.pitch(), rock.bob(), seat, raft, dip, min(idle, 1), min(look, 1), List.copyOf(layers));
    }
}
