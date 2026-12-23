package top.elysianherd.magicaland.sound;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;

public final class PlayerStepSoundPackets {
    private PlayerStepSoundPackets() {}

    public static boolean send(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        if (!PlayerStepSoundScope.matches(player, sound)) return false;
        var world = player.serverLevel();
        var entry = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
        var category = player.getSoundSource();
        long seed = world.getRandom().nextLong();
        var entityPacket = new ClientboundSoundEntityPacket(entry, category, player, volume, pitch, seed);
        var positionPacket = new ClientboundSoundPacket(entry, category, player.getX(), player.getY(), player.getZ(), volume, pitch, seed);
        var tracking = world.getChunkSource().chunkMap.getPlayersWatching(player);
        double range = sound.getRange(volume), rangeSquared = range * range;
        for (var observer : world.players()) {
            boolean audible = observer.distanceToSqr(player) < rangeSquared;
            var delivery = HoofStepProtocol.delivery(observer == player, observer.level() == world,
                    audible, audible && tracking.contains(observer) && !player.isSilent());
            // 尚未跟踪实体时保留坐标声，原版客户端也不会丢失脚步。
            if (delivery == HoofStepProtocol.Delivery.ENTITY) observer.connection.send(entityPacket);
            else if (delivery == HoofStepProtocol.Delivery.POSITION) observer.connection.send(positionPacket);
        }
        return true;
    }
}
