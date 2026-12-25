package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import top.elysianherd.magicaland.client.render.PonyCamera;

@Mixin(Camera.class)
public abstract class PonyCameraMixin {
    @ModifyArg(method = "update", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/Camera;setPos(DDD)V"))
    private double magicaland$cameraHeight(double y) {
        var camera = (Camera) (Object) this;
        if (camera.isThirdPerson() || camera != MinecraftClient.getInstance().gameRenderer.getCamera()) return y;
        return y + PonyCamera.heightOffset(camera.getFocusedEntity());
    }
}
