package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;
import top.elysianherd.magicaland.client.gui.widget.HorizontalTabBar;
import top.elysianherd.magicaland.cutiemark.CutieMarkData;
import static top.elysianherd.magicaland.client.gui.ponycustom.CutieMarkPage.tr;

final class CutieMarkTabs extends AbstractWidget {
    private static final int LOCK = 2, MIRROR = 3;
    private static final int SIZE = CutieMarkData.SIZE;
    private final ModelConfig config;
    private final PixelCanvasHistory editor;
    private final HorizontalTabBar sideTabs;
    private final Consumer<Boolean> focusSide;
    private final Runnable toggleLink;
    private final String[] data = new String[2];
    private final int[][] previews = new int[2][];
    private int cursor;
    private int lastTip = -1;

    CutieMarkTabs(int x, int width, ModelConfig config, PixelCanvasHistory editor, HorizontalTabBar sideTabs,
            Consumer<Boolean> focusSide, Runnable toggleLink) {
        super(x, 0, width, 20, tr(editor.left() ? "left" : "right"));
        this.config = config;
        this.editor = editor;
        this.sideTabs = sideTabs;
        this.focusSide = focusSide;
        this.toggleLink = toggleLink;
        cursor = editor.left() ? 0 : 1;
    }

    private int left(int i) {
        return getX() + switch (i) {
            case LOCK -> width - 42;
            case MIRROR -> width - 20;
            default -> (width - 46) * i / 2;
        };
    }

    private int right(int i) {
        return i < LOCK ? getX() + (width - 46) * (i + 1) / 2 : left(i) + 20;
    }

    private int at(double x, double y) {
        if (!active || !visible || ColorPicker.openPicker != null || !clicked(x, y)) return -1;
        for (int i = 0; i <= MIRROR; i++) if (x >= left(i) && x < right(i)) return i;
        return -1;
    }

    private Component label(int i) {
        return switch (i) {
            case LOCK -> tr(editor.linked() ? "unlink" : "link");
            case MIRROR -> editor.linked() ? tr("mirror_linked")
                    : Component.translatable("text.magicaland.customize.mark.mirror_side", tr(editor.left() ? "left" : "right"));
            default -> tr(i == 0 ? "left" : "right");
        };
    }

    private void activate(int i) {
        cursor = i;
        if (i == LOCK) toggleLink.run();
        else if (i == MIRROR) editor.mirror();
        else {
            editor.side(i == 0);
            focusSide.accept(i == 0);
        }
        setMessage(label(i));
        playDownSound(Minecraft.getInstance().getSoundManager());
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        initSideTabs();
        if (sideTabs.mouseClicked(x, y, button,
                active && visible && ColorPicker.openPicker == null, this::activate)) return true;
        int i = at(x, y);
        if (button != 0 || i < 0) return false;
        activate(i);
        return true;
    }

    @Override public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (!active || !visible || !isFocused() || ColorPicker.openPicker != null) return false;
        if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_LEFT) {
            cursor = Math.floorMod(cursor + (key == GLFW.GLFW_KEY_RIGHT ? 1 : -1), 4);
            setMessage(label(cursor));
            return true;
        }
        if (key != GLFW.GLFW_KEY_ENTER && key != GLFW.GLFW_KEY_KP_ENTER && key != GLFW.GLFW_KEY_SPACE) return false;
        activate(cursor);
        return true;
    }

    @Override public void renderWidget(GuiGraphics draw, int mouseX, int mouseY, float delta) {
        int over = at(mouseX, mouseY), y = getY();
        initSideTabs();
        sideTabs.render(draw, mouseX, mouseY,
                active && visible && ColorPicker.openPicker == null,
                (context, font, name, index, left, top, cellWidth, color) ->
                        drawSide(context, index, name, left, top, cellWidth, color));
        EditorStyle.button(draw, left(LOCK), y, 20, 20, active, over == LOCK, !editor.linked());
        EditorStyle.lock(draw, left(LOCK) + 10, y + 10, editor.linked());
        EditorStyle.button(draw, left(MIRROR), y, 20, 20, active, over == MIRROR, false);
        drawMirror(draw, left(MIRROR) + 10, y + 10);
        int tip = over < LOCK ? -1 : over * 4 + (editor.linked() ? 2 : 0) + (editor.left() ? 1 : 0);
        if (tip != lastTip) {
            setTooltip(tip == -1 ? null : Tooltip.create(label(over)));
            lastTip = tip;
        }
        if (isFocused() && over < 0) draw.renderOutline(left(cursor), y, right(cursor) - left(cursor), height, 0xFFFFFFFF);
    }

    private void initSideTabs() {
        sideTabs.init(getX(), getY(), Math.max(1, (width - 46) / 2), editor.left() ? 0 : 1);
    }

    private void drawSide(GuiGraphics draw, int i, Component name, int left, int y, int available, int color) {
        var font = Minecraft.getInstance().font;
        int textWidth = font.width(name);
        boolean showPreview = available >= SIZE + 6 + textWidth;
        int x = left + (available - textWidth - (showPreview ? SIZE + 4 : 0)) / 2;
        if (showPreview) {
            String current = config.cutieMarkData(i == 0);
            if (!current.equals(data[i])) {
                data[i] = current;
                previews[i] = CutieMarkData.mirror(CutieMarkData.decode(current));
            }
            draw.fill(x - 1, y + 2, x + SIZE + 1, y + 4 + SIZE, 0xFF534F52);
            draw.fill(x, y + 3, x + SIZE, y + 3 + SIZE, 0xFF929297);
            for (int k = 0; k < previews[i].length; k++) {
                int pixelColor = previews[i][k];
                if (pixelColor == 0) continue;
                int px = x + k % SIZE, py = y + 3 + k / SIZE;
                draw.fill(px, py, px + 1, py + 1, pixelColor);
            }
            x += SIZE + 4;
        }
        draw.drawString(font, name, x, y + 6, color, false);
    }

    private static void drawMirror(GuiGraphics draw, int x, int y) {
        for (int j = -6; j <= 6; j += 3) draw.fill(x, y + j, x + 1, y + j + 1, 0xFFFFFFFF);
        for (int j = 0; j < 5; j++) {
            draw.fill(x - 6 + j, y - j, x - 5 + j, y + j + 1, 0xFFFFFDF2);
            draw.fill(x + 6 - j, y - j, x + 7 - j, y + j + 1, 0xFF9DDAFF);
        }
    }

    @Override protected void updateWidgetNarration(NarrationElementOutput builder) {
        defaultButtonNarrationText(builder);
    }
}
