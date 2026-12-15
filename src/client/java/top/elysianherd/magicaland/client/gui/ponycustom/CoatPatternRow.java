package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.function.Consumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import top.elysianherd.magicaland.client.config.CoatPatterns;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;
import top.elysianherd.magicaland.client.render.BodyColorRamp;

final class CoatPatternRow extends ClickableWidget {
    private static final String[] OPTIONS = {"plain", "spots", "stripes", "rings"};
    private final boolean body;
    private final int rows;
    private final int patternHeight;
    private final int count;
    private final String selected;
    private final Consumer<String> choose;
    private int cursor;

    CoatPatternRow(int x, int width, int leg, int patternHeight, String selected, Consumer<String> choose) {
        super(x, 0, width, leg < 0 && width < 196 ? 36 : 48, BodyPatternsControls.label(selected));
        body = leg < 0;
        rows = body ? 14 : leg < 2 ? CoatPatterns.FRONT_HEIGHT : 32;
        this.patternHeight = patternHeight;
        this.selected = selected;
        this.choose = choose;
        count = body ? 3 : 4;
        for (int i = 0; i < count; i++) if (OPTIONS[i].equals(selected)) cursor = i;
    }

    private int left(int i) { return getX() + i * (width + 2) / count; }

    private void select(int index) {
        cursor = index;
        setMessage(BodyPatternsControls.label(OPTIONS[cursor]));
        if (!selected.equals(OPTIONS[cursor])) choose.accept(OPTIONS[cursor]);
    }

    @Override
    public void onClick(double x, double y) {
        for (int i = 0; i < count; i++) {
            if (x >= left(i) && x < left(i + 1) - 2) {
                select(i);
                return;
            }
        }
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (!active || !visible || !isFocused()) return false;
        if (key == 262 || key == 263) {
            cursor = Math.floorMod(cursor + (key == 262 ? 1 : -1), count);
            setMessage(BodyPatternsControls.label(OPTIONS[cursor]));
            return true;
        }
        if (key != 257 && key != 335 && key != 32) return false;
        playDownSound(MinecraftClient.getInstance().getSoundManager());
        select(cursor);
        return true;
    }

    @Override
    public void renderButton(DrawContext draw, int mouseX, int mouseY, float delta) {
        var font = MinecraftClient.getInstance().textRenderer;
        for (int i = 0; i < count; i++) {
            String name = OPTIONS[i];
            int x = left(i), w = left(i + 1) - x - 2;
            boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= getY() && mouseY < getY() + height;
            EditorStyle.button(draw, x, getY(), w, height, active, hovered || isFocused() && i == cursor, name.equals(selected));
            int center = x + w / 2;
            int scale = height == 36 ? 1 : 2;
            sample(draw, name, center, getY() + (height - 10) / 2, scale);
            String text = BodyPatternsControls.label(name).getString();
            if (font.getWidth(text) > w - 4) {
                float factor = (w - 4f) / font.getWidth(text);
                draw.getMatrices().push();
                draw.getMatrices().translate(center, getY() + height - 12, 0);
                draw.getMatrices().scale(factor, factor, 1);
                draw.drawCenteredTextWithShadow(font, text, 0, 0, 0xFFFFFFFF);
                draw.getMatrices().pop();
            } else draw.drawCenteredTextWithShadow(font, text, center, getY() + height - 12, 0xFFFFFFFF);
        }
    }

    private void sample(DrawContext draw, String name, int centerX, int centerY, int scale) {
        int rowHeight = body ? scale : 1;
        int top = centerY - rows * rowHeight / 2;
        int[] palette = new int[CoatPatterns.regions(name)];
        for (int i = 0; i < palette.length; i++)
            palette[i] = 0xFF000000 | BodyColorRamp.rgb(CoatPatterns.reference(name, i));
        for (int y = 0; y < rows; y++) {
            int cols = body ? 28 : rows == 32 && y < 12 ? 12 : 8;
            int left = centerX - cols * scale / 2;
            int inset = body ? Math.max(0, 2 - Math.min(y, 13 - y)) : y >= 12 && y < rows - 6 ? 1 : 0;
            int x = inset;
            while (x < cols - inset) {
                int start = x;
                int zone = zone(name, x++, y, cols);
                while (x < cols - inset && zone(name, x, y, cols) == zone) x++;
                int color = zone < 0 ? 0xFFF5EDE1 : palette[zone];
                draw.fill(left + start * scale, top + y * rowHeight, left + x * scale, top + (y + 1) * rowHeight, color);
            }
        }
    }

    private int zone(String pattern, int x, int y, int cols) {
        return body ? CoatPatterns.bodyZone(pattern, x, y)
                : CoatPatterns.legZone(pattern, x, cols, rows - 1 - y, patternHeight);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
