package top.elysianherd.magicaland.client.animation;

import top.elysianherd.magicaland.animation.AirAction;
import static top.elysianherd.magicaland.animation.AirAction.*;

/** 一个玩家只有一条起跳到落地的时间线。时间单位为游戏刻。 */
public final class PonyJumpAnimation {
    public record Frame(AirAction action, double time, double blend) {}
    record Step(int tick, boolean ground, double y, double dy, double velocity, double gap,
                boolean sprint, boolean moving, boolean held, int hurt, AirAction remote) {}

    private int tick = Integer.MIN_VALUE, start, airStart, left, lastHurt;
    private boolean airborne, jumped, sprint, linked, expectChain, landingHit, pushOff;
    private double peak, blend;
    private int blendStart;
    private AirAction action, approach;
    private int resume = Integer.MIN_VALUE;

    void update(Step s) {
        if (tick == s.tick) return;
        if (s.tick != tick + 1 || Math.abs(s.dy) >= 8) {
            action = null;
            airborne = pushOff = landingHit = false;
            resume = Integer.MIN_VALUE;
        }
        tick = s.tick;
        approach = null;
        if (!s.ground || !s.sprint || (long) tick - resume > 3) resume = Integer.MIN_VALUE;
        if (landingHit && s.hurt > lastHurt && tick - start > 2) landingHit = false;
        if (!s.ground) {
            boolean launch = s.dy > .05 || s.velocity > .1 && s.dy >= 0;
            if (!airborne || launch && s.dy > .24 && tick - airStart >= 8) {
                linked = pushOff || action == CHAIN;
                jumped = launch;
                sprint = jumped && s.sprint;
                landingHit = expectChain = false;
                airStart = tick;
                pushOff = false;
                peak = Math.max(s.y, s.y - s.dy);
                airborne = true;
            }
            peak = Math.max(peak, s.y);
            double depth = peak - s.y;
            left = s.velocity >= 0 ? 25 : 1 + PonyLandingAnimation.remaining(s.gap, s.velocity);
            int age = tick - airStart;
            if (jumped && (depth > 1.55 || age >= 9 && s.velocity < 0 && left <= 6 && depth + s.gap >= 1.8
                    || age >= 12 && s.velocity < 0 && left > 3)) {
                jumped = false;
                airStart = tick - 4;
            }
            AirAction next;
            if (jumped) {
                if (s.remote == LEAP || s.remote == CHAIN) sprint = true;
                if (age >= 7 && age <= 9) expectChain = s.held && left <= 6;
                boolean chain = age < 6 ? linked : expectChain;
                if (s.remote == CHAIN || s.remote == LEAP) chain = s.remote == CHAIN;
                next = !sprint ? JUMP : chain ? CHAIN : LEAP;
            } else {
                next = PonyLandingAnimation.drop(depth + s.gap);
            }
            if (next != action || age == 0) {
                boolean samePose = (action == LEAP && next == CHAIN || action == CHAIN && next == LEAP)
                        && age >= 5 && age <= 8 || linked && age == 0 && next == CHAIN;
                switchTo(next, airStart, samePose ? 0 : next.drop() && action != null ? 2 : 1.45);
            }
        } else if (airborne) {
            airborne = false;
            AirAction hit = PonyLandingAnimation.contact(peak - s.y, jumped, sprint);
            // 接地这刻画面仍从上一位置向地面插值。
            if (hit != null) approach = action;
            pushOff = hit == RUN_LAND && action == CHAIN && (s.held || s.remote == CHAIN);
            boolean match = action == LEAP && hit == RUN_LAND || action == JUMP && hit == JUMP_LAND
                    || action == LOW && hit == LIGHT || action == MEDIUM && hit == FIRM || action == HIGH && hit == HEAVY;
            landingHit = hit == HEAVY || hit == FIRM;
            switchTo(hit, tick + 1, match ? 0 : 1);
        } else if (action != null) {
            if (pushOff) {
                pushOff = false;
                blend = 1;
                blendStart = tick;
            }
            if (tick - start >= PonyLandingAnimation.recovery(action, s.moving)) {
                if (action == RUN_LAND && s.sprint) resume = tick;
                action = null;
            }
        }
        lastHurt = s.hurt;
    }

    private void switchTo(AirAction next, int since, double ease) {
        action = next;
        start = since;
        blend = ease;
        blendStart = Math.max(tick, since);
    }

    boolean finished() { return !airborne && action == null && !fallHurt() && resume == Integer.MIN_VALUE; }
    boolean fallHurt() { return landingHit && lastHurt > 0; }
    AirAction contact() { return action; }
    boolean touchingDown() { return approach != null; }
    double runPhase(double rate) { return resume == Integer.MIN_VALUE ? Double.NaN : (2.5 + (tick - resume) * rate) % 7.5; }

    Frame frame(float partial) {
        if (action == null || lastHurt > 0 && !landingHit) return null;
        if (approach != null) return new Frame(approach, Math.min(approach.ticks - .001, approach.ticks - 1 + partial), 1);
        double age = tick - start;
        double time = age + partial;
        if (action.drop()) time = PonyLandingAnimation.sample(action, age, left, partial);
        else if (!action.grounded() && left <= 4) {
            double weight = Math.clamp((5 - left + partial) / 3, 0, 1);
            time += (12 - left - age) * weight;
        }
        double w = blend > 0 ? Math.clamp((tick - blendStart + partial) / blend, 0, 1) : 1;
        return new Frame(action, Math.clamp(time, 0, action.ticks - .001), w * w * (3 - 2 * w));
    }
}
