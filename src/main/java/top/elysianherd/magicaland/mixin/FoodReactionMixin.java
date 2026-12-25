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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.animation.FoodReaction;

@Mixin(LivingEntity.class)
public abstract class FoodReactionMixin {
    @Unique private FoodReaction magicaland$activeMeal;

    @WrapOperation(method = "applyFoodEffects", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/LivingEntity;addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;)Z"))
    private boolean magicaland$markMeal(LivingEntity target, StatusEffectInstance effect, Operation<Boolean> original,
                                        ItemStack food, World world, LivingEntity eater) {
        if (target instanceof ServerPlayerEntity) {
            var type = effect.getEffectType();
            if (food.isOf(Items.PUFFERFISH) && (type == StatusEffects.POISON || type == StatusEffects.NAUSEA || type == StatusEffects.HUNGER))
                ((FoodReaction.EffectOrigin) effect).magicaland$setMeal(FoodReaction.PUFFER);
            else if (food.isOf(Items.ROTTEN_FLESH) && type == StatusEffects.HUNGER)
                ((FoodReaction.EffectOrigin) effect).magicaland$setMeal(FoodReaction.ROTTEN);
        }
        return original.call(target, effect);
    }

    @Inject(method = "applyFoodEffects", at = @At("TAIL"))
    private void magicaland$foodReaction(ItemStack food, World world, LivingEntity eater, CallbackInfo ci) {
        if (eater instanceof ServerPlayerEntity player) magicaland$syncMeal(player);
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
