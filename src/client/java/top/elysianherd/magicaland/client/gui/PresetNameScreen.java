package top.elysianherd.magicaland.client.gui;

import java.util.function.Predicate;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import top.elysianherd.magicaland.client.gui.widget.CustomButton;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;

final class PresetNameScreen extends Screen implements EditorStyle.StyledScreen {
    private final Screen parent;
    private final Predicate<String> save;
    private String draft;
    private boolean error;
    private EditBox name;
    private CustomButton confirm;

    PresetNameScreen(Screen parent, Component title, String initial, Predicate<String> save) {
        super(title);
        this.parent = parent;
        this.draft = initial;
        this.save = save;
    }

    @Override
    protected void init() {
        int w = Math.min(250, width - 48), x = (width - w) / 2, y = height / 2 - 20;
        int half = (w - 4) / 2;
        name = addRenderableWidget(new EditBox(font, x, y, w, 20,
                Component.translatable("text.magicaland.pony_manager.name")));
        name.setMaxLength(32);
        name.setValue(draft);
        confirm = addRenderableWidget(new CustomButton(x + half + 4, y + 27, w - half - 4, 20,
                Component.translatable("text.magicaland.config.button.confirm"), false, button -> confirm()));
        confirm.setPrimary(true);
        confirm.active = !draft.isBlank();
        addRenderableWidget(new CustomButton(x, y + 27, half, 20,
                Component.translatable("text.magicaland.config.button.cancel"), false, button -> onClose()));
        name.setResponder(value -> {
            draft = value;
            error = false;
            confirm.active = !draft.isBlank();
        });
        setInitialFocus(name);
    }

    private void confirm() {
        if (draft.isBlank()) return;
        if (save.test(draft.trim())) onClose();
        else error = true;
    }

    @Override
    public void renderBackground(GuiGraphics draw, int mouseX, int mouseY, float delta) {
        super.renderBackground(draw, mouseX, mouseY, delta);
        int w = name.getWidth(), x = name.getX(), y = name.getY();
        Component message = error ? Component.translatable("text.magicaland.customize.preset.rename_error") : Component.empty();
        var lines = font.split(message, w);
        EditorStyle.frame(draw, x - 10, y - 26, w + 20, 84 + lines.size() * 11, 0xFFC6C6C6);
        draw.drawString(font, title, x, y - 16, 0xFF252327, false);
        for (int i = 0; i < lines.size(); i++)
            draw.drawString(font, lines.get(i), x, y + 53 + i * 11, 0xFF81211D, false);
    }

    @Override public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (name.isFocused() && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            confirm();
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override public void onClose() { minecraft.setScreen(parent); }
}
