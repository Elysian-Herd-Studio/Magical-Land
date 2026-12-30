package top.elysianherd.magicaland.client.animation;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.api.AppearanceAnatomy;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteClient;

/** 同一道雷的余闪共用一次动作。动画时间从闪光帧开始。 */
public final class ClientStorm {
    private static final double STARTLE_RANGE = 12;
    private static final Map<AbstractClientPlayer, Reaction> ACTIVE = new IdentityHashMap<>();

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

        boolean finished(AbstractClientPlayer player) {
            if (seconds(player.tickCount) >= end() || !eligible(player)) return true;
            if (release >= 0) return player.tickCount >= release + 3;
            if (seconds(player.tickCount) >= landing() && (player.isUsingItem() || player.swinging
                    || player.isShiftKeyDown() || !player.onGround()
                    || player.distanceToSqr(player.xo, player.getY(), player.zo) > .0025))
                release = player.tickCount;
            return false;
        }
    }

    private ClientStorm() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent event) -> {
            if (event.getLevel() instanceof ClientLevel level) loaded(event.getEntity(), level);
        });
        NeoForge.EVENT_BUS.addListener((EntityLeaveLevelEvent event) -> {
            if (event.getLevel() instanceof ClientLevel) ACTIVE.remove(event.getEntity());
        });
        ClientEvents.onDisconnect(client -> ACTIVE.clear());
        ClientEvents.onTick(client -> {
            if (client.isPaused()) return;
            ACTIVE.entrySet().removeIf(entry -> entry.getKey().level() != client.level
                    || entry.getValue().finished(entry.getKey()));
        });
    }

    private static boolean eligible(AbstractClientPlayer player) {
        return Config.getInstance().replacePlayerModel && PonyFlightVisuals.eligible(player)
                && !PonyFlightVisuals.flying(player) && !player.isSwimming() && !player.onClimbable()
                && !player.isInLava() && !ClientSleep.waking(player) && !ClientAetherFlight.active(player)
                && EmoteClient.action(player).isEmpty() && AppearanceAnatomy.forPlayer(player) != null;
    }

    private static void loaded(Entity entity, ClientLevel world) {
        if (!(entity instanceof LightningBolt) || world != Minecraft.getInstance().level) return;
        double x = entity.getX(), y = entity.getY(), z = entity.getZ();
        var impact = new AABB(x - 3, y - 3, z - 3, x + 3, y + 9, z + 3);
        for (var player : world.players()) {
            if (player.distanceToSqr(entity) > STARTLE_RANGE * STARTLE_RANGE) continue;
            if (impact.intersects(player.getBoundingBox())) strike(player);
            else if (player.onGround() && eligible(player) && !player.isUsingItem() && !player.isShiftKeyDown())
                ACTIVE.putIfAbsent(player, new Reaction(false, player.tickCount));
        }
    }

    static void strike(AbstractClientPlayer player) {
        if (!eligible(player)) return;
        var current = ACTIVE.get(player);
        if (current == null || !current.strike) ACTIVE.put(player, new Reaction(true, player.tickCount));
    }

    public static boolean active(AbstractClientPlayer player) { return ACTIVE.containsKey(player); }

    static void interrupt(AbstractClientPlayer player) { ACTIVE.remove(player); }

    public static Frame frame(AbstractClientPlayer player, float partialTick) {
        var motion = ACTIVE.get(player);
        if (motion == null || !player.isAlive() || player.isRemoved() || player.isPassenger() || player.isSleeping()) return null;
        double t = motion.seconds(player.tickCount + (double) partialTick);
        if (t >= motion.end()) return null;
        float weight = PonyDirectionalGait.smooth((float) ((motion.end() - t) / .22));
        if (motion.release >= 0)
            weight *= 1 - PonyDirectionalGait.smooth((player.tickCount - motion.release + partialTick) / 3);
        return new Frame(motion.strike, t, weight);
    }
}
