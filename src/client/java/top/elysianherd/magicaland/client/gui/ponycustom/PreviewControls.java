package top.elysianherd.magicaland.client.gui.ponycustom;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.gui.PonyCustomScreen;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.client.gui.widget.CustomButton;
import top.elysianherd.magicaland.client.gui.widget.Toggle;

import java.util.List;

public final class PreviewControls {
    private static final List<String> SCENES = List.of("grid", "dark", "plains", "snow");
    private static final List<String> TIMES = List.of("day", "night");
    private static final int MENU_WIDTH = 154, PADDING_X = 4, PADDING_Y = 5, GAP = 2, BUTTON_HEIGHT = 20;
    private final Config settings = Config.getInstance();
    private List<AbstractButton> options = List.of();
    private CustomButton styleButton, sceneButton, timeButton, lightingButton, projectionButton;
    private Rect menu;
    private boolean open;

    public boolean perspective() { return !settings.previewOrthographic; }
    public String scene() { return settings.previewScene != null && SCENES.contains(settings.previewScene) ? settings.previewScene : "grid"; }
    public String time() { return settings.previewTime != null && TIMES.contains(settings.previewTime) ? settings.previewTime : "day"; }
    public boolean isOpen() { return open; }
    public void close() { open = false; }

    public void init(PonyCustomScreen screen, int right, int titleWidth) {
        close();
        var font = Minecraft.getInstance().font;
        Component styleLabel = label("render_style");
        int styleWidth = Math.min(right - titleWidth - 12, Math.max(80, font.width(styleLabel) + 10));
        styleButton = new CustomButton(right - styleWidth, 6, styleWidth, 20, styleLabel, false, b -> open = !open);
        int height = 2 * PADDING_Y + 5 * BUTTON_HEIGHT + 4 * GAP;
        menu = new Rect(Math.max(1, right - MENU_WIDTH), 29, MENU_WIDTH, height);
        sceneButton = cycleButton("scene", 0, () -> settings.previewScene = next(SCENES, scene()));
        timeButton = cycleButton("time", 1, () -> settings.previewTime = next(TIMES, time()));
        lightingButton = cycleButton("lighting", 2, PreviewLightingRig::nextMode);
        projectionButton = cycleButton("projection", 3, () -> settings.previewOrthographic = !settings.previewOrthographic);
        var neutral = new Toggle(menu.x() + PADDING_X, rowY(4), MENU_WIDTH - 2 * PADDING_X, BUTTON_HEIGHT,
                label("neutral"), settings.previewNeutralLight, toggle -> {
                    settings.previewNeutralLight = toggle.getState();
                    Config.save();
                });
        options = List.of(sceneButton, timeButton, lightingButton, projectionButton, neutral);
        refresh();
        screen.addConsoleWidget(styleButton);
    }

    private int rowY(int row) {
        return menu.y() + PADDING_Y + row * (BUTTON_HEIGHT + GAP);
    }

    private CustomButton cycleButton(String id, int row, Runnable action) {
        return new CustomButton(menu.x() + PADDING_X, rowY(row), MENU_WIDTH - 2 * PADDING_X, BUTTON_HEIGHT,
                label(id), false, button -> {
                    action.run();
                    refresh();
                    Config.save();
                });
    }

    private static String next(List<String> choices, String current) {
        return choices.get((choices.indexOf(current) + 1) % choices.size());
    }

    public void enabled(boolean enabled) {
        styleButton.active = enabled;
        if (!enabled) close();
    }

    public void applyLight() {
        if (settings.previewNeutralLight) return;
        if (time().equals("night")) RenderSystem.setShaderColor(.44f, .56f, .79f, 1);
        else if (scene().equals("snow")) RenderSystem.setShaderColor(.94f, .98f, 1, 1);
    }

    private void refresh() {
        String scene = scene(), time = time();
        setChoice(sceneButton, scene, SCENES.size(), SCENES.indexOf(scene));
        setChoice(timeButton, time, TIMES.size(), TIMES.indexOf(time));
        setChoice(lightingButton, "lighting." + PreviewLightingRig.mode(),
                PreviewLightingRig.modeCount(), PreviewLightingRig.modeIndex());
        setChoice(projectionButton, perspective() ? "perspective" : "orthographic", 2, perspective() ? 0 : 1);
    }

    private static void setChoice(CustomButton button, String value, int count, int index) {
        button.setValue(label(value).getString());
        button.setSegments(count, index);
    }

    public boolean keyPressed(int key) {
        if (!styleButton.active) return false;
        if (isOpen() && key == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        switch (key) {
            case GLFW.GLFW_KEY_P -> projectionButton.onPress();
            case GLFW.GLFW_KEY_H -> sceneButton.onPress();
            case GLFW.GLFW_KEY_T -> timeButton.onPress();
            default -> { return false; }
        }
        return true;
    }

    public boolean mouseClicked(double x, double y, int button) {
        if (!isOpen()) return false;
        for (var option : options) {
            if (option.mouseClicked(x, y, button)) return true;
        }
        if (!menu.contains(x, y)) close();
        return true;
    }

    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        if (!isOpen()) return;
        var stack = context.pose();
        stack.pushPose();
        try {
            stack.translate(0, 0, 480);
            context.fill(menu.x() - 1, menu.y(), menu.right() + 1, menu.bottom(), 0xff8d827a);
            context.fill(menu.x(), menu.y() + 1, menu.right(), menu.bottom() - 1, 0xff1b191c);
            for (var option : options) option.render(context, mouseX, mouseY, delta);
        } finally {
            stack.popPose();
        }
    }

    private static Component label(String id) { return Component.translatable("text.magicaland.customize.preview." + id); }
}
