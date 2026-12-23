package top.elysianherd.magicaland.client.render;

import net.minecraft.util.Identifier;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import top.elysianherd.magicaland.client.animation.PonyExpressions;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** 适配表情轨道与眼仁注视；所有临时修改在本次面部渲染后恢复。 */
final class PonyFacePose implements AutoCloseable {
    private static final float INWARD_LIMIT = .15f;
    private final Map<String, GeoBone> bones = new HashMap<>();
    private final Map<GeoBone, SavedPose> saved = new IdentityHashMap<>();
    private static final Identifier JUMP_EYES = new Identifier("magicaland", "geo/jump_eyes.geo.json");
    private Map<GeoBone, List<GeoCube>> eyeOverrides;
    private Map<GeoBone, EyeApertures.Eye> jumpWindows;

    private PonyFacePose(GeoBone root) {
        collect(root);
    }

    static PonyFacePose apply(GeoBone root) {
        PonyFacePose pose = new PonyFacePose(root);
        if (pose.isVisible("Smeile") || pose.isVisible("close") || pose.isVisible("ScrunchedEyes")) {
            // 动作已经指定闭眼时，不让普通眨眼替换其眼型。
            pose.scale("emot", 1);
            pose.scale("shut", 0);
        }

        for (var style : PonyExpressions.eyeStyles().values()) {
            style.bones().forEach((channel, target) -> pose.copy(PonyExpressions.CHANNELS.get(channel), target,
                    channel.endsWith("_pupil")));
        }
        return pose;
    }

    static boolean shouldRender(String boneName, String eyeStyle) {
        return PonyExpressions.shouldRender(boneName, eyeStyle);
    }

    static List<GeoCube> eyeCubes(PonyFacePose face, GeoBone bone) {
        return face == null || face.eyeOverrides == null ? bone.getCubes()
                : face.eyeOverrides.getOrDefault(bone, bone.getCubes());
    }

    boolean scope(String styleId, float lift, boolean left) {
        float wink = PonyCarryMotion.smooth(lift, .82f, .995f);
        if (!(wink > 0)) return false;
        var styles = PonyExpressions.eyeStyles();
        var style = (styleId == null ? styles.get("01") : styles.getOrDefault(styleId, styles.get("01"))).bones();
        GeoBone normal = bones.get(style.get("normal")), closed = bones.get(style.get("closed"));
        GeoBone looking = pupil(styleId, left), blinking = pupil(styleId, !left);
        if (normal == null || closed == null || looking == null || blinking == null) return false;
        float travel = "Style02CommonFace".equals(normal.getName()) ? 2.22f : 3.19f;
        float offset = travel * (1 - wink);
        eyeOverrides = PonyScopeEye.split(normal, closed, blinking, left, offset, wink);
        if (eyeOverrides == null) return false;

        // 镜筒贴眼时锁定视线，暂时覆盖冲刺表情和双眼眨眼。
        scale("emot", 1);
        scale("shut", 0);
        for (String role : List.of("angry", "happy", "scrunched")) scale(style.get(role), 0);
        scale(normal.getName(), 1);
        scale(closed.getName(), 1);
        closed.updatePosition(0, offset, 0);
        for (GeoBone eye : List.of(looking, blinking)) {
            save(eye);
            eye.updateScale(1, 1, 1);
            eye.updatePosition(0, 0, 0);
        }
        return true;
    }

    EyeApertures.Eye aperture(GeoBone bone) {
        return jumpWindows == null ? EyeApertures.forPupil(bone) : jumpWindows.get(bone);
    }

    boolean jumpEyes(String styleId, String mode) {
        var model = GeckoLibCache.getBakedModels().get(JUMP_EYES);
        if (model == null) return false;
        var styles = PonyExpressions.eyeStyles();
        var style = styleId == null ? styles.get("01") : styles.getOrDefault(styleId, styles.get("01"));
        var normal = bones.get(style.bones().get("normal"));
        var left = pupil(styleId, true);
        var right = pupil(styleId, false);
        String name = style.id() + "_" + mode;
        var shell = model.getBone(name).orElse(null);
        var leftIris = model.getBone(name + "_L").orElse(null);
        var rightIris = model.getBone(name + "_R").orElse(null);
        if (normal == null || left == null || right == null || shell == null || leftIris == null || rightIris == null)
            return false;
        var leftWindow = EyeApertures.forShell(shell, true);
        var rightWindow = EyeApertures.forShell(shell, false);
        if (leftWindow == null || rightWindow == null) return false;
        jumpWindows = new IdentityHashMap<>();
        jumpWindows.put(left, leftWindow);
        jumpWindows.put(right, rightWindow);
        eyeOverrides = new IdentityHashMap<>();
        eyeOverrides.put(normal, shell.getCubes());
        eyeOverrides.put(left, leftIris.getCubes());
        eyeOverrides.put(right, rightIris.getCubes());
        scale("emot", 1);
        scale("shut", 0);
        for (String role : List.of("angry", "happy", "scrunched", "closed")) scale(style.bones().get(role), 0);
        for (var bone : List.of(normal, left, right)) {
            save(bone);
            bone.updateScale(1, 1, 1);
            bone.updatePosition(0, 0, 0);
            bone.updateRotation(0, 0, 0);
        }
        return true;
    }

    boolean allowsGaze() {
        return isVisible("CommonFace") && !isVisible("Smeile") && !isVisible("close")
                && !isVisible("ScrunchedEyes") && !isVisible("Angry");
    }

    GeoBone pupil(String styleId, boolean left) {
        var styles = PonyExpressions.eyeStyles();
        var style = styleId == null ? styles.get("01") : styles.getOrDefault(styleId, styles.get("01"));
        return bones.get(style.bones().get(left ? "left_pupil" : "right_pupil"));
    }

    void lookBack(String styleId, float offset) {
        if (!allowsGaze()) return;
        var limits = PonyExpressions.gazeLimits(styleId);
        // 覆盖表情动画原有的单侧偏移，换边时两眼先回到中间。
        for (boolean left : new boolean[] { true, false }) {
            GeoBone eye = pupil(styleId, left);
            if (eye == null) continue;
            float limit = limits.eye(left).outward();
            float dx = left ? Math.min(limit, Math.max(0, -offset)) : Math.max(-limit, Math.min(0, -offset));
            save(eye);
            eye.updatePosition(dx, eye.getPosY(), eye.getPosZ());
        }
    }

    void gaze(String styleId, float x, float y) {
        if (!allowsGaze() || !Float.isFinite(x) || !Float.isFinite(y)) return;
        var limits = PonyExpressions.gazeLimits(styleId);
        var bounded = PonyGazeMath.bounded(x, y);
        for (boolean left : new boolean[] {true, false}) {
            GeoBone pupil = pupil(styleId, left);
            if (pupil == null) continue;
            var eye = limits.eye(left);
            boolean clipped = EyeApertures.forPupil(pupil) != null;
            // 未适配裁剪的第三方眼型使用保守的旧式限位。
            float horizontal = clipped ? bounded.x() : left ? Math.max(0, bounded.x()) : Math.min(0, bounded.x());
            float[] growth = clipped ? new float[3] : growth(pupil, left);
            float horizontalLimit = clipped ? eye.outward() : Math.min(.3f, eye.outward());
            // 原始内聚眼位仅留少量向鼻梁的余量，正常向外幅度不变。
            if (clipped && (left ? horizontal < 0 : horizontal > 0))
                horizontalLimit = Math.min(horizontalLimit, INWARD_LIMIT);
            float dx = horizontal * Math.max(0, horizontalLimit - growth[0]);
            float vertical = bounded.y() >= 0 ? (clipped ? eye.up() : Math.min(.15f, eye.up())) - growth[1]
                    : (clipped ? eye.down() : Math.min(.2f, eye.down())) - growth[2];
            float dy = bounded.y() * Math.max(0, vertical);
            save(pupil);
            pupil.updatePosition(pupil.getPosX() + dx, pupil.getPosY() + dy, pupil.getPosZ());
        }
    }

    private static float[] growth(GeoBone pupil, boolean left) {
        float outward = 0, up = 0, down = 0;
        float sx = Math.max(0, pupil.getScaleX() - 1), sy = Math.max(0, pupil.getScaleY() - 1);
        if (sx == 0 && sy == 0) return new float[3];
        for (var cube : pupil.getCubes()) {
            for (var quad : cube.quads()) {
                if (quad == null) continue;
                for (var vertex : quad.vertices()) {
                    var point = vertex.position();
                    float x = point.x() * 16 - pupil.getPivotX();
                    float y = point.y() * 16 - pupil.getPivotY();
                    outward = Math.max(outward, (left ? -x : x) * sx);
                    up = Math.max(up, y * sy);
                    down = Math.max(down, -y * sy);
                }
            }
        }
        return new float[] {outward, up, down};
    }

    private void collect(GeoBone bone) {
        bones.put(bone.getName(), bone);
        for (GeoBone child : bone.getChildBones()) {
            collect(child);
        }
    }

    private boolean isVisible(String name) {
        GeoBone bone = bones.get(name);
        return bone != null && !bone.isHidden()
                && bone.getScaleX() > 0.001f && bone.getScaleY() > 0.001f && bone.getScaleZ() > 0.001f;
    }

    private void scale(String name, float value) {
        GeoBone bone = bones.get(name);
        if (bone == null) return;
        save(bone);
        bone.updateScale(value, value, value);
    }

    private void copy(String sourceName, String targetName, boolean copyPivot) {
        GeoBone source = bones.get(sourceName);
        GeoBone target = bones.get(targetName);
        if (source == null || target == null || source == target) return;
        save(target);
        target.updateScale(source.getScaleX(), source.getScaleY(), source.getScaleZ());
        target.updatePosition(source.getPosX(), source.getPosY(), source.getPosZ());
        target.updateRotation(source.getRotX(), source.getRotY(), source.getRotZ());
        if (copyPivot) {
            // 备用眼仁原 pivot 在原点；缩放时借用同侧眼仁的轴心，避免漂移。
            target.updatePivot(source.getPivotX(), source.getPivotY(), source.getPivotZ());
        }
    }

    private void save(GeoBone bone) {
        saved.computeIfAbsent(bone, SavedPose::capture);
    }

    @Override
    public void close() {
        saved.forEach((bone, pose) -> pose.restore(bone));
    }

    private record SavedPose(float sx, float sy, float sz, float x, float y, float z,
                             float rx, float ry, float rz, float px, float py, float pz,
                             boolean scaleChanged, boolean positionChanged, boolean rotationChanged) {
        static SavedPose capture(GeoBone bone) {
            return new SavedPose(bone.getScaleX(), bone.getScaleY(), bone.getScaleZ(),
                    bone.getPosX(), bone.getPosY(), bone.getPosZ(),
                    bone.getRotX(), bone.getRotY(), bone.getRotZ(),
                    bone.getPivotX(), bone.getPivotY(), bone.getPivotZ(),
                    bone.hasScaleChanged(), bone.hasPositionChanged(), bone.hasRotationChanged());
        }

        void restore(GeoBone bone) {
            bone.updateScale(sx, sy, sz);
            bone.updatePosition(x, y, z);
            bone.updateRotation(rx, ry, rz);
            bone.updatePivot(px, py, pz);
            bone.resetStateChanges();
            if (scaleChanged) bone.markScaleAsChanged();
            if (positionChanged) bone.markPositionAsChanged();
            if (rotationChanged) bone.markRotationAsChanged();
        }
    }
}
