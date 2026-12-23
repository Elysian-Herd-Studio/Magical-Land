package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.List;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

public final class ActionRowWidget extends AbstractWidget {
    public record Action(Component label, BooleanSupplier enabled, BooleanSupplier selected, Runnable run) {}
    private final List<Action> actions;
    private int focusedAction;

    public ActionRowWidget(int x, int width, Action... actions) {
        super(x, 0, width, 20, Component.empty());
        this.actions = List.of(actions);
    }
    public static Action action(Component label, BooleanSupplier enabled, BooleanSupplier selected, Runnable run) {
        return new Action(label, enabled, selected, run);
    }
    public static Action action(Component label, Runnable run) { return action(label, () -> true, () -> false, run); }
    private int left(int index) { return getX() + index * width / actions.size(); }
    private int right(int index) { return getX() + (index + 1) * width / actions.size() - 3; }
    private void invoke(int index) {
        Action action = actions.get(index);
        if (!action.enabled.getAsBoolean()) return;
        focusedAction = index;
        action.run.run();
        playDownSound(Minecraft.getInstance().getSoundManager());
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (!active || !visible || button != 0 || !isMouseOver(x, y)) return false;
        for (int i = 0; i < actions.size(); i++) if (x >= left(i) && x < right(i)) { invoke(i); return true; }
        return true;
    }
    @Override public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (!active || !visible || !isFocused()) return false;
        if (key == 262 || key == 263) { focusedAction = Math.floorMod(focusedAction + (key == 262 ? 1 : -1), actions.size()); return true; }
        if (key == 257 || key == 335 || key == 32) { invoke(focusedAction); return true; }
        return false;
    }
    @Override public void renderWidget(GuiGraphics draw, int mouseX, int mouseY, float delta) {
        var font = Minecraft.getInstance().font;
        for (int i = 0; i < actions.size(); i++) {
            Action action = actions.get(i);
            boolean enabled = active && action.enabled.getAsBoolean();
            boolean selected = action.selected.getAsBoolean();
            boolean hover = mouseX >= left(i) && mouseX < right(i) && mouseY >= getY() && mouseY < getY() + height;
            boolean keyboard = isFocused() && focusedAction == i && Minecraft.getInstance().getLastInputType().isKeyboard();
            EditorStyle.button(draw, left(i), getY(), right(i) - left(i), height, enabled, hover, selected, hover || keyboard);
            draw.drawCenteredString(font, font.plainSubstrByWidth(action.label.getString(), Math.max(0, right(i) - left(i) - 6)),
                    (left(i) + right(i)) / 2, getY() + 6, enabled ? 0xFFFFFFFF : 0xFF9D9D9D);
        }
        setMessage(actions.get(focusedAction).label);
    }
    @Override protected void updateWidgetNarration(NarrationElementOutput builder) { defaultButtonNarrationText(builder); }
}
