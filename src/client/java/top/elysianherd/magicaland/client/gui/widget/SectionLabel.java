package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

public class SectionLabel extends ClickableWidget {
    public SectionLabel(int x, int y, int width, int height, Text message) {
        super(x, y, width, height, message);
        this.active = false;
    }

    @Override
    public void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
        draw(context, getMessage(), getX() + 2, getY() + height / 2 - 4, getX() + width);
    }

    public static void draw(DrawContext context, Text title, int x, int y, int right) {
        var font = MinecraftClient.getInstance().textRenderer;
        String label = font.trimToWidth(title.getString(), right - x - 2);
        context.drawText(font, label, x, y, 0xFF373737, false);
        int line = x + font.getWidth(label) + 6;
        if (line < right) {
            context.fill(line, y + 4, right, y + 5, 0xFF898989);
            context.fill(line, y + 5, right, y + 6, 0xFFE6E6E6);
        }
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        this.appendDefaultNarrations(builder);
    }
}
