package top.elysianherd.magicaland.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.world.entity.vehicle.Boat;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.client.animation.ClientBoat;
import top.elysianherd.magicaland.client.render.BoatTransform;

@Mixin(BoatRenderer.class)
public abstract class BoatEntityRendererMixin {
    @Unique
    private static final String MAGICALAND_RENDER = "render(Lnet/minecraft/world/entity/vehicle/Boat;FF"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    @Inject(method = MAGICALAND_RENDER,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
    private void magicaland$rockBoat(Boat boat, float yaw, float partial, PoseStack matrices,
            MultiBufferSource buffers, int light, CallbackInfo ci, @Share("raft") LocalBooleanRef raft) {
        var frame = ClientBoat.frame(boat, partial);
        if (frame != null) {
            BoatTransform.rock(matrices, frame);
            raft.set(frame.raft());
        }
    }

    @WrapOperation(method = MAGICALAND_RENDER, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/ListModel;renderToBuffer("
                    + "Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"))
    private void magicaland$renderRaft(ListModel<Boat> model, PoseStack matrices, VertexConsumer vertices,
            int light, int overlay, Operation<Void> render, @Share("raft") LocalBooleanRef raft) {
        if (!raft.get() || !(model instanceof RaftModelAccessor paddles)) {
            render.call(model, matrices, vertices, light, overlay);
            return;
        }
        ModelPart left = paddles.magicaland$leftPaddle();
        ModelPart right = paddles.magicaland$rightPaddle();
        var l = left.storePose();
        var r = right.storePose();
        try {
            magicaland$movePaddle(left, 1);
            magicaland$movePaddle(right, -1);
            render.call(model, matrices, vertices, light, overlay);
        } finally {
            left.setPos(l.x, l.y, l.z);
            right.setPos(r.x, r.y, r.z);
            left.yRot = l.yRot;
            right.yRot = r.yRot;
        }
    }

    @Unique
    private static void magicaland$movePaddle(ModelPart paddle, int side) {
        // 保留原版划桨相位，收窄横摆，沿桨杆外移以避开屈蹄和尾巴。
        float rest = side > 0 ? 0 : (float) Math.PI;
        paddle.yRot = rest + (paddle.yRot - rest) * .56f;
        var offset = new Vector3f(0, 0, 4.55f).rotateX(paddle.xRot).rotateY(paddle.yRot).rotateZ(paddle.zRot);
        paddle.setPos(2.55f + offset.x, -3.22f + offset.y, side * 10 + offset.z);
    }
}
