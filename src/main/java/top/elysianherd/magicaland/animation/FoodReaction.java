package top.elysianherd.magicaland.animation;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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

    public interface EffectOrigin {
        void magicaland$setMeal(FoodReaction meal);
        FoodReaction magicaland$meal();
        EffectOrigin magicaland$hiddenOrigin();
    }

    private static FoodReaction source(MobEffectInstance effect) {
        return effect == null ? null : ((EffectOrigin) effect).magicaland$meal();
    }

    public static FoodReaction active(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return CLEAR;
        var hunger = source(player.getEffect(MobEffects.HUNGER));
        if (hunger == PUFFER || source(player.getEffect(MobEffects.POISON)) == PUFFER
                || source(player.getEffect(MobEffects.CONFUSION)) == PUFFER) return PUFFER;
        return hunger == ROTTEN ? ROTTEN : CLEAR;
    }

    public static void startTracking(ServerPlayer observer, ServerPlayer owner) {
        if (!NetworkHandler.playerModels.containsKey(owner.getUUID())) return;
        var reaction = active(owner);
        if (reaction != CLEAR) sendTo(observer, new Event(owner.getId(), reaction));
    }

    public static void syncActive(ServerPlayer player) {
        var reaction = active(player);
        if (reaction != CLEAR) reaction.send(player);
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
