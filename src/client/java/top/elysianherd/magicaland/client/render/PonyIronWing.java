package top.elysianherd.magicaland.client.render;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.util.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.util.RenderUtils;
import top.elysianherd.magicaland.client.config.ModelConfig;

final class PonyIronWing {
    private static final Identifier FLIGHT = new Identifier("magicaland", "geo/armor/iron_wing_flight.geo.json");
    private static final Identifier MODEL = new Identifier("magicaland", "geo/armor/iron_wing.geo.json");
    private static final Identifier IRON = new Identifier("magicaland", "textures/armor/iron_wing.png");
    private static final Identifier BASE = new Identifier("magicaland", "textures/entity/base.png");
    private static final int FEATHERS = 7, PARTS = 18;
    private static BakedGeoModel model;
    private static Piece[] pieces;

    private PonyIronWing() {}

    static boolean canCover(PonyRenderer renderer, String name) {
        if (!available()) return false;
        String side = name.startsWith("L") ? "L" : "R";
        var arm = renderer.getGeoModel().getBone(side + "OpendWing").orElse(null);
        var tips = renderer.getGeoModel().getBone(side + "OpendWing01").orElse(null);
        return compatible(arm, tips);
    }

    private static boolean compatible(GeoBone arm, GeoBone tips) {
        return arm != null && tips != null && arm.getCubes().size() == 3 && tips.getCubes().size() == 4;
    }

    static boolean available() {
        var loaded = GeckoLibCache.getBakedModels().get(MODEL);
        if (loaded != model) {
            model = loaded;
            pieces = null;
            if (loaded == null) return false;
            var folded = loaded.getBone("packed").orElse(null);
            var spread = loaded.getBone("active").orElse(null);
            if (folded == null || spread == null || folded.getCubes().size() != PARTS || spread.getCubes().size() != PARTS)
                return false;
            pieces = new Piece[PARTS];
            for (int i = 0; i < PARTS; i++) {
                var cube = spread.getCubes().get(i);
                pieces[i] = new Piece(new Box(folded.getCubes().get(i)), new Box(cube), cube);
            }
        }
        return pieces != null;
    }

    static void render(PonyRenderer renderer, MatrixStack matrices, GeoBone body, VertexConsumerProvider buffers,
                       ModelConfig config, ShieldMotion.Frame frame, int light, int overlay) {
        if (config == null || !config.showWings || config.showHorn || frame.stack().isEmpty() || !available()) return;
        String side = frame.left() ? "L" : "R";
        var arm = renderer.getGeoModel().getBone(side + "OpendWing").orElse(null);
        var tips = renderer.getGeoModel().getBone(side + "OpendWing01").orElse(null);
        if (!compatible(arm, tips)) return;
        boolean armored = frame.player() != null && frame.player().getEquippedStack(EquipmentSlot.CHEST).getItem() instanceof ArmorItem;
        matrices.push();
        try {
            RenderUtils.prepMatrixForBone(matrices, body);
            renderer.frameShield(matrices, frame);
            Matrix4f root = new Matrix4f(matrices.peek().getPositionMatrix()).scale(1f / 16);
            if (!frame.left()) root.scale(-1, 1, 1);
            root.mul(shoulder(frame, armored));
            float open = (float) frame.open();

            var paint = renderer.wingPaint();
            var layout = renderer.wingLayout();
            for (int i = 0; i < FEATHERS; i++) {
                var bone = i < 3 ? arm : tips;
                var cube = bone.getCubes().get(i < 3 ? i : i - 3);
                boolean painted = paint != null && layout != null && layout.parts.containsKey(bone.getName());
                String color = config.wingSegments[i] == null ? config.wingColor : config.wingSegments[i];
                var tint = painted ? paint : BodyTintTextures.get(config, color);
                var buffer = buffers.getBuffer(RenderLayer.getEntityCutoutNoCull(tint == null ? BASE : tint));
                draw(renderer, root, i, open, cube, !frame.left(), painted ? layout : null, buffer,
                        tint == null ? renderer.parseHexColor(color) : 0xFFFFFF, light, overlay);
            }
            var armor = ItemRenderer.getArmorGlintConsumer(buffers, RenderLayer.getArmorCutoutNoCull(IRON),
                    false, frame.stack().hasGlint());
            for (int i = FEATHERS; i < PARTS; i++)
                draw(renderer, root, i, open, pieces[i].cube, false, null, armor, 0xFFFFFF, light, overlay);
        } finally { matrices.pop(); }
    }

    static void renderAttached(PonyRenderer renderer, MatrixStack matrices, GeoBone bone,
                             VertexConsumerProvider buffers, ShieldMotion.Frame frame, int light, int overlay) {
        if (bone.isHidden() || bone.getScaleX() <= 0 || bone.getScaleY() <= 0 || bone.getScaleZ() <= 0
                || frame.stack().isEmpty() || frame.left() != bone.getName().startsWith("L")) return;
        String part = switch (bone.getName()) {
            case "LOpendWing", "ROpendWing" -> "arm";
            case "LOpendWing01", "ROpendWing01" -> "tip";
            case "LClosedWing", "RClosedWing" -> "folded";
            default -> null;
        };
        var flight = GeckoLibCache.getBakedModels().get(FLIGHT);
        if (part == null || flight == null) return;
        var armor = flight.getBone(part).orElse(null);
        if (armor == null) return;
        matrices.push();
        try {
            // 翼尖沿用自己的关节，同时继承翼根本帧的拍动。
            RenderUtils.prepMatrixForBone(matrices, bone);
            if (!frame.left()) ManeMirror.reflect(matrices);
            PonyArmorRenderer.renderPart(renderer, matrices, armor, buffers, IRON, 0xFFFFFF,
                    frame.stack().hasGlint(), light, overlay, null);
        } finally { matrices.pop(); }
    }

    private static Matrix4f shoulder(ShieldMotion.Frame frame, boolean armored) {
        double open = frame.open(), sweep = frame.sweep(), hit = frame.impact(), settle = frame.settle();
        float z = (float) (-2.91 + 6.26 * (1 - open));
        float x = (float) (-.175 * sweep - .156 * settle - .15 * hit - .11 * open - (armored ? .6 * (1 - open) : 0));
        float y = (float) (.43 * sweep - .13 * settle - .3 * hit);
        return new Matrix4f().translation(x - 3.68f, y + 17, z + (float) (-.2 * settle + .35 * hit))
                .rotateZYX((float) Math.toRadians(-4 * sweep - 2.4 * hit),
                        (float) Math.toRadians(34 * sweep - 1.45 * settle + 5.8 * hit),
                        (float) Math.toRadians(1.6 * settle - 3.5 * hit - 6 * sweep - 2.25 * frame.rise() + .46 * frame.pitch()))
                .translate(3.62f, -17, -z);
    }

    // 两端的方块都以自身中心为轴，按翼根到翼尖、内层到外层的相同次序配对。
    private record Box(Vector3f center, Vector3f x, Vector3f y, Vector3f z) {
        Box(GeoCube cube) {
            this(new Vector3f((float) cube.pivot().x, (float) cube.pivot().y, (float) cube.pivot().z),
                    new Vector3f((float) cube.size().x, 0, 0), new Vector3f(0, (float) cube.size().y, 0),
                    new Vector3f(0, 0, (float) cube.size().z));
            var r = cube.rotation();
            var rotation = new Quaternionf().rotationZYX((float) r.z, (float) r.y, (float) r.x);
            x.rotate(rotation);
            y.rotate(rotation);
            z.rotate(rotation);
        }
    }

    private record Piece(Box folded, Box spread, GeoCube cube) {
        Matrix4f transform(int index, float open) {
            Vector3f center = folded.center.lerp(spread.center, open, new Vector3f());
            Vector3f x = folded.x.lerp(spread.x, open, new Vector3f());
            Vector3f y = folded.y.lerp(spread.y, open, new Vector3f());
            Vector3f z = folded.z.lerp(spread.z, open, new Vector3f());
            float mid = 4 * open * (1 - open);
            if (index >= 3 && index < FEATHERS || index >= 13) {
                float length = mid * spread.x.length() / 10;
                Vector3f arc = new Vector3f(-.79f, -.64f, -.61f).mul(length);
                center.fma(.5f, arc);
                x.sub(arc);
            }
            if (index == 11 || index == 12) center.z += mid * (index == 11 ? .55f : 1.06f);
            // 保持羽片各面垂直，开合时只改变长度和角度。
            Vector3f up = z.cross(x, new Vector3f()).normalize();
            Vector3f back = x.cross(up, new Vector3f()).normalize();
            up.mul(y.dot(up));
            back.mul(z.dot(back));
            return new Matrix4f(x.x, x.y, x.z, 0, up.x, up.y, up.z, 0, back.x, back.y, back.z, 0,
                    center.x, center.y, center.z, 1);
        }
    }

    private static void draw(PonyRenderer renderer, Matrix4f root, int index, float open, GeoCube cube,
                             boolean flipX, BodyPaintSurface.Layout paint, VertexConsumer buffer,
                             int color, int light, int overlay) {
        var bounds = HornGlowGeometry.bounds(cube);
        Vector3f size = bounds[1].sub(bounds[0], new Vector3f());
        Vector3f center = bounds[0].lerp(bounds[1], .5f);
        Matrix4f pose = new Matrix4f(root).mul(pieces[index].transform(index, open))
                .scale((flipX ? -1 : 1) / size.x, 1 / size.y, 1 / size.z).translate(-center.x, -center.y, -center.z);
        Matrix3f normals = pose.normal(new Matrix3f());
        boolean reversed = pose.determinant3x3() < 0;
        float r = (color >> 16 & 255) / 255f, g = (color >> 8 & 255) / 255f, b = (color & 255) / 255f;
        for (var quad : cube.quads()) {
            if (quad == null) continue;
            var normal = normals.transform(new Vector3f(quad.normal())).normalize();
            var surface = paint == null ? null : paint.faces.get(quad);
            if (surface != null) surface.emit(quad, pose, normal, buffer, light, overlay, r, g, b, 1);
            else if (reversed) ManeMirror.emitReversed(quad, pose, normal, buffer, light, overlay, r, g, b, 1);
            else renderer.createVerticesOfQuad(quad, pose, normal, buffer, light, overlay, r, g, b, 1);
        }
    }
}
