package top.elysianherd.magicaland.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.Util;
import net.minecraft.util.Mth;
import java.awt.Color;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class ColorPicker extends AbstractWidget {
    public static ColorPicker openPicker = null;

    private final Consumer<String> onColorChanged;
    private Consumer<Boolean> onLockChanged;
    private Consumer<Boolean> onExpandedChanged;
    private DropdownAnimation disclosure;
    private String disclosureNarrationKey = "text.magicaland.config.color_details";
    private Supplier<String> automaticColor;
    private IntSupplier linkedTopColor;
    private String currentColor;
    public boolean open = false;

    private static final int PICKER_WIDTH = 75;
    private static final int PICKER_HEIGHT = 103;
    private static final int HUE_HEIGHT = 8;
    private static final int PADDING = 4;
    private static final int INPUT_HEIGHT = 12;
    private static final int COPY_WIDTH = 14;
    private static final int SWATCH_WIDTH = 30;
    private static final int SWATCH_HEIGHT = 14;
    private long copiedUntil;
    private boolean fullSwatch;

    private float h, s, v;
    private String hexInput = "";
    private boolean inputFocused;
    private boolean hexSelected;
    private int cursorTick = 0;

    private boolean locked = false;
    private int referenceColor;
    private Runnable onOpen;

    public void setLinkedTopColor(IntSupplier rgb) { linkedTopColor = rgb; }
    public void setReferenceColor(int rgb) { referenceColor = 0xFF000000 | rgb; }
    public void setOnOpen(Runnable onOpen) { this.onOpen = onOpen; }

    private enum DragMode {
        NONE,
        SB_SQUARE,
        HUE_SLIDER
    }

    private DragMode dragMode = DragMode.NONE;

    public ColorPicker(int x, int y, int width, int height, Component message, String initialColor, Consumer<String> onColorChanged) {
        super(x, y, width, height, message);
        this.currentColor = initialColor;
        this.onColorChanged = onColorChanged;
        parseColor(initialColor);
        this.hexInput = getHexNoAlpha();
    }

    public void setColorSilent(String color) {
        hexSelected = false;
        this.currentColor = color;
        parseColor(color);
        this.hexInput = getHexNoAlpha();
    }

    public String hexColor() {
        refreshAutomaticColor();
        return getHexNoAlpha();
    }

    public String swatchColor(double y) {
        if (locked && linkedTopColor != null && y < getY() + height / 2)
            return String.format("#%06X", linkedTopColor.getAsInt() & 0xFFFFFF);
        return hexColor();
    }

    public void applySwatch(String hex) {
        if (!active || !visible || locked || hex == null || !hex.matches("#?[0-9a-fA-F]{6}")) return;
        setColorSilent(hex);
        updateColor();
    }

    public void setFullSwatch(boolean fullSwatch) { this.fullSwatch = fullSwatch; }
    private int swatchX() { return fullSwatch ? getX() : getX() + width - SWATCH_WIDTH - 4; }
    private int swatchY() { return fullSwatch ? getY() : getY() + (height - SWATCH_HEIGHT) / 2; }
    private int swatchWidth() { return fullSwatch ? width : SWATCH_WIDTH; }
    private int swatchHeight() { return fullSwatch ? height : SWATCH_HEIGHT; }

    public void outlineSwatch(GuiGraphics draw, int color) {
        draw.renderOutline(swatchX(), swatchY(), swatchWidth(), swatchHeight(), color);
    }

    public boolean overSwatch(double x, double y) {
        return visible && active && x >= swatchX() && x < swatchX() + swatchWidth()
                && y >= swatchY() && y < swatchY() + swatchHeight();
    }

    public void setOnLockChanged(Consumer<Boolean> onLockChanged) {
        this.onLockChanged = onLockChanged;
    }

    public void setDisclosure(DropdownAnimation disclosure, Consumer<Boolean> onExpandedChanged) {
        setDisclosure(disclosure, onExpandedChanged, "text.magicaland.config.color_details");
    }

    public void setDisclosure(DropdownAnimation disclosure, Consumer<Boolean> onExpandedChanged, String narrationKey) {
        this.disclosure = disclosure;
        this.onExpandedChanged = onExpandedChanged;
        this.disclosureNarrationKey = narrationKey;
    }

    private void changeExpanded(boolean expanded) {
        if (disclosure.isOpen() == expanded) return;
        disclosure.setOpen(expanded);
        open = false;
        inputFocused = false;
        dragMode = DragMode.NONE;
        if (openPicker == this) openPicker = null;
        this.playDownSound(Minecraft.getInstance().getSoundManager());
        if (onExpandedChanged != null) onExpandedChanged.accept(expanded);
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
        if (locked && automaticColor != null) {
            open = false;
            inputFocused = false;
            dragMode = DragMode.NONE;
            if (openPicker == this) openPicker = null;
            refreshAutomaticColor();
        }
    }

    public void setAutomaticColor(Supplier<String> automaticColor) {
        this.automaticColor = automaticColor;
        setLocked(locked);
    }

    private void refreshAutomaticColor() {
        if (automaticColor == null || !locked) return;
        String color = automaticColor.get();
        if (color != null && !color.equals(currentColor)) setColorSilent(color);
    }

    public boolean isLocked() {
        return this.locked;
    }

    private void parseColor(String hex) {
        try {
            if (hex.startsWith("#")) hex = hex.substring(1);
            if (hex.length() > 6) hex = hex.substring(hex.length() - 6);
            int colorVal = Integer.parseInt(hex, 16);
            int r = (colorVal >> 16) & 0xFF;
            int g = (colorVal >> 8) & 0xFF;
            int b = colorVal & 0xFF;

            float[] hsv = Color.RGBtoHSB(r, g, b, null);
            this.h = hsv[0];
            this.s = hsv[1];
            this.v = hsv[2];
        } catch (Exception e) {
            this.h = 0;
            this.s = 0;
            this.v = 1;
        }
    }

    private String getHexColor() {
        int rgb = Color.HSBtoRGB(h, s, v);
        return String.format("#FF%06X", (rgb & 0xFFFFFF));
    }

    private String getHexNoAlpha() {
        int rgb = Color.HSBtoRGB(h, s, v);
        return String.format("#%06X", (rgb & 0xFFFFFF));
    }

    private boolean popupOnLeft;

    public void setPopupOnLeft(boolean popupOnLeft) { this.popupOnLeft = popupOnLeft; }

    private int getPickerX() {
        return popupOnLeft ? Math.max(1, getX() - PICKER_WIDTH - 4) : getX() + width - PICKER_WIDTH;
    }
    private int getPickerY() {
        int belowY = this.getY() + this.height + 3;
        int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        if (popupOnLeft) return Math.max(1, Math.min(getY() + height - PICKER_HEIGHT, screenHeight - PICKER_HEIGHT - 1));
        if (belowY + PICKER_HEIGHT > screenHeight) {
            return Math.max(1, this.getY() - 3 - PICKER_HEIGHT);
        }
        return belowY;
    }
    private int getSBSize() { return PICKER_WIDTH - PADDING * 2; }
    private int getSBX() { return getPickerX() + PADDING; }
    private int getSBY() { return getPickerY() + PADDING; }
    private int getHueY() { return getSBY() + getSBSize() + PADDING; }
    private int getInputY() { return getHueY() + HUE_HEIGHT + PADDING; }
    private int getCopyX() { return getSBX() + getSBSize() - COPY_WIDTH; }

    private boolean overCopy(double x, double y) {
        return x >= getCopyX() && x < getCopyX() + COPY_WIDTH && y >= getInputY() && y < getInputY() + INPUT_HEIGHT;
    }

    private void copyHex() {
        Minecraft.getInstance().keyboardHandler.setClipboard(hexColor());
        copiedUntil = Util.getMillis() + 1200;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        if (!this.visible) return false;
        boolean overButton = mouseX >= this.getX() && mouseX < this.getX() + this.width && mouseY >= this.getY() && mouseY < this.getY() + this.height;
        if (open) {
            int px = getPickerX();
            int py = getPickerY();
            boolean overPicker = mouseX >= px && mouseX < px + PICKER_WIDTH && mouseY >= py && mouseY < py + PICKER_HEIGHT;
            return overButton || overPicker;
        }
        return overButton;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (open && button == 1 && overSwatch(mouseX, mouseY)) {
            copyHex();
            return true;
        }
        if (!this.visible || !this.active || button != 0) return false;

        this.dragMode = DragMode.NONE;
        this.inputFocused = false;
        hexSelected = false;

        if (disclosure != null && mouseX >= getX() && mouseX < getX() + EditorStyle.DISCLOSURE_WIDTH
                && mouseY >= getY() && mouseY < getY() + height) {
            changeExpanded(!disclosure.isOpen());
            return true;
        }

        if (automaticColor != null && mouseX >= getX() + width - 54 && mouseX < getX() + width - 34
                && mouseY >= getY() && mouseY < getY() + height) {
            setLocked(!this.locked);
            if (this.onLockChanged != null) {
                this.onLockChanged.accept(this.locked);
            }
            this.playDownSound(Minecraft.getInstance().getSoundManager());
            return true;
        }

        if (automaticColor != null && locked) return isMouseOver(mouseX, mouseY);

        if (mouseX >= this.getX() && mouseX < this.getX() + this.width && mouseY >= this.getY() && mouseY < this.getY() + this.height) {
            if (!this.open) {
                if (openPicker != null && openPicker != this) {
                    openPicker.open = false;
                }
                openPicker = this;
            } else {
                openPicker = null;
            }
            this.open = !this.open;
            if (open) {
                copiedUntil = 0;
                if (onOpen != null) onOpen.run();
                this.hexInput = getHexNoAlpha();
            }
            this.playDownSound(Minecraft.getInstance().getSoundManager());
            return true;
        }

        if (open) {
            int sbX = getSBX();
            int sbY = getSBY();
            int sbSize = getSBSize();
            int hueY = getHueY();
            int inputY = getInputY();

            if (mouseX >= sbX && mouseX <= sbX + sbSize && mouseY >= sbY && mouseY <= sbY + sbSize) {
                this.dragMode = DragMode.SB_SQUARE;
                updateFromMouse(mouseX, mouseY);
                return true;
            }

            if (mouseX >= sbX && mouseX <= sbX + sbSize && mouseY >= hueY - 4 && mouseY < inputY) {
                this.dragMode = DragMode.HUE_SLIDER;
                updateFromMouse(mouseX, mouseY);
                return true;
            }

            if (overCopy(mouseX, mouseY)) {
                copyHex();
                return true;
            }

            if (mouseX >= sbX && mouseX < getCopyX() - 2 && mouseY >= inputY && mouseY < inputY + INPUT_HEIGHT) {
                inputFocused = true;
                hexSelected = true;
                setFocused(true);
                return true;
            }

            int px = getPickerX();
            int py = getPickerY();
            if (mouseX >= px && mouseX < px + PICKER_WIDTH && mouseY >= py && mouseY < py + PICKER_HEIGHT) {
                return true;
            }

            this.open = false;
        }
        return false;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (open && inputFocused) {
            if ("0123456789ABCDEFabcdef#".indexOf(chr) < 0) return false;
            String next = hexSelected ? String.valueOf(chr) : hexInput + chr;
            if (next.matches("#?[0-9a-fA-F]{0,6}")) {
                hexSelected = false;
                hexInput = next;
                tryParseHexInput();
            }
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (visible && active && open) {
            if (inputFocused && Screen.isSelectAll(keyCode)) {
                hexSelected = true;
                return true;
            }
            if (Screen.isCopy(keyCode)) {
                copyHex();
                return true;
            }
            if (Screen.isPaste(keyCode)) {
                applySwatch(Minecraft.getInstance().keyboardHandler.getClipboard());
                return true;
            }
        }
        if (visible && active && isFocused() && !open && disclosure != null) {
            if (keyCode == 262 || keyCode == 263) {
                changeExpanded(keyCode == 262);
                return true;
            }
            if (keyCode == 257 || keyCode == 335 || keyCode == 32) {
                changeExpanded(!disclosure.isOpen());
                return true;
            }
        }
        if (open && inputFocused) {
            if (hexSelected && (keyCode == 259 || keyCode == 261)) {
                hexInput = "";
                hexSelected = false;
                return true;
            }
            if (keyCode == 259) {
                if (!hexInput.isEmpty()) {
                    hexInput = hexInput.substring(0, hexInput.length() - 1);
                    tryParseHexInput();
                }
                return true;
            }
            if (keyCode == 257 || keyCode == 335) {
                inputFocused = false;
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void tryParseHexInput() {
        String hex = hexInput;
        if (hex.startsWith("#")) hex = hex.substring(1);
        if (hex.length() == 6) {
            try {
                int colorVal = Integer.parseInt(hex, 16);
                int r = (colorVal >> 16) & 0xFF;
                int g = (colorVal >> 8) & 0xFF;
                int b = colorVal & 0xFF;
                float[] hsv = Color.RGBtoHSB(r, g, b, null);
                this.h = hsv[0];
                this.s = hsv[1];
                this.v = hsv[2];
                updateColor();
            } catch (NumberFormatException ignored) {}
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (open && button == 0 && dragMode != DragMode.NONE) {
            updateFromMouse(mouseX, mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.dragMode = DragMode.NONE;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void updateFromMouse(double mouseX, double mouseY) {
        int sbX = getSBX();
        int sbY = getSBY();
        int sbSize = getSBSize();

        if (dragMode == DragMode.SB_SQUARE) {
            this.s = Mth.clamp((float) (mouseX - sbX) / sbSize, 0, 1);
            this.v = Mth.clamp(1.0f - (float) (mouseY - sbY) / sbSize, 0, 1);
            updateColor();
        } else if (dragMode == DragMode.HUE_SLIDER) {
            this.h = Mth.clamp((float) (mouseX - sbX) / sbSize, 0, 1);
            updateColor();
        }
    }

    private void updateColor() {
        copiedUntil = 0;
        this.currentColor = getHexColor();
        if (!inputFocused) {
            this.hexInput = getHexNoAlpha();
        }
        if (onColorChanged != null) {
            onColorChanged.accept(this.currentColor);
        }
    }

    @Override
    public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        if (this.alpha <= 0.0f) return;
        refreshAutomaticColor();
        renderMainButton(context, mouseX, mouseY);
        if (open && !externalOverlay) {
            renderPicker(context, mouseX, mouseY);
        }
    }

    private void renderMainButton(GuiGraphics context, int mouseX, int mouseY) {
        boolean hovered = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
        boolean linked = locked && automaticColor != null;
        int background = linked ? 0xFFB0B0B0 : EditorStyle.PANEL_COLOR;
        context.fill(getX(), getY(), getX() + width, getY() + height, background);

        int labelX = getX() + (disclosure == null ? 6 : EditorStyle.DISCLOSURE_WIDTH);
        if (referenceColor != 0) {
            int top = getY() + height / 2 - 5;
            context.fill(labelX, top, labelX + 10, top + 10, 0xFF383838);
            context.fill(labelX + 1, top + 1, labelX + 9, top + 9, referenceColor);
            labelX += 14;
        }
        int labelRight = getX() + width - (automaticColor != null ? 54 : 38);
        var textRenderer = Minecraft.getInstance().font;
        int ink = linked ? 0xFF515151 : 0xFF222222;
        context.drawString(textRenderer, textRenderer.plainSubstrByWidth(getMessage().getString(), Math.max(0, labelRight - labelX)),
                labelX, getY() + (height - 8) / 2, ink, false);
        if (disclosure != null) {
            EditorStyle.disclosure(context, getX(), getY(), height, disclosure.progress(),
                    hovered && mouseX < getX() + EditorStyle.DISCLOSURE_WIDTH, ink);
        }

        if (automaticColor != null) {
            int cx = getX() + width - 44;
            EditorStyle.lock(context, cx, getY() + height / 2, locked);
        }

        int previewWidth = SWATCH_WIDTH;
        int previewHeight = SWATCH_HEIGHT;
        int previewX = swatchX();
        int previewY = swatchY();

        if (!linked && (hovered || open)) {
            context.renderOutline(previewX - 2, previewY - 2, previewWidth + 4, previewHeight + 4, 0xFFFFFFFF);
        }
        context.fill(previewX - 1, previewY - 1, previewX + previewWidth + 1, previewY + previewHeight + 1, 0xFF303030);
        try {
            String hex = currentColor.startsWith("#") ? currentColor.substring(1) : currentColor;
            if (hex.length() > 6) hex = hex.substring(hex.length() - 6);
            int colorInt = (int) Long.parseLong(hex, 16);
            context.fill(previewX, previewY, previewX + previewWidth, previewY + previewHeight,
                    0xFF000000 | (colorInt & 0xFFFFFF));
            if (linked && linkedTopColor != null) {
                context.fill(previewX, previewY, previewX + previewWidth, previewY + previewHeight / 2,
                        0xFF000000 | (linkedTopColor.getAsInt() & 0xFFFFFF));
            }
        } catch (Exception e) {
            context.fill(previewX, previewY, previewX + previewWidth, previewY + previewHeight, 0xFFFFFFFF);
        }
    }

    private boolean externalOverlay;

    public void setExternalOverlay(boolean externalOverlay) {
        this.externalOverlay = externalOverlay;
    }

    public void renderOverlay(GuiGraphics context, int mouseX, int mouseY) {
        if (open) renderPicker(context, mouseX, mouseY);
    }

    private void renderPicker(GuiGraphics context, int mouseX, int mouseY) {
        int px = getPickerX();
        int py = getPickerY();
        int sbX = getSBX();
        int sbY = getSBY();
        int sbSize = getSBSize();
        int hueY = getHueY();
        int inputY = getInputY();

        cursorTick++;

        context.pose().pushPose();
        context.pose().translate(0, 0, 400);

        EditorStyle.popupPanel(context, px, py, PICKER_WIDTH, PICKER_HEIGHT);

        for (int i = 0; i < sbSize; i++) {
            float s_val = (float) i / sbSize;
            int colorTop = Color.HSBtoRGB(h, s_val, 1.0f);
            int colorBottom = Color.HSBtoRGB(h, s_val, 0.0f);
            context.fillGradient(sbX + i, sbY, sbX + i + 1, sbY + sbSize,
                    0xFF000000 | (colorTop & 0xFFFFFF), 0xFF000000 | (colorBottom & 0xFFFFFF));
        }

        int markerX = sbX + (int) (s * sbSize);
        int markerY = sbY + (int) ((1.0f - v) * sbSize);
        context.fill(markerX - 2, markerY - 2, markerX + 2, markerY + 2, 0xFFFFFFFF);
        context.fill(markerX - 1, markerY - 1, markerX + 1, markerY + 1, 0xFF000000);

        for (int i = 0; i < sbSize; i++) {
            float h_val = (float) i / sbSize;
            int hueColor = Color.HSBtoRGB(h_val, 1.0f, 1.0f);
            context.fill(sbX + i, hueY, sbX + i + 1, hueY + HUE_HEIGHT, 0xFF000000 | (hueColor & 0xFFFFFF));
        }

        int hMarkerX = sbX + (int) (h * sbSize);
        context.fill(hMarkerX - 1, hueY - 2, hMarkerX + 1, hueY + HUE_HEIGHT + 2, 0xFFFFFFFF);

        int inputWidth = getCopyX() - sbX - 2;
        context.fill(sbX, inputY, sbX + inputWidth, inputY + INPUT_HEIGHT, 0xFF171717);
        if (inputFocused) context.renderOutline(sbX, inputY, inputWidth, INPUT_HEIGHT, 0xFFFFFFFF);

        var font = Minecraft.getInstance().font;
        String displayText = hexInput;
        if (inputFocused && hexSelected && !hexInput.isEmpty()) {
            int selectionWidth = Math.min(font.width(hexInput), inputWidth - 3);
            context.fill(sbX + 1, inputY + 1, sbX + 2 + selectionWidth, inputY + INPUT_HEIGHT - 1, 0xFF285AA6);
        } else if (inputFocused && (cursorTick / 10) % 2 == 0) {
            displayText += "_";
        }
        context.drawString(font, font.plainSubstrByWidth(displayText, inputWidth - 3),
                sbX + 2, inputY + 2, 0xFFFFFFFF, false);
        renderCopyButton(context, mouseX, mouseY);
        context.pose().popPose();
    }

    private void renderCopyButton(GuiGraphics draw, int mouseX, int mouseY) {
        int x = getCopyX(), y = getInputY();
        boolean hovered = overCopy(mouseX, mouseY);
        boolean copied = Util.getMillis() < copiedUntil;
        EditorStyle.button(draw, x, y, COPY_WIDTH, INPUT_HEIGHT, true, hovered, copied);
        if (copied) {
            PixelCheckIcon.draw(draw, x + 3, y + 2, 0xFFBCFF93);
        } else {
            draw.renderOutline(x + 3, y + 2, 6, 6, 0xFFFFFFFF);
            draw.fill(x + 5, y + 4, x + 11, y + 10, 0xFF414141);
            draw.renderOutline(x + 5, y + 4, 6, 6, 0xFFFFFFFF);
        }
        if (hovered) {
            Component hint = copied ? Component.translatable("text.magicaland.color.copied", hexColor())
                    : Component.translatable("text.magicaland.color.copy");
            draw.renderTooltip(Minecraft.getInstance().font, hint, mouseX, mouseY);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
        this.defaultButtonNarrationText(builder);
        if (disclosure != null) {
            builder.add(net.minecraft.client.gui.narration.NarratedElementType.USAGE,
                    Component.translatable(disclosureNarrationKey + (disclosure.isOpen() ? ".collapse" : ".expand")));
        }
    }
}
