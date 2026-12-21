package top.elysianherd.magicaland.client.render;

import static top.elysianherd.magicaland.client.render.PonyCarryMotion.smooth;

/** 以咬住物品为零点，负值为举蹄，正值为松蹄前伸。 */
final class PonySprintCarry {
    private static final float CLAMP = -.42f, EXTENDED = .397f;
    private static final int DELAY = 3, INTERRUPT_TICKS = 6;

    record Pose(float phase, float dash, float weight) {
        static final Pose NONE = new Pose(CLAMP, 0, 0);

        float lift() {
            float t = Math.max(0, Math.min(1, (phase - CLAMP) / .405f));
            float edge = 2 * t - 1;
            return t + (.95f * edge * edge + .05f) * (smooth(t, 0, 1) - t);
        }

        float release() { return smooth(phase, .012f, .164f) * weight; }
        float extend() { return smooth(phase, .077f, .39f) * weight; }
        float bite() { return smooth(phase, -.134f, -.008f) * weight; }
        float turn() { return smooth(phase, .105f, .33f) * weight; }
        float nod() { return smooth(phase, -.30f, -.04f) * (1 - smooth(phase, .08f, .28f)) * weight; }
    }

    private Object item;
    private int previous = Integer.MIN_VALUE, changed;
    private boolean fast, interrupt;
    private float start, body, weight;

    void observe(int tick, Object held, boolean sprinting, boolean busy) {
        if (item != held || tick < previous || (long) tick - previous > 2) {
            item = held;
            fast = false;
            interrupt = false;
            start = CLAMP;
            body = weight = 0;
            changed = tick;
        }
        previous = tick;
        if (held == null) return;
        if (interrupt == busy && (busy || fast == sprinting)) return;
        Pose now = sample(tick, held);
        start = now.phase;
        weight = now.weight;
        body = bodyAt(tick);
        changed = tick;
        fast = sprinting && !busy;
        interrupt = busy;
    }

    private float bodyAt(double tick) {
        float t = (float) Math.max(0, tick - changed) / DELAY;
        return Math.max(0, Math.min(1, body + (fast ? t : -t)));
    }

    Pose sample(double tick, Object held) {
        if (held == null || held != item || tick < previous) return Pose.NONE;
        float age = (float) (tick - changed);
        float dash = smooth(bodyAt(tick), 0, 1);
        if (interrupt) {
            if (age >= INTERRUPT_TICKS || weight == 0) return Pose.NONE;
            float fade = 1 - smooth(age, 0, INTERRUPT_TICKS);
            return new Pose(start > 0 ? start * fade : start, dash, weight * fade);
        }
        float t = Math.max(0, age - DELAY) / 20;
        float phase = fast ? Math.min(EXTENDED, start + 1.27f * t) : Math.max(CLAMP, start - 1.12f * t);
        return phase <= CLAMP && dash == 0 ? Pose.NONE : new Pose(phase, dash, 1);
    }
}
