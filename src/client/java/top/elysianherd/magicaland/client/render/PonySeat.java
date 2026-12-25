package top.elysianherd.magicaland.client.render;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;

public final class PonySeat {
    private static final double VANILLA_SEAT_Y = .60;
    // sit 折起的后腿下沿高于模型原点约 0.01 格，GeckoLib 另抬高 0.01 格。
    private static final double PONY_SEAT_Y = .02;

    private PonySeat() {}

    public static boolean generic(Entity vehicle) {
        return usesSeatedPose(vehicle) && !(vehicle instanceof BoatEntity) && !(vehicle instanceof AbstractMinecartEntity);
    }

    static boolean usesSeatedPose(Entity vehicle) {
        return vehicle != null && !(vehicle instanceof PigEntity) && !(vehicle instanceof AbstractHorseEntity);
    }

    public static double modelOffset(Entity player, boolean worldPose) {
        var vehicle = player.getVehicle();
        if (vehicle instanceof PigEntity) return -.08;
        if (vehicle instanceof AbstractHorseEntity) return -.06;
        if (vehicle instanceof BoatEntity || vehicle instanceof AbstractMinecartEntity) return .4;
        if (!worldPose || vehicle == null) return 0;
        return VANILLA_SEAT_Y - PONY_SEAT_Y;
    }
}
