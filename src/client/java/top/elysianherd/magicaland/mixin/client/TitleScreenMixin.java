package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import com.mojang.math.Axis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.gui.PonyManagerScreen;
import top.elysianherd.magicaland.client.gui.ponycustom.PreviewProjection;
import top.elysianherd.magicaland.client.gui.ponycustom.PonyPreviewRenderer;

/**
 * 主菜单右下角小马模型与管理入口。
 */
@Mixin(TitleScreen.class)
public class TitleScreenMixin {

    @Unique
    private static PonyPreviewRenderer titlePonyRenderer;

    @Inject(method = "init", at = @At("TAIL"))
    private void magicaland$onInit(CallbackInfo ci) {
        String mode = Config.getInstance().mainMenuPonyButton;
        if ("hidden".equals(mode)) return;

        Minecraft client = Minecraft.getInstance();
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();

        int buttonWidth = 80;
        int buttonHeight = 20;
        int padding = 15;

        int x = screenWidth - buttonWidth - padding;
        int y = screenHeight - buttonHeight - padding - 20;

        Button ponyButton = Button.builder(
                Component.translatable("text.magicaland.pony_manager.title"),
                button -> client.setScreen(
                        new PonyManagerScreen((Screen) (Object) this)))
                .bounds(x, y, buttonWidth, buttonHeight)
                .build();

        ((ScreenAccessor) this).invokeAddDrawableChild(ponyButton);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void magicaland$onRender(GuiGraphics context, int mouseX, int mouseY, float delta,
            CallbackInfo ci) {
        String mode = Config.getInstance().mainMenuPonyButton;
        if (!"all".equals(mode)) return;

        if (titlePonyRenderer == null) titlePonyRenderer = new PonyPreviewRenderer();

        Minecraft client = Minecraft.getInstance();
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();

        int btnHeight = 20;
        int padding = 15;
        int btnX = screenWidth - 80 - padding;
        int btnCenterX = btnX + 40;
        int btnTopY = screenHeight - btnHeight - padding;

        int modelX = btnCenterX;
        int modelY = btnTopY - 60;

        float modelScale = 35.0f;

        context.pose().pushPose();

        context.pose().translate(modelX, modelY, 200);
        context.pose().scale(modelScale, modelScale, modelScale);
        PreviewProjection.screenAxes(context.pose());
        context.pose().mulPose(Axis.YP.rotationDegrees(155.0f));
        context.pose().mulPose(Axis.XP.rotationDegrees(-10.0f));

        // 与捏马页面相同的轴心偏移
        context.pose().pushPose();
        context.pose().translate(-0.5f, -1.5f, -0.7f);

        try {
            titlePonyRenderer.renderTitle(context, delta);
        } finally {
            context.pose().popPose();
            context.pose().popPose();
        }
    }
}
