package top.elysianherd.magicaland.client.animation;

import net.minecraft.util.math.MathHelper;

import static top.elysianherd.magicaland.client.animation.SwimBreath.bump;
import static top.elysianherd.magicaland.client.emote.EmoteMotion.smooth;

/** 水深取脚底到水面的距离，单位为格。所有偏移只用于绘制。 */
public final class SwimMotion {
    private static final float WATERLINE = 19.38f / 16;
    private static final int WADE_TICKS = 10;
    final SwimTread tread = new SwimTread();
    final SwimBreath breath = new SwimBreath();
    private final long seed;
    private int ticks = -1, highStart = -100, settle = -100, launch, coast, lastCoast;
    private boolean pressing, wading;
    private float entryTravel, entryStep, bottomSupport;
    private float dive, power;
    private SwimSprint sprint;
    private State before, now;

    private record State(float yaw, float pitch, float forward, float left, float turn, float high,
                         float lift, float near, float deep, float rise) {}

    SwimMotion(long seed) { this.seed = seed; }

    void tick(float heading, float body, float pitch, float forward, float left, float depth,
              float clearance, float dy, boolean swim, boolean holding, boolean underwater, float air) {
        ticks++;
        if (ticks == 0) wading = !swim && depth + dy < WATERLINE && Math.abs(dy) < .15f;
        if (wading && ticks < WADE_TICKS) {
            entryTravel += dy;
            entryStep = dy;
        }
        breath.tick(underwater, air);
        lastCoast = coast;
        if (swim && sprint == null) {
            sprint = new SwimSprint(seed ^ ticks);
            launch = ticks;
            coast = lastCoast = 0;
        }
        // 滑行中再次冲刺，前蹄从当前收势接回原来的节拍。
        if (sprint != null) {
            coast = swim ? Math.max(0, coast - 2) : coast + 1;
            if (lastCoast >= 21) sprint = null;
        }
        var prev = now == null ? new State(body, pitch, 0, 0, 0, 0, 0, 0, 0, 0) : now;
        float delta = (float) Math.IEEEremainder(heading - prev.yaw, 360);
        float yaw = prev.yaw + MathHelper.clamp(delta * (swim ? .72f : .43f), -24f, 24f);
        float turn = Math.abs(delta) < .65f ? 0 : MathHelper.clamp(-delta / 14, -1f, 1f);
        if (depth > 1.65f) dive = Math.max(dive, smooth((depth - 1.65) / .95));
        if (pressing) {
            if (swim || depth > 1.03f || !holding && dy < 0 && depth > .65f) {
                pressing = false;
                settle = ticks;
            }
        } else if (!swim && depth < .65f && (dy > .005f || holding)) {
            pressing = true;
            highStart = ticks;
            power = dive;
            dive = 0;
        }
        if (depth < 1.44f && dy <= 0 && !pressing) dive *= .81f;
        float high = MathHelper.clamp(prev.high + (pressing ? .178f : -.112f), 0f, 1f);
        float deep = smooth((depth - 1.62) / .58);
        float rise = deep * smooth((dy + .015) / .102);
        float near = 1 - smooth((depth - .64) / 1.16);
        float fast = sprint == null ? 0 : weight(ticks + 1 - launch, coast, 0);
        // 浅层锁水线，潜深后贴回实体。快游时玩家的碰撞箱会变矮。
        float anchor = Math.min(depth, 1.63f) - WATERLINE;
        float lowLift = anchor * (1 - deep) - rise * .27f;
        float fastLift = Math.min(depth - WATERLINE - 5.73f / 16, -.55f);
        float target = mix(lowLift, fastLift, fast);
        float support = Math.max(0, .24f - clearance - target);
        // 蹄下的台阶消失时，已在踩水的身体也要缓慢回到水线。
        bottomSupport = Math.max(fast == 0 && deep == 0 ? support : 0, bottomSupport - .045f);
        float lift = target + Math.max(support, bottomSupport);
        before = prev;
        now = new State(yaw, pitch, approach(prev.forward, forward, .294f),
                approach(prev.left, left, .35f), approach(prev.turn, turn, .375f), high,
                lift, near, deep, rise);
        tread.tick(forward, left, turn, high, breath.urgency());
    }

    private static float approach(float a, float b, float f) {
        return Math.abs(a - b) < .002f ? b : mix(a, b, f);
    }

    private static float mix(float a, float b, float f) { return a + (b - a) * f; }

    private static float weight(double elapsed, double coast, double delay) {
        return smooth((elapsed - coast - delay) / 8.4) * (1 - smooth((coast - 6.6 - delay) / 10.2));
    }

    public float yaw(float f) { return mix(before.yaw, now.yaw, f); }

    public Frame frame(float partial) {
        // 方向状态取时间小数部分插值，末帧保留在当前刻内。
        float f = MathHelper.clamp(partial, 0f, .999999f);
        double t = ticks + (double) f;
        float high = mix(before.high, now.high, f);
        float drifting = mix(lastCoast, coast, f);
        float fast = sprint == null ? 0 : weight(t - launch, drifting, 0);
        double a = t - highStart, b = t - settle;
        float crest = power * (bump((a + .36) / 14.6) - .16f * bump((a - 14.24) / 9.6));
        float wave = (1 - smooth(high)) * (bump(b / 10.8) - .48f * bump((b - 10.8) / 10.4));
        boolean blink = breath.blink(f) || power > .45f && a > 2.2 && a < 7.2 || b > 3.2 && b < 5.5
                || breath.urgency() < .85f && (t + 26) % 96 < 2.4;
        float follow = breath.follow(f) * (1 - .78f * Math.max(0, crest));
        return new Frame(this, t, sprint, t - launch, drifting,
                mix(before.pitch, now.pitch, f), mix(before.forward, now.forward, f),
                mix(before.left, now.left, f), mix(before.turn, now.turn, f), high,
                mix(before.lift, now.lift, f) * 16, mix(before.near, now.near, f),
                mix(before.deep, now.deep, f), mix(before.rise, now.rise, f),
                wave, crest, fast, follow, blink);
    }

    public record Frame(SwimMotion motion, double age, SwimSprint sprint, double sinceLaunch, double released,
                        float pitch, float forward, float left, float turn, float high, float lift, float near,
                        float deep, float rise, float wave, float crest, float fast, float follow, boolean blink) {
        boolean entering() { return motion.wading && age < WADE_TICKS; }

        float entryHeight(float start, float target) {
            // 按世界高度缓降，抵消按住跳跃时实体自身的上下起伏。
            float moved = motion.entryTravel - motion.entryStep * (1 - (float) (age % 1));
            return mix(start - 16 * moved, target, smooth(age / WADE_TICKS));
        }

        float blend(String bone) {
            double delay = switch (bone) {
                case "Head", "Neck", "leye", "reye" -> -.96;
                case "FrontMane", "BackMane" -> 2;
                case "Tail" -> 4.2;
                default -> bone.contains("Hind") ? 2.14 : bone.contains("ForeLeg") || bone.contains("Front") ? -1.3 : 0;
            };
            return weight(sinceLaunch, released, delay);
        }
    }
}
