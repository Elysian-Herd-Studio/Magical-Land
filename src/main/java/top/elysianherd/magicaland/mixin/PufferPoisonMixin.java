package top.elysianherd.magicaland.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.network.ServerPlayerEntity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.elysianherd.magicaland.animation.FoodReaction;

@Mixin(StatusEffectInstance.class)
public abstract class PufferPoisonMixin implements FoodReaction.EffectOrigin {
    @Shadow private StatusEffectInstance hiddenEffect;
    @Unique private static final String PUFFER_KEY = "magicaland:pufferfish";
    @Unique private static final String ROTTEN_KEY = "magicaland:rotten_flesh";
    @Unique private FoodReaction magicaland$meal;

    @Override public void magicaland$setMeal(FoodReaction meal) { magicaland$meal = meal; }
    @Override public FoodReaction magicaland$meal() { return magicaland$meal; }
    @Override public FoodReaction.EffectOrigin magicaland$hiddenOrigin() { return (FoodReaction.EffectOrigin) hiddenEffect; }

    // 1.21 将隐藏效果和主效果一起编解码。
    @Inject(method = "writeNbt", at = @At("RETURN"))
    private void magicaland$saveOrigin(CallbackInfoReturnable<NbtElement> cir) {
        if (!(cir.getReturnValue() instanceof NbtCompound tag)) return;
        for (FoodReaction.EffectOrigin origin = this; origin != null; origin = origin.magicaland$hiddenOrigin()) {
            if (origin.magicaland$meal() == FoodReaction.PUFFER) tag.putBoolean(PUFFER_KEY, true);
            if (origin.magicaland$meal() == FoodReaction.ROTTEN) tag.putBoolean(ROTTEN_KEY, true);
            if (!tag.contains("hidden_effect", NbtElement.COMPOUND_TYPE)) break;
            tag = tag.getCompound("hidden_effect");
        }
    }

    @Inject(method = "fromNbt", at = @At("RETURN"))
    private static void magicaland$loadOrigin(NbtCompound tag, CallbackInfoReturnable<StatusEffectInstance> cir) {
        var effect = cir.getReturnValue();
        if (effect == null || !(effect.equals(StatusEffects.POISON) || effect.equals(StatusEffects.NAUSEA)
                || effect.equals(StatusEffects.HUNGER))) return;
        for (var origin = (FoodReaction.EffectOrigin) effect; origin != null; origin = origin.magicaland$hiddenOrigin()) {
            if (tag.getBoolean(PUFFER_KEY)) origin.magicaland$setMeal(FoodReaction.PUFFER);
            else if (effect.equals(StatusEffects.HUNGER) && tag.getBoolean(ROTTEN_KEY)) origin.magicaland$setMeal(FoodReaction.ROTTEN);
            if (!tag.contains("hidden_effect", NbtElement.COMPOUND_TYPE)) break;
            tag = tag.getCompound("hidden_effect");
        }
    }

    // 更强的效果会暂存旧效果，恢复时沿用原来的来源。
    @Inject(method = "copyFrom", at = @At("TAIL"))
    private void magicaland$copyOrigin(StatusEffectInstance source, CallbackInfo ci) {
        magicaland$meal = ((FoodReaction.EffectOrigin) source).magicaland$meal();
    }

    @Inject(method = "upgrade", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
            target = "Lnet/minecraft/entity/effect/StatusEffectInstance;duration:I"))
    private void magicaland$replaceOrigin(StatusEffectInstance source, CallbackInfoReturnable<Boolean> cir) {
        magicaland$meal = ((FoodReaction.EffectOrigin) source).magicaland$meal();
    }

    @WrapOperation(method = "update", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/effect/StatusEffect;applyUpdateEffect(Lnet/minecraft/entity/LivingEntity;I)Z"))
    private boolean magicaland$poisonDamage(StatusEffect effect, LivingEntity entity, int amplifier, Operation<Boolean> original) {
        if (magicaland$meal != FoodReaction.PUFFER || !(entity instanceof ServerPlayerEntity player)
                || player.getStatusEffect(StatusEffects.POISON) != (Object) this) return original.call(effect, entity, amplifier);
        float before = player.getHealth();
        boolean result = original.call(effect, entity, amplifier);
        if (player.isAlive() && player.getHealth() < before && player.getStatusEffect(StatusEffects.POISON) == (Object) this)
            FoodReaction.HICCUP.send(player);
        return result;
    }
}
