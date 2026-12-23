package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.network.chat.Component;
import net.minecraft.Util;

public record LoadingIndicator(int x, int y, int width, int height, Component message, int color) implements Renderable {
    private static final int DOT_COUNT = 3;
    private static final int DOT_SIZE = 3;
    private static final int SPACING = 2;
    private static final int DOTS_WIDTH = DOT_COUNT * DOT_SIZE + (DOT_COUNT - 1) * SPACING;
    private static final int STEP_MS = 300;

    public LoadingIndicator(int x, int y, int width, int height, int color) {
        this(x, y, width, height, Component.empty(), color);
    }

    @Override
    public void render(GuiGraphics draw, int mouseX, int mouseY, float delta) {
        if (width < DOTS_WIDTH || height < DOT_SIZE) return;
        var font = Minecraft.getInstance().font;
        String label = font.plainSubstrByWidth(message.getString(), width);
        int space = height - DOT_SIZE - font.lineHeight;
        int gap = space >= 8 ? 4 : 2;
        boolean showLabel = !label.isEmpty() && space >= gap;
        int contentHeight = DOT_SIZE + (showLabel ? gap + font.lineHeight : 0);
        int top = y + (height - contentHeight) / 2;
        int left = x + (width - DOTS_WIDTH) / 2;
        double phase = Util.getMillis() % (DOT_COUNT * STEP_MS) / (double) STEP_MS;
        for (int i = 0; i < DOT_COUNT; i++) {
            double pulse = Math.max(0, Math.cos((phase - i) * 2 * Math.PI / DOT_COUNT));
            int alpha = (int) Math.round((color >>> 24) * (64 + 191 * pulse) / 255);
            draw.fill(left, top, left + DOT_SIZE, top + DOT_SIZE, (alpha << 24) | (color & 0xFFFFFF));
            left += DOT_SIZE + SPACING;
        }
        if (showLabel) {
            draw.drawString(font, label, x + (width - font.width(label)) / 2,
                    top + DOT_SIZE + gap, color, false);
        }
    }
}
