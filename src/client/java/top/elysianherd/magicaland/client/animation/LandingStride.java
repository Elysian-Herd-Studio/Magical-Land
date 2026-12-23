package top.elysianherd.magicaland.client.animation;

import top.elysianherd.magicaland.animation.AirAction;
import top.elysianherd.magicaland.client.sound.PonyHoofCadence;

/** 接地前从第一拍倒推步态，落地后按同一时钟交给行走和蹄声。 */
public final class LandingStride {
    private String gait;
    private double time, offset, speed, length, contact;
    private float strength, before;
    private boolean sneakJump;
    private int duration, resumed;
    private String previous;
    private double previousPhase, previousSpeed, previousLength;
    private int turnAge, turnTicks;

    boolean update(double at, AirAction action, String next, double step, double distance) {
        if (!Double.isFinite(at)) {
            if (action != null || gait == null || !gait.equals(next) || time < 0
                    || time + 1 < duration || strength < .99f || ++resumed > 3) return false;
            offset = phase(1);
            speed = step;
            return true;
        }
        if (at < -3 || resumed > 0 || at < 0 && gait != null && time >= 0) return false;
        boolean moving = distance > .005 && (PonyDirectionalGait.moving(next) || PonyGroundGait.referenceSpeed(next) > 0);
        if (!moving && (gait == null || strength == 0)) return false;
        if (at >= 0) duration = PonyLandingAnimation.recovery(action, true);
        if (action != null) sneakJump = action.sneakJump() || action.sneakLand();
        if (previous != null && ++turnAge >= turnTicks) previous = null;
        if (moving && !next.equals(gait)) {
            var profile = PonyHoofCadence.profile(next);
            if (profile == null) return false;
            if (gait != null) {
                previous = gait;
                previousPhase = phase(1);
                previousSpeed = speed;
                previousLength = length;
                turnAge = 0;
                turnTicks = at < 0 ? 3 : Math.max(1, Math.min(3, duration - (int) at));
            }
            contact = profile.contacts().get("run".equals(next) ? 2 : 0).seconds() * 20;
            length = profile.lengthTicks();
            offset = gait == null || at <= 0 ? contact + Math.min(0, at) * step
                    : PonyHoofCadence.matchPhase(gait, previousPhase, next);
            speed = step;
            gait = next;
        } else if (at <= 0) {
            offset = contact + at * speed;
        } else offset = phase(1);
        if (moving && at >= 0) speed = step;
        time = at;
        before = strength;
        float target = moving ? 1 : 0;
        strength = before + Math.max(-.4f, Math.min(.5f, target - before));
        return true;
    }

    public String gait() { return gait; }
    String previous() { return previous; }
    double previousPhase(float partial) {
        return (previousPhase + previousSpeed * (turnAge + partial)) % previousLength;
    }
    float turnWeight(float partial) { return PonyDirectionalGait.smooth((turnAge + partial) / turnTicks); }

    public boolean resuming() { return resumed > 0; }
    public boolean stepping() { return time >= 0 && strength > 0; }
    float movement(float partial) { return before + (strength - before) * partial; }
    public double speed() { return speed; }
    public double phase(float partial) {
        double phase = offset + speed * partial;
        return phase - Math.floor(phase / length) * length;
    }

    float weight(float partial, boolean legs) {
        float t = (float) time + partial;
        float amount = sneakJump ? 0 : legs ? .56f : .12f;
        float blend = t <= 0 ? amount * PonyDirectionalGait.smooth((t + 3) / 3)
                : amount + (1 - amount) * PonyDirectionalGait.smooth(t * (legs ? 1.24f : 1) / duration);
        return blend * movement(partial);
    }
}
