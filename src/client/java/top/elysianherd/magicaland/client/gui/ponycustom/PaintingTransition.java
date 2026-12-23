package top.elysianherd.magicaland.client.gui.ponycustom;

import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.client.gui.ponycustom.PreviewCamera.Pose;

public record PaintingTransition(Rect model, boolean outgoing, int offsetX, float progress) {
    private static final long EXIT_NANOS = 140_000_000L;
    private static final long ENTER_NANOS = 180_000_000L;
    private static final long DURATION = EXIT_NANOS + ENTER_NANOS;

    public static PaintingTransition at(long elapsed, int width, Rect from, Rect to, int panelLeft) {
        return at(elapsed, from, to, width - panelLeft, -to.x(), EXIT_NANOS);
    }

    public static PaintingTransition returningAt(long elapsed, int width, Rect from, Rect to, int panelLeft) {
        return at(elapsed, from, to, -from.x(), width - panelLeft, ENTER_NANOS);
    }

    private static PaintingTransition at(long elapsed, Rect from, Rect to, int outgoingOffset, int incomingOffset,
            long exitNanos) {
        elapsed = Math.max(0, Math.min(DURATION, elapsed));
        float t = elapsed / (float) DURATION;
        float progress = t * t * (3 - 2 * t);
        Rect model = new Rect(mix(from.x(), to.x(), progress), mix(from.y(), to.y(), progress),
                mix(from.width(), to.width(), progress), mix(from.height(), to.height(), progress));
        boolean outgoing = elapsed < exitNanos;
        float slide = outgoing ? elapsed / (float) exitNanos : (DURATION - elapsed) / (float) (DURATION - exitNanos);
        int offset = Math.round((outgoing ? outgoingOffset : incomingOffset) * slide * slide);
        return new PaintingTransition(model, outgoing, offset, progress);
    }

    public Pose fit(Pose from, Pose to) {
        if (from == null) return to;
        float yaw = PreviewCamera.wrap(from.yaw() + PreviewCamera.wrap(to.yaw() - from.yaw()) * progress);
        return new Pose(mix(from.x(), to.x()), mix(from.y(), to.y()), mix(from.z(), to.z()),
                yaw, mix(from.pitch(), to.pitch()), mix(from.scale(), to.scale()),
                mix(from.offsetX(), to.offsetX()), mix(from.offsetY(), to.offsetY()));
    }

    private float mix(float a, float b) { return a + (b - a) * progress; }

    private static int mix(int a, int b, float t) { return a + Math.round((b - a) * t); }
}
