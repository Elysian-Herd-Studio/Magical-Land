package top.elysianherd.magicaland.client.render;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.RenderUtil;

/** 旧版护甲按当前骨骼逐段绘制，不再执行另一套身体动画。 */
public final class PonyArmorRenderer {
    private static final ResourceLocation METAL = id("geo/armor/metal.geo.json");
    private static final ResourceLocation LEATHER = id("geo/armor/leather.geo.json");
    private static final ResourceLocation TURTLE = id("geo/armor/turtle.geo.json");
    private static final ResourceLocation TURTLE_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/models/armor/turtle_layer_1.png");

    private PonyArmorRenderer() {}

    public static void init() {
        PonyArmorTextures.init();
        PonyArmorAutoColors.init();
    }

    static boolean hidesBone(AbstractClientPlayer player, String bone) {
        if (player == null) return false;
        if ("BackMane".equals(bone)) {
            for (ItemStack stack : player.getArmorSlots()) {
                if (stack.getItem() instanceof ArmorItem) return true;
            }
            return false;
        }
        if (!"FrontMane".equals(bone) && !"Ears".equals(bone)) return false;
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(helmet.getItem() instanceof ArmorItem armor) || armor.getEquipmentSlot() != EquipmentSlot.HEAD) return false;
        return armor.getMaterial() == ArmorMaterials.TURTLE || "FrontMane".equals(bone) && hasPlume(armor);
    }

    static boolean hasPlume(ArmorItem armor) {
        if (armor.getEquipmentSlot() != EquipmentSlot.HEAD) return false;
        var material = armor.getMaterial();
        return material != null && material != ArmorMaterials.LEATHER && material != ArmorMaterials.TURTLE;
    }

    static String piece(String bone, EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> "Head".equals(bone) ? "helmet" : null;
            case CHEST -> "Body".equals(bone) ? "chest" : "Neck".equals(bone) ? "neck" : null;
            case LEGS -> "Body".equals(bone) ? "legs" : null;
            case FEET -> switch (bone) {
                case "LFrontHoof" -> "lfront";
                case "RFrontHoof" -> "rfront";
                case "LHindHoof" -> "lhind";
                case "RHindHoof" -> "rhind";
                default -> null;
            };
            default -> null;
        };
    }

    static String material(ArmorItem armor) {
        if (armor.getMaterial() == ArmorMaterials.LEATHER) return "leather";
        if (armor.getMaterial() == ArmorMaterials.CHAIN) return "chainmail";
        if (armor.getMaterial() == ArmorMaterials.IRON) return "iron";
        if (armor.getMaterial() == ArmorMaterials.GOLD) return "gold";
        if (armor.getMaterial() == ArmorMaterials.DIAMOND) return "diamond";
        if (armor.getMaterial() == ArmorMaterials.NETHERITE) return "netherite";
        if (armor.getMaterial() == ArmorMaterials.TURTLE) return "turtle";
        return null;
    }

    static ResourceLocation texture(String material, EquipmentSlot slot) {
        if ("turtle".equals(material)) return slot == EquipmentSlot.HEAD ? TURTLE_TEXTURE : null;
        return switch (slot) {
            case HEAD, CHEST, LEGS, FEET -> id("textures/armor/" + material + ".png");
            default -> null;
        };
    }

    static EquipmentSlot renderAtBone(PonyRenderer renderer, PoseStack matrices, GeoBone bone,
            MultiBufferSource buffers, AbstractClientPlayer player, int light, int overlay,
            BodyFlightAura.Capture aura) {
        if (player == null || player.isSpectator() || bone.isHidden()) return null;
        EquipmentSlot mount = null;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            String piece = piece(bone.getName(), slot);
            if (piece == null) continue;
            ItemStack stack = player.getItemBySlot(slot);
            if (!(stack.getItem() instanceof ArmorItem armor) || armor.getEquipmentSlot() != slot) continue;
            String material = material(armor);
            boolean automatic = material == null;
            ResourceLocation texture = automatic ? PonyArmorAutoColors.get(stack, armor, player) : texture(material, slot);
            if (texture == null) continue;
            ResourceLocation plumeTexture = texture;
            boolean turtle = "turtle".equals(material);
            var model = GeckoLibCache.getBakedModels().get(turtle ? TURTLE : "leather".equals(material) ? LEATHER : METAL);
            if (model == null) continue;
            GeoBone geometry = model.getBone(piece).orElse(null);
            if (geometry == null) continue;
            int color = 0xFFFFFF;
            if (!automatic && stack.has(DataComponents.DYED_COLOR)) {
                ResourceLocation neutral = PonyArmorTextures.neutral(texture);
                if (neutral != null) {
                    texture = neutral;
                    color = stack.get(DataComponents.DYED_COLOR).rgb();
                }
            }
            matrices.pushPose();
            try {
                RenderUtil.prepMatrixForBone(matrices, bone);
                if (turtle) fitTurtle(matrices);
                renderPart(renderer, matrices, geometry, buffers, texture, color, stack.hasFoil(), light, overlay, aura);
                if (slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS && mount == null) mount = slot;
                if (hasPlume(armor)) {
                    GeoBone plume = model.getBone("plume").orElse(null);
                    if (plume != null) {
                        renderPart(renderer, matrices, plume, buffers, plumeTexture,
                                0xFFFFFF, stack.hasFoil(), light, overlay, aura);
                    }
                }
            } finally { matrices.popPose(); }
        }
        return mount;
    }

    static void renderPart(PonyRenderer renderer, PoseStack matrices, GeoBone geometry,
            MultiBufferSource buffers, ResourceLocation texture, int color, boolean glint, int light, int overlay,
            BodyFlightAura.Capture aura) {
        RenderType layer = RenderType.armorCutoutNoCull(texture);
        VertexConsumer consumer = ItemRenderer.getArmorFoilBuffer(buffers, layer, glint);
        // 合并后的 consumer 每个顶点只采样一次包身光剪影。
        if (aura != null) consumer = aura.wrap(consumer, texture);
        for (var cube : geometry.getCubes()) {
            matrices.pushPose();
            try { renderer.renderCube(matrices, cube, consumer, light, overlay, color | 0xFF000000); }
            finally { matrices.popPose(); }
        }
    }

    static void fitTurtle(PoseStack matrices) {
        // 8×8×8 的原版头盔盒映射到当前 8×9×9 头部，保留旧 UV 与膨胀外壳。
        // 上移半个模型像素，保留头盔压低的边缘。
        matrices.translate(0, 26.0 / 16, -5.0 / 16);
        matrices.scale(1, 9f / 8, 9f / 8);
        matrices.translate(0, -28.0 / 16, 0);
    }

    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("magicaland", path); }
}
