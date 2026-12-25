package top.elysianherd.magicaland.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.elysianherd.magicaland.animation.FoodReaction;

@Mixin(MobEffectInstance.class)
public abstract class PufferPoisonMixin implements FoodReaction.EffectOrigin {
    @Shadow private MobEffectInstance hiddenEffect;
    @Unique private static final String PUFFER_KEY = "magicaland:pufferfish";
    @Unique private static final String ROTTEN_KEY = "magicaland:rotten_flesh";
    @Unique private FoodReaction magicaland$meal;

    @Override public void magicaland$setMeal(FoodReaction meal) { magicaland$meal = meal; }
    @Override public FoodReaction magicaland$meal() { return magicaland$meal; }
    @Override public FoodReaction.EffectOrigin magicaland$hiddenOrigin() { return (FoodReaction.EffectOrigin) hiddenEffect; }

    // 1.21 的隐藏效果跟主效果一起编解码。
    @Inject(method = "save", at = @At("RETURN"))
    private void magicaland$saveOrigin(CallbackInfoReturnable<Tag> cir) {
        if (!(cir.getReturnValue() instanceof CompoundTag tag)) return;
        for (FoodReaction.EffectOrigin origin = this; origin != null; origin = origin.magicaland$hiddenOrigin()) {
            if (origin.magicaland$meal() == FoodReaction.PUFFER) tag.putBoolean(PUFFER_KEY, true);
            if (origin.magicaland$meal() == FoodReaction.ROTTEN) tag.putBoolean(ROTTEN_KEY, true);
            if (!tag.contains("hidden_effect", Tag.TAG_COMPOUND)) break;
            tag = tag.getCompound("hidden_effect");
        }
    }

    @Inject(method = "load", at = @At("RETURN"))
    private static void magicaland$loadOrigin(CompoundTag tag, CallbackInfoReturnable<MobEffectInstance> cir) {
        var effect = cir.getReturnValue();
        if (effect == null || !(effect.is(MobEffects.POISON) || effect.is(MobEffects.CONFUSION) || effect.is(MobEffects.HUNGER))) return;
        for (var origin = (FoodReaction.EffectOrigin) effect; origin != null; origin = origin.magicaland$hiddenOrigin()) {
            if (tag.getBoolean(PUFFER_KEY)) origin.magicaland$setMeal(FoodReaction.PUFFER);
            else if (effect.is(MobEffects.HUNGER) && tag.getBoolean(ROTTEN_KEY)) origin.magicaland$setMeal(FoodReaction.ROTTEN);
            if (!tag.contains("hidden_effect", Tag.TAG_COMPOUND)) break;
            tag = tag.getCompound("hidden_effect");
        }
    }

    @Inject(method = "setDetailsFrom", at = @At("TAIL"))
    private void magicaland$copyOrigin(MobEffectInstance source, CallbackInfo ci) {
        magicaland$meal = ((FoodReaction.EffectOrigin) source).magicaland$meal();
    }

    @Inject(method = "update", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
            target = "Lnet/minecraft/world/effect/MobEffectInstance;duration:I"))
    private void magicaland$replaceOrigin(MobEffectInstance source, CallbackInfoReturnable<Boolean> cir) {
        magicaland$meal = ((FoodReaction.EffectOrigin) source).magicaland$meal();
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/effect/MobEffect;applyEffectTick(Lnet/minecraft/world/entity/LivingEntity;I)Z"))
    private boolean magicaland$poisonDamage(MobEffect effect, LivingEntity entity, int amplifier, Operation<Boolean> original) {
        if (magicaland$meal != FoodReaction.PUFFER || !(entity instanceof ServerPlayer player)
                || player.getEffect(MobEffects.POISON) != (Object) this) return original.call(effect, entity, amplifier);
        float before = player.getHealth();
        boolean result = original.call(effect, entity, amplifier);
        if (player.isAlive() && player.getHealth() < before && player.getEffect(MobEffects.POISON) == (Object) this)
            FoodReaction.HICCUP.send(player);
        return result;
    }
}
