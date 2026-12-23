package top.elysianherd.magicaland.client.render;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** 自定义装备没有普通模型贴图时，在所属模组内查找同名资源。 */
final class ArmorItemFallback {
    private static final List<String> DIRECTORIES = List.of(
            "render/", "textures/models/armor/", "textures/armor/", "textures/item/");

    private ArmorItemFallback() {}

    static ArmorColorSource.Source resolve(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String name = id.getPath();
        var exact = find(id, name);
        if (exact != null) return exact;

        // 部分装甲款沿用基础款贴图，潜水面罩和气瓶共用一张套装贴图。
        if (name.endsWith("_armored")) return find(id, name.substring(0, name.length() - "_armored".length()));
        if (name.endsWith("_mask") || name.endsWith("_tank"))
            return find(id, name.substring(0, name.lastIndexOf('_')) + "_set");
        return null;
    }

    private static ArmorColorSource.Source find(ResourceLocation id, String name) {
        for (String directory : DIRECTORIES) {
            var texture = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), directory + name + ".png");
            var source = ArmorColorSource.fallbackTexture(texture);
            if (source != null) return source;
        }
        return null;
    }
}
