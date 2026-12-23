package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class SettingsTextField extends TextFieldWidget {
    private final Runnable apply;
    private Text hint;
    private Text error;
    private String invalidValue;

    public SettingsTextField(int x, int width, Text message, Runnable apply) {
        super(MinecraftClient.getInstance().textRenderer, x, 0, width, 20, message);
        this.apply = apply;
        setChangedListener(value -> {
            if (error != null && !value.equals(invalidValue)) {
                error = null;
                invalidValue = null;
            }
        });
    }

    public void selectText(String value) {
        error = null;
        invalidValue = null;
        setText(value);
        setSelectionEnd(0);
    }

    public void setHint(Text hint) { this.hint = hint; }

    public void setError(Text error) {
        this.error = error;
        invalidValue = getText();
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

    @Override
    public int getHeight() {
        return height + (error != null || hint != null ? 13 : 0);
    }

    @Override
    public void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderButton(context, mouseX, mouseY, delta);
        Text note = error != null ? error : hint;
        if (note != null) {
            var font = MinecraftClient.getInstance().textRenderer;
            context.drawTextWithShadow(font, font.trimToWidth(note.getString(), width), getX(), getY() + height + 4,
                    error != null ? 0xFFFF8989 : 0xFFFFDF96);
        }
    }
}
