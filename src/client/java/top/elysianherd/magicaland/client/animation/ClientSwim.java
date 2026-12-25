package top.elysianherd.magicaland.client.animation;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;

public final class ClientSwim {
    private static final Map<AbstractClientPlayer, ClientSwim> STATES = new IdentityHashMap<>();
    private final SwimMotion motion;
    private int tick, mouthTick = -10;
    private boolean dived;
    private Vec3 mouth, facing;

    private ClientSwim(AbstractClientPlayer player) {
        motion = new SwimMotion(player.getUUID().getLeastSignificantBits() ^ player.level().getGameTime());
    }

    public static void register() {
        ClientEvents.onTick(ClientSwim::update);
        ClientEvents.onDisconnect(client -> STATES.clear());
    }

    public static boolean active(AbstractClientPlayer p) { return STATES.containsKey(p); }

    static void damage(AbstractClientPlayer p, boolean drowning) {
        var state = STATES.get(p);
        if (state != null) state.motion.breath.damage(drowning, p.getHealth());
    }

    static boolean recoiling(AbstractClientPlayer p) {
        var state = STATES.get(p);
        return state != null && state.motion.breath.recoiling();
    }

    public static SwimMotion.Frame frame(AbstractClientPlayer p, float partial) {
        var state = STATES.get(p);
        return state == null ? null : state.motion.frame(partial);
    }

    public static float bodyYaw(AbstractClientPlayer p, float partial, float fallback) {
        var state = STATES.get(p);
        return state == null ? fallback : state.motion.yaw(partial);
    }

    private static void update(Minecraft client) {
        if (client.level == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            STATES.clear();
            return;
        }
        if (client.isPaused()) return;
        STATES.keySet().removeIf(p -> p.isRemoved() || p.level() != client.level || client.level.getPlayerByUUID(p.getUUID()) != p);
        for (var p : client.level.players()) {
            var state = STATES.get(p);
            boolean local = p == client.player;
            if (state != null && (p.tickCount != state.tick + 1 || p.distanceToSqr(p.xo, p.yo, p.zo) > 16)) {
                STATES.remove(p);
                state = null;
            }
            boolean wet = p.isInWater();
            boolean leftWater = !wet && (state == null || p.getAbilities().flying);
            if (leftWater || !p.isAlive() || p.isSpectator() || p.isRemoved()
                    || p.isPassenger() || p.isSleeping() || p.isInLava() || p.isFallFlying() || p.isAutoSpinAttack()
                    || p.onClimbable() || !EmoteClient.action(p).isEmpty()
                    || !local && !ClientNetworkHandler.remoteModels.containsKey(p.getUUID())) {
                if (state != null) STATES.remove(p);
                continue;
            }
            float depth = depth(p);
            boolean fast = wet && p.isSwimming();
            float clearance = p.onGround() || depth < -.34f ? 0 : (float) ClientAirMotion.clearance(p, 2);
            if (!inWater(depth, clearance, p.onGround(), state != null, fast)) {
                STATES.remove(p);
                continue;
            }
            if (state == null) STATES.put(p, state = new ClientSwim(p));
            state.observe(client, p, local, fast, depth, clearance);
        }
    }

    // 按住跳跃时脚会短暂离水，仍在同一水柱上才延续踩水。
    static boolean inWater(float depth, float clearance, boolean grounded, boolean continuing, boolean fast) {
        return depth >= (continuing && !grounded ? -.34f : .001f)
                && (fast || depth + clearance >= (continuing ? 1.06f : 1.2f));
    }

    private static float depth(AbstractClientPlayer player) {
        var level = player.level();
        var pos = new BlockPos.MutableBlockPos();
        int x = player.getBlockX(), z = player.getBlockZ(), feet = player.getBlockY();
        double surface = Double.NEGATIVE_INFINITY;
        for (int y = feet - 1; y <= feet + 3; y++) {
            pos.set(x, y, z);
            var fluid = level.getFluidState(pos);
            if (!fluid.is(FluidTags.WATER)) {
                if (y >= feet) break;
                continue;
            }
            surface = y + fluid.getHeight(level, pos);
        }
        return (float) (surface - player.getY());
    }

    private void observe(Minecraft client, AbstractClientPlayer p, boolean local, boolean fast, float depth, float clearance) {
        tick = p.tickCount;
        float yaw = local ? p.getYRot() : p.yHeadRot;
        float forward = p.zza, left = p.xxa;
        float dy = (float) (p.getY() - p.yo);
        if (!local) {
            double dx = p.getX() - p.xo, dz = p.getZ() - p.zo, a = Math.toRadians(yaw);
            double distance = Math.hypot(dx, dz);
            double rate = distance < .012 ? 0 : 1 / Math.max(.087, distance);
            forward = (float) ((dz * Math.cos(a) - dx * Math.sin(a)) * rate);
            left = (float) ((dx * Math.cos(a) + dz * Math.sin(a)) * rate);
            if (Math.abs(left) < .12) left = 0;
            if (Math.abs(forward) < .12) forward = 0;
        }
        forward = Math.clamp(forward, -1f, 1f);
        left = Math.clamp(left, -1f, 1f);
        boolean holding = local ? client.options.keyJump.isDown() : depth < .78f;
        float air = p.getAirSupply() / (float) Math.max(1, p.getMaxAirSupply());
        motion.tick(yaw, p.yBodyRotO, p.getXRot(), forward, left, depth, clearance, dy, fast, holding,
                p.isEyeInFluid(FluidTags.WATER), air);
        motion.breath.observeHealth(p.getHealth());
        if (depth > 2.12f) dived = true;
        boolean crest = dived && depth < 1.3f && dy > .04f;
        if (depth < 1.3f) dived = false;
        if (p.isInvisible() || p.isInvisibleTo(client.player) || p.distanceToSqr(client.player) > 1024
                || client.options.particles().get() == ParticleStatus.MINIMAL) return;
        if (crest) {
            double a = Math.toRadians(yaw);
            for (int s = -1; s <= 1; s += 2) {
                double x = s * .35 * Math.cos(a) - .23 * Math.sin(a);
                double z = s * .35 * Math.sin(a) + .23 * Math.cos(a);
                p.level().addParticle(ParticleTypes.SPLASH, p.getX() + x, p.getY() + depth, p.getZ() + z, x * .1, .08, z * .1);
            }
        }
        int count = motion.breath.bubbles(client.options.particles().get() == ParticleStatus.DECREASED);
        if (count > 0) exhale(p, count);
        if (fast && tick % 3 == 0 && p.isUnderWater()) {
            Vec3 wake = p.position().add(0, .27, 0).subtract(p.getLookAngle().scale(.64));
            p.level().addParticle(ParticleTypes.BUBBLE, wake.x, wake.y, wake.z, 0, .02, 0);
        }
    }

    private void exhale(AbstractClientPlayer p, int count) {
        boolean tracked = mouth != null && tick - mouthTick <= 2;
        Vec3 forward = tracked ? facing : p.getLookAngle();
        Vec3 origin = tracked ? p.position().add(mouth)
                : p.getEyePosition().add(forward.scale(.52)).add(0, -.22, 0);
        if (!p.level().getFluidState(BlockPos.containing(origin)).is(FluidTags.WATER)) return;
        var random = ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            double x = random.nextDouble(-.18, .18), z = random.nextDouble(-.18, .18);
            double speed = random.nextDouble(.15, .42);
            p.level().addParticle(ParticleTypes.BUBBLE, origin.x + x * .26, origin.y + random.nextDouble(-.04, .04),
                    origin.z + z * .26, forward.x * speed + x, forward.y * speed + random.nextDouble(.13, .39),
                    forward.z * speed + z);
        }
    }

    public static void mouth(AbstractClientPlayer p, Matrix4f entity, Matrix4f head) {
        var state = STATES.get(p);
        if (state == null || !state.motion.breath.recoiling()) return;
        var local = new Matrix4f(entity).invert().mul(head);
        var pos = local.transformPosition(new Vector3f(0, 22.05f / 16, -11.5f / 16));
        var axis = local.transformDirection(new Vector3f(0, 0, -1)).normalize();
        if (pos.isFinite() && axis.isFinite()) {
            state.mouth = new Vec3(pos.x, pos.y, pos.z);
            state.facing = new Vec3(axis.x, axis.y, axis.z);
            state.mouthTick = state.tick;
        }
    }
}
