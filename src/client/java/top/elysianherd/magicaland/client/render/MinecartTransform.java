package top.elysianherd.magicaland.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.phys.Vec3;

/** 矿车旋转中心与长轴。yaw 使用玩家朝向约定，pitch 正值表示沿该方向上坡。 */
public record MinecartTransform(double x, double y, double z, float yaw, float pitch, float wobble) {
    public static MinecartTransform sample(AbstractMinecart cart, float partial) {
        double x = Mth.lerp(partial, cart.xOld, cart.getX());
        double y = Mth.lerp(partial, cart.yOld, cart.getY());
        double z = Mth.lerp(partial, cart.zOld, cart.getZ());
        float heading = Mth.lerp(partial, cart.yRotO, cart.getYRot());
        float pitch = Mth.lerp(partial, cart.xRotO, cart.getXRot());

        // 与原版车体取相同的两个采样点，坡顶和弯道也以可见车沿为准。
        Vec3 center = cart.getPos(x, y, z);
        if (center != null) {
            Vec3 a = cart.getPosOffs(x, y, z, .3f);
            Vec3 b = cart.getPosOffs(x, y, z, -.3f);
            if (a == null) a = center;
            if (b == null) b = center;
            x = center.x;
            y = (a.y + b.y) * .5;
            z = center.z;
            Vec3 axis = b.subtract(a);
            if (axis.lengthSqr() > 0) {
                heading = (float) Math.toDegrees(Math.atan2(axis.z, axis.x));
                pitch = (float) (73 * Math.atan(axis.normalize().y));
            }
        }

        float remaining = cart.getHurtTime() - partial;
        float strength = Math.max(0, cart.getDamage() - partial);
        float wobble = remaining > 0
                ? Mth.sin(remaining) * remaining * strength / 10 * cart.getHurtDir() : 0;
        long seed = cart.getId() * 493286711L;
        seed *= seed * 4392167121L + 98761L;
        return new MinecartTransform(x + jitter(seed, 16), y + .375 + jitter(seed, 20),
                z + jitter(seed, 24), heading - 90, pitch, wobble);
    }

    private static float jitter(long seed, int shift) {
        return ((seed >> shift & 7L) - 3.5f) * .0005f;
    }

    // 坡顶车体和视点的插值不同。第一人称以视点为基准，绕车沿放低坐姿。
    public void applyFirstPerson(PoseStack matrices, AbstractClientPlayer player, boolean reversed) {
        matrices.translate(0, player.getEyeHeight() - .84, 0);
        matrices.mulPose(Axis.YP.rotationDegrees((reversed ? 0 : 180) - yaw));
        matrices.mulPose(Axis.XP.rotationDegrees((reversed ? -pitch : pitch) * .18f));
        matrices.translate(0, 5 / 16.0 - .01, -9 / 16.0);
        matrices.mulPose(Axis.XP.rotationDegrees(14));
        matrices.scale(.77f, .77f, .77f);
        matrices.translate(0, -.5, 9 / 16.0);
    }

    public void apply(PoseStack matrices, AbstractClientPlayer player, float partial, boolean reversed) {
        matrices.translate(x - Mth.lerp(partial, player.xOld, player.getX()),
                y - Mth.lerp(partial, player.yOld, player.getY()) + (player.isCrouching() ? player.getScale() * .125 : 0),
                z - Mth.lerp(partial, player.zOld, player.getZ()));
        matrices.mulPose(Axis.YP.rotationDegrees(90 - yaw));
        matrices.mulPose(Axis.ZP.rotationDegrees(-pitch));
        if (wobble != 0) matrices.mulPose(Axis.XP.rotationDegrees(wobble));
        matrices.mulPose(Axis.YP.rotationDegrees(reversed ? -90 : 90));
        // 车内地板在旋转中心下三像素，GeckoLib 居中后另有 0.01 格偏移。
        matrices.translate(0, -3 / 16.0 - .01, 0);
    }
}
