package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.MinecartTransform;

public final class ClientMinecart {
    private static final Map<AbstractClientPlayer, MinecartMotion> STATES = new WeakHashMap<>();

    private ClientMinecart() {}

    public static void register() {
        ClientEvents.onTick(ClientMinecart::tick);
        ClientEvents.onDisconnect(client -> STATES.clear());
    }

    private static void tick(Minecraft client) {
        if (client.level == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            STATES.clear();
            return;
        }
        if (client.isPaused()) return;
        STATES.keySet().removeIf(p -> p.isRemoved() || p.level() != client.level
                || !(p.getVehicle() instanceof AbstractMinecart));
        for (var player : client.level.players()) {
            if (!(player.getVehicle() instanceof AbstractMinecart cart)) continue;
            if (cart.isRemoved() || !player.isAlive() || player.isSpectator() || player.isSleeping()
                    || player != client.player && !ClientNetworkHandler.remoteModels.containsKey(player.getUUID())) {
                STATES.remove(player);
                continue;
            }
            update(player, cart, MinecartTransform.sample(cart, 1));
        }
    }

    public static MinecartMotion.Frame frame(AbstractClientPlayer player, float partial, MinecartTransform transform) {
        var cart = (AbstractMinecart) player.getVehicle();
        var state = STATES.get(player);
        if (state == null || state.cartId() != cart.getId()) state = update(player, cart, transform);
        return state.frame(partial);
    }

    private static MinecartMotion update(AbstractClientPlayer player, AbstractMinecart cart, MinecartTransform transform) {
        var state = STATES.get(player);
        if (state == null || state.cartId() != cart.getId()) {
            state = new MinecartMotion(cart.getId(), player.getYRot());
            STATES.put(player, state);
        }
        // 联机矿车的速度包与渲染插值独立，按这一刻实际走过的距离判定。
        double dx = cart.getX() - cart.xOld, dz = cart.getZ() - cart.zOld;
        if (cart.tickCount == 0 || dx * dx + dz * dz > 1.25 * 1.25) dx = dz = 0;
        Track track = scan(cart, transform, dx, dz);
        state.tick(player.tickCount, dx, dz, transform.yaw(), transform.pitch(), track.lowRoof(), track.turn());
        return state;
    }

    private record Track(boolean lowRoof, double turn) {}

    private static Track scan(AbstractMinecart cart, MinecartTransform transform, double dx, double dz) {
        Vec3 rail = cart.getPos(cart.getX(), cart.getY(), cart.getZ());
        if (rail == null) return new Track(blocked(cart, cart.position()), 0);
        double yaw = Math.toRadians(transform.yaw());
        double x = -Math.sin(yaw), z = Math.cos(yaw);
        if (dx * x + dz * z < 0) {
            x = -x;
            z = -z;
        }
        // 前方留八刻低头、四刻看弯，车尾离开后才抬头。
        double speed = Math.min(.5, Math.hypot(dx, dz));
        Track ahead = alongTrack(cart, rail, x, z, .9 + 8 * speed, 4 * speed);
        if (ahead.lowRoof() || blocked(cart, rail) || alongTrack(cart, rail, -x, -z, .9, 0).lowRoof())
            return new Track(true, ahead.turn());
        return ahead;
    }

    private static Track alongTrack(AbstractMinecart cart, Vec3 pos, double dx, double dz, double distance, double look) {
        double x = dx, z = dz, walked = 0, aheadX = 0, aheadZ = 0;
        boolean lowRoof = false;
        for (double remaining = distance; remaining > .001; remaining -= .45) {
            double step = Math.min(.45, remaining);
            Vec3 next = cart.getPosOffs(pos.x, pos.y, pos.z, step);
            if (next == null || (next.x - pos.x) * dx + (next.z - pos.z) * dz <= 0)
                next = cart.getPosOffs(pos.x, pos.y, pos.z, -step);
            if (next == null || (next.x - pos.x) * dx + (next.z - pos.z) * dz <= 0) break;
            dx = next.x - pos.x;
            dz = next.z - pos.z;
            double length = Math.hypot(dx, dz);
            if (length < .001 || length > step + .05) break;
            // 取前视点前后各 0.3 格的弦，兼容两种铺轨方向。
            if (look > .2 && walked < look + .3) {
                double overlap = Math.min(walked + length, look + .3) - Math.max(walked, look - .3);
                if (overlap > 0) {
                    aheadX += dx * overlap / length;
                    aheadZ += dz * overlap / length;
                }
            }
            walked += length;
            lowRoof = lowRoof || blocked(cart, next);
            if (lowRoof && walked >= look + .3) break;
            pos = next;
        }
        double turn = Math.hypot(aheadX, aheadZ) < .35 ? 0
                : Math.toDegrees(Math.atan2(x * aheadZ - z * aheadX, x * aheadX + z * aheadZ));
        return new Track(lowRoof, Math.max(-90, Math.min(90, turn)));
    }

    private static boolean blocked(AbstractMinecart cart, Vec3 pos) {
        var head = new AABB(pos.x - .24, pos.y + 1.65, pos.z - .24, pos.x + .24, pos.y + 2.22, pos.z + .24);
        return cart.level().getBlockCollisions(cart, head).iterator().hasNext();
    }
}
