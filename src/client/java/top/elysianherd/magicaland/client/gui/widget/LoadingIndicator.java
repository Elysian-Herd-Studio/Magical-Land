package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public record LoadingIndicator(int x, int y, int width, int height, Text message, int color) implements Drawable {
    private static final int DOT_COUNT = 3;
    private static final int DOT_SIZE = 3;
    private static final int SPACING = 2;
    private static final int DOTS_WIDTH = DOT_COUNT * DOT_SIZE + (DOT_COUNT - 1) * SPACING;
    private static final int STEP_MS = 300;

    public LoadingIndicator(int x, int y, int width, int height, int color) {
        this(x, y, width, height, Text.empty(), color);
    }

    @Override
    public void render(DrawContext draw, int mouseX, int mouseY, float delta) {
        if (width < DOTS_WIDTH || height < DOT_SIZE) return;
        var font = MinecraftClient.getInstance().textRenderer;
        String label = font.trimToWidth(message.getString(), width);
        int space = height - DOT_SIZE - font.fontHeight;
        int gap = space >= 8 ? 4 : 2;
        boolean showLabel = !label.isEmpty() && space >= gap;
        int contentHeight = DOT_SIZE + (showLabel ? gap + font.fontHeight : 0);
        int top = y + (height - contentHeight) / 2;
        int left = x + (width - DOTS_WIDTH) / 2;
        double phase = Util.getMeasuringTimeMs() % (DOT_COUNT * STEP_MS) / (double) STEP_MS;
        for (int i = 0; i < DOT_COUNT; i++) {
            double pulse = Math.max(0, Math.cos((phase - i) * 2 * Math.PI / DOT_COUNT));
            int alpha = (int) Math.round((color >>> 24) * (64 + 191 * pulse) / 255);
            draw.fill(left, top, left + DOT_SIZE, top + DOT_SIZE, (alpha << 24) | (color & 0xFFFFFF));
            left += DOT_SIZE + SPACING;
        }
        if (showLabel) {
            draw.drawText(font, label, x + (width - font.getWidth(label)) / 2,
                    top + DOT_SIZE + gap, color, false);
        }
    }
}
