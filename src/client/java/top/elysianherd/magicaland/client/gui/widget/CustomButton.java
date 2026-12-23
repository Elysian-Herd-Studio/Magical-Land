package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

import net.minecraft.client.gui.components.Tooltip;

public class CustomButton extends AbstractButton {
    private final Consumer<CustomButton> onPress;
    private float currentAlpha;
    private final boolean showArrow;
    private final boolean noBackground;
    private final boolean textAlignLeft;
    private String valueText;
    private int segmentCount;
    private int activeSegment;
    private static final String ARROW = "  →";

    public CustomButton(int x, int y, int width, int height, Component message, boolean isSelected,
            Consumer<CustomButton> onPress) {
        this(x, y, width, height, message, isSelected, onPress, false, false);
    }

    public CustomButton(int x, int y, int width, int height, Component message, Component tooltipText, boolean isSelected,
            Consumer<CustomButton> onPress) {
        this(x, y, width, height, message, isSelected, onPress, false, false);
        if (tooltipText != null) {
            this.setTooltip(Tooltip.create(tooltipText));
        }
    }

    public CustomButton(int x, int y, int width, int height, Component message, boolean isSelected,
            Consumer<CustomButton> onPress, boolean showArrow) {
        this(x, y, width, height, message, isSelected, onPress, showArrow, false);
    }

    public CustomButton(int x, int y, int width, int height, Component message, boolean isSelected,
            Consumer<CustomButton> onPress, boolean showArrow, boolean noBackground) {
        super(x, y, width, height, message);
        this.onPress = onPress;
        this.currentAlpha = isSelected ? 0.35f : 0.15f;
        this.showArrow = showArrow;
        this.noBackground = noBackground;
        this.textAlignLeft = showArrow || noBackground;
    }

    public CustomButton(int x, int y, int width, int height, Component label, String value, boolean isSelected,
            Consumer<CustomButton> onPress) {
        super(x, y, width, height, label);
        this.onPress = onPress;
        this.currentAlpha = isSelected ? 0.35f : 0.15f;
        this.showArrow = false;
        this.noBackground = false;
        this.textAlignLeft = false;
        this.valueText = value;
    }

    public void setValue(String value) {
        this.valueText = value;
    }

    public void setSegments(int count, int active) {
        this.segmentCount = count;
        this.activeSegment = active;
    }

    @Override
    public void onPress() {
        if (this.onPress != null) {
            this.onPress.accept(this);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
        this.defaultButtonNarrationText(builder);
    }

    private boolean primary;

    public void setPrimary(boolean primary) { this.primary = primary; }

    private void fillRoundedRect(GuiGraphics context, int x, int y, int width, int height, int color) {
        int x1 = x;
        int y1 = y;
        int x2 = x + width;
        int y2 = y + height;
        context.fill(x1 + 2, y1, x2 - 2, y1 + 1, color);
        context.fill(x1 + 1, y1 + 1, x2 - 1, y1 + 2, color);
        context.fill(x1, y1 + 2, x2, y2 - 2, color);
        context.fill(x1 + 1, y2 - 2, x2 - 1, y2 - 1, color);
        context.fill(x1 + 2, y2 - 1, x2 - 2, y2, color);
    }

    @Override
    public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        if (this.alpha < 0.05f) return;
        boolean hovered = this.isHovered();
        float targetAlpha = 0.15f;

        if (!this.active || hovered) {
            targetAlpha = 0.35f;
        }

        if (currentAlpha < targetAlpha) {
            currentAlpha = Math.min(targetAlpha, currentAlpha + 0.05f);
        } else if (currentAlpha > targetAlpha) {
            currentAlpha = Math.max(targetAlpha, currentAlpha - 0.05f);
        }

        float buttonAlpha = this.alpha;
        if (!this.active) {
            buttonAlpha *= 0.4f;
        }

        int alpha = (int) (currentAlpha * buttonAlpha * 255);
        int textAlpha = (int) (buttonAlpha * 255);

        if (!noBackground && EditorStyle.inEditor()) {
            EditorStyle.button(context, getX(), getY(), width, height, active, isHoveredOrFocused(), primary);
        } else if (!this.noBackground && alpha > 0) {
            fillRoundedRect(context, this.getX(), this.getY(), this.width, this.height, (alpha << 24) | 0xFFFFFF);
        }

        if (textAlpha > 0) {
            var textRenderer = Minecraft.getInstance().font;
            int textY = this.getY() + (this.height - 8) / 2;

            if (valueText != null) {
                int labelX = this.getX() + 6;
                int btnRight = this.getX() + this.width;
                String clippedValue = textRenderer.plainSubstrByWidth(valueText, Math.max(16, this.width / 2 - 8));
                int valueWidth = textRenderer.width(clippedValue);

                int valueRight;
                if (segmentCount > 0) {
                    int SEG_SIZE = 8;
                    int SEG_GAP = 2;
                    int segBlock = segmentCount * SEG_SIZE + (segmentCount - 1) * SEG_GAP;
                    int segLeft = btnRight - 6 - segBlock;
                    int segTop = this.getY() + (this.height - SEG_SIZE) / 2;
                    valueRight = segLeft - 4;

                    for (int i = 0; i < segmentCount; i++) {
                        int sx = segLeft + i * (SEG_SIZE + SEG_GAP);
                        int segColor = (i == activeSegment) ? 0xFF3388FF : 0xFF777777;
                        fillRoundedRect(context, sx, segTop, SEG_SIZE, SEG_SIZE, segColor);
                    }
                } else {
                    valueRight = btnRight - 6;
                }

                context.drawString(textRenderer, textRenderer.plainSubstrByWidth(this.getMessage().getString(),
                                Math.max(0, valueRight - valueWidth - labelX - 6)),
                        labelX, textY, (textAlpha << 24) | 0xFFFFFF);
                context.drawString(textRenderer, clippedValue,
                        valueRight - valueWidth, textY, (textAlpha << 24) | 0xFFFFFF);
            } else if (this.textAlignLeft) {
                int textX = this.getX() + 6;
                context.drawString(textRenderer, textRenderer.plainSubstrByWidth(this.getMessage().getString(),
                                Math.max(0, this.width - (this.showArrow ? 30 : 12))),
                        textX, textY, (textAlpha << 24) | 0xFFFFFF);
                if (this.showArrow) {
                    int arrowX = this.getX() + this.width - textRenderer.width(ARROW) - 6;
                    context.drawString(textRenderer, ARROW,
                            arrowX, textY, (textAlpha << 24) | 0xFFFFFF);
                }
            } else {
                context.drawCenteredString(textRenderer,
                        textRenderer.plainSubstrByWidth(this.getMessage().getString(), Math.max(0, this.width - 10)),
                        this.getX() + this.width / 2, textY, (textAlpha << 24) | 0xFFFFFF);
            }
        }
    }
}
