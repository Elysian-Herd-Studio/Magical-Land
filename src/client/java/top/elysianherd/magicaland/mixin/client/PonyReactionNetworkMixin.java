package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.client.animation.ClientReactions;

@Mixin(ClientPacketListener.class)
public abstract class PonyReactionNetworkMixin {
    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void magicaland$impact(ClientboundDamageEventPacket packet, CallbackInfo ci) {
        var world = ((ClientPacketListener)(Object)this).getLevel();
        if (world.getEntity(packet.entityId()) instanceof AbstractClientPlayer player)
            ClientReactions.damage(player, player.getLastDamageSource());
    }

    @Inject(method = "handleSetEntityMotion", at = @At("TAIL"))
    private void magicaland$knockback(ClientboundSetEntityMotionPacket packet, CallbackInfo ci) {
        var world = ((ClientPacketListener)(Object)this).getLevel();
        if (world.getEntity(packet.getId()) instanceof AbstractClientPlayer player)
            ClientReactions.velocity(player, packet.getXa(), packet.getZa());
    }

    @Inject(method = "handleEntityEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;handleEntityEvent(B)V"))
    private void magicaland$eat(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        if (packet.getEventId() == EntityEvent.USE_ITEM_COMPLETE
                && packet.getEntity(((ClientPacketListener)(Object)this).getLevel()) instanceof AbstractClientPlayer player)
            ClientReactions.consume(player);
    }
}
