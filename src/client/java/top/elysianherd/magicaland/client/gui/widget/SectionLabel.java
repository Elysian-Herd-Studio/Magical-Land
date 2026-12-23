package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

public class SectionLabel extends AbstractWidget {
    public SectionLabel(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
        this.active = false;
    }

    @Override
    public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        draw(context, getMessage(), getX() + 2, getY() + height / 2 - 4, getX() + width);
    }

    public static void draw(GuiGraphics context, Component title, int x, int y, int right) {
        var font = Minecraft.getInstance().font;
        String label = font.plainSubstrByWidth(title.getString(), right - x - 2);
        context.drawString(font, label, x, y, 0xFF373737, false);
        int line = x + font.width(label) + 6;
        if (line < right) {
            context.fill(line, y + 4, right, y + 5, 0xFF898989);
            context.fill(line, y + 5, right, y + 6, 0xFFE6E6E6);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
        this.defaultButtonNarrationText(builder);
    }
}
