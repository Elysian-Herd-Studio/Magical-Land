package top.elysianherd.magicaland.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;
import org.joml.Quaternionf;
import top.elysianherd.magicaland.client.animation.BoatMotion;

public final class BoatTransform {
    private static final double FLOOR = -3 / 16.0;
    private static final double PIVOT = FLOOR - .59 / 16.0;

    private BoatTransform() {}

    // 在原版受击和气泡柱旋转之后，船体、桨和乘员共用这一段变换。
    public static void rock(PoseStack matrices, BoatMotion.Frame frame) {
        matrices.translate(0, PIVOT + frame.bob() / 16, 0);
        // GeckoLib 的局部 X 轴与建模坐标相反。
        matrices.mulPose(new Quaternionf().rotationZ((float) Math.toRadians(frame.roll()))
                .rotateX((float) Math.toRadians(-frame.pitch())));
        matrices.translate(0, -PIVOT, 0);
    }

    public static void apply(PoseStack matrices, AbstractClientPlayer player, float partial,
            BoatMotion.Frame frame, PonyRenderView view) {
        if (!(player.getVehicle() instanceof Boat boat)) return;
        // 竹筏卧姿低于视点，保留甲板上的实际位置，避免横卧时挤到邻座。
        if (view != PonyRenderView.NORMAL && !frame.raft()) {
            // 普通船的坐姿从视点定位，消去动作自带的座位偏移。
            double seatZ = switch (frame.seat()) {
                case 1 -> -.2;
                case 2 -> .6;
                default -> 0;
            };
            matrices.translate(0, player.getEyeHeight() - 1, 0);
            matrices.mulPose(Axis.YP.rotationDegrees(180 - frame.yaw()));
            matrices.scale(.8f, .8f, .8f);
            matrices.translate(0, -.01, view.bodyOffsetZ() - seatZ);
            return;
        }

        // 切回船心，座位的前后距离已经烘焙在 Root 里。
        double crouch = player.isCrouching() ? player.getScale() * .125 : 0;
        matrices.translate(
                Mth.lerp(partial, boat.xOld - player.xOld, boat.getX() - player.getX()),
                Mth.lerp(partial, boat.yOld - player.yOld, boat.getY() - player.getY()) + .375 + crouch,
                Mth.lerp(partial, boat.zOld - player.zOld, boat.getZ() - player.getZ()));
        matrices.mulPose(Axis.YP.rotationDegrees(180 - frame.yaw()));
        float remaining = boat.getHurtTime() - partial;
        if (remaining > 0) {
            float damage = Math.max(0, boat.getDamage() - partial);
            float wobble = Mth.sin(remaining) * remaining * damage / 10 * boat.getHurtDir();
            matrices.mulPose(Axis.XP.rotationDegrees(wobble));
        }
        float bubble = boat.getBubbleAngle(partial);
        if (!Mth.equal(bubble, 0f))
            matrices.mulPose(new Quaternionf().setAngleAxis(bubble * (float) (Math.PI / 180), 1f, 0f, 1f));

        rock(matrices, frame);
        double floor = boat.getVariant().isRaft() ? 2.1 / 16 : FLOOR;
        matrices.translate(0, floor - .01, 0);
    }
}
