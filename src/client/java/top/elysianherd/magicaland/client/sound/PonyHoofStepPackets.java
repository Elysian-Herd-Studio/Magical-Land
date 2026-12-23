package top.elysianherd.magicaland.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.sound.HoofStepProtocol;
import top.elysianherd.magicaland.sound.BlockStepSounds;
import top.elysianherd.magicaland.sound.PlayerStepSoundScope;

public final class PonyHoofStepPackets {
    private PonyHoofStepPackets() {}

    public static boolean intercept(ClientPacketListener handler, ClientboundSoundEntityPacket packet) {
        var client = Minecraft.getInstance();
        if (client.getConnection() != handler || client.level == null || !ClientNetworkHandler.supportsHoofSteps()) return false;
        var entity = client.level.getEntity(packet.getId());
        var sound = packet.getSound().value();
        if (!HoofStepProtocol.mayIntercept(true, packet.getSource() == SoundSource.PLAYERS,
                entity instanceof AbstractClientPlayer, isBlockStep(sound))) return false;
        return PonyHoofSounds.interceptEntityStep((AbstractClientPlayer)entity, sound);
    }
    public static boolean suppressLocal(Object owner, SoundEvent sound) {
        var client = Minecraft.getInstance();
        return owner == client.player && PlayerStepSoundScope.matches(owner, sound)
                && PonyHoofSounds.interceptEntityStep(client.player, sound);
    }
    public static boolean isBlockStep(SoundEvent sound) {
        return BlockStepSounds.contains(sound);
    }
}
