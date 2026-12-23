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
        if (this.alpha < 0.05f) return;
        if (EditorStyle.inEditor()) {
            var font = Minecraft.getInstance().font;
            int y = getY() + height / 2;
            String label = font.plainSubstrByWidth(getMessage().getString(), width - 4);
            context.drawString(font, label, getX() + 2, y - 4, 0xFF373737, false);
            int line = getX() + font.width(label) + 8;
            if (line < getX() + width) {
                context.fill(line, y, getX() + width, y + 1, 0xFF898989);
                context.fill(line, y + 1, getX() + width, y + 2, 0xFFE6E6E6);
            }
            return;
        }
        int combinedAlpha = (int) (136 * this.alpha);
        if (combinedAlpha < 5) return;
        int textColor = (combinedAlpha << 24) | 0xFFFFFF;
        context.drawString(Minecraft.getInstance().font, this.getMessage(),
                this.getX() + 6, this.getY() + (this.height - 8) / 2, textColor);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
        this.defaultButtonNarrationText(builder);
    }
}
