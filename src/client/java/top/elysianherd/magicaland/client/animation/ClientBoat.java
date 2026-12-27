package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.BoatSplash;
import top.elysianherd.magicaland.network.NetworkHandler;

public final class ClientBoat {
    private static final Map<BoatEntity, Session> STATES = new WeakHashMap<>();

    private ClientBoat() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientBoat::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> STATES.clear());
    }

    private record Session(int first, int second, boolean pair, BoatMotion motion) {}

    private static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            STATES.clear();
            return;
        }
        if (client.isPaused()) return;
        STATES.keySet().removeIf(b -> b.isRemoved() || b.getWorld() != client.world || !b.hasPassengers());
        for (var player : client.world.getPlayers()) {
            if (!(player.getVehicle() instanceof BoatEntity boat)) continue;
            // 首位乘客可能是生物，选择第一名玩家推进整艘船。
            if (boat.getFirstPassenger() != player && boat.getFirstPassenger() instanceof AbstractClientPlayerEntity) continue;
            BoatSplash.tick(boat, frame(boat, 1));
        }
    }

    private static boolean pony(MinecraftClient client, Entity entity) {
        if (!(entity instanceof AbstractClientPlayerEntity player) || !player.isAlive()
                || player.isRemoved() || player.isSpectator() || player.isSleeping()) return false;
        return player.getUuid().equals(client.player.getUuid()) ? ModelManager.getAppliedModel() != null
                : NetworkHandler.serverHasMod && ClientNetworkHandler.remoteModels.get(player.getUuid()) != null;
    }

    public static BoatMotion.Frame frame(AbstractClientPlayerEntity player, float partial) {
        if (!(player.getVehicle() instanceof BoatEntity boat)) return null;
        return frame(boat, player, partial);
    }

    public static BoatMotion.Frame frame(BoatEntity boat, float partial) {
        return frame(boat, null, partial);
    }

    private static BoatMotion.Frame frame(BoatEntity boat, AbstractClientPlayerEntity player, float partial) {
        var client = MinecraftClient.getInstance();
        if (boat == null || boat.isRemoved() || client.player == null || boat.getWorld() != client.world
                || !Config.getInstance().replacePlayerModel) return null;
        var riders = boat.getPassengerList();
        if (riders.isEmpty()) return null;
        var a = riders.get(0);
        var b = riders.size() > 1 ? riders.get(1) : null;
        boolean front = pony(client, a), back = pony(client, b);
        if (!front && !back) {
            STATES.remove(boat);
            return null;
        }
        if (player != null && !(player == a && front || player == b && back)) return null;
        boolean solo = b == null && !(boat instanceof ChestBoatEntity);
        boolean raft = boat.getVariant() == BoatEntity.Type.BAMBOO;
        int second = b == null ? -1 : b.getId();
        var session = STATES.get(boat);
        if (session == null || session.first != a.getId() || session.second != second
                || session.pair != (front && back) || session.motion.raft() != raft) {
            session = new Session(a.getId(), second, front && back, new BoatMotion(boat.getUuid(), raft));
            STATES.put(boat, session);
        }
        int seat = solo ? 0 : (player == null ? front : player == a) ? 1 : 2;
        var motion = session.motion;
        if (motion.sampled(boat.age)) return motion.frame(seat, partial);
        boolean relaxed = !busy(a) && !busy(b);
        double dx = boat.getX() - boat.lastRenderX, dz = boat.getZ() - boat.lastRenderZ;
        motion.tick(boat.age, client.world.getTime(), boat.prevYaw, boat.getYaw(), dx, dz,
                boat.isPaddleMoving(0), boat.isPaddleMoving(1), boat.horizontalCollision, solo, session.pair,
                solo && relaxed && openWater(boat), relaxed);
        return motion.frame(seat, partial);
    }

    private static boolean busy(Entity entity) {
        return entity instanceof AbstractClientPlayerEntity p && (p.isUsingItem() || p.handSwinging || p.hurtTime > 0);
    }

    private static boolean openWater(BoatEntity boat) {
        if (boat.getVariant() == BoatEntity.Type.BAMBOO || !boat.isTouchingWater() || boat.isSubmergedInWater()) return false;
        // 左前蹄伸到船舷外，停靠岸边时先确认落点有水。
        double theta = Math.toRadians(boat.getYaw());
        double dx = Math.cos(theta) - .9 * Math.sin(theta), dz = Math.sin(theta) + .9 * Math.cos(theta);
        var pos = BlockPos.ofFloored(boat.getX() + dx, boat.getY(), boat.getZ() + dz);
        return boat.getWorld().getFluidState(pos).isIn(FluidTags.WATER);
    }
}
