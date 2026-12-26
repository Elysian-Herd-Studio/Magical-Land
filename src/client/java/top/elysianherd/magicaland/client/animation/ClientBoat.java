package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.BoatSplash;
import top.elysianherd.magicaland.network.NetworkHandler;

public final class ClientBoat {
    private static final Map<Boat, Session> STATES = new WeakHashMap<>();

    private ClientBoat() {}

    public static void register() {
        ClientEvents.onTick(ClientBoat::tick);
        ClientEvents.onDisconnect(client -> STATES.clear());
    }

    private record Session(int first, int second, boolean pair, BoatMotion motion) {}

    private static void tick(Minecraft client) {
        if (client.level == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            STATES.clear();
            return;
        }
        if (client.isPaused()) return;
        STATES.keySet().removeIf(b -> b.isRemoved() || b.level() != client.level || !b.isVehicle());
        for (var player : client.level.players()) {
            if (!(player.getVehicle() instanceof Boat boat)) continue;
            // 首位乘客可能是生物，选择第一名玩家推进整艘船。
            if (boat.getFirstPassenger() != player && boat.getFirstPassenger() instanceof AbstractClientPlayer) continue;
            BoatSplash.tick(boat, frame(boat, 1));
        }
    }

    private static boolean pony(Minecraft client, Entity entity) {
        if (!(entity instanceof AbstractClientPlayer player) || !player.isAlive()
                || player.isRemoved() || player.isSpectator() || player.isSleeping()) return false;
        return player.getUUID().equals(client.player.getUUID()) ? ModelManager.getAppliedModel() != null
                : NetworkHandler.serverHasMod && ClientNetworkHandler.remoteModels.get(player.getUUID()) != null;
    }

    public static BoatMotion.Frame frame(AbstractClientPlayer player, float partial) {
        if (!(player.getVehicle() instanceof Boat boat)) return null;
        return frame(boat, player, partial);
    }

    public static BoatMotion.Frame frame(Boat boat, float partial) {
        return frame(boat, null, partial);
    }

    private static BoatMotion.Frame frame(Boat boat, AbstractClientPlayer player, float partial) {
        var client = Minecraft.getInstance();
        if (boat == null || boat.isRemoved() || client.player == null || boat.level() != client.level
                || !Config.getInstance().replacePlayerModel) return null;
        var riders = boat.getPassengers();
        if (riders.isEmpty()) return null;
        var a = riders.get(0);
        var b = riders.size() > 1 ? riders.get(1) : null;
        boolean front = pony(client, a), back = pony(client, b);
        if (!front && !back) {
            STATES.remove(boat);
            return null;
        }
        if (player != null && !(player == a && front || player == b && back)) return null;
        boolean solo = b == null && !(boat instanceof ChestBoat);
        boolean raft = boat.getVariant().isRaft();
        int second = b == null ? -1 : b.getId();
        var session = STATES.get(boat);
        if (session == null || session.first != a.getId() || session.second != second
                || session.pair != (front && back) || session.motion.raft() != raft) {
            session = new Session(a.getId(), second, front && back, new BoatMotion(boat.getUUID(), raft));
            STATES.put(boat, session);
        }
        int seat = solo ? 0 : (player == null ? front : player == a) ? 1 : 2;
        var motion = session.motion;
        if (motion.sampled(boat.tickCount)) return motion.frame(seat, partial);
        boolean relaxed = !busy(a) && !busy(b);
        double dx = boat.getX() - boat.xOld, dz = boat.getZ() - boat.zOld;
        motion.tick(boat.tickCount, client.level.getGameTime(), boat.yRotO, boat.getYRot(), dx, dz,
                boat.getPaddleState(0), boat.getPaddleState(1), boat.horizontalCollision, solo, session.pair,
                solo && relaxed && openWater(boat), relaxed);
        return motion.frame(seat, partial);
    }

    private static boolean busy(Entity entity) {
        return entity instanceof AbstractClientPlayer p && (p.isUsingItem() || p.swinging || p.hurtTime > 0);
    }

    private static boolean openWater(Boat boat) {
        if (boat.getVariant().isRaft() || !boat.isInWater() || boat.isUnderWater()) return false;
        // 左前蹄伸到船舷外，停靠岸边时先确认落点有水。
        double theta = Math.toRadians(boat.getYRot());
        double dx = Math.cos(theta) - .9 * Math.sin(theta), dz = Math.sin(theta) + .9 * Math.cos(theta);
        var pos = BlockPos.containing(boat.getX() + dx, boat.getY(), boat.getZ() + dz);
        return boat.level().getFluidState(pos).is(FluidTags.WATER);
    }
}
