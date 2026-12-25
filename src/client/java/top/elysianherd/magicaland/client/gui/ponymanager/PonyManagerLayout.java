package top.elysianherd.magicaland.client.gui.ponymanager;

import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;

public record PonyManagerLayout(Rect preview, Rect model, Rect panel, Rect tabs, Rect grid, Rect actions) {
    public static PonyManagerLayout of(int width, int height) {
        int rightWidth = Math.max(164, Math.min(360, (width - 24) * 48 / 100));
        Rect panel = new Rect(width - rightWidth - 8, 31, rightWidth, height - 39);
        Rect preview = new Rect(8, 31, panel.x() - 14, panel.height());
        Rect model = preview.inset(CustomizationLayout.PREVIEW_BORDER);
        Rect tabs = new Rect(panel.x() + 7, panel.y() + 5, rightWidth - 14, 24);
        Rect actions = new Rect(tabs.x(), panel.bottom() - 28, tabs.width(), 21);
        Rect grid = new Rect(panel.x() + 4, tabs.bottom() + 4, rightWidth - 8, actions.y() - tabs.bottom() - 22);
        return new PonyManagerLayout(preview, model, panel, tabs, grid, actions);
    }
}
