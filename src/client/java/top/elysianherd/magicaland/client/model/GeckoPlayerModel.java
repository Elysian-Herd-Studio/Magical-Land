package top.elysianherd.magicaland.client.model;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.animation.Animation;
import top.elysianherd.magicaland.client.animation.PonyHealthEars;
import top.elysianherd.magicaland.client.animation.PonyIdleEarAnimations;
import top.elysianherd.magicaland.client.animation.PonyFlightAnimations;
import top.elysianherd.magicaland.client.animation.PonyEmoteAnimations;

public class GeckoPlayerModel extends GeoModel<GeckoPlayerAnimatable> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("magicaland", "geo/mare.geo.json");
    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("magicaland", "animations/mare.animation.json");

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
        if ("attacked".equals(name))
            return PonyHealthEars.hitBody(super.getAnimation(object, name));
        if ("Ballet".equals(name))
            return PonyEmoteAnimations.resolveBallet(super.getAnimation(object, name));
        if (PonyFlightAnimations.BLINK.equals(name))
            return PonyFlightAnimations.blink(super.getAnimation(object, "blink_parallel"));
        if (PonyFlightAnimations.NAME.equals(name))
            return PonyFlightAnimations.resolve(super.getAnimation(object, "fly"));
        if (PonyIdleEarAnimations.internal(name))
            return PonyIdleEarAnimations.resolve(super.getAnimation(object, "ear_parallel"), name);
        return super.getAnimation(object, name);
    }
}
