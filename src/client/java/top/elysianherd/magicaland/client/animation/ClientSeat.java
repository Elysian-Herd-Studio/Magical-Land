package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.render.PonySeat;

public final class ClientSeat {
    private static final Map<AbstractClientPlayerEntity, Session> STATES = new WeakHashMap<>();

    private ClientSeat() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientSeat::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> STATES.clear());
    }

    private static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            STATES.clear();
            return;
        }
        if (client.isPaused()) return;
        STATES.keySet().removeIf(p -> p.isRemoved() || p.getWorld() != client.world);
        long now = client.world.getTime();
        for (var player : client.world.getPlayers()) {
            var seat = player.getVehicle();
            if (!PonySeat.generic(seat) || seat.isRemoved() || !player.isAlive() || player.isSpectator() || player.isSleeping()) {
                STATES.remove(player);
                continue;
            }
            var session = STATES.get(player);
            if (session == null || session.seatId() != seat.getId() || now < session.since())
                STATES.put(player, new Session(seat.getId(), now));
        }
    }

    public static long since(AbstractClientPlayerEntity player) {
        var session = STATES.get(player);
        var seat = player.getVehicle();
        return session != null && seat != null && session.seatId() == seat.getId() ? session.since() : Long.MAX_VALUE;
    }

    private record Session(int seatId, long since) {}
}
