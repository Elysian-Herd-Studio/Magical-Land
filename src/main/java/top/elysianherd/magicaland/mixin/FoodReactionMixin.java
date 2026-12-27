package top.elysianherd.magicaland.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.animation.FoodReaction;

@Mixin(LivingEntity.class)
public abstract class FoodReactionMixin {
    @Unique private FoodReaction magicaland$eating;
    @Unique private FoodReaction magicaland$activeMeal;

    @WrapOperation(method = "eatFood", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/LivingEntity;applyFoodEffects(Lnet/minecraft/component/type/FoodComponent;)V"))
    private void magicaland$foodReaction(LivingEntity eater, FoodComponent food, Operation<Void> original,
                                         World world, ItemStack stack, FoodComponent component) {
        if (!(eater instanceof ServerPlayerEntity player)) {
            original.call(eater, food);
            return;
        }
        var previous = magicaland$eating;
        magicaland$eating = stack.isOf(Items.PUFFERFISH) ? FoodReaction.PUFFER
                : stack.isOf(Items.ROTTEN_FLESH) ? FoodReaction.ROTTEN : null;
        try {
            original.call(eater, food);
        } finally {
            magicaland$eating = previous;
        }
        magicaland$syncMeal(player);
    }

    @ModifyExpressionValue(method = "applyFoodEffects", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/component/type/FoodComponent$StatusEffectEntry;effect()Lnet/minecraft/entity/effect/StatusEffectInstance;"))
    private StatusEffectInstance magicaland$markMeal(StatusEffectInstance effect) {
        if (magicaland$eating != null && (effect.equals(StatusEffects.HUNGER) || magicaland$eating == FoodReaction.PUFFER
                && (effect.equals(StatusEffects.POISON) || effect.equals(StatusEffects.NAUSEA))))
            ((FoodReaction.EffectOrigin) effect).magicaland$setMeal(magicaland$eating);
        return effect;
    }

    @Inject(method = "tickStatusEffects", at = @At("TAIL"))
    private void magicaland$checkMeal(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayerEntity player) magicaland$syncMeal(player);
    }

    @Unique
    private void magicaland$syncMeal(ServerPlayerEntity player) {
        var next = FoodReaction.active(player);
        if (next == magicaland$activeMeal) return;
        magicaland$activeMeal = next;
        next.send(player);
    }
}
