package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.network.chat.Component;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;

public final class PonyCustomPageHelper {
    private PonyCustomPageHelper() {}

    public static ColorPicker createBodyColorPicker(int x, int y, int width, int height, Component label,
            String initialColor, boolean initiallyLocked,
            Consumer<String> onColorChanged, Consumer<Boolean> onLockChanged) {
        ModelConfig config = ModelManager.getActiveModel();
        return createLinkedColorPicker(x, y, width, height, label, initialColor, initiallyLocked,
                () -> config.bodyColor, onColorChanged, onLockChanged);
    }

    static ColorPicker createLinkedColorPicker(int x, int y, int width, int height, Component label,
            String initialColor, boolean initiallyLocked, Supplier<String> automaticColor,
            Consumer<String> onColorChanged, Consumer<Boolean> onLockChanged) {
        ColorPicker picker = new ColorPicker(x, y, width, height, label, initialColor, color -> {
            onColorChanged.accept(color);
            ModelManager.markDraftChanged();
        });
        picker.setAutomaticColor(automaticColor);
        picker.setLocked(initiallyLocked);
        picker.setOnLockChanged(locked -> {
            onLockChanged.accept(locked);
            onColorChanged.accept(automaticColor.get());
            ModelManager.markDraftChanged();
        });
        return picker;
    }

    public static void setBodyColor(String color) {
        syncLockedBodyColors(color);
        ModelManager.markDraftChanged();
    }

    private static void syncLockedBodyColors(String color) {
        ModelConfig config = ModelManager.getActiveModel();
        if (config == null) return;

        config.bodyColor = color;
        if (config.hornColorLocked) config.hornColor = color;
        if (config.wingColorLocked) config.wingColor = color;
        if (config.neckColorLocked) config.neckColor = color;
        if (config.headColorLocked) config.headColor = color;
        if (config.noseColorLocked) config.noseColor = color;
        if (config.leftEarColorLocked) config.leftEarColor = color;
        if (config.rightEarColorLocked) config.rightEarColor = color;
        if (config.leftFrontLimbColorLocked) config.leftFrontLimbColor = color;
        if (config.rightFrontLimbColorLocked) config.rightFrontLimbColor = color;
        if (config.leftHindLimbColorLocked) config.leftHindLimbColor = color;
        if (config.rightHindLimbColorLocked) config.rightHindLimbColor = color;
    }
}
