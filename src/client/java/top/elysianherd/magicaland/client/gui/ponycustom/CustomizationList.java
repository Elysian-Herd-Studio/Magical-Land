package top.elysianherd.magicaland.client.gui.ponycustom;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;
import top.elysianherd.magicaland.client.gui.widget.SettingsList;

public final class CustomizationList extends SettingsList {
    private final CustomizationLayout.Rect bounds;

    public CustomizationList(MinecraftClient client, CustomizationLayout.Rect bounds) {
        super(client, bounds.width(), bounds.y() + 4, bounds.bottom() - 4, 24);
        this.bounds = bounds;
        setX(bounds.x());
    }

    @Override public int getRowLeft() { return getX() + 6; }
    @Override protected int getScrollbarX() { return getRight() - 10; }

    @Override
    public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        for (Entry entry : children()) {
            if (entry.widget instanceof ColorPicker picker) picker.setExternalOverlay(true);
            if (entry.widget instanceof StyleGridWidget grid) grid.setViewport(bounds.y(), bounds.bottom());
            if (entry.widget instanceof PixelCanvasWidget canvas) canvas.setViewport(bounds.y(), bounds.bottom());
        }
        EditorStyle.enablePanelScissor(context, bounds.x(), getY(), bounds.right(), getBottom());
        try {
            super.renderWidget(context, mouseX, mouseY, delta);
        } finally {
            context.disableScissor();
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (!bounds.contains(x, y)) return false;
        boolean clicked = super.mouseClicked(x, y, button);
        if (clicked && ColorPicker.openPicker != null && getFocused() != null) {
            var widget = getFocused().widget;
            ensureWidgetAreaVisible(widget, 0, widget.getHeight());
        }
        return clicked;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double amount) {
        if (!bounds.contains(x, y) || ColorPicker.openPicker != null) return false;
        return super.mouseScrolled(x, y, horizontal, amount);
    }
}
