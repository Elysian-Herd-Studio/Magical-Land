package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.client.render.PonyPlacementCue;

@Mixin(ClientPacketListener.class)
public abstract class PonyPlacementSoundMixin {
    @Inject(method = "handleSoundEvent", at = @At("TAIL"))
    private void magicaland$placementSound(ClientboundSoundPacket packet, CallbackInfo ci) {
        PonyPlacementCue.hear(((ClientPacketListener)(Object) this).getLevel(), packet);
    }
}
