package top.elysianherd.magicaland.client.animation;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import top.elysianherd.magicaland.animation.SprintBrake;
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
    private static AbstractClientPlayerEntity owner;
    private static BrakeSchedule schedule = new BrakeSchedule();
    private static int lastTick;

    private static final class Playback {
        final AbstractClientPlayerEntity player;
        final String clip;
        final double duration;
        int start = -1, stop = Integer.MAX_VALUE;

        Playback(AbstractClientPlayerEntity player, String clip, SprintBrake action) {
            this.player = player;
            this.clip = clip;
            duration = action.ticks;
        }

        void stop() { stop = Math.min(stop, player.age); }
        boolean active() { return start >= 0 && player.age >= start && player.age < stop; }
    }

    private ClientBrake() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientBrake::tick);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> clear());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clear());
    }

    private static void clear() {
        owner = null;
        schedule = new BrakeSchedule();
        playing.clear();
    }

    public static void remove(UUID id) { playing.remove(id); }

    public static void receive(UUID id, String clip) {
        MinecraftClient client = MinecraftClient.getInstance();
        Playback previous = playing.get(id);
        SprintBrake action = SprintBrake.fromClip(clip);
        if (action == null) {
            if (previous != null) previous.stop();
            return;
        }
        if (client.world == null || client.player == null || client.player.getUuid().equals(id)
                || !ClientNetworkHandler.remoteModels.containsKey(id)
                || !(client.world.getPlayerByUuid(id) instanceof AbstractClientPlayerEntity player)) return;
        playing.put(id, new Playback(player, clip, action));
    }

    private static boolean grounded(AbstractClientPlayerEntity player) {
        return PonyFlightVisuals.eligible(player) && player.isOnGround() && !player.getAbilities().flying
                && !player.isInLava() && !player.isSwimming() && !player.isClimbing()
                && !player.isSneaking() && !player.isInSneakingPose() && !PonyFlightVisuals.flying(player)
                && !ClientAetherFlight.active(player)
                && player.squaredDistanceTo(player.prevX, player.prevY, player.prevZ) < 4;
    }

    private static boolean available(AbstractClientPlayerEntity player) {
        return grounded(player) && ClientAirMotion.clip(player) == null
                && player.hurtTime == 0 && !player.isUsingItem() && !player.handSwinging
                && EmoteClient.action(player).isEmpty() && "auto".equals(EmoteClient.expression(player))
                && !PonyHeldItems.needsHoofSupport(player);
    }

    private static void local(MinecraftClient client, AbstractClientPlayerEntity player) {
        if (player.age != lastTick + 1) schedule.interrupt();
        lastTick = player.age;
        boolean moving = player.forwardSpeed != 0 || player.sidewaysSpeed != 0;
        var previous = playing.get(player.getUuid());
        if (!moving && !schedule.running() && previous == null) return;
        var keys = client.options;
        boolean enabled = !ModelManager.isEditing() && ModelManager.getAppliedModel() != null;
        boolean interrupted = !enabled || keys.jumpKey.isPressed() || keys.sneakKey.isPressed()
                || keys.attackKey.isPressed() || keys.useKey.isPressed();
        if (previous != null && (moving || interrupted)) previous.stop();
        if (ClientAirMotion.clip(player) != null) {
            schedule.interrupt();
            if (previous != null) previous.stop();
            return;
        }
        if (moving) {
            if (enabled && player.isSprinting() && grounded(player) && "run".equals(PonyDirectionalGait.select(player))
                    && Math.hypot(player.getX() - player.prevX, player.getZ() - player.prevZ) > .01)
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
                || !player.isCreative() && player.getHungerManager().getFoodLevel() <= 6;
        var random = ThreadLocalRandom.current();
        var action = schedule.release(player.age, tired, random.nextInt(100));
        double phase = PonyHoofSounds.runPhase(player);
        boolean left = Double.isFinite(phase) ? BrakeSchedule.leftFirst(phase) : random.nextBoolean();
        playing.put(player.getUuid(), new Playback(player, action.clip(left), action));
    }

    private static void tick(MinecraftClient client) {
        if (client.isPaused()) return;
        if (client.world == null || client.player == null || !Config.getInstance().replacePlayerModel) {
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
            if (player.getWorld() != client.world || player.isRemoved()
                    || client.world.getPlayerByUuid(player.getUuid()) != player) return true;
            if (state.start < 0) {
                if (state.stop != Integer.MAX_VALUE) return true;
                state.start = player.age;
                state.stop = state.start + (int) Math.ceil(state.duration);
            }
            int age = player.age - state.start;
            if (age < 0) return true;
            if (state.active() && ((age > 0 || player != owner) && !available(player)
                    || age > 8 && Math.hypot(player.getX() - player.prevX, player.getZ() - player.prevZ) > .05))
                state.stop();
            return player.age >= state.stop + 5;
        });
    }

    private static Playback state(AbstractClientPlayerEntity player) {
        if (player == null) return null;
        Playback state = playing.get(player.getUuid());
        return state != null && state.player == player ? state : null;
    }

    public static String clip(AbstractClientPlayerEntity player) {
        var state = state(player);
        return state != null && state.active() ? state.clip : null;
    }

    public static double elapsed(AbstractClientPlayerEntity player, float partial) {
        var state = state(player);
        return state == null || state.start < 0 ? 0
                : MathHelper.clamp(player.age - state.start + (double) partial, 0, state.duration - .0001);
    }

    public static float viewWeight(AbstractClientPlayerEntity player, float partial) {
        var state = state(player);
        if (state == null || state.start < 0) return 1;
        double time = player.age + (double) partial;
        float held = EmoteMotion.smooth((Math.min(time, state.stop) - state.start) / 3);
        return 1 - held * (1 - EmoteMotion.smooth((time - state.stop) / 5));
    }
}
