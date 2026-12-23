package top.elysianherd.magicaland.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.animation.FoodReaction;

@Mixin(LivingEntity.class)
public abstract class FoodReactionMixin {
    @WrapOperation(method = "applyFoodEffects", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/LivingEntity;addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;)Z"))
    private boolean magicaland$markPoison(LivingEntity target, StatusEffectInstance effect, Operation<Boolean> original,
                                          ItemStack food, World world, LivingEntity eater) {
        if (target instanceof ServerPlayerEntity && food.isOf(Items.PUFFERFISH) && effect.getEffectType() == StatusEffects.POISON)
            ((FoodReaction.PoisonOrigin) effect).magicaland$markPuffer();
        return original.call(target, effect);
    }

    @Inject(method = "applyFoodEffects", at = @At("TAIL"))
    private void magicaland$foodReaction(ItemStack food, World world, LivingEntity eater, CallbackInfo ci) {
        if (!(eater instanceof ServerPlayerEntity player)) return;
        if (food.isOf(Items.PUFFERFISH)) FoodReaction.PUFFER.send(player);
        else if (food.isOf(Items.ROTTEN_FLESH)) FoodReaction.ROTTEN.send(player);
    }

    @Inject(method = "onStatusEffectRemoved", at = @At("HEAD"))
    private void magicaland$clearPoison(StatusEffectInstance effect, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayerEntity player && ((FoodReaction.PoisonOrigin) effect).magicaland$fromPuffer())
            FoodReaction.CLEAR.send(player);
    }
}
