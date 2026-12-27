package top.elysianherd.magicaland.client.animation;

import top.elysianherd.magicaland.animation.AirAction;
import static top.elysianherd.magicaland.animation.AirAction.*;

/** 一个玩家只有一条起跳到落地的时间线。时间单位为游戏刻。 */
public final class PonyJumpAnimation {
    public record Frame(AirAction action, double time, double blend) {}
    record Step(int tick, boolean ground, double y, double dy, double velocity, double gap,
                boolean sprint, boolean moving, boolean sneaking, boolean held, int hurt, AirAction remote) {}

    private int tick = Integer.MIN_VALUE, start, airStart, left, lastHurt;
    private boolean airborne, jumped, sprint, linked, expectChain, landingHit, pushOff, flew;
    private double peak, blend, airTime, nextAirTime;
    private double launchY, previousY, heightY, landingScale;
    private int blendStart;
    private AirAction action, approach, impact;
    private int resume = Integer.MIN_VALUE;

    void flying(int age) {
        tick = age;
        action = approach = impact = null;
        airborne = pushOff = landingHit = false;
        resume = Integer.MIN_VALUE;
        flew = true;
    }

    void update(Step s) {
        if (tick == s.tick) return;
        if (s.tick != tick + 1 || Math.abs(s.dy) >= 8) {
            action = null;
            airborne = pushOff = landingHit = flew = false;
            resume = Integer.MIN_VALUE;
        }
        tick = s.tick;
        approach = impact = null;
        if (!s.ground || !s.sprint || s.sneaking || (long) tick - resume > 3) resume = Integer.MIN_VALUE;
        if (landingHit && s.hurt > lastHurt && tick - start > 2) landingHit = false;
        if (!s.ground) {
            boolean launch = s.dy > .05 || s.velocity > .1 && s.dy >= 0;
            if (!airborne || s.dy > .24 && tick - airStart >= 8 && s.y - s.dy < peak - .01) {
                linked = pushOff || action == CHAIN;
                jumped = launch;
                sprint = jumped && s.sprint;
                landingHit = expectChain = false;
                airStart = tick;
                pushOff = false;
                launchY = s.y - s.dy;
                peak = Math.max(s.y, s.y - s.dy);
                airborne = true;
            }
            peak = Math.max(peak, s.y);
            int age = tick - airStart;
            airTime = age == 0 ? 0 : airPhase(1);
            double depth = peak - s.y;
            double height = depth + s.gap;
            landingScale = s.velocity >= 0 ? 1 : Math.max(0, 1 - Math.abs(s.y - s.gap - launchY));
            boolean nearGround = s.velocity < 0 && s.gap < PonyLandingAnimation.probeDepth(s.velocity);
            left = nearGround ? 1 + PonyLandingAnimation.remaining(s.gap, s.velocity) : 25;
            if (jumped && s.velocity < 0 && (depth >= 3 || age >= 9 && height >= 3 || age >= 12 && left > 3))
                jumped = false;
            AirAction next;
            if (jumped && age <= 2 && s.remote != null && s.remote.sneakJump()) {
                next = s.remote;
                sprint = false;
            } else if (jumped && age == 0 && s.sneaking) {
                next = s.moving ? SNEAK_STEP_JUMP : SNEAK_JUMP;
                sprint = false;
            } else if (jumped && age > 0 && action != null && action.sneakJump()) {
                next = action;
            } else if (jumped) {
                if (s.remote == LEAP || s.remote == CHAIN) sprint = true;
                if (age >= 7 && age <= 9) expectChain = s.held && left <= 6;
                boolean chain = age < 6 ? linked : expectChain;
                if (s.remote == CHAIN || s.remote == LEAP) chain = s.remote == CHAIN;
                next = !sprint ? JUMP : chain ? CHAIN : LEAP;
            } else {
                next = PonyLandingAnimation.drop(height);
            }
            if (next.drop() && (next != action || age == 0)) {
                // 从跳跃或另一档下坠衔接，跳过来不及播放的开头。
                airTime = Math.max(Math.min(age, 2), next.ticks - left);
            }
            if (left <= 3) airTime = Math.max(airTime, next.ticks - left);
            if (jumped && s.velocity > 0 && age >= 6) {
                // 跳跃提升延长上升时间，保留蜷腿到最高点的余量。
                nextAirTime = airTime + (9 - airTime) / (1 + s.velocity / .08);
            } else {
                nextAirTime = jumped && height >= 3 ? airTime + 1 : PonyLandingAnimation.advance(next, airTime, left);
            }
            if (next != action || age == 0) {
                boolean samePose = (action == LEAP && next == CHAIN || action == CHAIN && next == LEAP)
                        && age >= 5 && age <= 8 || linked && age == 0 && next == CHAIN;
                switchTo(next, airStart, samePose ? 0 : next.drop() && action != null ? 2 : 1.45);
            }
        } else if (airborne || flew) {
            AirAction hit = airborne ? PonyLandingAnimation.contact(peak - s.y, jumped, sprint) : null;
            // 创造飞行接地时原版已清除飞行标记，原地收腿仍保留轻落地。
            if (hit == null && flew && !s.moving && !s.sneaking) hit = LIGHT;
            flew = false;
            airborne = false;
            if (hit == JUMP_LAND && action != null && action.sneakJump())
                hit = action == SNEAK_STEP_JUMP ? SNEAK_STEP_LAND : SNEAK_LAND;
            // 接地这刻画面仍从上一位置向地面插值。
            if (hit != null) approach = action;
            pushOff = hit == RUN_LAND && action == CHAIN && (s.held || s.remote == CHAIN);
            boolean match = action == LEAP && hit == RUN_LAND || action == JUMP && hit == JUMP_LAND
                    || hit != null && hit.sneakLand()
                    || action != null && action.drop() && (hit == LIGHT || hit == FIRM || hit == HEAVY);
            landingHit = hit == HEAVY || hit == FIRM;
            switchTo(hit, approach == null ? tick : tick + 1, match ? 0 : 1);
        } else if (action != null) {
            if (pushOff) {
                pushOff = false;
                blend = 1;
                blendStart = tick;
            }
            if (tick - start >= PonyLandingAnimation.recovery(action, s.moving)) {
                if (action == RUN_LAND && s.sprint && !s.sneaking) resume = tick;
                action = null;
            }
        }
        if (s.ground && s.sneaking && action != null && !action.sneakLand()) {
            // 蹲伏立即接管普通落地，触地当刻仍按原落地力度播放蹄声。
            if (approach != null) impact = action;
            action = approach = null;
            pushOff = false;
        }
        lastHurt = s.hurt;
        previousY = s.y - s.dy - launchY;
        heightY = s.y - launchY;
    }

    double jumpOffset(float partial) {
        return jumpOffset(partial, 0);
    }

    double jumpOffset(float partial, double guard) {
        if (action == null) return 0;
        boolean sneak = action.sneakJump() || approach != null && approach.sneakJump();
        if (!sneak && guard <= 0) return 0;
        var frame = frame(partial);
        if (frame == null || frame.action().grounded() || frame.action().drop()) return 0;
        double height = previousY + (heightY - previousY) * partial;
        double time = frame.time();
        double offset = sneak ? SneakJumpMotion.offset(time) : 0;
        if (guard > 0) {
            double target = guardHeight(time / 20) / 16 - SneakJumpMotion.vanillaHeight(time);
            offset += guard * (target - offset);
        }
        if (blendStart > airStart && approach == null) offset *= frame.blend();
        // 低顶、台阶以及远端位置插值可能缩短实际跳高。
        if (offset < 0) return Math.max(offset, -Math.max(0, height));
        return offset * landingScale * Math.max(0, Math.min(1, (peak - launchY) / 1.25));
    }

    /** 举盾跳的模型高度，按秒采样，单位为模型像素。 */
    public static double guardHeight(double seconds) {
        boolean rising = seconds < .318;
        double elapsed = rising ? seconds - .082 : .578 - seconds;
        double edge = rising ? .033 : .022;
        if (elapsed <= -edge) return 0;
        if (elapsed < edge) elapsed = (elapsed + edge) * (elapsed + edge) / (4 * edge);
        double fall = 1 - elapsed / (rising ? .236 : .26);
        return 20 * (1 - fall * fall);
    }

    private void switchTo(AirAction next, int since, double ease) {
        action = next;
        start = since;
        blend = ease;
        blendStart = Math.max(tick, since);
    }

    boolean finished() { return !airborne && action == null && impact == null && !fallHurt() && resume == Integer.MIN_VALUE; }
    boolean fallHurt() { return landingHit && lastHurt > 0; }
    AirAction contact() { return action; }
    AirAction soundAction() { return impact != null ? impact : frame(0) == null ? null : action; }
    boolean touchingDown() { return approach != null || impact != null; }
    double landingTime() {
        if (action == null || action == LEAP || action == CHAIN || action == RUN_LAND) return Double.NaN;
        return airborne ? -left : tick - start;
    }
    double runPhase(double rate) { return resume == Integer.MIN_VALUE ? Double.NaN : (2.5 + (tick - resume) * rate) % 7.5; }

    private double airPhase(double partial) {
        double time = airTime + (nextAirTime - airTime) * partial;
        if (action == HIGH && left > 3 && airTime <= action.ticks - 3)
            return PonyLandingAnimation.kickPhase(time);
        return time;
    }

    Frame frame(float partial) {
        if (action == null || lastHurt > 0 && !landingHit) return null;
        if (approach != null) return new Frame(approach, Math.min(approach.ticks - .001, approach.ticks - 1 + partial), 1);
        double time = airborne ? airPhase(partial) : tick - start + partial;
        double w = blend > 0 ? Math.max(0, Math.min(1, (tick - blendStart + partial) / blend)) : 1;
        return new Frame(action, Math.max(0, Math.min(action.ticks - .001, time)), w * w * (3 - 2 * w));
    }
}
