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
import top.elysianherd.magicaland.client.render.ShieldMotion;

/** 每刻采集一次实际位移，供模型、联机与第一人称蹄声共用。 */
public final class ClientAirMotion {
    private static final Map<AbstractClientPlayer, PonyJumpAnimation> STATES = new WeakHashMap<>();
    private static final Map<AbstractClientPlayer, Takeoff> TAKEOFFS = new WeakHashMap<>();
    private static final ClientWeather.Face SQUINT = new ClientWeather.Face("squint", false, 0);
    private static final ClientWeather.Face HALF = new ClientWeather.Face("half", false, 0);

    private record Takeoff(int tick, double height) {}

    private ClientAirMotion() {}

    public static void register() {
        ClientEvents.onTick(ClientAirMotion::tick);
        ClientEvents.onDisconnect(client -> clear());
    }

    private static void clear() {
        STATES.clear();
        TAKEOFFS.clear();
    }

    private static void tick(Minecraft client) {
        if (client.level == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            clear();
            return;
        }
        if (client.isPaused()) return;
        STATES.keySet().removeIf(p -> p.isRemoved() || p.level() != client.level);
        TAKEOFFS.entrySet().removeIf(e -> e.getKey().level() != client.level || !PonyFlightVisuals.flying(e.getKey())
                || e.getKey().tickCount - e.getValue().tick >= 3);
        for (var player : client.level.players()) {
            boolean local = player == client.player;
            if (!PonyFlightVisuals.eligible(player) || PonyFlightVisuals.flying(player)
                    || ClientAetherFlight.active(player) || player.isInLava() || player.isSwimming() || player.onClimbable()
                    || !EmoteClient.action(player).isEmpty() || ClientReactions.knockedBack(player)
                    || !local && !ClientNetworkHandler.remoteModels.containsKey(player.getUUID())) {
                var last = STATES.remove(player);
                if (last != null && PonyFlightVisuals.flying(player)) {
                    double offset = last.jumpOffset(1, ShieldMotion.jumpWeight(player, 1));
                    if (Math.abs(offset) > .001) TAKEOFFS.put(player, new Takeoff(player.tickCount, offset));
                }
                continue;
            }
            boolean ground = player.onGround() || ClientSleep.waking(player);
            if (ground && !STATES.containsKey(player)) continue;
            var state = STATES.computeIfAbsent(player, p -> new PonyJumpAnimation());
            double dy = player.getY() - player.yo;
            double velocity = local ? player.getDeltaMovement().y : (dy - .08) * .98;
            boolean moving = local ? player.zza != 0 || player.xxa != 0
                    : Math.hypot(player.getX() - player.xo, player.getZ() - player.zo) > .015;
            String remote = local ? null : ClientNetworkHandler.getRemoteAnimation(player.getUUID(), "controller");
            boolean sprint = player.isSprinting() && moving || "run".equals(remote);
            boolean sneaking = player.isShiftKeyDown() || player.isCrouching()
                    || ground && ("sneaking".equals(remote) || PonyDirectionalGait.sneaking(remote));
            double gap = ground || velocity >= 0 ? 0 : clearance(player, PonyLandingAnimation.probeDepth(velocity));
            state.update(new PonyJumpAnimation.Step(player.tickCount, ground, player.getY(), dy, velocity, gap,
                    sprint, moving, sneaking, local && client.options.keyJump.isDown(),
                    ClientReactions.handlesDamage(player) ? 0 : player.hurtTime, AirAction.of(remote)));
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

    static double visualY(AbstractClientPlayer player, float partial, double flightY) {
        var state = STATES.get(player);
        if (state != null) return state.jumpOffset(partial, ShieldMotion.jumpWeight(player, partial));
        var from = TAKEOFFS.get(player);
        if (from == null) return flightY;
        float weight = PonyDirectionalGait.smooth((player.tickCount - from.tick + partial) / 3);
        return from.height + (flightY - from.height) * weight;
    }

    public static ClientWeather.Face face(AbstractClientPlayer player, float partial) {
        var frame = frame(player, partial);
        if (frame == null) return null;
        var action = frame.action();
        if (!(action.sneakJump() || action.sneakLand()) || !"auto".equals(EmoteClient.expression(player))) return null;
        if (action.sneakJump()) {
            double s = frame.time() * SneakJumpMotion.SECONDS_PER_TICK;
            if (s >= .038 && s < .146) return SQUINT;
            if (s >= .146 && s < .222) return HALF;
        }
        if (action.sneakLand() && frame.time() >= 1.7 && frame.time() < 4.5) return HALF;
        return null;
    }

    public static String clip(AbstractClientPlayer player) {
        var frame = frame(player, 0);
        return frame == null ? null : frame.action().clip;
    }

    public static String soundClip(AbstractClientPlayer player) {
        var state = STATES.get(player);
        var action = state == null ? null : state.soundAction();
        return action == null ? null : action.clip;
    }

    public static boolean touchingDown(AbstractClientPlayer player) {
        var state = STATES.get(player);
        return state != null && state.touchingDown();
    }

    static PonyJumpAnimation timeline(AbstractClientPlayer player) { return STATES.get(player); }

    public static boolean attacked(AbstractClientPlayer player) {
        var state = STATES.get(player);
        return player.hurtTime > 0 && !ClientReactions.handlesDamage(player) && (state == null || !state.fallHurt());
    }

    public static double resumeRun(AbstractClientPlayer player) {
        var state = STATES.get(player);
        return state == null ? Double.NaN : state.runPhase(PonyGroundGait.walkSpeed(player) / PonyGroundGait.referenceSpeed("run"));
    }
}
