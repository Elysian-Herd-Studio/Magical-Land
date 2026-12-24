package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;

import java.util.function.Consumer;

public class Toggle extends PressableWidget {
    public record AnimationId(String key, int occurrence) {}

    private final Consumer<Toggle> onPress;
    private long lastAnimationTime;
    private boolean state;
    private float togglePosition;

    public Toggle(int x, int y, int width, int height, Text message, boolean initialState,
            Consumer<Toggle> onPress) {
        super(x, y, width, height, message);
        this.state = initialState;
        this.onPress = onPress;
        this.togglePosition = initialState ? 1.0f : 0.0f;
        this.lastAnimationTime = System.nanoTime();
    }

    public String animationKey() {
        return getMessage().getContent() instanceof TranslatableTextContent translatable
                ? translatable.getKey() : getMessage().getString();
    }

    public float animationPosition() { return togglePosition; }

    public void restoreAnimationPosition(float position) {
        togglePosition = Math.max(0.0f, Math.min(1.0f, position));
        lastAnimationTime = System.nanoTime();
    }

    public boolean getState() {
        return this.state;
    }

    public void setState(boolean state) {
        this.state = state;
    }

    @Override
    public void onPress() {
        this.state = !this.state;
        lastAnimationTime = System.nanoTime();
        if (this.onPress != null) {
            this.onPress.accept(this);
        }
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        this.appendDefaultNarrations(builder);
    }

    @Override
    public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        boolean hovered = this.isHovered();
        EditorStyle.button(context, getX(), getY(), width, height, active, hovered, false);
        var font = MinecraftClient.getInstance().textRenderer;
        int top = getY() + height / 2;
        context.drawTextWithShadow(font, font.trimToWidth(getMessage().getString(), width - 38),
                getX() + 6, top - 4, active ? 0xFFFFFFFF : 0xFFAAAAAA);
        float targetPosition = this.state ? 1.0f : 0.0f;
        float diff = targetPosition - this.togglePosition;
        if (Math.abs(diff) > 0.01f) {
            long now = System.nanoTime();
            double elapsed = Math.max(0.0, (now - lastAnimationTime) / 1.0e9);
            float progress = (float) (1.0 - Math.exp(-elapsed / 0.08));
            this.togglePosition += diff * progress;
        } else {
            this.togglePosition = targetPosition;
        }
        lastAnimationTime = System.nanoTime();

        int toggleX = getX() + width - 27;
        int toggleY = top - 6;
        context.fill(toggleX, toggleY, toggleX + 22, toggleY + 12, 0xFF1A1A1A);
        int red = Math.round(71 + (87 - 71) * togglePosition);
        int green = Math.round(71 + (148 - 71) * togglePosition);
        int blue = Math.round(71 + (54 - 71) * togglePosition);
        context.fill(toggleX + 1, toggleY + 1, toggleX + 21, toggleY + 11,
                0xFF000000 | red << 16 | green << 8 | blue);
        int knob = Math.round(toggleX + 2 + 10 * togglePosition);
        context.fill(knob, top - 4, knob + 8, top + 4, 0xFFEAEAEA);
    }
}
