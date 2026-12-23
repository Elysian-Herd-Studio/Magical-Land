package top.elysianherd.magicaland.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;

import java.io.ByteArrayInputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** 仅在外部缓存未命中时读取资源，不执行第三方盔甲渲染器。 */
final class ArmorColorSource {
    record Source(String key, int[] abgr, int[] base, ArmorPalette.Palette material) {
        Source(String key, int[] abgr, int[] base) { this(key, abgr, base, null); }
        Source(String key, int[] abgr) { this(key, abgr, null); }

        ArmorPalette.Palette palette() {
            if (material != null) return material;
            var color = ArmorPalette.extract(abgr);
            if (color == null || base == null || color.accent() != color.body()) return color;
            var background = ArmorPalette.extract(base);
            return background == null ? color : new ArmorPalette.Palette(color.body(), background.accent());
        }
    }

    private record SpriteKey(ResourceLocation id, int tint) {}
    private record LayerKey(ResourceLocation id, int index) {}
    private static final int MAX_QUADS_PER_FACE = 256;
    private static final Source MISSING = new Source("missing", new int[0]);
    private static final int MAX_SAMPLES = 4096, MAX_SPRITES = 8, MAX_BYTES = 8 * 1024 * 1024;

    private ArmorColorSource() {}

    static Source resolve(ItemStack stack, EquipmentSlot slot, BakedModel model) {
        if (stack == null || stack.isEmpty() || !wearable(slot)) return MISSING;
        ResourceManager resources = Minecraft.getInstance().getResourceManager();
        for (var layer : wearingLayers(stack, slot)) {
            Source source = readLayer(resources, layer, slot);
            if (source.abgr().length == 0) continue;
            ArmorPalette.Palette material = null;
            if (slot != EquipmentSlot.CHEST) {
                // 靴子和头盔有时以镶边色为主，用本件材质的胸甲区域辨别两色的用途。
                var chest = readLayer(resources, layer, EquipmentSlot.CHEST);
                var reference = chest.palette();
                if (reference != null && ArmorPalette.sharesTrim(source.abgr(), reference)) material = reference;
            }
            return new Source("armor:" + slot + ":" + source.key(), source.abgr(), null, material);
        }
        if (model != null) {
            Source item = itemTexture(stack, model, resources);
            if (item.abgr().length > 0) return item;
        }
        Source fallback = ArmorItemFallback.resolve(stack);
        return fallback == null ? MISSING : fallback;
    }

    private static Source readLayer(ResourceManager resources, ArmorMaterial.Layer layer, EquipmentSlot slot) {
        try {
            return read(resources, layer.texture(slot == EquipmentSlot.LEGS), slot, null, 0xFFFFFF, MAX_SAMPLES);
        } catch (RuntimeException | LinkageError unsupported) { return MISSING; }
    }

    static Source fallbackTexture(ResourceLocation png) {
        var source = read(Minecraft.getInstance().getResourceManager(), png, null, null, 0xFFFFFF, MAX_SAMPLES);
        return source.abgr().length == 0 ? null : new Source("render:" + source.key(), source.abgr());
    }

    private static Source itemTexture(ItemStack stack, BakedModel model, ResourceManager resources) {
        var sprites = new LinkedHashMap<SpriteKey, TextureAtlasSprite>();
        try {
            List<BakedQuad> quads = quads(model);
            Map<Integer, Integer> tints = tintMap(stack, quads);
            for (BakedQuad quad : quads) {
                int tint = quad.isTinted() ? tints.getOrDefault(quad.getTintIndex(), 0xFFFFFF) : 0xFFFFFF;
                addSprite(sprites, quad.getSprite(), tint);
            }
        } catch (RuntimeException | LinkageError unsupported) {
            // 动态模型不提供普通 quads 时，仍可尝试其公开粒子图。
        }
        int[] pixels = new int[MAX_SAMPLES];
        int count = 0, totalAlpha = 0, tintAlpha = 0, tintStart = 0, tintCount = 0;
        var key = new StringBuilder("item:");
        for (var entry : sprites.entrySet()) {
            Source source = sprite(resources, entry.getValue(), entry.getKey().tint());
            if (source.abgr().length == 0) continue;
            key.append(source.key()).append(';');
            int alpha = 0;
            for (int pixel : source.abgr()) alpha += pixel >>> 24;
            // 部分物品的白色染料和未染色图层都返回白色。
            var layer = entry.getKey();
            if ((layer.tint() != 0xFFFFFF || layer.id().getPath().endsWith("_tint_layer")) && alpha > tintAlpha) {
                tintStart = count;
                tintCount = source.abgr().length;
                tintAlpha = alpha;
            }
            System.arraycopy(source.abgr(), 0, pixels, count, source.abgr().length);
            count += source.abgr().length;
            totalAlpha += alpha;
        }
        // 大面积染色层体现当前配色，小图标与指示灯仍按整件取色。
        if (tintCount < count && tintAlpha >= 3 * 255 && tintAlpha * 5 >= totalAlpha) {
            int[] tinted = Arrays.copyOfRange(pixels, tintStart, tintStart + tintCount);
            System.arraycopy(pixels, tintStart + tintCount, pixels, tintStart, count - tintStart - tintCount);
            return new Source(key.toString(), tinted, Arrays.copyOf(pixels, count - tintCount));
        }
        if (count > 0) return new Source(key.toString(), Arrays.copyOf(pixels, count));
        try { return sprite(resources, model.getParticleIcon(), 0xFFFFFF); }
        catch (RuntimeException | LinkageError unsupported) { return MISSING; }
    }

    /** 键只记录模型实际使用的 tint，忽略耐久、名称等无关组件。 */
    static List<Integer> tintKey(ItemStack stack, BakedModel model) {
        if (stack == null || stack.isEmpty() || model == null || stack.is(ItemTags.DYEABLE)) return List.of();
        try {
            var key = new ArrayList<Integer>();
            tintMap(stack, quads(model)).forEach((index, rgb) -> { key.add(index); key.add(rgb); });
            return List.copyOf(key);
        } catch (RuntimeException | LinkageError unsupported) { return List.of(); }
    }

    private static Map<Integer, Integer> tintMap(ItemStack stack, List<BakedQuad> quads) {
        var tints = new TreeMap<Integer, Integer>();
        if (stack.is(ItemTags.DYEABLE)) return tints;
        var colors = Minecraft.getInstance().getItemColors();
        for (BakedQuad quad : quads) if (quad.isTinted() && quad.getTintIndex() >= 0) {
            int index = quad.getTintIndex();
            if (tints.containsKey(index)) continue;
            int rgb = colors.getColor(stack, index);
            tints.put(index, rgb & 0xFFFFFF);
        }
        return tints;
    }

    private static List<BakedQuad> quads(BakedModel model) {
        var quads = new LinkedHashMap<LayerKey, BakedQuad>();
        RandomSource random = RandomSource.create(42);
        ResourceLocation lastId = null;
        int lastTint = -1;
        for (int face = -1; face < Direction.values().length; face++) {
            random.setSeed(42);
            var found = model.getQuads(null, face < 0 ? null : Direction.values()[face], random);
            // 同一图层的挤出侧面只占一个名额，超大模型等距抽样到末尾。
            int count = Math.min(MAX_QUADS_PER_FACE, found.size());
            for (int i = 0; i < count; i++) {
                int index = count == found.size() ? i : (int) ((long) i * (found.size() - 1) / (count - 1));
                BakedQuad quad = found.get(index);
                var sprite = quad.getSprite();
                if (sprite == null) continue;
                var id = sprite.contents().name();
                if (MissingTextureAtlasSprite.getLocation().equals(id)) continue;
                int tint = quad.getTintIndex();
                if (id.equals(lastId) && tint == lastTint) continue;
                lastId = id;
                lastTint = tint;
                quads.putIfAbsent(new LayerKey(id, tint), quad);
                if (quads.size() >= MAX_SPRITES) return List.copyOf(quads.values());
            }
        }
        return List.copyOf(quads.values());
    }

    private static List<ArmorMaterial.Layer> wearingLayers(ItemStack stack, EquipmentSlot slot) {
        if (!(stack.getItem() instanceof ArmorItem armor) || armor.getEquipmentSlot() != slot) return List.of();
        try {
            return armor.getMaterial().value().layers();
        } catch (RuntimeException | LinkageError unsupported) { return List.of(); }
    }

    private static void addSprite(Map<SpriteKey, TextureAtlasSprite> sprites, TextureAtlasSprite sprite, int tint) {
        if (sprite == null || sprites.size() >= MAX_SPRITES) return;
        ResourceLocation id = sprite.contents().name();
        if (!MissingTextureAtlasSprite.getLocation().equals(id)) sprites.putIfAbsent(new SpriteKey(id, tint), sprite);
    }

    private static Source sprite(ResourceManager resources, TextureAtlasSprite sprite, int tint) {
        try {
            if (sprite == null) return MISSING;
            var contents = sprite.contents();
            ResourceLocation id = contents.name();
            if (MissingTextureAtlasSprite.getLocation().equals(id)) return MISSING;
            ResourceLocation png = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "textures/" + id.getPath() + ".png");
            return read(resources, png, null, new FrameSize(contents.width(), contents.height()),
                    tint, MAX_SAMPLES / MAX_SPRITES);
        } catch (RuntimeException | LinkageError unsupported) { return MISSING; }
    }

    /** 成功时调用方负责 close；先限制编码和解码尺寸，缺失或不支持时返回 null。 */
    static NativeImage readImage(ResourceManager manager, ResourceLocation id) {
        try { return readImage(manager.getResource(id).orElse(null)); }
        catch (RuntimeException | LinkageError unsupported) { return null; }
    }

    private static NativeImage readImage(Resource resource) {
        if (resource == null) return null;
        try {
            byte[] bytes;
            try (var input = resource.open()) { bytes = input.readNBytes(MAX_BYTES + 1); }
            if (!validPng(bytes)) return null;
            return NativeImage.read(NativeImage.Format.RGBA, new ByteArrayInputStream(bytes));
        } catch (Exception | LinkageError unsupported) { return null; }
    }

    private static Source read(ResourceManager resources, ResourceLocation png, EquipmentSlot slot,
                               FrameSize hint, int tint, int limit) {
        try {
            var resource = resources.getResource(png).orElse(null);
            if (resource == null) return MISSING;
            try (NativeImage image = readImage(resource)) {
                if (image == null) return MISSING;
                int width = hint == null ? image.getWidth() : hint.width();
                int height = hint == null ? image.getHeight() : hint.height();
                int[] first = {Integer.MIN_VALUE};
                var animation = resource.metadata().getSection(AnimationMetadataSection.SERIALIZER).orElse(null);
                if (animation != null) {
                    var size = animation.calculateFrameSize(image.getWidth(), image.getHeight());
                    if (hint == null) { width = size.width(); height = size.height(); }
                    animation.forEachFrame((index, time) -> { if (first[0] == Integer.MIN_VALUE) first[0] = index; });
                }
                if (width <= 0 || height <= 0 || image.getWidth() % width != 0 || image.getHeight() % height != 0) return MISSING;
                int columns = image.getWidth() / width, rows = image.getHeight() / height;
                int frame = first[0] == Integer.MIN_VALUE ? 0 : first[0];
                if (frame < 0 || frame >= columns * rows) return MISSING;
                int x0 = frame % columns * width, y0 = frame / columns * height;
                int sampleColumns = Math.min(width, Math.min(limit, (int) Math.ceil(Math.sqrt((double) limit * width / height))));
                int sampleRows = Math.min(height, Math.max(1, limit / sampleColumns));
                int[] pixels = new int[limit];
                int count = 0;
                // 每格确定性抖动采一点，避免高清细条纹与等距采样重合，也覆盖完整长条图。
                for (int row = 0; row < sampleRows; row++) {
                    for (int column = 0; column < sampleColumns; column++) {
                        int seed = row * sampleColumns + column;
                        int x = sampleCoordinate(column, width, sampleColumns, seed * 2);
                        int y = sampleCoordinate(row, height, sampleRows, seed * 2 + 1);
                        if (slot != null && !slotPixel(slot, (x + .5) * 64 / width, (y + .5) * 32 / height)) continue;
                        int pixel = image.getPixelRGBA(x0 + x, y0 + y);
                        if ((pixel >>> 24) < 16) continue;
                        pixels[count++] = multiply(pixel, tint);
                    }
                }
                return count == 0 ? MISSING : new Source(png + "#" + frame + ":" + width + "x" + height + ":" + Integer.toHexString(tint), Arrays.copyOf(pixels, count));
            }
        } catch (Exception | LinkageError unsupported) { return MISSING; }
    }

    private static boolean validPng(byte[] bytes) {
        if (bytes.length < 24 || bytes.length > MAX_BYTES) return false;
        var header = ByteBuffer.wrap(bytes);
        if (header.getLong(0) != 0x89504E470D0A1A0AL || header.getInt(12) != 0x49484452) return false;
        int width = header.getInt(16), height = header.getInt(20);
        return width > 0 && height > 0 && width <= 4096 && height <= 4096 && (long) width * height <= 4194304;
    }

    private static int multiply(int abgr, int rgb) {
        int red = (abgr & 255) * (rgb >> 16 & 255) / 255;
        int green = (abgr >> 8 & 255) * (rgb >> 8 & 255) / 255;
        int blue = (abgr >> 16 & 255) * (rgb & 255) / 255;
        return abgr & 0xFF000000 | blue << 16 | green << 8 | red;
    }

    private static int sampleCoordinate(int cell, int extent, int cells, int seed) {
        int low = cell * extent / cells, high = (cell + 1) * extent / cells;
        int hash = seed + 0x9E3779B9;
        hash = (hash ^ hash >>> 16) * 0x7FEB352D;
        hash = (hash ^ hash >>> 15) * 0x846CA68B;
        return low + Math.floorMod(hash ^ hash >>> 16, high - low);
    }

    private static boolean wearable(EquipmentSlot slot) {
        return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
    }

    private static boolean slotPixel(EquipmentSlot slot, double x, double y) {
        return switch (slot) {
            case HEAD -> box(x, y, 0, 0, 8, 8, 8) || box(x, y, 32, 0, 8, 8, 8);
            case CHEST -> box(x, y, 16, 16, 8, 12, 4) || box(x, y, 40, 16, 4, 12, 4);
            case LEGS -> box(x, y, 16, 16, 8, 12, 4) || box(x, y, 0, 16, 4, 12, 4);
            case FEET -> box(x, y, 0, 16, 4, 12, 4);
            default -> false;
        };
    }

    private static boolean box(double x, double y, int u, int v, int width, int height, int depth) {
        return y >= v && y < v + depth && x >= u + depth && x < u + depth + 2 * width
                || y >= v + depth && y < v + depth + height && x >= u && x < u + 2 * (width + depth);
    }
}
