package top.elysianherd.magicaland.client.render;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import top.elysianherd.magicaland.client.animation.BoatMotion;

public final class BoatSplash {
    private BoatSplash() {}

    public static void tick(BoatEntity boat, BoatMotion.Frame frame) {
        if (frame == null || frame.seat() != 0 || frame.dipTime() < 0 || frame.idleWeight() < .8) return;
        var client = MinecraftClient.getInstance();
        var rider = boat.getFirstPassenger();
        if (client.world == null || client.player == null || rider == null || rider.isInvisible()
                || boat.squaredDistanceTo(client.player) > 32 * 32) return;

        // boat_dip 左前蹄两次划水的入水、出水点，随后两次甩水。坐标已包含船身侧倾。
        int tick = (int) Math.round(frame.dipTime() * 20);
        switch (tick) {
            case 151 -> spray(boat, frame, 15.81, 2.90, -14.86, 3, true);
            case 164 -> spray(boat, frame, 16.73, 3.06, -13.63, 2, true);
            case 172 -> spray(boat, frame, 15.96, 2.41, -14.93, 3, true);
            case 185 -> spray(boat, frame, 16.97, 3.15, -13.20, 4, true);
            case 197 -> spray(boat, frame, 16.67, 4.04, -14.31, 3, false);
            case 198 -> spray(boat, frame, 16.48, 3.59, -13.33, 3, false);
            case 205 -> spray(boat, frame, 16.64, 4.02, -14.20, 4, false);
        }
    }

    private static void spray(BoatEntity boat, BoatMotion.Frame frame, double x, double y, double z,
            int count, boolean surface) {
        var client = MinecraftClient.getInstance();
        var particles = client.options.getParticles().getValue();
        if (particles == ParticlesMode.MINIMAL) return;
        if (particles == ParticlesMode.DECREASED) count = (count + 1) / 2;
        var world = boat.getWorld();
        float rotation = (float) Math.toRadians(-frame.yaw());
        var dip = frame.layers().stream().filter(layer -> layer.clip().equals("boat_dip")).findFirst().orElse(null);
        if (dip == null || dip.weight() < .8) return;
        int side = dip.mirror() ? -1 : 1;
        var point = boat.getPos().add(new Vec3d(side * x / 16, 0, -z / 16).rotateY(rotation));
        var pos = BlockPos.ofFloored(point);
        var fluid = world.getFluidState(pos);
        if (!fluid.isIn(FluidTags.WATER)) return;
        double water = pos.getY() + fluid.getHeight(world, pos);
        double tip = boat.getY() + (3 + y) / 16;
        if (surface && Math.abs(water - tip) > .1) return;
        double start = surface ? water + .01 : Math.max(water + .01, tip);
        var random = ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            var particle = client.particleManager.addParticle(ParticleTypes.SPLASH,
                    point.x + random.nextDouble(-.06, .06), start, point.z + random.nextDouble(-.06, .06), 0, 0, 0);
            if (particle == null) continue;
            double outward = surface ? random.nextDouble(-.04, .05) : random.nextDouble(.02, .08);
            var velocity = new Vec3d(outward * side, random.nextDouble(.08, .14), random.nextDouble(-.05, .04)).rotateY(rotation);
            particle.setVelocity(velocity.x, velocity.y, velocity.z);
            particle.setMaxAge(8);
            particle.scale(.8f);
        }
    }
}
