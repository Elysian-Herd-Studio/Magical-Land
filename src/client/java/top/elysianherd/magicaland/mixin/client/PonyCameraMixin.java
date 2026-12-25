package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import top.elysianherd.magicaland.client.render.PonyCamera;

@Mixin(Camera.class)
public abstract class PonyCameraMixin {
    @ModifyArg(method = "setup", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"))
    private double magicaland$cameraHeight(double y) {
        var camera = (Camera) (Object) this;
        if (camera.isDetached() || camera != Minecraft.getInstance().gameRenderer.getMainCamera()) return y;
        return y + PonyCamera.heightOffset(camera.getEntity());
    }
}
