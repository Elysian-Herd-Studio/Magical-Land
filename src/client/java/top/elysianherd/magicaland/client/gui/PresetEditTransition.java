package top.elysianherd.magicaland.client.gui;

import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.client.gui.ponycustom.PreviewCamera.Pose;
import top.elysianherd.magicaland.client.gui.ponymanager.PonyManagerLayout;

record PresetEditTransition(Rect model, boolean outgoing, int offsetX, float progress) {
    private static final long EXIT_NANOS = 140_000_000L;
    private static final long ENTER_NANOS = 180_000_000L;
    private static final long DURATION = EXIT_NANOS + ENTER_NANOS;

    static PresetEditTransition at(long elapsed, int width, PonyManagerLayout library, CustomizationLayout editor) {
        return at(elapsed, width, library.model(), editor.model(), library.panel().x(), editor.tab(0).x());
    }

    static PresetEditTransition at(long elapsed, int width, Rect from, Rect to, int outgoingLeft, int incomingLeft) {
        elapsed = Math.max(0, Math.min(DURATION, elapsed));
        float t = elapsed / (float) DURATION;
        float progress = t * t * (3 - 2 * t);
        int x = mix(from.x(), to.x(), progress), y = mix(from.y(), to.y(), progress);
        Rect model = new Rect(x, y, mix(from.right(), to.right(), progress) - x,
                mix(from.bottom(), to.bottom(), progress) - y);

        boolean outgoing = elapsed < EXIT_NANOS;
        int left = outgoing ? outgoingLeft : incomingLeft;
        float slide = outgoing ? elapsed / (float) EXIT_NANOS : (DURATION - elapsed) / (float) ENTER_NANOS;
        return new PresetEditTransition(model, outgoing, Math.round((width - left) * slide * slide), progress);
    }

    Pose fit(Pose from, Pose to) {
        if (from == null) return to;
        return new Pose(mix(from.x(), to.x()), mix(from.y(), to.y()), mix(from.z(), to.z()),
                to.yaw(), to.pitch(), mix(from.scale(), to.scale()),
                mix(from.offsetX(), to.offsetX()), mix(from.offsetY(), to.offsetY()));
    }

    private float mix(float a, float b) { return a + (b - a) * progress; }

    private static int mix(int a, int b, float t) {
        return a + Math.round((b - a) * t);
    }
}
