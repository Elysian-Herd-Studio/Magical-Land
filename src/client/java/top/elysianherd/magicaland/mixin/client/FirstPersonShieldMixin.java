package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ShieldItem;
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
        var client = Minecraft.getInstance();
        var player = client.player;
        if (player == null || player != client.getCameraEntity() || !client.options.getCameraType().isFirstPerson())
            return false;
        // First-person Model 读取装备槽时也会查手部模式，直接读取背包以免递归。
        var inventory = player.getInventory();
        return (inventory.getSelected().getItem() instanceof ShieldItem
                || inventory.offhand.get(0).getItem() instanceof ShieldItem) && MagicEquip.enabled(player);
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
