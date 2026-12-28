package top.elysianherd.magicaland.client.emote;

import top.elysianherd.magicaland.emote.EmoteDefinitions;

public final class EmotePlayback {
    private String expression = "auto";
    private String action = "";
    private long startedAt;
    private long generation;
    private boolean releaseRequested;
    private EmoteMotion motion;
    private long stoppedAt = Long.MIN_VALUE;
    private float finalYaw = Float.NaN;

    float viewWeight(long tick, float partial) {
        if (!action.isEmpty()) return 0;
        if (stoppedAt == Long.MIN_VALUE || tick < stoppedAt) return 1;
        return EmoteMotion.smooth((tick - stoppedAt + (double) partial) / 6);
    }

    float takeFinalYaw() {
        float yaw = finalYaw;
        finalYaw = Float.NaN;
        return yaw;
    }

    private void finish(long tick) {
        stoppedAt = tick;
        finalYaw = motion == null ? Float.NaN : motion.facing();
    }

    EmoteMotion motion() { return motion; }

    void requestRelease() {
        if (EmoteDefinitions.sustained(action)) releaseRequested = true;
    }

    boolean releaseIfReady(long tick) {
        if (!releaseRequested) return false;
        long elapsed = tick - startedAt;
        if ("curious".equals(action)) return update(expression, "curious_out", tick);
        if ("six_seven".equals(action)) return update(expression, "six_seven_out", tick);
        if (elapsed < 6 || elapsed >= 44 && elapsed < 62) return false;
        return update(expression, elapsed < 44 ? "surprise_quick" : "surprise_out", tick);
    }

    public String expression() { return expression; }
    public String action() { return action; }
    public long generation() { return generation; }
    public double elapsed(long tick, float partialTick) {
        if (action.isEmpty()) return 0;
        double fraction = Float.isFinite(partialTick) ? Math.max(0, Math.min(1, partialTick)) : 0;
        return Math.max(0, (double) tick - startedAt + fraction);
    }

    public boolean update(String expression, String action, long tick) {
        return update(expression, action, tick, 0);
    }

    public boolean update(String expression, String action, long tick, int elapsedTicks) {
        if (!EmoteDefinitions.isExpression(expression) || !EmoteDefinitions.isAction(action)
                || elapsedTicks < 0 || elapsedTicks > 163) return false;
        if (action.isEmpty() && !this.action.isEmpty()) finish(tick);
        else if (motion != null && !EmoteDefinitions.recovering(action)) finalYaw = motion.facing();
        releaseRequested = false;
        if (EmoteDefinitions.recovering(action)) {
            if (motion != null && EmoteDefinitions.sustained(this.action) && action.startsWith(this.action + "_"))
                motion.release(this.action, elapsed(tick, 0));
            else motion = new EmoteMotion();
        } else motion = EmoteDefinitions.sustained(action) ? new EmoteMotion() : null;
        this.expression = action.isEmpty() && elapsedTicks >= EmoteDefinitions.EXPRESSION_TICKS ? "auto" : expression;
        this.action = action;
        startedAt = tick - elapsedTicks;
        generation++;
        return true;
    }

    public boolean advance(long tick, boolean allowed) {
        if (action.isEmpty()) {
            if ("auto".equals(expression) || tick - startedAt < EmoteDefinitions.EXPRESSION_TICKS) return false;
            return update("auto", "", tick);
        }
        if (allowed && tick >= startedAt && (EmoteDefinitions.looping(action)
                || tick - startedAt < EmoteDefinitions.durationTicks(action))) return false;
        return stop(tick);
    }

    public boolean stop() { return stop(Long.MIN_VALUE); }

    boolean stop(long tick) {
        if (action.isEmpty()) return false;
        finish(tick);
        motion = null;
        releaseRequested = false;
        action = "";
        generation++;
        return true;
    }
}
