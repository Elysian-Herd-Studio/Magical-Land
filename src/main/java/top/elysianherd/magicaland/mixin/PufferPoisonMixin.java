package top.elysianherd.magicaland.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.elysianherd.magicaland.animation.FoodReaction;

@Mixin(StatusEffectInstance.class)
public abstract class PufferPoisonMixin implements FoodReaction.EffectOrigin {
    @Unique private static final String PUFFER_KEY = "magicaland:pufferfish";
    @Unique private static final String ROTTEN_KEY = "magicaland:rotten_flesh";
    @Unique private FoodReaction magicaland$meal;

    @Override public void magicaland$setMeal(FoodReaction meal) { magicaland$meal = meal; }
    @Override public FoodReaction magicaland$meal() { return magicaland$meal; }

    @Inject(method = "writeTypelessNbt", at = @At("TAIL"))
    private void magicaland$saveOrigin(NbtCompound tag, CallbackInfo ci) {
        if (magicaland$meal == FoodReaction.PUFFER) tag.putBoolean(PUFFER_KEY, true);
        if (magicaland$meal == FoodReaction.ROTTEN) tag.putBoolean(ROTTEN_KEY, true);
    }

    @Inject(method = "fromNbt(Lnet/minecraft/entity/effect/StatusEffect;Lnet/minecraft/nbt/NbtCompound;)Lnet/minecraft/entity/effect/StatusEffectInstance;",
            at = @At("RETURN"))
    private static void magicaland$loadOrigin(StatusEffect effect, NbtCompound tag, CallbackInfoReturnable<StatusEffectInstance> cir) {
        var origin = (FoodReaction.EffectOrigin) cir.getReturnValue();
        if (origin == null || !(effect == StatusEffects.POISON || effect == StatusEffects.NAUSEA || effect == StatusEffects.HUNGER)) return;
        if (tag.getBoolean(PUFFER_KEY)) origin.magicaland$setMeal(FoodReaction.PUFFER);
        else if (effect == StatusEffects.HUNGER && tag.getBoolean(ROTTEN_KEY)) origin.magicaland$setMeal(FoodReaction.ROTTEN);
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

    @WrapMethod(method = "applyUpdateEffect(Lnet/minecraft/entity/LivingEntity;)V")
    private void magicaland$poisonDamage(LivingEntity entity, Operation<Void> original) {
        if (magicaland$meal != FoodReaction.PUFFER || !(entity instanceof ServerPlayerEntity player)
                || player.getStatusEffect(StatusEffects.POISON) != (Object) this) {
            original.call(entity);
            return;
        }
        float before = player.getHealth();
        original.call(entity);
        if (player.isAlive() && player.getHealth() < before && player.getStatusEffect(StatusEffects.POISON) == (Object) this)
            FoodReaction.HICCUP.send(player);
    }
}
