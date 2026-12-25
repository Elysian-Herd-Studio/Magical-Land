package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.client.animation.ClientReactions;
import top.elysianherd.magicaland.client.render.ShieldMotion;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class PonyReactionNetworkMixin {
    @Inject(method = "onEntityDamage", at = @At("TAIL"))
    private void magicaland$impact(EntityDamageS2CPacket packet, CallbackInfo ci) {
        var world = ((ClientPlayNetworkHandler)(Object)this).getWorld();
        if (world.getEntityById(packet.entityId()) instanceof AbstractClientPlayerEntity player)
            ClientReactions.damage(player, player.getRecentDamageSource());
    }

    @Inject(method = "onEntityVelocityUpdate", at = @At("TAIL"))
    private void magicaland$knockback(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        var world = ((ClientPlayNetworkHandler)(Object)this).getWorld();
        if (world.getEntityById(packet.getId()) instanceof AbstractClientPlayerEntity player)
            ClientReactions.velocity(player, packet.getVelocityX() / 8000d, packet.getVelocityZ() / 8000d);
    }

    @Inject(method = "onEntityStatus", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;handleStatus(B)V"))
    private void magicaland$itemEvent(EntityStatusS2CPacket packet, CallbackInfo ci) {
        byte event = packet.getStatus();
        if (event != EntityStatuses.CONSUME_ITEM && event != EntityStatuses.BLOCK_WITH_SHIELD) return;
        if (packet.getEntity(((ClientPlayNetworkHandler)(Object)this).getWorld()) instanceof AbstractClientPlayerEntity player) {
            if (event == EntityStatuses.BLOCK_WITH_SHIELD) ShieldMotion.blocked(player);
            else ClientReactions.consume(player);
        }
    }
}
