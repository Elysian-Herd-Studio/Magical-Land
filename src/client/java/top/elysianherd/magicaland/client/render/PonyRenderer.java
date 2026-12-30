package top.elysianherd.magicaland.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.util.RenderUtils;
import top.elysianherd.magicaland.api.client.AppearanceOverrides;
import top.elysianherd.magicaland.client.animation.ClientAetherFlight;
import top.elysianherd.magicaland.client.animation.ClientAirMotion;
import top.elysianherd.magicaland.client.animation.ClientBrake;
import top.elysianherd.magicaland.client.animation.ClientGaze;
import top.elysianherd.magicaland.client.animation.ClientReactions;
import top.elysianherd.magicaland.client.animation.ClientStorm;
import top.elysianherd.magicaland.client.animation.StormPose;
import top.elysianherd.magicaland.client.animation.ClientSleep;
import top.elysianherd.magicaland.client.animation.ClientSwim;
import top.elysianherd.magicaland.client.animation.ClientWingFlight;
import top.elysianherd.magicaland.client.animation.PonyDirectionalGait;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.animation.PonyEmotePose;
import top.elysianherd.magicaland.client.animation.PonyFlightAnimations;
import top.elysianherd.magicaland.client.animation.ShieldClips;
import top.elysianherd.magicaland.client.animation.PonyWingFlightAnimations;
import top.elysianherd.magicaland.api.client.FlightPose;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.model.GeckoPlayerAnimatable;
import top.elysianherd.magicaland.client.model.GeckoPlayerModel;
import top.elysianherd.magicaland.client.model.PonyPreviewAnimatable;

public class PonyRenderer extends GeoObjectRenderer<GeckoPlayerAnimatable> {

    private static final Identifier PONY_BASE = new Identifier("magicaland", "textures/entity/base.png");
    private final GeckoPlayerModel ponyModel;

    private ModelConfig overrideConfig = null;
    private BodyPaintSurface.Observer paintObserver;
    private GeoBone paintRoot;
    private BodyPaintSurface.Layout paintLayout;
    private Identifier paintTexture;
    private String paintBone;
    private boolean hidePaintMane, hidePaintWings;
    protected boolean spreadPreviewWings;
    protected double magicPreviewTicks = -1;
    protected float magicPreviewProgress;
    private PonyVisibility bodyVisibility = PonyVisibility.VISIBLE;
    private PonyRenderView view = PonyRenderView.NORMAL;
    private boolean usingPalette;
    private boolean mirroredMane;
    private ManeSurfaceMasks.Mesh maneSurfaces;
    private ManeTintTextures.Surface maneSurfaceTexture;
    private VertexConsumerProvider eyeBuffers;
    private RenderLayer eyeLayer, pupilLayer;
    private EyeApertureRender eyeAperture;
    private Matrix4f gazeFrame;
    private ClientStorm.Frame stormFrame;
    private StormEffects storm;

    private boolean xray() { return storm != null && storm.xray(); }
    private float gazePartialTick;
    private PonyFlightVisuals.Frame flightFrame = PonyFlightVisuals.Frame.NONE;
    private FlightPose wingFlightPose;
    private final PonyGazeMath.Smoother gazeSmoother = new PonyGazeMath.Smoother();
    private final PonyTurnGaze turnGaze = new PonyTurnGaze();
    private final PonyGuiGaze.Tracker guiGaze = new PonyGuiGaze.Tracker();
    private final HornGlowGeometry hornGlow = new HornGlowGeometry();
    private AuraCapture auraCapture;
    private BodyFlightAura.Capture bodyAuraCapture;
    private boolean headLookActive;
    private float backwardEyes = Float.NaN;
    private final PonyBackwardHeadPose backwardHeadPose = new PonyBackwardHeadPose();
    private PonyHeldItems.Frame heldItems = PonyHeldItems.Frame.NONE;
    private final PonyHeldItemPose.HeadMotion heldHead = new PonyHeldItemPose.HeadMotion();
    private PonyCarryPose carry;
    private PonyFacePose currentFace;
    private ShieldMotion.Sample shields;
    private ShieldPose guard;

    Identifier wingPaint() { return paintTexture; }
    BodyPaintSurface.Layout wingLayout() { return paintLayout; }
    private boolean reactionFlash;
    private PonyEmoteMark emoteMark;
    private Matrix4f magicMouthFrame;
    private final PonyMagicConsumption magicConsumption = new PonyMagicConsumption();

    public Matrix4f magicMouthFrame() { return magicMouthFrame == null ? null : new Matrix4f(magicMouthFrame); }
    public PonyMagicConsumption.Pose magicConsumption(boolean main) { return magicConsumption.pose(main); }

    private static final class AuraCapture {
        final java.util.Set<RenderLayer> layers = new java.util.LinkedHashSet<>();
        final java.util.List<java.util.function.Consumer<VertexConsumer>> draws = new java.util.ArrayList<>();
    }

    @Override
    public void defaultRender(MatrixStack stack, GeckoPlayerAnimatable animatable, VertexConsumerProvider buffers,
            RenderLayer renderType, VertexConsumer buffer, float yaw, float partialTick, int light) {
        float previousEyes = backwardEyes;
        backwardEyes = Float.NaN;
        AuraCapture previous = auraCapture;
        magicMouthFrame = null;
        var player = animatable.getPlayer();
        var currentStorm = worldFlightRender() && view == PonyRenderView.NORMAL && bodyVisibility == PonyVisibility.VISIBLE
                && !animatable.isPlayingEmote() ? ClientStorm.frame(player, partialTick) : null;
        var config = getEffectiveConfig();
        boolean magicUse = gazeFrame != null && config != null && config.showHorn && player != null
                && player.isAlive() && !player.isInvisible() && !player.isSpectator() && !PonyHeldItems.hideForSleep(player);
        if (magicUse) {
            var use = PonyHeldItems.consumption(player.isUsingItem(), player.getActiveHand(), player.getActiveItem(),
                    player.getItemUseTimeLeft(), partialTick);
            magicConsumption.update(player.age + (double) partialTick, use, true,
                    player.getMainHandStack().isEmpty() ? null : player.getMainHandStack().getItem(),
                    player.getOffHandStack().isEmpty() ? null : player.getOffHandStack().getItem());
        } else magicConsumption.reset();
        PonyHeldItems.Frame previousHeld = heldItems;
        heldItems = gazeFrame == null ? PonyHeldItems.Frame.NONE : PonyHeldItems.frame(player, config, partialTick);
        if (flightFrame.curlDelta() != 0 && worldFlightRender())
            PonyFlightAnimations.resolve(getGeoModel().getAnimation(animatable, "fly"));
        if (heldItems.canGuard()) {
            ShieldClips.resolve(getGeoModel().getAnimation(animatable, "slow_walk"),
                    getGeoModel().getAnimation(animatable, "jump1"), getGeoModel().getAnimation(animatable, "jump_land"));
        }
        if (heldItems.player() != null) heldHead.update(heldItems.player().age + (double) partialTick, heldItems);
        else heldHead.reset();
        var previousShields = shields;
        var previousGuard = guard;
        shields = currentStorm == null && view.rendersItems()
                ? ShieldMotion.sample(heldItems, partialTick, worldFlightRender() && !animatable.isPlayingEmote()) : null;
        guard = shields == null ? null : shields.pose();
        boolean previousSoundPass = animatable.worldSoundPass();
        animatable.setWorldSoundPass(worldFlightRender());
        boolean previousFlash = reactionFlash;
        reactionFlash = currentStorm == null && animatable.worldSoundPass() && ClientReactions.flash(player, partialTick);
        if (wingFlightPose != null && worldFlightRender())
            PonyWingFlightAnimations.resolve(getGeoModel().getAnimation(animatable, "fly"),
                    getGeoModel().getAnimation(animatable, "fall"), getGeoModel().getAnimation(animatable, "fall_transfer"));
        BodyFlightAura.Capture previousBody = bodyAuraCapture;
        AuraCapture capture = new AuraCapture();
        auraCapture = capture;
        bodyAuraCapture = currentStorm == null ? beginBodyAura(animatable, partialTick) : null;
        var previousFrame = stormFrame;
        var previousStorm = storm;
        try {
            stormFrame = currentStorm;
            storm = currentStorm != null && currentStorm.electrified() ? new StormEffects(currentStorm) : null;
            ponyModel.selectStyles(config);
            super.defaultRender(stack, animatable, buffers, renderType, buffer, yaw, partialTick, light);
            if (storm != null) storm.finish(buffers);
            if (bodyAuraCapture != null) bodyAuraCapture.finish();
            if (!capture.draws.isEmpty()) {
                // 预览先提交整只小马；世界光晕另等全部实体与透明层完成。
                if (!HornAuraPass.isWorld() && buffers instanceof VertexConsumerProvider.Immediate immediate)
                    capture.layers.forEach(immediate::draw);
                HornAuraPass.submit(glow -> capture.draws.forEach(draw -> draw.accept(glow)));
            }
        } finally {
            stormFrame = previousFrame;
            storm = previousStorm;
            ponyModel.selectStyles(null);
            backwardEyes = previousEyes;
            guard = previousGuard;
            shields = previousShields;
            heldItems = previousHeld;
            animatable.setWorldSoundPass(previousSoundPass);
            reactionFlash = previousFlash;
            auraCapture = previous;
            bodyAuraCapture = previousBody;
        }
    }

    private BodyFlightAura.Capture beginBodyAura(GeckoPlayerAnimatable animatable, float partialTick) {
        var player = animatable.getPlayer();
        ModelConfig config = getEffectiveConfig();
        if (!worldFlightRender() || flightFrame.magic() <= 0
                || config == null || config.showWings || !config.showHorn || player == null
                || !player.isAlive() || player.isInvisible() || player.isSpectator()) return null;
        var camera = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera();
        if (player.squaredDistanceTo(camera.getPos()) > 48 * 48) return null;
        float strength = flightFrame.magic() * PonyFlightVisuals.auraBrightness(player, partialTick);
        return BodyFlightAura.begin(strength, GlowingItem.getGlowColor(config), player.age + (double) partialTick);
    }

    private boolean worldFlightRender() {
        return gazeFrame != null && HornAuraPass.isWorld() && PonyGuiGaze.current() == null;
    }

    public void setGazeFrame(Matrix4f frame, float partialTick) {
        gazeFrame = frame == null ? null : new Matrix4f(frame);
        gazePartialTick = partialTick;
    }

    public void setFlightFrame(PonyFlightVisuals.Frame frame) {
        flightFrame = frame == null ? PonyFlightVisuals.Frame.NONE : frame;
    }

    public void setWingFlightPose(FlightPose pose) { wingFlightPose = pose; }

    public static FlightPose wingFlightPoseFor(net.minecraft.client.network.AbstractClientPlayerEntity player) {
        return HornAuraPass.isWorld() && PonyGuiGaze.current() == null ? PonyFlightVisuals.wingPose(player) : null;
    }

    public PonyRenderer() {
        this(new GeckoPlayerModel());
    }

    public PonyRenderer(GeckoPlayerModel model) {
        super(model);
        this.ponyModel = model;
    }

    public static PonyVisibility visibilityFor(net.minecraft.client.network.AbstractClientPlayerEntity player,
            boolean visible) {
        var client = net.minecraft.client.MinecraftClient.getInstance();
        return PonyVisibility.select(PonyGuiGaze.current() != null, visible,
                !player.isInvisibleTo(client.player), client.hasOutline(player));
    }

    public void setBodyVisibility(PonyVisibility visibility) {
        bodyVisibility = visibility;
    }

    public void setView(PonyRenderView view) { this.view = view; }

    @Override
    public RenderLayer getRenderType(GeckoPlayerAnimatable animatable, Identifier texture,
            VertexConsumerProvider buffers, float partialTick) {
        return switch (bodyVisibility) {
            case TRANSLUCENT -> RenderLayer.getItemEntityTranslucentCull(texture);
            case OUTLINE -> RenderLayer.getOutline(texture);
            default -> super.getRenderType(animatable, texture, buffers, partialTick);
        };
    }

    @Override
    public Color getRenderColor(GeckoPlayerAnimatable animatable, float partialTick, int light) {
        return bodyVisibility == PonyVisibility.TRANSLUCENT ? Color.ofRGBA(1f, 1f, 1f, .15f)
                : super.getRenderColor(animatable, partialTick, light);
    }

    public void setOverrideConfig(ModelConfig config) {
        this.overrideConfig = config;
    }

    public void setPaintObserver(BodyPaintSurface.Observer observer) { paintObserver = observer; }

    public void setPaintVisibility(boolean hideMane, boolean hideWings) {
        hidePaintMane = hideMane;
        hidePaintWings = hideWings;
    }

    private void preparePaint(GeoBone root, ModelConfig config) {
        paintTexture = null;
        if (paintObserver == null && (config == null || !BodyPaintTextures.requiresAtlas(config))) return;
        if (paintRoot != root) {
            paintLayout = new BodyPaintSurface.Layout(root);
            paintRoot = root;
        }
        boolean editing = paintObserver != null || ModelManager.isEditing() && config == ModelManager.getActiveModel();
        paintTexture = BodyPaintTextures.get(config, paintLayout, editing);
    }

    public void clearOverride() {
        this.overrideConfig = null;
    }

    private ModelConfig getEffectiveConfig() {
        if (overrideConfig != null) {
            return overrideConfig;
        }
        return ModelManager.getAppliedModel();
    }

    @Override
    public void renderRecursively(MatrixStack poseStack, GeckoPlayerAnimatable animatable,
            GeoBone bone, RenderLayer renderType,
            VertexConsumerProvider bufferSource, VertexConsumer buffer,
            boolean isReRender, float partialTick,
            int packedLight, int packedOverlay,
            float red, float green, float blue, float alpha) {

        // 保留魔法吃喝的嘴部挂点，跳过头部子骨骼和光效。
        if (view != PonyRenderView.NORMAL && bone.getParent() != null && "Head".equals(bone.getParent().getName())) return;
        if (ManeDye.retiredOverlay(bone.getName())) return;
        if ("Six".equals(bone.getName()) || "Seven".equals(bone.getName())) {
            if (!isReRender && !bone.isHidden() && view == PonyRenderView.NORMAL
                    && bodyVisibility == PonyVisibility.VISIBLE && worldFlightRender()
                    && EmoteClient.action(animatable.getPlayer()).startsWith("six_seven"))
                PonyEmoteMark.drawDigit(bone, poseStack.peek().getPositionMatrix(), bufferSource);
            return;
        }
        if (hidePaintMane && ManePalette.partForBone(bone.getName()) != null) return;
        if (hidePaintWings && bone.getName().contains("Wing")) return;
        if (shields != null && heldItems.canGuard() && !isReRender && bodyVisibility == PonyVisibility.VISIBLE
                && shields.covers(bone.getName()) && PonyIronWing.canCover(this, bone.getName())) return;
        if (!xray() && gazeFrame != null && PonyArmorRenderer.hidesBone(animatable.getPlayer(), bone.getName())) return;
        ModelConfig config = getEffectiveConfig();
        if (bone.getParent() == null) preparePaint(bone, config);
        if (!PonyFacePose.shouldRender(bone.getName(), config == null ? "01" : config.eyeStyle))
            return;

        boolean previousMirror = mirroredMane;
        boolean emote = animatable.isPlayingEmote();
        boolean body = "Body".equals(bone.getName());
        var previousCarry = carry;
        var previousFace = currentFace;
        boolean markHead = emote && !isReRender && view == PonyRenderView.NORMAL && "Head".equals(bone.getName()) && !bone.isHidden()
                && bodyVisibility == PonyVisibility.VISIBLE && worldFlightRender();
        if (body) carry = null;
        var heldWing = carry == null ? null : carry.wing(bone.getName());
        if (heldWing != null && heldWing.transform(bone.getName()) == null) return;
        try (var weather = stormFrame != null && bone.getParent() == null
                        ? StormPose.apply(bone, stormFrame, name -> ponyModel.getAnimation(animatable, name)) : null;
                var rig = carry == null ? null : carry.apply(poseStack, bone, view != PonyRenderView.NORMAL);
                var mirror = ManeMirror.begin(poseStack, config, bone.getName());
                PonyFlightPose flight = PonyFlightPose.apply(bone, flightFrame, stormFrame == null && rig == null && worldFlightRender() && !emote, isReRender);
                PonyWingFlightPose wing = spreadPreviewWings ? PonyWingFlightPose.spread(bone) : PonyWingFlightPose.apply(bone,
                        stormFrame == null && rig == null && worldFlightRender() && !emote && !isReRender ? wingFlightPose : null,
                        animatable.getPlayer() == null ? 0 : animatable.getPlayer().age + (double) partialTick);
                PonyEmotePose emotePose = PonyEmotePose.apply(bone, emote ? EmoteClient.action(animatable.getPlayer()) : "");
                HeadPose head = carry == null ? applyHeadLook(bone, animatable) : null;
                var detail = stormFrame == null ? applyHeadDetail(bone, animatable, partialTick) : null;
                PonyHeldItemPose holding = stormFrame != null || emote || rig != null || isReRender ? null : heldHead.apply(bone);
                var defense = guard != null && rig == null && !isReRender ? guard.apply(bone) : null;
                PonyFacePose face = "Emotions".equals(bone.getName())
                ? PonyFacePose.apply(bone) : null) {
            if (mirror != null) mirroredMane = !previousMirror;
            if (markHead) emoteMark = PonyEmoteMark.begin(animatable.getPlayer(), partialTick);
            if (face != null) {
                String style = config == null ? "01" : config.eyeStyle;
                currentFace = face;
                if (config == null || carry == null || !carry.scope(face, style)) {
                    var player = animatable.getPlayer();
                    var seat = animatable.seatFrame();
                    if (config != null && player != null && !emote && worldFlightRender()
                            && (animatable.minecartFrame() != null
                            ? face.minecartEyes(style, animatable.minecartFrame(), "auto".equals(EmoteClient.expression(player)))
                            : face.stormEyes(style, stormFrame)
                            || face.boatEyes(style, animatable.boatDetails(), "auto".equals(EmoteClient.expression(player)))
                            || face.sleepEyes(style, ClientSleep.face(player, partialTick))
                            || face.reactionEyes(style, ClientReactions.frame(player, partialTick))
                            || (seat != null && seat.halfClosed() && face.jumpEyes(style, "half"))
                            || guard == null && face.jumpEyes(style, ClientAirMotion.face(player, partialTick)))) {
                        gazeSmoother.reset();
                        turnGaze.reset();
                    } else {
                        applyGaze(poseStack, bone, face, animatable, style);
                    }
                }
            }
            ManePalette.Part manePart = ManePalette.partForBone(bone.getName());
            boolean drawMane = manePart != null && !bone.getCubes().isEmpty();
            Identifier texture = drawMane ? ManeTintTextures.sheetForBone(bone.getName(), manePart) : PONY_BASE;
            ManeSurfaceMasks.Mesh surfaces = drawMane && config != null && ManeDye.enabled(config, manePart)
                    ? ManeSurfaceMasks.forBone(bone) : null;
            ManeTintTextures.Surface surfaceTexture = surfaces == null ? null : ManeTintTextures.getSurface(config, manePart, texture);
            if (surfaceTexture == null) surfaces = null;
            Identifier palette = surfaceTexture != null ? surfaceTexture.texture()
                    : drawMane ? ManeTintTextures.get(config, manePart, texture)
                    : EyeMaterials.isEyeBone(bone.getName()) ? EyeTintTextures.get(config, false) : null;
            if (paintTexture != null && paintLayout.parts.containsKey(bone.getName())) palette = paintTexture;
            if (palette == null && manePart == null)
                palette = BodyTintTextures.get(config, BodyTintTextures.colorForBone(config, bone.getName()), bone.getName());
            if (palette != null) texture = palette;

            RenderLayer newRenderType = this.getRenderType(animatable, texture, bufferSource, partialTick);
            if (auraCapture != null) auraCapture.layers.add(newRenderType);
            VertexConsumer newBuffer = bufferSource.getBuffer(newRenderType);
            if (bodyAuraCapture != null && !isReRender) newBuffer = bodyAuraCapture.wrap(newBuffer, texture);
            boolean previousPalette = usingPalette;
            ManeSurfaceMasks.Mesh previousSurfaces = maneSurfaces;
            ManeTintTextures.Surface previousSurfaceTexture = maneSurfaceTexture;
            VertexConsumerProvider previousBuffers = eyeBuffers;
            RenderLayer previousEye = eyeLayer, previousPupil = pupilLayer;
            EyeApertureRender previousAperture = eyeAperture;
            eyeAperture = EyeApertureRender.begin(poseStack, bone, currentFace);
            eyeBuffers = null;
            if (EyeMaterials.isEyeBone(bone.getName())) {
                Identifier pupil = EyeTintTextures.get(config, true);
                eyeBuffers = bufferSource;
                eyeLayer = newRenderType;
                pupilLayer = getRenderType(animatable, pupil == null ? PONY_BASE : pupil, bufferSource, partialTick);
                if (auraCapture != null) auraCapture.layers.add(pupilLayer);
            }
            usingPalette = palette != null;
            maneSurfaces = surfaces;
            maneSurfaceTexture = surfaceTexture;
            try {
                if (body && stormFrame == null && !emote && !isReRender && heldItems.usesCarryPose())
                    carry = prepareCarry(poseStack, bone, animatable, partialTick);
                super.renderRecursively(poseStack, animatable, bone, newRenderType, bufferSource, newBuffer, isReRender,
                        partialTick, packedLight, packedOverlay, red, green, blue, alpha);
                if (!isReRender && bone.getParent() == null && stormFrame != null && stormFrame.strike())
                    StormSmoke.draw(poseStack.peek().getPositionMatrix(), bufferSource, stormFrame.seconds());
                if (!isReRender && gazeFrame != null && "Head".equals(bone.getName()) && !bone.isHidden()) {
                    poseStack.push();
                    try {
                        RenderUtils.prepMatrixForBone(poseStack, bone);
                        magicMouthFrame = new Matrix4f(poseStack.peek().getPositionMatrix());
                        if (worldFlightRender()) ClientSwim.mouth(animatable.getPlayer(), gazeFrame, magicMouthFrame);
                    } finally { poseStack.pop(); }
                }
                if (!xray() && !isReRender && view.rendersItems()) {
                    if (body && carry != null && !bone.isHidden()) {
                        boolean firstPerson = view == PonyRenderView.FIRST_PERSON;
                        var inView = firstPerson ? PonyMouthItem.hand(heldItems, partialTick) : null;
                        carry.render(poseStack, bufferSource, heldItems, inView, firstPerson, packedLight, packedOverlay);
                    }
                    if (!view.hidesGeometry(bone.getName()))
                        PonyHeldItems.renderAtBone(poseStack, bone, bufferSource, heldItems, packedLight, packedOverlay);
                }
                if (!xray() && !isReRender && gazeFrame != null && bodyVisibility == PonyVisibility.VISIBLE
                        && !view.hidesGeometry(bone.getName())) {
                    var mount = PonyArmorRenderer.renderAtBone(this, poseStack, bone,
                            bufferSource, animatable.getPlayer(), packedLight, packedOverlay, bodyAuraCapture);
                    if (shields != null && heldItems.wings() && !heldItems.canGuard()) {
                        var plate = shields.wingPlate(bone.getName());
                        if (plate != null) PonyIronWing.renderAttached(this, poseStack, bone, bufferSource, plate, packedLight, packedOverlay);
                    } else if (body && !bone.isHidden() && shields != null) {
                        drawShield(poseStack, bone, bufferSource, config, shields.main(), mount, packedLight, packedOverlay);
                        drawShield(poseStack, bone, bufferSource, config, shields.off(), mount, packedLight, packedOverlay);
                    }
                    if (body && !bone.isHidden() && heldItems.hasSatchel())
                        PonySatchel.render(this, poseStack, bone, bufferSource, config, heldItems,
                                mount, view.rendersItems(), packedLight, packedOverlay);
                }
                if (markHead && emoteMark != null && magicMouthFrame != null)
                    emoteMark.draw(animatable.getPlayer(), magicMouthFrame, gazeFrame, bufferSource);
                if (!isReRender && bodyAuraCapture != null && "Body".equals(bone.getName()) && !bone.isHidden()) {
                    var player = animatable.getPlayer();
                    MatrixStack auraPose = new MatrixStack();
                    auraPose.peek().getPositionMatrix().set(poseStack.peek().getPositionMatrix());
                    auraPose.peek().getNormalMatrix().set(poseStack.peek().getNormalMatrix());
                    RenderUtils.prepMatrixForBone(auraPose, bone);
                    float strength = flightFrame.magic() * PonyFlightVisuals.auraBrightness(player, partialTick);
                    auraCapture.draws.add(BodyMagicStars.capture(auraPose, bone, GlowingItem.getGlowColor(config),
                            player.age + (double) partialTick, player.getUuid().hashCode(), strength));
                }
            } finally {
                usingPalette = previousPalette;
                maneSurfaces = previousSurfaces;
                maneSurfaceTexture = previousSurfaceTexture;
                eyeBuffers = previousBuffers;
                eyeLayer = previousEye;
                pupilLayer = previousPupil;
                eyeAperture = previousAperture;
            }
        } finally {
            mirroredMane = previousMirror;
            if (markHead) emoteMark = null;
            carry = previousCarry;
            currentFace = previousFace;
        }
    }

    void frameShield(MatrixStack matrices, ShieldMotion.Frame frame) {
        if (view != PonyRenderView.FIRST_PERSON || frame.open() <= 0) return;
        float side = frame.left() ? -1 : 1;
        float depth = .62f;
        float unit = depth / Math.abs(RenderSystem.getProjectionMatrix().m11());
        // 以盾面或铁羽的中心为支点，沿举盾进度移到准星侧下方。
        var target = new Matrix4f().translation(side * .91f * unit, -.78f * unit, -depth);
        if (frame.wings()) {
            target.rotateY(side * .32f).scale(1.68f * unit).translate(-side * 5 / 16, -19f / 16, 13f / 16);
        } else {
            target.rotateZ(-side * .14f).rotateY(side * 1.19f).scale(1.38f * unit)
                    .translate(-side * 5.88f / 16, -13.43f / 16, -1.31f / 16);
        }
        var camera = RenderSystem.getModelViewMatrix();
        var body = new Matrix4f(camera).mul(matrices.peek().getPositionMatrix());
        var pose = PonyCarryPose.blend(body, target, (float) frame.open());
        var entry = matrices.peek();
        var position = entry.getPositionMatrix().set(camera).invert().mul(pose);
        float determinant = Math.abs(position.determinant3x3());
        if (determinant > 1e-12f) position.normal(entry.getNormalMatrix()).scale((float) Math.cbrt(determinant));
    }

    private void drawShield(MatrixStack matrices, GeoBone body, VertexConsumerProvider buffers,
                            ModelConfig config, ShieldMotion.Frame frame, net.minecraft.entity.EquipmentSlot mount,
                            int light, int overlay) {
        if (frame == null) return;
        if (frame.wings()) PonyIronWing.render(this, matrices, body, buffers, config, frame, light, overlay);
        else PonySideShield.render(this, matrices, body, buffers, config, frame, mount, heldItems.canGuard(), light, overlay);
    }

    private PonyCarryPose prepareCarry(MatrixStack stack, GeoBone body, GeckoPlayerAnimatable animatable, float partialTick) {
        double tick = heldItems.player().age + (double) partialTick;
        var meal = PonyHeldItems.meal(heldItems, tick);
        if (heldItems.flying() && heldItems.airItem().isEmpty() && meal.hand() == null) return null;
        var placement = PonyPlacementCue.sample(heldItems.player(), tick);
        if (meal.hand() == null && placement.hand() == null
                && !heldItems.mainGrip().posed() && !heldItems.offGrip().posed()) return null;
        var model = getGeoModel();
        var neck = model.getBone("Neck").orElse(null);
        var head = model.getBone("Head").orElse(null);
        if (neck == null || head == null) return null;
        float flightPitch = neck.getRotX();
        try (var n = applyHeadLook(neck, animatable);
                var h = applyHeadLook(head, animatable);
                var holding = heldHead.apply(head);
                var guardNeck = guard == null ? null : guard.apply(neck);
                var guardHead = guard == null ? null : guard.apply(head)) {
            return new PonyCarryPose(stack, body, model, neck, head, heldItems, meal, flightPitch,
                    PonyCarryMotion.nod(placement.age()), tick);
        }
    }

    @Override
    public void createVerticesOfQuad(GeoQuad quad, Matrix4f matrix, Vector3f normal, VertexConsumer buffer,
            int light, int overlay, float red, float green, float blue, float alpha) {
        if (emoteMark != null) emoteMark.include(quad, matrix);
        if (paintBone != null) {
            BodyPaintSurface surface = paintLayout.faces.get(quad);
            if (paintObserver != null) paintObserver.face(paintBone, quad, matrix, surface);
            if (paintTexture != null && surface != null) {
                surface.emit(quad, matrix, normal, buffer, light, overlay, red, green, blue, alpha);
                return;
            }
        }
        if (maneSurfaces != null && maneSurfaceTexture != null
                && maneSurfaces.emit(quad, matrix, normal, buffer, light, overlay, red, green, blue, alpha,
                        mirroredMane, maneSurfaceTexture.slots(), maneSurfaceTexture.columns(), maneSurfaceTexture.rows())) return;
        if (mirroredMane) ManeMirror.emitReversed(quad, matrix, normal, buffer, light, overlay, red, green, blue, alpha);
        else super.createVerticesOfQuad(quad, matrix, normal, buffer, light, overlay, red, green, blue, alpha);
    }

    private SavedBone applyHeadDetail(GeoBone bone, GeckoPlayerAnimatable animatable, float partialTick) {
        if (animatable.minecartFrame() != null || animatable.boatFrame() != null) return null;
        String name = bone.getName();
        boolean ear = "LeftEar".equals(name) || "RightEar".equals(name);
        if (!ear && !"FrontMane".equals(name) && !"BackMane".equals(name)) return null;
        if (!worldFlightRender()) return null;
        var frame = animatable.backwardLook(partialTick);
        if (!ear && frame.maneSwing() == 0) return null;
        var saved = new SavedBone(bone);
        if (frame.active() && !animatable.isPlayingEmote())
            PonyBackwardHeadPose.detail(bone, frame);
        if (ear) animatable.applyEarPose(bone, partialTick);
        return saved;
    }

    private HeadPose applyHeadLook(GeoBone bone, GeckoPlayerAnimatable animatable) {
        if (animatable.minecartFrame() != null || animatable.boatFrame() != null) return null;
        // 仅世界渲染注入设置此frame，主预览和静态缩略图都不跟随玩家视角。
        if (gazeFrame == null || headLookActive || animatable.isPlayingEmote()) return null;
        if (stormFrame != null && stormFrame.weight() >= 1) return null;
        boolean neck = "Neck".equals(bone.getName());
        if (!neck && !"Head".equals(bone.getName())) return null;
        var player = animatable.getPlayer();
        if (player == null || !player.isAlive()) return null;
        ModelConfig config = getEffectiveConfig();
        var swim = worldFlightRender() ? ClientSwim.frame(player, gazePartialTick) : null;
        PonyHeadLookMath.Pose pose = player.isSleeping() ? PonyHeadLookMath.Pose.SLEEPING
                : player.isFallFlying() || player.isUsingRiptide()
                        || (config != null && config.showWings && PonyFlightVisuals.flying(player) && ClientWingFlight.dashing(player))
                        ? PonyHeadLookMath.Pose.FLYING
                : swim != null || player.isSwimming() || player.getLeaningPitch(gazePartialTick) > .01f
                        ? PonyHeadLookMath.Pose.SWIMMING
                : PonyDirectionalGait.holdingOrTurning(player)
                        ? PonyHeadLookMath.Pose.GROUND_TURN : PonyHeadLookMath.Pose.NORMAL;
        float bodyYaw = PonyBodyYaw.sample(player, gazePartialTick);
        var rotation = PonyHeadLookMath.sample(bodyYaw, bodyYaw, player.prevHeadYaw, player.headYaw,
                player.prevPitch, player.getPitch(), gazePartialTick, pose);
        if (swim != null) {
            if (neck) return null;
            return new HeadPose(this, bone, new PonyHeadLookMath.Rotation(
                    rotation.pitch() * swim.follow() * (1 - swim.fast()), rotation.yaw() * swim.follow()));
        }
        var wingless = worldFlightRender() ? ClientAetherFlight.frame(player, gazePartialTick) : null;
        if (wingless != null) {
            if (neck) return null;
            float strength = wingless.headFollow(player.forwardSpeed != 0 || player.sidewaysSpeed != 0);
            return new HeadPose(this, bone, new PonyHeadLookMath.Rotation(
                    rotation.pitch() * strength, rotation.yaw() * strength));
        }
        var flying = worldFlightRender() ? ClientWingFlight.frame(player, gazePartialTick) : null;
        if (flying != null && flying.turn() != 0) {
            float weight = Math.abs(flying.turn());
            rotation = new PonyHeadLookMath.Rotation(rotation.pitch(), rotation.yaw() * (1 - weight));
        }
        if (wingFlightPose != null && worldFlightRender()) {
            var look = player.getRotationVec(gazePartialTick);
            rotation = PonyHeadLookMath.flight(PonyWingFlightMath.rotation(wingFlightPose),
                    (float) look.x, (float) look.y, (float) look.z, 1 - PonyWingFlightMath.curl(wingFlightPose));
        }
        float weight = EmoteClient.viewWeight(player, gazePartialTick) * ClientBrake.viewWeight(player, gazePartialTick);
        if (stormFrame != null) weight *= 1 - stormFrame.weight();
        if (worldFlightRender()) weight *= ClientReactions.viewWeight(player, gazePartialTick)
                * ClientSleep.viewWeight(player, gazePartialTick);
        if (animatable.seatFrame() != null) weight *= animatable.seatFrame().viewWeight();
        if (weight < 1) rotation = new PonyHeadLookMath.Rotation(rotation.pitch() * weight, rotation.yaw() * weight);
        if (neck) {
            GeoBone head = bone.getChildBones().stream().filter(child -> "Head".equals(child.getName())).findFirst().orElse(null);
            if (head == null) return null;
            if (!PonyBodyYaw.worldPose()) return null;
            var frame = animatable.backwardLook(gazePartialTick);
            var turn = frame.active() ? PonyDirectionalGait.backwardTurn(player, gazePartialTick)
                    : PonyDirectionalGait.Turn.STRAIGHT;
            var target = backwardHeadPose.sample(player, bone, head, frame, rotation, turn,
                    (double) player.age + gazePartialTick);
            backwardEyes = target == null ? Float.NaN : target.eyes();
            return target == null ? null : new HeadPose(this, bone, head, target);
        }
        if (rotation.pitch() == 0 && rotation.yaw() == 0) return null;
        return new HeadPose(this, bone, rotation);
    }

    static final class HeadPose implements AutoCloseable {
        private final PonyRenderer renderer;
        private final SavedBone first;
        private SavedBone second;
        private boolean closed;

        HeadPose(PonyRenderer renderer, GeoBone bone, PonyHeadLookMath.Rotation rotation) {
            this.renderer = renderer;
            first = new SavedBone(bone);
            bone.updateRotation(first.x + rotation.pitch(), first.y + rotation.yaw(), first.z);
            if (renderer != null) renderer.headLookActive = true;
        }

        HeadPose(PonyRenderer renderer, GeoBone neck, GeoBone head, PonyBackwardHeadPose.Pose pose) {
            this.renderer = renderer;
            first = new SavedBone(neck);
            second = new SavedBone(head);
            var n = pose.rotations().neck(); var h = pose.rotations().head();
            if (pose.neckX() != 0 || pose.neckZ() != 0)
                neck.updatePosition(first.px + pose.neckX(), first.py, first.pz + pose.neckZ());
            neck.updateRotation(n.x(), n.y(), n.z());
            head.updateRotation(h.x(), h.y(), h.z());
            if (renderer != null) renderer.headLookActive = true;
        }

        @Override public void close() {
            if (closed) return;
            closed = true;
            try {
                first.close();
                if (second != null) second.close();
            } finally {
                if (renderer != null) renderer.headLookActive = false;
            }
        }
    }

    private static final class SavedBone implements AutoCloseable {
        final GeoBone bone;
        final float x, y, z, px, py, pz;
        final boolean rotationChanged, positionChanged, scaleChanged;
        SavedBone(GeoBone bone) {
            this.bone = bone;
            x = bone.getRotX(); y = bone.getRotY(); z = bone.getRotZ();
            px = bone.getPosX(); py = bone.getPosY(); pz = bone.getPosZ();
            rotationChanged = bone.hasRotationChanged();
            positionChanged = bone.hasPositionChanged();
            scaleChanged = bone.hasScaleChanged();
        }
        @Override public void close() {
            bone.updateRotation(x, y, z);
            bone.updatePosition(px, py, pz);
            bone.resetStateChanges();
            if (rotationChanged) bone.markRotationAsChanged();
            if (positionChanged) bone.markPositionAsChanged();
            if (scaleChanged) bone.markScaleAsChanged();
        }
    }

    private void applyGaze(MatrixStack stack, GeoBone root, PonyFacePose face, GeckoPlayerAnimatable animatable, String style) {
        var player = animatable.getPlayer();
        var gui = PonyGuiGaze.current();
        if (gui != null) {
            if (gui.entity() == player && animatable.allowsAutomaticGaze() && face.allowsGaze())
                applyGuiGaze(stack, root, face, style, gui);
            return;
        }
        if (guard != null && player != null && "auto".equals(EmoteClient.expression(player))) {
            face.guardEyes(style, guard);
            gazeSmoother.reset();
            turnGaze.reset();
            return;
        }
        if (Float.isFinite(backwardEyes) && player != null && "auto".equals(EmoteClient.expression(player))) {
            face.lookBack(style, backwardEyes);
            gazeSmoother.reset();
            turnGaze.reset();
            return;
        }
        var forced=player==null?null: AppearanceOverrides.gazeTarget(player.getUuid());
        if (gazeFrame == null || (forced==null && !Config.getInstance().automaticGaze) || !animatable.allowsAutomaticGaze()
                || player == null || !player.isAlive() || player.isSleeping() || !face.allowsGaze()) {
            gazeSmoother.reset();
            turnGaze.reset();
            return;
        }
        GeoBone left = face.pupil(style, true);
        GeoBone right = face.pupil(style, false);
        if (left == null || right == null || left.getParent() != right.getParent()) {
            gazeSmoother.reset();
            turnGaze.reset();
            return;
        }
        net.minecraft.entity.Entity target = forced!=null?forced:ClientGaze.targetFor(player);
        double ticks = (double) player.age + gazePartialTick;
        float viewYaw = net.minecraft.util.math.MathHelper.lerpAngleDegrees(gazePartialTick, player.prevHeadYaw, player.headYaw);
        float viewPitch = net.minecraft.util.math.MathHelper.lerp(gazePartialTick, player.prevPitch, player.getPitch());
        var turn = turnGaze.sample(player, player.getWorld(), ticks, viewYaw, viewPitch,
                player.getX(), player.getY(), player.getZ(), target != null);
        if (turn.resetSmoothing()) gazeSmoother.reset();
        PonyGazeMath.Offset desired = turn.offset();
        if (target != null) {
            Vec3d relative = target.getLerpedPos(gazePartialTick).add(0, target.getEyeHeight(target.getPose()), 0)
                    .subtract(player.getLerpedPos(gazePartialTick));
            Vector3f targetInRender = gazeFrame.transformPosition(new Vector3f((float) relative.x, (float) relative.y, (float) relative.z));
            var path = new java.util.ArrayDeque<GeoBone>();
            for (GeoBone bone = left.getParent(); bone != null; bone = bone.getParent()) {
                path.addFirst(bone);
                if (bone == root) break;
            }
            if (path.peekFirst() != root) return;
            stack.push();
            try {
                for (GeoBone bone : path) {
                    // 眨眼隐藏父骨骼时保留已平滑的注视，不求逆退化矩阵。
                    if (Math.abs(bone.getScaleX() * bone.getScaleY() * bone.getScaleZ()) < 0.001f) return;
                    RenderUtils.prepMatrixForBone(stack, bone);
                }
                Vector3f center = new Vector3f(
                        (left.getPivotX() + right.getPivotX() - left.getPosX() - right.getPosX()) / 32f,
                        (left.getPivotY() + right.getPivotY() + left.getPosY() + right.getPosY()) / 32f,
                        (left.getPivotZ() + right.getPivotZ() + left.getPosZ() + right.getPosZ()) / 32f);
                desired = PonyGazeMath.project(stack.peek().getPositionMatrix(), targetInRender, center);
            } finally {
                stack.pop();
            }
        }
        var offset = gazeSmoother.step(desired, ticks);
        face.gaze(style, offset.x(), offset.y());
    }

    private void applyGuiGaze(MatrixStack stack, GeoBone root, PonyFacePose face, String style, PonyGuiGaze.Frame gui) {
        GeoBone left = face.pupil(style, true), right = face.pupil(style, false);
        if (left == null || right == null || left.getParent() != right.getParent()) return;
        var path = new java.util.ArrayDeque<GeoBone>();
        for (GeoBone bone = left.getParent(); bone != null; bone = bone.getParent()) {
            path.addFirst(bone);
            if (bone == root) break;
        }
        if (path.peekFirst() != root) return;
        stack.push();
        try {
            for (GeoBone bone : path) {
                if (Math.abs(bone.getScaleX() * bone.getScaleY() * bone.getScaleZ()) < .001f) return;
                RenderUtils.prepMatrixForBone(stack, bone);
            }
            Vector3f center = new Vector3f(
                    (left.getPivotX() + right.getPivotX() - left.getPosX() - right.getPosX()) / 32f,
                    (left.getPivotY() + right.getPivotY() + left.getPosY() + right.getPosY()) / 32f,
                    (left.getPivotZ() + right.getPivotZ() + left.getPosZ() + right.getPosZ()) / 32f);
            var desired = PonyGuiGaze.project(gui, stack.peek().getPositionMatrix(),
                    com.mojang.blaze3d.systems.RenderSystem.getModelViewMatrix(),
                    com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix(), center);
            var offset = guiGaze.step(gui, desired);
            face.gaze(style, offset.x(), offset.y());
        } finally {
            stack.pop();
        }
    }

    @Override
    public void applyRenderLayersForBone(MatrixStack stack, GeckoPlayerAnimatable animatable, GeoBone bone,
            RenderLayer renderType, VertexConsumerProvider buffers, VertexConsumer buffer,
            float partialTick, int light, int overlay) {
        if (xray()) return;
        super.applyRenderLayersForBone(stack, animatable, bone, renderType, buffers, buffer, partialTick, light, overlay);
        if (!"Horn".equalsIgnoreCase(bone.getName()) || bone.isHidden() || auraCapture == null) return;
        ModelConfig config = getEffectiveConfig();
        if (config != null && !config.showHorn) return;
        float progress;
        double ticks;
        int seed;
        if (animatable instanceof PonyPreviewAnimatable) {
            if (magicPreviewTicks < 0) return;
            ticks = magicPreviewTicks;
            progress = magicPreviewProgress;
            seed = 73;
        } else {
            var player = animatable.getPlayer();
            if (player == null || player.isInvisible() || player.isSpectator() || !player.isAlive()) return;
            boolean worldHorn = gazeFrame != null && HornAuraPass.isWorld();
            progress = worldHorn ? Math.max(MagicEquip.hornProgress(player, partialTick), worldFlightRender() ? flightFrame.amount() : 0)
                    : player.getMainHandStack().isEmpty() && player.getOffHandStack().isEmpty() ? 0 : 1;
            ticks = (double) player.age + partialTick;
            seed = player.getUuid().hashCode();
        }
        if (progress <= 0) return;
        int ignition = Math.round(net.minecraft.util.math.MathHelper.clamp(progress, 0, 1) * 32767);

        int color = GlowingItem.getGlowColor(config);
        float cr = (color >>> 16 & 255) / 255f, cg = (color >>> 8 & 255) / 255f, cb = (color & 255) / 255f;
        int clock = (int) Math.round((ticks % 240) * 50);
        MatrixStack pose = new MatrixStack();
        pose.peek().getPositionMatrix().set(stack.peek().getPositionMatrix());
        pose.peek().getNormalMatrix().set(stack.peek().getNormalMatrix());
        var cubes = java.util.List.copyOf(bone.getCubes());
        auraCapture.draws.add(glow -> {
            for (var cube : cubes) {
                int layer = 0;
                for (var shell : hornGlow.shells(cube)) {
                    pose.push();
                    try {
                        renderCube(pose, shell, glow, ignition, clock | 4 << 16, cr, cg, cb, 0.26f - layer++ * 0.09f);
                    } finally {
                        pose.pop();
                    }
                }
                renderMagicStars(pose, cube, glow, ticks, seed, cr, cg, cb, clock, progress);
            }
        });
    }

    private void renderMagicStars(MatrixStack stack, software.bernie.geckolib.cache.object.GeoCube cube,
            VertexConsumer buffer, double ticks, int seed, float red, float green, float blue, int clock, float progress) {
        stack.push();
        try {
            RenderUtils.translateToPivotPoint(stack, cube);
            RenderUtils.rotateMatrixAroundCube(stack, cube);
            RenderUtils.translateAwayFromPivotPoint(stack, cube);
            Vector3f[] bounds = HornGlowGeometry.bounds(cube);
            Vector3f center = bounds[0].lerp(bounds[1], 0.5f, new Vector3f());
            center.y = bounds[0].y * 0.25f + bounds[1].y * 0.75f;
            Matrix4f inverseView = new Matrix4f(com.mojang.blaze3d.systems.RenderSystem.getModelViewMatrix()).invert();
            Vector3f right = inverseView.transformDirection(new Vector3f(1, 0, 0)).normalize();
            Vector3f up = inverseView.transformDirection(new Vector3f(0, 1, 0)).normalize();
            Vector3f normal = inverseView.transformDirection(new Vector3f(0, 0, 1)).normalize();
            for (int slot = 0; slot < 4; slot++) {
                var star = MagicSparkles.sample(ticks, seed, slot);
                if (star == null) continue;
                float height = net.minecraft.util.math.MathHelper.clamp((center.y + star.y() - bounds[0].y)
                        / Math.max(bounds[1].y - bounds[0].y, .0001f), 0, 1);
                float ignition = net.minecraft.util.math.MathHelper.clamp((progress * 1.16f - height) / .16f, 0, 1);
                float opacity = star.alpha() * ignition * ignition * (3 - 2 * ignition);
                if (opacity <= 0) continue;
                Vector3f position = stack.peek().getPositionMatrix().transformPosition(new Vector3f(center).add(star.x(), star.y(), star.z()));
                for (int corner = 0; corner < 4; corner++) {
                    float x = corner == 0 || corner == 3 ? -1 : 1, y = corner < 2 ? -1 : 1;
                    Vector3f point = new Vector3f(position).fma(x * star.radius(), right).fma(y * star.radius(), up);
                    buffer.vertex(point.x, point.y, point.z).color(red, green, blue, opacity)
                            .texture((x + 1) * 0.5f, (y + 1) * 0.5f).overlay(clock, 1).light(0xF000F0)
                            .normal(normal.x, normal.y, normal.z).next();
                }
            }
        } finally {
            stack.pop();
        }
    }

    @Override
    public void renderCubesOfBone(MatrixStack poseStack, GeoBone bone,
            VertexConsumer buffer, int packedLight, int packedOverlay,
            float red, float green, float blue, float alpha) {
        if (view.hidesGeometry(bone.getName())) return;
        var boat = animatable == null ? null : animatable.boatDetails();
        float width = boat == null ? 1 : boat.width(bone.getName());
        float length = boat == null ? 1 : boat.length(bone.getName());
        boolean resize = width != 1 || length != 1;
        if (paintLayout != null && (paintObserver != null || paintTexture != null)) paintBone = bone.getName();
        try {
            if (resize) {
                poseStack.push();
                RenderUtils.translateToPivotPoint(poseStack, bone);
                poseStack.scale(width, length, 1);
                RenderUtils.translateAwayFromPivotPoint(poseStack, bone);
            }
            int overlay = reactionFlash ? OverlayTexture.getUv(0, true) : packedOverlay;
            renderPart(poseStack, bone, buffer, packedLight, overlay, red, green, blue, alpha);
        } finally {
            if (resize) poseStack.pop();
            paintBone = null;
        }
    }

    private void renderPart(MatrixStack poseStack, GeoBone bone,
            VertexConsumer buffer, int packedLight, int packedOverlay,
            float red, float green, float blue, float alpha) {
        ModelConfig config = getEffectiveConfig();
        if (config == null) {
            if (eyeAperture == null)
                super.renderCubesOfBone(poseStack, bone, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            else if (!bone.isHidden()) for (var cube : bone.getCubes()) {
                poseStack.push();
                try { eyeAperture.cube(poseStack, cube, buffer, packedLight, packedOverlay, red, green, blue, alpha); }
                finally { poseStack.pop(); }
            }
            return;
        }

        if (!config.showHorn && bone.getName().equalsIgnoreCase("Horn"))
            return;
        if (!config.showWings && bone.getName().toLowerCase().contains("wing"))
            return;
        if (storm != null && storm.capture(poseStack, bone)) return;

        String boneName = bone.getName();
        if (!usingPalette) {
            String colorField = BodyTintTextures.colorForBone(config, boneName);
            if (colorField == null) colorField = ManePalette.colorForBone(config, boneName);
            if (colorField != null) {
                int color = parseHexColor(colorField);
                red *= ((color >> 16) & 0xFF) / 255.0f;
                green *= ((color >> 8) & 0xFF) / 255.0f;
                blue *= (color & 0xFF) / 255.0f;
            }
        }

        var wing = carry == null ? null : carry.wing(boneName);
        if (wing != null && boneName.contains("OpendWing")) {
            if (bone.isHidden()) return;
            int index = 0;
            for (var cube : bone.getCubes()) {
                poseStack.push();
                try {
                    var extra = wing.feather(boneName, index++);
                    if (extra != null) PonyCarryPose.multiply(poseStack, extra);
                    renderCube(poseStack, cube, buffer, packedLight, packedOverlay, red, green, blue, alpha);
                } finally { poseStack.pop(); }
            }
        } else if (eyeBuffers != null && EyeMaterials.isEyeBone(boneName)) {
            if (bone.isHidden()) return;
            try {
                for (var cube : PonyFacePose.eyeCubes(currentFace, bone)) {
                    VertexConsumer eyeBuffer = eyeBuffers.getBuffer(EyeMaterials.isPupil(cube) ? pupilLayer : eyeLayer);
                    poseStack.push();
                    try {
                        if (eyeAperture == null)
                            renderCube(poseStack, cube, eyeBuffer, packedLight, packedOverlay, red, green, blue, alpha);
                        else eyeAperture.cube(poseStack, cube, eyeBuffer, packedLight, packedOverlay, red, green, blue, alpha);
                    } finally {
                        poseStack.pop();
                    }
                }
            } finally {
                eyeBuffers.getBuffer(eyeLayer);
            }
        } else {
            super.renderCubesOfBone(poseStack, bone, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        }
    }

    protected int parseHexColor(String hex) {
        try {
            if (hex.startsWith("#")) {
                hex = hex.substring(1);
            }
            return (int) Long.parseLong(hex, 16);
        } catch (Exception e) {
            return 0xFFFFFFFF;
        }
    }

}
