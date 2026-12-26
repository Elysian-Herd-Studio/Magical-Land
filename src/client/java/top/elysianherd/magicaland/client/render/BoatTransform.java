package top.elysianherd.magicaland.client.render;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;
import top.elysianherd.magicaland.client.animation.BoatMotion;

public final class BoatTransform {
    private static final double FLOOR = -3 / 16.0;
    private static final double PIVOT = FLOOR - .59 / 16.0;

    private BoatTransform() {}

    // 在原版受击和气泡柱旋转之后，船体、桨和乘员共用这一段变换。
    public static void rock(MatrixStack matrices, BoatMotion.Frame frame) {
        matrices.translate(0, PIVOT + frame.bob() / 16, 0);
        // GeckoLib 的局部 X 轴与建模坐标相反。
        matrices.multiply(new Quaternionf().rotationZ((float) Math.toRadians(frame.roll()))
                .rotateX((float) Math.toRadians(-frame.pitch())));
        matrices.translate(0, -PIVOT, 0);
    }

    public static void apply(MatrixStack matrices, AbstractClientPlayerEntity player, float partial,
            BoatMotion.Frame frame, PonyRenderView view) {
        if (!(player.getVehicle() instanceof BoatEntity boat)) return;
        // 竹筏卧姿低于视点，保留甲板上的实际位置，避免横卧时挤到邻座。
        if (view != PonyRenderView.NORMAL && !frame.raft()) {
            // 普通船的坐姿从视点定位，消去动作自带的座位偏移。
            double seatZ = switch (frame.seat()) {
                case 1 -> -.2;
                case 2 -> .6;
                default -> 0;
            };
            matrices.translate(0, player.getStandingEyeHeight() - 1, 0);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - frame.yaw()));
            matrices.scale(.8f, .8f, .8f);
            matrices.translate(0, -.01, view.bodyOffsetZ() - seatZ);
            return;
        }

        // 切回船心，座位的前后距离已经烘焙在 Root 里。
        double crouch = player.isInSneakingPose() ? .125 : 0;
        matrices.translate(
                MathHelper.lerp(partial, boat.lastRenderX - player.lastRenderX, boat.getX() - player.getX()),
                MathHelper.lerp(partial, boat.lastRenderY - player.lastRenderY, boat.getY() - player.getY()) + .375 + crouch,
                MathHelper.lerp(partial, boat.lastRenderZ - player.lastRenderZ, boat.getZ() - player.getZ()));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - frame.yaw()));
        float remaining = boat.getDamageWobbleTicks() - partial;
        if (remaining > 0) {
            float damage = Math.max(0, boat.getDamageWobbleStrength() - partial);
            float wobble = MathHelper.sin(remaining) * remaining * damage / 10 * boat.getDamageWobbleSide();
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(wobble));
        }
        float bubble = boat.interpolateBubbleWobble(partial);
        if (!MathHelper.approximatelyEquals(bubble, 0f))
            matrices.multiply(new Quaternionf().setAngleAxis(bubble * (float) (Math.PI / 180), 1f, 0f, 1f));

        rock(matrices, frame);
        double floor = boat.getVariant() == BoatEntity.Type.BAMBOO ? 2.0 / 16 : FLOOR;
        matrices.translate(0, floor - .01, 0);
    }
}
