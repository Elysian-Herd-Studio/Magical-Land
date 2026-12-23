package top.elysianherd.magicaland.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import top.elysianherd.magicaland.client.render.PonyGuiGaze;

@Mixin({InventoryScreen.class, CreativeModeInventoryScreen.class})
public abstract class InventoryScreenMixin extends Screen {
    protected InventoryScreenMixin(Component title) { super(title); }

    @WrapOperation(
            method = "renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;renderEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphics;IIIIIFFFLnet/minecraft/world/entity/LivingEntity;)V"),
            require = 1, allow = 1)
    private void magicaland$inventoryGaze(GuiGraphics context, int left, int top, int right, int bottom, int scale, float yOffset,
            float offsetX, float offsetY, LivingEntity entity, Operation<Void> original,
            GuiGraphics screenContext, float delta, int mouseX, int mouseY) {
        try (var scope = PonyGuiGaze.begin(this, entity, mouseX, mouseY, width, height)) {
            original.call(context, left, top, right, bottom, scale, yOffset, offsetX, offsetY, entity);
        }
    }
}
