package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

import net.minecraft.client.gui.tooltip.Tooltip;

public class CustomButton extends PressableWidget {
    private final Consumer<CustomButton> onPress;
    private final boolean showArrow;
    private final boolean textAlignLeft;
    private String valueText;
    private DropdownAnimation disclosure;
    private int segmentCount;
    private int activeSegment;
    private static final String ARROW = "  →";

    public CustomButton(int x, int y, int width, int height, Text message, boolean isSelected,
            Consumer<CustomButton> onPress) {
        this(x, y, width, height, message, isSelected, onPress, false, false);
    }

    public CustomButton(int x, int y, int width, int height, Text message, Text tooltipText, boolean isSelected,
            Consumer<CustomButton> onPress) {
        this(x, y, width, height, message, isSelected, onPress, false, false);
        if (tooltipText != null) {
            this.setTooltip(Tooltip.of(tooltipText));
        }
    }

    public CustomButton(int x, int y, int width, int height, Text message, boolean isSelected,
            Consumer<CustomButton> onPress, boolean showArrow) {
        this(x, y, width, height, message, isSelected, onPress, showArrow, false);
    }

    public CustomButton(int x, int y, int width, int height, Text message, boolean isSelected,
            Consumer<CustomButton> onPress, boolean showArrow, boolean textAlignLeft) {
        super(x, y, width, height, message);
        this.onPress = onPress;
        this.showArrow = showArrow;
        this.textAlignLeft = showArrow || textAlignLeft;
    }

    public CustomButton(int x, int y, int width, int height, Text label, String value, boolean isSelected,
            Consumer<CustomButton> onPress) {
        super(x, y, width, height, label);
        this.onPress = onPress;
        this.showArrow = false;
        this.textAlignLeft = false;
        this.valueText = value;
    }

    public void setValue(String value) {
        this.valueText = value;
    }

    public void setDisclosure(DropdownAnimation disclosure) {
        this.disclosure = disclosure;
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
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        this.appendDefaultNarrations(builder);
    }

    private boolean primary;

    public void setPrimary(boolean primary) { this.primary = primary; }

    @Override
    public void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
        boolean hovered = this.isHovered();
        EditorStyle.button(context, getX(), getY(), width, height, active, hovered, primary);
        int textColor = active ? 0xFFFFFFFF : 0xFFAAAAAA;

        var textRenderer = MinecraftClient.getInstance().textRenderer;
        int textY = this.getY() + (this.height - 8) / 2;

        if (valueText != null) {
            int labelX = this.getX() + 6;
            int btnRight = this.getX() + this.width;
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
                    context.fill(sx, segTop, sx + SEG_SIZE, segTop + SEG_SIZE, segColor);
                }
            } else if (disclosure != null) {
                valueRight = btnRight - EditorStyle.DISCLOSURE_WIDTH - 3;
                EditorStyle.disclosure(context, valueRight, getY(), height, disclosure.progress(), false, textColor);
            } else {
                valueRight = btnRight - 6;
            }

            int maxValueWidth = Math.max(16, this.width / 2 - 8);
            if (disclosure != null) {
                int labelWidth = Math.min(width / 2, textRenderer.getWidth(getMessage()));
                maxValueWidth = Math.max(0, valueRight - labelX - labelWidth - 6);
            }
            String clippedValue = textRenderer.trimToWidth(valueText, maxValueWidth);
            if (disclosure != null && clippedValue.length() < valueText.length()) {
                clippedValue = textRenderer.trimToWidth(valueText, Math.max(0, maxValueWidth - textRenderer.getWidth("…"))) + "…";
            }
            int valueWidth = textRenderer.getWidth(clippedValue);
            context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(this.getMessage().getString(),
                            Math.max(0, valueRight - valueWidth - labelX - 6)),
                    labelX, textY, textColor);
            context.drawTextWithShadow(textRenderer, clippedValue,
                    valueRight - valueWidth, textY, textColor);
        } else if (this.textAlignLeft) {
            int textX = this.getX() + 6;
            context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(this.getMessage().getString(),
                            Math.max(0, this.width - (this.showArrow ? 30 : 12))),
                    textX, textY, textColor);
            if (this.showArrow) {
                int arrowX = this.getX() + this.width - textRenderer.getWidth(ARROW) - 6;
                context.drawTextWithShadow(textRenderer, ARROW, arrowX, textY, textColor);
            }
        } else if (disclosure != null) {
            String label = textRenderer.trimToWidth(getMessage().getString(), Math.max(0, width - EditorStyle.DISCLOSURE_WIDTH - 6));
            int left = getX() + (width - textRenderer.getWidth(label) - EditorStyle.DISCLOSURE_WIDTH) / 2;
            EditorStyle.disclosure(context, left, getY(), height, disclosure.progress(), false, textColor);
            context.drawTextWithShadow(textRenderer, label, left + EditorStyle.DISCLOSURE_WIDTH, textY, textColor);
        } else {
            context.drawCenteredTextWithShadow(textRenderer,
                    textRenderer.trimToWidth(this.getMessage().getString(), Math.max(0, this.width - 10)),
                    this.getX() + this.width / 2, textY, textColor);
        }
    }
}
