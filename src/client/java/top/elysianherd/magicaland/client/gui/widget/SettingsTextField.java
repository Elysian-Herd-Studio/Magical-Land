package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class SettingsTextField extends EditBox {
    private final Runnable apply;
    private Component hint;
    private Component error;
    private String invalidValue;

    public SettingsTextField(int x, int width, Component message, Runnable apply) {
        super(Minecraft.getInstance().font, x, 0, width, 20, message);
        this.apply = apply;
        setResponder(value -> {
            if (error != null && !value.equals(invalidValue)) {
                error = null;
                invalidValue = null;
            }
        });
    }

    public void selectText(String value) {
        error = null;
        invalidValue = null;
        setValue(value);
        setHighlightPos(0);
    }

    public void setStatusHint(Component hint) { this.hint = hint; }

    public void setError(Component error) {
        this.error = error;
        invalidValue = getValue();
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        return chr == ' ' && isFocused() || super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (isFocused() && (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)) {
            apply.run();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public int layoutHeight() {
        return height + (error != null || hint != null ? 13 : 0);
    }

    @Override
    public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.renderWidget(context, mouseX, mouseY, delta);
        Component note = error != null ? error : hint;
        if (note != null) {
            var font = Minecraft.getInstance().font;
            context.drawString(font, font.plainSubstrByWidth(note.getString(), width), getX(), getY() + height + 4,
                    error != null ? 0xFFFF8989 : 0xFFFFDF96);
        }
    }
}
