package top.elysianherd.magicaland.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;

final class FlightInput {
    float heading, forward, left;
    private double lastSpeed;
    double speed;
    private boolean slowing;

    void idle(double current) {
        slowing = false;
        lastSpeed = current;
    }

    void update(AbstractClientPlayer player, boolean local, double dx, double dz, double current) {
        heading = local ? player.getYRot() : player.yHeadRot;
        forward = player.zza;
        left = player.xxa;
        if (!local) {
            // 远端只有位置和原有的飞行动作同步，松键后仍会滑行。
            if (current < lastSpeed * .94 && lastSpeed > .08) slowing = true;
            if (current >= lastSpeed * .98) slowing = false;
            forward = left = 0;
            if (current > .036 && !slowing) {
                double a = Math.toRadians(heading);
                forward = (float) ((dz * Math.cos(a) - dx * Math.sin(a)) / current);
                left = (float) ((dx * Math.cos(a) + dz * Math.sin(a)) / current);
                if (Math.abs(left) < .12) left = 0;
                if (Math.abs(forward) < .12) forward = 0;
            }
        }
        speed = Math.max(lastSpeed, current);
        lastSpeed = current;
    }

    static void translate(PoseStack stack, AbstractClientPlayer player, float partial, boolean firstPerson,
                          double dx, double flightY, double dz) {
        // 第一人称只保留高度变化，避免急刹和回弹时身体滑到镜头前。
        if (firstPerson) dx = dz = 0;
        double dy = ClientAirMotion.visualY(player, partial, flightY);
        if (dx == 0 && dy == 0 && dz == 0) return;
        var box = player.getBoundingBox().deflate(.001);
        if (dy != flightY) {
            // 蓄力期间按画面中的脚底位置限制位移。
            double back = 1 - partial;
            box = player.getBoundingBox().deflate(1e-5, 0, 1e-5).move((player.xo - player.getX()) * back,
                    (player.yo - player.getY()) * back, (player.zo - player.getZ()) * back);
        }
        var blocks = player.level().getBlockCollisions(player, box.expandTowards(dx, dy, dz));
        double y = Shapes.collide(Direction.Axis.Y, box, blocks, dy);
        double x = Shapes.collide(Direction.Axis.X, box, blocks, dx);
        double z = Shapes.collide(Direction.Axis.Z, box.move(x, 0, 0), blocks, dz);
        stack.translate(x, y, z);
    }
}
