package top.elysianherd.magicaland.client.animation;

import top.elysianherd.magicaland.client.ClientEvents;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.sound.PonyHoofCadence;

/** 画面和蹄声共用按实际地面位移推进的步行和蹲行周期。 */
public final class PonyDirectionalGait {
    private static final Map<AbstractClientPlayer, Motion> MOTIONS = new WeakHashMap<>();
    private static final double BLOCKS_PER_TICK = 4.31718 / 20;

    private PonyDirectionalGait() {}

    public static boolean moving(String action) {
        return sneaking(action) || PonyHoofCadence.walking(action);
    }

    public static boolean sneaking(String action) {
        return "sneak".equals(action) || "sneak_back".equals(action)
                || "sneak_left".equals(action) || "sneak_right".equals(action);
    }

    public static String select(AbstractClientPlayer player) {
        float forward = player.zza, sideways = player.xxa;
        if (!player.isShiftKeyDown()) return forward == 0 && sideways == 0 ? "idle" : PonyGroundGait.select(player);
        if (forward != 0) return forward > 0 ? "sneak" : "sneak_back";
        if (sideways != 0) return sideways > 0 ? "sneak_left" : "sneak_right";
        return "sneaking";
    }

    static double speed(LivingEntity player, String action) {
        double distance = Math.hypot(player.getX() - player.xo, player.getZ() - player.zo);
        return distance < 2 ? Math.min(6, distance / (BLOCKS_PER_TICK * (sneaking(action) ? .3 : 1))) : 0;
    }

    public static void register() {
        ClientEvents.onTick(client -> {
            if (client.level == null || !Config.getInstance().replacePlayerModel) {
                MOTIONS.clear();
                return;
            }
            if (client.isPaused()) return;
            MOTIONS.keySet().removeIf(p -> p.isRemoved() || p.level() != client.level);
            for (var player : client.level.players()) {
                boolean local = player == client.player;
                String action = local ? select(player)
                        : ClientNetworkHandler.getRemoteAnimation(player.getUUID(), "controller");
                Motion m = MOTIONS.get(player);
                action = ClientAirMotion.attacked(player) || ClientAirMotion.clip(player) != null ? null
                        : PonyGroundGait.playbackClip(action, player);
                if (!moving(action) && m == null) continue;
                if (!PonyFlightVisuals.eligible(player) || player.getAbilities().flying || PonyFlightVisuals.flying(player)
                        || !player.onGround()) {
                    MOTIONS.remove(player);
                    continue;
                }
                double dx = player.getX() - player.xo, dz = player.getZ() - player.zo;
                if (m != null && player.tickCount != m.age + 1) m = null;
                if (m != null && Float.isFinite(m.heldYaw)) {
                    if (dx * dx + dz * dz < 1e-6 && player.hurtTime == 0 && !player.isShiftKeyDown()
                            && !player.isUsingItem() && !player.swinging) {
                        m.age = player.tickCount;
                        continue;
                    }
                    // 迈步时再把落蹄的世界朝向换算成相对视角的偏转。
                    m.startYaw = m.targetYaw = Mth.wrapDegrees(m.heldYaw - player.yHeadRotO);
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
                double angle = Math.toRadians(player.yHeadRot);
                double left = dx * Math.cos(angle) + dz * Math.sin(angle);
                double front = dz * Math.cos(angle) - dx * Math.sin(angle);
                float target = 0;
                boolean backward = "sneak_back".equals(action) || "backward_walk".equals(action);
                if (backward || "sneak".equals(action) || "walk".equals(action)) {
                    double side = local ? player.xxa : Math.abs(left) > .45 * Math.abs(front) ? left : 0;
                    target = (float) Math.signum(side) * (backward ? 45 : -45);
                }
                float rest = Mth.wrapDegrees(player.yBodyRotO - player.yHeadRotO);
                if ("idle".equals(action) && PonyHoofCadence.walking(m.action)) m.stoppedHead = player.yHeadRotO;
                if ("idle".equals(action) && Math.abs(Mth.wrapDegrees(player.yHeadRot - m.stoppedHead)) > 1)
                    action = null;
                m.update(player.tickCount, action, target, rest, speed(player, action), -16 * left, 16 * front);
                if (m.action == null && m.progress(0) >= 1) MOTIONS.remove(player);
            }
        });
    }

    // 结束动作后保留最后一次落蹄朝向，接入静立或下一步。
    public static void resumeFromEmote(AbstractClientPlayer player, float facing) {
        var m = new Motion();
        m.age = player.tickCount;
        m.action = "idle";
        m.heldYaw = facing;
        MOTIONS.put(player, m);
    }

    public static boolean holdingOrTurning(AbstractClientPlayer player) {
        var m = MOTIONS.get(player);
        return m != null && m.age == player.tickCount && (Float.isFinite(m.heldYaw) || m.progress(0) < 1);
    }

    public static float bodyYaw(AbstractClientPlayer player, float partial, float vanilla) {
        var m = MOTIONS.get(player);
        if (m == null || m.age != player.tickCount) return vanilla;
        if (Float.isFinite(m.heldYaw)) return m.heldYaw;
        float head = Mth.rotLerp(partial, player.yHeadRotO, player.yHeadRot);
        if (m.action != null) return head + m.angle(partial);
        return Mth.rotLerp(smooth(m.progress(partial)), head + m.startYaw, vanilla);
    }

    public record Turn(float yaw, float target, int since, boolean blended) {
        public static final Turn STRAIGHT = new Turn(0, 0, 0, false);
    }

    public static Turn backwardTurn(AbstractClientPlayer player, float partial) {
        var m = MOTIONS.get(player);
        if (m == null || m.age != player.tickCount || m.action == null || sneaking(m.action)) return Turn.STRAIGHT;
        boolean blended = m.previous != null && m.progress(partial) < 1;
        return new Turn(m.angle(partial), m.targetYaw, m.changed, blended);
    }

    static Motion motion(AbstractClientPlayer player, String action) {
        var m = MOTIONS.get(player);
        return m != null && m.age == player.tickCount && action.equals(m.action) ? m : null;
    }

    public static double phase(AbstractClientPlayer player, String action, float partial) {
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
        double length, offset, step, sourceOffset, sourceLength, strideRatio, stepX, stepZ, x, z;

        void update(int tick, String next, float target, float rest, double speed, double dx, double dz) {
            boolean active = moving(action), incoming = moving(next);
            boolean continuing = active && incoming && sneaking(action) == sneaking(next);
            float yaw = action != null ? angle(1) : changed == 0 ? rest
                    : startYaw + (rest - startYaw) * smooth(progress(1));
            if (continuing && age - started >= PonyHoofCadence.TRANSITION_TICKS) {
                offset = (offset + step) % length;
                if (previous != null) sourceOffset = (sourceOffset + step * strideRatio) % sourceLength;
            }
            age = tick;
            if (!incoming) {
                // 横移刚停下时，原版身体还朝侧方。等视线转动后再交还原版。
                boolean hold = "idle".equals(next) && (PonyHoofCadence.walking(action) || "idle".equals(action));
                String resting = hold || "sneaking".equals(next) ? next : null;
                if (!java.util.Objects.equals(action, resting)) {
                    changed = tick;
                    startYaw = Mth.wrapDegrees(yaw);
                    targetYaw = 0;
                    duration = 5;
                }
                action = resting;
                previous = null;
                return;
            }
            if (!next.equals(action) || target != targetYaw) {
                changed = tick;
                startYaw = target + Mth.wrapDegrees(yaw - target);
                targetYaw = target;
                duration = 5 * Math.max(1, Math.abs(target - startYaw) / 55);
                if (!continuing) started = tick;
                previous = continuing && tick - started >= PonyHoofCadence.TRANSITION_TICKS ? action : null;
                sourceLength = length;
                strideRatio = previous == null ? 1
                        : PonyHoofCadence.strideTicks(previous) / PonyHoofCadence.strideTicks(next);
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
                step = Math.max(speed, .74) * ((1 - weight) / strideRatio + weight);
            }
        }

        float progress(float partial) { return Math.min(1, (age - changed + partial) / duration); }
        float angle(float partial) { return startYaw + (targetYaw - startYaw) * smooth(progress(partial)); }

        double phase(float partial) {
            return age - started < PonyHoofCadence.TRANSITION_TICKS ? Double.NaN : (offset + step * partial) % length;
        }
    }
}
