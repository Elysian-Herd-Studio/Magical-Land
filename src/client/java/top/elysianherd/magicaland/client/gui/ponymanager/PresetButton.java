package top.elysianherd.magicaland.client.gui.ponymanager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.text.Text;
import top.elysianherd.magicaland.client.gui.widget.CustomButton;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;

public final class PresetButton extends CustomButton {
    private static final int TEXT_INSET = 6;
    private static final int ARROW_WIDTH = 16;

    public static int widthFor(int nameWidth, int maxWidth) {
        return Math.min(maxWidth, Math.max(48, nameWidth + TEXT_INSET + ARROW_WIDTH));
    }

    public PresetButton(int width, String name, Text hint, Runnable open) {
        super(8, 6, width, 20, Text.literal(name), false, button -> open.run());
        setTooltip(Tooltip.of(hint.copy().append(" · ").append(name)));
    }

    @Override
    public void renderButton(DrawContext draw, int mouseX, int mouseY, float delta) {
        var font = MinecraftClient.getInstance().textRenderer;
        EditorStyle.button(draw, getX(), getY(), width, height, active, isSelected(), false);
        draw.drawTextWithShadow(font, font.trimToWidth(getMessage().getString(), width - TEXT_INSET - ARROW_WIDTH),
                getX() + TEXT_INSET, getY() + 6, active ? 0xFFFFFFFF : 0xFFA8A8A8);
        EditorStyle.disclosure(draw, getX() + width - ARROW_WIDTH, getY(), height, true, false, 0xFFFFFFFF);
    }
}
