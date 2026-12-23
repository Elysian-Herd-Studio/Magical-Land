package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.network.chat.Component;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.render.ManeDye;
import top.elysianherd.magicaland.client.render.ManePalette.Part;

public final class ColorSwatchTest {
    public static void main(String[] args) {
        transfer();
        tailOrder();
        System.out.println("PASS ColorSwatchTest");
    }

    private static void transfer() {
        var changes = new ArrayList<String>();
        var picker = new ColorPicker(10, 5, 140, 20, Component.empty(), "#ABCDEF", changes::add);
        check(picker.overSwatch(116, 8) && !picker.overSwatch(115, 8), "exclude the lock");
        picker.setAutomaticColor(() -> "#012345");
        picker.setLinkedTopColor(() -> 0x56789A);
        picker.setLocked(true);
        picker.applySwatch("#123456");
        check(changes.isEmpty() && picker.isLocked(), "dropping on a locked color does nothing");
        check(picker.swatchColor(14).equals("#56789A") && picker.swatchColor(15).equals("#012345"),
                "copy from the selected half of a linked leg color");
        picker.setLocked(false);
        picker.applySwatch("invalid");
        picker.applySwatch("#12345");
        check(changes.isEmpty(), "reject incomplete or invalid colors");
        picker.applySwatch("ab32ef");
        check(changes.size() == 1 && changes.get(0).equals("#FFAB32EF") && picker.hexColor().equals("#AB32EF"),
                "apply through the usual color callback and copy six digits");
        picker.setFullSwatch(true);
        check(picker.overSwatch(10, 5) && !picker.overSwatch(150, 5), "use the full mane swatch");
    }

    private static void tailOrder() {
        ModelConfig config = ModelConfig.sanitize(new ModelConfig());
        config.tailStyle = "09";
        config.maneDyeEnabled = true;
        String[] saved = {"#111111", "#222222", "#333333", "#444444", "#555555", "#666666"};
        config.tailDyeColors = saved.clone();
        int[] rearView = {0, 1, 3, 4, 2, 5};
        for (boolean mirror : new boolean[] {false, true}) {
            config.tailMirrored = mirror;
            for (int i = 0; i < rearView.length; i++) {
                int slot = ManeDye.controlRegion(config, Part.TAIL, i);
                check(slot == rearView[mirror ? rearView.length - 1 - i : i], "09 left to right");
                var preview = ManeDye.previewRegion(config, Part.TAIL, slot, "#FFD234");
                check(preview.tailDyeColors[slot].equals("#FFD234"), "highlight the corresponding strand");
            }
        }
        check(Arrays.equals(config.tailDyeColors, saved), "preserve saved colors");
        config.tailStyle = "08";
        for (int i = 0; i < rearView.length; i++)
            check(ManeDye.controlRegion(config, Part.TAIL, i) == i, "other tails retain their original order");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
