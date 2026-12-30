package top.elysianherd.magicaland.client.animation;

import java.util.IdentityHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.util.math.Box;
import top.elysianherd.magicaland.client.api.AppearanceAnatomy;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteClient;

/** 同一道雷的余闪共用一次动作。动画时间从闪光帧开始。 */
public final class ClientStorm {
    private static final double STARTLE_RANGE = 12;
    private static final Map<AbstractClientPlayerEntity, Reaction> ACTIVE = new IdentityHashMap<>();

    public record Frame(boolean strike, double seconds, float weight) {
        public boolean electrified() { return strike && seconds >= .425 && seconds < 1.17; }
        public boolean xray() { return strike && (seconds >= .525 && seconds < .775 || seconds >= .85 && seconds < 1.15); }
    }

    private static final class Reaction {
        final boolean strike;
        final int start;
        int release = -1;

        Reaction(boolean strike, int start) {
            this.strike = strike;
            this.start = start;
        }

        double seconds(double tick) { return (strike ? .425 : .3) + (tick - start) / 20; }
        double end() { return strike ? 5.025 : 3.95; }
        double landing() { return strike ? 1.4 : .725; }

        boolean finished(AbstractClientPlayerEntity player) {
            if (seconds(player.age) >= end() || !eligible(player)) return true;
            if (release >= 0) return player.age >= release + 3;
            if (seconds(player.age) >= landing() && (player.isUsingItem() || player.handSwinging
                    || player.isSneaking() || !player.isOnGround()
                    || player.squaredDistanceTo(player.prevX, player.getY(), player.prevZ) > .0025))
                release = player.age;
            return false;
        }
    }

    private ClientStorm() {}

    public static void register() {
        ClientEntityEvents.ENTITY_LOAD.register(ClientStorm::loaded);
        ClientEntityEvents.ENTITY_UNLOAD.register((entity, world) -> ACTIVE.remove(entity));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ACTIVE.clear());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.isPaused()) return;
            ACTIVE.entrySet().removeIf(entry -> entry.getKey().getWorld() != client.world
                    || entry.getValue().finished(entry.getKey()));
        });
    }

    private static boolean eligible(AbstractClientPlayerEntity player) {
        return Config.getInstance().replacePlayerModel && PonyFlightVisuals.eligible(player)
                && !PonyFlightVisuals.flying(player) && !player.isSwimming() && !player.isClimbing()
                && !player.isInLava() && !ClientSleep.waking(player) && !ClientAetherFlight.active(player)
                && EmoteClient.action(player).isEmpty() && AppearanceAnatomy.forPlayer(player) != null;
    }

    private static void loaded(Entity entity, ClientWorld world) {
        if (!(entity instanceof LightningEntity) || world != MinecraftClient.getInstance().world) return;
        double x = entity.getX(), y = entity.getY(), z = entity.getZ();
        var impact = new Box(x - 3, y - 3, z - 3, x + 3, y + 9, z + 3);
        for (var player : world.getPlayers()) {
            if (player.squaredDistanceTo(entity) > STARTLE_RANGE * STARTLE_RANGE) continue;
            if (impact.intersects(player.getBoundingBox())) strike(player);
            else if (player.isOnGround() && eligible(player) && !player.isUsingItem() && !player.isSneaking())
                ACTIVE.putIfAbsent(player, new Reaction(false, player.age));
        }
    }

    static void strike(AbstractClientPlayerEntity player) {
        if (!eligible(player)) return;
        var current = ACTIVE.get(player);
        if (current == null || !current.strike) ACTIVE.put(player, new Reaction(true, player.age));
    }

    public static boolean active(AbstractClientPlayerEntity player) { return ACTIVE.containsKey(player); }

    static void interrupt(AbstractClientPlayerEntity player) { ACTIVE.remove(player); }

    public static Frame frame(AbstractClientPlayerEntity player, float partialTick) {
        var motion = ACTIVE.get(player);
        if (motion == null || !player.isAlive() || player.isRemoved() || player.hasVehicle() || player.isSleeping()) return null;
        double t = motion.seconds(player.age + (double) partialTick);
        if (t >= motion.end()) return null;
        float weight = PonyDirectionalGait.smooth((float) ((motion.end() - t) / .22));
        if (motion.release >= 0)
            weight *= 1 - PonyDirectionalGait.smooth((player.age - motion.release + partialTick) / 3);
        return new Frame(motion.strike, t, weight);
    }
}
