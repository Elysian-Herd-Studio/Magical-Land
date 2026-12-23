package top.elysianherd.magicaland.client.render;

import top.elysianherd.magicaland.client.ClientEvents;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.model.BakedModel;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 未适配的盔甲保留自己的配色，借用小马盔甲的形状和手绘明暗。 */
final class PonyArmorAutoColors {
    private static final ResourceLocation DEFINITION = ResourceLocation.fromNamespaceAndPath("magicaland", "textures/armor/templates/metal.json");
    static final ResourceLocation FALLBACK = ResourceLocation.fromNamespaceAndPath("magicaland", "textures/armor/iron.png");
    private static final Logger LOGGER = LoggerFactory.getLogger("Magical-Land/Armor");
    private static final int MAX_ENTRIES = 256, MAX_WORK_PER_TICK = 8;
    private static final long MAX_BYTES = 16L * 1024 * 1024;
    private static final Map<SourceKey, SourceEntry> SOURCES = new LinkedHashMap<>(16, 0.75f, true);
    private static final Map<ArmorPalette.Palette, Entry> TEXTURES = new LinkedHashMap<>(16, 0.75f, true);
    private static final Map<Item, Long> MODEL_RETRY = new LinkedHashMap<>(16, 0.75f, true);
    private static ArmorColorTemplate template;
    private static long tick, bytes;
    private static int sampled, generated;
    private static boolean initialized, templateFailed, warned;

    private PonyArmorAutoColors() {}

    static void init() {
        if (initialized) return;
        initialized = true;
        ClientEvents.onReload(ResourceLocation.fromNamespaceAndPath("magicaland", "armor_auto_colors"), manager -> Minecraft.getInstance().execute(PonyArmorAutoColors::clear));
        ClientEvents.onTick(client -> {
            tick++;
            sampled = generated = 0;
            Iterator<Entry> entries = TEXTURES.values().iterator();
            while (entries.hasNext()) {
                Entry entry = entries.next();
                if (tick - entry.used > 100 || ((TEXTURES.size() >= MAX_ENTRIES * 3 / 4 || bytes >= MAX_BYTES * 3 / 4)
                        && tick - entry.used > 5)) {
                    client.getTextureManager().release(entry.id);
                    bytes -= entry.bytes;
                    entries.remove();
                }
            }
        });
        ClientEvents.onDisconnect(client -> clear());
        ClientEvents.onStopping(client -> clear());
    }

    static ResourceLocation get(ItemStack stack, ArmorItem armor, AbstractClientPlayer player) {
        try {
            Minecraft client = Minecraft.getInstance();
            SourceKey wearing = new SourceKey(stack.getItem(), armor.getEquipmentSlot(), null, List.of(), true);
            SourceKey key = wearing;
            SourceEntry source = SOURCES.get(key);
            if (source == null) {
                BakedModel model = model(client, stack, player);
                key = new SourceKey(stack.getItem(), armor.getEquipmentSlot(), model, ArmorColorSource.tintKey(stack, model), false);
                source = SOURCES.get(key);
                if (source == null) {
                    if (sampled >= MAX_WORK_PER_TICK) return FALLBACK;
                    sampled++;
                    ArmorColorSource.Source pixels = ArmorColorSource.resolve(stack, armor.getEquipmentSlot(), model);
                    source = new SourceEntry(pixels.palette());
                    if (pixels.key().startsWith("armor:")) key = wearing;
                    if (SOURCES.size() >= MAX_ENTRIES) SOURCES.remove(SOURCES.keySet().iterator().next());
                    SOURCES.put(key, source);
                }
            }
            ArmorPalette.Palette palette = source.palette;
            if (stack.has(DataComponents.DYED_COLOR)) {
                int dye = stack.get(DataComponents.DYED_COLOR).rgb() & 0xFFFFFF;
                palette = new ArmorPalette.Palette(dye,
                        palette == null || palette.accent() == palette.body() ? dye : palette.accent());
            }
            return palette == null ? FALLBACK : texture(palette);
        } catch (RuntimeException | LinkageError failure) {
            warn(failure);
            return FALLBACK;
        }
    }

    private static BakedModel model(Minecraft client, ItemStack stack, AbstractClientPlayer player) {
        Long retry = MODEL_RETRY.get(stack.getItem());
        if (retry != null && tick < retry) return null;
        try {
            BakedModel model = client.getItemRenderer().getModel(stack, player.level(), player, player.getId());
            MODEL_RETRY.remove(stack.getItem());
            return model;
        } catch (RuntimeException | LinkageError failure) {
            if (MODEL_RETRY.size() >= MAX_ENTRIES) MODEL_RETRY.remove(MODEL_RETRY.keySet().iterator().next());
            MODEL_RETRY.put(stack.getItem(), tick + 20);
            warn(failure);
            // 物品预览坏了仍可读取正常穿戴图，失败查询短暂退避。
            return null;
        }
    }

    private static ResourceLocation texture(ArmorPalette.Palette palette) {
        Entry cached = TEXTURES.get(palette);
        if (cached != null) { cached.used = tick; return cached.id; }
        if (templateFailed || generated >= MAX_WORK_PER_TICK) return FALLBACK;
        NativeImage image = null;
        DynamicTexture texture = null;
        ResourceLocation registered = null;
        try {
            loadTemplate();
            long cost = (long) template.width() * template.height() * 8;
            // 还未提交的绘制可能引用旧图，渲染途中不驱逐或改写它。
            if (TEXTURES.size() >= MAX_ENTRIES || bytes + cost > MAX_BYTES) return FALLBACK;
            generated++;
            int[] pixels = template.paint(palette);
            image = new NativeImage(NativeImage.Format.RGBA, template.width(), template.height(), false);
            for (int y = 0; y < template.height(); y++) for (int x = 0; x < template.width(); x++)
                image.setPixelRGBA(x, y, pixels[y * template.width() + x]);
            texture = new DynamicTexture(image);
            image = null;
            var manager = Minecraft.getInstance().getTextureManager();
            registered = manager.register("magicaland_auto_armor", texture);
            texture.setFilter(false, false);
            texture.upload();
            TEXTURES.put(palette, new Entry(registered, tick, cost));
            bytes += cost;
            return registered;
        } catch (Exception failure) {
            if (registered != null) Minecraft.getInstance().getTextureManager().release(registered);
            else if (texture != null) texture.close();
            else if (image != null) image.close();
            templateFailed = true;
            warn(failure);
            return FALLBACK;
        }
    }

    private static void loadTemplate() throws IOException {
        if (template != null) return;
        var resources = Minecraft.getInstance().getResourceManager();
        byte[] json;
        try (var input = resources.getResourceOrThrow(DEFINITION).open()) {
            json = input.readNBytes(65537);
        }
        if (json.length > 65536) throw new IOException("Armor template metadata too large");
        var definition = JsonParser.parseString(new String(json, StandardCharsets.UTF_8)).getAsJsonObject();
        ResourceLocation id = ResourceLocation.tryParse(definition.get("texture").getAsString());
        if (id == null) throw new IOException("Invalid armor template texture");
        try (NativeImage image = ArmorColorSource.readImage(resources, id)) {
            if (image == null) throw new IOException("Missing armor template texture");
            int[] pixels = new int[image.getWidth() * image.getHeight()];
            for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++)
                pixels[y * image.getWidth() + x] = image.getPixelRGBA(x, y);
            template = ArmorColorTemplate.parse(definition, image.getWidth(), image.getHeight(), pixels);
        }
    }

    private static void warn(Throwable failure) {
        if (warned) return;
        warned = true;
        LOGGER.warn("盔甲取色遇到异常，使用可用贴图或基础外观", failure);
    }

    private static void clear() {
        var manager = Minecraft.getInstance().getTextureManager();
        for (Entry entry : TEXTURES.values()) manager.release(entry.id);
        TEXTURES.clear();
        SOURCES.clear();
        MODEL_RETRY.clear();
        template = null;
        bytes = 0;
        sampled = generated = 0;
        templateFailed = warned = false;
    }

    private record SourceKey(Item item, EquipmentSlot slot, BakedModel model, List<Integer> tints, boolean wearing) {}
    private record SourceEntry(ArmorPalette.Palette palette) {}
    private static final class Entry {
        final ResourceLocation id;
        final long bytes;
        long used;
        Entry(ResourceLocation id, long used, long bytes) { this.id = id; this.used = used; this.bytes = bytes; }
    }
}
