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
import top.elysianherd.magicaland.client.gui.widget.SectionLabel;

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

    record Pointer(int x, int y, Cell hover, Cell focused, Cell armed, boolean dragging, long elapsed) {}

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
                switch (cell.kind()) {
                    case TAB -> tab(g, cell, pointer, tab == cell.index());
                    case ITEM -> icon(g, cell, pointer);
                    default -> button(g, cell, pointer, cell.kind() != Kind.UNDO || palette.canUndo());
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
        EditorStyle.frameWithTopTabs(g, r.x(), y, r.width(), r.bottom() - y);
        for (var heading : bar.headings()) {
            SectionLabel.draw(g, label(heading.label()), r.x() + 9, heading.y(), r.right() - 9);
        }
    }

    private void tab(DrawContext g, Cell c, Pointer pointer, boolean selected) {
        Rect r = c.rect();
        EditorStyle.topTab(g, r.x(), r.y(), r.right(), r.height(), selected, c == pointer.hover, c == pointer.focused);
        Text text = label(c.id());
        int w = font.getWidth(text), size = Math.min(17, r.width() - w - 6);
        if (size < 10) size = 0;
        int x = r.x() + (r.width() - size - w) / 2, y = r.y() + r.height() / 2;
        if (size > 0) EmoteIcons.drawTab(g, c.id(), x - 1, y - size / 2, size);
        g.drawText(font, text, x + size, y - 4, 0xFF25232B, false);
    }

    private void button(DrawContext g, Cell c, Pointer pointer, boolean enabled) {
        Rect r = c.rect();
        boolean over = c == pointer.hover, focused = c == pointer.focused;
        int cx = r.x() + r.width() / 2, cy = r.y() + r.height() / 2;
        if (c.kind() == Kind.CLOSE) {
            EditorStyle.topTab(g, r.x(), r.y(), r.right(), r.height() + 1, false, over, focused);
            for (int i = -3; i <= 3; i++) {
                g.fill(cx + i - 1, cy + i - 1, cx + i + 1, cy + i + 1, -1);
                g.fill(cx - i - 1, cy + i - 1, cx - i + 1, cy + i + 1, -1);
            }
            return;
        }
        EditorStyle.button(g, r.x(), r.y(), r.width(), r.height(), enabled, over, false, focused);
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

    private void icon(DrawContext g, Cell c, Pointer pointer) {
        Rect r = c.rect();
        long time = c == pointer.hover ? pointer.elapsed : -1;
        boolean selected = active(c.id());
        if (selected || c == pointer.focused) {
            EditorStyle.button(g, r.x(), r.y(), r.width(), r.height(), true, time >= 0, selected, c == pointer.focused);
        } else if (time >= 0) {
            g.fill(r.x(), r.y(), r.right(), r.bottom(), EditorStyle.BUTTON_HOVER_COLOR);
        }
        if (c == pointer.armed) g.drawBorder(r.x(), r.y(), r.width(), r.height(), 0xFFFFD065);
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
