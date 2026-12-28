package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteClient;

public final class ClientWingFlight {
    private static final Map<AbstractClientPlayer, ClientWingFlight> STATES = new WeakHashMap<>();
    private WingFlightMotion motion;
    private int lastTick, grounded = Integer.MIN_VALUE;
    private final FlightInput input = new FlightInput();
    private boolean running;

    private ClientWingFlight() {}

    public static void register() {
        ClientEvents.onTick(ClientWingFlight::tick);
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
            if (config == null || !config.showWings || !PonyFlightVisuals.eligible(player)
                    || PonyFlightVisuals.wingPose(player) != null || !EmoteClient.action(player).isEmpty()) {
                STATES.remove(player);
                continue;
            }
            STATES.computeIfAbsent(player, p -> new ClientWingFlight()).observe(player, player == client.player);
        }
    }

    private void observe(AbstractClientPlayer player, boolean local) {
        int now = player.tickCount;
        double dx = player.getX() - player.xo, dz = player.getZ() - player.zo;
        double speed = Math.hypot(dx, dz);
        boolean sprint = PonyFlightVisuals.sprinting(player);
        if (now != lastTick + 1 || speed > 4 || Math.abs(player.getY() - player.yo) > 4) {
            motion = null;
            grounded = Integer.MIN_VALUE;
        }
        lastTick = now;
        if (!PonyFlightVisuals.flying(player)) {
            if (player.onGround()) {
                grounded = now;
                running = speed > .21 || sprint && speed > .1;
            }
            motion = null;
            input.idle(speed);
            return;
        }
        input.update(player, local, dx, dz, speed);
        if (motion == null) {
            boolean launch = (long) now - grounded <= 12;
            float facing = PonyDirectionalGait.previousYaw(player);
            motion = new WingFlightMotion(now, facing, launch, running || speed > .21);
            grounded = Integer.MIN_VALUE;
        }
        motion.update(now, input.heading, input.forward, input.left, sprint, input.speed);
    }

    public static WingFlightMotion.Frame frame(AbstractClientPlayer player, float partial) {
        var state = STATES.get(player);
        return state == null || state.motion == null ? null : state.motion.frame(Math.clamp(partial, 0f, 1f));
    }

    public static boolean active(AbstractClientPlayer player) {
        var state = STATES.get(player);
        return state != null && state.motion != null;
    }

    public static boolean dashing(AbstractClientPlayer player) {
        var state = STATES.get(player);
        return state != null && state.motion != null ? state.motion.dashing() : PonyFlightVisuals.sprinting(player);
    }

    public static void translate(PoseStack stack, AbstractClientPlayer player, float partial, boolean firstPerson) {
        var pose = frame(player, partial);
        if (pose == null) FlightInput.translate(stack, player, partial, firstPerson, 0, 0, 0);
        else FlightInput.translate(stack, player, partial, firstPerson, pose.x(), pose.y(), pose.z());
    }
}
