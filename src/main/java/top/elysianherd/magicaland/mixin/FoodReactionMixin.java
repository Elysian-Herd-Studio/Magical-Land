package top.elysianherd.magicaland.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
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

    @WrapOperation(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/food/FoodProperties;)Lnet/minecraft/world/item/ItemStack;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;addEatEffect(Lnet/minecraft/world/food/FoodProperties;)V"))
    private void magicaland$foodReaction(LivingEntity eater, FoodProperties properties, Operation<Void> original,
                                          Level level, ItemStack stack, FoodProperties food) {
        if (!(eater instanceof ServerPlayer player)) {
            original.call(eater, properties);
            return;
        }
        var previous = magicaland$eating;
        magicaland$eating = stack.is(Items.PUFFERFISH) ? FoodReaction.PUFFER
                : stack.is(Items.ROTTEN_FLESH) ? FoodReaction.ROTTEN : null;
        try {
            original.call(eater, properties);
        } finally {
            magicaland$eating = previous;
        }
        magicaland$syncMeal(player);
    }

    @ModifyExpressionValue(method = "addEatEffect", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/food/FoodProperties$PossibleEffect;effect()Lnet/minecraft/world/effect/MobEffectInstance;"))
    private MobEffectInstance magicaland$markMeal(MobEffectInstance effect) {
        if (magicaland$eating != null && (effect.is(MobEffects.HUNGER) || magicaland$eating == FoodReaction.PUFFER
                && (effect.is(MobEffects.CONFUSION) || effect.is(MobEffects.POISON))))
            ((FoodReaction.EffectOrigin) effect).magicaland$setMeal(magicaland$eating);
        return effect;
    }

    @Inject(method = "tickEffects", at = @At("TAIL"))
    private void magicaland$checkMeal(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) magicaland$syncMeal(player);
    }

    @Unique
    private void magicaland$syncMeal(ServerPlayer player) {
        var next = FoodReaction.active(player);
        if (next == magicaland$activeMeal) return;
        magicaland$activeMeal = next;
        next.send(player);
    }
}
