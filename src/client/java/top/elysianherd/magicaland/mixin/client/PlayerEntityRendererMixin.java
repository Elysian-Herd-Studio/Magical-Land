package top.elysianherd.magicaland.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;
import top.elysianherd.magicaland.client.api.AppearanceAnatomy;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.model.GeckoPlayerAnimatable;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.*;
import top.elysianherd.magicaland.client.animation.ClientBoat;
import top.elysianherd.magicaland.client.animation.ClientMinecart;
import top.elysianherd.magicaland.client.animation.ClientStorm;
import top.elysianherd.magicaland.client.render.MinecartTransform;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.animation.ClientWingFlight;
import top.elysianherd.magicaland.client.animation.ClientAetherFlight;
import top.elysianherd.magicaland.network.NetworkHandler;

import java.util.Map;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.VertexConsumer;

@Mixin(PlayerRenderer.class)
public abstract class PlayerEntityRendererMixin
    extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    @Unique
    private final Map<UUID, GeckoPlayerAnimatable> ponyAnimatables = new HashMap<>();

    @Unique
    private final Map<UUID, PonyRenderer> ponyRenderers = new HashMap<>();

    @Unique
    private ClientLevel trackedWorld;

    @Unique
    private int playerStateCleanupTimer;

    @Unique
    private boolean magicaland$featuresOnly;

    @Shadow
    private void setModelProperties(AbstractClientPlayer player) {}

    @Unique
    private static final Map<UUID, Float> flightRolls = new HashMap<>();

    public PlayerEntityRendererMixin(EntityRendererProvider.Context ctx,
            PlayerModel<AbstractClientPlayer> model, float shadowRadius) {
        super(ctx, model, shadowRadius);
    }

    /**
     * 核心渲染注入：决定使用 pony 模型还是原版模型。
     * 
     * 判定逻辑：
     * 1. replacePlayerModel=false → 走原版渲染（不取消）
     * 2. 渲染的是本地玩家 → 使用本地活跃模型
     * 3. 渲染的是远程玩家：
     *    a. 服务端有mod 且 该玩家有远程模型配置 → 使用远程模型
     *    b. 服务端无mod 或 该玩家无模型 → 走原版渲染（不取消）
     */
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void onRender(AbstractClientPlayer player, float f, float g, PoseStack matrixStack,
            MultiBufferSource vertexConsumerProvider, int i, CallbackInfo ci) {
        cleanupPlayerStates();
        if (!Config.getInstance().replacePlayerModel) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        boolean isSelf = client.player != null && player.getUUID().equals(client.player.getUUID());
        GeckoPlayerAnimatable ponyAnimatable = ponyAnimatables.computeIfAbsent(player.getUUID(),
                ignored -> new GeckoPlayerAnimatable());
        PonyRenderer ponyRenderer = ponyRenderers.computeIfAbsent(player.getUUID(), ignored -> new PonyRenderer());

        ModelConfig configToUse;
        if (isSelf) {
            configToUse = ModelManager.getAppliedModel();
            if (configToUse == null) {
                return;
            }
            ponyRenderer.clearOverride();
        } else {
            if (NetworkHandler.serverHasMod && ClientNetworkHandler.remoteModels.containsKey(player.getUUID())) {
                configToUse = ClientNetworkHandler.remoteModels.get(player.getUUID());
                ponyRenderer.setOverrideConfig(configToUse);
            } else {
                return;
            }
        }

        boolean worldPose = PonyBodyYaw.worldPose();
        boolean sleeping = player.isSleeping();
        if (worldPose && sleeping) {
            flightRolls.remove(player.getUUID());
            ItemLevitation.forget(player, true, false);
            ItemLevitation.forget(player, false, false);
            var camera = client.gameRenderer.getMainCamera();
            if (camera.getEntity() == player && !camera.isDetached()) {
                ponyRenderer.clearOverride();
                ci.cancel();
                return;
            }
        }

        configToUse = AppearanceAnatomy.apply(player.getUUID(), configToUse);
        ponyRenderer.setOverrideConfig(configToUse);
        ponyAnimatable.setPlayer(player);

        PonyVisibility visibility = PonyRenderer.visibilityFor(player, isBodyVisible(player));
        if (visibility == PonyVisibility.HIDDEN) {
            // 原版仍需绘制隐身玩家的装备和持握物。
            ponyRenderer.clearOverride();
            return;
        }

        matrixStack.pushPose();
        var cart = worldPose && !sleeping && player.isAlive() && player.getVehicle() instanceof net.minecraft.world.entity.vehicle.AbstractMinecart vehicleCart
                ? MinecartTransform.sample(vehicleCart, g) : null;
        var cartFrame = cart == null ? null : ClientMinecart.frame(player, g, cart);
        var boatFrame = worldPose && !sleeping && player.isAlive() && player.getVehicle() instanceof net.minecraft.world.entity.vehicle.Boat
                ? ClientBoat.frame(player, g) : null;
        boolean onBoard = cart != null || boatFrame != null;
        // 原版玩家渲染先下移两像素，小马的蹲姿已在动作中完成。
        if (worldPose && !sleeping && !onBoard && player.isCrouching()) matrixStack.translate(0, .125, 0);

        var view = worldPose ? PonyRenderView.world(client, player) : PonyRenderView.NORMAL;
        if (worldPose && !sleeping && !onBoard && !ponyAnimatable.isPlayingEmote()) {
            boolean firstPerson = view != PonyRenderView.NORMAL;
            if (configToUse.showWings) ClientWingFlight.translate(matrixStack, player, g, firstPerson);
            else ClientAetherFlight.translate(matrixStack, player, g, firstPerson);
        }
        org.joml.Matrix4f gazeFrame = new org.joml.Matrix4f(matrixStack.last().pose());

        var wingPose = sleeping || onBoard || ponyAnimatable.isPlayingEmote() ? null : PonyRenderer.wingFlightPoseFor(player);

        if (cart != null) {
            flightRolls.remove(player.getUUID());
            boolean reversed = cartFrame.reversed(cart.yaw());
            if (view == PonyRenderView.NORMAL) cart.apply(matrixStack, player, g, reversed);
            else cart.applyFirstPerson(matrixStack, player, reversed);
        } else if (boatFrame != null) {
            flightRolls.remove(player.getUUID());
            BoatTransform.apply(matrixStack, player, g, boatFrame, view);
        } else if (wingPose != null) {
            flightRolls.remove(player.getUUID());
            matrixStack.translate(0, .8, 0);
            matrixStack.mulPose(PonyWingFlightMath.rotation(wingPose));
            matrixStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180));
            matrixStack.translate(0, -.8, 0);
        } else if (sleeping) {
            float yaw = worldPose ? magicaland$alignToBed(matrixStack, player, g) : PonyBodyYaw.sample(player, g);
            matrixStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        } else {
            float bodyYaw = PonyBodyYaw.sample(player, g);
            matrixStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F - bodyYaw));

            if (!configToUse.showWings) {
                flightRolls.remove(player.getUUID());
            } else if (PonyFlightVisuals.flying(player) && ClientWingFlight.dashing(player)) {
                float yawDelta = net.minecraft.util.Mth
                        .wrapDegrees(player.yBodyRot - player.yBodyRotO);
                float targetRoll = net.minecraft.util.Mth.clamp(yawDelta * -2.5F, -30.0F, 30.0F);
                float currentRoll = flightRolls.getOrDefault(player.getUUID(), 0.0F);
                currentRoll = net.minecraft.util.Mth.lerp(0.15F, currentRoll, targetRoll);
                flightRolls.put(player.getUUID(), currentRoll);

                matrixStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(currentRoll));
            } else if (flightRolls.containsKey(player.getUUID())) {
                float currentRoll = flightRolls.get(player.getUUID());
                currentRoll = net.minecraft.util.Mth.lerp(0.15F, currentRoll, 0.0F);
                if (Math.abs(currentRoll) < 0.1F) {
                    flightRolls.remove(player.getUUID());
                } else {
                    flightRolls.put(player.getUUID(), currentRoll);
                    matrixStack
                            .mulPose(com.mojang.math.Axis.ZP.rotationDegrees(currentRoll));
                }
            }
        }

        double yOffset = -0.5;
        if (!sleeping && !onBoard && player.isPassenger())
            yOffset += PonySeat.modelOffset(player, worldPose);

        matrixStack.translate(-0.5, yOffset, -0.5 + (onBoard ? 0 : view.bodyOffsetZ()));

        ponyRenderer.setBodyVisibility(visibility);
        ponyRenderer.setGazeFrame(gazeFrame, g);
        ponyRenderer.setFlightFrame(sleeping || onBoard ? PonyFlightVisuals.Frame.NONE
                : PonyFlightVisuals.sample(player, configToUse, g));
        ponyRenderer.setWingFlightPose(wingPose);
        ponyAnimatable.setMinecartFrame(cartFrame);
        ponyAnimatable.setBoatFrame(boatFrame);
        ponyRenderer.setView(view);
        try {
            RenderType renderLayer = ponyRenderer.getRenderType(ponyAnimatable,
                    ponyRenderer.getTextureLocation(ponyAnimatable), vertexConsumerProvider, g);
            VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(renderLayer);
            ponyRenderer.render(matrixStack, ponyAnimatable, vertexConsumerProvider, renderLayer,
                    vertexConsumer, i, g);
        } finally {
            ponyRenderer.setView(PonyRenderView.NORMAL);
            ponyRenderer.setBodyVisibility(PonyVisibility.VISIBLE);
            ponyRenderer.setGazeFrame(null, 0);
            ponyRenderer.setFlightFrame(PonyFlightVisuals.Frame.NONE);
            ponyRenderer.setWingFlightPose(null);
            ponyAnimatable.setMinecartFrame(null);
            ponyAnimatable.setBoatFrame(null);
        }

        var storm = worldPose && view == PonyRenderView.NORMAL ? ClientStorm.frame(player, g) : null;
        if (visibility == PonyVisibility.VISIBLE && !PonyHeldItems.hideForSleep(player) && view.rendersItems()
                && (storm == null || !storm.xray()))
            this.renderMagicHeldItem(player, configToUse, matrixStack, vertexConsumerProvider, i, g, gazeFrame, ponyRenderer);

        matrixStack.popPose();

        if (visibility != PonyVisibility.VISIBLE) {
            boolean previousFeaturesOnly = magicaland$featuresOnly;
            magicaland$featuresOnly = true;
            try {
                setModelProperties(player);
                super.render(player, f, g, matrixStack, vertexConsumerProvider, i);
            } finally {
                magicaland$featuresOnly = previousFeaturesOnly;
            }
        } else if (this.shouldShowName(player)) {
            this.renderNameTag(player, player.getDisplayName(), matrixStack, vertexConsumerProvider, i, g);
        }

        ponyRenderer.clearOverride();

        ci.cancel();
    }

    @Override
    protected RenderType getRenderType(AbstractClientPlayer player, boolean visible, boolean translucent,
            boolean outline) {
        return magicaland$featuresOnly ? null : super.getRenderType(player, visible, translucent, outline);
    }

    @Unique
    private static float magicaland$alignToBed(PoseStack matrices, AbstractClientPlayer player, float partial) {
        var bed = player.getSleepingPos().orElse(null);
        var direction = player.getBedOrientation();
        if (bed == null || direction == null || !direction.getAxis().isHorizontal())
            return Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot);

        // 床头退半格到床心，抵消世界渲染插值和 GeckoLib 的 0.01 格抬高。
        double x = Mth.lerp(partial, player.xOld, player.getX());
        double y = Mth.lerp(partial, player.yOld, player.getY());
        double z = Mth.lerp(partial, player.zOld, player.getZ());
        matrices.translate(bed.getX() + .5 - direction.getStepX() * .5 - x, bed.getY() + 9 / 16.0 - .01 - y,
                bed.getZ() + .5 - direction.getStepZ() * .5 - z);
        return direction.toYRot();
    }

    @Unique
    private void cleanupPlayerStates() {
        Minecraft client = Minecraft.getInstance();
        if (client.level != trackedWorld) {
            ponyAnimatables.clear();
            ponyRenderers.clear();
            flightRolls.clear();
            trackedWorld = client.level;
            playerStateCleanupTimer = 0;
            return;
        }
        if (client.level == null || ++playerStateCleanupTimer < 100) {
            return;
        }
        playerStateCleanupTimer = 0;

        Set<UUID> loadedPlayers = new HashSet<>();
        for (AbstractClientPlayer loadedPlayer : client.level.players()) {
            loadedPlayers.add(loadedPlayer.getUUID());
        }
        ponyAnimatables.keySet().removeIf(uuid -> !loadedPlayers.contains(uuid));
        ponyRenderers.keySet().removeIf(uuid -> !loadedPlayers.contains(uuid));
        flightRolls.keySet().removeIf(uuid -> !loadedPlayers.contains(uuid));
    }

    @Unique
    private final GlowingItem magicItemRenderer = new GlowingItem();

    @Unique
    private void renderMagicHeldItem(AbstractClientPlayer player, ModelConfig modelConfig, PoseStack matrices,
            MultiBufferSource vertexConsumers, int light, float tickDelta, org.joml.Matrix4f entityFrame, PonyRenderer ponyRenderer) {
        boolean enableHornEffect = modelConfig == null || modelConfig.showHorn;

        // 如果 showHorn 为 false，不渲染发光手持物品
        if (!enableHornEffect) {
            ItemLevitation.forget(player, true, false);
            ItemLevitation.forget(player, false, false);
            return;
        }

        net.minecraft.world.item.ItemStack mainHandStack = MagicEquip.visualStack(player, true, tickDelta);
        net.minecraft.world.item.ItemStack offHandStack = MagicEquip.visualStack(player, false, tickDelta);

        if (mainHandStack.isEmpty() && offHandStack.isEmpty())
            return;

        float swingProgress = player.getAttackAnim(tickDelta);
        net.minecraft.world.entity.HumanoidArm mainArm = player.getMainArm();

        boolean isSneaking = player.isShiftKeyDown();
        float pitch = player.getViewXRot(tickDelta);

        if (!mainHandStack.isEmpty()) {
            boolean isRightArm = mainArm == net.minecraft.world.entity.HumanoidArm.RIGHT;
            renderHandItem(player, modelConfig, mainHandStack, matrices, vertexConsumers, light, tickDelta, true,
                    isRightArm, isSneaking, swingProgress, pitch, entityFrame, ponyRenderer);
        }

        if (!offHandStack.isEmpty()) {
            boolean isRightArm = mainArm == net.minecraft.world.entity.HumanoidArm.LEFT;
            renderHandItem(player, modelConfig, offHandStack, matrices, vertexConsumers, light, tickDelta, false,
                    isRightArm, isSneaking, swingProgress, pitch, entityFrame, ponyRenderer);
        }
    }

    @Unique
    private void renderHandItem(AbstractClientPlayer player, ModelConfig modelConfig,
            net.minecraft.world.item.ItemStack stack,
            PoseStack matrices, MultiBufferSource vertexConsumers, int light, float tickDelta,
            boolean isMainHand, boolean isRightArm, boolean isSneaking,
            float swingProgress, float pitch, org.joml.Matrix4f entityFrame, PonyRenderer ponyRenderer) {
        if (MagicEquip.scale(player, isMainHand, tickDelta) <= MagicEquipMotion.MIN_VISIBLE_SCALE) return;
        matrices.pushPose();

        if (isSneaking) {
            matrices.translate(0.0, -0.2, 0.0);
            matrices.translate(0.5, 1.0, 0.5);
            matrices.mulPose(com.mojang.math.Axis.XP.rotationDegrees(28.6F));
            matrices.translate(-0.5, -1.0, -0.5);
        }

        var pivot = MagicEquipMotion.pivot(!isRightArm);
        var grip = MagicEquipMotion.grip(!isRightArm);
        matrices.translate(pivot.x(), pivot.y(), pivot.z());
        org.joml.Matrix4f anchorFrame = new org.joml.Matrix4f(matrices.last().pose())
                .translate((float) grip.x(), (float) grip.y(), (float) grip.z());
        var entrance = MagicEquipMotion.offset(MagicEquip.progress(player, isMainHand, tickDelta), !isRightArm, false);
        matrices.translate(entrance.x(), entrance.y(), entrance.z());

        float armPitch = 0.0F;
        float armYaw = 0.0F;
        float armRoll = 0.0F;

        if (player.isPassenger()) {
            armPitch = -0.62F;
        }

        armPitch += pitch * ((float) Math.PI / 180F) * 0.1F;

        if (swingProgress > 0.0F) {
            net.minecraft.world.InteractionHand activeHand = player.swingingArm;
            boolean isSwingingArm = (activeHand == net.minecraft.world.InteractionHand.MAIN_HAND && isMainHand)
                    || (activeHand == net.minecraft.world.InteractionHand.OFF_HAND && !isMainHand);
            if (activeHand == null) {
                isSwingingArm = isMainHand;
            }

            if (isSwingingArm) {
                float swing1 = net.minecraft.util.Mth.sin(swingProgress * (float) Math.PI);
                float swing2 = net.minecraft.util.Mth
                        .sin(net.minecraft.util.Mth.sqrt(swingProgress) * (float) Math.PI);
                armPitch -= swing2 * 1.2F + swing1 * 0.4F;
                armYaw += isRightArm ? swing2 * 0.4F : -swing2 * 0.4F;
                armRoll += isRightArm ? swing1 * 0.2F : -swing1 * 0.2F;
            }
        }

        matrices.mulPose(com.mojang.math.Axis.ZP.rotation(armRoll));
        matrices.mulPose(com.mojang.math.Axis.YP.rotation(armYaw));
        matrices.mulPose(com.mojang.math.Axis.XP.rotation(armPitch));

        matrices.translate(grip.x(), grip.y(), grip.z());

        boolean isTridentUsing = stack.is(net.minecraft.world.item.Items.TRIDENT) && player.isUsingItem()
                && player.getUseItem() == stack;
        if (isTridentUsing && Config.getInstance().replacePlayerModel) {
            matrices.translate(0.0, 1.0, 0.0);
            matrices.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90.0F));
        }
        int glowColor = GlowingItem.getGlowColor(modelConfig);
        net.minecraft.client.renderer.entity.ItemRenderer itemRenderer = net.minecraft.client.Minecraft.getInstance()
                .getItemRenderer();

        net.minecraft.world.item.ItemDisplayContext mode = isRightArm
                ? net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                : net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND;

        var consumption = ponyRenderer.magicConsumption(isMainHand);
        if (consumption.weight() > 0) {
            var display = itemRenderer.getModel(stack, player.level(), player,
                    net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).getTransforms().getTransform(mode);
            var translation = new org.joml.Vector3f(display.translation);
            if (!isRightArm) translation.x = -translation.x;
            PonyMagicConsumption.apply(matrices, anchorFrame,
                    ponyRenderer.magicMouthFrame(), consumption, translation);
        }
        LevitationTrail trail = ItemLevitation.applyWorld(player, stack, isMainHand, !isRightArm,
                matrices, entityFrame, anchorFrame, tickDelta);

        magicItemRenderer.renderItemWithGlow(
                itemRenderer, player, stack,
                mode,
                !isRightArm, matrices, vertexConsumers, player.level(),
                light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, glowColor, true, trail);

        matrices.popPose();
    }

    @Inject(method = "renderRightHand", at = @At("HEAD"), cancellable = true)
    private void onRenderRightArm(PoseStack matrices, MultiBufferSource vertexConsumers, int light,
            AbstractClientPlayer player, CallbackInfo ci) {
        ModelConfig modelConfig = AppearanceAnatomy.apply(
                player.getUUID(), ModelManager.getAppliedModel());

        // 小马第一人称不显示人类手臂，物品动作仍交给原版。
        if (Config.getInstance().replacePlayerModel && modelConfig != null) {
            ci.cancel();
        }
    }

    @Inject(method = "renderLeftHand", at = @At("HEAD"), cancellable = true)
    private void onRenderLeftArm(PoseStack matrices, MultiBufferSource vertexConsumers, int light,
            AbstractClientPlayer player, CallbackInfo ci) {
        ModelConfig modelConfig = AppearanceAnatomy.apply(
                player.getUUID(), ModelManager.getAppliedModel());

        // 小马第一人称不显示人类手臂，物品动作仍交给原版。
        if (Config.getInstance().replacePlayerModel && modelConfig != null) {
            ci.cancel();
        }
    }
}
