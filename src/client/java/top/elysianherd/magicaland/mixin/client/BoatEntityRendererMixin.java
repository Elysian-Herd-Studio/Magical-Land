package top.elysianherd.magicaland.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.BoatEntityRenderer;
import net.minecraft.client.render.entity.model.CompositeEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.vehicle.BoatEntity;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.client.animation.ClientBoat;
import top.elysianherd.magicaland.client.render.BoatTransform;

@Mixin(BoatEntityRenderer.class)
public abstract class BoatEntityRendererMixin {
    @Unique
    private static final String MAGICALAND_RENDER = "render(Lnet/minecraft/entity/vehicle/BoatEntity;FF"
            + "Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

    @Inject(method = MAGICALAND_RENDER,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"))
    private void magicaland$rockBoat(BoatEntity boat, float yaw, float partial, MatrixStack matrices,
            VertexConsumerProvider buffers, int light, CallbackInfo ci, @Share("raft") LocalBooleanRef raft) {
        var frame = ClientBoat.frame(boat, partial);
        if (frame != null) {
            BoatTransform.rock(matrices, frame);
            raft.set(frame.raft());
        }
    }

    @WrapOperation(method = MAGICALAND_RENDER, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/model/CompositeEntityModel;render("
                    + "Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;IIFFFF)V"))
    private void magicaland$renderRaft(CompositeEntityModel<BoatEntity> model, MatrixStack matrices, VertexConsumer vertices,
            int light, int overlay, float red, float green, float blue, float alpha,
            Operation<Void> render, @Share("raft") LocalBooleanRef raft) {
        if (!raft.get() || !(model instanceof RaftModelAccessor paddles)) {
            render.call(model, matrices, vertices, light, overlay, red, green, blue, alpha);
            return;
        }
        ModelPart left = paddles.magicaland$leftPaddle();
        ModelPart right = paddles.magicaland$rightPaddle();
        var l = left.getTransform();
        var r = right.getTransform();
        try {
            magicaland$movePaddle(left, 1);
            magicaland$movePaddle(right, -1);
            render.call(model, matrices, vertices, light, overlay, red, green, blue, alpha);
        } finally {
            left.setPivot(l.pivotX, l.pivotY, l.pivotZ);
            right.setPivot(r.pivotX, r.pivotY, r.pivotZ);
            left.yaw = l.yaw;
            right.yaw = r.yaw;
        }
    }

    @Unique
    private static void magicaland$movePaddle(ModelPart paddle, int side) {
        // 保留原版划桨相位，收窄横摆，沿桨杆外移以避开屈蹄和尾巴。
        float rest = side > 0 ? 0 : (float) Math.PI;
        paddle.yaw = rest + (paddle.yaw - rest) * .56f;
        var offset = new Vector3f(0, 0, 4.55f).rotateX(paddle.pitch).rotateY(paddle.yaw).rotateZ(paddle.roll);
        paddle.setPivot(2.55f + offset.x, -3.12f + offset.y, side * 10 + offset.z);
    }
}
