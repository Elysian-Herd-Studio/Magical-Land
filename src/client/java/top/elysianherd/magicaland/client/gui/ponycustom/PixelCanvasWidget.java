package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import top.elysianherd.magicaland.client.gui.ponycustom.BodyPaintTools.Button;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.client.gui.ponycustom.PixelCanvasHistory.Tool;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.render.BodyColorRamp;
import top.elysianherd.magicaland.cutiemark.CutieMarkData;
import static top.elysianherd.magicaland.client.gui.ponycustom.PixelCanvasHistory.SWATCH_COUNT;

public final class PixelCanvasWidget extends AbstractWidget {
    private static final Button[] TOOLS = {Button.BRUSH, Button.ERASE, Button.SAMPLE, Button.UNDO, Button.REDO, Button.PALETTE};
    private static final int GROUP_GAP = 3;
    private static final int STRIP_MARGIN = 10;
    private static final int SWATCH_GAP = 2, ROW_GAP = 4;
    private final PixelCanvasHistory editor;
    private final BooleanSupplier currentDraft;
    private final ColorPicker picker;
    private final WidgetTooltipHolder slotTooltip = new WidgetTooltipHolder();
    private final int cell, toolSize;
    private int viewportTop = Integer.MIN_VALUE, viewportBottom = Integer.MAX_VALUE;
    private int keyboardX, keyboardY;
    private Button hover;
    private int hoverSwatch = -1;

    public PixelCanvasWidget(int x, int width, int maxHeight, PixelCanvasHistory editor, BooleanSupplier currentDraft) {
        super(x, 0, width, side(width, maxHeight) + 4, Component.translatable("text.magicaland.customize.mark.canvas"));
        this.editor = editor;
        this.currentDraft = currentDraft;
        cell = (height - 4) / CutieMarkData.SIZE;
        height += ROW_GAP + swatchHeight(side());
        toolSize = Math.min(24, Math.min(width - side() - STRIP_MARGIN, (side() - 2 * GROUP_GAP - 6) / TOOLS.length));
        picker = new ColorPicker(x, 0, toolSize, toolSize, Button.PALETTE.label, colorHex(), color -> {
            editor.color(BodyColorRamp.rgb(color));
            editor.tool(Tool.BRUSH);
        });
        picker.setExternalOverlay(true);
        picker.setPopupOnLeft(true);
    }

    private String colorHex() { return String.format("#%08X", editor.color()); }

    private static int side(int width, int maxHeight) {
        int room = Math.min(width - 18 - STRIP_MARGIN, maxHeight - 4);
        int side = Math.min(18, room / CutieMarkData.SIZE) * CutieMarkData.SIZE;
        while (side > CutieMarkData.SIZE && side + ROW_GAP + swatchHeight(side) + 4 > maxHeight)
            side -= CutieMarkData.SIZE;
        return Math.max(CutieMarkData.SIZE, side);
    }

    private static int swatchHeight(int side) {
        return Math.min(24, (side + SWATCH_GAP) / SWATCH_COUNT - SWATCH_GAP);
    }

    public void setViewport(int top, int bottom) { viewportTop = top; viewportBottom = bottom; }
    private int side() { return cell * CutieMarkData.SIZE; }
    private int stripLeft() { return getX() + (width - side() - toolSize - STRIP_MARGIN) / 2 + 3; }
    private int left() { return stripLeft() + toolSize + 6; }
    private int top() { return getY() + 2; }
    private int pixelX(double x) { return (int) Math.floor((x - left()) / cell); }
    private int pixelY(double y) { return (int) Math.floor((y - top()) / cell); }
    private boolean overCanvas(double x, double y) {
        return y >= viewportTop && y < viewportBottom && x >= left() && x < left() + side()
                && y >= top() && y < top() + side();
    }

    Rect toolSlot(int index) {
        int start = top() + (side() - toolSize * TOOLS.length - 2 * GROUP_GAP) / 2;
        int gap = TOOLS[index] == Button.PALETTE ? 2 * GROUP_GAP : index >= 3 ? GROUP_GAP : 0;
        return new Rect(stripLeft(), start + index * toolSize + gap, toolSize, toolSize);
    }

    private Button toolAt(double x, double y) {
        if (y < viewportTop || y >= viewportBottom || x < stripLeft() || x >= stripLeft() + toolSize) return null;
        for (int i = 0; i < TOOLS.length; i++) if (toolSlot(i).contains(x, y)) return TOOLS[i];
        return null;
    }

    private Rect swatchSlot(int index) {
        int span = side() + SWATCH_GAP;
        int start = span * index / SWATCH_COUNT;
        int end = span * (index + 1) / SWATCH_COUNT - SWATCH_GAP;
        return new Rect(left() + start, top() + side() + ROW_GAP, end - start, swatchHeight(side()));
    }

    private int swatchAt(double x, double y) {
        if (y < viewportTop || y >= viewportBottom || y < top() + side() + ROW_GAP) return -1;
        for (int i = 0; i < SWATCH_COUNT; i++) if (swatchSlot(i).contains(x, y)) return i;
        return -1;
    }

    private void useSwatch(int index) {
        editor.color(editor.recentColor(index));
        editor.tool(Tool.BRUSH);
        picker.setColorSilent(colorHex());
    }

    private boolean enabled(Button button) {
        return active && switch (button) {
            case UNDO -> editor.canUndo();
            case REDO -> editor.canRedo();
            default -> true;
        };
    }

    private void press(Button button) {
        switch (button) {
            case BRUSH -> editor.tool(Tool.BRUSH);
            case ERASE -> editor.tool(Tool.ERASER);
            case SAMPLE -> editor.tool(Tool.PICKER);
            case UNDO -> editor.undo();
            case REDO -> editor.redo();
            case PALETTE -> {
                editor.finishStroke();
                Rect slot = toolSlot(TOOLS.length - 1);
                picker.setX(slot.x());
                picker.setY(slot.y());
                picker.mouseClicked(slot.x() + 1, slot.y() + 1, 0);
            }
            default -> throw new IllegalArgumentException(button.name());
        }
    }

    private void beginStroke() {
        boolean sampling = editor.tool() == Tool.PICKER;
        editor.beginStroke(keyboardX, keyboardY);
        if (sampling && editor.tool() == Tool.BRUSH) picker.setColorSilent(colorHex());
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (!active || !visible || !currentDraft.getAsBoolean() || button != 0 || ColorPicker.openPicker != null) return false;
        Button target = toolAt(x, y);
        if (target != null) {
            if (enabled(target)) {
                press(target);
                if (target != Button.PALETTE) playDownSound(Minecraft.getInstance().getSoundManager());
            }
            return true;
        }
        int swatch = swatchAt(x, y);
        if (swatch >= 0) {
            useSwatch(swatch);
            playDownSound(Minecraft.getInstance().getSoundManager());
            return true;
        }
        if (!overCanvas(x, y)) return false;
        keyboardX = pixelX(x); keyboardY = pixelY(y);
        beginStroke();
        return true;
    }
    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (button != 0 || !editor.drawing()) return false;
        if (!currentDraft.getAsBoolean()) { editor.finishStroke(); return true; }
        if (overCanvas(x, y)) editor.continueStroke(pixelX(x), pixelY(y));
        else editor.continueStroke(-1, -1);
        return true;
    }
    @Override public boolean mouseReleased(double x, double y, int button) {
        if (button != 0 || !editor.drawing()) return false;
        editor.finishStroke();
        return true;
    }
    @Override public boolean charTyped(char chr, int modifiers) {
        return picker.open && picker.charTyped(chr, modifiers);
    }

    @Override public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (!active || !visible || !isFocused() || !currentDraft.getAsBoolean()) return false;
        if (picker.open) return picker.keyPressed(key, scanCode, modifiers);
        if (ColorPicker.openPicker != null) return false;
        if ((modifiers & (GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER)) != 0) {
            if (key != GLFW.GLFW_KEY_Z && key != GLFW.GLFW_KEY_Y) return false;
            press(key == GLFW.GLFW_KEY_Y || (modifiers & GLFW.GLFW_MOD_SHIFT) != 0 ? Button.REDO : Button.UNDO);
            return true;
        }
        if (modifiers == 0) {
            if (key >= GLFW.GLFW_KEY_1 && key < GLFW.GLFW_KEY_1 + SWATCH_COUNT) {
                useSwatch(key - GLFW.GLFW_KEY_1);
                return true;
            }
            if (key == GLFW.GLFW_KEY_B) { press(Button.BRUSH); return true; }
            if (key == GLFW.GLFW_KEY_E) { press(Button.ERASE); return true; }
            if (key == GLFW.GLFW_KEY_I) { press(Button.SAMPLE); return true; }
            if (key == GLFW.GLFW_KEY_C) { press(Button.PALETTE); return true; }
        }
        if (key >= 262 && key <= 265) {
            if (key == 262) keyboardX = Math.min(CutieMarkData.SIZE - 1, keyboardX + 1);
            if (key == 263) keyboardX = Math.max(0, keyboardX - 1);
            if (key == 264) keyboardY = Math.min(CutieMarkData.SIZE - 1, keyboardY + 1);
            if (key == 265) keyboardY = Math.max(0, keyboardY - 1);
            return true;
        }
        if (key == 32 || key == 257 || key == 335) {
            beginStroke();
            editor.finishStroke();
            return true;
        }
        return false;
    }
    @Override public void renderWidget(GuiGraphics draw, int mouseX, int mouseY, float delta) {
        renderTools(draw, mouseX, mouseY);
        renderSwatches(draw);
        draw.renderOutline(left() - 1, top() - 1, side() + 2, side() + 2, 0xFF292626);
        int[] pixels = editor.pixels();
        for (int y = 0; y < CutieMarkData.SIZE; y++) for (int x = 0; x < CutieMarkData.SIZE; x++) {
            int color = pixels[y * CutieMarkData.SIZE + x];
            if ((color >>> 24) == 0) color = ((x + y) & 1) == 0 ? 0x66333B49 : 0x66485263;
            int px = left() + x * cell, py = top() + y * cell;
            draw.fill(px, py, px + cell, py + cell, color);
        }
        int hx = -1, hy = -1;
        if (ColorPicker.openPicker != null) return;
        if (overCanvas(mouseX, mouseY)) { hx = pixelX(mouseX); hy = pixelY(mouseY); }
        else if (isFocused() && hover == null && hoverSwatch < 0) { hx = keyboardX; hy = keyboardY; }
        if (hx >= 0) draw.renderOutline(left() + hx * cell, top() + hy * cell, cell, cell, 0xFFFFFFFF);
    }

    private void renderTools(GuiGraphics draw, int mouseX, int mouseY) {
        boolean canHover = isHovered() && ColorPicker.openPicker == null;
        Button target = canHover ? toolAt(mouseX, mouseY) : null;
        int swatch = canHover ? swatchAt(mouseX, mouseY) : -1;
        if (target != hover || swatch != hoverSwatch) {
            hover = target;
            hoverSwatch = swatch;
            if (swatch >= 0) slotTooltip.set(Tooltip.create(Component.literal(
                    String.format("#%06X  [%d]", editor.recentColor(swatch) & 0xFFFFFF, swatch + 1))));
            else slotTooltip.set(hover == null ? null : Tooltip.create(hover.hint()));
        }
        Button selected = switch (editor.tool()) {
            case BRUSH -> Button.BRUSH;
            case ERASER -> Button.ERASE;
            case PICKER -> Button.SAMPLE;
        };
        Rect first = toolSlot(0);
        BodyPaintTools.panel(draw, new Rect(first.x() - 2, first.y() - 2,
                toolSize + 4, toolSize * TOOLS.length + 2 * GROUP_GAP + 4));
        for (int i = 0; i < TOOLS.length; i++) {
            Rect slot = toolSlot(i);
            Button tool = TOOLS[i];
            boolean available = enabled(tool);
            boolean palette = tool == Button.PALETTE;
            if (hover == tool) renderSlotTooltip(slot);
            BodyPaintTools.buttonBackground(draw, slot, tool, hover == tool && available, palette ? picker.open : selected == tool);
            if (palette) BodyPaintTools.swatch(draw, slot.x() + 3, slot.y() + 3, toolSize - 6, editor.color());
            else PaintIcon.draw(draw, tool, slot.x() + toolSize / 2, slot.y() + toolSize / 2, available, editor.color());
        }
    }

    private void renderSwatches(GuiGraphics draw) {
        for (int i = 0; i < SWATCH_COUNT; i++) {
            Rect r = swatchSlot(i);
            int color = editor.recentColor(i);
            if (i == hoverSwatch) renderSlotTooltip(r);
            draw.fill(r.x(), r.y(), r.right(), r.bottom(), color);
            draw.renderOutline(r.x(), r.y(), r.width(), r.height(), i == hoverSwatch ? 0xFFFFFFFF : 0xFF3B353C);
            if (editor.tool() == Tool.BRUSH && color == editor.color()) {
                draw.renderOutline(r.x() + 1, r.y() + 1, r.width() - 2, r.height() - 2, 0xFFFFFFFF);
                draw.renderOutline(r.x() + 2, r.y() + 2, r.width() - 4, r.height() - 4, 0xFF272332);
            }
        }
    }

    private void renderSlotTooltip(Rect slot) {
        slotTooltip.refreshTooltipForNextRenderPass(true, isFocused(), new ScreenRectangle(slot.x(), slot.y(), slot.width(), slot.height()));
    }

    @Override protected void updateWidgetNarration(NarrationElementOutput builder) {
        defaultButtonNarrationText(builder);
        slotTooltip.updateNarration(builder);
    }
}
