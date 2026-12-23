package top.elysianherd.magicaland.client.gui.ponycustom;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.gui.PonyCustomScreen;
import top.elysianherd.magicaland.client.gui.widget.CustomButton;
import top.elysianherd.magicaland.client.gui.widget.PixelCheckIcon;

import java.util.List;

public final class PreviewControls {
    private static final List<String> SCENES = List.of("grid", "dark", "plains", "snow");
    private static final List<String> TIMES = List.of("day", "dusk", "night");
    private static final int MENU_TOP = 29, MENU_BOTTOM = 125;
    private final Config settings = Config.getInstance();
    private CustomButton lensButton, sceneButton;
    private int left;
    private boolean open;

    public boolean perspective() { return !settings.previewOrthographic; }
    public String scene() { return settings.previewScene != null && SCENES.contains(settings.previewScene) ? settings.previewScene : "grid"; }
    public String time() { return settings.previewTime != null && TIMES.contains(settings.previewTime) ? settings.previewTime : "day"; }
    public boolean isOpen() { return open; }
    public void close() { open = false; }

    public void init(PonyCustomScreen screen, int right, int titleWidth) {
        close();
        int width = Math.min(80, (right - titleWidth - 18) / 2);
        lensButton = new CustomButton(right - 2 * width - 4, 6, width, 20, Component.empty(), false, b -> toggle());
        sceneButton = new CustomButton(right - width, 6, width, 20, Component.empty(), false, b -> open = !open);
        lensButton.setTooltip(Tooltip.create(label("projection_hint")));
        sceneButton.setTooltip(Tooltip.create(label("scene_hint")));
        left = right - 154;
        refresh();
        screen.addConsoleWidget(lensButton);
        screen.addConsoleWidget(sceneButton);
    }

    public void enabled(boolean enabled) {
        sceneButton.active = lensButton.active = enabled;
        if (!enabled) close();
    }

    public void applyLight() {
        if (settings.previewNeutralLight) return;
        switch (time()) {
            case "night" -> RenderSystem.setShaderColor(.44f, .56f, .79f, 1);
            case "dusk" -> RenderSystem.setShaderColor(1, .78f, .65f, 1);
            default -> {
                if (scene().equals("snow")) RenderSystem.setShaderColor(.94f, .98f, 1, 1);
            }
        }
    }

    private void refresh() {
        lensButton.setMessage(label(perspective() ? "perspective" : "orthographic"));
        sceneButton.setMessage(label("render_style"));
    }

    private void toggle() {
        settings.previewOrthographic = !settings.previewOrthographic;
        refresh();
        Config.save();
    }

    public boolean keyPressed(int key) {
        if (!lensButton.active) return false;
        if (isOpen() && key == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        if (key == GLFW.GLFW_KEY_P) { toggle(); return true; }
        if (key == GLFW.GLFW_KEY_H) settings.previewScene = SCENES.get((SCENES.indexOf(scene()) + 1) % SCENES.size());
        else if (key == GLFW.GLFW_KEY_T) settings.previewTime = TIMES.get((TIMES.indexOf(time()) + 1) % TIMES.size());
        else return false;
        refresh();
        Config.save();
        return true;
    }

    private int optionX(int i) { return left + 4 + (i < 4 ? i % 2 * 74 : i < 7 ? (i - 4) * 49 : 0); }
    private int optionY(int i) { return 34 + (i < 4 ? i / 2 * 21 : i < 7 ? 44 : 67); }
    private static int optionWidth(int i) { return i < 4 ? 72 : i < 7 ? 47 : 146; }

    private boolean over(int i, double x, double y) {
        return x >= optionX(i) && x < optionX(i) + optionWidth(i) && y >= optionY(i) && y < optionY(i) + 19;
    }

    public boolean mouseClicked(double x, double y, int button) {
        if (!isOpen()) return false;
        for (int i = 0; i < 8; i++) {
            if (!over(i, x, y)) continue;
            if (button == 0) {
                if (i < 4) settings.previewScene = SCENES.get(i);
                else if (i < 7) settings.previewTime = TIMES.get(i - 4);
                else settings.previewNeutralLight = !settings.previewNeutralLight;
                refresh();
                Config.save();
            }
            return true;
        }
        close();
        return true;
    }

    public void render(GuiGraphics context, int mouseX, int mouseY) {
        if (!isOpen()) return;
        var stack = context.pose();
        stack.pushPose();
        try {
            stack.translate(0, 0, 480);
            context.fill(left - 1, MENU_TOP, left + 155, MENU_BOTTOM, 0xff8d827a);
            context.fill(left, MENU_TOP + 1, left + 154, MENU_BOTTOM - 1, 0xff1b191c);
            renderOptions(context, mouseX, mouseY);
        } finally {
            stack.popPose();
        }
    }

    private void renderOptions(GuiGraphics context, int mouseX, int mouseY) {
        var font = Minecraft.getInstance().font;
        for (int i = 0; i < 8; i++) {
            int x = optionX(i), y = optionY(i), width = optionWidth(i);
            String id = i < 4 ? SCENES.get(i) : i < 7 ? TIMES.get(i - 4) : "neutral";
            boolean selected = i < 4 ? scene().equals(id) : i < 7 ? time().equals(id) : settings.previewNeutralLight;
            boolean hovered = over(i, mouseX, mouseY);
            context.fill(x, y, x + width, y + 19, hovered ? 0xff57515a : selected ? 0xff524537 : 0xff333035);
            if (selected) context.renderOutline(x, y, width, 19, 0xffe8d29c);
            Component text = label(id);
            if (i == 7) {
                int boxSize = 11;
                int gap = 4;
                int textWidth = font.width(text);
                int start = x + (width - boxSize - gap - textWidth) / 2;
                int boxY = y + 4;
                int boxColor = selected ? 0xffffdf9c : 0xffc9c4c8;
                context.fill(start, boxY, start + boxSize, boxY + boxSize, boxColor);
                context.fill(start + 1, boxY + 1, start + boxSize - 1, boxY + boxSize - 1,
                        hovered ? 0xff57515a : selected ? 0xff524537 : 0xff333035);
                if (selected) PixelCheckIcon.draw(context, start + 1, boxY + 2, boxColor);
                context.drawString(font, text, start + boxSize + gap, y + 5,
                        selected ? 0xffffdf9c : 0xffffffff);
            } else {
                context.drawCenteredString(font, text, x + width / 2, y + 5,
                        selected ? 0xffffdf9c : 0xffffffff);
            }
        }
    }

    private static Component label(String id) { return Component.translatable("text.magicaland.customize.preview." + id); }
}
