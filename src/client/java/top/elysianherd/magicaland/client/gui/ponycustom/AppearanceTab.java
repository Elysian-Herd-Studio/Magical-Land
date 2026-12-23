package top.elysianherd.magicaland.client.gui.ponycustom;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
import top.elysianherd.magicaland.client.gui.ponycustom.PonyCustomPageContext.Page;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;

public final class AppearanceTab extends AbstractButton {
    private static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath("magicaland", "textures/gui/appearance_tabs.png");
    private static final int CELL = 112;
    private static final int SHEET = CELL * 3;
    private static final long MARK_INTERVAL_MS = 4_000L;

    public enum Icon {
        BODY(Page.BODY, "body"),
        MANE(Page.MANE, "mane"),
        FACE(Page.FACE, "face"),
        CUTIE_MARK(Page.CUTIE_MARK, "cutie_mark");

        public final Page page;
        private final Component label;

        Icon(Page page, String name) {
            this.page = page;
            this.label = Component.translatable("text.magicaland.customize.category." + name);
        }
    }

    private final Icon icon;
    private final boolean selected;
    private final long openedAtMs;
    private final Runnable select;

    public AppearanceTab(CustomizationLayout.Rect rect, Icon icon, boolean selected,
            long openedAtMs, Runnable select) {
        super(rect.x(), rect.y(), rect.width(), rect.height(), icon.label);
        this.icon = icon;
        this.selected = selected;
        this.openedAtMs = openedAtMs;
        this.select = select;
        setTooltip(Tooltip.create(icon.label));
    }

    @Override public void onPress() { select.run(); }
    @Override protected void updateWidgetNarration(NarrationElementOutput builder) {
        defaultButtonNarrationText(builder);
    }

    @Override public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        int left = getX() + (selected ? 0 : 2);
        int right = getX() + width;
        int y = getY();
        EditorStyle.frame(context, left, y, right - left, height,
                selected ? 0xFFC6C6C6 : isHoveredOrFocused() ? 0xFFA6B0C5 : 0xFF888888);
        if (selected) context.fill(right - 3, y + 3, right + 2, y + height - 3, 0xFFC6C6C6);
        if (isFocused()) context.renderOutline(left, y, right - left, height, 0xFFFFE397);

        int cell = icon.ordinal();
        if (icon == Icon.CUTIE_MARK) {
            long elapsed = Util.getMillis() - openedAtMs;
            cell += (int) (elapsed / MARK_INTERVAL_MS % 6);
        }
        int size = width - 4;
        int x = left + (right - left - size) / 2;
        int top = y + (height - size) / 2;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.blit(ICONS, x, top, size, size, cell % 3 * CELL, cell / 3 * CELL, CELL, CELL, SHEET, SHEET);
        RenderSystem.disableBlend();
    }
}
