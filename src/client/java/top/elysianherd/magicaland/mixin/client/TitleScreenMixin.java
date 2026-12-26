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

    @Unique
    private Button magicaland$presetButton;

    @Inject(method = "init", at = @At("TAIL"))
    private void magicaland$onInit(CallbackInfo ci) {
        if ("hidden".equals(Config.getInstance().mainMenuPonyButton)) {
            magicaland$presetButton = null;
            return;
        }

        Minecraft client = Minecraft.getInstance();
        Screen screen = (Screen) (Object) this;
        int buttonWidth = 80;
        int buttonHeight = 20;
        int x = screen.width - buttonWidth - 15;
        // Fabric 的 Mod Menu 经典布局会把按钮下移 12 像素，预览位置不变。
        int y = screen.height - buttonHeight - 23;

        magicaland$presetButton = Button.builder(
                Component.translatable("text.magicaland.pony_manager.title"),
                button -> client.setScreen(new PonyManagerScreen(screen)))
                .bounds(x, y, buttonWidth, buttonHeight)
                .build();

        ((ScreenAccessor) this).invokeAddDrawableChild(magicaland$presetButton);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void magicaland$onRender(GuiGraphics context, int mouseX, int mouseY, float delta,
            CallbackInfo ci) {
        Button button = magicaland$presetButton;
        if (button == null || !button.visible || !"all".equals(Config.getInstance().mainMenuPonyButton)) return;

        if (titlePonyRenderer == null) titlePonyRenderer = new PonyPreviewRenderer();

        int modelX = button.getX() + button.getWidth() / 2;
        int modelY = button.getY() - 52;
        float modelScale = 35.0f;

        var matrices = context.pose();
        matrices.pushPose();
        try {
            matrices.translate(modelX, modelY, 200);
            matrices.scale(modelScale, modelScale, modelScale);
            PreviewProjection.screenAxes(matrices);
            matrices.mulPose(Axis.YP.rotationDegrees(155.0f));
            matrices.mulPose(Axis.XP.rotationDegrees(-10.0f));
            matrices.translate(-0.5f, -1.5f, -0.7f);
            titlePonyRenderer.renderTitle(context, delta);
        } finally {
            matrices.popPose();
        }
    }
}
