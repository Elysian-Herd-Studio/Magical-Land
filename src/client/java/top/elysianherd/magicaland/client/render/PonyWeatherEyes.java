package top.elysianherd.magicaland.client.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import top.elysianherd.magicaland.client.animation.ClientWeather;
import top.elysianherd.magicaland.client.animation.PonyExpressions;

/** 只交换两侧的眼型，各侧眼仁保留原有的高光方向。 */
record PonyWeatherEyes(GeoBone shell, List<GeoCube> iris, EyeApertures.Eye aperture) {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath("magicaland", "geo/weather_eyes.geo.json");

    static BakedGeoModel model() {
        return GeckoLibCache.getBakedModels().get(MODEL);
    }

    static PonyWeatherEyes select(BakedGeoModel model, ClientWeather.Face face, boolean left,
                                  PonyExpressions.EyeStyle style, Map<String, GeoBone> bones) {
        boolean primary = left != face.mirror();
        String mode = switch (face.mode()) {
            case "wink" -> primary ? "closed" : "normal";
            case "peek" -> primary ? "closed" : "half";
            case "opening" -> primary ? "half" : "normal";
            case "doubt" -> primary ? "raised" : "narrow";
            case "pinch" -> "scrunched";
            default -> face.mode();
        };
        if (mode.equals("closed") || mode.equals("scrunched")) {
            GeoBone lid = bones.get(style.bones().get(mode));
            return lid == null ? null : new PonyWeatherEyes(lid, List.of(), null);
        }
        GeoBone shell = bones.get(style.bones().get("normal"));
        GeoBone iris;
        if (mode.equals("normal")) {
            iris = bones.get(style.bones().get(left ? "left_pupil" : "right_pupil"));
        } else {
            if (model == null) return null;
            iris = model.getBone(style.id() + "_" + mode + (left ? "_L" : "_R")).orElse(null);
            if (iris != null && iris.getParent() != null) shell = iris.getParent();
        }
        if (shell == null || iris == null) return null;
        var aperture = EyeApertures.forShell(shell, left);
        return aperture == null ? null : new PonyWeatherEyes(shell, iris.getCubes(), aperture);
    }

    static List<GeoCube> combine(PonyWeatherEyes left, PonyWeatherEyes right) {
        if (left.shell == right.shell) return left.shell.getCubes();
        var result = new ArrayList<GeoCube>();
        for (GeoCube cube : left.shell.getCubes()) if (PonyScopeEye.left(cube)) result.add(cube);
        for (GeoCube cube : right.shell.getCubes()) if (!PonyScopeEye.left(cube)) result.add(cube);
        return result;
    }
}
