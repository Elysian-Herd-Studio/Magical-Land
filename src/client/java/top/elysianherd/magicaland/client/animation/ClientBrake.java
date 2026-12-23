package top.elysianherd.magicaland.client.animation;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import top.elysianherd.magicaland.animation.SprintBrake;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.emote.EmoteMotion;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.PonyHeldItems;
import top.elysianherd.magicaland.client.sound.PonyHoofSounds;

/** 松开方向键时选一次动作，身体、表情和蹄声共用实体时钟。 */
public final class ClientBrake {
    private static final Map<UUID, Playback> playing = new HashMap<>();
    private static AbstractClientPlayer owner;
    private static BrakeSchedule schedule = new BrakeSchedule();
    private static int lastTick;

    private static final class Playback {
        final AbstractClientPlayer player;
        final String clip;
        final double duration;
        int start = -1, stop = Integer.MAX_VALUE;

        Playback(AbstractClientPlayer player, String clip, SprintBrake action) {
            this.player = player;
            this.clip = clip;
            duration = action.ticks;
        }

        void stop() { stop = Math.min(stop, player.tickCount); }
        boolean active() { return start >= 0 && player.tickCount >= start && player.tickCount < stop; }
    }

    private ClientBrake() {}

    public static void register() {
        ClientEvents.onTick(ClientBrake::tick);
        ClientEvents.onJoin(client -> clear());
        ClientEvents.onDisconnect(client -> clear());
    }

    private static void clear() {
        owner = null;
        schedule = new BrakeSchedule();
        playing.clear();
    }

    public static void remove(UUID id) { playing.remove(id); }

    public static void receive(UUID id, String clip) {
        Minecraft client = Minecraft.getInstance();
        Playback previous = playing.get(id);
        SprintBrake action = SprintBrake.fromClip(clip);
        if (action == null) {
            if (previous != null) previous.stop();
            return;
        }
        if (client.level == null || client.player == null || client.player.getUUID().equals(id)
                || !ClientNetworkHandler.remoteModels.containsKey(id)
                || !(client.level.getPlayerByUUID(id) instanceof AbstractClientPlayer player)) return;
        playing.put(id, new Playback(player, clip, action));
    }

    private static boolean grounded(AbstractClientPlayer player) {
        return PonyFlightVisuals.eligible(player) && player.onGround() && !player.getAbilities().flying
                && !player.isInLava() && !player.isSwimming() && !player.onClimbable()
                && !player.isShiftKeyDown() && !player.isCrouching() && !PonyFlightVisuals.flying(player) && !ClientAetherFlight.active(player)
                && player.distanceToSqr(player.xo, player.yo, player.zo) < 4;
    }

    private static boolean available(AbstractClientPlayer player) {
        return grounded(player) && player.hurtTime == 0 && !player.isUsingItem() && !player.swinging
                && EmoteClient.action(player).isEmpty() && "auto".equals(EmoteClient.expression(player))
                && !PonyHeldItems.needsHoofSupport(player);
    }

    private static void local(Minecraft client, AbstractClientPlayer player) {
        if (player.tickCount != lastTick + 1) schedule.interrupt();
        lastTick = player.tickCount;
        boolean moving = player.zza != 0 || player.xxa != 0;
        var previous = playing.get(player.getUUID());
        if (!moving && !schedule.running() && previous == null) return;
        var keys = client.options;
        boolean enabled = !ModelManager.isEditing() && ModelManager.getAppliedModel() != null;
        boolean interrupted = !enabled || keys.keyJump.isDown() || keys.keyShift.isDown()
                || keys.keyAttack.isDown() || keys.keyUse.isDown();
        if (previous != null && (moving || interrupted)) previous.stop();
        if (ClientAirMotion.clip(player) != null) {
            schedule.interrupt();
            if (previous != null) previous.stop();
            return;
        }
        if (moving) {
            if (enabled && player.isSprinting() && grounded(player) && "run".equals(PonyDirectionalGait.select(player))
                    && Math.hypot(player.getX() - player.xo, player.getZ() - player.zo) > .01)
                schedule.run();
            else schedule.interrupt();
            return;
        }
        if (!schedule.running()) return;
        if (interrupted || !available(player)) {
            schedule.interrupt();
            return;
        }
        boolean tired = player.getHealth() <= player.getMaxHealth() * .3f
                || !player.isCreative() && player.getFoodData().getFoodLevel() <= 6;
        var random = ThreadLocalRandom.current();
        var action = schedule.release(player.tickCount, tired, random.nextInt(100));
        double phase = PonyHoofSounds.runPhase(player);
        boolean left = Double.isFinite(phase) ? BrakeSchedule.leftFirst(phase) : random.nextBoolean();
        playing.put(player.getUUID(), new Playback(player, action.clip(left), action));
    }

    private static void tick(Minecraft client) {
        if (client.isPaused()) return;
        if (client.level == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            if (owner != null || !playing.isEmpty()) clear();
            return;
        }
        if (owner != client.player) {
            if (owner != null) clear();
            owner = client.player;
        }
        local(client, owner);
        playing.values().removeIf(state -> {
            var player = state.player;
            if (player.level() != client.level || player.isRemoved()
                    || client.level.getPlayerByUUID(player.getUUID()) != player) return true;
            if (state.start < 0) {
                if (state.stop != Integer.MAX_VALUE) return true;
                state.start = player.tickCount;
                state.stop = state.start + (int) Math.ceil(state.duration);
            }
            int age = player.tickCount - state.start;
            if (age < 0) return true;
            if (state.active() && ((age > 0 || player != owner) && !available(player)
                    || age > 8 && Math.hypot(player.getX() - player.xo, player.getZ() - player.zo) > .05))
                state.stop();
            return player.tickCount >= state.stop + 5;
        });
    }

    private static Playback state(AbstractClientPlayer player) {
        if (player == null) return null;
        Playback state = playing.get(player.getUUID());
        return state != null && state.player == player ? state : null;
    }

    public static String clip(AbstractClientPlayer player) {
        var state = state(player);
        return state != null && state.active() ? state.clip : null;
    }

    public static double elapsed(AbstractClientPlayer player, float partial) {
        var state = state(player);
        return state == null || state.start < 0 ? 0
                : Math.clamp(player.tickCount - state.start + (double) partial, 0, state.duration - .0001);
    }

    public static float viewWeight(AbstractClientPlayer player, float partial) {
        var state = state(player);
        if (state == null || state.start < 0) return 1;
        double time = player.tickCount + (double) partial;
        float held = EmoteMotion.smooth((Math.min(time, state.stop) - state.start) / 3);
        return 1 - held * (1 - EmoteMotion.smooth((time - state.stop) / 5));
    }
}
