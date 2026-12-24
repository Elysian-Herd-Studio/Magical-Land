package top.elysianherd.magicaland.animation;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import top.elysianherd.magicaland.network.NetworkHandler;

public enum FoodReaction {
    PUFFER, ROTTEN, HICCUP, CLEAR;

    public record Payload(int entityId, FoodReaction event) implements CustomPayload {
        public static final Id<Payload> ID = new Id<>(Identifier.of("magicaland", "food_reaction"));
        public static final PacketCodec<PacketByteBuf, Payload> CODEC = PacketCodec.of(
                (payload, buf) -> buf.writeVarInt(payload.entityId()).writeEnumConstant(payload.event()),
                buf -> new Payload(buf.readVarInt(), buf.readEnumConstant(FoodReaction.class)));

        @Override public Id<Payload> getId() { return ID; }
    }

    public interface PoisonOrigin {
        void magicaland$markPuffer();
        boolean magicaland$fromPuffer();
        PoisonOrigin magicaland$hiddenOrigin();
    }

    public void send(ServerPlayerEntity player) {
        sendTo(player, player);
        if (!NetworkHandler.playerModels.containsKey(player.getUuid())) return;
        for (var observer : PlayerLookup.tracking(player)) {
            if (observer != player) sendTo(observer, player);
        }
    }

    private void sendTo(ServerPlayerEntity observer, ServerPlayerEntity player) {
        if (observer.networkHandler == null || !ServerPlayNetworking.canSend(observer, Payload.ID)) return;
        ServerPlayNetworking.send(observer, new Payload(player.getId(), this));
    }
}
