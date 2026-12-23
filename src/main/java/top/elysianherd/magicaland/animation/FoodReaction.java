package top.elysianherd.magicaland.animation;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import top.elysianherd.magicaland.network.NetworkHandler;

public enum FoodReaction {
    PUFFER, ROTTEN, HICCUP, CLEAR;

    public record Event(int entityId, FoodReaction reaction) implements CustomPacketPayload {
        public static final Type<Event> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("magicaland", "food_reaction"));
        public static final StreamCodec<FriendlyByteBuf, Event> CODEC = StreamCodec.of(
                (buf, event) -> buf.writeVarInt(event.entityId).writeEnum(event.reaction),
                buf -> new Event(buf.readVarInt(), buf.readEnum(FoodReaction.class)));

        @Override public Type<Event> type() { return TYPE; }
    }

    public interface PoisonOrigin {
        void magicaland$markPuffer();
        boolean magicaland$fromPuffer();
        PoisonOrigin magicaland$hiddenOrigin();
    }

    public void send(ServerPlayer player) {
        var event = new Event(player.getId(), this);
        sendTo(player, event);
        if (!NetworkHandler.playerModels.containsKey(player.getUUID())) return;
        for (var observer : player.serverLevel().getChunkSource().chunkMap.getPlayersWatching(player)) {
            if (observer != player) sendTo(observer, event);
        }
    }

    private static void sendTo(ServerPlayer observer, Event event) {
        if (observer.connection != null && observer.connection.hasChannel(Event.TYPE))
            PacketDistributor.sendToPlayer(observer, event);
    }
}
