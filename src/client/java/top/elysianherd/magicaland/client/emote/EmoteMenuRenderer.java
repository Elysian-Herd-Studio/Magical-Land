package top.elysianherd.magicaland.client.emote;

import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import top.elysianherd.magicaland.client.emote.EmoteBarLayout.Cell;
import top.elysianherd.magicaland.client.emote.EmoteBarLayout.Kind;
import top.elysianherd.magicaland.client.emote.EmoteWheelScreen.Mode;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.client.gui.ponycustom.PaintIcon;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;

final class EmoteMenuRenderer {
    private static final int GREEN = 0xFFA5FF67;
    private final TextRenderer font = MinecraftClient.getInstance().textRenderer;

    static Text label(String id) {
        return switch (id) {
            case "undo" -> Text.translatable("text.magicaland.paint.undo");
            case "close" -> Text.translatable("gui.close");
            default -> Text.translatable("text.magicaland.emote." + id);
        };
    }

    private static boolean active(String id) {
        return id.equals(EmoteClient.selectedExpression()) || id.equals(EmoteClient.selectedAction());
    }

    record Pointer(int x, int y, Cell hover, Cell armed, boolean dragging, long elapsed) {}

    void render(DrawContext g, int width, int height, Mode mode, int tab, EmoteBarLayout bar, int slide,
            EmoteWheelLayout wheel, List<Cell> cells, EmotePalette palette, Pointer pointer, boolean holding, boolean unavailable) {
        Cell hover = pointer.hover, armed = pointer.armed;
        int x = pointer.x, y = pointer.y;
        boolean dragging = pointer.dragging;
        long elapsed = pointer.elapsed;
        if (wheel != null) {
            g.fill(0, 0, width, height, 0x70101221);
            for (var cell : cells) {
                if (cell.kind() == Kind.SLOT) slot(g, cell, cell == hover ? elapsed : -1, cell == armed);
                if (cell.kind() == Kind.CENTER) center(g, cell, cell == hover, mode == Mode.EDIT);
            }
            Text hint = holding ? label("hint") : label("quick");
            if (mode == Mode.EDIT) {
                hint = armed == null ? label("editing") :
                        Text.translatable(dragging ? "text.magicaland.emote.drop" : "text.magicaland.emote.place", label(armed.id()));
            }
            if (hover != null && hover.kind() == Kind.SLOT) {
                if (dragging && armed.kind() == Kind.SLOT) hint = label("swap");
                else if (!dragging) hint = label(hover.id());
            }
            if (unavailable) hint = label("unavailable");
            message(g, hint, wheel.cx(), wheel.cy() + wheel.radius() + 9, wheel.cx() * 2 - 8, unavailable);
        }
        if (mode != Mode.QUICK) {
            g.getMatrices().push();
            g.getMatrices().translate(slide, 0, 0);
            panel(g, bar);
            for (var cell : bar.cells()) {
                boolean over = cell == hover;
                switch (cell.kind()) {
                    case TAB -> tab(g, cell, over, tab == cell.index());
                    case ITEM -> icon(g, cell, over ? elapsed : -1, cell == armed);
                    default -> button(g, cell, over, cell.kind() != Kind.UNDO || palette.canUndo());
                }
            }
            g.getMatrices().pop();
            if (unavailable && mode == Mode.BAR) message(g, label("unavailable"), bar.panel().x() / 2, height / 2, bar.panel().x() - 12, true);
        }
        if (dragging && armed != null) {
            g.getMatrices().push();
            g.getMatrices().translate(0, 0, 300);
            g.fill(x - 18, y - 18, x + 18, y + 18, 0xDF1B1924);
            g.drawBorder(x - 18, y - 18, 36, 36, 0xFFFFDB74);
            EmoteIcons.draw(g, armed.id(), x - 15, y - 15, 30, -1);
            g.getMatrices().pop();
        } else if (hover != null && hover.kind() == Kind.ITEM) {
            g.drawTooltip(font, label(hover.id()), x, y);
        }
    }

    private void panel(DrawContext g, EmoteBarLayout bar) {
        Rect r = bar.panel();
        int y = r.y() + 23;
        g.fill(r.x(), y, r.right(), r.bottom(), 0xDA24222C);
        g.drawBorder(r.x(), y, r.width(), r.bottom() - y, 0xFF19181D);
        g.drawBorder(r.x() + 1, y + 1, r.width() - 2, r.bottom() - y - 2, 0x406F6B7A);
        for (var heading : bar.headings()) {
            Text title = label(heading.label());
            g.drawTextWithShadow(font, title, r.x() + 9, heading.y(), 0xFFEFECE8);
            int line = r.x() + 14 + font.getWidth(title);
            g.fill(line, heading.y() + 4, r.right() - 9, heading.y() + 5, 0x50FFFFFF);
        }
    }

    private void tab(DrawContext g, Cell c, boolean over, boolean selected) {
        Rect r = c.rect();
        int bg = selected ? 0xFFC6C6C6 : over ? 0xFF717A9B : 0xFF45434A;
        g.fill(r.x(), r.y(), r.right(), r.bottom(), 0xFF19181D);
        g.fill(r.x() + 1, r.y() + 1, r.right() - 1, r.bottom() - 1, selected ? 0xFFFFFFFF : 0xFF918F93);
        g.fill(r.x() + 2, r.y() + 2, r.right() - 1, r.bottom() - 1, bg);
        Text text = label(c.id());
        int w = font.getWidth(text), size = Math.min(17, r.width() - w - 6);
        if (size < 10) size = 0;
        int x = r.x() + (r.width() - size - w) / 2, y = r.y() + r.height() / 2;
        if (size > 0) EmoteIcons.drawTab(g, c.id(), x - 1, y - size / 2, size);
        g.drawText(font, text, x + size, y - 4, selected ? 0xFF25232B : 0xFFFFFFFF, !selected);
        if (over) g.drawBorder(r.x(), r.y(), r.width(), r.height(), 0xFFFFE397);
    }

    private void button(DrawContext g, Cell c, boolean over, boolean enabled) {
        Rect r = c.rect();
        EditorStyle.button(g, r.x(), r.y(), r.width(), r.height(), enabled, over, false);
        int cx = r.x() + r.width() / 2, cy = r.y() + r.height() / 2;
        if (c.kind() == Kind.CLOSE) {
            for (int i = -3; i <= 3; i++) {
                g.fill(cx + i - 1, cy + i - 1, cx + i + 1, cy + i + 1, -1);
                g.fill(cx - i - 1, cy + i - 1, cx - i + 1, cy + i + 1, -1);
            }
            return;
        }
        Text text = label(c.id());
        if (c.kind() == Kind.EDIT && !EmoteKeys.wheel.isUnbound()) {
            var withKey = text.copy().append("  ").append(EmoteKeys.wheel.getBoundKeyLocalizedText().copy().styled(style -> style.withColor(0xFFDB74)));
            if (font.getWidth(withKey) + 22 < r.width()) text = withKey;
        }
        if (c.kind() == Kind.EDIT || c.kind() == Kind.UNDO) {
            int x = cx - font.getWidth(text) / 2 - 2;
            if (c.kind() == Kind.EDIT) PaintIcon.brush(g, x, cy);
            else PaintIcon.undo(g, x, cy, enabled);
            cx += 8;
        }
        g.drawCenteredTextWithShadow(font, text, cx, cy - 4, enabled ? -1 : 0xFFA8A8A8);
    }

    private void icon(DrawContext g, Cell c, long time, boolean armed) {
        Rect r = c.rect();
        boolean selected = active(c.id());
        if (time >= 0 || selected)
            EditorStyle.button(g, r.x(), r.y(), r.width(), r.height(), true, time >= 0, selected);
        if (armed) g.drawBorder(r.x(), r.y(), r.width(), r.height(), 0xFFFFD065);
        EmoteIcons.draw(g, c.id(), r.x() + 2, r.y() + 2, r.width() - 5, time);
        if (selected) g.drawTextWithShadow(font, "✓", r.right() - 10, r.bottom() - 10, GREEN);
    }

    private void slot(DrawContext g, Cell c, long time, boolean armed) {
        Rect r = c.rect();
        boolean over = time >= 0;
        EmoteWheelPixels.slot(g, r, over, armed || active(c.id()));
        Text text = label(c.id());
        int cx = r.x() + r.width() / 2;
        float scale = Math.min(1f, (r.width() - 6f) / Math.max(1, font.getWidth(text)));
        boolean showText = r.height() >= 32 && scale >= .65f;
        int caption = showText ? (int) Math.ceil(font.fontHeight * scale) + 1 : 0;
        int size = r.height() - 6 - caption;
        if (over) size += 2;
        EmoteIcons.draw(g, c.id(), cx - size / 2, r.y() + (over ? 2 : 3), size, time);
        if (showText) {
            g.getMatrices().push();
            g.getMatrices().translate(cx, r.bottom() - caption - 2, 0);
            g.getMatrices().scale(scale, scale, 1);
            g.drawCenteredTextWithShadow(font, text, 0, 0, over ? 0xFFFFF1A7 : 0xFFFFFCF7);
            g.getMatrices().pop();
        }
    }

    private void center(DrawContext g, Cell c, boolean hover, boolean edit) {
        Rect r = c.rect();
        EditorStyle.button(g, r.x(), r.y(), r.width(), r.height(), true, hover, edit);
        int cx = r.x() + r.width() / 2;
        Text text = edit ? label("done") : Text.translatable("text.magicaland.config.button.edit");
        boolean showText = r.width() >= font.getWidth(text) + 6 && r.height() >= 28;
        int y = r.y() + r.height() / 2 - (showText ? 5 : 0);
        if (edit) {
            g.getMatrices().push();
            g.getMatrices().translate(cx, y, 0);
            g.getMatrices().scale(1.6f, 1.6f, 1);
            g.drawCenteredTextWithShadow(font, "✓", 0, -4, GREEN);
            g.getMatrices().pop();
        } else PaintIcon.brush(g, cx, y);
        if (showText) g.drawCenteredTextWithShadow(font, text, cx, y + 9, -1);
    }

    private void message(DrawContext g, Text label, int cx, int y, int width, boolean error) {
        var lines = font.wrapLines(label, width - 8);
        int h = lines.size() * 10;
        width = Math.min(width, lines.stream().mapToInt(font::getWidth).max().orElse(0) + 12);
        g.fill(cx - width / 2, y - 3, cx + width / 2, y + h + 2, 0xBE17141D);
        for (var line : lines) {
            g.drawCenteredTextWithShadow(font, line, cx, y, error ? 0xFFFFB998 : -1);
            y += 10;
        }
    }
}
