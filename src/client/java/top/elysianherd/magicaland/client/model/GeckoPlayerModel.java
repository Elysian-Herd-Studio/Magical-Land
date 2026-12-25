package top.elysianherd.magicaland.client.model;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import top.elysianherd.magicaland.client.animation.PonyEmoteAnimations;
import top.elysianherd.magicaland.client.animation.PonyFlightAnimations;
import top.elysianherd.magicaland.client.animation.PonyHealthEars;
import top.elysianherd.magicaland.client.animation.PonyIdleEarAnimations;
import top.elysianherd.magicaland.client.animation.PonyTimedAnimationController;
import top.elysianherd.magicaland.client.config.ModelConfig;

public class GeckoPlayerModel extends GeoModel<GeckoPlayerAnimatable> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("magicaland", "geo/mare.geo.json");
    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("magicaland", "animations/mare.animation.json");
    private BakedGeoModel source;
    private ManeAssets styles;
    private ManeRig rig;
    private ModelConfig appearance;
    private boolean bindingsChanged;

    public void selectStyles(ModelConfig config) { appearance = config; }

    @Override
    public BakedGeoModel getBakedModel(ResourceLocation location) {
        var base = super.getBakedModel(location);
        var assets = ManeAssets.current();
        if (source != null && (source != base || styles != assets)) getAnimationProcessor().reloadAnimations = true;
        styles = assets;
        boolean baseChanged = source != base;
        if (baseChanged) {
            rig = new ManeRig(base);
            source = base;
        }
        if (rig.select(appearance) || baseChanged) {
            getAnimationProcessor().setActiveModel(rig.model());
            bindingsChanged = true;
        }
        return rig.model();
    }

    @Override
    public void handleAnimations(GeckoPlayerAnimatable animatable, long instanceId, AnimationState<GeckoPlayerAnimatable> state, float partialTick) {
        if (bindingsChanged) refreshBindings(animatable.getAnimatableInstanceCache().getManagerForId(instanceId));
        super.handleAnimations(animatable, instanceId, state, partialTick);
        // 07 的侧发镜像后朝上，保留原宽和位置，只有枕侧需要压扁。
        if (appearance != null && appearance.frontManeMirrored && "07".equals(appearance.frontManeStyle)
                && animatable.getPlayer() != null && animatable.getPlayer().isSleeping()) {
            getBone("Style07FrontMane01").ifPresent(strand -> {
                strand.setPosX(0);
                strand.setScaleX(1);
            });
        }
    }

    private void refreshBindings(AnimatableManager<GeckoPlayerAnimatable> manager) {
        var processor = getAnimationProcessor();
        manager.getBoneSnapshotCollection().entrySet().removeIf(e -> processor.getBone(e.getKey()) != e.getValue().getBone());
        for (var controller : manager.getAnimationControllers().values()) {
            controller.getBoneAnimationQueues().clear();
            if (controller instanceof PonyTimedAnimationController<?> timed) timed.refreshTransition(this);
        }
        bindingsChanged = false;
    }

    @Override
    public ResourceLocation getModelResource(GeckoPlayerAnimatable object) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(GeckoPlayerAnimatable object) {
        return ResourceLocation.fromNamespaceAndPath("magicaland", "textures/entity/base.png");
    }

    @Override
    public ResourceLocation getAnimationResource(GeckoPlayerAnimatable object) {
        return ANIMATION;
    }

    @Override
    public Animation getAnimation(GeckoPlayerAnimatable object, String name) {
        if (PonyEmoteAnimations.PUPIL_TRACK.equals(name)) return PonyEmoteAnimations.pupils();
        if (PonyEmoteAnimations.OPEN_EYES.equals(name)) return PonyEmoteAnimations.openEyes();
        if (PonyFlightAnimations.BLINK.equals(name))
            return PonyFlightAnimations.blink(super.getAnimation(object, "blink_parallel"));
        if (PonyFlightAnimations.NAME.equals(name))
            return PonyFlightAnimations.resolve(super.getAnimation(object, "fly"));
        if (PonyIdleEarAnimations.internal(name))
            return PonyIdleEarAnimations.resolve(super.getAnimation(object, "ear_parallel"), name);
        Animation clip = ManeAssets.current().withPoses(super.getAnimation(object, name));
        if ("attacked".equals(name)) return PonyHealthEars.hitBody(clip);
        if ("Ballet".equals(name)) return PonyEmoteAnimations.resolveBallet(clip);
        return clip;
    }
}
