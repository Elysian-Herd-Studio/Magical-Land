package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.gui.DrawContext;

public final class EditorStyle {
    public static final int PANEL_COLOR = 0xFFC6C6C6;
    private static final int OUTLINE = 0xFF161616;

    private EditorStyle() {}

    public static void frame(DrawContext draw, int x, int y, int w, int h, int color) {
        int r = x + w, b = y + h;
        draw.fill(x + 2, y, r - 2, b, OUTLINE);
        draw.fill(x, y + 2, r, b - 2, OUTLINE);
        draw.fill(x + 1, y + 1, r - 1, b - 1, 0xFF555555);
        draw.fill(x + 1, y + 1, r - 3, b - 3, 0xFFF7F7F7);
        draw.fill(x + 3, y + 3, r - 3, b - 3, color);
    }

    public static void popupPanel(DrawContext draw, int x, int y, int w, int h) {
        draw.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xDD0D0C0D);
        draw.fill(x, y, x + w, y + h, 0xF21D1A1C);
        draw.drawBorder(x, y, w, h, 0xFF665E58);
    }

    public static void button(DrawContext draw, int x, int y, int w, int h, boolean active, boolean hover, boolean selected) {
        int fill = !active ? 0xFF474747 : selected ? 0xFF50793D : hover ? 0xFF717A9B : 0xFF686868;
        draw.fill(x, y, x + w, y + h, active && hover ? 0xFFFFFFFF : 0xFF1C1C1C);
        draw.fill(x + 1, y + 1, x + w - 1, y + h - 1, active ? 0xFF343434 : 0xFF363636);
        draw.fill(x + 1, y + 1, x + w - 2, y + h - 2, active ? selected ? 0xFF9ECC75 : 0xFFAEAEAE : 0xFF676767);
        draw.fill(x + 2, y + 2, x + w - 2, y + h - 2, fill);
    }

    public static final int DISCLOSURE_WIDTH = 18;

    public static void disclosure(DrawContext draw, int left, int top, int height, boolean expanded,
            boolean hovered, int color) {
        if (hovered) draw.fill(left + 2, top + 2, left + DISCLOSURE_WIDTH - 2, top + height - 2, 0xFFC2C2C2);
        int x = left + 6, y = top + height / 2;
        for (int i = 0; i < 4; i++) {
            if (expanded) draw.fill(x + i, y - 2 + i, x + 7 - i, y - 1 + i, color);
            else draw.fill(x + i, y - 3 + i, x + i + 1, y + 4 - i, color);
        }
    }

    public static void lock(DrawContext draw, int centerX, int centerY, boolean locked) {
        int x = centerX - 5, y = centerY - 6;
        int metal = locked ? 0xFFFFD565 : 0xFFEAEAEA;
        draw.fill(x + 2, y, x + 8, y + 3, 0xFF282828);
        draw.fill(x + 1, y + 1, x + 4, y + 6, 0xFF282828);
        draw.fill(x + 6, y + 1, x + 9, y + (locked ? 6 : 4), 0xFF282828);
        draw.fill(x + 2, y + 1, x + 8, y + 2, metal);
        draw.fill(x + 2, y + 2, x + 3, y + 6, metal);
        draw.fill(x + 7, y + 2, x + 8, y + (locked ? 6 : 3), metal);
        draw.fill(x, y + 5, x + 10, y + 12, 0xFF282828);
        draw.fill(x + 1, y + 6, x + 9, y + 11, metal);
        draw.fill(x + 1, y + 10, x + 9, y + 11, locked ? 0xFFC2842F : 0xFF999999);
        draw.fill(x + 4, y + 7, x + 6, y + 10, 0xFF433726);
    }
}
