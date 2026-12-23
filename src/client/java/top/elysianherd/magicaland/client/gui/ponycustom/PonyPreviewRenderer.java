package top.elysianherd.magicaland.client.gui.ponycustom;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import com.mojang.math.Axis;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.loading.FileLoader;
import software.bernie.geckolib.loading.object.BakedModelFactory;
import software.bernie.geckolib.loading.object.GeometryTree;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.client.model.GeckoPlayerAnimatable;
import top.elysianherd.magicaland.client.model.GeckoPlayerModel;
import top.elysianherd.magicaland.client.model.PonyPreviewAnimatable;
import top.elysianherd.magicaland.client.render.PonyGuiGaze;
import top.elysianherd.magicaland.client.render.PonyRenderer;

public final class PonyPreviewRenderer extends PonyRenderer implements AutoCloseable {
    private final PonyPreviewAnimatable ponyAnimatable = new PonyPreviewAnimatable();

    public PonyPreviewRenderer() { super(new PreviewModel()); }

    public void renderCustomization(GuiGraphics context, ModelConfig config, Rect area, PreviewCamera.Pose pose,
            long now, float delta, int mouseX, int mouseY, PreviewControls controls, ItemStack satchel) {
        satchelPreview = satchel;
        try {
            renderEditor(context, config, area, pose, now, delta, mouseX, mouseY, controls);
        } finally {
            satchelPreview = ItemStack.EMPTY;
        }
    }

    public void renderEditor(GuiGraphics context, ModelConfig config, Rect area, PreviewCamera.Pose pose,
            long now, float delta, int mouseX, int mouseY, PreviewControls controls) {
        renderEditor(context, config, area, pose, now, delta, mouseX, mouseY, controls, null);
    }

    void renderEditor(GuiGraphics context, ModelConfig config, Rect area, PreviewCamera.Pose pose,
            long now, float delta, int mouseX, int mouseY, PreviewControls controls, Runnable overlay) {
        PreviewLandscape.draw(context, area, pose, controls.perspective(), controls.scene(), controls.time());
        try (var projection = PreviewProjection.begin(context, area, pose, controls.perspective(), false)) {
            PreviewLightingRig.apply();
            controls.applyLight();
            spreadPreviewWings = overlay == null && config.showWings && WingColorControls.previewOpen();
            magicPreviewTicks = overlay == null && config.showHorn ? MagicPreview.ticks(now) : -1;
            magicPreviewProgress = MagicPreview.progress(magicPreviewTicks);
            context.pose().translate(-.5f, -.51f, -.5f);
            drawPony(context, config, now, delta, mouseX, mouseY);
            if (overlay != null) {
                context.bufferSource().endBatch();
                overlay.run();
            } else if (magicPreviewTicks >= 0) {
                context.bufferSource().endBatch();
                MagicPreview.draw(context, config, magicPreviewTicks, magicPreviewProgress);
            }
        } finally {
            spreadPreviewWings = false;
            magicPreviewTicks = -1;
            magicPreviewProgress = 0;
            clearOverride();
        }
    }

    public void renderPreview(GuiGraphics context, ModelConfig config, Rect area, PreviewCamera.Pose pose,
            long now, float delta, int mouseX, int mouseY) {
        context.flush();
        float[] previousColor = RenderSystem.getShaderColor().clone();
        context.enableScissor(area.x(), area.y(), area.right(), area.bottom());
        var matrices = context.pose();
        matrices.pushPose();
        try {
            RenderSystem.setShaderColor(1, 1, 1, 1);
            PreviewLightingRig.apply();
            matrices.translate(area.x() + area.width() * .5f, area.y() + area.height() * .5f, 150);
            matrices.scale(pose.scale(), pose.scale(), pose.scale());
            PreviewProjection.screenAxes(matrices);
            matrices.mulPose(Axis.YP.rotationDegrees(pose.yaw()));
            matrices.mulPose(Axis.XP.rotationDegrees(pose.pitch()));
            matrices.translate(-pose.x() - .5f, -pose.y() - .51f, -pose.z() - .5f);
            drawPony(context, config, now, delta, mouseX, mouseY);
        } finally {
            try {
                context.flush();
            } finally {
                clearOverride();
                matrices.popPose();
                context.disableScissor();
                Lighting.setupFor3DItems();
                RenderSystem.setShaderColor(previousColor[0], previousColor[1], previousColor[2], previousColor[3]);
            }
        }
    }

    public void renderTitle(GuiGraphics context, float delta) {
        ponyAnimatable.beginFrame(System.nanoTime());
        RenderType layer = getRenderType(ponyAnimatable, getTextureLocation(ponyAnimatable),
                context.bufferSource(), delta);
        if (layer != null)
            render(context.pose(), ponyAnimatable, context.bufferSource(), layer,
                    context.bufferSource().getBuffer(layer), 0xF000F0, delta);
    }

    private void drawPony(GuiGraphics context, ModelConfig config, long now, float delta, int mouseX, int mouseY) {
        ponyAnimatable.beginFrame(now);
        ponyAnimatable.setPlayer(Minecraft.getInstance().player);
        setOverrideConfig(config);
        RenderType layer = getRenderType(ponyAnimatable, getTextureLocation(ponyAnimatable),
                context.bufferSource(), delta);
        if (layer == null) return;
        var consumer = context.bufferSource().getBuffer(layer);
        var window = Minecraft.getInstance().getWindow();
        try (var gaze = PonyGuiGaze.begin(this, ponyAnimatable.getPlayer(), mouseX, mouseY,
                window.getGuiScaledWidth(), window.getGuiScaledHeight())) {
            render(context.pose(), ponyAnimatable, context.bufferSource(), layer, consumer, 0xF000F0, delta);
        }
    }

    @Override
    public RenderType getRenderType(GeckoPlayerAnimatable animatable, ResourceLocation texture,
            MultiBufferSource buffers, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }

    @Override
    public void close() {
        clearOverride();
        ponyAnimatable.reset();
    }

    private static final class PreviewModel extends GeckoPlayerModel {
        private BakedGeoModel sharedSource, previewModel;

        @Override
        public BakedGeoModel getBakedModel(ResourceLocation location) {
            BakedGeoModel source = super.getBakedModel(location);
            if (source != sharedSource) {
                var raw = FileLoader.loadModelFile(location, Minecraft.getInstance().getResourceManager());
                previewModel = BakedModelFactory.getForNamespace(location.getNamespace())
                        .constructGeoModel(GeometryTree.fromModel(raw));
                // 每个预览只修改自己的动画骨骼。
                getAnimationProcessor().setActiveModel(previewModel);
                sharedSource = source;
            }
            return previewModel;
        }

        @Override
        public void handleAnimations(GeckoPlayerAnimatable animatable, long instanceId,
                AnimationState<GeckoPlayerAnimatable> state, float partialTick) {
            ((PonyPreviewAnimatable) animatable).prepareAnimationFrame(instanceId, state);
            super.handleAnimations(animatable, instanceId, state, partialTick);
        }

        @Override
        public void applyMolangQueries(AnimationState<GeckoPlayerAnimatable> state, double animTime) {
            if (Minecraft.getInstance().level == null) return;
            super.applyMolangQueries(state, animTime);
        }
    }
}
