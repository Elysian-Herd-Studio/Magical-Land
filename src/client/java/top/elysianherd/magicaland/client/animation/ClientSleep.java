package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.PonyHeldItems;

public final class ClientSleep {
    private static final Map<AbstractClientPlayer, SleepMotion> STATES = new WeakHashMap<>();

    private ClientSleep() {}

    public static void register() {
        ClientEvents.onTick(ClientSleep::tick);
        ClientEvents.onDisconnect(client -> STATES.clear());
    }

    private static void tick(Minecraft client) {
        if (client.level == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            STATES.clear();
            return;
        }
        if (client.isPaused()) return;
        STATES.keySet().removeIf(p -> p.isRemoved() || p.level() != client.level);
        for (var player : client.level.players()) {
            var motion = STATES.get(player);
            if (motion == null && !player.isSleeping()) continue;
            boolean local = player == client.player;
            if (!player.isAlive() || player.isSpectator()
                    || !local && !ClientNetworkHandler.remoteModels.containsKey(player.getUUID())) {
                STATES.remove(player);
                continue;
            }
            int tick = player.tickCount;
            if (player.isSleeping()) {
                if (motion == null || motion.waking()) {
                    int elapsed = Math.max(0, player.getSleepTimer() - 1);
                    long night = client.level.getDayTime() / 24000;
                    motion = new SleepMotion(tick - elapsed, PonyIdleSchedule.mix(player.getUUID().getLeastSignificantBits() ^ night));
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

    private static boolean canWake(AbstractClientPlayer p, boolean local, int awake) {
        if (!PonyFlightVisuals.eligible(p) || PonyFlightVisuals.flying(p) || p.getAbilities().flying
                || p.isInLava() || p.onClimbable() || ClientAetherFlight.active(p)
                || p.isShiftKeyDown() || p.isCrouching() || p.isSwimming() || p.isUsingItem() || p.swinging
                || p.hurtTime > 0 || ClientReactions.active(p) || ClientBrake.clip(p) != null
                || !EmoteClient.action(p).isEmpty()) return false;
        // 下床传送后，站地标记可能迟于碰撞面更新。
        if (p.onGround()) return true;
        if (awake >= 3) return false;
        if (!local) return true;
        return p.getDeltaMovement().y <= .01 && ClientAirMotion.clearance(p, .2) <= .025;
    }

    private static boolean walking(AbstractClientPlayer p, boolean local, int awake) {
        if (local) return p.zza != 0 || p.xxa != 0;
        String gait = ClientNetworkHandler.getRemoteAnimation(p.getUUID(), "controller");
        // 远端离床时的位置插值不算第一步。
        if (gait != null && !gait.isEmpty() && !"sleep".equals(gait)) return PonyGroundGait.referenceSpeed(gait) > 0;
        return awake >= 3 && Math.hypot(p.getX() - p.xo, p.getZ() - p.zo) > .015;
    }

    public static SleepMotion.Frame sleep(AbstractClientPlayer player, float partial) {
        var motion = STATES.get(player);
        if (motion == null || motion.waking()) return new SleepMotion.Frame("sleep_enter", 0, -1);
        return motion.sleepingFrame(player.tickCount, partial);
    }

    public static boolean waking(AbstractClientPlayer player) {
        var motion = STATES.get(player);
        return motion != null && motion.waking() && !player.isSleeping();
    }

    static SleepMotion.Frame wake(AbstractClientPlayer player, float partial) {
        return waking(player) ? STATES.get(player).wakeFrame(player.tickCount, partial) : null;
    }

    public static float viewWeight(AbstractClientPlayer player, float partial) {
        if (player.isSleeping()) return 0;
        var frame = wake(player, partial);
        return frame == null ? 1 : frame.viewWeight();
    }

    public static SleepMotion.Frame face(AbstractClientPlayer player, float partial) {
        if (player.isSleeping()) return sleep(player, partial);
        var frame = wake(player, partial);
        return frame != null && "auto".equals(EmoteClient.expression(player)) ? frame : null;
    }
}
