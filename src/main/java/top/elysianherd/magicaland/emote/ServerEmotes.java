package top.elysianherd.magicaland.emote;

import io.netty.buffer.ByteBuf;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import top.elysianherd.magicaland.network.NetworkHandler;

public final class ServerEmotes {
    private static final StreamCodec<ByteBuf, String> ID =
            ByteBufCodecs.stringUtf8(EmoteDefinitions.MAX_ID_LENGTH);

    public record Request(String expression, String action) implements CustomPacketPayload {
        public static final Type<Request> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("magicaland", "emote_request"));
        public static final StreamCodec<ByteBuf, Request> CODEC = StreamCodec.composite(
                ID, Request::expression, ID, Request::action, Request::new);

        @Override public Type<Request> type() { return TYPE; }
    }

    public record Snapshot(UUID owner, String expression, String action, int elapsed) implements CustomPacketPayload {
        public static final Type<Snapshot> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("magicaland", "emote"));
        public static final StreamCodec<ByteBuf, Snapshot> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Snapshot::owner, ID, Snapshot::expression, ID, Snapshot::action,
                ByteBufCodecs.VAR_INT, Snapshot::elapsed, Snapshot::new);

        @Override public Type<Snapshot> type() { return TYPE; }
    }

    private static final long UPDATE_INTERVAL_NANOS = 100_000_000L;
    private static final long MODEL_WAIT_NANOS = 2_000_000_000L;
    private static final Map<UUID, Update> pending = new ConcurrentHashMap<>();
    private static final Map<UUID, State> states = new HashMap<>();

    private record Update(ServerPlayer sender, String expression, String action, long received) {}
    private record State(String expression, String action, long lastBroadcast, int startedAt) {
        String loop() { return EmoteDefinitions.looping(action) ? action : ""; }
    }

    private ServerEmotes() {}

    public static void receive(ServerPlayer player, Request request) {
        if (!EmoteDefinitions.isExpression(request.expression()) || !EmoteDefinitions.isAction(request.action())) return;
        pending.put(player.getUUID(), new Update(player, request.expression(), request.action(), System.nanoTime()));
    }

    public static void tick(MinecraftServer server) {
        long now = System.nanoTime();
        for (Map.Entry<UUID, Update> entry : pending.entrySet()) {
            UUID uuid = entry.getKey();
            Update update = entry.getValue();
            if (server.getPlayerList().getPlayer(uuid) != update.sender()) {
                pending.remove(uuid, update);
                continue;
            }
            if (!NetworkHandler.playerModels.containsKey(uuid)) {
                if (now - update.received() >= MODEL_WAIT_NANOS) pending.remove(uuid, update);
                continue;
            }
            State previous = states.get(uuid);
            if (previous != null && now - previous.lastBroadcast() < UPDATE_INTERVAL_NANOS) continue;
            if (!pending.remove(uuid, update)) continue;
            states.put(uuid, new State(update.expression(), update.action(), now, server.getTickCount()));
            for (ServerPlayer observer : server.getPlayerList().getPlayers()) {
                if (!observer.getUUID().equals(uuid)) {
                    send(observer, uuid, update.expression(), update.action(), 0);
                }
            }
        }
    }

    public static boolean busy(UUID uuid, int tick) {
        Update next = pending.get(uuid);
        if (next != null && (!next.action().isEmpty() || !"auto".equals(next.expression()))) return true;
        State state = states.get(uuid);
        if (state == null) return false;
        int elapsed = tick - state.startedAt();
        return EmoteDefinitions.looping(state.action()) || elapsed >= 0 && (
                elapsed < EmoteDefinitions.durationTicks(state.action())
                || !"auto".equals(state.expression()) && elapsed < EmoteDefinitions.EXPRESSION_TICKS);
    }

    public static void sendSnapshot(ServerPlayer observer) {
        for (Map.Entry<UUID, State> entry : states.entrySet()) {
            if (!entry.getKey().equals(observer.getUUID())
                    && (!"auto".equals(entry.getValue().expression()) || !entry.getValue().loop().isEmpty())
                    && NetworkHandler.playerModels.containsKey(entry.getKey())) {
                State state = entry.getValue();
                int elapsed;
                if (state.loop().isEmpty()) {
                    elapsed = observer.server.getTickCount() - state.startedAt();
                    if (elapsed < 0 || elapsed >= EmoteDefinitions.EXPRESSION_TICKS) continue;
                } else {
                    elapsed = EmoteDefinitions.snapshotElapsed(state.loop(),
                            (System.nanoTime() - state.lastBroadcast()) / 50_000_000L);
                }
                send(observer, entry.getKey(), state.expression(), state.loop(), elapsed);
            }
        }
    }

    public static void remove(UUID uuid) {
        pending.remove(uuid);
        states.remove(uuid);
    }

    public static void clear() {
        pending.clear();
        states.clear();
    }

    private static void send(ServerPlayer observer, UUID uuid, String expression, String action, int elapsed) {
        if (observer.connection.hasChannel(Snapshot.TYPE)) {
            PacketDistributor.sendToPlayer(observer, new Snapshot(uuid, expression, action, elapsed));
        }
    }
}
