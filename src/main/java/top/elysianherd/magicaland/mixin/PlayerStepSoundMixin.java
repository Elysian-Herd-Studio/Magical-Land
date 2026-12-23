package top.elysianherd.magicaland.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.sound.PlayerStepSoundPackets;
import top.elysianherd.magicaland.sound.PlayerStepSoundScope;

@Mixin(Player.class)
public abstract class PlayerStepSoundMixin {
    @WrapMethod(method = "playStepSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V")
    private void magicaland$stepScope(BlockPos pos, BlockState state, Operation<Void> original) {
        var player = (Player)(Object)this;
        if (player.isInWater()) { original.call(pos, state); return; }
        var above = pos.above();
        var covering = player.level().getBlockState(above).getSoundType(player.level(), above, player).getStepSound();
        var primary = state.getSoundType(player.level(), pos, player).getStepSound();
        try (var scope = PlayerStepSoundScope.enter(player, primary, covering)) {
            original.call(pos, state);
        }
    }

    @Inject(method = "playSound(Lnet/minecraft/sounds/SoundEvent;FF)V", at = @At("HEAD"), cancellable = true)
    private void magicaland$identifiedStep(SoundEvent sound, float volume, float pitch, CallbackInfo ci) {
        if ((Object)this instanceof ServerPlayer player && PlayerStepSoundPackets.send(player, sound, volume, pitch)) ci.cancel();
    }
}
