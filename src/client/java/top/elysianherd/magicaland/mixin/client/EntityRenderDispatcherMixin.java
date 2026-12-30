package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.world.WorldView;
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
    @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
    private void magicaland$stormFire(MatrixStack matrices, VertexConsumerProvider vertices, Entity entity,
                                      Quaternionf rotation, CallbackInfo ci) {
        if (!(entity instanceof AbstractClientPlayerEntity player) || !ClientStorm.active(player)
                || player.isInvisible() || !PonyBodyYaw.worldPose()) return;
        var client = MinecraftClient.getInstance();
        var frame = ClientStorm.frame(player, client.getRenderTickCounter().getTickDelta(false));
        if (frame != null && frame.electrified() && PonyRenderView.world(client, player) == PonyRenderView.NORMAL)
            ci.cancel();
    }

    @ModifyArg(method = "render", index = 6, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/EntityRenderDispatcher;renderShadow(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/entity/Entity;FFLnet/minecraft/world/WorldView;F)V"))
    private float magicaland$ponyShadowRadius(MatrixStack matrices, VertexConsumerProvider vertices,
            Entity entity, float opacity, float tickDelta, WorldView world, float radius) {
        if (entity instanceof AbstractClientPlayerEntity player && Config.getInstance().replacePlayerModel
                && AppearanceAnatomy.forPlayer(player) != null) {
            // 待机时后蹄外角距中心约 0.70 格，留出阴影贴图的透明边缘。
            return 0.75F;
        }
        return radius;
    }
}
