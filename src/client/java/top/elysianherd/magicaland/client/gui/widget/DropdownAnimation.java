package top.elysianherd.magicaland.client.gui.widget;

public final class DropdownAnimation {
    private static final long DURATION_NANOS = 180_000_000L;
    private boolean open;
    private long started;
    private float start;

    public boolean isOpen() { return open; }

    public void reset() {
        open = false;
        start = 0;
    }

    public void setOpen(boolean open) {
        if (this.open == open) return;
        long now = System.nanoTime();
        start = position(now);
        started = now;
        this.open = open;
    }

    private float position(long now) {
        float elapsed = Math.max(0L, now - started) / (float) DURATION_NANOS;
        return open ? Math.min(1, start + elapsed) : Math.max(0, start - elapsed);
    }

    public float progress() {
        float t = position(System.nanoTime());
        return t * t * (3 - 2 * t);
    }
}
