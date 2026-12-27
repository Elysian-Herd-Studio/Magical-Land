package top.elysianherd.magicaland.client.render;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import top.elysianherd.magicaland.animation.AirAction;
import top.elysianherd.magicaland.client.animation.ClientAirMotion;
import top.elysianherd.magicaland.client.sound.PonyHoofCadence;
import java.util.Map;
import java.util.WeakHashMap;

import static java.lang.Math.*;
import static top.elysianherd.magicaland.client.render.ShieldStride.*;
import static top.elysianherd.magicaland.client.render.PonyHeldItems.Grip.GUARD;

/** 仅跟踪地面举盾的玩家。朝向和落蹄点按客户端 tick 推进，同帧多次渲染只采样。 */
public final class ShieldMotion {
    private static final Map<AbstractClientPlayerEntity, ShieldMotion> ACTIVE = new WeakHashMap<>();
    private final boolean wings, left;
    private final ShieldStride stride;
    private int contacts;
    private int age, hit = Integer.MIN_VALUE;
    private double time = .27, previousTime = .27;
    private double support, previousSupport;
    private double yaw, previousYaw, look, previousLook, eye, previousEye;
    private ShieldStride.Step before, after, launch;
    private AirAction landing;
    private double landed;

    record Frame(AbstractClientPlayerEntity player, ItemStack stack, boolean left, boolean wings,
                 double open, double sweep, double settle, double impact, double rise, double pitch) {
        boolean covers(String bone) {
            return wings && (left ? "LClosedWing".equals(bone) || "LOpendWing".equals(bone)
                    : "RClosedWing".equals(bone) || "ROpendWing".equals(bone));
        }
    }

    record Sample(Frame main, Frame off, ShieldPose pose) {
        Frame wingPlate(String bone) {
            if (!bone.endsWith("Wing") && !bone.endsWith("Wing01")) return null;
            boolean left = bone.startsWith("L");
            return main != null && main.left() == left ? main : off != null && off.left() == left ? off : null;
        }

        boolean covers(String bone) {
            return main != null && main.covers(bone) || off != null && off.covers(bone);
        }
    }

    private ShieldMotion(boolean wings, boolean left, AbstractClientPlayerEntity p) {
        this.wings = wings;
        this.left = left;
        stride = new ShieldStride(wings);
        support = p.isOnGround() ? 1 : 0;
        age = p.age - 1;
        yaw = p.prevHeadYaw;
        stride.reset(p.prevX * 16 * sign(), -p.prevZ * 16, yaw * sign());
        after = stride.sample();
    }

    private int sign() { return left ? 1 : -1; }

    static void forget(AbstractClientPlayerEntity player) { ACTIVE.remove(player); }
    static void clear() { ACTIVE.clear(); }

    static boolean lowering(AbstractClientPlayerEntity player, boolean left, boolean wings) {
        var state = ACTIVE.get(player);
        return state != null && state.left == left && state.wings == wings && state.time < 3.36;
    }

    public static void blocked(AbstractClientPlayerEntity player) {
        var state = ACTIVE.get(player);
        if (state != null) state.hit = player.age;
    }

    /** -1 使用普通步态，0 表示本 tick 防守步没有落蹄。 */
    public static int hoofContacts(AbstractClientPlayerEntity player) {
        var state = ACTIVE.get(player);
        if (state == null || state.age != player.age || state.support < 1 || ClientAirMotion.touchingDown(player)
                || state.time < .85 || state.time > 2.61) return -1;
        int mask = 0;
        if ((state.contacts & (state.left ? 1 : 2)) != 0)
            mask |= PonyHoofCadence.RIGHT_FRONT | PonyHoofCadence.LEFT_HIND;
        if ((state.contacts & (state.left ? 2 : 1)) != 0)
            mask |= PonyHoofCadence.LEFT_FRONT | PonyHoofCadence.RIGHT_HIND;
        return mask;
    }

    static void tick(AbstractClientPlayerEntity player, PonyHeldItems.Frame held) {
        var state = ACTIVE.get(player);
        boolean main = held.mainGrip() == GUARD, off = held.offGrip() == GUARD;
        boolean using = player.isUsingItem();
        boolean primary = player.getActiveHand() == Hand.MAIN_HAND;
        if (!held.ground() || (!main && !off) || using && !(primary ? main : off)) {
            if (state != null) ACTIVE.remove(player);
            return;
        }
        boolean left = using ? primary == held.mainLeft() : state != null && state.left;
        if (!using && (state == null || state.age != player.age - 1 || state.wings != held.wings()
                || !(left == held.mainLeft() ? main : off))) {
            if (state != null) ACTIVE.remove(player);
            return;
        }
        if (state == null || state.wings != held.wings() || state.left != left || state.age != player.age - 1) {
            state = new ShieldMotion(held.wings(), left, player);
            ACTIVE.put(player, state);
        }
        state.update(player, using);
        if (!using && state.previousTime == state.time) ACTIVE.remove(player);
    }

    private void update(AbstractClientPlayerEntity p, boolean using) {
        age = p.age;
        if (!using && time == 1.35) time = 2.48;
        if (using && time == 2.48) time = 1.35;
        previousTime = time;
        if (time < 2) time = max(.27, min(1.35, time + (using ? .089 : -.081)));
        else time = max(2.48, min(3.44, time + (using ? -.089 : .078)));

        previousYaw = yaw;
        previousLook = look;
        previousEye = eye;
        double delta = wrap(p.headYaw - yaw);
        double turn = wrap(p.headYaw - p.prevHeadYaw);
        double direction = clamp((delta + turn * .5) / 5, 1);
        eye = lerp(eye, direction * (.44 + .135 * min(1, abs(turn) / 4)), .78);
        look = lerp(look, direction * (5 + min(2.4, abs(turn) * .58)), .41);
        yaw += clamp(wrap(p.prevHeadYaw - yaw) * .55, 12);
        yaw += wrap(p.headYaw - yaw) - clamp(wrap(p.headYaw - yaw), 24);
        previousSupport = support;
        support = max(0, min(1, support + (p.isOnGround() ? .34 : -.34)));
        before = after;
        var air = ClientAirMotion.frame(p, 0);
        double start = -1, end = -1;
        if (air != null && !air.action().grounded()) {
            landing = null;
            if (!air.action().drop()) {
                if (launch == null || air.time() == 0) launch = before;
                start = air.time() / 20;
                end = ClientAirMotion.frame(p, 1).time() / 20;
            } else launch = null;
        } else {
            launch = null;
            if (air != null) {
                landing = air.action();
                landed = age - air.time();
            } else if (age - landed >= 10) landing = null;
        }
        double x = p.getX(), z = p.getZ();
        if (time < .85 || time > 2.61 || abs(yaw - previousYaw) > 20
                || hypot(x - p.prevX, z - p.prevZ) > .27) {
            stride.reset(x * 16 * sign(), -z * 16, yaw * sign());
        } else {
            for (int i = 1; i <= SUBSTEPS; i++) {
                double t = (double) i / SUBSTEPS;
                stride.advance(lerp(p.prevX, x, t) * 16 * sign(), -lerp(p.prevZ, z, t) * 16,
                        lerp(previousYaw, yaw, t) * sign(), lerp(start, end, t));
            }
        }
        contacts = stride.takeContacts();
        if (start >= 0 || landing != null && age - landed < 2) contacts = 0;
        after = stride.sample();
    }

    private ShieldJump jump(AbstractClientPlayerEntity player, float partial) {
        var air = ClientAirMotion.frame(player, partial);
        if (air == null && landing != null) return ShieldJump.landing(landing, age + partial - landed);
        return ShieldJump.sample(air, launch);
    }

    private double time(double t) { return lerp(previousTime, time, t); }

    public static double jumpWeight(AbstractClientPlayerEntity player, float partial) {
        var state = ACTIVE.get(player);
        return state == null ? 0 : ShieldPose.weight(state.time(partial));
    }

    static float yaw(AbstractClientPlayerEntity player, float partial, float ordinary) {
        var state = ACTIVE.get(player);
        if (state == null || state.age != player.age) return ordinary;
        double delta = wrap(lerp(state.previousYaw, state.yaw, partial) - ordinary);
        return (float) (ordinary + ShieldPose.weight(state.time(partial)) * delta);
    }

    static Sample sample(PonyHeldItems.Frame held, float partial, boolean animate) {
        boolean main = held.mainGrip().shield(), off = held.offGrip().shield();
        if (!main && !off) return null;
        var p = held.player();
        var state = animate && held.canGuard() ? ACTIVE.get(p) : null;
        ShieldPose pose = null;
        if (state != null && state.age == p.age && state.wings == held.wings()
                && (state.left == held.mainLeft() ? main : off)) {
            double t = state.time(partial);
            if (ShieldPose.weight(t) > 0) {
                double tick = p.age + (double) partial;
                pose = new ShieldPose(state.wings, state.left, t, (tick - state.hit) / 20 + 1.417,
                        sin(tick * PI / 40), lerp(state.previousLook, state.look, partial),
                        lerp(state.previousEye, state.eye, partial), lerp(p.prevPitch, p.getPitch(), partial),
                        state.before, state.after, partial, smooth(lerp(state.previousSupport, state.support, partial)),
                        state.jump(p, partial));
            }
        }
        return new Sample(main ? shield(held, held.main(), held.mainLeft(), pose) : null,
                off ? shield(held, held.off(), !held.mainLeft(), pose) : null, pose);
    }

    private static Frame shield(PonyHeldItems.Frame held, ItemStack stack, boolean left, ShieldPose pose) {
        if (pose != null && pose.left == left) return pose.shield(held.player(), stack);
        return new Frame(held.player(), stack, left, held.wings(), 0, 0, 0, 0, 0, 0);
    }
}
