package top.elysianherd.magicaland.client.gui.widget;

import java.util.function.IntConsumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class HorizontalTabBar {
    @FunctionalInterface
    public interface LabelRenderer {
        void render(DrawContext context, TextRenderer renderer, Text label, int index,
                int left, int top, int cellWidth, int color);
    }

    private final Text[] labels;
    private int columns;
    private final int gap;
    private final int rowHeight;
    private int x;
    private int y;
    private int cellWidth;
    private int selected;
    private boolean inverted;
    private float indicatorX = -1;
    private float indicatorY = -1;
    private int indicatorColumns = -1;
    private int indicatorCellWidth = -1;

    public HorizontalTabBar(Text[] labels, int columns, int gap, int rowHeight) {
        this.labels = labels.clone();
        this.columns = Math.max(1, columns);
        this.gap = Math.max(0, gap);
        this.rowHeight = Math.max(1, rowHeight);
    }

    public void setColumns(int columns) {
        int next = Math.max(1, columns);
        if (this.columns != next) resetIndicator();
        this.columns = next;
    }

    public void setInverted(boolean inverted) {
        this.inverted = inverted;
    }

    public void init(int x, int y, int cellWidth, int selected) {
        this.x = x;
        this.y = y;
        this.cellWidth = Math.max(1, cellWidth);
        if (indicatorColumns != columns || indicatorCellWidth != this.cellWidth) {
            resetIndicator();
            indicatorColumns = columns;
            indicatorCellWidth = this.cellWidth;
        }
        setSelected(selected);
    }

    public void setSelected(int selected) {
        this.selected = Math.max(-1, Math.min(labels.length - 1, selected));
    }

    public void resetIndicator() {
        indicatorX = -1;
        indicatorY = -1;
    }

    public void render(DrawContext context, int mouseX, int mouseY, boolean enabled) {
        render(context, mouseX, mouseY, enabled, (draw, renderer, label, index, left, top, cellWidth, color) -> {
            int textX = left + (cellWidth - renderer.getWidth(label)) / 2;
            draw.drawText(renderer, label, textX, top + 6, color, false);
        });
    }

    public void render(DrawContext context, int mouseX, int mouseY, boolean enabled, LabelRenderer labelRenderer) {
        var textRenderer = MinecraftClient.getInstance().textRenderer;
        for (int i = 0; i < labels.length; i++) {
            int left = left(i);
            int top = top(i);
            boolean hovered = enabled && mouseX >= left && mouseX < left + cellWidth
                    && mouseY >= top && mouseY < top + rowHeight;
            int color = !enabled ? inverted ? 0xFF888888 : 0xFF555555
                    : i == selected ? inverted ? 0xFF343138 : 0xFFFFFFFF
                    : hovered ? inverted ? 0xFF45414A : 0xFFCCCCCC : inverted ? 0xFF514D55 : 0xFF777777;
            labelRenderer.render(context, textRenderer, labels[i], i, left, top, cellWidth, color);
        }

        if (selected < 0) return;
        float targetX = selected % columns * (cellWidth + gap) + cellWidth / 2f;
        float targetY = selected / columns * rowHeight + Math.min(20, rowHeight - 2);
        if (indicatorX < 0) {
            indicatorX = targetX;
            indicatorY = targetY;
        } else {
            indicatorX += (targetX - indicatorX) * 0.3f;
            indicatorY += (targetY - indicatorY) * 0.3f;
        }
        int width = textRenderer.getWidth(labels[selected]) + 8;
        int centerX = x + Math.round(indicatorX);
        int lineY = y + Math.round(indicatorY);
        context.fill(centerX - width / 2, lineY, centerX + width / 2, lineY + 2,
                inverted ? 0xFF343138 : 0xFFFFFFFF);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button, boolean enabled, IntConsumer onSelect) {
        if (button != 0 || !enabled) return false;
        int index = indexAt(mouseX, mouseY);
        if (index < 0) return false;
        setSelected(index);
        onSelect.accept(index);
        return true;
    }

    private int indexAt(double mouseX, double mouseY) {
        for (int i = 0; i < labels.length; i++) {
            int left = left(i);
            int top = top(i);
            if (mouseX >= left && mouseX < left + cellWidth
                    && mouseY >= top && mouseY < top + rowHeight) return i;
        }
        return -1;
    }

    private int left(int index) { return x + index % columns * (cellWidth + gap); }
    private int top(int index) { return y + index / columns * rowHeight; }

}
