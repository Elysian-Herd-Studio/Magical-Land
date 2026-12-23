package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.ElementListWidget;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SettingsList extends ElementListWidget<SettingsList.Entry> {
    private record Dropdown(DropdownAnimation animation, int first, int end) {}

    private final List<Dropdown> dropdowns = new ArrayList<>();
    private double targetScrollAmount = 0.0;
    private boolean isDraggingScrollbar = false;
    private boolean focusRedirected;
    private final int originalTop;
    private final int originalBottom;
    private Map<Toggle.AnimationId, Float> toggleAnimations = Map.of();
    private final Map<String, Integer> toggleOccurrences = new HashMap<>();

    public SettingsList(MinecraftClient minecraftClient, int width, int height, int top, int bottom,
            int itemHeight) {
        super(minecraftClient, width, height, top, bottom, itemHeight);
        this.originalTop = top;
        this.originalBottom = bottom;
        this.setRenderBackground(false);
        this.setRenderHorizontalShadows(false);
    }

    public void centerIfShort() {
        int totalHeight = this.getMaxPosition();
        int availableHeight = this.originalBottom - this.originalTop;
        if (totalHeight < availableHeight) {
            int padding = (availableHeight - totalHeight) / 2;
            this.top = this.originalTop + padding;
            this.bottom = this.originalBottom - padding;
        } else {
            this.top = this.originalTop;
            this.bottom = this.originalBottom;
        }
    }

    @Override
    public int getMaxScroll() {
        return Math.max(0, this.getMaxPosition() - (this.originalBottom - this.originalTop - 4));
    }

    public enum Alignment {
        CENTER,
        RIGHT
    }

    public void addWidget(ClickableWidget widget) {
        prepareAnimation(widget);
        this.addEntry(new Entry(widget, this, Alignment.CENTER));
    }

    public void addWidget(ClickableWidget widget, Alignment alignment) {
        prepareAnimation(widget);
        this.addEntry(new Entry(widget, this, alignment));
    }

    public void addDropdown(DropdownAnimation animation, Runnable addRows) {
        int first = children().size();
        addRows.run();
        Dropdown dropdown = new Dropdown(animation, first, children().size());
        for (int i = first; i < dropdown.end; i++) children().get(i).dropdown = animation;
        dropdowns.add(dropdown);
        updateDropdown(dropdown);
    }

    private void updateDropdown(Dropdown dropdown) {
        int height = 0;
        for (int i = dropdown.first; i < dropdown.end; i++) height += fullRowHeight(i);
        int remaining = Math.round(height * dropdown.animation.progress());
        for (int i = dropdown.first; i < dropdown.end; i++) {
            Entry entry = children().get(i);
            int full = fullRowHeight(i);
            entry.visibleHeight = Math.min(full, Math.max(0, remaining));
            if (!dropdown.animation.isOpen()) {
                if (entry.getFocused() != null) entry.setFocused(null);
                if (entry == getFocused()) setFocused(null);
            }
            remaining -= full;
        }
    }

    private void prepareAnimation(ClickableWidget widget) {
        if (widget instanceof Toggle toggle) {
            String key = toggle.animationKey();
            int occurrence = toggleOccurrences.merge(key, 1, Integer::sum) - 1;
            Float position = toggleAnimations.get(new Toggle.AnimationId(key, occurrence));
            if (position != null) toggle.restoreAnimationPosition(position);
        }
    }

    public Map<Toggle.AnimationId, Float> captureToggleAnimations() {
        Map<Toggle.AnimationId, Float> positions = new HashMap<>();
        Map<String, Integer> occurrences = new HashMap<>();
        for (Entry entry : children()) {
            if (!(entry.widget instanceof Toggle toggle)) continue;
            String key = toggle.animationKey();
            int occurrence = occurrences.merge(key, 1, Integer::sum) - 1;
            positions.put(new Toggle.AnimationId(key, occurrence), toggle.animationPosition());
        }
        return Map.copyOf(positions);
    }

    public void setToggleAnimations(Map<Toggle.AnimationId, Float> animations) {
        toggleAnimations = Map.copyOf(animations);
        toggleOccurrences.clear();
    }

    private int fullRowHeight(int index) {
        return Math.max(itemHeight, children().get(index).widget.getHeight() + 4);
    }

    private int rowHeight(int index) {
        Entry entry = children().get(index);
        return entry.dropdown == null ? fullRowHeight(index) : entry.visibleHeight;
    }

    private int rowOffset(int index) {
        int offset = headerHeight;
        for (int i = 0; i < index; i++) offset += rowHeight(i);
        return offset;
    }

    @Override
    protected int getMaxPosition() { return rowOffset(children().size()); }

    @Override
    protected int getRowTop(int index) { return top + 4 - (int) getScrollAmount() + rowOffset(index); }

    @Override
    protected int getRowBottom(int index) { return getRowTop(index) + rowHeight(index); }

    public void ensureWidgetAreaVisible(ClickableWidget widget, int localTop, int localBottom) {
        for (int i = 0; i < children().size(); i++) if (children().get(i).widget == widget) {
            int rowY = getRowTop(i);
            double target = getScrollAmount();
            if (rowY + localTop < top + 4) target += rowY + localTop - top - 4;
            else if (rowY + localBottom > bottom - 4) target += rowY + localBottom - bottom + 4;
            restoreScrollAmount(target);
            return;
        }
    }

    public void focusWidget(ClickableWidget widget) {
        for (Entry entry : children()) {
            if (entry.widget != widget) continue;
            Entry previous = getFocused();
            if (previous != null && previous != entry) previous.setFocused(null);
            entry.setFocused(widget);
            setFocused(entry);
            focusRedirected = true;
            return;
        }
    }

    @Override
    protected void ensureVisible(Entry entry) {
        // 大型缩略图池自行定位选中卡片，不把整池反复拉回顶部。
        if (entry.widget.getHeight() <= itemHeight)
            ensureWidgetAreaVisible(entry.widget, 0, entry.widget.getHeight());
    }

    @Override
    protected void centerScrollOn(Entry entry) {
        int index = children().indexOf(entry);
        if (index >= 0) restoreScrollAmount(rowOffset(index) - (bottom - top - rowHeight(index)) / 2.0);
    }

    @Override
    protected void renderList(DrawContext context, int mouseX, int mouseY, float delta) {
        int rowY = getRowTop(0);
        for (int i = 0; i < children().size(); i++) {
            if (rowY >= bottom) break;
            int height = rowHeight(i);
            if (height > 0 && rowY + height > top) {
                children().get(i).render(context, i, rowY, getRowLeft(), getRowWidth(), height - 4,
                        mouseX, mouseY, isMouseOver(mouseX, mouseY) && mouseY >= rowY && mouseY < rowY + height, delta);
            }
            rowY += height;
        }
    }

    public void restoreScrollAmount(double amount) {
        this.setScrollAmount(amount);
        this.targetScrollAmount = this.getScrollAmount();
    }

    @Override
    public int getRowWidth() {
        return this.width - 20;
    }

    @Override
    protected int getScrollbarPositionX() {
        return this.left + this.width - 6;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        for (Dropdown dropdown : dropdowns) updateDropdown(dropdown);
        this.targetScrollAmount = net.minecraft.util.math.MathHelper.clamp(this.targetScrollAmount, 0.0,
                this.getMaxScroll());
        if (Math.abs(this.targetScrollAmount - this.getScrollAmount()) > 0.1) {
            double newScroll = net.minecraft.util.math.MathHelper.lerp(0.3, this.getScrollAmount(),
                    this.targetScrollAmount);
            this.setScrollAmount(newScroll);
        } else {
            this.setScrollAmount(this.targetScrollAmount);
        }

        context.getMatrices().push();
        try {
            this.renderList(context, mouseX, mouseY, delta);
        } finally {
            context.getMatrices().pop();
        }

        int maxScroll = this.getMaxScroll();
        if (maxScroll > 0) {
            int i = this.getScrollbarPositionX();
            int j = (int) ((float) (this.bottom - this.top) * (float) (this.bottom - this.top)
                    / (float) this.getMaxPosition());
            j = net.minecraft.util.math.MathHelper.clamp(j, 32, this.bottom - this.top - 8);
            int k = (int) this.getScrollAmount() * (this.bottom - this.top - j) / maxScroll + this.top;
            if (k < this.top) {
                k = this.top;
            }
            context.fill(i, top, i + 6, bottom, 0xFF474747);
            context.fill(i, k, i + 6, k + j, 0xFF222222);
            context.fill(i + 1, k + 1, i + 5, k + j - 1, 0xFFEBEBEB);
            context.fill(i + 2, k + 2, i + 5, k + j - 1, 0xFF989898);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.updateScrollingState(mouseX, mouseY, button);
        if (this.isMouseOver(mouseX, mouseY)) {
            int i = this.getScrollbarPositionX();
            if (button == 0 && mouseX >= (double) i && mouseX <= (double) (i + 6)) {
                this.isDraggingScrollbar = true;
                return true;
            }
        }
        if (!isMouseOver(mouseX, mouseY)) return false;
        int rowY = getRowTop(0);
        for (int index = 0; index < children().size() && mouseY >= rowY; index++) {
            int height = rowHeight(index);
            if (mouseY >= rowY + height) {
                rowY += height;
                continue;
            }
            Entry entry = children().get(index);
            if (!entry.isInteractive()) return false;
            entry.position(getRowLeft(), rowY, getRowWidth());
            focusRedirected = false;
            if (entry.mouseClicked(mouseX, mouseY, button)) {
                if (focusRedirected) {
                    if (getFocused() != entry) entry.setFocused(null);
                } else {
                    setFocused(entry);
                }
                if (button == 0) setDragging(true);
                return true;
            }
            return false;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.isDraggingScrollbar = false;
            setDragging(false);
        }
        Entry entry = getFocused();
        return entry != null && entry.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (!isMouseOver(mouseX, mouseY) || this.getMaxScroll() <= 0) {
            return false;
        }
        this.targetScrollAmount = net.minecraft.util.math.MathHelper
                .clamp(this.targetScrollAmount - amount * this.itemHeight, 0.0, this.getMaxScroll());
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (this.isDraggingScrollbar) {
            int maxScroll = this.getMaxScroll();
            if (maxScroll > 0) {
                int j = (int) ((float) (this.bottom - this.top) * (float) (this.bottom - this.top)
                        / (float) this.getMaxPosition());
                j = net.minecraft.util.math.MathHelper.clamp(j, 32, this.bottom - this.top - 8);
                double d = Math.max(1.0, maxScroll / (double) (this.bottom - this.top - j));
                this.targetScrollAmount = net.minecraft.util.math.MathHelper.clamp(this.targetScrollAmount + deltaY * d,
                        0.0, maxScroll);
                this.setScrollAmount(this.targetScrollAmount);
                return true;
            }
        }
        
        Element focused = this.getFocused();
        if (focused instanceof Entry entry) {
            if (!entry.isInteractive()) return false;
            if (entry.widget.mouseDragged(mouseX, mouseY, button, deltaX, deltaY)) {
                return true;
            }
        } else if (focused != null && focused.mouseDragged(mouseX, mouseY, button, deltaX, deltaY)) {
            return true;
        }

        boolean result = super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        this.targetScrollAmount = this.getScrollAmount();
        return result;
    }

    public static class Entry extends ElementListWidget.Entry<Entry> {
        public final ClickableWidget widget;
        private final SettingsList parent;
        private final Alignment alignment;
        private DropdownAnimation dropdown;
        private int visibleHeight;

        public Entry(ClickableWidget widget, SettingsList parent) {
            this(widget, parent, Alignment.CENTER);
        }

        public Entry(ClickableWidget widget, SettingsList parent, Alignment alignment) {
            this.widget = widget;
            this.parent = parent;
            this.alignment = alignment;
        }

        public boolean isInteractive() {
            return dropdown == null || dropdown.isOpen() && visibleHeight >= widget.getHeight();
        }

        @Override
        public List<? extends Element> children() {
            return isInteractive() ? Collections.singletonList(widget) : Collections.emptyList();
        }

        @Override
        public List<? extends Selectable> selectableChildren() {
            return isInteractive() ? Collections.singletonList(widget) : Collections.emptyList();
        }

        private void position(int x, int y, int entryWidth) {
            widget.setX(alignment == Alignment.RIGHT ? x + entryWidth - widget.getWidth()
                    : x + (entryWidth - widget.getWidth()) / 2);
            widget.setY(y);
        }

        @Override
        public boolean isMouseOver(double x, double y) {
            return isInteractive() && parent.isMouseOver(x, y) && widget.isMouseOver(x, y);
        }

        @Override
        public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight, int mouseX,
                int mouseY, boolean hovered, float tickDelta) {
            position(x, y, entryWidth);
            boolean clip = dropdown != null && visibleHeight < widget.getHeight();
            boolean interactive = isInteractive();
            if (clip) EditorStyle.enablePanelScissor(context, x, y, x + entryWidth, y + visibleHeight);
            try {
                widget.render(context, interactive ? mouseX : -1, interactive ? mouseY : -1, tickDelta);
            } finally {
                if (clip) context.disableScissor();
            }
        }
    }
}
