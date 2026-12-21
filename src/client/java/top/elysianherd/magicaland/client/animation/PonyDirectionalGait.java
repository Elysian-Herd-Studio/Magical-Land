package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.sound.PonyHoofCadence;

/** 画面和蹄声共用按实际地面位移推进的步行和蹲行周期。 */
public final class PonyDirectionalGait {
    private static final Map<AbstractClientPlayerEntity, Motion> MOTIONS = new WeakHashMap<>();
    private static final double BLOCKS_PER_TICK = 4.31718 / 20;

    private PonyDirectionalGait() {}

    public static boolean moving(String action) {
        return sneaking(action) || PonyHoofCadence.walking(action);
    }

    public static boolean sneaking(String action) {
        return "sneak".equals(action) || "sneak_back".equals(action)
                || "sneak_left".equals(action) || "sneak_right".equals(action);
    }

    public static String select(AbstractClientPlayerEntity player) {
        float forward = player.forwardSpeed, sideways = player.sidewaysSpeed;
        if (!player.isSneaking()) return forward == 0 && sideways == 0 ? "idle" : PonyGroundGait.select(player);
        if (forward != 0) return forward > 0 ? "sneak" : "sneak_back";
        if (sideways != 0) return sideways > 0 ? "sneak_left" : "sneak_right";
        return "sneaking";
    }

    static double speed(LivingEntity player, String action) {
        double distance = Math.hypot(player.getX() - player.prevX, player.getZ() - player.prevZ);
        return distance < 2 ? Math.min(6, distance / (BLOCKS_PER_TICK * (sneaking(action) ? .3 : 1))) : 0;
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || !Config.getInstance().replacePlayerModel) {
                MOTIONS.clear();
                return;
            }
            if (client.isPaused()) return;
            MOTIONS.keySet().removeIf(p -> p.isRemoved() || p.getWorld() != client.world);
            for (var player : client.world.getPlayers()) {
                boolean local = player == client.player;
                String action = local ? select(player)
                        : ClientNetworkHandler.getRemoteAnimation(player.getUuid(), "controller");
                Motion m = MOTIONS.get(player);
                action = player.hurtTime > 0 ? null : PonyGroundGait.playbackClip(action, player);
                if (!moving(action) && m == null) continue;
                if (!PonyFlightVisuals.eligible(player) || player.getAbilities().flying || PonyFlightVisuals.flying(player)
                        || !player.isOnGround()) {
                    MOTIONS.remove(player);
                    continue;
                }
                double dx = player.getX() - player.prevX, dz = player.getZ() - player.prevZ;
                if (m != null && player.age != m.age + 1) m = null;
                if (m != null && Float.isFinite(m.heldYaw)) {
                    if (dx * dx + dz * dz < 1e-6 && player.hurtTime == 0 && !player.isSneaking()
                            && !player.isUsingItem() && !player.handSwinging) {
                        m.age = player.age;
                        continue;
                    }
                    // 迈步时再把落蹄的世界朝向换算成相对视角的偏转。
                    m.startYaw = m.targetYaw = MathHelper.wrapDegrees(m.heldYaw - player.prevHeadYaw);
                    m.heldYaw = Float.NaN;
                    if ("idle".equals(action)) action = null;
                }
                if (!EmoteClient.action(player).isEmpty()) {
                    MOTIONS.remove(player);
                    continue;
                }
                if (m == null) {
                    m = new Motion();
                    MOTIONS.put(player, m);
                }
                double angle = Math.toRadians(player.headYaw);
                double left = dx * Math.cos(angle) + dz * Math.sin(angle);
                double front = dz * Math.cos(angle) - dx * Math.sin(angle);
                float target = 0;
                boolean backward = "sneak_back".equals(action) || "backward_walk".equals(action);
                if (backward || "sneak".equals(action) || "walk".equals(action)) {
                    double side = local ? player.sidewaysSpeed : Math.abs(left) > .45 * Math.abs(front) ? left : 0;
                    target = (float) Math.signum(side) * (backward ? 45 : -45);
                }
                float rest = MathHelper.wrapDegrees(player.prevBodyYaw - player.prevHeadYaw);
                if ("idle".equals(action) && PonyHoofCadence.walking(m.action)) m.stoppedHead = player.prevHeadYaw;
                if ("idle".equals(action) && Math.abs(MathHelper.wrapDegrees(player.headYaw - m.stoppedHead)) > 1)
                    action = null;
                m.update(player.age, action, target, rest, speed(player, action), -16 * left, 16 * front);
                if (m.action == null && m.progress(0) >= 1) MOTIONS.remove(player);
            }
        });
    }

    // 结束动作后保留最后一次落蹄朝向，接入静立或下一步。
    public static void resumeFromEmote(AbstractClientPlayerEntity player, float facing) {
        var m = new Motion();
        m.age = player.age;
        m.action = "idle";
        m.heldYaw = facing;
        MOTIONS.put(player, m);
    }

    public static boolean holdingOrTurning(AbstractClientPlayerEntity player) {
        var m = MOTIONS.get(player);
        return m != null && m.age == player.age && (Float.isFinite(m.heldYaw) || m.progress(0) < 1);
    }

    public static float bodyYaw(AbstractClientPlayerEntity player, float partial, float vanilla) {
        var m = MOTIONS.get(player);
        if (m == null || m.age != player.age) return vanilla;
        if (Float.isFinite(m.heldYaw)) return m.heldYaw;
        float head = MathHelper.lerpAngleDegrees(partial, player.prevHeadYaw, player.headYaw);
        if (m.action != null) return head + m.angle(partial);
        return MathHelper.lerpAngleDegrees(smooth(m.progress(partial)), head + m.startYaw, vanilla);
    }

    public record Turn(float yaw, float target, int since, boolean blended) {
        public static final Turn STRAIGHT = new Turn(0, 0, 0, false);
    }

    public static Turn backwardTurn(AbstractClientPlayerEntity player, float partial) {
        var m = MOTIONS.get(player);
        if (m == null || m.age != player.age || m.action == null || sneaking(m.action)) return Turn.STRAIGHT;
        boolean blended = m.previous != null && m.progress(partial) < 1;
        return new Turn(m.angle(partial), m.targetYaw, m.changed, blended);
    }

    static Motion motion(AbstractClientPlayerEntity player, String action) {
        var m = MOTIONS.get(player);
        return m != null && m.age == player.age && action.equals(m.action) ? m : null;
    }

    public static double phase(AbstractClientPlayerEntity player, String action, float partial) {
        var m = motion(player, action);
        return m == null ? Double.NaN : m.phase(partial);
    }

    static float smooth(float x) {
        x = Math.max(0, Math.min(1, x));
        return x * x * (3 - 2 * x);
    }

    static final class Motion {
        int age, started, changed;
        String action, previous;
        float heldYaw = Float.NaN;
        float startYaw, targetYaw, stoppedHead, duration = 5;
        double length, offset, step, sourceOffset, sourceLength, stepX, stepZ, x, z;

        void update(int tick, String next, float target, float rest, double speed, double dx, double dz) {
            boolean active = moving(action), incoming = moving(next);
            boolean continuing = active && incoming && sneaking(action) == sneaking(next);
            float yaw = action != null ? angle(1) : changed == 0 ? rest
                    : startYaw + (rest - startYaw) * smooth(progress(1));
            if (continuing && age - started >= PonyHoofCadence.TRANSITION_TICKS) {
                offset = (offset + step) % length;
                if (previous != null) sourceOffset = (sourceOffset + step * sourceLength / length) % sourceLength;
            }
            age = tick;
            if (!incoming) {
                // 横移刚停下时，原版身体还朝侧方。等视线转动后再交还原版。
                boolean hold = "idle".equals(next) && (PonyHoofCadence.walking(action) || "idle".equals(action));
                String resting = hold || "sneaking".equals(next) ? next : null;
                if (!java.util.Objects.equals(action, resting)) {
                    changed = tick;
                    startYaw = MathHelper.wrapDegrees(yaw);
                    targetYaw = 0;
                    duration = 5;
                }
                action = resting;
                previous = null;
                return;
            }
            if (!next.equals(action) || target != targetYaw) {
                changed = tick;
                startYaw = target + MathHelper.wrapDegrees(yaw - target);
                targetYaw = target;
                duration = 5 * Math.max(1, Math.abs(target - startYaw) / 55);
                if (!continuing) started = tick;
                previous = continuing && tick - started >= PonyHoofCadence.TRANSITION_TICKS ? action : null;
                sourceLength = length;
                sourceOffset = offset;
                offset = previous == null ? 0 : PonyHoofCadence.matchPhase(previous, offset, next);
                length = PonyHoofCadence.profile(next).lengthTicks();
                action = next;
                x = z = 0;
            } else {
                if (previous != null) {
                    x += stepX;
                    z += stepZ;
                }
                if (progress(0) >= 1) previous = null;
            }
            stepX = dx;
            stepZ = dz;
            step = speed;
            if (previous != null && speed > 0) {
                double weight = smooth(progress(.5f));
                step = Math.max(speed, .74) * ((1 - weight) * length / sourceLength + weight);
            }
        }

        float progress(float partial) { return Math.min(1, (age - changed + partial) / duration); }
        float angle(float partial) { return startYaw + (targetYaw - startYaw) * smooth(progress(partial)); }

        double phase(float partial) {
            return age - started < PonyHoofCadence.TRANSITION_TICKS ? Double.NaN : (offset + step * partial) % length;
        }
    }
}
