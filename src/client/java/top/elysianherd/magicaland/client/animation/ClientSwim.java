package top.elysianherd.magicaland.client.animation;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;

public final class ClientSwim {
    private static final Map<AbstractClientPlayerEntity, ClientSwim> STATES = new IdentityHashMap<>();
    private final SwimMotion motion;
    private int tick, mouthTick = -10;
    private boolean dived;
    private Vec3d mouth, facing;

    private ClientSwim(AbstractClientPlayerEntity player) {
        motion = new SwimMotion(player.getUuid().getLeastSignificantBits() ^ player.getWorld().getTime());
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientSwim::update);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> STATES.clear());
    }

    public static boolean active(AbstractClientPlayerEntity p) { return STATES.containsKey(p); }

    public static boolean blocksFlight(AbstractClientPlayerEntity p) { return p.isTouchingWater() || active(p); }

    static void damage(AbstractClientPlayerEntity p, boolean drowning) {
        var state = STATES.get(p);
        if (state != null) state.motion.breath.damage(drowning, p.getHealth());
    }

    static boolean recoiling(AbstractClientPlayerEntity p) {
        var state = STATES.get(p);
        return state != null && state.motion.breath.recoiling();
    }

    public static SwimMotion.Frame frame(AbstractClientPlayerEntity p, float partial) {
        var state = STATES.get(p);
        return state == null ? null : state.motion.frame(partial);
    }

    public static float bodyYaw(AbstractClientPlayerEntity p, float partial, float fallback) {
        var state = STATES.get(p);
        return state == null ? fallback : state.motion.yaw(partial);
    }

    private static void update(MinecraftClient client) {
        if (client.world == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            STATES.clear();
            return;
        }
        if (client.isPaused()) return;
        STATES.keySet().removeIf(p -> p.isRemoved() || p.getWorld() != client.world || client.world.getPlayerByUuid(p.getUuid()) != p);
        for (var p : client.world.getPlayers()) {
            var state = STATES.get(p);
            boolean local = p == client.player;
            if (state != null && (p.age != state.tick + 1 || p.squaredDistanceTo(p.prevX, p.prevY, p.prevZ) > 16)) {
                STATES.remove(p);
                state = null;
            }
            boolean wet = p.isTouchingWater();
            boolean leftWater = !wet && (state == null || p.getAbilities().flying);
            if (leftWater || !p.isAlive() || p.isSpectator() || p.isRemoved()
                    || p.hasVehicle() || p.isSleeping() || p.isInLava() || p.isFallFlying() || p.isUsingRiptide()
                    || p.isClimbing() || !EmoteClient.action(p).isEmpty()
                    || !local && !ClientNetworkHandler.remoteModels.containsKey(p.getUuid())) {
                if (state != null) STATES.remove(p);
                continue;
            }
            float depth = depth(p);
            boolean fast = wet && p.isSwimming();
            float clearance = p.isOnGround() || depth < -.34f ? 0 : (float) ClientAirMotion.clearance(p, 2);
            if (!inWater(depth, clearance, p.isOnGround(), state != null, fast)) {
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

    private static float depth(AbstractClientPlayerEntity player) {
        var level = player.getWorld();
        var pos = new BlockPos.Mutable();
        int x = player.getBlockX(), z = player.getBlockZ(), feet = player.getBlockY();
        double surface = Double.NEGATIVE_INFINITY;
        for (int y = feet - 1; y <= feet + 3; y++) {
            pos.set(x, y, z);
            var fluid = level.getFluidState(pos);
            if (!fluid.isIn(FluidTags.WATER)) {
                if (y >= feet) break;
                continue;
            }
            surface = y + fluid.getHeight(level, pos);
        }
        return (float) (surface - player.getY());
    }

    private void observe(MinecraftClient client, AbstractClientPlayerEntity p, boolean local, boolean fast, float depth, float clearance) {
        tick = p.age;
        float yaw = local ? p.getYaw() : p.headYaw;
        float forward = p.forwardSpeed, left = p.sidewaysSpeed;
        float dy = (float) (p.getY() - p.prevY);
        if (!local) {
            double dx = p.getX() - p.prevX, dz = p.getZ() - p.prevZ, a = Math.toRadians(yaw);
            double distance = Math.hypot(dx, dz);
            double rate = distance < .012 ? 0 : 1 / Math.max(.087, distance);
            forward = (float) ((dz * Math.cos(a) - dx * Math.sin(a)) * rate);
            left = (float) ((dx * Math.cos(a) + dz * Math.sin(a)) * rate);
            if (Math.abs(left) < .12) left = 0;
            if (Math.abs(forward) < .12) forward = 0;
        }
        forward = MathHelper.clamp(forward, -1f, 1f);
        left = MathHelper.clamp(left, -1f, 1f);
        boolean holding = local ? client.options.jumpKey.isPressed() : depth < .78f;
        float air = p.getAir() / (float) Math.max(1, p.getMaxAir());
        motion.tick(yaw, p.prevBodyYaw, p.getPitch(), forward, left, depth, clearance, dy, fast, holding,
                p.isSubmergedIn(FluidTags.WATER), air);
        motion.breath.observeHealth(p.getHealth());
        if (depth > 2.12f) dived = true;
        boolean crest = dived && depth < 1.3f && dy > .04f;
        if (depth < 1.3f) dived = false;
        if (p.isInvisible() || p.isInvisibleTo(client.player) || p.squaredDistanceTo(client.player) > 1024
                || client.options.getParticles().getValue() == ParticlesMode.MINIMAL) return;
        if (crest) {
            double a = Math.toRadians(yaw);
            for (int s = -1; s <= 1; s += 2) {
                double x = s * .35 * Math.cos(a) - .23 * Math.sin(a);
                double z = s * .35 * Math.sin(a) + .23 * Math.cos(a);
                p.getWorld().addParticle(ParticleTypes.SPLASH, p.getX() + x, p.getY() + depth, p.getZ() + z, x * .1, .08, z * .1);
            }
        }
        int count = motion.breath.bubbles(client.options.getParticles().getValue() == ParticlesMode.DECREASED);
        if (count > 0) exhale(p, count);
        if (fast && tick % 3 == 0 && p.isSubmergedInWater()) {
            Vec3d wake = p.getPos().add(0, .27, 0).subtract(p.getRotationVector().multiply(.64));
            p.getWorld().addParticle(ParticleTypes.BUBBLE, wake.x, wake.y, wake.z, 0, .02, 0);
        }
    }

    private void exhale(AbstractClientPlayerEntity p, int count) {
        boolean tracked = mouth != null && tick - mouthTick <= 2;
        Vec3d forward = tracked ? facing : p.getRotationVector();
        Vec3d origin = tracked ? p.getPos().add(mouth)
                : p.getEyePos().add(forward.multiply(.52)).add(0, -.22, 0);
        if (!p.getWorld().getFluidState(BlockPos.ofFloored(origin)).isIn(FluidTags.WATER)) return;
        var random = ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            double x = random.nextDouble(-.18, .18), z = random.nextDouble(-.18, .18);
            double speed = random.nextDouble(.15, .42);
            p.getWorld().addParticle(ParticleTypes.BUBBLE, origin.x + x * .26, origin.y + random.nextDouble(-.04, .04),
                    origin.z + z * .26, forward.x * speed + x, forward.y * speed + random.nextDouble(.13, .39),
                    forward.z * speed + z);
        }
    }

    public static void mouth(AbstractClientPlayerEntity p, Matrix4f entity, Matrix4f head) {
        var state = STATES.get(p);
        if (state == null || !state.motion.breath.recoiling()) return;
        var local = new Matrix4f(entity).invert().mul(head);
        var pos = local.transformPosition(new Vector3f(0, 22.05f / 16, -11.5f / 16));
        var axis = local.transformDirection(new Vector3f(0, 0, -1)).normalize();
        if (pos.isFinite() && axis.isFinite()) {
            state.mouth = new Vec3d(pos.x, pos.y, pos.z);
            state.facing = new Vec3d(axis.x, axis.y, axis.z);
            state.mouthTick = state.tick;
        }
    }
}
