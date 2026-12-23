package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public final class SettingsTextField extends EditBox {
    private boolean expanded;
    private float currentAlpha = 0.15f;

    public SettingsTextField(int x, int y, int width, int height, Component message) {
        super(Minecraft.getInstance().font, x, y, width, height, message);
        setBordered(false);
    }

    public boolean isExpanded() {
        return expanded;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!expanded && active && visible && button == 0 && isMouseOver(mouseX, mouseY)) {
            expanded = true;
            setBordered(true);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (expanded && keyCode == 256) {
            expanded = false;
            setBordered(false);
            setFocused(false);
            return true;
        }
        if (expanded && keyCode == 257) {
            expanded = false;
            setBordered(false);
            setFocused(false);
            return true;
        }
        return expanded && super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        if (expanded) {
            super.renderWidget(context, mouseX, mouseY, delta);
            return;
        }

        float targetAlpha = !active || isHovered() ? 0.35f : 0.15f;
        if (currentAlpha < targetAlpha) currentAlpha = Math.min(targetAlpha, currentAlpha + 0.05f);
        else if (currentAlpha > targetAlpha) currentAlpha = Math.max(targetAlpha, currentAlpha - 0.05f);
        float buttonAlpha = this.alpha;
        if (!active) buttonAlpha *= 0.4f;
        int backgroundAlpha = (int) (currentAlpha * buttonAlpha * 255);
        int textAlpha = (int) (buttonAlpha * 255);
        if (backgroundAlpha <= 0 || textAlpha <= 0) return;
        int backgroundColor = (backgroundAlpha << 24) | 0xFFFFFF;
        int textColor = (textAlpha << 24) | 0xFFFFFF;
        fillRoundedRect(context, getX(), getY(), width, height, backgroundColor);

        var renderer = Minecraft.getInstance().font;
        int textY = getY() + (height - 8) / 2;
        context.drawString(renderer, getMessage(), getX() + 6, textY, textColor);
        String value = getValue().isBlank() ? "-" : getValue();
        String clipped = renderer.plainSubstrByWidth(value, Math.max(16, width / 2));
        int valueWidth = renderer.width(clipped);
        context.drawString(renderer, clipped, getX() + width - valueWidth - 6, textY, textColor);
    }

    private static void fillRoundedRect(GuiGraphics context, int x, int y, int width, int height, int color) {
        int right = x + width;
        int bottom = y + height;
        context.fill(x + 2, y, right - 2, y + 1, color);
        context.fill(x + 1, y + 1, right - 1, y + 2, color);
        context.fill(x, y + 2, right, bottom - 2, color);
        context.fill(x + 1, bottom - 2, right - 1, bottom - 1, color);
        context.fill(x + 2, bottom - 1, right - 2, bottom, color);
    }
}
