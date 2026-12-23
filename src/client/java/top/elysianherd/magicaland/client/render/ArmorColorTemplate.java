package top.elysianherd.magicaland.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/** 按模板明暗绘制主体、镶边和盔缨。 */
final class ArmorColorTemplate {
    private static final byte ACCENT = 1, FIXED = 2, PLUME = 3;
    private static final int IVORY = 0xF2E6C9;
    private static final int PLUME_RED = 191; // 原缨中间色 #BF2A31 的红通道
    private final int width, height;
    private final int[] source;
    private final byte[] channels;

    private ArmorColorTemplate(int width, int height, int[] source, byte[] channels) {
        this.width = width;
        this.height = height;
        this.source = source;
        this.channels = channels;
    }

    static ArmorColorTemplate parse(JsonObject definition, int width, int height, int[] pixels) {
        if (definition.get("version").getAsInt() != 2 || width < 1 || height < 1
                || (long) width * height > 1024 * 1024 || pixels.length != width * height)
            throw new IllegalArgumentException("Invalid armor template");
        JsonObject shading = definition.getAsJsonObject("shading");
        if (shading.get("shadow_level").getAsInt() != BodyColorRamp.SHADOW_LEVEL
                || shading.get("base_level").getAsInt() != BodyColorRamp.BASE_LEVEL
                || shading.get("highlight_level").getAsInt() != 255
                || !"magicaland:geo/armor/metal.geo.json".equals(definition.get("geometry").getAsString()))
            throw new IllegalArgumentException("Unsupported armor shading or geometry");
        int logicalWidth = definition.get("texture_width").getAsInt();
        int logicalHeight = definition.get("texture_height").getAsInt();
        if (logicalWidth < 1 || logicalHeight < 1 || logicalWidth > 256 || logicalHeight > 256
                || !"body".equals(definition.get("default_channel").getAsString()))
            throw new IllegalArgumentException("Invalid armor template dimensions or channel");
        // 蹄边占半格，在纵向双倍的遮罩里保留分界。
        int rows = logicalHeight * 2;
        byte[] mask = new byte[logicalWidth * rows];
        boolean halfRows = false;
        JsonArray regions = definition.getAsJsonArray("regions");
        if (regions.size() > 64) throw new IllegalArgumentException("Too many armor regions");
        for (var element : regions) {
            JsonObject region = element.getAsJsonObject();
            if (!"accent".equals(region.get("channel").getAsString()))
                throw new IllegalArgumentException("Unknown armor channel");
            boolean upperHalf = region.has("upper_half") && region.get("upper_half").getAsBoolean();
            halfRows |= upperHalf;
            JsonArray runs = region.getAsJsonArray("runs");
            if (runs.size() > 4096) throw new IllegalArgumentException("Too many armor mask rows");
            for (var row : runs) {
                JsonArray run = row.getAsJsonArray();
                if (run.size() != 3) throw new IllegalArgumentException("Invalid armor mask row");
                int y = run.get(0).getAsInt(), left = run.get(1).getAsInt(), right = run.get(2).getAsInt();
                if (y < 0 || y >= logicalHeight) throw new IllegalArgumentException("Invalid armor row");
                fill(mask, logicalWidth, rows, left, y * 2, right, y * 2 + (upperHalf ? 1 : 2), ACCENT);
            }
        }
        JsonArray fixed = definition.getAsJsonArray("fixed_regions");
        if (fixed.size() > 64) throw new IllegalArgumentException("Too many fixed armor regions");
        for (var element : fixed) {
            JsonObject region = element.getAsJsonObject();
            JsonArray rect = region.getAsJsonArray("rect");
            boolean plume = region.get("bones") instanceof JsonArray bones && bones.size() == 1
                    && bones.get(0).isJsonPrimitive() && "plume".equals(bones.get(0).getAsString());
            if (rect.size() != 4) throw new IllegalArgumentException("Invalid fixed armor region");
            fill(mask, logicalWidth, rows, rect.get(0).getAsInt(), Math.multiplyExact(rect.get(1).getAsInt(), 2),
                    rect.get(2).getAsInt(), Math.multiplyExact(rect.get(3).getAsInt(), 2), plume ? PLUME : FIXED);
        }
        int outHeight = halfRows ? Math.max(height, rows) : height;
        if ((long) width * outHeight > 1024 * 1024) throw new IllegalArgumentException("Armor output too large");
        byte[] scaled = new byte[width * outHeight];
        int[] source = new int[scaled.length];
        for (int y = 0; y < outHeight; y++) {
            System.arraycopy(pixels, (int) ((long) y * height / outHeight) * width, source, y * width, width);
            for (int x = 0; x < width; x++)
                scaled[y * width + x] = mask[(y * rows / outHeight) * logicalWidth + x * logicalWidth / width];
        }
        return new ArmorColorTemplate(width, outHeight, source, scaled);
    }

    private static void fill(byte[] mask, int width, int height, int left, int top, int right, int bottom, byte value) {
        if (left < 0 || top < 0 || right > width || bottom > height || left >= right || top >= bottom)
            throw new IllegalArgumentException("Armor region outside template");
        for (int y = top; y < bottom; y++) for (int x = left; x < right; x++) {
            if (mask[y * width + x] != 0) throw new IllegalArgumentException("Overlapping armor channels");
            mask[y * width + x] = value;
        }
    }

    int width() { return width; }
    int height() { return height; }

    int[] paint(ArmorPalette.Palette palette) {
        int[] body = ramp(palette.body()), accent = ramp(palette.accent());
        int plume = plumeColor(palette);
        int[] result = source.clone();
        for (int i = 0; i < result.length; i++) {
            if (channels[i] == FIXED) continue;
            if (channels[i] == PLUME) {
                if (plume >= 0) result[i] = tintPlume(source[i], plume);
            } else {
                result[i] = BodyColorRamp.recolorAbgr(source[i], channels[i] == ACCENT ? accent : body);
            }
        }
        return result;
    }

    private static int plumeColor(ArmorPalette.Palette palette) {
        int body = palette.body(), accent = palette.accent();
        if (!isRed(body)) return -1;
        if (body == accent || isRed(accent)) return IVORY;
        double trim = luma(accent);
        boolean dark = trim < 75 && (body >> 16 & 255) - trim > 95;
        boolean light = trim > 152 && trim > luma(body) + 38;
        return dark || light ? accent : IVORY;
    }

    private static double luma(int rgb) {
        return (rgb >> 16 & 255) * 0.2126 + (rgb >> 8 & 255) * 0.7152 + (rgb & 255) * 0.0722;
    }

    private static boolean isRed(int rgb) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        int range = r - Math.min(g, b);
        // 色相距红色 15° 以内，饱和度至少 50%。
        return r >= 60 && range * 2 >= r && Math.abs(g - b) * 4 <= range;
    }

    private static int tintPlume(int abgr, int color) {
        if ((abgr >>> 24) == 0 || !isRed(Integer.reverseBytes(abgr) >>> 8)) return abgr;
        int red = abgr & 255;
        return (abgr & 0xFF000000) | scale(color & 255, red) << 16
                | scale(color >> 8 & 255, red) << 8 | scale(color >> 16 & 255, red);
    }

    private static int scale(int channel, int red) {
        return Math.min(255, (channel * red + PLUME_RED / 2) / PLUME_RED);
    }

    private static int[] ramp(int base) {
        return BodyColorRamp.lookup(base, BodyColorRamp.automaticShadow(base), BodyColorRamp.automaticHighlight(base));
    }
}
