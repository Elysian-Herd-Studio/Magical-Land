package top.elysianherd.magicaland.client.gui.ponycustom;

import java.awt.Color;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;

final class PaintPalette {
    static final int WIDTH = 151, HEIGHT = 106;
    private static final int[] SWATCHES = {
            0xFFFFFDF7, 0xFFFFF1CA, 0xFFFFD788, 0xFFED9367,
            0xFFD25452, 0xFFE196AB, 0xFFAE8ADA, 0xFF756AAC,
            0xFFD1F3F3, 0xFF88D4C6, 0xFF58BD9D, 0xFF609EB5,
            0xFF3877A4, 0xFF233C60, 0xFF493349, 0xFF231D2C
    };
    private final IntConsumer foreground, background;
    private final float[] hsv = new float[3];
    private final TextFieldWidget hex;
    private final Rect[] swatches = new Rect[SWATCHES.length];
    private Rect field, hue, drag;

    PaintPalette(IntConsumer foreground, IntConsumer background) {
        this.foreground = foreground;
        this.background = background;
        hex = new TextFieldWidget(BodyPaintTools.font(), 0, 0, 74, 14, BodyPaintTools.text("hex"));
        hex.setMaxLength(7);
        hex.setTextPredicate(text -> text.matches("#?[a-fA-F0-9]{0,6}"));
        hex.setChangedListener(text -> {
            if (!hex.isFocused()) return;
            String digits = text.startsWith("#") ? text.substring(1) : text;
            hex.setEditableColor(digits.length() == 6 ? 0xFFF0F0F0 : 0xFFFFB1A6);
            if (digits.length() != 6) return;
            int rgb = Integer.parseInt(digits, 16);
            readColor(rgb);
            foreground.accept(rgb | 0xFF000000);
        });
    }

    void open(int x, int y, int color) {
        field = new Rect(x + 6, y + 6, 74, 64);
        hue = new Rect(field.x(), y + 74, 74, 8);
        hex.setX(field.x());
        hex.setY(y + 86);
        readColor(color);
        updateHex(color);
        for (int i = 0; i < swatches.length; i++)
            swatches[i] = new Rect(x + 86 + i % 4 * 15, field.y() + i / 4 * 15, 14, 14);
    }

    private void readColor(int argb) {
        Color.RGBtoHSB(argb >> 16 & 255, argb >> 8 & 255, argb & 255, hsv);
    }

    private void updateHex(int color) {
        hex.setFocused(false);
        hex.setEditableColor(0xFFF0F0F0);
        hex.setText(String.format("#%06X", color & 0xFFFFFF));
    }

    void close() {
        hex.setFocused(false);
        release();
    }

    boolean isTyping() { return hex.isFocused(); }
    void tick() { hex.tick(); }
    void keyPressed(int key, int modifiers) { hex.keyPressed(key, 0, modifiers); }
    boolean charTyped(char chr, int modifiers) { return hex.charTyped(chr, modifiers); }
    void release() { drag = null; }

    boolean click(double x, double y, int button) {
        if (button == 0 && hex.isMouseOver(x, y)) {
            boolean focused = isTyping();
            hex.setFocused(true);
            hex.mouseClicked(x, y, button);
            if (!focused) { hex.setCursorToEnd(); hex.setSelectionEnd(0); }
            return false;
        }
        if (isTyping()) updateHex(Color.HSBtoRGB(hsv[0], hsv[1], hsv[2]));
        for (int i = 0; i < swatches.length; i++) if (swatches[i].contains(x, y)) {
            if (button == 0) foreground.accept(SWATCHES[i]);
            if (button == 1) background.accept(SWATCHES[i]);
            return button == 0;
        }
        if (button == 0) {
            drag = field.contains(x, y) ? field : hue.contains(x, y) ? hue : null;
            drag(x, y);
        }
        return false;
    }

    void drag(double x, double y) {
        if (drag == null) return;
        float value = unit(x - drag.x(), drag.width());
        if (drag == hue) hsv[0] = value;
        else {
            hsv[1] = value;
            hsv[2] = 1 - unit(y - drag.y(), drag.height());
        }
        int color = Color.HSBtoRGB(hsv[0], hsv[1], hsv[2]);
        foreground.accept(color);
        updateHex(color);
    }

    private static float unit(double delta, int length) {
        return Math.max(0, Math.min(1, (float) delta / (length - 1)));
    }

    void render(DrawContext draw, int mx, int my, float delta, int color, int alternate) {
        draw.draw(() -> {
            for (int i = 0; i < field.width(); i++) {
                int x = field.x() + i;
                float t = unit(i, field.width());
                draw.fillGradient(x, field.y(), x + 1, field.bottom(), Color.HSBtoRGB(hsv[0], t, 1), 0xFF000000);
                draw.fill(x, hue.y(), x + 1, hue.bottom(), Color.HSBtoRGB(t, 1, 1));
            }
            int sx = field.x() + Math.round(hsv[1] * (field.width() - 1));
            int sy = field.y() + Math.round((1 - hsv[2]) * (field.height() - 1));
            draw.drawBorder(sx - 2, sy - 2, 5, 5, 0xFF000000);
            draw.drawBorder(sx - 1, sy - 1, 3, 3, 0xFFFFFFFF);
            int hx = hue.x() + Math.round(hsv[0] * (hue.width() - 1));
            draw.drawBorder(hx - 1, hue.y() - 1, 3, hue.height() + 2, 0xFFFFFFFF);
            for (int i = 0; i < swatches.length; i++) {
                Rect swatch = swatches[i];
                draw.fill(swatch.x(), swatch.y(), swatch.right(), swatch.bottom(), SWATCHES[i]);
                if (swatch.contains(mx, my) || SWATCHES[i] == color) {
                    draw.drawBorder(swatch.x(), swatch.y(), 14, 14, 0xFFFFFFFF);
                    draw.drawBorder(swatch.x() + 1, swatch.y() + 1, 12, 12, 0xFF222222);
                }
            }
            int left = swatches[0].x();
            draw.fill(left, hue.y(), left + 29, hex.getY() + 14, color);
            draw.fill(left + 30, hue.y(), left + 59, hex.getY() + 14, alternate);
        });
        hex.render(draw, mx, my, delta);
        for (Rect swatch : swatches)
            if (swatch.contains(mx, my)) draw.drawTooltip(BodyPaintTools.font(), BodyPaintTools.text("swatch"), mx, my);
    }
}
