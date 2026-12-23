package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import top.elysianherd.magicaland.animation.AirAction;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;

/** 每刻采集一次实际位移，供模型、联机与第一人称蹄声共用。 */
public final class ClientAirMotion {
    private static final Map<AbstractClientPlayer, PonyJumpAnimation> STATES = new WeakHashMap<>();

    private ClientAirMotion() {}

    public static void register() {
        ClientEvents.onTick(ClientAirMotion::tick);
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
            boolean local = player == client.player;
            if (!PonyFlightVisuals.eligible(player) || player.getAbilities().flying || PonyFlightVisuals.flying(player)
                    || ClientAetherFlight.active(player) || player.isInLava() || player.isSwimming() || player.onClimbable()
                    || !EmoteClient.action(player).isEmpty()
                    || !local && !ClientNetworkHandler.remoteModels.containsKey(player.getUUID())) {
                STATES.remove(player);
                continue;
            }
            boolean ground = player.onGround();
            if (ground && !STATES.containsKey(player)) continue;
            var state = STATES.computeIfAbsent(player, p -> new PonyJumpAnimation());
            double dy = player.getY() - player.yo;
            double velocity = local ? player.getDeltaMovement().y : (dy - .08) * .98;
            boolean moving = local ? player.zza != 0 || player.xxa != 0
                    : Math.hypot(player.getX() - player.xo, player.getZ() - player.zo) > .015;
            String remote = local ? null : ClientNetworkHandler.getRemoteAnimation(player.getUUID(), "controller");
            boolean sprint = player.isSprinting() && moving || "run".equals(remote);
            double gap = ground || velocity >= 0 ? 0 : clearance(player, 16);
            state.update(new PonyJumpAnimation.Step(player.tickCount, ground, player.getY(), dy, velocity, gap,
                    sprint, moving || player.isShiftKeyDown(), local && client.options.keyJump.isDown(),
                    player.hurtTime, AirAction.of(remote)));
            if (state.finished()) STATES.remove(player);
        }
    }

    static double clearance(AbstractClientPlayer player, double depth) {
        var box = player.getBoundingBox().deflate(1e-5, 0, 1e-5);
        // 只测脚下碰撞面，台阶、半砖和雪层也能提前伸蹄。
        var blocks = player.level().getBlockCollisions(player, box.expandTowards(0, -depth, 0));
        return -Shapes.collide(Direction.Axis.Y, box, blocks, -depth);
    }

    public static PonyJumpAnimation.Frame frame(AbstractClientPlayer player, float partial) {
        var state = STATES.get(player);
        return state == null ? null : state.frame(partial);
    }

    public static String clip(AbstractClientPlayer player) {
        var frame = frame(player, 0);
        return frame == null ? null : frame.action().clip;
    }

    public static String soundClip(AbstractClientPlayer player) {
        var state = STATES.get(player);
        return state == null || state.frame(0) == null ? null : state.contact().clip;
    }

    public static boolean touchingDown(AbstractClientPlayer player) {
        var state = STATES.get(player);
        return state != null && state.touchingDown();
    }

    public static boolean attacked(AbstractClientPlayer player) {
        var state = STATES.get(player);
        return player.hurtTime > 0 && (state == null || !state.fallHurt());
    }

    public static double resumeRun(AbstractClientPlayer player) {
        var state = STATES.get(player);
        return state == null ? Double.NaN : state.runPhase(PonyGroundGait.walkSpeed(player) / PonyGroundGait.referenceSpeed("run"));
    }
}
