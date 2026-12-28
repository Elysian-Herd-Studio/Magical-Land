package top.elysianherd.magicaland.client.render;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.MathHelper;
import top.elysianherd.magicaland.client.animation.ClientAetherFlight;
import top.elysianherd.magicaland.client.animation.ClientSwim;
import top.elysianherd.magicaland.client.animation.ClientWingFlight;
import top.elysianherd.magicaland.client.animation.PonyDirectionalGait;
import top.elysianherd.magicaland.client.emote.EmoteClient;

import java.util.Map;
import java.util.WeakHashMap;

/** 只计算模型朝向，不修改玩家视角和移动方向。 */
public final class PonyBodyYaw {
    private static final Map<AbstractClientPlayerEntity, Follow> FOLLOW = new WeakHashMap<>();

    private PonyBodyYaw() {}

    static void clear() { FOLLOW.clear(); }

    static void tick(AbstractClientPlayerEntity player, boolean ground) {
        if (!ground) {
            FOLLOW.remove(player);
            return;
        }
        UseAction use = player.isUsingItem() ? player.getActiveItem().getUseAction() : UseAction.NONE;
        double dx = player.getX() - player.prevX, dz = player.getZ() - player.prevZ;
        boolean following = shouldFollow(use, dx, dz);
        var follow = FOLLOW.get(player);
        if (follow == null) {
            if (!following) return;
            follow = new Follow();
            FOLLOW.put(player, follow);
        }
        follow.update(player.age, player.prevBodyYaw, player.bodyYaw, player.headYaw, dx, dz, following);
        if (!following && follow.done()) FOLLOW.remove(player);
    }

    public static boolean worldPose() { return HornAuraPass.isWorld() && PonyGuiGaze.current() == null; }

    static boolean shouldFollow(UseAction use, double dx, double dz) {
        double distanceSquared = dx * dx + dz * dz;
        return (use == UseAction.EAT || use == UseAction.DRINK) && distanceSquared > 1e-5 && distanceSquared < .25;
    }

    static boolean tracking(AbstractClientPlayerEntity player) { return FOLLOW.containsKey(player); }

    static final class Follow {
        private int last = Integer.MIN_VALUE;
        private float previous, offset, target;

        void update(int tick, float before, float body, float head, double dx, double dz, boolean following) {
            boolean fresh = (long) tick - last != 1;
            last = tick;
            previous = fresh ? 0 : offset;
            if (!following) {
                float turn = MathHelper.wrapDegrees(body - before);
                float remaining = previous - turn;
                float decay = previous * .70f;
                // 原版重新接管转向时，只补上身体尚未转完的角度。
                offset = previous * remaining <= 0 || Math.abs(previous) < .4f ? 0
                        : Math.abs(remaining) < Math.abs(decay) ? remaining : decay;
                target = body + offset;
                return;
            }
            // 吃喝减速后原版可能忽略整步位移。以实际行进方向为准，倒退时保留朝前的身体。
            float path = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float turn = MathHelper.wrapDegrees(path - head);
            if (Math.abs(turn) > 95) turn = MathHelper.wrapDegrees(turn + 180);
            float from = before + previous;
            float delta = fresh ? 0 : MathHelper.wrapDegrees(target - from);
            float yaw = from + MathHelper.clamp(delta * .53f, -22, 22);
            offset = MathHelper.wrapDegrees(head - body)
                    + MathHelper.clamp(MathHelper.wrapDegrees(yaw - head), -50, 50);
            offset = MathHelper.wrapDegrees(offset);
            target = head + MathHelper.clamp(turn, -50, 50);
        }

        float sample(float partial) { return MathHelper.lerp(partial, previous, offset); }

        boolean done() { return previous == 0 && offset == 0; }
    }

    public static boolean hasLivingMount(LivingEntity rider) {
        return rider.hasVehicle() && rider.getVehicle() instanceof LivingEntity;
    }

    public static float sample(LivingEntity rider, float partialTick) {
        float own = MathHelper.lerpAngleDegrees(partialTick, rider.prevBodyYaw, rider.bodyYaw);
        if (!hasLivingMount(rider)) {
            if (worldPose() && rider instanceof AbstractClientPlayerEntity player) {
                if (ClientSwim.active(player)) return ClientSwim.bodyYaw(player, partialTick, own);
                var flight = ClientWingFlight.frame(player, partialTick);
                if (flight != null) return flight.yaw();
                var wingless = ClientAetherFlight.frame(player, partialTick);
                if (wingless != null) return wingless.yaw();
                var follow = FOLLOW.get(player);
                if (follow != null && follow.last == player.age) own += follow.sample(partialTick);
                float gait = PonyDirectionalGait.bodyYaw(player, partialTick, own);
                return EmoteClient.bodyYaw(player, partialTick, ShieldMotion.yaw(player, partialTick, gait));
            }
            return own;
        }
        LivingEntity mount = (LivingEntity) rider.getVehicle();
        float body = MathHelper.lerpAngleDegrees(partialTick, mount.prevBodyYaw, mount.bodyYaw);
        float head = MathHelper.lerpAngleDegrees(partialTick, rider.prevHeadYaw, rider.headYaw);
        return Float.isFinite(body) && Float.isFinite(head) ? mounted(body, head) : own;
    }

    static float mounted(float mountBodyYaw, float riderHeadYaw) {
        float relative = MathHelper.clamp(MathHelper.wrapDegrees(riderHeadYaw - mountBodyYaw), -85, 85);
        float body = riderHeadYaw - relative;
        if (relative * relative > 2500) body += relative * .2f;
        return body;
    }
}
