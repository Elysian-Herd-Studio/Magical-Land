package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;
import com.mojang.math.Axis;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.elysianherd.magicaland.client.api.AppearanceAnatomy;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.render.GlowingItem;
import top.elysianherd.magicaland.client.render.ItemLevitation;
import top.elysianherd.magicaland.client.render.LevitationTrail;
import top.elysianherd.magicaland.client.render.MagicEquip;
import top.elysianherd.magicaland.client.render.MagicEquipMotion;
import top.elysianherd.magicaland.client.render.PonyMouthItem;

/** 第一人称嘴叼物品与魔法持物。 */
@Mixin(ItemInHandRenderer.class)
public class HeldItemRendererMixin {

    @Unique
    private final GlowingItem magicItemRenderer = new GlowingItem();

    @Unique
    private boolean magicaland$equipPose;
    @Unique private boolean magicaland$equipMainHand;
    @Unique private float magicaland$equipDelta;
    @Unique private boolean magicaland$mapScalePose;
    @Unique private InteractionHand magicaland$mouthHand;

    @Shadow
    private void renderMap(PoseStack matrices, MultiBufferSource buffers, int light, ItemStack stack) {}

    @ModifyArgs(method = "renderHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/player/LocalPlayer;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private void magicaland$emptyHandTransition(Args args) {
        AbstractClientPlayer player = args.get(0);
        float delta = args.get(1);
        boolean main = args.get(3) == InteractionHand.MAIN_HAND;
        if (!Config.getInstance().firstPersonMagicGlow
                || !MagicEquip.overrideFirstPerson(player, main, delta, args.get(5), args.get(6))) return;
        ItemStack visual = MagicEquip.visualStack(player, main, delta);
        args.set(5, visual);
        args.set(6, 0f);
        if ((main ? player.getMainHandItem() : player.getOffhandItem()).isEmpty()) args.set(4, 0f);
    }

    @ModifyArgs(method = "renderTwoHandedMap", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderMap(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/item/ItemStack;)V"))
    private void magicaland$retainedMap(Args args) {
        var client = Minecraft.getInstance();
        if (client.player == null || !Config.getInstance().firstPersonMagicGlow
                || (!MagicEquip.instantSwap(client.player, client.getTimer().getGameTimeDeltaPartialTick(true))
                && !MagicEquip.transitioning(client.player, true, client.getTimer().getGameTimeDeltaPartialTick(true))
                && !MagicEquip.firstPersonHandoff(client.player, true, client.getTimer().getGameTimeDeltaPartialTick(true)))) return;
        ItemStack visual = MagicEquip.visualStack(client.player, true, client.getTimer().getGameTimeDeltaPartialTick(true));
        if (visual.is(Items.FILLED_MAP)) args.set(3, visual);
    }

    // First-person Model 可在方法入口取消绘制，确认绘制后再压栈。
    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0), cancellable = true)
    private void magicaland$beginEquipPose(AbstractClientPlayer player, float delta, float pitch, InteractionHand hand,
            float swing, ItemStack stack, float equip, PoseStack matrices, MultiBufferSource buffers, int light,
            CallbackInfo ci) {
        if (hand == magicaland$mouthHand) {
            ci.cancel();
            return;
        }
        magicaland$equipMainHand = hand == InteractionHand.MAIN_HAND;
        magicaland$equipDelta = delta;
        magicaland$equipPose = Config.getInstance().firstPersonMagicGlow && MagicEquip.enabled(player)
                && MagicEquip.transitioning(player, hand == InteractionHand.MAIN_HAND, delta);
        if (!magicaland$equipPose) return;
        matrices.pushPose();
        boolean left = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT);
        MagicEquip.firstPersonPath(player, hand == InteractionHand.MAIN_HAND, left, matrices, delta);
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void magicaland$endEquipPose(AbstractClientPlayer player, float delta, float pitch, InteractionHand hand,
            float swing, ItemStack stack, float equip, PoseStack matrices, MultiBufferSource buffers, int light,
            CallbackInfo ci) {
        if (magicaland$equipPose) matrices.popPose();
        magicaland$equipPose = false;
    }

    @Inject(method = "renderMap", at = @At("HEAD"), cancellable = true)
    private void magicaland$beginMapScale(PoseStack matrices, MultiBufferSource buffers, int light,
            ItemStack stack, CallbackInfo ci) {
        magicaland$mapScalePose = false;
        if (!magicaland$equipPose) return;
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        float scale = MagicEquip.scale(player, magicaland$equipMainHand, magicaland$equipDelta);
        if (scale <= MagicEquipMotion.MIN_VISIBLE_SCALE) { ci.cancel(); return; }
        if (scale < 1) {
            matrices.pushPose();
            matrices.scale(scale, scale, scale);
            magicaland$mapScalePose = true;
        }
    }

    @Inject(method = "renderMap", at = @At("RETURN"))
    private void magicaland$endMapScale(PoseStack matrices, MultiBufferSource buffers, int light,
            ItemStack stack, CallbackInfo ci) {
        if (magicaland$mapScalePose) matrices.popPose();
        magicaland$mapScalePose = false;
    }

    @Inject(method = "renderHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/player/LocalPlayer;I)V", at = @At("HEAD"))
    private void magicaland$beginHands(float delta, PoseStack matrices, MultiBufferSource.BufferSource buffers,
            LocalPlayer player, int light, CallbackInfo ci) {
        GlowingItem.beginFirstPersonPass();
        // 在 First-person Model 决定是否取消单手绘制前，先画嘴里这一件。
        var mouth = PonyMouthItem.firstPerson(player, delta);
        magicaland$mouthHand = mouth == null ? null : mouth.hand();
        if (mouth == null) return;
        matrices.pushPose();
        try {
            mouth.apply(matrices, delta);
            if (mouth.stack().is(Items.FILLED_MAP)) {
                renderMap(matrices, buffers, light, mouth.stack());
            } else {
                Minecraft.getInstance().getItemRenderer().renderStatic(player, mouth.stack(), ItemDisplayContext.NONE,
                        mouth.left(), matrices, buffers, player.level(), light, OverlayTexture.NO_OVERLAY,
                        player.getId() * 2 + (mouth.hand() == InteractionHand.MAIN_HAND ? 0 : 1));
            }
        } finally { matrices.popPose(); }
    }

    @Inject(method = "renderHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/player/LocalPlayer;I)V", at = @At("TAIL"))
    private void magicaland$endHands(float delta, PoseStack matrices, MultiBufferSource.BufferSource buffers,
            LocalPlayer player, int light, CallbackInfo ci) {
        magicaland$mouthHand = null;
        GlowingItem.endFirstPersonPass(buffers);
    }

    @Redirect(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V"))
    private void redirectRenderItem(ItemRenderer instance, LivingEntity entity, ItemStack item,
            ItemDisplayContext renderMode, boolean leftHanded, PoseStack matrices,
            MultiBufferSource vertexConsumers, Level world, int light, int overlay, int seed) {
        if (renderMode.firstPerson() && Config.getInstance().firstPersonMagicGlow && MagicEquip.enabled(entity)) {
            boolean main = magicaland$isMainHand(entity, leftHanded);
            if (MagicEquip.visualStack(entity, main, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true)).isEmpty()) return;
            if (MagicEquip.scale(entity, main, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true)) <= MagicEquipMotion.MIN_VISIBLE_SCALE) return;
        }
        boolean isThirdPerson = renderMode == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || renderMode == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        boolean isTridentUsing = isThirdPerson && item.is(Items.TRIDENT) && entity.isUsingItem()
                && entity.getUseItem() == item;

        matrices.pushPose();

        if (isTridentUsing && entity instanceof AbstractClientPlayer && Config.getInstance().replacePlayerModel) {
            matrices.mulPose(Axis.XP.rotationDegrees(90.0F));
        }

        // 获取当前模型配置，检查 showHorn 设置
        ModelConfig modelConfig = AppearanceAnatomy.apply(
                entity.getUUID(), ModelManager.getAppliedModel());
        boolean enableHornEffect = modelConfig == null || modelConfig.showHorn;

        if (entity instanceof AbstractClientPlayer && Config.getInstance().replacePlayerModel && enableHornEffect) {
            boolean isFirstPerson = renderMode.firstPerson();

            if (isFirstPerson && !Config.getInstance().firstPersonMagicGlow) {
                ItemLevitation.forget(entity, magicaland$isMainHand(entity, leftHanded), true);
                instance.renderStatic(entity, item, renderMode, leftHanded, matrices, vertexConsumers, world, light,
                        overlay, seed);
            } else {
                matrices.pushPose();
                LevitationTrail trail = LevitationTrail.EMPTY;
                if (isFirstPerson) {
                    boolean shield = item.getItem() instanceof ShieldItem;
                    double offset = shield ? .36 : .15;
                    matrices.translate(leftHanded ? -offset : offset, shield ? 0 : .2, -.4);
                    trail = ItemLevitation.applyFirstPerson(entity, item, magicaland$isMainHand(entity, leftHanded),
                            leftHanded, matrices, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
                }
                magicItemRenderer.renderItemWithGlow(
                        instance, entity, item, renderMode, leftHanded, matrices, vertexConsumers, world, light, seed,
                        GlowingItem.getCurrentGlowColor(), true, trail);
                matrices.popPose();
            }
        } else {
            if (renderMode.firstPerson()) ItemLevitation.forget(entity, magicaland$isMainHand(entity, leftHanded), true);
            instance.renderStatic(entity, item, renderMode, leftHanded, matrices, vertexConsumers, world, light, overlay,
                    seed);
        }

        matrices.popPose();
    }

    @Unique
    private static boolean magicaland$isMainHand(LivingEntity entity, boolean left) {
        return left == (entity.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT);
    }
}
