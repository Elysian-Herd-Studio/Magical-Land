package top.elysianherd.magicaland.client.render;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.slf4j.LoggerFactory;
import top.elysianherd.magicaland.bodypaint.BodyPaintData;
import top.elysianherd.magicaland.client.config.CoatPatterns;
import top.elysianherd.magicaland.client.config.ModelConfig;

final class BodyPaintTextures {
    private static final Map<Key, Entry> CACHE = new LinkedHashMap<>(16, .75f, true);
    private static final int SIZE = BodyPaintData.SIZE;
    private static Entry draft;
    private static long tick;
    private static boolean failed;

    private BodyPaintTextures() {}

    private record Key(String paint, String left, String right, String mode, String shadow, String light,
            boolean autoShadow, boolean autoLight, String body, String neck, String head, String nose,
            String earL, String earR, String horn, String wing, String foreL, String foreR, String hindL, String hindR,
            String coat, List<String> coatColors, List<String> limbs, List<String> lengths, List<String> limbColors,
            List<String> feathers) {
        Key(ModelConfig c) {
            this(c.bodyPaint, c.cutieMarkData(true), c.cutieMarkData(false), c.bodyShadingMode, c.bodyShadowColor,
                    c.bodyHighlightColor, c.bodyShadowColorLocked, c.bodyHighlightColorLocked, c.bodyColor, c.neckColor,
                    c.headColor, c.noseColor, c.leftEarColor, c.rightEarColor, c.hornColor, c.wingColor,
                    c.leftFrontLimbColor, c.rightFrontLimbColor, c.leftHindLimbColor, c.rightHindLimbColor,
                    c.coatPattern, Arrays.asList(c.coatPatternColors.clone()), Arrays.asList(c.limbPatterns.clone()),
                    Arrays.asList(c.limbPatternLengths.clone()), Arrays.asList(c.limbPatternColors.clone()),
                    Arrays.asList(c.wingSegments.clone()));
        }
    }

    private static final class Entry {
        final Identifier id;
        final NativeImageBackedTexture texture;
        Key key;
        long used;

        Entry(Key key, int size) {
            this.key = key;
            used = tick;
            texture = new NativeImageBackedTexture(size, size, true);
            try {
                id = MinecraftClient.getInstance().getTextureManager().registerDynamicTexture("magicaland_paint", texture);
            } catch (RuntimeException e) {
                texture.close();
                throw e;
            }
        }

        void close() { MinecraftClient.getInstance().getTextureManager().destroyTexture(id); }
    }

    static boolean requiresAtlas(ModelConfig config) {
        if (config == null) return false;
        if (config.bodyPaint != null && !config.bodyPaint.isEmpty()) return true;
        if (!"plain".equals(config.coatPattern)) return true;
        for (int leg = 0; leg < 4; leg++) {
            if (!"plain".equals(config.limbPatterns[leg]) || config.limbPatternColors[leg * CoatPatterns.LEG_SLOTS] != null)
                return true;
        }
        for (String color : config.wingSegments) if (color != null) return true;
        return false;
    }

    static Identifier get(ModelConfig config, BodyPaintSurface.Layout layout, boolean editing) {
        if (failed || !requiresAtlas(config)) return null;
        Key key = new Key(config);
        Entry entry = editing ? draft : CACHE.get(key);
        if (entry != null && key.equals(entry.key)) {
            entry.used = tick;
            return entry.id;
        }
        try {
            NativeImage source = BodyTintTextures.source();
            int size = source.getWidth();
            if (size != source.getHeight() || size % SIZE != 0) return null;
            if (entry == null) {
                if (!editing && CACHE.size() >= 64 * 1024 * 1024 / (8 * size * size)) return null;
                entry = new Entry(key, size);
                if (editing) draft = entry;
                else CACHE.put(key, entry);
            }
            fill(source, entry.texture.getImage(), config, layout);
            entry.key = key;
            entry.texture.setFilter(false, false);
            entry.texture.upload();
            return entry.id;
        } catch (Exception e) {
            failed = true;
            LoggerFactory.getLogger("magicaland/body-paint").warn("Body paint unavailable until resource reload", e);
            return null;
        }
    }

    private static void fill(NativeImage source, NativeImage image, ModelConfig config, BodyPaintSurface.Layout layout) {
        int[] pixels = config.bodyPaint == null || config.bodyPaint.isEmpty() ? null : BodyPaintData.decode(config.bodyPaint);
        int scale = image.getWidth() / SIZE;
        boolean legacy = "legacy".equals(config.bodyShadingMode);
        var colors = new java.util.HashMap<String, Tint>();
        java.util.function.Function<String, Tint> tint = key -> colors.computeIfAbsent(key, hex -> {
            int base = BodyColorRamp.rgb(hex);
            return new Tint(base, legacy ? null : BodyColorRamp.lookup(base,
                    BodyPalette.shadow(config, base), BodyPalette.highlight(config, base)));
        });
        for (var part : layout.parts.entrySet()) {
            String bone = part.getKey();
            int leg = switch (bone) {
                case "LForeLeg", "LFrontCalf", "LFrontHoof" -> 0;
                case "RForeLeg", "RFrontCalf", "RFrontHoof" -> 1;
                case "LHindLeg", "LHindCalf", "LHindHoof" -> 2;
                case "RHindLeg", "RHindCalf", "RHindHoof" -> 3;
                default -> -1;
            };
            boolean body = bone.equals("Body"), wing = bone.contains("Wing");
            boolean lower = leg >= 0 && !bone.endsWith("Leg");
            Tint primary = tint.apply(lower ? CoatPatterns.lower(config, leg) : BodyTintTextures.colorForBone(config, bone));
            String[] slots = leg >= 0 ? config.limbPatternColors : body ? config.coatPatternColors : config.wingSegments;
            int start = leg >= 0 ? leg * CoatPatterns.LEG_SLOTS + 1 : 0;
            var side = CutieMarkTexture.sideForBone(bone);
            int patternHeight = leg >= 0 && side == null ? CoatPatterns.patternHeight(config, leg) : 0;
            int[] mark = side == null ? null : config.cutieMarkPixels(side == CutieMarkTexture.Side.LEFT);
            for (var face : part.getValue()) {
                for (int y = 0; y < face.height(); y++) for (int x = 0; x < face.width(); x++) {
                    int cell = face.index(x, y), ink = pixels == null ? 0 : pixels[cell];
                    if (ink == 0 && mark != null) {
                        int index = face.markIndex(x, y);
                        if (index >= 0) ink = mark[index];
                    }
                    int sx = Math.round(face.u(x) * image.getWidth()), sy = Math.round(face.v(y) * image.getHeight());
                    int region = -1;
                    if (patternHeight > 0)
                        region = CoatPatterns.legZone(config.limbPatterns[leg], face.patternX(x), face.width(),
                                face.fromGround(y), patternHeight);
                    else if (body)
                        region = bodyZone(config.coatPattern, face, x, y);
                    else if (wing)
                        region = WingSegments.region(bone, face.cube, sx / scale, sy / scale);
                    String override = region < 0 ? null : slots[start + region];
                    Tint shade = override == null ? primary : tint.apply(override);
                    for (int j = 0; j < scale; j++) for (int i = 0; i < scale; i++) {
                        int original = source.getColor(sx + i, sy + j);
                        int color = legacy ? CutieMarkTexture.legacyTint(original, shade.base) : BodyColorRamp.recolorAbgr(original, shade.ramp);
                        if (ink != 0) color = CutieMarkTexture.composite(original, color, ink);
                        image.setColor(cell % SIZE * scale + i, cell / SIZE * scale + j, color);
                    }
                }
            }
        }
    }

    private static int bodyZone(String pattern, BodyPaintSurface face, int x, int y) {
        if (face.width() == 28 && face.height() == 14)
            return CoatPatterns.bodyZone(pattern, face.patternX(x), y);
        if (!"stripes".equals(pattern)) return -1;
        // 从两侧到背脊向尾根弯两格，尾端和胸前按同一弧度接续。
        int inset = Math.min(x, face.width() - 1 - x);
        int bend = (inset + 1) / 3;
        return switch (face.direction) {
            case UP -> CoatPatterns.bodyZone(pattern, Math.min(27, y + bend), 0);
            case SOUTH -> CoatPatterns.bodyZone(pattern, 0, Math.max(0, y - bend));
            case NORTH -> CoatPatterns.bodyZone(pattern, 27, y + bend);
            default -> -1;
        };
    }

    private record Tint(int base, int[] ramp) {}

    static void tick(long now) {
        tick = now;
        CACHE.values().removeIf(entry -> {
            if (now - entry.used < 100) return false;
            entry.close();
            return true;
        });
        if (draft != null && now - draft.used >= 5) {
            draft.close();
            draft = null;
        }
    }

    static void clear() {
        if (draft != null) draft.close();
        draft = null;
        CACHE.values().forEach(Entry::close);
        CACHE.clear();
        failed = false;
    }
}
