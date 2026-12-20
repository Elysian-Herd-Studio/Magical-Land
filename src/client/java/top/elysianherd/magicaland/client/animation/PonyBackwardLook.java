package top.elysianherd.magicaland.client.animation;

/** 后退步态不变，头颈与眼神另按同一时间线过渡。 */
public final class PonyBackwardLook {
    public static final double DELAY_TICKS = 20, TURN_TICKS = 7.6;
    private static final double HOLD = 2.2, RETURN = 7.3, RESTART = 5.5;
    public enum Phase { NORMAL, WAITING, TURNING, HOLDING, RETURNING }
    public record Frame(Phase phase, float amount, float elapsed) {
        public boolean active() { return phase != Phase.NORMAL; }
        public boolean lookingBack() { return phase == Phase.TURNING || phase == Phase.HOLDING; }
    }
    private static final Frame NORMAL = new Frame(Phase.NORMAL, 0, 0);
    private boolean backward;
    private double changedAt = Double.NaN;
    private float initial;

    public void update(boolean backward, double ticks) {
        if (!Double.isFinite(ticks)) { reset(); return; }
        if (ticks < changedAt) reset();
        if (this.backward == backward) return;
        initial = sample(ticks).amount();
        this.backward = backward;
        changedAt = ticks;
    }

    public Frame sample(double ticks) {
        if (!Double.isFinite(ticks) || !Double.isFinite(changedAt)) return NORMAL;
        float elapsed = (float) Math.max(0, ticks - changedAt);
        if (!backward) {
            if (elapsed >= HOLD + RETURN) return NORMAL;
            float amount = initial * (1 - smooth((elapsed - HOLD) / RETURN));
            return new Frame(Phase.RETURNING, amount, elapsed);
        }
        if (elapsed < DELAY_TICKS)
            return new Frame(Phase.WAITING, initial * (1 - smooth(elapsed / RESTART)), elapsed);
        if (elapsed < DELAY_TICKS + TURN_TICKS)
            return new Frame(Phase.TURNING, smooth((elapsed - DELAY_TICKS) / TURN_TICKS), elapsed);
        return new Frame(Phase.HOLDING, 1, elapsed);
    }

    public String expressionAction(String mainAction, double ticks) {
        return "backward_walk".equals(mainAction) && !sample(ticks).lookingBack() ? "walk" : mainAction;
    }

    public void reset() {
        backward = false;
        initial = 0;
        changedAt = Double.NaN;
    }

    private static float smooth(double amount) {
        double t = Math.max(0, Math.min(1, amount));
        return (float) (t * t * (3 - 2 * t));
    }
}
