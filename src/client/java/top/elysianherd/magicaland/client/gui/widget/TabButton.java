package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class TabButton extends AbstractButton {
    private final Consumer<TabButton> onPress;

    public TabButton(int x, int y, int width, int height, Component message, boolean isSelected,
            Consumer<TabButton> onPress) {
        super(x, y, width, height, message);
        this.onPress = onPress;
        this.active = !isSelected;
    }

    @Override
    public void onPress() {
        if (this.onPress != null) {
            this.onPress.accept(this);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
        this.defaultButtonNarrationText(builder);
    }

    @Override
    public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        boolean hovered = this.isHovered();
        boolean isSelected = !this.active;

        int textColor = isSelected ? 0xFFFFFFFF : (hovered ? 0xFFDDDDDD : 0xFFAAAAAA);

        int textX = this.getX() + 8;

        context.drawString(Minecraft.getInstance().font, this.getMessage(),
                textX, this.getY() + (this.height - 8) / 2, textColor);
    }
}
