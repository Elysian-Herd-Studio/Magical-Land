package top.elysianherd.magicaland.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ShieldItem;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.RenderUtil;
import top.elysianherd.magicaland.client.config.ModelConfig;

final class PonySideShield {
    private static final ResourceLocation HARNESS = ResourceLocation.fromNamespaceAndPath("magicaland", "geo/armor/shield_harness.geo.json");
    private static final ResourceLocation LEATHER = ResourceLocation.fromNamespaceAndPath("magicaland", "textures/armor/leather.png");
    private static final float DEG = (float) (Math.PI / 180);

    private PonySideShield() {}

    static void render(PonyRenderer renderer, PoseStack matrices, GeoBone body, MultiBufferSource buffers,
                       ModelConfig config, ShieldMotion.Frame frame, EquipmentSlot mount, boolean canGuard, int light, int overlay) {
        if (config == null || config.showHorn || config.showWings || frame.stack().isEmpty()) return;
        float sx = body.getScaleX(), sy = body.getScaleY(), sz = body.getScaleZ();
        if (sx <= 0 || sy <= 0 || sz <= 0) return;

        var player = frame.player();
        boolean off = player != null && frame.stack() == player.getOffhandItem();
        boolean shared = off && player.getMainHandItem().getItem() instanceof ShieldItem;

        matrices.pushPose();
        try {
            RenderUtil.prepMatrixForBone(matrices, body);
            var harness = GeckoLibCache.getBakedModels().get(HARNESS);
            if (!frame.left()) ManeMirror.reflect(matrices);
            if (harness != null && mount != EquipmentSlot.CHEST) {
                var strap = shared ? null : harness.getBone("strap").orElse(null);
                if (strap != null)
                    PonyArmorRenderer.renderPart(renderer, matrices, strap, buffers, LEATHER, 0xFFFFFF, false, light, overlay, null);
                var pad = harness.getBone("pad").orElse(null);
                if (pad != null)
                    PonyArmorRenderer.renderPart(renderer, matrices, pad, buffers, LEATHER, 0xFFFFFF, false, light, overlay, null);
            }

            // 皮带随身体伸缩，固定座和盾牌以背部为基准保持原尺寸。
            matrices.translate(0, 18f / 16, 0);
            matrices.scale(1 / sx, 1 / sy, 1 / sz);
            matrices.translate(0, -18f / 16, 0);
            var anchor = harness == null ? null : harness.getBone("anchor").orElse(null);
            if (anchor != null)
                PonyArmorRenderer.renderPart(renderer, matrices, anchor, buffers, LEATHER, 0xFFFFFF, false, light, overlay, null);
            if (!frame.left()) ManeMirror.reflect(matrices);

            var client = Minecraft.getInstance();
            int seed = player == null ? 0 : player.getId() * 2 + (off ? 1 : 0);
            // 坐进矿车时沿背部上移两像素，避开车底。
            if (player != null && player.getVehicle() instanceof AbstractMinecart)
                matrices.translate(0, 0, -2f / 16);
            renderer.frameShield(matrices, frame);
            PonyCarryPose.multiply(matrices, itemPose(frame.left()));
            // 收起时使用资源包的未格挡模型。
            client.getItemRenderer().renderStatic(canGuard ? player : null, frame.stack(), ItemDisplayContext.NONE, frame.left(),
                    matrices, buffers, player == null ? client.level : player.level(), light, overlay, seed);
        } finally { matrices.popPose(); }
    }

    static Matrix4f itemPose(boolean left) {
        float side = left ? -1 : 1;
        // 两侧盾顶都朝前，保留旗帜方向。抵消物品中心偏移，让盾板内面贴住固定座。
        return new Matrix4f().translation(side * 5.88f, 13.43f, 1.31f)
                .rotateZ(side * 5.4f * DEG).rotateY(-side * .46f * DEG).rotateX(.6f * DEG)
                .rotateX(-90 * DEG).rotateY(side * 90 * DEG).scale(16f / 22).translate(8, 8, 7);
    }
}
