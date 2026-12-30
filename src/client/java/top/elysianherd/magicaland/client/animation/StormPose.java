package top.elysianherd.magicaland.client.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.state.BoneSnapshot;

/** 在世界渲染期间临时覆盖动作和待机呼吸，保留控制器本身的播放进度。 */
public final class StormPose implements AutoCloseable {
    private static final Set<String> PARENTS = Set.of("Root", "BodyParts", "BodyAccessory",
            "Legs", "ForeLegs", "HindLegs", "Back", "Butt", "Ears", "Mane");
    private static final float[] REST = {0, 0, 0, 0, 0, 0, 1, 1, 1};
    private final List<Saved> saved = new ArrayList<>();

    private StormPose() {}

    public static StormPose apply(GeoBone root, ClientStorm.Frame frame, Function<String, Animation> clip) {
        if (frame == null || frame.weight() <= 0 || root.getParent() != null) return null;
        var animation = clip.apply(frame.strike() ? "storm_strike" : "storm_startle");
        var target = PonyReactionPose.sample(animation, frame.seconds() * 20);
        if (!PonyGaitTurn.hasLegs(target)) return null;
        var pose = new StormPose();
        pose.apply(root, target, frame.weight());
        return pose;
    }

    private void apply(GeoBone bone, Map<String, float[]> target, float w) {
        var name = bone.getName();
        var p = target.get(name);
        if (p == null && PARENTS.contains(name)) p = REST;
        if (p != null) {
            saved.add(new Saved(bone, new BoneSnapshot(bone), bone.hasRotationChanged(),
                    bone.hasPositionChanged(), bone.hasScaleChanged()));
            bone.updateRotation(MathHelper.lerp(w, bone.getRotX(), p[0]), MathHelper.lerp(w, bone.getRotY(), p[1]),
                    MathHelper.lerp(w, bone.getRotZ(), p[2]));
            bone.updatePosition(MathHelper.lerp(w, bone.getPosX(), p[3]), MathHelper.lerp(w, bone.getPosY(), p[4]),
                    MathHelper.lerp(w, bone.getPosZ(), p[5]));
            bone.updateScale(MathHelper.lerp(w, bone.getScaleX(), p[6]), MathHelper.lerp(w, bone.getScaleY(), p[7]),
                    MathHelper.lerp(w, bone.getScaleZ(), p[8]));
        }
        for (var child : bone.getChildBones()) apply(child, target, w);
    }

    @Override
    public void close() {
        for (var state : saved) state.restore();
    }

    private record Saved(GeoBone bone, BoneSnapshot pose, boolean rotation, boolean position, boolean scale) {
        void restore() {
            bone.updateRotation(pose.getRotX(), pose.getRotY(), pose.getRotZ());
            bone.updatePosition(pose.getOffsetX(), pose.getOffsetY(), pose.getOffsetZ());
            bone.updateScale(pose.getScaleX(), pose.getScaleY(), pose.getScaleZ());
            bone.resetStateChanges();
            if (rotation) bone.markRotationAsChanged();
            if (position) bone.markPositionAsChanged();
            if (scale) bone.markScaleAsChanged();
        }
    }
}
