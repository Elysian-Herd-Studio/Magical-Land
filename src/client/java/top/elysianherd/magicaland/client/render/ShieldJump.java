package top.elysianherd.magicaland.client.render;

import top.elysianherd.magicaland.animation.AirAction;
import top.elysianherd.magicaland.client.animation.PonyJumpAnimation;

import static java.lang.Math.*;
import static top.elysianherd.magicaland.client.render.ShieldStride.ramp;

record ShieldJump(double seconds, double impact, ShieldStride.Step launch) {
    static final ShieldJump STILL = new ShieldJump(-1, 0, null);
    static final double CONTACT = .6;

    static ShieldJump sample(PonyJumpAnimation.Frame frame, ShieldStride.Step launch) {
        if (frame == null || frame.action().drop()) return STILL;
        var action = frame.action();
        if (action.grounded()) return landing(action, frame.time());
        return new ShieldJump(min(CONTACT, frame.time() / 20), 1, launch);
    }

    static ShieldJump landing(AirAction action, double ticks) {
        if (ticks < 0 || ticks >= 9.46) return STILL;
        double weight = action == AirAction.HEAVY ? 1.32 : action == AirAction.FIRM ? 1.18
                : action == AirAction.LIGHT ? .72 : 1;
        return new ShieldJump(CONTACT + ticks / 20, weight, null);
    }

    double window(double a, double b, double c, double d) {
        return ramp(seconds, a, b) * (1 - ramp(seconds, c, d));
    }

    double plant() { return window(0, .048, .048, .106); }
    double kick() { return window(.042, .113, .113, .234); }
    double swing() { return window(.116, .29, .356, .544); }
    double pressure() { return impact * window(.574, .673, .676, .827); }
    double altitude() { return PonyJumpAnimation.guardHeight(seconds); }
}
