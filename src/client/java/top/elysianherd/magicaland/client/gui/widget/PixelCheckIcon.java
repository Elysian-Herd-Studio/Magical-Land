package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.gui.GuiGraphics;

public final class PixelCheckIcon {
    private static final String[] CHECK = {
            ".......##",
            "......##.",
            ".....##..",
            "....##...",
            "#..##....",
            ".####....",
            "..##.....",
            "...#....."
    };

    private PixelCheckIcon() {}

    public static void draw(GuiGraphics context, int x, int y, int color) {
        for (int row = 0; row < CHECK.length; row++) {
            String pixels = CHECK[row];
            for (int column = 0; column < pixels.length(); column++) {
                if (pixels.charAt(column) == '#') context.fill(x + column, y + row, x + column + 1, y + row + 1, color);
            }
        }
    }
}
