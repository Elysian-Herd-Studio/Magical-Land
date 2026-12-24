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
    @Unique private boolean magicaland$eatingPuffer;

    @WrapOperation(method = "eatFood", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/LivingEntity;applyFoodEffects(Lnet/minecraft/component/type/FoodComponent;)V"))
    private void magicaland$foodReaction(LivingEntity eater, FoodComponent food, Operation<Void> original,
                                         World world, ItemStack stack, FoodComponent component) {
        if (!(eater instanceof ServerPlayerEntity player)) {
            original.call(eater, food);
            return;
        }
        boolean previous = magicaland$eatingPuffer;
        boolean puffer = stack.isOf(Items.PUFFERFISH);
        magicaland$eatingPuffer = puffer;
        try {
            original.call(eater, food);
        } finally {
            magicaland$eatingPuffer = previous;
        }
        if (puffer) FoodReaction.PUFFER.send(player);
        else if (stack.isOf(Items.ROTTEN_FLESH)) FoodReaction.ROTTEN.send(player);
    }

    @ModifyExpressionValue(method = "applyFoodEffects", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/component/type/FoodComponent$StatusEffectEntry;effect()Lnet/minecraft/entity/effect/StatusEffectInstance;"))
    private StatusEffectInstance magicaland$markPoison(StatusEffectInstance effect) {
        if (magicaland$eatingPuffer && effect.equals(StatusEffects.POISON))
            ((FoodReaction.PoisonOrigin) effect).magicaland$markPuffer();
        return effect;
    }

    @Inject(method = "onStatusEffectRemoved", at = @At("HEAD"))
    private void magicaland$clearPoison(StatusEffectInstance effect, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayerEntity player && ((FoodReaction.PoisonOrigin) effect).magicaland$fromPuffer())
            FoodReaction.CLEAR.send(player);
    }
}
