package top.elysianherd.magicaland.client.gui.ponycustom;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.config.style.PonyStylePart;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.gui.widget.CustomButton;
import top.elysianherd.magicaland.client.gui.widget.HorizontalTabBar;
import top.elysianherd.magicaland.client.gui.widget.SettingsList;
import top.elysianherd.magicaland.client.render.BodyPalette;
import top.elysianherd.magicaland.client.render.ManeDye;
import top.elysianherd.magicaland.client.render.ManeMirror;
import top.elysianherd.magicaland.client.render.ManePalette;
import top.elysianherd.magicaland.client.render.ManePalette.Part;

public class ManePage implements PonyCustomPage {
    private final HorizontalTabBar partTabs = createPartTabs();
    private Part selectedPart = Part.FRONT;
    private boolean streaksExpanded;
    private int hoveredRegion = -1;
    private PonyCustomPageContext context;

    private static HorizontalTabBar createPartTabs() {
        Text[] labels = java.util.Arrays.stream(Part.values()).map(ManePartTabs::label).toArray(Text[]::new);
        var tabs = new HorizontalTabBar(labels, labels.length, 0, 20);
        tabs.setInverted(true);
        return tabs;
    }

    @Override
    public void onEnter() {
        selectedPart = Part.FRONT;
        streaksExpanded = false;
        hoveredRegion = -1;
    }

    @Override
    public void onLeave() {
        context = null;
        hoveredRegion = -1;
    }

    public ModelConfig previewConfig(ModelConfig config) {
        int region = hoveredRegion;
        hoveredRegion = -1;
        if (!streaksExpanded || region < 0 || config == null || ColorPicker.openPicker != null) return config;
        return ManeDye.previewRegion(config, selectedPart, region, ManeDye.reference(config, selectedPart, region));
    }

    @Override
    public void build(PonyCustomPageContext context, SettingsList list) {
        this.context = context;
        hoveredRegion = -1;
        ModelConfig config = ModelManager.getActiveModel();
        if (config == null) return;
        ModelConfig.sanitize(config);
        int width = context.getControlWidth();
        int x = context.getX();
        Part part = selectedPart;
        PonyStylePart stylePart = stylePart(part);
        list.addWidget(new Header(x, width, config, stylePart), SettingsList.Alignment.RIGHT);
        list.addWidget(new ManePartTabs(x, width, part, config, partTabs, next -> {
            context.focusPart(stylePart(next));
            if (selectedPart == next) return;
            selectedPart = next;
            context.resetScroll();
            context.refreshKeepingScroll();
        }), SettingsList.Alignment.RIGHT);
        boolean supportsStreaks = ManeDye.supports(config, part);
        list.addWidget(new ManeColorRow(x, width, context, config, part, list, streaksExpanded,
                supportsStreaks ? () -> {
                    streaksExpanded = !streaksExpanded;
                    hoveredRegion = -1;
                    context.refreshKeepingScroll();
                } : null), SettingsList.Alignment.RIGHT);
        if (supportsStreaks && streaksExpanded) {
            int indent = width >= 160 ? 12 : 4;
            addRegions(list, config, part, x + indent, width - indent);
        }
        list.addWidget(new StyleGridWidget(x, width, config, stylePart, () -> styleId(config, part), style -> {
            context.focusPart(stylePart);
            if (styleId(config, part).equals(style)) return;
            switch (part) {
                case FRONT -> config.frontManeStyle = style;
                case BACK -> config.backManeStyle = style;
                case TAIL -> config.tailStyle = style;
            }
            ModelManager.saveActiveModel();
            context.refreshKeepingScroll();
        }, list), SettingsList.Alignment.RIGHT);
        boolean soft = !"legacy".equals(config.maneShadingMode);
        list.addWidget(new CustomButton(x, 0, width, 20,
                Text.translatable("text.magicaland.config.mane_shading.name"),
                Text.translatable("text.magicaland.config.body_shading." + (soft ? "soft" : "legacy")).getString(), false,
                button -> {
                    context.focusPart(stylePart);
                    config.maneShadingMode = soft ? "legacy" : "soft";
                    ModelManager.saveActiveModel();
                    context.refreshKeepingScroll();
                }), SettingsList.Alignment.RIGHT);
        if (soft && !ManePalette.linked(config, part)) {
            addStop(context, list, config, part, false, x, width, 20);
            addStop(context, list, config, part, true, x, width, 20);
        }
    }

    private void addRegions(SettingsList list, ModelConfig config, Part part, int x, int width) {
        boolean saved = ManeDye.hasSavedColors(config);
        if (saved && !config.maneDyeEnabled) {
            list.addWidget(new CustomButton(x, 0, width, 20,
                    Text.translatable("text.magicaland.customize.styles.restore_streaks"), false,
                    button -> setDyeEnabled(config, true)), SettingsList.Alignment.RIGHT);
            return;
        }
        int columns = ManeDye.usesWideBands(config, part) ? 1 : 2;
        for (int i = 0; i < ManeDye.controlCount(config, part); i += columns) {
            list.addWidget(new ManeColorRow(x, width, context, config, part, i, columns, list, region -> hoveredRegion = region),
                    SettingsList.Alignment.RIGHT);
        }
        if (!saved) return;
        list.addWidget(new CustomButton(x, 0, width, 20,
                Text.translatable("text.magicaland.config.mane_dye.regions.reset"), false, button -> {
                    ManeDye.resetRegions(config, part);
                    ModelManager.saveActiveModel();
                    context.refreshKeepingScroll();
                }), SettingsList.Alignment.RIGHT);
        list.addWidget(new CustomButton(x, 0, width, 20,
                Text.translatable("text.magicaland.customize.styles.hide_streaks"), false,
                button -> setDyeEnabled(config, false)), SettingsList.Alignment.RIGHT);
    }

    private void setDyeEnabled(ModelConfig config, boolean enabled) {
        config.maneDyeEnabled = enabled;
        config.maneDyeHidden = !enabled;
        ModelManager.saveActiveModel();
        context.refreshKeepingScroll();
    }

    private final class Header extends PressableWidget {
        private final ModelConfig config;
        private final PonyStylePart part;
        private final Text title = Text.translatable("text.magicaland.customize.category.mane");

        Header(int x, int width, ModelConfig config, PonyStylePart part) {
            super(x, 0, width, 20, Text.translatable("text.magicaland.customize.styles.mirror_short"));
            this.config = config;
            this.part = part;
        }

        @Override public void onPress() {
            context.focusPart(part);
            ManeMirror.set(config, part, !ManeMirror.enabled(config, part));
            ModelManager.saveActiveModel();
        }

        @Override
        public void renderButton(DrawContext draw, int mouseX, int mouseY, float delta) {
            var font = MinecraftClient.getInstance().textRenderer;
            int right = getX() + width;
            int y = getY() + 6;
            int labelX = right - font.getWidth(getMessage()) - 3;
            draw.drawText(font, title, getX() + 2, y, 0xFF343138, false);
            draw.drawText(font, getMessage(), labelX, y, isSelected() ? 0xFF263D80 : 0xFF343138, false);
            draw.fill(labelX - 15, y - 1, labelX - 4, y + 10, 0xFFFFFFFF);
            draw.fill(labelX - 15, y - 1, labelX - 5, y + 9, 0xFF35343B);
            draw.fill(labelX - 13, y + 1, labelX - 5, y + 9, 0xFF6E6D76);
            if (ManeMirror.enabled(config, part)) draw.drawTextWithShadow(font, "✓", labelX - 13, y, 0xFFC5FF8C);
        }

        @Override
        protected boolean clicked(double x, double y) {
            int w = MinecraftClient.getInstance().textRenderer.getWidth(getMessage()) + 20;
            return super.clicked(x, y) && x >= getX() + width - w;
        }

        @Override protected void appendClickableNarrations(NarrationMessageBuilder builder) { appendDefaultNarrations(builder); }
    }

    private void addStop(PonyCustomPageContext context, SettingsList list, ModelConfig config,
            Part part, boolean highlight, int x, int width, int height) {
        String key = highlight ? "body_highlight" : "body_shadow";
        ColorPicker picker = new PartColorPicker(context, stylePart(part), x, 0, width, height,
                Text.translatable("text.magicaland.config." + key + ".name"),
                BodyPalette.hex(ManePalette.stop(config, part, highlight)), color -> {
                    ManePalette.setStop(config, part, highlight, color);
                    ModelManager.requestSaveActiveModel();
                });
        picker.setAutomaticColor(() -> BodyPalette.hex(ManePalette.automatic(ManePalette.base(config, part), highlight)));
        picker.setLocked(ManePalette.stopLocked(config, part, highlight));
        picker.setOnLockChanged(locked -> {
            ManePalette.setStopLocked(config, part, highlight, locked);
            ModelManager.saveActiveModel();
            context.refreshKeepingScroll();
        });
        list.addWidget(picker, SettingsList.Alignment.RIGHT);
    }

    public PonyStylePart selectedStylePart() { return stylePart(selectedPart); }

    static PonyStylePart stylePart(Part part) {
        return switch (part) { case FRONT -> PonyStylePart.FRONT_MANE; case BACK -> PonyStylePart.BACK_MANE; case TAIL -> PonyStylePart.TAIL; };
    }

    static String styleId(ModelConfig config, Part part) {
        return switch (part) { case FRONT -> config.frontManeStyle; case BACK -> config.backManeStyle; case TAIL -> config.tailStyle; };
    }
}
