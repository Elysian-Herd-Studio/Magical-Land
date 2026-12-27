package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShapes;
import top.elysianherd.magicaland.animation.AirAction;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.ShieldMotion;

/** 每刻采集一次实际位移，供模型、联机与第一人称蹄声共用。 */
public final class ClientAirMotion {
    private static final Map<AbstractClientPlayerEntity, PonyJumpAnimation> STATES = new WeakHashMap<>();
    private static final Map<AbstractClientPlayerEntity, Takeoff> TAKEOFFS = new WeakHashMap<>();

    private record Takeoff(int tick, double height) {}

    private ClientAirMotion() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientAirMotion::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clear());
    }

    private static void clear() {
        STATES.clear();
        TAKEOFFS.clear();
    }

    private static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            clear();
            return;
        }
        if (client.isPaused()) return;
        STATES.keySet().removeIf(p -> p.isRemoved() || p.getWorld() != client.world);
        TAKEOFFS.entrySet().removeIf(e -> e.getKey().getWorld() != client.world || !PonyFlightVisuals.flying(e.getKey())
                || e.getKey().age - e.getValue().tick >= 3);
        for (var player : client.world.getPlayers()) {
            boolean local = player == client.player;
            if (!PonyFlightVisuals.eligible(player)
                    || player.isInLava() || player.isSwimming() || player.isClimbing()
                    || !EmoteClient.action(player).isEmpty() || ClientReactions.knockedBack(player)
                    || !local && !ClientNetworkHandler.remoteModels.containsKey(player.getUuid())) {
                STATES.remove(player);
                continue;
            }
            boolean ground = player.isOnGround() || ClientSleep.waking(player);
            if (PonyFlightVisuals.flying(player) || player.getAbilities().flying) {
                if (ground) {
                    STATES.remove(player);
                    continue;
                }
                var state = STATES.computeIfAbsent(player, p -> new PonyJumpAnimation());
                double offset = state.jumpOffset(1, ShieldMotion.jumpWeight(player, 1));
                if (Math.abs(offset) > .001) TAKEOFFS.put(player, new Takeoff(player.age, offset));
                state.flying(player.age);
                continue;
            }
            if (ground && !STATES.containsKey(player)) continue;
            var state = STATES.computeIfAbsent(player, p -> new PonyJumpAnimation());
            double dy = player.getY() - player.prevY;
            double velocity = local ? player.getVelocity().y : (dy - .08) * .98;
            boolean moving = local ? player.forwardSpeed != 0 || player.sidewaysSpeed != 0
                    : Math.hypot(player.getX() - player.prevX, player.getZ() - player.prevZ) > .015;
            String remote = local ? null : ClientNetworkHandler.getRemoteAnimation(player.getUuid(), "controller");
            boolean sprint = player.isSprinting() && moving || "run".equals(remote);
            boolean sneaking = player.isSneaking() || player.isInSneakingPose()
                    || ground && ("sneaking".equals(remote) || PonyDirectionalGait.sneaking(remote));
            double gap = ground || velocity >= 0 ? 0 : clearance(player, PonyLandingAnimation.probeDepth(velocity));
            state.update(new PonyJumpAnimation.Step(player.age, ground, player.getY(), dy, velocity, gap,
                    sprint, moving, sneaking, local && client.options.jumpKey.isPressed(),
                    ClientReactions.handlesDamage(player) ? 0 : player.hurtTime, AirAction.of(remote)));
            if (state.finished()) STATES.remove(player);
        }
    }

    static double clearance(AbstractClientPlayerEntity player, double depth) {
        var box = player.getBoundingBox().contract(1e-5, 0, 1e-5);
        // 只测脚下碰撞面，台阶、半砖和雪层也能提前伸蹄。
        var blocks = player.getWorld().getBlockCollisions(player, box.stretch(0, -depth, 0));
        return -VoxelShapes.calculateMaxOffset(Direction.Axis.Y, box, blocks, -depth);
    }

    public static PonyJumpAnimation.Frame frame(AbstractClientPlayerEntity player, float partial) {
        var state = STATES.get(player);
        return state == null ? null : state.frame(partial);
    }

    public static double visualY(AbstractClientPlayerEntity player, float partial) {
        var state = STATES.get(player);
        var from = TAKEOFFS.get(player);
        if (state == null && from == null) return 0;
        double dy = from == null ? state.jumpOffset(partial, ShieldMotion.jumpWeight(player, partial))
                : from.height * (1 - PonyDirectionalGait.smooth((player.age - from.tick + partial) / 3));
        if (dy == 0) return 0;
        // 蹲跳蓄力时按画面中的脚底位置限制位移。
        double back = 1 - partial;
        var box = player.getBoundingBox().contract(1e-5, 0, 1e-5).offset((player.prevX - player.getX()) * back,
                (player.prevY - player.getY()) * back, (player.prevZ - player.getZ()) * back);
        var blocks = player.getWorld().getBlockCollisions(player, box.stretch(0, dy, 0));
        return VoxelShapes.calculateMaxOffset(Direction.Axis.Y, box, blocks, dy);
    }

    public static String face(AbstractClientPlayerEntity player, float partial) {
        var frame = frame(player, partial);
        if (frame == null) return null;
        var action = frame.action();
        if (!(action.sneakJump() || action.sneakLand()) || !"auto".equals(EmoteClient.expression(player))) return null;
        if (action.sneakJump()) {
            double s = frame.time() * SneakJumpMotion.SECONDS_PER_TICK;
            if (s >= .038 && s < .146) return "squint";
            if (s >= .146 && s < .222) return "half";
        }
        if (action.sneakLand() && frame.time() >= 1.7 && frame.time() < 4.5) return "half";
        return null;
    }

    public static String clip(AbstractClientPlayerEntity player) {
        var frame = frame(player, 0);
        return frame == null ? null : frame.action().clip;
    }

    public static String soundClip(AbstractClientPlayerEntity player) {
        var state = STATES.get(player);
        var action = state == null ? null : state.soundAction();
        return action == null ? null : action.clip;
    }

    public static boolean touchingDown(AbstractClientPlayerEntity player) {
        var state = STATES.get(player);
        return state != null && state.touchingDown();
    }

    static PonyJumpAnimation timeline(AbstractClientPlayerEntity player) { return STATES.get(player); }

    public static boolean attacked(AbstractClientPlayerEntity player) {
        var state = STATES.get(player);
        return player.hurtTime > 0 && !ClientReactions.handlesDamage(player) && (state == null || !state.fallHurt());
    }

    public static double resumeRun(AbstractClientPlayerEntity player) {
        var state = STATES.get(player);
        return state == null ? Double.NaN : state.runPhase(PonyGroundGait.walkSpeed(player) / PonyGroundGait.referenceSpeed("run"));
    }
}
