package top.elysianherd.magicaland.client.gui.ponycustom;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;

public final class BodyPaintTools {
    private static final String KEY_PREFIX = "text.magicaland.paint.";

    public interface Actions {
        void undo();
        void redo();
        boolean canUndo();
        boolean canRedo();
        void resetView();
    }

    public enum Tool { BRUSH, ERASE, SAMPLE }

    enum Button {
        BRUSH("brush", "B"), ERASE("eraser", "E"), SAMPLE("eyedropper", "I"), SIZE("size", "1 / 2 / 3 / 5"),
        UNDO("undo", "Ctrl+Z"), REDO("redo", "Ctrl+Y"),
        GRID("grid", "G"), OPTIONS("options", ""), RESET("reset_view", "R"),
        PALETTE("palette", "C"), SWAP("swap", "X");

        final Text label;
        final String key;

        Button(String label, String key) {
            this.label = Text.translatable(KEY_PREFIX + label);
            this.key = key;
        }

        Text hint() {
            return key.isEmpty() ? label : label.copy().append("  ").append(
                    Text.literal(key).formatted(net.minecraft.util.Formatting.GRAY));
        }
    }

    private static final Button[] BUTTONS = Button.values();
    private static final int[] SIZES = {1, 2, 3, 5};
    private static final Text[] OPTIONS = {text("hide_mane"), text("hide_wings"), text("lock_part"), text("protect")};
    private static final int MENU_X = 40, ROW = 18;
    private final Actions actions;
    private final boolean[] options = {false, true, true, true};
    private final Rect[] slots = new Rect[BUTTONS.length];
    private final PaintPalette palette = new PaintPalette(this::setColor, argb -> alternate = argb);
    private Tool tool = Tool.BRUSH;
    private Button popup;
    private Rect menu;
    private int width, height, size = 1, color = 0xFFFFD788, alternate = 0xFFFFFDF7;
    private boolean grid;

    public BodyPaintTools(int width, int height, Actions actions) {
        this.actions = actions;
        resize(width, height);
    }

    public void resize(int width, int height) {
        this.width = width;
        this.height = height;
        closePopup();
        int step = Math.min(26, Math.max(10, (height - 48) / BUTTONS.length));
        int y = 30 + Math.max(3, (height - 30 - step * BUTTONS.length - 9) / 2);
        for (Button b : BUTTONS) {
            if (b == Button.UNDO || b == Button.GRID || b == Button.PALETTE) y += 3;
            slots[b.ordinal()] = new Rect(19 - step / 2, y, step, step);
            y += step;
        }
    }

    public int color() { return color; }
    public void setColor(int argb) { color = 0xFF000000 | argb; tool = Tool.BRUSH; }
    public Tool tool() { return tool; }
    public int size() { return size; }
    public boolean grid() { return grid; }
    public boolean hideMane() { return options[0]; }
    public boolean hideWings() { return options[1]; }
    public boolean lockPart() { return options[2]; }
    public boolean protectMark() { return options[3]; }
    public boolean isPopupOpen() { return popup != null; }
    public boolean isTyping() { return popup == Button.PALETTE && palette.isTyping(); }
    public void tick() { if (popup == Button.PALETTE) palette.tick(); }

    public boolean closePopup() {
        if (popup == null) return false;
        if (popup == Button.PALETTE) palette.close();
        popup = null;
        menu = null;
        return true;
    }

    public boolean blocks(double x, double y) {
        return popup != null || (x < 38 && y >= 30);
    }

    public boolean mouseClicked(double x, double y, int button) {
        if (popup != null && menu.contains(x, y)) {
            if (popup == Button.PALETTE) {
                if (palette.click(x, y, button)) closePopup();
            } else if (button == 0) {
                int row = (int) Math.floor((y - menu.y() - 4) / ROW);
                if (row >= 0 && row < 4) {
                    if (popup == Button.OPTIONS) options[row] = !options[row];
                    else { size = SIZES[row]; closePopup(); }
                }
            }
            return true;
        }
        Button target = at(x, y);
        if (button == 0 && target != null) {
            press(target);
            return true;
        }
        return closePopup() || blocks(x, y);
    }

    public boolean mouseDragged(double x, double y, int button) {
        if (popup == Button.PALETTE && button == 0) palette.drag(x, y);
        return popup != null;
    }

    public void mouseReleased() { palette.release(); }

    public boolean keyPressed(int key, int modifiers) {
        if (key == GLFW.GLFW_KEY_ESCAPE) return closePopup();
        if (isTyping()) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) closePopup();
            else palette.keyPressed(key, modifiers);
            return true;
        }
        if ((modifiers & (GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER)) != 0) {
            if (key != GLFW.GLFW_KEY_Z && key != GLFW.GLFW_KEY_Y) return false;
            press(key == GLFW.GLFW_KEY_Y || (modifiers & GLFW.GLFW_MOD_SHIFT) != 0 ? Button.REDO : Button.UNDO);
            return true;
        }
        if ((modifiers & GLFW.GLFW_MOD_ALT) != 0) return false;
        for (int value : SIZES) if (key == GLFW.GLFW_KEY_0 + value) {
            closePopup();
            size = value;
            return true;
        }
        Button target = switch (key) {
            case GLFW.GLFW_KEY_B -> Button.BRUSH;
            case GLFW.GLFW_KEY_E -> Button.ERASE;
            case GLFW.GLFW_KEY_I -> Button.SAMPLE;
            case GLFW.GLFW_KEY_G -> Button.GRID;
            case GLFW.GLFW_KEY_R -> Button.RESET;
            case GLFW.GLFW_KEY_C -> Button.PALETTE;
            case GLFW.GLFW_KEY_X -> Button.SWAP;
            default -> null;
        };
        if (target == null) return false;
        press(target);
        return true;
    }

    public boolean charTyped(char chr, int modifiers) {
        return isTyping() && palette.charTyped(chr, modifiers);
    }

    private void press(Button b) {
        Button previous = popup;
        closePopup();
        if (previous == b || !enabled(b)) return;
        switch (b) {
            case BRUSH -> tool = Tool.BRUSH;
            case ERASE -> tool = Tool.ERASE;
            case SAMPLE -> tool = Tool.SAMPLE;
            case UNDO -> actions.undo();
            case REDO -> actions.redo();
            case RESET -> actions.resetView();
            case GRID -> grid = !grid;
            case SWAP -> {
                int old = color;
                setColor(alternate);
                alternate = old;
            }
            case PALETTE, SIZE, OPTIONS -> {
                int w = b == Button.SIZE ? 58 : b == Button.PALETTE ? PaintPalette.WIDTH : optionsWidth();
                int h = b == Button.PALETTE ? PaintPalette.HEIGHT : ROW * 4 + 8;
                Rect slot = slots[b.ordinal()];
                int top = Math.max(31, Math.min(height - h - 3, slot.y() + (slot.height() - h) / 2));
                popup = b;
                menu = new Rect(MENU_X, top, w, h);
                if (b == Button.PALETTE) palette.open(menu.x(), menu.y(), color);
            }
        }
    }

    private int optionsWidth() {
        int longest = 0;
        for (Text label : OPTIONS) longest = Math.max(longest, font().getWidth(label));
        return Math.min(width - MENU_X - 4, longest + 29);
    }

    private Button at(double x, double y) {
        for (Button b : BUTTONS) if (slots[b.ordinal()].contains(x, y)) return b;
        return null;
    }

    private boolean enabled(Button b) {
        return switch (b) {
            case UNDO -> actions.canUndo();
            case REDO -> actions.canRedo();
            default -> true;
        };
    }

    private boolean selected(Button b) {
        return switch (b) {
            case BRUSH -> tool == Tool.BRUSH;
            case ERASE -> tool == Tool.ERASE;
            case SAMPLE -> tool == Tool.SAMPLE;
            case GRID -> grid;
            default -> b == popup;
        };
    }

    public void render(DrawContext draw, int mouseX, int mouseY, float delta) {
        Button hover = at(mouseX, mouseY);
        draw.getMatrices().push();
        try {
            draw.getMatrices().translate(0, 0, 380);
            draw.draw(() -> renderStrip(draw, hover));
            if (popup != null) {
                panel(draw, menu);
                if (popup == Button.PALETTE) palette.render(draw, mouseX, mouseY, delta, color, alternate);
                else renderRows(draw, mouseX, mouseY);
            } else if (hover != null) {
                draw.drawTooltip(font(), hover.hint(), mouseX, mouseY);
            }
        } finally {
            draw.getMatrices().pop();
        }
    }

    private void renderStrip(DrawContext draw, Button hover) {
        Rect first = slots[0];
        panel(draw, new Rect(first.x() - 2, first.y() - 2, first.width() + 4, slots[slots.length - 1].bottom() - first.y() + 4));
        for (Button b : BUTTONS) {
            Rect slot = slots[b.ordinal()];
            int x = slot.x(), y = slot.y(), side = slot.width();
            buttonBackground(draw, slot, b, hover == b && enabled(b), selected(b));
            int mid = x + side / 2, cy = y + side / 2;
            switch (b) {
                case SIZE -> {
                    int r = size / 2;
                    draw.fill(mid - 6, cy - r, mid - 6 + size, cy - r + size, 0xFFFFFDF4);
                    draw.drawTextWithShadow(font(), Integer.toString(size), mid + 1, cy - 4, 0xFFFFFFFF);
                }
                case PALETTE -> {
                    int s = Math.min(13, side / 2);
                    swatch(draw, mid - 2, cy - 2, s, alternate);
                    swatch(draw, mid + 2 - s, cy + 2 - s, s, color);
                }
                default -> PaintIcon.draw(draw, b, mid, cy, enabled(b), color);
            }
        }
    }

    private void renderRows(DrawContext draw, int mx, int my) {
        int x = menu.x() + 4;
        for (int i = 0; i < 4; i++) {
            int y = menu.y() + 4 + ROW * i;
            boolean checked = popup == Button.SIZE ? size == SIZES[i] : options[i];
            boolean hovered = menu.contains(mx, my) && my >= y && my < y + ROW;
            if (hovered || checked) draw.fill(x, y, menu.right() - 4, y + ROW - 1, hovered ? 0x38FFFFFF : 0x20FFFFFF);
            if (popup == Button.SIZE) {
                int n = SIZES[i];
                draw.fill(x + 12 - n / 2, y + 9 - n / 2, x + 12 + (n + 1) / 2, y + 9 + (n + 1) / 2, 0xFFFFFFFF);
                draw.drawTextWithShadow(font(), Integer.toString(n), x + 29, y + 5, checked ? 0xFFFFDF92 : 0xFFFFFFFF);
            } else {
                draw.drawBorder(x + 3, y + 4, 9, 9, 0xFFFCF5E9);
                if (checked) draw.fill(x + 5, y + 6, x + 10, y + 11, 0xFFFFDF92);
                draw.drawTextWithShadow(font(), font().trimToWidth(OPTIONS[i].getString(), menu.width() - 26),
                        x + 16, y + 5, checked ? 0xFFFFDF92 : 0xFFFFFFFF);
            }
        }
    }

    static void buttonBackground(DrawContext draw, Rect slot, Button button, boolean hover, boolean selected) {
        int x = slot.x(), y = slot.y();
        if (button == Button.UNDO || button == Button.GRID || button == Button.PALETTE)
            draw.fill(x + 2, y - 2, slot.right() - 2, y - 1, 0x44FFFFFF);
        if (hover) draw.fill(x, y, slot.right(), slot.bottom(), 0x38FFFFFF);
        if (selected) {
            draw.fill(x, y, slot.right(), slot.bottom(), 0x25FFFFFF);
            draw.drawBorder(x, y, slot.width(), slot.height(), 0xFFF7F3EC);
        }
    }

    static void panel(DrawContext draw, Rect r) {
        draw.fill(r.x() - 1, r.y() - 1, r.right() + 1, r.bottom() + 1, 0xDD0D0C0D);
        draw.fill(r.x(), r.y(), r.right(), r.bottom(), 0xF21D1A1C);
        draw.drawBorder(r.x(), r.y(), r.width(), r.height(), 0xFF665E58);
    }

    static void swatch(DrawContext draw, int x, int y, int side, int color) {
        draw.fill(x - 1, y - 1, x + side + 1, y + side + 1, 0xFF110E11);
        draw.fill(x, y, x + side, y + side, color);
        draw.drawBorder(x, y, side, side, 0xCDFFFFFF);
    }

    static Text text(String name) { return Text.translatable(KEY_PREFIX + name); }
    static TextRenderer font() { return MinecraftClient.getInstance().textRenderer; }
}
