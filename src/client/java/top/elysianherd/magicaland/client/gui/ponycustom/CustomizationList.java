package top.elysianherd.magicaland.client.gui.ponycustom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.Util;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;
import top.elysianherd.magicaland.client.gui.widget.SettingsList;

public final class CustomizationList extends SettingsList {
    private final CustomizationLayout.Rect bounds;
    private ColorPicker pressed, hovered;
    private double pressX, pressY;
    private String dragColor, copied;
    private long hoverSince, copiedUntil;

    public CustomizationList(Minecraft client, CustomizationLayout.Rect bounds) {
        super(client, bounds.width(), bounds.y() + 4, bounds.bottom() - 4, 24);
        this.bounds = bounds;
        setX(bounds.x());
    }

    @Override public int getRowLeft() { return getX() + 6; }
    @Override protected int getScrollbarPosition() { return getX() + width - 10; }

    @Override
    public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        for (Entry entry : children()) {
            if (entry.widget instanceof ColorPicker picker) picker.setExternalOverlay(true);
            if (entry.widget instanceof StyleGridWidget grid) grid.setViewport(bounds.y(), bounds.bottom());
            if (entry.widget instanceof PixelCanvasWidget canvas) canvas.setViewport(bounds.y(), bounds.bottom());
        }
        EditorStyle.enablePanelScissor(context, bounds.x(), getY(), bounds.right(), getBottom());
        try {
            super.renderWidget(context, dragColor == null ? mouseX : -1, mouseY, delta);
        } finally {
            context.disableScissor();
        }
    }

    private ColorPicker swatchAt(double x, double y) {
        if (!bounds.contains(x, y) || y < getY() || y >= getBottom() || ColorPicker.openPicker != null) return null;
        for (int i = 0; i < children().size(); i++) {
            Entry entry = children().get(i);
            if (!entry.isInteractive()) continue;
            var widget = entry.widget;
            int rowY = getRowTop(i);
            if (rowY > y) break;
            if (y >= rowY + widget.getHeight() || widget.getY() != rowY) continue;
            if (widget instanceof ManeColorRow row) return row.swatchAt(x, y);
            if (widget instanceof ColorPicker picker && picker.overSwatch(x, y)) return picker;
            return null;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (!bounds.contains(x, y)) return false;
        ColorPicker swatch = swatchAt(x, y);
        if (swatch != null && button == 1) {
            copied = swatch.swatchColor(y);
            Minecraft.getInstance().keyboardHandler.setClipboard(copied);
            copiedUntil = Util.getMillis() + 1200;
            hovered = swatch;
            return true;
        }
        if (swatch != null && button == 0) {
            restoreScrollAmount(getScrollAmount());
            pressed = swatch;
            pressX = x;
            pressY = y;
            return true;
        }
        return clickWidget(x, y, button);
    }

    private boolean clickWidget(double x, double y, int button) {
        boolean clicked = super.mouseClicked(x, y, button);
        if (clicked && ColorPicker.openPicker != null && getFocused() != null) {
            var widget = getFocused().widget;
            ensureWidgetAreaVisible(widget, 0, widget.getHeight());
        }
        return clicked;
    }

    public boolean swatchPressed() { return pressed != null; }

    public void cancelSwatch() {
        pressed = null;
        dragColor = null;
    }

    private void startDrag(double x, double y) {
        if (dragColor == null && Math.hypot(x - pressX, y - pressY) >= 3) dragColor = pressed.swatchColor(pressY);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (button != 0 || pressed == null) return super.mouseDragged(x, y, button, dx, dy);
        startDrag(x, y);
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (button != 0 || pressed == null) return super.mouseReleased(x, y, button);
        startDrag(x, y);
        ColorPicker target = swatchAt(x, y);
        ColorPicker source = pressed;
        String color = dragColor;
        cancelSwatch();
        if (color == null && target == source) {
            clickWidget(pressX, pressY, button);
            super.mouseReleased(x, y, button);
        } else if (color != null && target != null && target != source && !target.isLocked()) {
            target.applySwatch(color);
        }
        return true;
    }

    public void renderSwatchOverlay(GuiGraphics draw, int x, int y) {
        ColorPicker target = swatchAt(x, y);
        long now = Util.getMillis();
        if (target != hovered) {
            hovered = target;
            hoverSince = now;
            copiedUntil = 0;
        }
        if (dragColor != null) {
            boolean allowed = target != null && target != pressed && !target.isLocked();
            draw.pose().pushPose();
            draw.pose().translate(0, 0, 400);
            if (allowed) {
                EditorStyle.enablePanelScissor(draw, bounds.x(), getY(), bounds.right(), getBottom());
                target.outlineSwatch(draw, 0xFFFFD234);
                draw.disableScissor();
            }
            int rgb = Integer.parseInt(dragColor.substring(1), 16);
            draw.fill(x + 5, y + 5, x + 23, y + 19, 0xFF222222);
            draw.fill(x + 7, y + 7, x + 21, y + 17, 0xFF000000 | rgb);
            draw.renderOutline(x + 5, y + 5, 18, 14, allowed ? 0xFFFFD234 : 0xFFFFFFFF);
            draw.pose().popPose();
        } else if (target != null && pressed == null) {
            var client = Minecraft.getInstance();
            if (now >= copiedUntil && (target.isLocked() || now - hoverSince < 650)) return;
            Component hint = now < copiedUntil ? Component.translatable("text.magicaland.color.copied", copied)
                    : Component.translatable("text.magicaland.color.swatch_hint");
            client.screen.setTooltipForNextRenderPass(client.font.split(hint, 170));
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double amount) {
        if (!bounds.contains(x, y) || ColorPicker.openPicker != null || pressed != null && dragColor == null) return false;
        return super.mouseScrolled(x, y, horizontal, amount);
    }
}
