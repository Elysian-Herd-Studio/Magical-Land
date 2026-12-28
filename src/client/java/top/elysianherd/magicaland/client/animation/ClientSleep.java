package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.PonyHeldItems;

public final class ClientSleep {
    private static final Map<AbstractClientPlayerEntity, SleepMotion> STATES = new WeakHashMap<>();

    private ClientSleep() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientSleep::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> STATES.clear());
    }

    private static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            STATES.clear();
            return;
        }
        if (client.isPaused()) return;
        STATES.keySet().removeIf(p -> p.isRemoved() || p.getWorld() != client.world);
        for (var player : client.world.getPlayers()) {
            var motion = STATES.get(player);
            if (motion == null && !player.isSleeping()) continue;
            boolean local = player == client.player;
            if (!player.isAlive() || player.isSpectator()
                    || !local && !ClientNetworkHandler.remoteModels.containsKey(player.getUuid())) {
                STATES.remove(player);
                continue;
            }
            int tick = player.age;
            if (player.isSleeping()) {
                if (motion == null || motion.waking()) {
                    int elapsed = Math.max(0, player.getSleepTimer() - 1);
                    long night = client.world.getTimeOfDay() / 24000;
                    motion = new SleepMotion(tick - elapsed, PonyIdleSchedule.mix(player.getUuid().getLeastSignificantBits() ^ night));
                    STATES.put(player, motion);
                }
                motion.sleep(tick);
            } else {
                int awake = motion.awakeTicks(tick);
                if (!canWake(player, local, awake)
                        || !motion.advanceWake(tick, walking(player, local, awake) || PonyHeldItems.needsHoofSupport(player)))
                    STATES.remove(player);
            }
        }
    }

    private static boolean canWake(AbstractClientPlayerEntity p, boolean local, int awake) {
        if (!PonyFlightVisuals.eligible(p) || PonyFlightVisuals.flying(p) || p.getAbilities().flying
                || p.isInLava() || p.isClimbing() || ClientAetherFlight.active(p)
                || p.isSneaking() || p.isInSneakingPose() || p.isSwimming() || p.isUsingItem() || p.handSwinging
                || p.hurtTime > 0 || ClientReactions.active(p) || ClientBrake.clip(p) != null
                || !EmoteClient.action(p).isEmpty()) return false;
        // 下床传送后，站地标记可能迟于碰撞面更新。
        if (p.isOnGround()) return true;
        if (awake >= 3) return false;
        if (!local) return true;
        return p.getVelocity().y <= .01 && ClientAirMotion.clearance(p, .2) <= .025;
    }

    private static boolean walking(AbstractClientPlayerEntity p, boolean local, int awake) {
        if (local) return p.forwardSpeed != 0 || p.sidewaysSpeed != 0;
        String gait = ClientNetworkHandler.getRemoteAnimation(p.getUuid(), "controller");
        // 远端离床时的位置插值不算第一步。
        if (gait != null && !gait.isEmpty() && !"sleep".equals(gait)) return PonyGroundGait.referenceSpeed(gait) > 0;
        return awake >= 3 && Math.hypot(p.getX() - p.prevX, p.getZ() - p.prevZ) > .015;
    }

    public static SleepMotion.Frame sleep(AbstractClientPlayerEntity player, float partial) {
        var motion = STATES.get(player);
        if (motion == null || motion.waking()) return new SleepMotion.Frame("sleep_enter", 0, -1);
        return motion.sleepingFrame(player.age, partial);
    }

    public static boolean waking(AbstractClientPlayerEntity player) {
        var motion = STATES.get(player);
        return motion != null && motion.waking() && !player.isSleeping();
    }

    static SleepMotion.Frame wake(AbstractClientPlayerEntity player, float partial) {
        return waking(player) ? STATES.get(player).wakeFrame(player.age, partial) : null;
    }

    public static float viewWeight(AbstractClientPlayerEntity player, float partial) {
        if (player.isSleeping()) return 0;
        var frame = wake(player, partial);
        return frame == null ? 1 : frame.viewWeight();
    }

    public static SleepMotion.Frame face(AbstractClientPlayerEntity player, float partial) {
        if (player.isSleeping()) return sleep(player, partial);
        var frame = wake(player, partial);
        return frame != null && "auto".equals(EmoteClient.expression(player)) ? frame : null;
    }
}
