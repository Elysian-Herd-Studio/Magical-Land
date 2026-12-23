package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;
import top.elysianherd.magicaland.client.render.ManePalette;
import top.elysianherd.magicaland.client.render.ManePalette.Part;

public final class ManePartTabs extends AbstractWidget {
    private final ModelConfig config;
    private final Part selected;
    private final Consumer<Part> onSelect;

    public ManePartTabs(int x, int width, Part selected, ModelConfig config, Consumer<Part> onSelect) {
        super(x, 0, width, 20, label(selected));
        this.config = config;
        this.selected = selected;
        this.onSelect = onSelect;
    }

    static Component label(Part part) {
        return Component.translatable("text.magicaland.customize.styles.part." + part.name().toLowerCase(java.util.Locale.ROOT));
    }

    @Override
    public void renderWidget(GuiGraphics draw, int mouseX, int mouseY, float delta) {
        var font = Minecraft.getInstance().font;
        int y = getY();
        for (Part part : Part.values()) {
            int x = getX() + width * part.ordinal() / 3;
            int right = getX() + width * (part.ordinal() + 1) / 3;
            boolean over = isHovered() && mouseX >= x && mouseX < right;
            EditorStyle.tab(draw, x, y, right, over, selected == part);
            Component title = label(part);
            boolean chip = !ManePalette.linked(config, part) && right - x >= font.width(title) + 16;
            int textX = (x + right - font.width(title) + (chip ? 10 : 0)) / 2;
            if (chip) {
                draw.fill(textX - 10, y + 6, textX - 3, y + 13, 0xFF343138);
                draw.fill(textX - 9, y + 7, textX - 4, y + 12, 0xFF000000 | ManePalette.base(config, part));
            }
            draw.drawString(font, title, textX, y + 5, 0xFF343138, false);
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (!active || !visible || button != 0 || !clicked(x, y)) return false;
        int index = x < getX() + width / 3 ? 0 : x < getX() + width * 2 / 3 ? 1 : 2;
        onSelect.accept(Part.values()[index]);
        playDownSound(Minecraft.getInstance().getSoundManager());
        return true;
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
