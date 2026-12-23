package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.gui.widget.DropdownAnimation;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;
import top.elysianherd.magicaland.client.gui.widget.SettingsList;
import top.elysianherd.magicaland.client.render.BodyPalette;
import top.elysianherd.magicaland.client.render.ManeDye;
import top.elysianherd.magicaland.client.render.ManePalette;
import top.elysianherd.magicaland.client.render.ManePalette.Part;

final class ManeColorRow extends AbstractWidget {
    static final int ROWS = 3;
    private static final int NUMBER_WIDTH = 18;
    private static final int LOCK = 20;
    private static final int BUTTON = 20;
    private final ModelConfig config;
    private final Part part;
    private final PonyCustomPageContext context;
    private final SettingsList list;
    private final int row;
    private final int numberWidth;
    private final int cellWidth;
    private final ColorPicker[] pickers;
    private final int[] regions;
    private final DropdownAnimation disclosure;
    private final IntConsumer preview;
    private int cursor;
    private int tooltipIndex = -1;

    ManeColorRow(int x, int width, PonyCustomPageContext context, ModelConfig config, Part part,
            SettingsList list, DropdownAnimation disclosure) {
        this(x, width, context, config, part, list, disclosure, -1, null);
    }

    ManeColorRow(int x, int width, PonyCustomPageContext context, ModelConfig config, Part part, int row,
            SettingsList list, IntConsumer preview) {
        this(x, width, context, config, part, list, null, row, preview);
    }

    private ManeColorRow(int x, int width, PonyCustomPageContext context, ModelConfig config, Part part,
            SettingsList list, DropdownAnimation disclosure, int row, IntConsumer preview) {
        super(x, 0, width, BUTTON, ManePartTabs.label(part));
        this.context = context;
        this.config = config;
        this.part = part;
        this.row = row;
        this.list = list;
        this.disclosure = disclosure;
        this.preview = preview;
        int columns = row < 0 ? 1 : ManeDye.controlCount(config, part) / ROWS;
        cellWidth = columns == 1 ? width - disclosureWidth() : (width - 5) / 2;
        numberWidth = row < 0 ? 0 : NUMBER_WIDTH;
        pickers = new ColorPicker[columns];
        regions = new int[columns];
        for (int i = 0; i < pickers.length; i++) {
            int index = controlIndex(i);
            int region = row < 0 ? -1 : ManeDye.controlRegion(config, part, index);
            regions[i] = region;
            int swatchWidth = cellWidth - numberWidth - (hasLock() ? LOCK + 2 : 0);
            pickers[i] = new PartColorPicker(context, ManePage.stylePart(part), x, 0, swatchWidth, BUTTON,
                    label(index), BodyPalette.hex(color(region)), value -> {
                        if (region < 0) ManePalette.setBase(config, part, value);
                        else ManeDye.setColor(config, part, region, value);
                        ModelManager.requestSaveActiveModel();
                    });
            pickers[i].setFullSwatch(true);
            pickers[i].setExternalOverlay(true);
        }
        setMessage(pickers[0].getMessage());
    }

    private int controlIndex(int column) { return row + column * ROWS; }

    private Component label(int index) {
        return index < 0 ? ManePartTabs.label(part)
                : Component.translatable("text.magicaland.config.mane_dye.region", index + 1);
    }

    private boolean hasLock() { return row >= 0 || part != Part.FRONT; }

    private boolean locked(int region) {
        return region < 0 ? ManePalette.linked(config, part)
                : !config.maneDyeEnabled || ManeDye.linked(config, part, region);
    }

    private int color(int region) {
        return region < 0 || !config.maneDyeEnabled ? ManePalette.base(config, part)
                : ManeDye.colors(config, part, region).base();
    }

    private void toggle(int region) {
        context.focusPart(ManePage.stylePart(part));
        if (region < 0) ManePalette.setLinked(config, part, !locked(region));
        else if (locked(region)) ManeDye.unlockRegion(config, part, region);
        else ManeDye.setLinked(config, part, region, true);
        ModelManager.saveActiveModel();
        context.refreshKeepingScroll();
        playDownSound(Minecraft.getInstance().getSoundManager());
    }

    private int disclosureWidth() { return disclosure == null ? 0 : EditorStyle.DISCLOSURE_WIDTH; }
    private int left(int column) { return getX() + disclosureWidth() + column * (width - cellWidth); }
    private int top() { return getY() + (height - BUTTON) / 2; }

    private void layout() {
        for (int i = 0; i < pickers.length; i++) {
            pickers[i].setX(left(i) + numberWidth);
            pickers[i].setY(top());
        }
    }

    ColorPicker swatchAt(double x, double y) {
        if (!active || !visible || !clicked(x, y)) return null;
        layout();
        for (int i = 0; i < pickers.length; i++) {
            ColorPicker picker = pickers[i];
            if (!picker.overSwatch(x, y)) continue;
            int region = regions[i];
            picker.setLocked(locked(region));
            if (picker.isLocked()) picker.setColorSilent(BodyPalette.hex(color(region)));
            return picker;
        }
        return null;
    }

    private Component disclosureHint() {
        return Component.translatable("text.magicaland.customize.styles." + (disclosure.isOpen() ? "collapse_streaks" : "expand_streaks"));
    }

    private void toggleDisclosure() {
        disclosure.setOpen(!disclosure.isOpen());
        if (tooltipIndex == -2) setTooltip(Tooltip.create(disclosureHint()));
        playDownSound(Minecraft.getInstance().getSoundManager());
    }

    @Override
    public void renderWidget(GuiGraphics draw, int mouseX, int mouseY, float delta) {
        layout();
        boolean over = ColorPicker.openPicker == null && list.isMouseOver(mouseX, mouseY) && clicked(mouseX, mouseY);
        boolean overArrow = disclosure != null && over && mouseX < left(0);
        if (disclosure != null) {
            EditorStyle.disclosure(draw, getX(), getY(), height, disclosure.progress(), overArrow, 0xFF222222);
        }
        int tip = overArrow ? -2 : -1;
        for (int i = 0; i < pickers.length; i++) {
            int region = regions[i];
            int x = left(i);
            int right = x + cellWidth;
            boolean hovered = over && mouseX >= x && mouseX < right;
            boolean linked = locked(region);
            boolean overLock = hovered && hasLock() && mouseX >= right - LOCK;
            boolean overNumber = hovered && mouseX < x + numberWidth;
            if (region >= 0) {
                drawNumber(draw, x, controlIndex(i) + 1, overNumber);
                if (overNumber) preview.accept(region);
            }
            if (hovered && !overNumber && hasLock() && (linked || overLock)) tip = i;
            drawSwatch(draw, pickers[i], region, linked, hovered && !overNumber && !overLock);
            if (hasLock()) {
                EditorStyle.button(draw, right - LOCK, top(), LOCK, BUTTON, true, overLock, !linked);
                EditorStyle.lock(draw, right - LOCK / 2, top() + BUTTON / 2, linked);
            }
        }
        if (tip != tooltipIndex) {
            tooltipIndex = tip;
            Component hint = null;
            if (overArrow) hint = disclosureHint();
            else if (tip >= 0) {
                String action = locked(regions[tip]) ? "unlock" : "lock";
                hint = Component.translatable("text.magicaland.customize.styles." + action,
                        ManePartTabs.label(row < 0 ? Part.FRONT : part));
            }
            setTooltip(hint == null ? null : Tooltip.create(hint));
        }
        if (isFocused()) {
            draw.renderOutline(left(cursor) - 1, top() - 1, cellWidth + 2, BUTTON + 2, 0xFFFFFFFF);
        }
    }

    private void drawNumber(GuiGraphics draw, int x, int number, boolean hovered) {
        var font = Minecraft.getInstance().font;
        String text = Integer.toString(number);
        if (hovered) draw.fill(x, top() + 2, x + NUMBER_WIDTH - 2, top() + BUTTON - 2, 0xFFFFD234);
        draw.drawString(font, text, x + (NUMBER_WIDTH - 2 - font.width(text)) / 2, top() + 6, 0xFF27252B, false);
    }

    private void drawSwatch(GuiGraphics draw, ColorPicker picker, int region, boolean locked, boolean hovered) {
        int rgb = color(region);
        int x = picker.getX(), y = picker.getY(), right = x + picker.getWidth();
        draw.fill(x, y, right, y + BUTTON, 0xFFFFFFFF);
        draw.fill(x, y, right - 1, y + BUTTON - 1, hovered && !locked ? 0xFFFFEF9D : 0xFF39373F);
        draw.fill(x + 1, y + 1, right - 2, y + BUTTON - 2, 0xFF939197);
        draw.fill(x + 3, y + 3, right - 3, y + BUTTON - 3, locked ? 0xFF706F76 : 0xFF000000 | rgb);
        if (region >= 0) return;
        var font = Minecraft.getInstance().font;
        String caption = locked ? Component.translatable("text.magicaland.customize.styles.follow_front").getString()
                : BodyPalette.hex(rgb);
        int ink = !locked && (rgb >> 16 & 255) * 3 + (rgb >> 8 & 255) * 6 + (rgb & 255) > 1480
                ? 0xFF1E1B23 : 0xFFFFFFFF;
        int w = font.width(caption);
        if (w + 8 <= picker.getWidth())
            draw.drawString(font, caption, (x + right - w) / 2, y + 6, ink, ink == 0xFFFFFFFF);
        else if (locked) draw.fill((x + right) / 2 - 4, y + 6, (x + right) / 2 + 4, y + 14, 0xFF000000 | rgb);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (!active || !visible || button != 0 || !clicked(x, y)) return false;
        layout();
        if (disclosure != null && x < left(0)) {
            toggleDisclosure();
            return true;
        }
        for (int i = 0; i < pickers.length; i++) {
            int right = left(i) + cellWidth;
            if (x < left(i) || x >= right) continue;
            cursor = i;
            setMessage(pickers[i].getMessage());
            int region = regions[i];
            if (x < left(i) + numberWidth) return true;
            if (hasLock() && x >= right - LOCK && y >= top() && y < top() + BUTTON) {
                toggle(region);
                return true;
            }
            if (locked(region)) return true;
            return pickers[i].mouseClicked(x, y, button);
        }
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (!active || !visible) return false;
        for (var picker : pickers) if (picker.open) return picker.keyPressed(key, scanCode, modifiers);
        if (!isFocused()) return false;
        if (key == 262 || key == 263) {
            if (row < 0) {
                if (disclosure == null) return false;
                if (disclosure.isOpen() != (key == 262)) toggleDisclosure();
            } else {
                cursor = key == 262 ? pickers.length - 1 : 0;
                setMessage(pickers[cursor].getMessage());
            }
            return true;
        }
        if (key != 257 && key != 335 && key != 32) return false;
        if (hasLock() && (key == 32 || locked(regions[cursor]))) toggle(regions[cursor]);
        else {
            layout();
            ColorPicker picker = pickers[cursor];
            return picker.mouseClicked(picker.getX() + 1, picker.getY() + 1, 0);
        }
        return true;
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        for (var picker : pickers) if (picker.open) return picker.charTyped(c, modifiers);
        return false;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
        defaultButtonNarrationText(builder);
        if (disclosure != null) builder.add(NarratedElementType.USAGE, disclosureHint());
    }
}
