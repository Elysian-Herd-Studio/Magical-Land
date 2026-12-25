package top.elysianherd.magicaland.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import top.elysianherd.magicaland.client.render.PonyCamera;

@Mixin(Entity.class)
public abstract class PonyCameraPosMixin {
    // 准星选取方块和实体时直接读取相机坐标。
    @ModifyReturnValue(method = "getCameraPosVec", at = @At("RETURN"))
    private Vec3d magicaland$cameraPos(Vec3d pos) {
        double offset = PonyCamera.heightOffset((Entity) (Object) this);
        return offset == 0 ? pos : pos.add(0, offset, 0);
    }
}
