package top.elysianherd.magicaland.client.gui.ponycustom;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.text.Text;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.gui.widget.CustomButton;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.render.BodyColorRamp;
import top.elysianherd.magicaland.client.render.BodyPalette;
import top.elysianherd.magicaland.client.gui.widget.SectionLabel;
import top.elysianherd.magicaland.client.gui.widget.Toggle;
import top.elysianherd.magicaland.client.gui.widget.SettingsList;

public class BodyPage implements PonyCustomPage {
    private final BodyPatternsControls patterns = new BodyPatternsControls();
    private boolean shadingExpanded;

    @Override
    public void onLeave() {
        MagicPreview.stop();
        WingColorControls.resetPreview();
    }

    @Override
    public void onEnter() {
        shadingExpanded = false;
        patterns.reset();
    }

    @Override
    public void build(PonyCustomPageContext context, SettingsList list) {
        ModelConfig config = ModelManager.getActiveModel();
        if (config == null) return;

        int buttonWidth = context.getControlWidth();
        int buttonHeight = 20;
        int buttonX = getButtonX(context, buttonWidth);

        list.addWidget(new SectionLabel(buttonX, 0, buttonWidth, buttonHeight,
                Text.translatable("text.magicaland.customize.category.body")), SettingsList.Alignment.RIGHT);
        ColorPicker body = new ColorPicker(buttonX, 0, buttonWidth, buttonHeight,
                Text.translatable("text.magicaland.config.body_color.name"), config.bodyColor,
                PonyCustomPageHelper::setBodyColor);
        body.setDisclosure(shadingExpanded, expanded -> {
            shadingExpanded = expanded;
            context.refreshKeepingScroll();
        });
        list.addWidget(body, SettingsList.Alignment.RIGHT);
        if (shadingExpanded) {
            addShadingMode(context, list, config, buttonX + 12, buttonWidth - 12, buttonHeight);
            if (!"legacy".equals(config.bodyShadingMode)) {
                addShadingControls(context, list, config, buttonX + 12, buttonWidth - 12, buttonHeight);
            }
            addPartColors(list, config, buttonX + 12, buttonWidth - 12, buttonHeight);
        }
        patterns.addBody(context, list, config, buttonX, buttonWidth);
        list.addWidget(new CustomButton(buttonX, 0, buttonWidth, buttonHeight,
                Text.translatable("text.magicaland.customize.body.paint"), false, button -> {
                    onLeave();
                    context.getScreen().openPainting();
                }), SettingsList.Alignment.RIGHT);
        patterns.addLegs(context, list, config, buttonX, buttonWidth);
        addAnatomy(context, list, config, buttonX, buttonWidth, buttonHeight);
        list.addWidget(new SectionLabel(buttonX, 0, buttonWidth, buttonHeight,
                Text.translatable("text.magicaland.customize.body.tools")), SettingsList.Alignment.RIGHT);
        addLightingSetting(list, buttonX, buttonWidth, buttonHeight);
        addTransferActions(context, list, buttonX, buttonWidth);
    }

    private void addPartColors(SettingsList list, ModelConfig config, int buttonX, int buttonWidth, int buttonHeight) {
        addColorPicker(list, buttonX, buttonWidth, buttonHeight,
                "text.magicaland.config.neck_color.name", config.neckColor, config.neckColorLocked,
                color -> config.neckColor = color, locked -> config.neckColorLocked = locked);
        addColorPicker(list, buttonX, buttonWidth, buttonHeight,
                "text.magicaland.config.head_color.name", config.headColor, config.headColorLocked,
                color -> config.headColor = color, locked -> config.headColorLocked = locked);

        list.addWidget(new SectionLabel(buttonX, 0, buttonWidth, buttonHeight,
                Text.translatable("text.magicaland.config.section.ears.name")), SettingsList.Alignment.RIGHT);
        addColorPicker(list, buttonX, buttonWidth, buttonHeight,
                "text.magicaland.config.left_ear_color.name", config.leftEarColor, config.leftEarColorLocked,
                color -> config.leftEarColor = color, locked -> config.leftEarColorLocked = locked);
        addColorPicker(list, buttonX, buttonWidth, buttonHeight,
                "text.magicaland.config.right_ear_color.name", config.rightEarColor, config.rightEarColorLocked,
                color -> config.rightEarColor = color, locked -> config.rightEarColorLocked = locked);
    }

    private void addAnatomy(PonyCustomPageContext context, SettingsList list, ModelConfig config,
            int x, int width, int height) {
        list.addWidget(new SectionLabel(x, 0, width, height,
                Text.translatable("text.magicaland.customize.body.features")), SettingsList.Alignment.RIGHT);
        list.addWidget(new Toggle(x, 0, width, height, Text.translatable("text.magicaland.config.show_horn.name"),
                config.showHorn, toggle -> {
                    config.showHorn = toggle.getState();
                    if (!config.showHorn) MagicPreview.stop();
                    ModelManager.saveActiveModel();
                    context.refreshKeepingScroll();
                }), SettingsList.Alignment.RIGHT);
        if (config.showHorn) {
            ColorPicker horn = addColorPicker(list, x, width, height, "text.magicaland.config.horn_color.name",
                    config.hornColor, config.hornColorLocked, color -> {
                        config.hornColor = color;
                        MagicPreview.touch();
                    }, locked -> config.hornColorLocked = locked);
            horn.setOnOpen(MagicPreview::touch);
            ColorPicker magic = new ColorPicker(x, 0, width, height,
                    Text.translatable("text.magicaland.config.glow_color.name"), config.magicGlowColor, color -> {
                        config.magicGlowColor = color;
                        MagicPreview.touch();
                        ModelManager.requestSaveActiveModel();
                    });
            magic.setOnOpen(MagicPreview::touch);
            list.addWidget(magic, SettingsList.Alignment.RIGHT);
        }
        list.addWidget(new Toggle(x, 0, width, height, Text.translatable("text.magicaland.config.show_wings.name"),
                config.showWings, toggle -> {
                    config.showWings = toggle.getState();
                    if (!config.showWings) WingColorControls.resetPreview();
                    ModelManager.saveActiveModel();
                    context.refreshKeepingScroll();
                }), SettingsList.Alignment.RIGHT);
        if (config.showWings) WingColorControls.add(context, list, config, x, width, height);
    }

    private void addTransferActions(PonyCustomPageContext context, SettingsList list, int x, int width) {
        ActionRowWidget transfer = new ActionRowWidget(x, width,
                ActionRowWidget.action(Text.translatable("text.magicaland.customize.body.export"), () -> {
                    MinecraftClient.getInstance().keyboard.setClipboard(ModelManager.exportActiveModel());
                }),
                ActionRowWidget.action(Text.translatable("text.magicaland.customize.body.import"), () -> {
                    if (ModelManager.importActiveModel(MinecraftClient.getInstance().keyboard.getClipboard())) {
                        onLeave();
                        onEnter();
                        context.refreshKeepingScroll();
                    }
                }));
        transfer.setTooltip(Tooltip.of(Text.translatable("text.magicaland.customize.body.export_import.tooltip")));
        list.addWidget(transfer, SettingsList.Alignment.RIGHT);
    }

    private void addLightingSetting(SettingsList list, int x, int width, int height) {
        String mode = PreviewLightingRig.mode();
        CustomButton lighting = new CustomButton(x, 0, width, height,
                Text.translatable("text.magicaland.customize.body.lighting"),
                Text.translatable("text.magicaland.customize.body.lighting." + mode).getString(), false, button -> {
                    String next = PreviewLightingRig.nextMode();
                    Config.save();
                    ((CustomButton) button).setValue(
                            Text.translatable("text.magicaland.customize.body.lighting." + next).getString());
                    ((CustomButton) button).setSegments(PreviewLightingRig.modeCount(), PreviewLightingRig.modeIndex());
                });
        lighting.setTooltip(Tooltip.of(Text.translatable("text.magicaland.customize.body.lighting.tooltip")));
        lighting.setSegments(PreviewLightingRig.modeCount(), PreviewLightingRig.modeIndex());
        list.addWidget(lighting, SettingsList.Alignment.RIGHT);
    }

    private ColorPicker addColorPicker(SettingsList list, int x, int width, int height, String labelKey,
            String color, boolean locked, java.util.function.Consumer<String> onColorChanged,
            java.util.function.Consumer<Boolean> onLockChanged) {
        ColorPicker picker = PonyCustomPageHelper.createBodyColorPicker(x, 0, width, height,
                Text.translatable(labelKey), color, locked, onColorChanged, onLockChanged);
        list.addWidget(picker, SettingsList.Alignment.RIGHT);
        return picker;
    }

    private void addShadingMode(PonyCustomPageContext context, SettingsList list, ModelConfig config,
            int x, int width, int height) {
        CustomButton mode = new CustomButton(x, 0, width, height,
                Text.translatable("text.magicaland.config.body_shading.name"),
                Text.translatable("text.magicaland.config.body_shading." + config.bodyShadingMode).getString(), false,
                button -> {
                    config.bodyShadingMode = "legacy".equals(config.bodyShadingMode) ? "soft" : "legacy";
                    ModelManager.saveActiveModel();
                    context.refreshKeepingScroll();
                });
        list.addWidget(mode, SettingsList.Alignment.RIGHT);
    }

    private void addShadingControls(PonyCustomPageContext context, SettingsList list, ModelConfig config,
            int x, int width, int height) {
        int base = BodyColorRamp.rgb(config.bodyColor);
        ColorPicker shadow = new ColorPicker(x, 0, width, height,
                Text.translatable("text.magicaland.config.body_shadow.name"), BodyPalette.hex(BodyPalette.shadow(config, base)),
                color -> {
                    if (!config.bodyShadowColorLocked) { config.bodyShadowColor = color; ModelManager.requestSaveActiveModel(); }
                });
        shadow.setAutomaticColor(() -> BodyPalette.hex(BodyColorRamp.automaticShadow(BodyColorRamp.rgb(config.bodyColor))));
        shadow.setLocked(config.bodyShadowColorLocked);
        shadow.setOnLockChanged(locked -> {
            BodyPalette.setShadowLocked(config, locked);
            ModelManager.saveActiveModel();
            context.refreshKeepingScroll();
        });
        list.addWidget(shadow, SettingsList.Alignment.RIGHT);
        ColorPicker highlight = new ColorPicker(x, 0, width, height,
                Text.translatable("text.magicaland.config.body_highlight.name"), BodyPalette.hex(BodyPalette.highlight(config, base)),
                color -> {
                    if (!config.bodyHighlightColorLocked) { config.bodyHighlightColor = color; ModelManager.requestSaveActiveModel(); }
                });
        highlight.setAutomaticColor(() -> BodyPalette.hex(BodyColorRamp.automaticHighlight(BodyColorRamp.rgb(config.bodyColor))));
        highlight.setLocked(config.bodyHighlightColorLocked);
        highlight.setOnLockChanged(locked -> {
            BodyPalette.setHighlightLocked(config, locked);
            ModelManager.saveActiveModel();
            context.refreshKeepingScroll();
        });
        list.addWidget(highlight, SettingsList.Alignment.RIGHT);
        list.addWidget(new CustomButton(x, 0, width, height,
                Text.translatable("text.magicaland.config.body_shading.reset"), false, button -> {
                    BodyPalette.resetAutomatic(config);
                    ModelManager.saveActiveModel();
                    context.refreshKeepingScroll();
                }), SettingsList.Alignment.RIGHT);
    }

    private int getButtonX(PonyCustomPageContext context, int buttonWidth) {
        if (context.getWidth() < 250) {
            return context.getX() + (context.getWidth() - buttonWidth) / 2;
        }
        return context.getX() + context.getWidth() - buttonWidth - 20;
    }
}
