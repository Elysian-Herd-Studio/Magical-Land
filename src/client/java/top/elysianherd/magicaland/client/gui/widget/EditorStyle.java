package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.RotationAxis;

public final class EditorStyle {
    public static final int PANEL_COLOR = 0xFFC6C6C6;
    private static final int OUTLINE = 0xFF161616;

    private EditorStyle() {}

    public static void frame(DrawContext draw, int x, int y, int w, int h, int color) {
        int r = x + w, b = y + h;
        draw.fill(x + 2, y, r - 2, b, OUTLINE);
        draw.fill(x, y + 2, r, b - 2, OUTLINE);
        bevel(draw, x, y, r, b, color, false);
    }

    public static void sideTab(DrawContext draw, int x, int y, int right, int height,
            boolean selected, boolean hovered, boolean focused) {
        int bottom = y + height;
        int outline = focused ? 0xFFFFE397 : OUTLINE;
        int color = selected ? PANEL_COLOR : hovered ? 0xFFA6B0C5 : 0xFF888888;
        draw.fill(x + 2, y, right, bottom, outline);
        draw.fill(x, y + 2, right, bottom - 2, outline);
        bevel(draw, x, y, right, bottom, color, selected);
    }

    private static void bevel(DrawContext draw, int x, int y, int right, int bottom, int color, boolean openRight) {
        // 标签与面板共用一列描边，选中时顶边高光和底色接到面板内沿。
        int innerRight = openRight ? right + 2 : right - 3;
        draw.fill(x + 1, y + 1, openRight ? right : right - 1, bottom - 1, 0xFF555555);
        draw.fill(x + 1, y + 1, innerRight, bottom - 3, 0xFFF7F7F7);
        draw.fill(x + 3, y + 3, innerRight, bottom - 3, color);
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

    public static void tab(DrawContext draw, int x, int y, int right, boolean hovered, boolean selected) {
        if (hovered) draw.fill(x, y, right, y + 18, 0x30FFFFFF);
        if (selected) draw.fill(x, y + 17, right, y + 20, 0xFF343138);
        else {
            draw.fill(x, y + 18, right, y + 19, 0xFF78757B);
            draw.fill(x, y + 19, right, y + 20, 0xFFEEEEEE);
        }
    }

    public static final int DISCLOSURE_WIDTH = 18;

    public static void disclosure(DrawContext draw, int left, int top, int height, float progress,
            boolean hovered, int color) {
        if (hovered) draw.fill(left + 2, top + 2, left + DISCLOSURE_WIDTH - 2, top + height - 2, 0xFFC2C2C2);
        var matrices = draw.getMatrices();
        matrices.push();
        try {
            matrices.translate(left + DISCLOSURE_WIDTH / 2, top + height / 2 + 1, 0);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(progress * 90));
            for (int i = 0; i < 4; i++) draw.fill(i - 3, i - 4, i - 2, 3 - i, color);
        } finally {
            matrices.pop();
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
