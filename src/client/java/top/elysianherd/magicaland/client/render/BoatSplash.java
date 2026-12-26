package top.elysianherd.magicaland.client.render;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;
import top.elysianherd.magicaland.client.animation.BoatMotion;

public final class BoatSplash {
    private BoatSplash() {}

    public static void tick(Boat boat, BoatMotion.Frame frame) {
        if (frame == null || frame.seat() != 0 || frame.dipTime() < 0 || frame.idleWeight() < .8) return;
        var client = Minecraft.getInstance();
        var rider = boat.getFirstPassenger();
        if (client.level == null || client.player == null || rider == null || rider.isInvisible()
                || boat.distanceToSqr(client.player) > 32 * 32) return;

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

    private static void spray(Boat boat, BoatMotion.Frame frame, double x, double y, double z,
            int count, boolean surface) {
        var client = Minecraft.getInstance();
        var particles = client.options.particles().get();
        if (particles == ParticleStatus.MINIMAL) return;
        if (particles == ParticleStatus.DECREASED) count = (count + 1) / 2;
        var world = boat.level();
        float rotation = (float) Math.toRadians(-frame.yaw());
        var dip = frame.layers().stream().filter(layer -> layer.clip().equals("boat_dip")).findFirst().orElse(null);
        if (dip == null || dip.weight() < .8) return;
        int side = dip.mirror() ? -1 : 1;
        var point = boat.position().add(new Vec3(side * x / 16, 0, -z / 16).yRot(rotation));
        var pos = BlockPos.containing(point);
        var fluid = world.getFluidState(pos);
        if (!fluid.is(FluidTags.WATER)) return;
        double water = pos.getY() + fluid.getHeight(world, pos);
        double tip = boat.getY() + (3 + y) / 16;
        if (surface && Math.abs(water - tip) > .1) return;
        double start = surface ? water + .01 : Math.max(water + .01, tip);
        var random = ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            var particle = client.particleEngine.createParticle(ParticleTypes.SPLASH,
                    point.x + random.nextDouble(-.06, .06), start, point.z + random.nextDouble(-.06, .06), 0, 0, 0);
            if (particle == null) continue;
            double outward = surface ? random.nextDouble(-.04, .05) : random.nextDouble(.02, .08);
            var velocity = new Vec3(outward * side, random.nextDouble(.08, .14), random.nextDouble(-.05, .04)).yRot(rotation);
            particle.setParticleSpeed(velocity.x, velocity.y, velocity.z);
            particle.setLifetime(8);
            particle.scale(.8f);
        }
    }
}
