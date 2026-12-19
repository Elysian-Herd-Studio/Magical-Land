package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class SettingsTextField extends TextFieldWidget {
    private static final int PADDING = 6;
    private final String label;
    private final int labelWidth;

    public SettingsTextField(int x, int y, int width, int height, Text message) {
        super(MinecraftClient.getInstance().textRenderer, x, y, width, height, message);
        var font = MinecraftClient.getInstance().textRenderer;
        label = font.trimToWidth(message.getString(), Math.max(0, (width - 3 * PADDING) / 2));
        labelWidth = font.getWidth(label);
        setDrawsBackground(false);
        setEditableColor(0xFFFFFFFF);
        setPlaceholder(Text.literal("-"));
    }

    @Override
    public int getInnerWidth() {
        return Math.max(0, width - labelWidth - 3 * PADDING);
    }

    private int valueOffset() {
        var font = MinecraftClient.getInstance().textRenderer;
        int valueWidth = font.getWidth(getText().isEmpty() ? "-" : getText());
        return width - PADDING - Math.min(valueWidth, getInnerWidth());
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        super.onClick(Math.max(getX(), mouseX - valueOffset()), mouseY);
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused) setSelectionEnd(getCursor());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (isFocused() && (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER
                || keyCode == GLFW.GLFW_KEY_KP_ENTER)) {
            setFocused(false);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
        EditorStyle.button(context, getX(), getY(), width, height, active, isHovered() || isFocused(), false);
        int textY = (height - 8) / 2;
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, label,
                getX() + PADDING, getY() + textY, active ? 0xFFFFFFFF : 0xFFAAAAAA);

        // 无背景的原版输入框从控件原点绘制文字、光标和选区。
        int offset = valueOffset();
        context.enableScissor(getX() + offset - 1, getY() + 2, getX() + width - 2, getY() + height - 2);
        context.getMatrices().push();
        try {
            context.getMatrices().translate(offset, textY, 0);
            super.renderButton(context, mouseX, mouseY, delta);
        } finally {
            context.getMatrices().pop();
            context.disableScissor();
        }
    }
}
