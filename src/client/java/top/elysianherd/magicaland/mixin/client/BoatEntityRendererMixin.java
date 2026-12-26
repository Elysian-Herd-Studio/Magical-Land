package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.BoatEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.vehicle.BoatEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.client.animation.ClientBoat;
import top.elysianherd.magicaland.client.render.BoatTransform;

@Mixin(BoatEntityRenderer.class)
public abstract class BoatEntityRendererMixin {
    @Inject(method = "render(Lnet/minecraft/entity/vehicle/BoatEntity;FFLnet/minecraft/client/util/math/MatrixStack;"
            + "Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"))
    private void magicaland$rockBoat(BoatEntity boat, float yaw, float partial, MatrixStack matrices,
            VertexConsumerProvider buffers, int light, CallbackInfo ci) {
        var frame = ClientBoat.frame(boat, partial);
        if (frame != null) BoatTransform.rock(matrices, frame);
    }
}
