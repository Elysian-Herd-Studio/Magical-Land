package top.elysianherd.magicaland.client.render;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;

public final class PonySeat {
    // sit 折起的后腿下沿高于模型原点约 0.01 格，GeckoLib 另抬高 0.01 格。
    private static final double PONY_SEAT_Y = .02;

    private PonySeat() {}

    public static boolean generic(Entity vehicle) {
        return usesSeatedPose(vehicle) && !(vehicle instanceof Boat) && !(vehicle instanceof AbstractMinecart);
    }

    static boolean usesSeatedPose(Entity vehicle) {
        return vehicle != null && !(vehicle instanceof Pig) && !(vehicle instanceof AbstractHorse)
                && (vehicle instanceof Boat || vehicle instanceof AbstractMinecart || vehicle.shouldRiderSit());
    }

    public static double modelOffset(Entity player, boolean worldPose) {
        var vehicle = player.getVehicle();
        if (vehicle instanceof Pig) return -.08;
        if (vehicle instanceof AbstractHorse) return -.06;
        if (vehicle instanceof Boat || vehicle instanceof AbstractMinecart) return .4;
        if (!worldPose || vehicle == null || !vehicle.shouldRiderSit()) return 0;
        return player.getVehicleAttachmentPoint(vehicle).y - PONY_SEAT_Y;
    }
}
