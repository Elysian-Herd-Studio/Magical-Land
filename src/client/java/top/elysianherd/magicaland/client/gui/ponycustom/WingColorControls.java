package top.elysianherd.magicaland.client.gui.ponycustom;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.RegionColors;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.gui.widget.DropdownAnimation;
import top.elysianherd.magicaland.client.gui.widget.SettingsList;
import top.elysianherd.magicaland.client.gui.widget.Toggle;
import top.elysianherd.magicaland.client.render.BodyColorRamp;

public final class WingColorControls {
    private static final DropdownAnimation feathers = new DropdownAnimation();
    private static boolean spread;

    private WingColorControls() {}

    public static boolean previewOpen() { return spread; }

    public static void resetPreview() {
        feathers.reset();
        spread = false;
    }

    public static void add(SettingsList list, ModelConfig config, int x, int width, int height) {
        var wing = PonyCustomPageHelper.createBodyColorPicker(x, 0, width, height,
                Component.translatable("text.magicaland.config.wing_color.name"), base(config), config.wingColorLocked,
                color -> config.wingColor = color, locked -> config.wingColorLocked = locked);
        var preview = new Toggle(x, 0, width, height,
                Component.translatable("text.magicaland.customize.wings.spread"), spread,
                toggle -> spread = toggle.getState());
        preview.setTooltip(Tooltip.create(Component.translatable("text.magicaland.customize.wings.folded")));
        wing.setDisclosure(feathers, show -> {
            spread = show;
            preview.setState(show);
        });
        list.addWidget(wing, SettingsList.Alignment.RIGHT);
        list.addDropdown(feathers, () -> {
            list.addWidget(preview, SettingsList.Alignment.RIGHT);
            for (int index = 0; index < config.wingSegments.length; index++) {
                addSegment(list, config, x + 10, width - 10, height, index);
            }
        });
    }

    private static String base(ModelConfig config) {
        return config.wingColorLocked ? config.bodyColor : config.wingColor;
    }

    private static void addSegment(SettingsList list, ModelConfig config, int x, int width, int height, int index) {
        Component name = index < 3 ? Component.translatable("text.magicaland.customize.wings.inner", index + 1)
                : Component.translatable("text.magicaland.customize.wings.outer", index - 2);
        String value = config.wingSegments[index];
        var picker = new ColorPicker(x, 0, width, height, name, value == null ? base(config) : value, color -> {
            config.wingSegments[index] = color;
            ModelManager.requestSaveActiveModel();
        });
        String reference = RegionColors.reference(index);
        picker.setReferenceColor(BodyColorRamp.rgb(reference));
        picker.setAutomaticColor(() -> base(config));
        picker.setLocked(value == null);
        picker.setOnLockChanged(locked -> {
            config.wingSegments[index] = locked ? null : reference;
            if (!locked) picker.setColorSilent(reference);
            ModelManager.saveActiveModel();
        });
        list.addWidget(picker, SettingsList.Alignment.RIGHT);
    }
}
