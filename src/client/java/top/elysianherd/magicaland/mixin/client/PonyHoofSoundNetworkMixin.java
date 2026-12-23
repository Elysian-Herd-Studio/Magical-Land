package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.client.sound.PonyHoofStepPackets;

@Mixin(ClientPacketListener.class)
public abstract class PonyHoofSoundNetworkMixin {
    @Inject(method = "handleSoundEntityEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V", shift = At.Shift.AFTER), cancellable = true)
    private void magicaland$identifiedHoofStep(ClientboundSoundEntityPacket packet, CallbackInfo ci) {
        if (PonyHoofStepPackets.intercept((ClientPacketListener)(Object)this, packet)) ci.cancel();
    }
}
