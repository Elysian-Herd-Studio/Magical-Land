package top.elysianherd.magicaland.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.RenderUtil;
import top.elysianherd.magicaland.client.config.ModelConfig;

final class PonySatchel {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("magicaland", "geo/armor/satchel.geo.json");
    private static final ResourceLocation LEATHER = ResourceLocation.fromNamespaceAndPath("magicaland", "textures/armor/leather.png");
    private static final ResourceLocation TINT = ResourceLocation.fromNamespaceAndPath("magicaland", "textures/armor/satchel_tint.png");
    private static final float DEG = (float) (Math.PI / 180);

    private PonySatchel() {}

    static void render(PonyRenderer renderer, PoseStack matrices, GeoBone body, MultiBufferSource buffers,
                       ModelConfig config, PonyHeldItems.Frame frame, ItemStack preview, EquipmentSlot mount,
                       boolean renderItem, int light, int overlay) {
        if (config == null || config.showHorn || config.showWings) return;
        var model = GeckoLibCache.getBakedModels().get(MODEL);
        if (model == null) return;
        boolean chest = mount == EquipmentSlot.CHEST;
        var strap = chest ? null : model.getBone("strap").orElse(null);
        var bag = model.getBone(chest ? "chest_bag" : "bag").orElse(null);
        var clasp = model.getBone(chest ? "chest_clasp" : "clasp").orElse(null);
        if (bag == null || clasp == null) return;
        boolean left = !preview.isEmpty() || !frame.mainLeft();
        boolean dyed = !config.satchelColorLocked && !ModelConfig.DEFAULT_SATCHEL_COLOR.equalsIgnoreCase(config.satchelColor);
        ResourceLocation texture = dyed ? TINT : LEATHER;
        int color = dyed ? renderer.parseHexColor(config.satchelColor) : 0xFFFFFF;

        matrices.pushPose();
        try {
            RenderUtil.prepMatrixForBone(matrices, body);
            matrices.pushPose();
            try {
                if (!left) ManeMirror.reflect(matrices);
                if (strap != null)
                    PonyArmorRenderer.renderPart(renderer, matrices, strap, buffers, texture, color, false, light, overlay, null);
                if (mount == EquipmentSlot.LEGS) matrices.translate(-.13 / 16, 0, -.28 / 16);
                PonyArmorRenderer.renderPart(renderer, matrices, bag, buffers, texture, color, false, light, overlay, null);
                PonyArmorRenderer.renderPart(renderer, matrices, clasp, buffers, LEATHER, 0xFFFFFF, false, light, overlay, null);
            } finally { matrices.popPose(); }

            if (!renderItem) return;
            var item = preview.isEmpty() ? frame.stowedItem() : preview;
            if (item.isEmpty()) return;
            var client = Minecraft.getInstance();
            var player = frame.player();
            var world = player == null ? client.level : player.level();
            int seed = player == null ? 73 : player.getId() * 2 + 1;
            var items = client.getItemRenderer();
            var mode = PonyHeldItems.carryMode(player, item);
            boolean flat = mode == ItemDisplayContext.GUI || !items.getModel(item, world, player, seed).isGui3d();
            PonyCarryPose.multiply(matrices, itemPose(mount, left, flat, item));
            items.renderStatic(player, item, mode, left, matrices, buffers, world, light, overlay, seed);
        } finally { matrices.popPose(); }
    }

    static Matrix4f itemPose(EquipmentSlot mount, boolean left, boolean flat, ItemStack item) {
        boolean chest = mount == EquipmentSlot.CHEST;
        float side = left ? -1 : 1;
        var pose = new Matrix4f();
        if (mount == EquipmentSlot.LEGS) pose.translate(side * .13f, 0, -.28f);
        // 包身和袋口各有一次倾斜，左右换肩时保持物品图案正向。
        if (chest) pose.translate(side * 6.045f, 17.065f, 1.499f);
        else pose.translate(side * 5.172f, 17.219f, 1.652f);
        pose.rotateZ(side * 7 * DEG).rotateX((chest ? -10 : -15) * DEG)
                .rotateZ(-side * 5.9f * DEG).rotateX(56 * DEG).rotateY(side * 90 * DEG);
        if (!flat) return pose.scale(.15f, .15f, .072f);
        if (item.is(Items.CARROT) || item.is(Items.GOLDEN_CARROT)) pose.rotateZ(-side * 36 * DEG);
        if (item.is(Items.TORCH) || item.is(Items.SOUL_TORCH) || item.is(Items.REDSTONE_TORCH))
            return pose.scale(.32f).translate(0, .17f, 0);
        return pose.scale(.269f);
    }
}
