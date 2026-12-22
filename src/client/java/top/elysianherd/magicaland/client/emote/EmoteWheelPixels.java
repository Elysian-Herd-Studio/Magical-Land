package top.elysianherd.magicaland.client.emote;

import net.minecraft.client.gui.DrawContext;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;

final class EmoteWheelPixels {
    private EmoteWheelPixels() {}

    static void slot(DrawContext g, Rect rect, boolean hovered, boolean selected) {
        int x = rect.x(), y = rect.y(), r = rect.right(), b = rect.bottom();
        int edge = hovered ? 0xFFFFDA73 : selected ? 0xFFC2F990 : 0xFF1B191E;
        int light = selected ? 0xFF9ECC75 : hovered ? 0xFFA9AED7 : 0xFF96939D;
        int shadow = selected ? 0xFF2E4F21 : hovered ? 0xFF474666 : 0xFF302D36;
        int fill = selected ? 0xFF50793D : hovered ? 0xFF696A8D : 0xFF575560;
        g.fill(x + 1, y + 1, r + 1, b + 1, 0x52100C1B);
        g.fill(x, y, r, b, edge);
        g.fill(x + 1, y + 1, r - 1, b - 1, shadow);
        g.fill(x + 1, y + 1, r - 2, b - 2, light);
        g.fill(x + 2, y + 2, r - 2, b - 2, fill);
    }
}
