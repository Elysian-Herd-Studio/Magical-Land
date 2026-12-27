package top.elysianherd.magicaland.animation;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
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

    public interface EffectOrigin {
        void magicaland$setMeal(FoodReaction meal);
        FoodReaction magicaland$meal();
        EffectOrigin magicaland$hiddenOrigin();
    }

    private static FoodReaction source(StatusEffectInstance effect) {
        return effect == null ? null : ((EffectOrigin) effect).magicaland$meal();
    }

    public static FoodReaction active(ServerPlayerEntity player) {
        if (!player.isAlive() || player.isSpectator()) return CLEAR;
        var hunger = source(player.getStatusEffect(StatusEffects.HUNGER));
        if (hunger == PUFFER || source(player.getStatusEffect(StatusEffects.POISON)) == PUFFER
                || source(player.getStatusEffect(StatusEffects.NAUSEA)) == PUFFER) return PUFFER;
        return hunger == ROTTEN ? ROTTEN : CLEAR;
    }

    public static void startTracking(ServerPlayerEntity observer, ServerPlayerEntity owner) {
        if (!NetworkHandler.playerModels.containsKey(owner.getUuid())) return;
        var reaction = active(owner);
        if (reaction != CLEAR) reaction.sendTo(observer, owner);
    }

    public static void syncActive(ServerPlayerEntity player) {
        var reaction = active(player);
        if (reaction != CLEAR) reaction.send(player);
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
