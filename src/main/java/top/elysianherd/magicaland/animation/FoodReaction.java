package top.elysianherd.magicaland.animation;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import top.elysianherd.magicaland.network.NetworkHandler;

public enum FoodReaction {
    PUFFER, ROTTEN, HICCUP, CLEAR;

    public static final Identifier CHANNEL = new Identifier("magicaland", "food_reaction");

    public interface PoisonOrigin {
        void magicaland$markPuffer();
        boolean magicaland$fromPuffer();
    }

    public void send(ServerPlayerEntity player) {
        sendTo(player, player);
        if (!NetworkHandler.playerModels.containsKey(player.getUuid())) return;
        for (var observer : PlayerLookup.tracking(player)) {
            if (observer != player) sendTo(observer, player);
        }
    }

    private void sendTo(ServerPlayerEntity observer, ServerPlayerEntity player) {
        if (observer.networkHandler == null || !ServerPlayNetworking.canSend(observer, CHANNEL)) return;
        var buffer = PacketByteBufs.create().writeVarInt(player.getId()).writeEnumConstant(this);
        ServerPlayNetworking.send(observer, CHANNEL, buffer);
    }
}
