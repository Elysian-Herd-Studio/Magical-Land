package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.function.IntConsumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;
import top.elysianherd.magicaland.client.gui.widget.SettingsList;
import top.elysianherd.magicaland.client.render.BodyPalette;
import top.elysianherd.magicaland.client.render.ManeDye;
import top.elysianherd.magicaland.client.render.ManePalette;
import top.elysianherd.magicaland.client.render.ManePalette.Part;

final class ManeColorRow extends ClickableWidget {
    private static final int LOCK = 20;
    private static final int BUTTON = 20;
    private final ModelConfig config;
    private final Part part;
    private final PonyCustomPageContext context;
    private final SettingsList list;
    private final int first;
    private final int thumbnail;
    private final int cellWidth;
    private final ColorPicker[] pickers;
    private final int[] regions;
    private final Runnable disclosure;
    private final boolean expanded;
    private final IntConsumer preview;
    private int cursor;
    private int tooltipIndex = -1;

    ManeColorRow(int x, int width, PonyCustomPageContext context, ModelConfig config, Part part,
            SettingsList list, boolean expanded, Runnable disclosure) {
        this(x, width, context, config, part, list, expanded, disclosure, -1, 1, null);
    }

    ManeColorRow(int x, int width, PonyCustomPageContext context, ModelConfig config, Part part, int first,
            int columns, SettingsList list, IntConsumer preview) {
        this(x, width, context, config, part, list, false, null, first, columns, preview);
    }

    private ManeColorRow(int x, int width, PonyCustomPageContext context, ModelConfig config, Part part,
            SettingsList list, boolean expanded, Runnable disclosure, int first, int columns, IntConsumer preview) {
        super(x, 0, width, first < 0 ? BUTTON : 31, ManePartTabs.label(part));
        this.context = context;
        this.config = config;
        this.part = part;
        this.first = first;
        this.list = list;
        this.expanded = expanded;
        this.disclosure = disclosure;
        this.preview = preview;
        cellWidth = columns == 1 ? width - disclosureWidth() : (width - 5) / 2;
        thumbnail = first < 0 ? 0 : Math.min(35, cellWidth * 2 / 5);
        pickers = new ColorPicker[columns];
        regions = new int[columns];
        for (int i = 0; i < pickers.length; i++) {
            int region = first < 0 ? -1 : ManeDye.controlRegion(config, part, first + i);
            regions[i] = region;
            int swatchWidth = cellWidth - thumbnail - (hasLock() ? LOCK + 2 : 0);
            pickers[i] = new PartColorPicker(context, ManePage.stylePart(part), x, 0, swatchWidth, BUTTON,
                    label(first + i), BodyPalette.hex(color(region)), value -> {
                        if (region < 0) ManePalette.setBase(config, part, value);
                        else ManeDye.setColor(config, part, region, value);
                        ModelManager.requestSaveActiveModel();
                    });
            pickers[i].setExternalOverlay(true);
        }
    }

    private Text label(int index) {
        return index < 0 ? ManePartTabs.label(part)
                : Text.translatable("text.magicaland.config.mane_dye.region", index + 1);
    }

    private boolean hasLock() { return first >= 0 || part != Part.FRONT; }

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
        playDownSound(MinecraftClient.getInstance().getSoundManager());
    }

    private int disclosureWidth() { return disclosure == null ? 0 : EditorStyle.DISCLOSURE_WIDTH; }
    private int left(int column) { return getX() + disclosureWidth() + column * (width - cellWidth); }
    private int top() { return getY() + (height - BUTTON) / 2; }

    private void layout() {
        for (int i = 0; i < pickers.length; i++) {
            pickers[i].setX(left(i) + thumbnail);
            pickers[i].setY(top());
        }
    }

    private Text disclosureHint() {
        return Text.translatable("text.magicaland.customize.styles." + (expanded ? "collapse_streaks" : "expand_streaks"));
    }

    private void toggleDisclosure() {
        disclosure.run();
        playDownSound(MinecraftClient.getInstance().getSoundManager());
    }

    @Override
    public void renderButton(DrawContext draw, int mouseX, int mouseY, float delta) {
        layout();
        boolean over = ColorPicker.openPicker == null && list.isMouseOver(mouseX, mouseY) && clicked(mouseX, mouseY);
        boolean overArrow = disclosure != null && over && mouseX < left(0);
        if (disclosure != null) {
            EditorStyle.disclosure(draw, getX(), getY(), height, expanded, overArrow, 0xFF222222);
        }
        int tip = overArrow ? -2 : -1;
        for (int i = 0; i < pickers.length; i++) {
            int region = regions[i];
            int x = left(i);
            int right = x + cellWidth;
            boolean hovered = over && mouseX >= x && mouseX < right;
            boolean linked = locked(region);
            boolean overLock = hovered && hasLock() && mouseX >= right - LOCK;
            if (region >= 0) {
                PonyStyleThumbnails.renderRegion(draw, config, part, region, x, getY(), thumbnail - 1, height);
                if (hovered && mouseX < x + thumbnail) preview.accept(region);
            }
            if (hovered && mouseX >= x + thumbnail && hasLock() && (linked || overLock)) tip = i;
            drawSwatch(draw, pickers[i], region, linked, hovered && !overLock);
            if (hasLock()) {
                EditorStyle.button(draw, right - LOCK, top(), LOCK, BUTTON, true, overLock, !linked);
                EditorStyle.lock(draw, right - LOCK / 2, top() + BUTTON / 2, linked);
            }
        }
        if (tip != tooltipIndex) {
            tooltipIndex = tip;
            Text hint = null;
            if (overArrow) hint = disclosureHint();
            else if (tip >= 0) {
                String action = !locked(regions[tip]) ? "lock" : first < 0 ? "unlock" : "unlock_streak";
                hint = Text.translatable("text.magicaland.customize.styles." + action,
                        ManePartTabs.label(first < 0 ? Part.FRONT : part));
            }
            setTooltip(hint == null ? null : Tooltip.of(hint));
        }
        if (isFocused()) {
            draw.drawBorder(left(cursor) - 1, top() - 1, cellWidth + 2, BUTTON + 2, 0xFFFFFFFF);
        }
    }

    private void drawSwatch(DrawContext draw, ColorPicker picker, int region, boolean locked, boolean hovered) {
        int rgb = color(region);
        int x = picker.getX(), y = picker.getY(), right = x + picker.getWidth();
        draw.fill(x, y, right, y + BUTTON, 0xFFFFFFFF);
        draw.fill(x, y, right - 1, y + BUTTON - 1, hovered && !locked ? 0xFFFFEF9D : 0xFF39373F);
        draw.fill(x + 1, y + 1, right - 2, y + BUTTON - 2, 0xFF939197);
        draw.fill(x + 3, y + 3, right - 3, y + BUTTON - 3, locked ? 0xFF706F76 : 0xFF000000 | rgb);
        if (region >= 0) return;
        var font = MinecraftClient.getInstance().textRenderer;
        String caption = locked ? Text.translatable("text.magicaland.customize.styles.follow_front").getString()
                : BodyPalette.hex(rgb);
        int ink = !locked && (rgb >> 16 & 255) * 3 + (rgb >> 8 & 255) * 6 + (rgb & 255) > 1480
                ? 0xFF1E1B23 : 0xFFFFFFFF;
        int w = font.getWidth(caption);
        if (w + 8 <= picker.getWidth())
            draw.drawText(font, caption, (x + right - w) / 2, y + 6, ink, ink == 0xFFFFFFFF);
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
            int region = regions[i];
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
            if (first < 0) {
                if (disclosure == null) return false;
                if (expanded != (key == 262)) toggleDisclosure();
            } else {
                cursor = key == 262 ? pickers.length - 1 : 0;
                setMessage(label(first + cursor));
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
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
        if (disclosure != null) builder.put(NarrationPart.USAGE, disclosureHint());
    }
}
