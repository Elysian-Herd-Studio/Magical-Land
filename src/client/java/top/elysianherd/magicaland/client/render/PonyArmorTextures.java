package top.elysianherd.magicaland.client.render;

import top.elysianherd.magicaland.client.ClientEvents;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

final class PonyArmorTextures {
    private static final Map<ResourceLocation, ResourceLocation> NEUTRAL = new HashMap<>();
    private static final Set<ResourceLocation> FAILED = new HashSet<>();
    private static boolean initialized;

    private PonyArmorTextures() {}

    static void init() {
        if (initialized) return;
        initialized = true;
        ClientEvents.onReload(ResourceLocation.fromNamespaceAndPath("magicaland", "armor_colors"), manager -> Minecraft.getInstance().execute(PonyArmorTextures::clear));
        ClientEvents.onDisconnect(client -> clear());
        ClientEvents.onStopping(client -> clear());
    }

    static ResourceLocation neutral(ResourceLocation source) {
        ResourceLocation cached = NEUTRAL.get(source);
        if (cached != null) return cached;
        if (FAILED.contains(source) || NEUTRAL.size() >= 8) return null;
        NativeImage image = null;
        DynamicTexture texture = null;
        ResourceLocation registered = null;
        try {
            var client = Minecraft.getInstance();
            try (var input = client.getResourceManager().getResourceOrThrow(source).open()) {
                image = NativeImage.read(NativeImage.Format.RGBA, input);
            }
            if (image.getWidth() > 1024 || image.getHeight() > 1024) throw new IllegalArgumentException("Armor texture too large");
            for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++) {
                image.setPixelRGBA(x, y, neutralPixel(image.getPixelRGBA(x, y)));
            }
            texture = new DynamicTexture(image);
            image = null;
            registered = client.getTextureManager().register("magicaland_armor", texture);
            texture.setFilter(false, false);
            texture.upload();
            NEUTRAL.put(source, registered);
            return registered;
        } catch (Exception failure) {
            if (registered != null) Minecraft.getInstance().getTextureManager().release(registered);
            else if (texture != null) texture.close();
            else if (image != null) image.close();
            FAILED.add(source);
            org.slf4j.LoggerFactory.getLogger("Magical-Land/Armor").warn("盔甲贴图调色暂不可用，保留原贴图", failure);
            return null;
        }
    }

    static int neutralPixel(int abgr) {
        int value = Math.max(abgr & 255, Math.max(abgr >> 8 & 255, abgr >> 16 & 255));
        return abgr & 0xFF000000 | value << 16 | value << 8 | value;
    }

    private static void clear() {
        var manager = Minecraft.getInstance().getTextureManager();
        NEUTRAL.values().forEach(manager::release);
        NEUTRAL.clear();
        FAILED.clear();
    }
}
