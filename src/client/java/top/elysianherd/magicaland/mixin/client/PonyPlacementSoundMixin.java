package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.client.render.PonyPlacementCue;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class PonyPlacementSoundMixin {
    @Inject(method = "onPlaySound", at = @At("TAIL"))
    private void magicaland$placementSound(PlaySoundS2CPacket packet, CallbackInfo ci) {
        PonyPlacementCue.hear(((ClientPlayNetworkHandler)(Object) this).getWorld(), packet);
    }
}
