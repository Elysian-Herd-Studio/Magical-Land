package top.elysianherd.magicaland.emote;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import top.elysianherd.magicaland.network.NetworkHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ServerEmotes {
    private static final Identifier CHANNEL = Identifier.of("magicaland", "emote");
    private static final long UPDATE_INTERVAL_NANOS = 100_000_000L;
    private static final long MODEL_WAIT_NANOS = 2_000_000_000L;
    private static final Map<UUID, Update> pending = new ConcurrentHashMap<>();
    private static final Map<UUID, State> states = new HashMap<>();

    private record Update(ServerPlayerEntity sender, String expression, String action, long received) {}
    private record State(String expression, String loop, long lastBroadcast, int startedAt) {}

    public record Request(String expression, String action) implements CustomPayload {
        public static final Id<Request> ID = new Id<>(CHANNEL);
        private static final PacketCodec<PacketByteBuf, Request> CODEC = PacketCodec.tuple(
                PacketCodecs.string(EmoteDefinitions.MAX_ID_LENGTH), Request::expression,
                PacketCodecs.string(EmoteDefinitions.MAX_ID_LENGTH), Request::action,
                Request::new);

        @Override public Id<Request> getId() { return ID; }

        public boolean valid() {
            return EmoteDefinitions.isExpression(expression) && EmoteDefinitions.isAction(action);
        }
    }

    public record Broadcast(UUID owner, Request emote, int elapsed) implements CustomPayload {
        public static final Id<Broadcast> ID = new Id<>(CHANNEL);
        private static final PacketCodec<PacketByteBuf, Broadcast> CODEC = PacketCodec.of(
                Broadcast::write, buf -> new Broadcast(buf.readUuid(), Request.CODEC.decode(buf),
                        buf.isReadable() ? buf.readVarInt() : 0));

        private void write(PacketByteBuf buf) {
            buf.writeUuid(owner);
            Request.CODEC.encode(buf, emote);
            buf.writeVarInt(elapsed);
        }

        @Override public Id<Broadcast> getId() { return ID; }
    }

    private ServerEmotes() {}

    public static void register() {
        PayloadTypeRegistry.playC2S().register(Request.ID, Request.CODEC);
        PayloadTypeRegistry.playS2C().register(Broadcast.ID, Broadcast.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Request.ID, (request, context) -> {
            if (!request.valid()) return;
            var player = context.player();
            pending.put(player.getUuid(), new Update(player, request.expression(), request.action(), System.nanoTime()));
        });
    }

    public static void tick(MinecraftServer server) {
        long now = System.nanoTime();
        for (Map.Entry<UUID, Update> entry : pending.entrySet()) {
            UUID uuid = entry.getKey();
            Update update = entry.getValue();
            if (server.getPlayerManager().getPlayer(uuid) != update.sender()) {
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
            String loop = EmoteDefinitions.looping(update.action()) ? update.action() : "";
            states.put(uuid, new State(update.expression(), loop, now, server.getTicks()));
            for (ServerPlayerEntity observer : server.getPlayerManager().getPlayerList()) {
                if (!observer.getUuid().equals(uuid)) {
                    send(observer, uuid, update.expression(), update.action(), 0);
                }
            }
        }
    }

    public static void sendSnapshot(ServerPlayerEntity observer) {
        for (Map.Entry<UUID, State> entry : states.entrySet()) {
            if (!entry.getKey().equals(observer.getUuid())
                    && (!"auto".equals(entry.getValue().expression()) || !entry.getValue().loop().isEmpty())
                    && NetworkHandler.playerModels.containsKey(entry.getKey())) {
                State state = entry.getValue();
                int elapsed;
                if (state.loop().isEmpty()) {
                    elapsed = observer.server.getTicks() - state.startedAt();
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

    private static void send(ServerPlayerEntity observer, UUID uuid, String expression, String action, int elapsed) {
        if (!ServerPlayNetworking.canSend(observer, Broadcast.ID)) return;
        try {
            ServerPlayNetworking.send(observer, new Broadcast(uuid, new Request(expression, action), elapsed));
        } catch (RuntimeException ignored) {
        }
    }
}
