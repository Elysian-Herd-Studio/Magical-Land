package top.elysianherd.magicaland.client.animation;

/** 后退步态不变，头颈与眼神另按同一时间线过渡。 */
public final class PonyBackwardLook {
    public static final double DELAY_TICKS = 20, TURN_TICKS = 7.6;
    private static final double HOLD = 2.2, RETURN = 7.3, RESTART = 5.5;
    public enum Phase { NORMAL, WAITING, TURNING, HOLDING, RETURNING }
    public record Frame(Phase phase, float amount, float elapsed, float perk, float maneSwing) {
        public Frame(Phase phase, float amount, float elapsed) {
            this(phase, amount, elapsed, 0, 0);
        }

        public boolean active() { return phase != Phase.NORMAL; }
        public boolean lookingBack() { return phase == Phase.TURNING || phase == Phase.HOLDING; }
    }
    private static final Frame NORMAL = new Frame(Phase.NORMAL, 0, 0);
    private boolean backward;
    private double changedAt = Double.NaN;
    private float initial, initialPerk, initialSwing;

    public void update(boolean backward, double ticks) {
        if (!Double.isFinite(ticks)) { reset(); return; }
        if (ticks < changedAt) reset();
        if (this.backward == backward) return;
        var frame = sample(ticks);
        initial = frame.amount();
        initialPerk = frame.perk();
        initialSwing = frame.maneSwing();
        this.backward = backward;
        changedAt = ticks;
    }

    public Frame sample(double ticks) {
        if (!Double.isFinite(ticks) || !Double.isFinite(changedAt)) return NORMAL;
        float elapsed = (float) Math.max(0, ticks - changedAt);
        float fade = 1 - smooth(elapsed / RESTART);
        if (!backward) {
            if (elapsed >= HOLD + RETURN) return NORMAL;
            float progress = smooth((elapsed - HOLD) / RETURN);
            return new Frame(Phase.RETURNING, initial * (1 - progress), elapsed, initialPerk * fade,
                    initialSwing * fade - initial * swing(progress));
        }
        // 回望前先动耳朵，鬃毛在转头最快时摆动。
        float perk = smooth((elapsed - 15.2) / 3.2) * (1 - smooth((elapsed - 21.6) / 8.4));
        if (elapsed < DELAY_TICKS)
            return new Frame(Phase.WAITING, initial * fade, elapsed, initialPerk * fade + perk, initialSwing * fade);
        float amount = smooth((elapsed - DELAY_TICKS) / TURN_TICKS);
        return new Frame(amount < 1 ? Phase.TURNING : Phase.HOLDING, amount, elapsed, perk, swing(amount));
    }

    private static float swing(float amount) {
        if (amount <= 0 || amount >= 1) return 0;
        double wave = Math.sin(Math.PI * amount);
        return (float) (Math.toRadians(3.25) * wave * wave);
    }

    public String expressionAction(String mainAction, double ticks) {
        return "backward_walk".equals(mainAction) && !sample(ticks).lookingBack() ? "walk" : mainAction;
    }

    public void reset() {
        backward = false;
        initial = initialPerk = initialSwing = 0;
        changedAt = Double.NaN;
    }

    private static float smooth(double amount) {
        double t = Math.max(0, Math.min(1, amount));
        return (float) (t * t * (3 - 2 * t));
    }
}
