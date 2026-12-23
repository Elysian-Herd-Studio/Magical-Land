package top.elysianherd.magicaland.client.gui.ponycustom;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import top.elysianherd.magicaland.client.gui.ponycustom.PonyCustomPageContext.Page;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;

public final class AppearanceTab extends PressableWidget {
    private static final Identifier ICONS = new Identifier("magicaland", "textures/gui/appearance_tabs.png");
    private static final int CELL = 112;
    private static final int SHEET = CELL * 3;
    private static final long MARK_INTERVAL_MS = 4_000L;

    public enum Icon {
        BODY(Page.BODY, "body"),
        MANE(Page.MANE, "mane"),
        FACE(Page.FACE, "face"),
        CUTIE_MARK(Page.CUTIE_MARK, "cutie_mark");

        public final Page page;
        private final Text label;

        Icon(Page page, String name) {
            this.page = page;
            this.label = Text.translatable("text.magicaland.customize.category." + name);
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
        setTooltip(Tooltip.of(icon.label));
    }

    @Override public void onPress() { select.run(); }
    @Override protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }

    @Override public void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
        int left = getX() + (selected ? 0 : 2);
        int right = getX() + width;
        int y = getY();
        EditorStyle.sideTab(context, left, y, right, height, selected, isSelected(), isFocused());

        int cell = icon.ordinal();
        if (icon == Icon.CUTIE_MARK) {
            long elapsed = Util.getMeasuringTimeMs() - openedAtMs;
            cell += (int) (elapsed / MARK_INTERVAL_MS % 6);
        }
        int size = width - 4;
        int x = left + (right - left - size) / 2;
        int top = y + (height - size) / 2;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.drawTexture(ICONS, x, top, size, size, cell % 3 * CELL, cell / 3 * CELL, CELL, CELL, SHEET, SHEET);
        RenderSystem.disableBlend();
    }
}
