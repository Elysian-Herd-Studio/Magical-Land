package top.elysianherd.magicaland.client.render;

import top.elysianherd.magicaland.client.ClientEvents;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.LoggerFactory;
import top.elysianherd.magicaland.client.config.ModelConfig;

public final class EyeTintTextures {
    private static final ResourceLocation SOURCE = ResourceLocation.fromNamespaceAndPath("magicaland", "textures/entity/base.png");
    private static final int MAX_ENTRIES = 64;
    private static final long MAX_BYTES = 32L * 1024 * 1024;
    private static final Map<Palette, Entry> CACHE = new LinkedHashMap<>(16, 0.75f, true);
    private static NativeImage source;
    private static long tick, bytes;
    private static boolean initialized, failed;

    private EyeTintTextures() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        ClientEvents.onReload(ResourceLocation.fromNamespaceAndPath("magicaland", "iris_colors"), manager -> Minecraft.getInstance().execute(EyeTintTextures::clear));
        ClientEvents.onTick(client -> {
            tick++;
            Iterator<Entry> entries = CACHE.values().iterator();
            while (entries.hasNext()) {
                Entry entry = entries.next();
                if (tick - entry.used > 100 || ((CACHE.size() >= MAX_ENTRIES * 3 / 4 || bytes >= MAX_BYTES * 3 / 4) && tick - entry.used > 5)) {
                    client.getTextureManager().release(entry.id);
                    bytes -= entry.bytes;
                    entries.remove();
                }
            }
        });
        ClientEvents.onDisconnect(client -> clear());
        ClientEvents.onStopping(client -> clear());
    }

    public static ResourceLocation get(ModelConfig config, boolean pupil) {
        if (config == null || failed) return null;
        Palette key = new Palette(IrisPalette.base(config), IrisPalette.light(config),
                BodyColorRamp.rgb(pupil ? config.pupilColor : config.eyelashColor), BodyColorRamp.rgb(config.scleraColor));
        if (key.base == IrisPalette.DEFAULT_BASE && key.light == IrisPalette.DEFAULT_LIGHT
                && key.black == 0 && key.sclera == 0xFFFFFF) return null;
        Entry existing = CACHE.get(key);
        if (existing != null) { existing.used = tick; return existing.id; }
        NativeImage image = null;
        DynamicTexture texture = null;
        ResourceLocation registered = null;
        try {
            Minecraft client = Minecraft.getInstance();
            if (source == null) {
                try (var input = client.getResourceManager().getResourceOrThrow(SOURCE).open()) {
                    source = NativeImage.read(NativeImage.Format.RGBA, input);
                }
                if (source.getWidth() != source.getHeight() || source.getWidth() % 256 != 0 || source.getWidth() > 1024) {
                    source.close(); source = null;
                    throw new IllegalArgumentException("Eye tint needs the existing square UV layout at a multiple of 256 pixels, up to 1024");
                }
            }
            long cost = (long) source.getWidth() * source.getHeight() * 8;
            // 不在渲染中途销毁其他玩家尚在顶点缓冲里引用的贴图。
            if (CACHE.size() >= MAX_ENTRIES || bytes + cost > MAX_BYTES) return null;
            image = new NativeImage(NativeImage.Format.RGBA, source.getWidth(), source.getHeight(), false);
            image.copyFrom(source);
            for (int y = 0; y < source.getHeight(); y++) for (int x = 0; x < source.getWidth(); x++) {
                image.setPixelRGBA(x, y, EyePalette.recolorAbgr(source.getPixelRGBA(x, y), x, y, source.getWidth(), source.getHeight(),
                        key.base, key.light, key.black, key.sclera));
            }
            texture = new DynamicTexture(image);
            image = null;
            registered = client.getTextureManager().register("magicaland_iris", texture);
            texture.setFilter(false, false);
            texture.upload();
            CACHE.put(key, new Entry(registered, tick, cost));
            bytes += cost;
            return registered;
        } catch (Exception exception) {
            if (registered != null) Minecraft.getInstance().getTextureManager().release(registered);
            else if (texture != null) texture.close();
            else if (image != null) image.close();
            failed = true;
            LoggerFactory.getLogger(EyeTintTextures.class).warn("虹膜调色暂不可用，资源重载前保留原眼色", exception);
            return null;
        }
    }

    private static void clear() {
        for (Entry entry : CACHE.values()) Minecraft.getInstance().getTextureManager().release(entry.id);
        CACHE.clear(); bytes = 0; failed = false;
        if (source != null) { source.close(); source = null; }
    }

    private record Palette(int base, int light, int black, int sclera) {}
    private static final class Entry {
        final ResourceLocation id; final long bytes; long used;
        Entry(ResourceLocation id, long used, long bytes) { this.id = id; this.used = used; this.bytes = bytes; }
    }
}
