package top.elysianherd.magicaland.client.render;

import java.util.ArrayList;
import java.util.List;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.RegionColors;
import top.elysianherd.magicaland.client.config.style.PonyStylePart;
import top.elysianherd.magicaland.client.config.style.PonyStyleRegistry;

public final class ManeDye {
    public static final int REGION_COUNT = 6;
    // 09 后发共用三条宽带的主槽，保留其他款式使用的独立色槽。
    private static final int[] BACK_09_BANDS = {0, 0, 1, 2, 2, 1};
    private static final int[] BACK_09_SLOTS = {0, 2, 3};

    private ManeDye() {}

    private static String[] regionColors(ModelConfig config, ManePalette.Part part) {
        return switch (part) {
            case FRONT -> config.frontManeDyeColors;
            case BACK -> config.backManeDyeColors;
            case TAIL -> config.tailDyeColors;
        };
    }

    public static boolean usesWideBands(ModelConfig config, ManePalette.Part part) {
        return part == ManePalette.Part.BACK && "09".equals(config.backManeStyle);
    }

    public static int controlCount(ModelConfig config, ManePalette.Part part) {
        return usesWideBands(config, part) ? BACK_09_SLOTS.length : REGION_COUNT;
    }

    public static int controlRegion(ModelConfig config, ManePalette.Part part, int index) {
        return usesWideBands(config, part) ? BACK_09_SLOTS[index] : index;
    }

    private static int colorSlot(ModelConfig config, ManePalette.Part part, int region) {
        if (region < 0 || region >= REGION_COUNT) throw new IllegalArgumentException("Invalid mane region");
        return usesWideBands(config, part) ? BACK_09_SLOTS[BACK_09_BANDS[region]] : region;
    }

    public static String reference(ModelConfig config, ManePalette.Part part, int region) {
        return RegionColors.reference(usesWideBands(config, part) ? 2 * BACK_09_BANDS[region] : region);
    }

    private static String savedColor(ModelConfig config, ManePalette.Part part, int region) {
        int slot = colorSlot(config, part, region);
        String[] colors = regionColors(config, part);
        return colors == null || slot >= colors.length ? null : colors[slot];
    }

    public static boolean linked(ModelConfig config, ManePalette.Part part, int region) {
        return savedColor(config, part, region) == null;
    }

    public static ManePalette.Colors colors(ModelConfig config, ManePalette.Part part, int region) {
        String saved = savedColor(config, part, region);
        if (saved == null) return ManePalette.colors(config, part);
        int color = BodyColorRamp.rgb(saved);
        // 相同主色复用整个色阶，手动阴影下也不留下隐形分区边界。
        if (color == ManePalette.base(config, part)) return ManePalette.colors(config, part);
        return new ManePalette.Colors(color, BodyColorRamp.automaticShadow(color), BodyColorRamp.automaticHighlight(color));
    }

    public static void setLinked(ModelConfig config, ManePalette.Part part, int region, boolean linked) {
        ModelConfig.sanitize(config);
        int slot = colorSlot(config, part, region);
        String[] colors = regionColors(config, part);
        if (linked) colors[slot] = null;
        else if (colors[slot] == null) colors[slot] = BodyPalette.hex(ManePalette.base(config, part));
    }

    public static void setColor(ModelConfig config, ManePalette.Part part, int region, String color) {
        ModelConfig.sanitize(config);
        int slot = colorSlot(config, part, region);
        String[] colors = regionColors(config, part);
        if (colors[slot] != null) {
            colors[slot] = color;
            ModelConfig.sanitize(config);
        }
    }

    public static void resetRegions(ModelConfig config, ManePalette.Part part) {
        ModelConfig.sanitize(config);
        String[] colors = regionColors(config, part);
        for (int i = 0; i < controlCount(config, part); i++) colors[controlRegion(config, part, i)] = null;
    }

    // 旧配置自动填入的粉紫色与玩家主动隐藏的配色分开处理。
    public static boolean hasSavedColors(ModelConfig config) {
        boolean any = false;
        boolean defaults = true;
        for (var part : ManePalette.Part.values()) {
            var colors = regionColors(config, part);
            if (colors == null) continue;
            for (int i = 0; i < colors.length; i++) {
                if (colors[i] != null) any = true;
                String expected = i == 4 && part == ManePalette.Part.BACK ? "#71318F"
                        : i == 3 || i == 4 ? "#E45AA5" : null;
                if (!java.util.Objects.equals(colors[i], expected)) defaults = false;
            }
        }
        return any && (config.maneDyeEnabled || config.maneDyeHidden || !defaults);
    }

    public static void unlockRegion(ModelConfig config, ManePalette.Part part, int region) {
        if (!config.maneDyeEnabled && !hasSavedColors(config)) clearColors(config);
        config.maneDyeEnabled = true;
        ModelConfig.sanitize(config);
        int slot = colorSlot(config, part, region);
        String[] colors = regionColors(config, part);
        if (colors[slot] == null) colors[slot] = reference(config, part, region);
    }

    public static ModelConfig previewRegion(ModelConfig config, ManePalette.Part part, int region, String color) {
        int slot = colorSlot(config, part, region);
        ModelConfig preview = config.copyForDisplay();
        if (!preview.maneDyeEnabled) clearColors(preview);
        preview.maneDyeEnabled = true;
        regionColors(preview, part)[slot] = color;
        return preview;
    }

    private static void clearColors(ModelConfig config) {
        config.frontManeDyeColors = new String[REGION_COUNT];
        config.backManeDyeColors = new String[REGION_COUNT];
        config.tailDyeColors = new String[REGION_COUNT];
    }

    public static List<ManePalette.Colors> palette(ModelConfig config, ManePalette.Part part, boolean enabled, boolean legacy) {
        List<ManePalette.Colors> result = new ArrayList<>();
        result.add(ManePalette.colors(config, part));
        if (enabled) for (int region = 0; region < REGION_COUNT; region++) result.add(colors(config, part, region));
        if (legacy) result.replaceAll(c -> new ManePalette.Colors(c.base(), c.base(), c.base()));
        return List.copyOf(result);
    }

    public static int recolor(int source, int channel, boolean legacy, int[] bases, int[][] ramps) {
        int slot = channel >= 0 && channel < bases.length ? channel : 0;
        return legacy ? tintAbgr(source, bases[slot]) : BodyColorRamp.recolorAbgr(source, ramps[slot]);
    }

    public static boolean supports(ModelConfig config, ManePalette.Part part) {
        return maskName(config, part) != null;
    }

    public static String maskName(ModelConfig config, ManePalette.Part part) {
        if (config == null || part == null) return null;
        String style = switch (part) {
            case FRONT -> config.frontManeStyle;
            case BACK -> config.backManeStyle;
            case TAIL -> config.tailStyle;
        };
        if (!supportsStyle(style, part)) return null;
        return "01".equals(style) ? "stripe01" : "style" + style;
    }

    static boolean supportsStyle(String style, ManePalette.Part part) {
        if (style == null || part == null) return false;
        PonyStylePart stylePart = switch (part) {
            case FRONT -> PonyStylePart.FRONT_MANE;
            case BACK -> PonyStylePart.BACK_MANE;
            case TAIL -> PonyStylePart.TAIL;
        };
        return PonyStyleRegistry.isValidStyleId(stylePart, style);
    }

    static String maskStyle(String name) {
        if ("stripe01".equals(name)) return "01";
        if (name == null || !name.startsWith("style")) return null;
        String id = name.substring(5);
        if ("01".equals(id)) return null;
        for (ManePalette.Part part : ManePalette.Part.values())
            if (supportsStyle(id, part)) return id;
        return null;
    }

    public static TextureKey textureKey(ModelConfig config, ManePalette.Part part, boolean masked, boolean legacy) {
        String mask = masked && enabled(config, part) ? maskName(config, part) : null;
        return new TextureKey(palette(config, part, mask != null, legacy), legacy, mask == null ? null : part, mask);
    }

    public record TextureKey(List<ManePalette.Colors> colors, boolean legacy, ManePalette.Part dyePart, String maskName) {
        public TextureKey { colors = List.copyOf(colors); }
    }

    public static boolean enabled(ModelConfig config, ManePalette.Part part) {
        return supports(config, part) && config.maneDyeEnabled && "stripe01".equals(config.maneDyePreset);
    }

    public static boolean retiredOverlay(String name) {
        return "Style01FrontManeHighlight".equalsIgnoreCase(name);
    }

    public static int[] ramp(int color) {
        return BodyColorRamp.lookup(color, BodyColorRamp.automaticShadow(color), BodyColorRamp.automaticHighlight(color));
    }

    public static int tintAbgr(int pixel, int color) {
        if ((pixel >>> 24) == 0) return pixel;
        int r = (pixel & 255) * (color >> 16 & 255) / 255;
        int g = (pixel >> 8 & 255) * (color >> 8 & 255) / 255;
        int b = (pixel >> 16 & 255) * (color & 255) / 255;
        return pixel & 0xFF000000 | r | g << 8 | b << 16;
    }

    public static int recolor(int source, boolean dye, boolean legacy, int base, int dyeColor,
            int[] baseRamp, int[] dyeRamp) {
        if (legacy) return tintAbgr(source, dye ? dyeColor : base);
        return BodyColorRamp.recolorAbgr(source, dye ? dyeRamp : baseRamp);
    }

    public static int recolor(int source, int channel, boolean legacy, int base, int dyeColor, int accentColor,
            int[] baseRamp, int[] dyeRamp, int[] accentRamp) {
        if (channel == 2) return recolor(source, true, legacy, base, accentColor, baseRamp, accentRamp);
        return recolor(source, channel == 1, legacy, base, dyeColor, baseRamp, dyeRamp);
    }
}
