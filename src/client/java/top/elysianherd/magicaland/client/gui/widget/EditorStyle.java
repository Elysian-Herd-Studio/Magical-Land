package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.RotationAxis;

public final class EditorStyle {
    public static final int PANEL_COLOR = 0xFFC6C6C6;
    public static final int BUTTON_HOVER_COLOR = 0xFF717A9B;
    public static final int PRESET_HIGHLIGHT_COLOR = 0xFFFFE28B;
    private static final int OUTLINE = 0xFF161616;
    private static final int FOCUS_OUTLINE = 0xFFFFE397;
    private static final int SHADOW = 0xFF555555;

    private EditorStyle() {}

    public static void enablePanelScissor(DrawContext draw, int left, int top, int right, int bottom) {
        // 1.20.1 的裁剪框使用屏幕坐标。
        int offset = Math.round(draw.getMatrices().peek().getPositionMatrix().m30());
        draw.enableScissor(left + offset, top, right + offset, bottom);
    }

    public static void frame(DrawContext draw, int x, int y, int w, int h, int color) {
        frame(draw, x, y, w, h, color, false);
    }

    public static void frameWithTopTabs(DrawContext draw, int x, int y, int w, int h) {
        frame(draw, x, y, w, h, PANEL_COLOR, true);
    }

    private static void frame(DrawContext draw, int x, int y, int w, int h, int color, boolean squareTop) {
        int r = x + w, b = y + h;
        draw.fill(x + 2, y, r - 2, b, OUTLINE);
        draw.fill(x, squareTop ? y : y + 2, r, b - 2, OUTLINE);
        draw.fill(x + 1, y + 1, r - 1, b - 1, SHADOW);
        surface(draw, x, y, r - 3, b - 3, color);
    }

    public static void sideTab(DrawContext draw, int x, int y, int right, int height,
            boolean selected, boolean hovered, boolean focused) {
        int bottom = y + height;
        int edge = selected ? right : right - 1;
        int outline = focused ? FOCUS_OUTLINE : OUTLINE;
        draw.fill(x + 2, y, edge, bottom, outline);
        draw.fill(x, y + 2, edge, bottom - 2, outline);
        draw.fill(x + 1, y + 1, edge, bottom - 1, SHADOW);
        surface(draw, x, y, selected ? edge + 2 : edge, bottom - 3, tabColor(selected, hovered));
    }

    public static void topTab(DrawContext draw, int x, int y, int right, int height,
            boolean selected, boolean hovered, boolean focused) {
        int bottom = y + height;
        int edge = selected ? bottom : bottom - 1;
        int outline = focused ? FOCUS_OUTLINE : OUTLINE;
        draw.fill(x + 2, y, right - 2, edge, outline);
        draw.fill(x, y + 2, right, edge, outline);
        draw.fill(x + 1, y + 1, right - 1, edge, SHADOW);
        surface(draw, x, y, right - 3, selected ? edge + 2 : edge, tabColor(selected, hovered));
    }

    private static int tabColor(boolean selected, boolean hovered) {
        return selected ? PANEL_COLOR : hovered ? 0xFFA6B0C5 : 0xFF888888;
    }

    private static void surface(DrawContext draw, int x, int y, int right, int bottom, int color) {
        draw.fill(x + 1, y + 1, right, bottom, 0xFFF7F7F7);
        draw.fill(x + 3, y + 3, right, bottom, color);
    }

    public static void popupPanel(DrawContext draw, int x, int y, int w, int h) {
        draw.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xDD0D0C0D);
        draw.fill(x, y, x + w, y + h, 0xF21D1A1C);
        draw.drawBorder(x, y, w, h, 0xFF665E58);
    }

    public static void presetCard(DrawContext draw, int x, int y, int w, int h, boolean selected, boolean hover) {
        int right = x + w, bottom = y + h;
        draw.fill(x, y, right, bottom, 0xFF322F33);
        draw.fill(x + 1, y + 1, right - 2, bottom - 2, 0xFF817F81);
        draw.fill(x + 2, y + 2, right - 2, bottom - 2,
                selected ? 0xFF464345 : hover ? 0xFF6D6765 : 0xFF595659);
        if (selected || hover) draw.drawBorder(x + 1, y + 1, w - 2, h - 2, PRESET_HIGHLIGHT_COLOR);
        if (selected) draw.drawBorder(x + 2, y + 2, w - 4, h - 4, PRESET_HIGHLIGHT_COLOR);
    }

    public static void button(DrawContext draw, int x, int y, int w, int h, boolean active, boolean hover, boolean selected) {
        button(draw, x, y, w, h, active, hover, selected, hover);
    }

    public static void button(DrawContext draw, int x, int y, int w, int h,
            boolean active, boolean hover, boolean selected, boolean highlightOutline) {
        int fill = !active ? 0xFF474747 : selected ? 0xFF50793D : hover ? BUTTON_HOVER_COLOR : 0xFF686868;
        draw.fill(x, y, x + w, y + h, active && highlightOutline ? 0xFFFFFFFF : 0xFF1C1C1C);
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
