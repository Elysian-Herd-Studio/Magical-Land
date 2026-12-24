package top.elysianherd.magicaland.client.animation;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.emote.EmoteMotion;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.PonyHeldItems;
import top.elysianherd.magicaland.idle.IdleConditions;
import top.elysianherd.magicaland.idle.IdleSchedule;
import top.elysianherd.magicaland.idle.IdleSchedule.Action;
import top.elysianherd.magicaland.idle.ServerIdle;

/** 同一时钟驱动世界模型和第一人称蹄声。手动表演始终优先。 */
public final class ClientIdle {
    private static final Map<UUID, Playback> playing = new HashMap<>();
    private static IdleSchedule fallback;
    private static AbstractClientPlayer local;
    private static int awakeTicks;

    private static final class Playback {
        final AbstractClientPlayer player;
        final Action action;
        final int start;
        int end;

        Playback(AbstractClientPlayer player, Action action, int elapsed) {
            this.player = player;
            this.action = action;
            start = player.tickCount - elapsed;
            end = start + action.duration();
        }

        void stop() { end = Math.min(end, player.tickCount); }
    }

    private ClientIdle() {}

    public static void register() {
        ClientEvents.onTick(ClientIdle::tick);
        ClientEvents.onJoin(client -> clear());
        ClientEvents.onDisconnect(client -> clear());
    }

    private static void clear() {
        playing.clear();
        local = null;
        fallback = null;
        awakeTicks = 0;
    }

    public static void remove(UUID owner) { playing.remove(owner); }

    public static void receive(Minecraft client, ServerIdle.Snapshot message) {
        if (client.level == null || client.player == null
                || !message.dimension().equals(client.level.dimension().location())) return;
        UUID id = message.owner();
        if (!(client.level.getPlayerByUUID(id) instanceof AbstractClientPlayer player)) return;
        if (player == client.player ? !ClientNetworkHandler.supportsIdleSync()
                : !ClientNetworkHandler.remoteModels.containsKey(id)) return;
        if (message.clip().isEmpty()) {
            Playback previous = playing.get(id);
            if (previous != null) previous.stop();
            return;
        }
        Action action = Action.fromClip(message.clip());
        if (action == null || message.elapsed() < 0 || message.elapsed() >= action.duration()
                || !Config.getInstance().replacePlayerModel) return;
        if (player == client.player) {
            if (!standing(client, player)) return;
            fallback = null;
        }
        if (action == Action.SCRATCH && PonyHeldItems.needsHoofSupport(player)) return;
        playing.put(id, new Playback(player, action, message.elapsed()));
    }

    private static boolean standing(Minecraft client, AbstractClientPlayer player) {
        if (ClientWeather.busy(player) || ClientBrake.clip(player) != null || !EmoteClient.action(player).isEmpty() || !"auto".equals(EmoteClient.expression(player))
                || PonyFlightVisuals.flying(player) || ClientAetherFlight.active(player) || ClientReactions.active(player)
                || ClientSleep.waking(player)
                || player.distanceToSqr(player.xo, player.yo, player.zo) > 1.0e-6) return false;
        if (player != client.player) {
            // 新进入追踪范围的实体可能尚未收到落地标记，站立由服务端判定。
            String main = ClientNetworkHandler.getRemoteAnimation(player.getUUID(), "controller");
            return (main == null || "idle".equals(main)) && player.isAlive() && !player.isSpectator()
                    && !player.isPassenger() && !player.isSleeping() && !player.isShiftKeyDown()
                    && !player.swinging && !player.isUsingItem() && player.hurtTime == 0;
        }
        var keys = client.options;
        return IdleConditions.standing(player) && player.getDeltaMovement().horizontalDistanceSqr() <= .0025
                && !ModelManager.isEditing() && ModelManager.getAppliedModel() != null
                && player.zza == 0 && player.xxa == 0 && !keys.keyJump.isDown() && !keys.keyShift.isDown()
                && !keys.keyAttack.isDown() && !keys.keyUse.isDown();
    }

    private static void tick(Minecraft client) {
        if (client.isPaused()) return;
        if (client.level == null || client.player == null) {
            clear();
            return;
        }
        var self = client.player;
        if (self != local) {
            local = self;
            fallback = null;
            awakeTicks = 0;
        }
        if (self.isSleeping() || !self.isAlive()) awakeTicks = 0;
        else if (awakeTicks < 72000) awakeTicks++;

        boolean enabled = Config.getInstance().replacePlayerModel;
        if (ClientNetworkHandler.supportsIdleSync()) {
            if (fallback != null) playing.remove(self.getUUID());
            fallback = null;
        } else {
            if (fallback == null) {
                playing.remove(self.getUUID());
                fallback = new IdleSchedule();
            }
            Action action = fallback.tick(enabled && standing(client, self), IdleConditions.night(client.level), awakeTicks);
            if (action != null && fallback.elapsed() == 0)
                playing.put(self.getUUID(), new Playback(self, action, 0));
        }

        playing.values().removeIf(state -> {
            var player = state.player;
            if (!enabled || player.level() != client.level || player.isRemoved()
                    || client.level.getPlayerByUUID(player.getUUID()) != player) return true;
            if (player.tickCount < state.end && (!standing(client, player)
                    || state.action == Action.SCRATCH && PonyHeldItems.needsHoofSupport(player))) state.stop();
            return player.tickCount >= state.end + 6;
        });
    }

    public static Action action(AbstractClientPlayer player) {
        Playback state = player == null ? null : playing.get(player.getUUID());
        return state != null && state.player == player && player.tickCount < state.end ? state.action : null;
    }

    public static double elapsed(AbstractClientPlayer player, float partial) {
        Playback state = playing.get(player.getUUID());
        return state == null || state.player != player ? 0
                : player.tickCount - state.start + (double) Math.clamp(partial, 0, 1);
    }

    public static float viewWeight(AbstractClientPlayer player, float partial) {
        Playback state = playing.get(player.getUUID());
        if (state == null || state.player != player) return 1;
        double elapsed = player.tickCount - state.start + (double) partial;
        int duration = state.end - state.start;
        float held = EmoteMotion.smooth(Math.min(duration, elapsed) / IdleSchedule.TRANSITION_TICKS);
        return 1 - held * (1 - EmoteMotion.smooth((elapsed - duration) / 6));
    }
}
