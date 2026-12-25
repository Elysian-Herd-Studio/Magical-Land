package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.render.PonySeat;

public final class ClientSeat {
    private static final Map<AbstractClientPlayer, Session> STATES = new WeakHashMap<>();

    private ClientSeat() {}

    public static void register() {
        ClientEvents.onTick(ClientSeat::tick);
        ClientEvents.onDisconnect(client -> STATES.clear());
    }

    private static void tick(Minecraft client) {
        if (client.level == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            STATES.clear();
            return;
        }
        if (client.isPaused()) return;
        STATES.keySet().removeIf(p -> p.isRemoved() || p.level() != client.level);
        long now = client.level.getGameTime();
        for (var player : client.level.players()) {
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

    public static long since(AbstractClientPlayer player) {
        var session = STATES.get(player);
        var seat = player.getVehicle();
        return session != null && seat != null && session.seatId() == seat.getId() ? session.since() : Long.MAX_VALUE;
    }

    private record Session(int seatId, long since) {}
}
