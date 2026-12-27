package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.elysianherd.magicaland.client.render.MagicEquip;

@Pseudo
@Mixin(targets = "dev.tr7zw.firstperson.LogicHandler", remap = false)
abstract class FirstPersonShieldMixin {
    // 有角小马持盾时沿用第一人称魔法持物和原版格挡，低头时也保持同一条绘制路径。
    @Unique
    private static boolean magicaland$magicShield() {
        var client = MinecraftClient.getInstance();
        var player = client.player;
        if (player == null || player != client.getCameraEntity() || !client.options.getPerspective().isFirstPerson()) return false;
        // 直接读取物品栏，避免查询手持物时再次触发 First-person Model 的手部判断。
        var inventory = player.getInventory();
        return (inventory.getMainHandStack().getItem() instanceof ShieldItem
                || inventory.offHand.get(0).getItem() instanceof ShieldItem) && MagicEquip.enabled(player);
    }

    @Inject(method = "showVanillaHands()Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void magicaland$showMagicShield(CallbackInfoReturnable<Boolean> cir) {
        if (magicaland$magicShield()) cir.setReturnValue(true);
    }

    @Inject(method = "dynamicHandsEnabled()Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void magicaland$keepMagicShield(CallbackInfoReturnable<Boolean> cir) {
        if (magicaland$magicShield()) cir.setReturnValue(false);
    }
}
