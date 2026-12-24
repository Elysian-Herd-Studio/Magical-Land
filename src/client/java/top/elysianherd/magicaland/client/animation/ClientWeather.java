package top.elysianherd.magicaland.client.animation;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.PonyHeldItems;
import top.elysianherd.magicaland.idle.IdleConditions;
import top.elysianherd.magicaland.idle.WeatherSchedule;
import top.elysianherd.magicaland.idle.WeatherSchedule.Action;
import top.elysianherd.magicaland.idle.WeatherSnapshot;
import static top.elysianherd.magicaland.client.emote.EmoteMotion.smooth;

public final class ClientWeather {
    public record Face(String mode, boolean mirror, float gaze) {}
    private static final Map<UUID, Playback> playing = new HashMap<>();
    private record Pending(WeatherSnapshot snapshot, long received) {}
    private static final Map<UUID, Pending> pending = new HashMap<>();
    private static WeatherSchedule fallback;
    private static AbstractClientPlayer local;

    private static final class Playback {
        final AbstractClientPlayer player;
        final Action action;
        final int start, source, angle, strength;
        int previous, end;
        boolean release;

        Playback(AbstractClientPlayer player, Action action, WeatherSnapshot message, int elapsed) {
            this.player = player;
            this.action = action;
            start = player.tickCount - elapsed;
            previous = elapsed - 1;
            end = start + action.duration(message.angle());
            source = message.source();
            angle = message.angle();
            strength = message.strength();
        }

        boolean active() { return player.tickCount < end; }
        void stop(boolean moving) {
            if (!active()) return;
            end = player.tickCount;
            release = moving && action == Action.SHAKE && end > start;
        }
    }

    private ClientWeather() {}

    public static void register() {
        ClientEvents.onTick(ClientWeather::tick);
        ClientEvents.onJoin(client -> clear());
        ClientEvents.onDisconnect(client -> clear());
    }

    private static void clear() {
        playing.clear();
        pending.clear();
        fallback = null;
        local = null;
    }

    public static void remove(UUID owner) {
        playing.remove(owner);
        pending.remove(owner);
    }

    private static boolean walking(AbstractClientPlayer p) {
        String main = p == Minecraft.getInstance().player ? PonyDirectionalGait.select(p)
                : ClientNetworkHandler.getRemoteAnimation(p.getUUID(), "controller");
        return WeatherSchedule.walking(main);
    }

    private static boolean available(Minecraft client, AbstractClientPlayer p) {
        if (!p.isAlive() || p.isRemoved() || p.isSpectator() || p.isPassenger() || p.isSleeping()
                || p.isInWater() || p.isInLava() || p.isSwimming() || p.onClimbable()
                || p.isShiftKeyDown() || p.isCrouching() || p.isSprinting() || p.isFallFlying()
                || p.isAutoSpinAttack() || p.isUsingItem() || p.swinging || p.hurtTime > 0 || ClientReactions.active(p) || ClientSleep.waking(p)
                || ClientBrake.clip(p) != null || PonyFlightVisuals.flying(p) || ClientAetherFlight.active(p)
                || !EmoteClient.action(p).isEmpty() || !"auto".equals(EmoteClient.expression(p))) return false;
        if (p != client.player) {
            String action = ClientNetworkHandler.getRemoteAnimation(p.getUUID(), "controller");
            return action == null || "idle".equals(action) || walking(p);
        }
        var keys = client.options;
        return p.onGround() && !p.getAbilities().flying && !ModelManager.isEditing()
                && ModelManager.getAppliedModel() != null && !keys.keyJump.isDown() && !keys.keyUse.isDown()
                && !keys.keyAttack.isDown() && !keys.keyShift.isDown() && (p.zza == 0 && p.xxa == 0 || walking(p));
    }

    private static boolean still(Minecraft client, AbstractClientPlayer p) {
        if (p == client.player && (p.zza != 0 || p.xxa != 0)) return false;
        return !walking(p) && p.distanceToSqr(p.xo, p.yo, p.zo) <= 1.e-6;
    }

    public static void receive(Minecraft client, WeatherSnapshot message) {
        if (client.level == null || client.player == null || !Config.getInstance().replacePlayerModel
                || !message.dimension().equals(client.level.dimension().location())) return;
        UUID id = message.owner();
        pending.remove(id);
        if (id.equals(client.player.getUUID())) {
            if (!ClientNetworkHandler.supportsWeatherSync()) return;
            fallback = null;
            accept(client.player, message, 0);
        } else if (client.level.getPlayerByUUID(id) instanceof AbstractClientPlayer player
                && ClientNetworkHandler.remoteModels.containsKey(id)) {
            accept(player, message, 0);
        } else if (!message.action().isEmpty() && pending.size() < 128) {
            // 开始追踪时模型和玩家可能晚到几刻，补齐这段时间后再播放。
            pending.put(id, new Pending(message, client.level.getGameTime()));
        }
    }

    private static void accept(AbstractClientPlayer player, WeatherSnapshot message, int delay) {
        var previous = playing.get(player.getUUID());
        if (message.action().isEmpty()) {
            if (previous != null) previous.stop(walking(player));
            return;
        }
        Action action;
        try {
            action = Action.valueOf(message.action());
        } catch (IllegalArgumentException ignored) {
            return;
        }
        int elapsed = message.elapsed() + delay;
        if (elapsed < 0 || elapsed >= action.duration(message.angle()) || Math.abs(message.angle()) > 180
                || message.strength() < 0 || message.strength() > 100) return;
        if (previous != null && previous.player == player && previous.action == action && previous.active()
                && previous.source == message.source()) return;
        playing.put(player.getUUID(), new Playback(player, action, message, elapsed));
    }

    private static void tick(Minecraft client) {
        if (client.isPaused()) return;
        if (client.level == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            clear();
            return;
        }
        var self = client.player;
        if (local != self) {
            if (local != null) playing.values().removeIf(s -> s.player.level() != client.level || s.player == local);
            local = self;
            fallback = null;
        }
        pending.values().removeIf(wait -> {
            var message = wait.snapshot();
            long delay = client.level.getGameTime() - wait.received();
            if (delay < 0 || delay > 20 || !message.dimension().equals(client.level.dimension().location())) return true;
            if (!(client.level.getPlayerByUUID(message.owner()) instanceof AbstractClientPlayer player)
                    || !ClientNetworkHandler.remoteModels.containsKey(message.owner())) return false;
            accept(player, message, (int) delay);
            return true;
        });
        if (ClientNetworkHandler.supportsWeatherSync()) {
            if (fallback != null) {
                playing.remove(self.getUUID());
                fallback = null;
            }
        } else if (!self.isAlive() || self.isSpectator() || ModelManager.getAppliedModel() == null) {
            fallback = null;
        } else {
            if (fallback == null) {
                playing.remove(self.getUUID());
                fallback = new WeatherSchedule(new Random());
            }
            var old = fallback.action();
            boolean free = available(client, self);
            fallback.tick(IdleConditions.inRain(self), free, free && still(client, self));
            if (old != fallback.action())
                accept(self, WeatherSnapshot.from(self.getUUID(), client.level.dimension().location(), fallback), 0);
        }
        playing.values().removeIf(state -> {
            var p = state.player;
            if (p.level() != client.level || p.isRemoved() || client.level.getPlayerByUUID(p.getUUID()) != p)
                return true;
            if (state.active()) {
                if (!available(client, p) || state.action == Action.WIPE && PonyHeldItems.needsHoofSupport(p))
                    state.stop(false);
                else if (state.action != Action.ENTER && !still(client, p)) state.stop(walking(p));
            }
            if (state.release && (!available(client, p) || !walking(p))) state.release = false;
            if (state.active()) {
                int age = p.tickCount - state.start;
                var source = state.source < 0 ? null : client.level.getEntity(state.source);
                WeatherDrops.tick(p, state.action.clip(state.angle), age, state.previous,
                        source instanceof AbstractClientPlayer who ? who : null);
                state.previous = age;
            }
            return p.tickCount >= state.end + 11;
        });
    }

    private static Playback state(AbstractClientPlayer player) {
        if (player == null) return null;
        var state = playing.get(player.getUUID());
        return state != null && state.player == player ? state : null;
    }

    public static boolean busy(AbstractClientPlayer player) {
        var state = state(player);
        return state != null && (state.active() || state.release);
    }

    public static boolean needsHooves(AbstractClientPlayer player) {
        var state = state(player);
        return state != null && state.active() && state.action != Action.ENTER && state.action != Action.LIGHT;
    }

    public static int wipeTick(AbstractClientPlayer player) {
        var s = state(player);
        return s != null && s.active() && s.action == Action.WIPE ? player.tickCount - s.start : -1;
    }

    public static WeatherPose.Frame frame(AbstractClientPlayer player, float partial) {
        var state = state(player);
        if (state == null || !state.active() && !state.release) return null;
        return new WeatherPose.Frame(state.action, state.angle, state.strength,
                player.tickCount - state.start + (double) partial, state.release ? state.end - state.start : -1);
    }

    public static Face face(AbstractClientPlayer player, float partial) {
        var frame = frame(player, partial);
        return frame == null ? null : frame.face();
    }

    public static float viewWeight(AbstractClientPlayer player, float partial) {
        var state = state(player);
        if (state == null) return 1;
        double t = player.tickCount + (double) partial;
        double age = t - state.start;
        float amount = state.action == Action.ENTER ? .45f : state.action == Action.LIGHT ? .25f : 1;
        double delay = state.action.splash() ? WeatherSchedule.RELEASE : 0;
        return 1 - amount * smooth((age - delay) / 3) * (1 - smooth((t - state.end) / 6));
    }
}
