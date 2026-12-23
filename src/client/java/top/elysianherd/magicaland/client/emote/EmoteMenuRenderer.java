package top.elysianherd.magicaland.client.emote;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import top.elysianherd.magicaland.client.emote.EmoteBarLayout.Cell;
import top.elysianherd.magicaland.client.emote.EmoteBarLayout.Kind;
import top.elysianherd.magicaland.client.emote.EmoteWheelScreen.Mode;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.client.gui.ponycustom.PaintIcon;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;

final class EmoteMenuRenderer {
    private static final int GREEN = 0xFFA5FF67;
    private final Font font = Minecraft.getInstance().font;

    static Component label(String id) {
        return switch (id) {
            case "undo" -> Component.translatable("text.magicaland.paint.undo");
            case "close" -> Component.translatable("gui.close");
            default -> Component.translatable("text.magicaland.emote." + id);
        };
    }

    private static boolean active(String id) {
        return id.equals(EmoteClient.selectedExpression()) || id.equals(EmoteClient.selectedAction());
    }

    record Pointer(int x, int y, Cell hover, Cell armed, boolean dragging, long elapsed) {}

    void render(GuiGraphics g, int width, int height, Mode mode, int tab, EmoteBarLayout bar, int slide,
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
            Component hint = holding ? label("hint") : label("quick");
            if (mode == Mode.EDIT) {
                hint = armed == null ? label("editing") :
                        Component.translatable(dragging ? "text.magicaland.emote.drop" : "text.magicaland.emote.place", label(armed.id()));
            }
            if (hover != null && hover.kind() == Kind.SLOT) {
                if (dragging && armed.kind() == Kind.SLOT) hint = label("swap");
                else if (!dragging) hint = label(hover.id());
            }
            if (unavailable) hint = label("unavailable");
            message(g, hint, wheel.cx(), wheel.cy() + wheel.radius() + 9, wheel.cx() * 2 - 8, unavailable);
        }
        if (mode != Mode.QUICK) {
            g.pose().pushPose();
            g.pose().translate(slide, 0, 0);
            panel(g, bar);
            for (var cell : bar.cells()) {
                boolean over = cell == hover;
                switch (cell.kind()) {
                    case TAB -> tab(g, cell, over, tab == cell.index());
                    case ITEM -> icon(g, cell, over ? elapsed : -1, cell == armed);
                    default -> button(g, cell, over, cell.kind() != Kind.UNDO || palette.canUndo());
                }
            }
            g.pose().popPose();
            if (unavailable && mode == Mode.BAR) message(g, label("unavailable"), bar.panel().x() / 2, height / 2, bar.panel().x() - 12, true);
        }
        if (dragging && armed != null) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.fill(x - 18, y - 18, x + 18, y + 18, 0xDF1B1924);
            g.renderOutline(x - 18, y - 18, 36, 36, 0xFFFFDB74);
            EmoteIcons.draw(g, armed.id(), x - 15, y - 15, 30, -1);
            g.pose().popPose();
        } else if (hover != null && hover.kind() == Kind.ITEM) {
            g.renderTooltip(font, label(hover.id()), x, y);
        }
    }

    private void panel(GuiGraphics g, EmoteBarLayout bar) {
        Rect r = bar.panel();
        int y = r.y() + 23;
        g.fill(r.x(), y, r.right(), r.bottom(), 0xDA24222C);
        g.renderOutline(r.x(), y, r.width(), r.bottom() - y, 0xFF19181D);
        g.renderOutline(r.x() + 1, y + 1, r.width() - 2, r.bottom() - y - 2, 0x406F6B7A);
        for (var heading : bar.headings()) {
            Component title = label(heading.label());
            g.drawString(font, title, r.x() + 9, heading.y(), 0xFFEFECE8);
            int line = r.x() + 14 + font.width(title);
            g.fill(line, heading.y() + 4, r.right() - 9, heading.y() + 5, 0x50FFFFFF);
        }
    }

    private void tab(GuiGraphics g, Cell c, boolean over, boolean selected) {
        Rect r = c.rect();
        int bg = selected ? 0xFFC6C6C6 : over ? 0xFF717A9B : 0xFF45434A;
        g.fill(r.x(), r.y(), r.right(), r.bottom(), 0xFF19181D);
        g.fill(r.x() + 1, r.y() + 1, r.right() - 1, r.bottom() - 1, selected ? 0xFFFFFFFF : 0xFF918F93);
        g.fill(r.x() + 2, r.y() + 2, r.right() - 1, r.bottom() - 1, bg);
        Component text = label(c.id());
        int w = font.width(text), size = Math.min(17, r.width() - w - 6);
        if (size < 10) size = 0;
        int x = r.x() + (r.width() - size - w) / 2, y = r.y() + r.height() / 2;
        if (size > 0) EmoteIcons.drawTab(g, c.id(), x - 1, y - size / 2, size);
        g.drawString(font, text, x + size, y - 4, selected ? 0xFF25232B : 0xFFFFFFFF, !selected);
        if (over) g.renderOutline(r.x(), r.y(), r.width(), r.height(), 0xFFFFE397);
    }

    private void button(GuiGraphics g, Cell c, boolean over, boolean enabled) {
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
        Component text = label(c.id());
        if (c.kind() == Kind.EDIT && !EmoteKeys.wheel.isUnbound()) {
            var withKey = text.copy().append("  ").append(EmoteKeys.wheel.getTranslatedKeyMessage().copy().withColor(0xFFDB74));
            if (font.width(withKey) + 22 < r.width()) text = withKey;
        }
        if (c.kind() == Kind.EDIT || c.kind() == Kind.UNDO) {
            int x = cx - font.width(text) / 2 - 2;
            if (c.kind() == Kind.EDIT) PaintIcon.brush(g, x, cy);
            else PaintIcon.undo(g, x, cy, enabled);
            cx += 8;
        }
        g.drawCenteredString(font, text, cx, cy - 4, enabled ? -1 : 0xFFA8A8A8);
    }

    private void icon(GuiGraphics g, Cell c, long time, boolean armed) {
        Rect r = c.rect();
        boolean selected = active(c.id());
        if (time >= 0 || selected)
            EditorStyle.button(g, r.x(), r.y(), r.width(), r.height(), true, time >= 0, selected);
        if (armed) g.renderOutline(r.x(), r.y(), r.width(), r.height(), 0xFFFFD065);
        EmoteIcons.draw(g, c.id(), r.x() + 2, r.y() + 2, r.width() - 5, time);
        if (selected) g.drawString(font, "✓", r.right() - 10, r.bottom() - 10, GREEN);
    }

    private void slot(GuiGraphics g, Cell c, long time, boolean armed) {
        Rect r = c.rect();
        boolean over = time >= 0;
        EmoteWheelPixels.slot(g, r, over, armed || active(c.id()));
        Component text = label(c.id());
        int cx = r.x() + r.width() / 2;
        float scale = Math.min(1f, (r.width() - 6f) / Math.max(1, font.width(text)));
        boolean showText = r.height() >= 32 && scale >= .65f;
        int caption = showText ? (int) Math.ceil(font.lineHeight * scale) + 1 : 0;
        int size = r.height() - 6 - caption;
        if (over) size += 2;
        EmoteIcons.draw(g, c.id(), cx - size / 2, r.y() + (over ? 2 : 3), size, time);
        if (showText) {
            g.pose().pushPose();
            g.pose().translate(cx, r.bottom() - caption - 2, 0);
            g.pose().scale(scale, scale, 1);
            g.drawCenteredString(font, text, 0, 0, over ? 0xFFFFF1A7 : 0xFFFFFCF7);
            g.pose().popPose();
        }
    }

    private void center(GuiGraphics g, Cell c, boolean hover, boolean edit) {
        Rect r = c.rect();
        EditorStyle.button(g, r.x(), r.y(), r.width(), r.height(), true, hover, edit);
        int cx = r.x() + r.width() / 2;
        Component text = edit ? label("done") : Component.translatable("text.magicaland.config.button.edit");
        boolean showText = r.width() >= font.width(text) + 6 && r.height() >= 28;
        int y = r.y() + r.height() / 2 - (showText ? 5 : 0);
        if (edit) {
            g.pose().pushPose();
            g.pose().translate(cx, y, 0);
            g.pose().scale(1.6f, 1.6f, 1);
            g.drawCenteredString(font, "✓", 0, -4, GREEN);
            g.pose().popPose();
        } else PaintIcon.brush(g, cx, y);
        if (showText) g.drawCenteredString(font, text, cx, y + 9, -1);
    }

    private void message(GuiGraphics g, Component label, int cx, int y, int width, boolean error) {
        var lines = font.split(label, width - 8);
        int h = lines.size() * 10;
        width = Math.min(width, lines.stream().mapToInt(font::width).max().orElse(0) + 12);
        g.fill(cx - width / 2, y - 3, cx + width / 2, y + h + 2, 0xBE17141D);
        for (var line : lines) {
            g.drawCenteredString(font, line, cx, y, error ? 0xFFFFB998 : -1);
            y += 10;
        }
    }
}
