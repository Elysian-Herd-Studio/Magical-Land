package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.client.animation.ClientStorm;
import top.elysianherd.magicaland.client.api.AppearanceAnatomy;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.render.PonyBodyYaw;
import top.elysianherd.magicaland.client.render.PonyRenderView;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "renderFlame", at = @At("HEAD"), cancellable = true)
    private void magicaland$stormFire(PoseStack matrices, MultiBufferSource vertices, Entity entity,
                                      Quaternionf rotation, CallbackInfo ci) {
        if (!(entity instanceof AbstractClientPlayer player) || !ClientStorm.active(player)
                || player.isInvisible() || !PonyBodyYaw.worldPose()) return;
        var client = Minecraft.getInstance();
        var frame = ClientStorm.frame(player, client.getTimer().getGameTimeDeltaPartialTick(true));
        if (frame != null && frame.electrified() && PonyRenderView.world(client, player) == PonyRenderView.NORMAL)
            ci.cancel();
    }

    @ModifyArg(method = "render", index = 6, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;renderShadow(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/Entity;FFLnet/minecraft/world/level/LevelReader;F)V"))
    private float magicaland$ponyShadowRadius(PoseStack matrices, MultiBufferSource vertices,
            Entity entity, float opacity, float tickDelta, LevelReader world, float radius) {
        if (entity instanceof AbstractClientPlayer player && Config.getInstance().replacePlayerModel
                && AppearanceAnatomy.forPlayer(player) != null) {
            // 待机时后蹄外角距中心约 0.70 格，留出阴影贴图的透明边缘。
            return 0.75F;
        }
        return radius;
    }
}
