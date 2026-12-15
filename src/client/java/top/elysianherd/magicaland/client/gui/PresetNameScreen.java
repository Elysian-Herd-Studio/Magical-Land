package top.elysianherd.magicaland.client.gui;

import java.util.function.Predicate;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import top.elysianherd.magicaland.client.gui.widget.CustomButton;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;

final class PresetNameScreen extends Screen implements EditorStyle.StyledScreen {
    private final Screen parent;
    private final Predicate<String> save;
    private String draft;
    private boolean error;
    private TextFieldWidget name;
    private CustomButton confirm;

    PresetNameScreen(Screen parent, Text title, String initial, Predicate<String> save) {
        super(title);
        this.parent = parent;
        this.draft = initial;
        this.save = save;
    }

    @Override
    protected void init() {
        int w = Math.min(250, width - 48), x = (width - w) / 2, y = height / 2 - 20;
        int half = (w - 4) / 2;
        name = addDrawableChild(new TextFieldWidget(textRenderer, x, y, w, 20,
                Text.translatable("text.magicaland.pony_manager.name")));
        name.setMaxLength(32);
        name.setText(draft);
        confirm = addDrawableChild(new CustomButton(x + half + 4, y + 27, w - half - 4, 20,
                Text.translatable("text.magicaland.config.button.confirm"), false, button -> confirm()));
        confirm.setPrimary(true);
        confirm.active = !draft.isBlank();
        addDrawableChild(new CustomButton(x, y + 27, half, 20,
                Text.translatable("text.magicaland.config.button.cancel"), false, button -> close()));
        name.setChangedListener(value -> {
            draft = value;
            error = false;
            confirm.active = !draft.isBlank();
        });
        setInitialFocus(name);
    }

    private void confirm() {
        if (draft.isBlank()) return;
        if (save.test(draft.trim())) close();
        else error = true;
    }

    @Override
    public void render(DrawContext draw, int mouseX, int mouseY, float delta) {
        renderBackground(draw);
        int w = name.getWidth(), x = name.getX(), y = name.getY();
        Text message = error ? Text.translatable("text.magicaland.customize.preset.rename_error") : Text.empty();
        var lines = textRenderer.wrapLines(message, w);
        EditorStyle.frame(draw, x - 10, y - 26, w + 20, 84 + lines.size() * 11, 0xFFC6C6C6);
        draw.drawText(textRenderer, title, x, y - 16, 0xFF252327, false);
        super.render(draw, mouseX, mouseY, delta);
        for (int i = 0; i < lines.size(); i++)
            draw.drawText(textRenderer, lines.get(i), x, y + 53 + i * 11, 0xFF81211D, false);
    }

    @Override public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (name.isFocused() && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            confirm();
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override public void tick() { name.tick(); }
    @Override public void close() { client.setScreen(parent); }
}
