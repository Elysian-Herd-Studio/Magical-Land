package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.gui.PonyManagerScreen;
import top.elysianherd.magicaland.client.gui.ponycustom.PonyPreviewRenderer;
import top.elysianherd.magicaland.client.gui.ponycustom.PreviewProjection;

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

        MinecraftClient client = MinecraftClient.getInstance();
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        int buttonWidth = 80;
        int buttonHeight = 20;
        int padding = 15;

        int x = screenWidth - buttonWidth - padding;
        int y = screenHeight - buttonHeight - padding - 20;

        ButtonWidget ponyButton = ButtonWidget.builder(
                Text.translatable("text.magicaland.pony_manager.title"),
                button -> client.setScreen(
                        new PonyManagerScreen((Screen) (Object) this)))
                .dimensions(x, y, buttonWidth, buttonHeight)
                .build();

        ((ScreenAccessor) this).invokeAddDrawableChild(ponyButton);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void magicaland$onRender(DrawContext context, int mouseX, int mouseY, float delta,
            CallbackInfo ci) {
        String mode = Config.getInstance().mainMenuPonyButton;
        if (!"all".equals(mode)) return;

        if (titlePonyRenderer == null) titlePonyRenderer = new PonyPreviewRenderer();

        MinecraftClient client = MinecraftClient.getInstance();
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        int btnHeight = 20;
        int padding = 15;
        int btnX = screenWidth - 80 - padding;
        int btnCenterX = btnX + 40;
        int btnTopY = screenHeight - btnHeight - padding;

        int modelX = btnCenterX;
        int modelY = btnTopY - 60;

        float modelScale = 35.0f;

        var matrices = context.getMatrices();
        matrices.push();
        try {
            matrices.translate(modelX, modelY, 200);
            matrices.scale(modelScale, modelScale, modelScale);
            PreviewProjection.screenAxes(matrices);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(155.0f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-10.0f));
            matrices.translate(-0.5f, -1.5f, -0.7f);
            titlePonyRenderer.renderTitle(context, delta);
        } finally {
            matrices.pop();
        }
    }
}
