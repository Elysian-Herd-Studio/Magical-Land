package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteClient;

/** 无翼飞行共用输入与落地检测，按角的显示状态选择动作。 */
public final class ClientAetherFlight {
    private static final Map<AbstractClientPlayer, ClientAetherFlight> STATES = new WeakHashMap<>();
    private final FlightInput input = new FlightInput();
    private AetherMotion motion;
    private HoistMotion hoist;
    private int lastTick, grounded = Integer.MIN_VALUE;

    private ClientAetherFlight() {}

    public static void register() {
        ClientEvents.onTick(ClientAetherFlight::tick);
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
            var config = PonyFlightVisuals.config(player);
            if (config == null || config.showWings || !PonyFlightVisuals.eligible(player)
                    || player.isInLava() || player.isSwimming() || player.onClimbable()
                    || !EmoteClient.action(player).isEmpty()) {
                STATES.remove(player);
                continue;
            }
            STATES.computeIfAbsent(player, p -> new ClientAetherFlight()).observe(player, player == client.player,
                    config.showHorn, "06".equals(config.tailStyle));
        }
    }

    private void observe(AbstractClientPlayer player, boolean local, boolean horn, boolean longTail) {
        int now = player.tickCount;
        double dx = player.getX() - player.xo, dz = player.getZ() - player.zo;
        double speed = Math.hypot(dx, dz);
        if (now != lastTick + 1 || horn && hoist != null || !horn && motion != null
                || speed > 4 || Math.abs(player.getY() - player.yo) > 4) {
            motion = null;
            hoist = null;
            grounded = Integer.MIN_VALUE;
            input.idle(0);
        }
        lastTick = now;
        boolean ground = player.onGround();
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
                long seed = player.getUUID().getLeastSignificantBits() ^ player.level().getGameTime();
                hoist = new HoistMotion(seed, now, PonyDirectionalGait.previousYaw(player), clearance, launch);
                if (launch && now - grounded > 1) hoist.fromJump();
            }
            boolean vertical = Math.abs(player.getY() - player.yo) > .035;
            if (!hoist.update(now, input.heading, input.forward, input.left, flying, ground, clearance,
                    vertical || speed > .05, longTail)) hoist = null;
        }
        if (!ground) grounded = Integer.MIN_VALUE;
    }

    public static WinglessFrame frame(AbstractClientPlayer player, float partial) {
        var state = STATES.get(player);
        if (state == null) return null;
        float t = Float.isFinite(partial) ? Math.clamp(partial, 0f, 1f) : 0;
        if (state.hoist != null) return state.hoist.frame(t);
        return state.motion != null ? state.motion.frame(t) : null;
    }

    public static boolean hoisted(AbstractClientPlayer player) {
        var state = STATES.get(player);
        return state != null && state.hoist != null;
    }

    public static boolean active(AbstractClientPlayer player) {
        var state = STATES.get(player);
        return state != null && (state.motion != null || state.hoist != null);
    }

    public static void translate(PoseStack stack, AbstractClientPlayer player, float partial, boolean firstPerson) {
        var pose = frame(player, partial);
        if (pose == null) FlightInput.translate(stack, player, partial, firstPerson, 0, 0, 0);
        else FlightInput.translate(stack, player, partial, firstPerson, pose.x(), pose.y(), pose.z());
    }
}
