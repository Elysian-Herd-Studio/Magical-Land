package top.elysianherd.magicaland.client.animation;

import java.util.UUID;
import java.util.function.LongToIntFunction;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.RawAnimation;

/** 每个动作有独立的时间表。只在观察到起点时播放，重新进入镜头不补播。 */
public class PonyIdleSchedule {
    private static final RawAnimation OPEN = RawAnimation.begin().thenLoop(PonyEmoteAnimations.OPEN_EYES);
    private static final RawAnimation BLINK = RawAnimation.begin().thenLoop(PonyFlightAnimations.BLINK);
    private static final RawAnimation SWISH = RawAnimation.begin().thenPlay("idle_swish");

    public record Event(long window, double at, int variant) {}

    private final int period, warmup, length, chance, first, jitter;
    private final long salt;
    private final LongToIntFunction variation;
    private Object owner, world;
    private double lastTime = Double.NaN, since = Double.NaN;
    private Event active;

    PonyIdleSchedule(int period, int warmup, int length, int chance, int first, int jitter,
                     long salt, LongToIntFunction variation) {
        this.period = period;
        this.warmup = warmup;
        this.length = length;
        this.chance = chance;
        this.first = first;
        this.jitter = jitter;
        this.salt = salt;
        this.variation = variation;
    }

    public static PonyIdleSchedule blinks() {
        return new PonyIdleSchedule(74, 3, 24, 100, 4, 45, 0x3795bd13L, seed -> Math.floorMod(seed, 24));
    }

    public static PonyIdleSchedule swishes() {
        return new PonyIdleSchedule(220, 20, 70, 65, 24, 112, 0x167e56cdL, seed -> Math.floorMod(seed, 6));
    }

    public Event sample(Object owner, Object world, UUID id, double ticks, boolean allowed) {
        if (!allowed || owner == null || world == null || id == null || !Double.isFinite(ticks) || ticks < 0) {
            reset();
            return null;
        }
        double previous = lastTime;
        lastTime = ticks;
        if (owner != this.owner || world != this.world || Double.isNaN(previous) || ticks < previous || ticks - previous > 5) {
            this.owner = owner;
            this.world = world;
            since = ticks;
            active = null;
        } else if (active != null && ticks >= active.at + length) {
            active = null;
        } else if (active == null && (long) previous < (long) ticks) {
            Event next = candidate(id, ticks);
            if (next != null && previous < next.at && ticks >= next.at && next.at - since >= warmup)
                active = next;
        }
        return active;
    }

    private Event candidate(UUID id, double ticks) {
        long seed = mix(id.getMostSignificantBits() ^ Long.rotateLeft(id.getLeastSignificantBits(), 23) ^ salt);
        int phase = Math.floorMod(seed, period);
        long window = (long) Math.floor((ticks + phase) / period);
        long roll = mix(seed ^ window * 0x9e3779b97f4a7c15L);
        if (Math.floorMod(roll, 100) >= chance) return null;
        double at = window * (double) period - phase + first + Math.floorMod(mix(roll + 5), jitter);
        return new Event(window, at, variation.applyAsInt(mix(roll + 6)));
    }

    public void reset() {
        owner = world = null;
        lastTime = since = Double.NaN;
        active = null;
    }

    static long mix(long value) {
        value = (value ^ value >>> 30) * 0xbf58476d1ce4e5b9L;
        value = (value ^ value >>> 27) * 0x94d049bb133111ebL;
        return value ^ value >>> 31;
    }

    public static PlayState blink(AnimationState<?> state, Event event, double ticks) {
        if (event == null) return state.setAndContinue(OPEN);
        double age = ticks - event.at;
        if (event.variant < 3 && age >= 12) age -= 12;
        // 只采样原眨眼曲线中合眼、睁眼的片段，保留主动作的视线。
        double frame = 30 + age * (1 + (event.variant % 3) * .16);
        if (frame >= 41) return state.setAndContinue(OPEN);
        state.getController().setAnimation(BLINK);
        ((PonyTimedAnimationController<?>) state.getController()).seekAnimation(frame);
        return PlayState.CONTINUE;
    }

    public static PlayState swish(AnimationState<?> state, Event event, double ticks) {
        if (event == null) return PonyIdleOverlay.stopMotion(state);
        float gain = .76f + .12f * (event.variant / 2);
        return PonyIdleOverlay.play(state, event, ticks, SWISH, gain, event.variant % 2 == 1);
    }
}
