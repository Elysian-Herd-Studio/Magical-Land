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
    @Unique private boolean magicaland$eatingPuffer;

    @WrapOperation(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/food/FoodProperties;)Lnet/minecraft/world/item/ItemStack;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;addEatEffect(Lnet/minecraft/world/food/FoodProperties;)V"))
    private void magicaland$foodReaction(LivingEntity eater, FoodProperties properties, Operation<Void> original,
                                          Level level, ItemStack stack, FoodProperties food) {
        if (!(eater instanceof ServerPlayer player)) {
            original.call(eater, properties);
            return;
        }
        boolean previous = magicaland$eatingPuffer;
        boolean puffer = stack.is(Items.PUFFERFISH);
        magicaland$eatingPuffer = puffer;
        try {
            original.call(eater, properties);
        } finally {
            magicaland$eatingPuffer = previous;
        }
        if (puffer) FoodReaction.PUFFER.send(player);
        else if (stack.is(Items.ROTTEN_FLESH)) FoodReaction.ROTTEN.send(player);
    }

    @ModifyExpressionValue(method = "addEatEffect", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/food/FoodProperties$PossibleEffect;effect()Lnet/minecraft/world/effect/MobEffectInstance;"))
    private MobEffectInstance magicaland$markPoison(MobEffectInstance effect) {
        if (magicaland$eatingPuffer && effect.is(MobEffects.POISON))
            ((FoodReaction.PoisonOrigin) effect).magicaland$markPuffer();
        return effect;
    }

    @Inject(method = "onEffectRemoved", at = @At("HEAD"))
    private void magicaland$clearPoison(MobEffectInstance effect, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player && ((FoodReaction.PoisonOrigin) effect).magicaland$fromPuffer())
            FoodReaction.CLEAR.send(player);
    }
}
