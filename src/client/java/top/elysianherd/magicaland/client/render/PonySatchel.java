package top.elysianherd.magicaland.client.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.RenderUtils;
import top.elysianherd.magicaland.client.config.ModelConfig;

final class PonySatchel {
    private static final Identifier MODEL = new Identifier("magicaland", "geo/armor/satchel.geo.json");
    private static final Identifier LEATHER = new Identifier("magicaland", "textures/armor/leather.png");
    private static final Identifier TINT = new Identifier("magicaland", "textures/armor/satchel_tint.png");
    private static final float DEG = (float) (Math.PI / 180);

    private PonySatchel() {}

    static void render(PonyRenderer renderer, MatrixStack matrices, GeoBone body, VertexConsumerProvider buffers,
                       ModelConfig config, PonyHeldItems.Frame frame, EquipmentSlot mount,
                       boolean renderItem, int light, int overlay) {
        if (config == null || config.showHorn || config.showWings) return;
        var model = GeckoLibCache.getBakedModels().get(MODEL);
        if (model == null) return;
        boolean chest = mount == EquipmentSlot.CHEST;
        var strap = chest ? null : model.getBone("strap").orElse(null);
        var bag = model.getBone(chest ? "chest_bag" : "bag").orElse(null);
        var clasp = model.getBone(chest ? "chest_clasp" : "clasp").orElse(null);
        if (bag == null || clasp == null) return;
        boolean left = !frame.mainLeft();
        boolean dyed = !config.satchelColorLocked && !ModelConfig.DEFAULT_SATCHEL_COLOR.equalsIgnoreCase(config.satchelColor);
        Identifier texture = dyed ? TINT : LEATHER;
        int color = dyed ? renderer.parseHexColor(config.satchelColor) : 0xFFFFFF;

        matrices.push();
        try {
            RenderUtils.prepMatrixForBone(matrices, body);
            matrices.push();
            try {
                if (!left) ManeMirror.reflect(matrices);
                if (strap != null)
                    PonyArmorRenderer.renderPart(renderer, matrices, strap, buffers, texture, color, false, light, overlay, null);
                if (mount == EquipmentSlot.LEGS) matrices.translate(-.13 / 16, 0, -.28 / 16);
                PonyArmorRenderer.renderPart(renderer, matrices, bag, buffers, texture, color, false, light, overlay, null);
                PonyArmorRenderer.renderPart(renderer, matrices, clasp, buffers, LEATHER, 0xFFFFFF, false, light, overlay, null);
            } finally { matrices.pop(); }

            if (!renderItem) return;
            var item = frame.stowedItem();
            if (item.isEmpty()) return;
            var client = MinecraftClient.getInstance();
            var player = frame.player();
            var world = player.getWorld();
            int seed = player.getId() * 2 + 1;
            var items = client.getItemRenderer();
            boolean flat = item.isOf(Items.TRIDENT) || !items.getModel(item, world, player, seed).hasDepth();
            PonyCarryPose.multiply(matrices, itemPose(mount, left, flat, item));
            items.renderItem(player, item, PonyHeldItems.carryMode(item), left, matrices, buffers, world, light, overlay, seed);
        } finally { matrices.pop(); }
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
        if (item.isOf(Items.CARROT) || item.isOf(Items.GOLDEN_CARROT)) pose.rotateZ(-side * 36 * DEG);
        if (item.isOf(Items.TORCH) || item.isOf(Items.SOUL_TORCH) || item.isOf(Items.REDSTONE_TORCH))
            return pose.scale(.32f).translate(0, .17f, 0);
        return pose.scale(.269f);
    }
}
