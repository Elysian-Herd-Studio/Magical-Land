package top.elysianherd.magicaland.client.render;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** 矿车旋转中心与长轴。yaw 使用玩家朝向约定，pitch 正值表示沿该方向上坡。 */
public record MinecartTransform(double x, double y, double z, float yaw, float pitch, float wobble) {
    public static MinecartTransform sample(AbstractMinecartEntity cart, float partial) {
        double x = MathHelper.lerp(partial, cart.lastRenderX, cart.getX());
        double y = MathHelper.lerp(partial, cart.lastRenderY, cart.getY());
        double z = MathHelper.lerp(partial, cart.lastRenderZ, cart.getZ());
        float heading = MathHelper.lerp(partial, cart.prevYaw, cart.getYaw());
        float pitch = MathHelper.lerp(partial, cart.prevPitch, cart.getPitch());

        // 与原版车体取相同的两个采样点，坡顶和弯道也以可见车沿为准。
        Vec3d center = cart.snapPositionToRail(x, y, z);
        if (center != null) {
            Vec3d a = cart.snapPositionToRailWithOffset(x, y, z, .3f);
            Vec3d b = cart.snapPositionToRailWithOffset(x, y, z, -.3f);
            if (a == null) a = center;
            if (b == null) b = center;
            x = center.x;
            y = (a.y + b.y) * .5;
            z = center.z;
            Vec3d axis = b.subtract(a);
            if (axis.lengthSquared() > 0) {
                heading = (float) Math.toDegrees(Math.atan2(axis.z, axis.x));
                pitch = (float) (73 * Math.atan(axis.normalize().y));
            }
        }

        float remaining = cart.getDamageWobbleTicks() - partial;
        float strength = Math.max(0, cart.getDamageWobbleStrength() - partial);
        float wobble = remaining > 0
                ? MathHelper.sin(remaining) * remaining * strength / 10 * cart.getDamageWobbleSide() : 0;
        long seed = cart.getId() * 493286711L;
        seed *= seed * 4392167121L + 98761L;
        return new MinecartTransform(x + jitter(seed, 16), y + .375 + jitter(seed, 20),
                z + jitter(seed, 24), heading - 90, pitch, wobble);
    }

    private static float jitter(long seed, int shift) {
        return ((seed >> shift & 7L) - 3.5f) * .0005f;
    }

    // 坡顶车体和视点的插值不同。第一人称以视点为基准，绕车沿放低坐姿。
    public void applyFirstPerson(MatrixStack matrices, AbstractClientPlayerEntity player, boolean reversed) {
        matrices.translate(0, player.getStandingEyeHeight() - .84, 0);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((reversed ? 0 : 180) - yaw));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((reversed ? -pitch : pitch) * .18f));
        matrices.translate(0, 5 / 16.0 - .01, -9 / 16.0);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(14));
        matrices.scale(.77f, .77f, .77f);
        matrices.translate(0, -.5, 9 / 16.0);
    }

    public void apply(MatrixStack matrices, AbstractClientPlayerEntity player, float partial, boolean reversed) {
        matrices.translate(x - MathHelper.lerp(partial, player.lastRenderX, player.getX()),
                y - MathHelper.lerp(partial, player.lastRenderY, player.getY()) + (player.isInSneakingPose() ? player.getScale() * .125 : 0),
                z - MathHelper.lerp(partial, player.lastRenderZ, player.getZ()));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90 - yaw));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-pitch));
        if (wobble != 0) matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(wobble));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(reversed ? -90 : 90));
        // 车内地板在旋转中心下三像素，GeckoLib 居中后另有 0.01 格偏移。
        matrices.translate(0, -3 / 16.0 - .01, 0);
    }
}
