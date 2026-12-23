package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.gui.widget.HorizontalTabBar;
import top.elysianherd.magicaland.client.render.ManePalette;
import top.elysianherd.magicaland.client.render.ManePalette.Part;

public final class ManePartTabs extends AbstractWidget {
    private final ModelConfig config;
    private final Part selected;
    private final HorizontalTabBar tabs;
    private final Consumer<Part> onSelect;

    public ManePartTabs(int x, int width, Part selected, ModelConfig config, HorizontalTabBar tabs,
            Consumer<Part> onSelect) {
        super(x, 0, width, 20, label(selected));
        this.config = config;
        this.selected = selected;
        this.tabs = tabs;
        this.onSelect = onSelect;
    }

    static Component label(Part part) {
        return Component.translatable("text.magicaland.customize.styles.part." + part.name().toLowerCase(java.util.Locale.ROOT));
    }

    @Override
    public void renderWidget(GuiGraphics draw, int mouseX, int mouseY, float delta) {
        initTabs();
        tabs.render(draw, mouseX, mouseY, active && visible,
                (context, font, title, index, left, top, cellWidth, color) -> {
            Part part = Part.values()[index];
            boolean chip = !ManePalette.linked(config, part) && cellWidth >= font.width(title) + 16;
            int textX = left + (cellWidth - font.width(title) + (chip ? 10 : 0)) / 2;
            if (chip) {
                context.fill(textX - 10, top + 6, textX - 3, top + 13, 0xFF343138);
                context.fill(textX - 9, top + 7, textX - 4, top + 12,
                        0xFF000000 | ManePalette.base(config, part));
            }
            context.drawString(font, title, textX, top + 6, color, false);
        });
    }

    private void initTabs() {
        tabs.init(getX(), getY(), Math.max(1, width / Part.values().length), selected.ordinal());
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        initTabs();
        return tabs.mouseClicked(x, y, button, active && visible, index -> {
            onSelect.accept(Part.values()[index]);
            playDownSound(Minecraft.getInstance().getSoundManager());
        });
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (!active || !visible || !isFocused()) return false;
        if (key != 262 && key != 263 && key != 257 && key != 335 && key != 32) return false;
        int next = key == 262 ? Math.min(2, selected.ordinal() + 1)
                : key == 263 ? Math.max(0, selected.ordinal() - 1) : selected.ordinal();
        onSelect.accept(Part.values()[next]);
        return true;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
        builder.add(NarratedElementType.TITLE, label(selected));
        builder.add(NarratedElementType.USAGE, Component.translatable("text.magicaland.customize.styles.part_hint"));
    }
}
