package top.elysianherd.magicaland.client.gui.ponymanager;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.client.gui.ponycustom.PonyStyleThumbnails;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;

public final class ModelGridWidget extends ClickableWidget {
    public record ModelEntry(String key, String name, ModelConfig preview, Text badge) {
        public ModelEntry(String name, ModelConfig preview) { this(name, name, preview, null); }
    }

    private final List<ModelEntry> models;
    private final ModelGridLayout layout;
    private final Supplier<String> selectedName;
    private final Consumer<String> onSelect;
    private final Supplier<String> activeKey;
    private final Runnable onCreate;
    private final Runnable onActivate;
    private int lastClick = -1;
    private long lastClickTime;
    private int cursor;
    private double scroll;
    private boolean draggingScrollbar;
    private double scrollbarOffset;

    public ModelGridWidget(Rect bounds, List<ModelEntry> models, Supplier<String> selectedName,
            Consumer<String> onSelect, Supplier<String> activeKey, Runnable onCreate, Runnable onActivate) {
        super(bounds.x(), bounds.y(), bounds.width(), bounds.height(), text("models"));
        this.models = List.copyOf(models);
        int count = models.size() + (onCreate == null ? 0 : 1);
        int width = bounds.width() - 6, height = bounds.height() - 6;
        ModelGridLayout grid = ModelGridLayout.of(width, height, count);
        this.layout = grid.height() <= height ? grid : ModelGridLayout.of(width - 6, height, count);
        this.selectedName = selectedName;
        this.onSelect = onSelect;
        this.activeKey = activeKey;
        this.onCreate = onCreate;
        this.onActivate = onActivate;
        cursor = Math.max(0, selectedIndex());
        revealCursor();
    }

    public double getScrollAmount() { return scroll; }
    public void restoreScrollAmount(double amount) { scroll = Math.max(0, Math.min(maxScroll(), amount)); }
    private double maxScroll() { return Math.max(0, layout.height() - (getHeight() - 6)); }

    private int selectedIndex() {
        String selected = selectedName.get();
        for (int i = 0; i < models.size(); i++) if (models.get(i).key().equals(selected)) return i;
        return -1;
    }

    private int indexAt(double x, double y) {
        if (y < getY() + 3 || y >= getY() + getHeight() - 3) return -1;
        return layout.indexAt(x - getX() - 3, y - getY() - 3 + (int) scroll);
    }

    private static void card(DrawContext draw, int x, int y, int w, int h, boolean selected, boolean hover) {
        int right = x + w, bottom = y + h;
        draw.fill(x, y, right, bottom, 0xFF322F33);
        draw.fill(x + 1, y + 1, right - 2, bottom - 2, 0xFF817F81);
        draw.fill(x + 2, y + 2, right - 2, bottom - 2,
                selected ? 0xFF464345 : hover ? 0xFF6D6765 : 0xFF595659);
        if (selected || hover) draw.drawBorder(x + 1, y + 1, w - 2, h - 2, 0xFFFFE28B);
        if (selected) draw.drawBorder(x + 2, y + 2, w - 4, h - 4, 0xFFFFE28B);
    }

    private static void plus(DrawContext draw, int x, int y, int arm) {
        draw.fill(x - arm - 2, y - 4, x + arm + 2, y + 4, 0xFF282232);
        draw.fill(x - 4, y - arm - 2, x + 4, y + arm + 2, 0xFF282232);
        draw.fill(x - arm, y - 2, x + arm, y + 2, 0xFFFFF7E0);
        draw.fill(x - 2, y - arm, x + 2, y + arm, 0xFFFFF7E0);
    }

    private static void badge(DrawContext draw, TextRenderer font, Text label, int x, int y, int width) {
        if (label.getContent() instanceof TranslatableTextContent translation) {
            String key = translation.getKey();
            if (key.equals("text.magicaland.mglskin.public") || key.equals("text.magicaland.mglskin.private")) {
                EditorStyle.lock(draw, x + width - 9, y + 10, key.equals("text.magicaland.mglskin.private"));
                return;
            }
        }
        if (label.getString().isBlank()) return;
        String value = font.trimToWidth(label.getString(), width - 12);
        int left = x + width - font.getWidth(value) - 6;
        draw.fill(left - 2, y + 3, x + width - 3, y + 14, 0xBB1F1B21);
        draw.drawTextWithShadow(font, value, left, y + 4, 0xFFEEEEEE);
    }

    @Override
    public void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
        var font = MinecraftClient.getInstance().textRenderer;
        int hovered = active ? indexAt(mouseX, mouseY) : -1;
        int selected = selectedIndex();
        String applied = activeKey == null ? null : activeKey.get();
        int w = layout.cardWidth(), h = layout.cardHeight();
        int top = getY() + 3, bottom = getY() + getHeight() - 3;
        context.enableScissor(getX(), top, getX() + getWidth(), bottom);
        try {
            int first = (int) scroll / layout.rowHeight() * layout.columns();
            for (int i = first; i < layout.count(); i++) {
                int x = getX() + 3 + layout.x(i);
                int y = top + layout.y(i) - (int) scroll;
                if (y >= bottom) break;
                if (y + h <= top) continue;
                boolean hover = i == hovered || active && isFocused() && i == cursor;
                card(context, x, y, w, h, i == selected, hover);
                int color = i == selected || hover ? 0xFFFFE28B : 0xFFFFFFFF;
                if (i == models.size()) {
                    plus(context, x + w / 2, y + (h - 12) / 2, Math.min(16, Math.min(w, h - 16) / 4));
                    context.drawCenteredTextWithShadow(font, text("create"), x + w / 2, y + h - 12, color);
                    continue;
                }
                ModelEntry model = models.get(i);
                if (model.preview() != null) {
                    PonyStyleThumbnails.renderModel(context, model.preview(), x + 3, y + 3, w - 6, h - 17);
                } else {
                    color = 0xFFFF9999;
                    context.drawCenteredTextWithShadow(font, "!", x + w / 2, y + h / 2 - 10, color);
                }
                if (model.key().equals(applied))
                    context.drawTextWithShadow(font, "✓", x + w - 13, y + 4, 0xFFA5FF67);
                else if (model.badge() != null) badge(context, font, model.badge(), x, y, w);
                context.drawCenteredTextWithShadow(font, font.trimToWidth(model.name(), w - 8),
                        x + w / 2, y + h - 12, color);
            }
        } finally {
            context.disableScissor();
        }
        if (layout.count() == 0) context.drawCenteredTextWithShadow(font, text("empty"),
                getX() + getWidth() / 2, getY() + getHeight() / 2 - 4, 0xFFAAAAAA);
        if (maxScroll() > 0) {
            int left = getX() + getWidth() - 6;
            context.fill(left, top, left + 3, bottom, 0xFF858285);
            int thumb = scrollbarTop();
            context.fill(left, thumb, left + 3, thumb + scrollbarHeight(), 0xFF363438);
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int previous = lastClick;
        lastClick = -1;
        if (!active || !visible || button != 0 || !isMouseOver(x, y)) return false;
        draggingScrollbar = false;
        if (maxScroll() > 0 && x >= getX() + getWidth() - 9) {
            draggingScrollbar = true;
            int top = scrollbarTop();
            scrollbarOffset = y >= top && y < top + scrollbarHeight() ? y - top : scrollbarHeight() / 2.0;
            dragScrollbar(y);
            return true;
        }
        int index = indexAt(x, y);
        if (index < 0) return false;
        cursor = index;
        long now = net.minecraft.util.Util.getMeasuringTimeMs();
        if (index < models.size() && previous == index && now - lastClickTime <= 300
                && index == selectedIndex() && models.get(index).preview() != null) {
            onActivate.run();
            playDownSound(MinecraftClient.getInstance().getSoundManager());
            return true;
        }
        choose();
        if (index < models.size()) {
            lastClick = index;
            lastClickTime = now;
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double amount) {
        lastClick = -1;
        if (!active || !visible || !isMouseOver(x, y)) return false;
        restoreScrollAmount(scroll - amount * 28);
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (button != 0 || !draggingScrollbar) return false;
        dragScrollbar(y);
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (button != 0 || !draggingScrollbar) return false;
        draggingScrollbar = false;
        return true;
    }

    private int scrollbarHeight() {
        int track = getHeight() - 6;
        return Math.min(track, Math.max(12, track * track / Math.max(1, layout.height())));
    }

    private int scrollbarTop() {
        return getY() + 3 + (int) ((getHeight() - 6 - scrollbarHeight()) * scroll / Math.max(1, maxScroll()));
    }

    private void dragScrollbar(double y) {
        int travel = getHeight() - 6 - scrollbarHeight();
        restoreScrollAmount((y - getY() - 3 - scrollbarOffset) / Math.max(1, travel) * maxScroll());
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        lastClick = -1;
        if (!active || !visible || !isFocused() || layout.count() == 0) return false;
        if (key == 257 || key == 335 || key == 32) { choose(); return true; }
        if (key != 262 && key != 263 && key != 264 && key != 265 && key != 268 && key != 269) return false;
        cursor = layout.move(cursor, key);
        revealCursor();
        return true;
    }

    private void choose() {
        if (cursor < 0 || cursor >= layout.count()) return;
        if (cursor == models.size()) onCreate.run();
        else onSelect.accept(models.get(cursor).key());
        playDownSound(MinecraftClient.getInstance().getSoundManager());
    }

    private void revealCursor() {
        if (layout.count() == 0) return;
        int top = layout.y(cursor);
        if (top < scroll) restoreScrollAmount(top);
        else if (top + layout.cardHeight() > scroll + getHeight() - 6)
            restoreScrollAmount(top + layout.cardHeight() - getHeight() + 6);
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused) lastClick = -1;
        if (focused && !draggingScrollbar) revealCursor();
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        if (cursor < models.size()) {
            ModelEntry model = models.get(cursor);
            Text label = Text.literal(model.name());
            if (model.badge() != null) label = label.copy().append(" · ").append(model.badge());
            builder.put(NarrationPart.TITLE, label);
        } else if (onCreate != null) builder.put(NarrationPart.TITLE, text("create"));
        builder.put(NarrationPart.USAGE, text(activeKey == null ? "import_hint" : "select_hint"));
    }

    private static Text text(String key) { return Text.translatable("text.magicaland.pony_manager." + key); }
}
