package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteClient;

/** 无翼飞行共用输入与落地检测，按角的显示状态选择动作。 */
public final class ClientAetherFlight {
    private static final Map<AbstractClientPlayerEntity, ClientAetherFlight> STATES = new WeakHashMap<>();
    private final FlightInput input = new FlightInput();
    private AetherMotion motion;
    private HoistMotion hoist;
    private int lastTick, grounded = Integer.MIN_VALUE;

    private ClientAetherFlight() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientAetherFlight::tick);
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
            var config = PonyFlightVisuals.config(player);
            if (config == null || config.showWings || !PonyFlightVisuals.eligible(player)
                    || player.isInLava() || player.isSwimming() || player.isClimbing()
                    || !EmoteClient.action(player).isEmpty()) {
                STATES.remove(player);
                continue;
            }
            STATES.computeIfAbsent(player, p -> new ClientAetherFlight()).observe(player, player == client.player,
                    config.showHorn, "06".equals(config.tailStyle));
        }
    }

    private void observe(AbstractClientPlayerEntity player, boolean local, boolean horn, boolean longTail) {
        int now = player.age;
        double dx = player.getX() - player.prevX, dz = player.getZ() - player.prevZ;
        double speed = Math.hypot(dx, dz);
        if (now != lastTick + 1 || horn && hoist != null || !horn && motion != null
                || speed > 4 || Math.abs(player.getY() - player.prevY) > 4) {
            motion = null;
            hoist = null;
            grounded = Integer.MIN_VALUE;
            input.idle(0);
        }
        lastTick = now;
        boolean ground = player.isOnGround();
        boolean flying = !ground && PonyFlightVisuals.flying(player);
        if (ground) grounded = now;
        if (!flying && motion == null && hoist == null) {
            input.idle(speed);
            return;
        }
        input.update(player, local, dx, dz, speed);
        double clearance = ground ? 0 : ClientAirMotion.clearance(player, 2.1);
        boolean launch = (long) now - grounded <= 12;
        if (horn) {
            if (motion == null) motion = new AetherMotion(now, PonyDirectionalGait.previousYaw(player), clearance, launch);
            if (!motion.update(now, input.heading, input.forward, input.left, PonyFlightVisuals.sprinting(player),
                    input.speed, flying, ground, clearance)) motion = null;
        } else {
            if (hoist == null) {
                long seed = player.getUuid().getLeastSignificantBits() ^ player.getWorld().getTime();
                hoist = new HoistMotion(seed, now, PonyDirectionalGait.previousYaw(player), clearance, launch);
                if (launch && now - grounded > 1) hoist.fromJump();
            }
            boolean vertical = Math.abs(player.getY() - player.prevY) > .035;
            if (!hoist.update(now, input.heading, input.forward, input.left, flying, ground, clearance,
                    vertical || speed > .05, longTail)) hoist = null;
        }
        if (!ground) grounded = Integer.MIN_VALUE;
    }

    public static WinglessFrame frame(AbstractClientPlayerEntity player, float partial) {
        var state = STATES.get(player);
        if (state == null) return null;
        float t = Float.isFinite(partial) ? MathHelper.clamp(partial, 0f, 1f) : 0;
        if (state.hoist != null) return state.hoist.frame(t);
        return state.motion != null ? state.motion.frame(t) : null;
    }

    public static boolean hoisted(AbstractClientPlayerEntity player) {
        var state = STATES.get(player);
        return state != null && state.hoist != null;
    }

    public static boolean active(AbstractClientPlayerEntity player) {
        var state = STATES.get(player);
        return state != null && (state.motion != null || state.hoist != null);
    }

    public static void translate(MatrixStack stack, AbstractClientPlayerEntity player, float partial, boolean firstPerson) {
        var pose = frame(player, partial);
        if (pose == null) FlightInput.translate(stack, player, partial, firstPerson, 0, 0, 0);
        else FlightInput.translate(stack, player, partial, firstPerson, pose.x(), pose.y(), pose.z());
    }
}
