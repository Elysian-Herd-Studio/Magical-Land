package top.elysianherd.magicaland.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import top.elysianherd.magicaland.client.animation.ClientStorm;

/** 在当前玩家的骨骼矩阵上投影剪影和骨架，不修改共享模型。 */
final class StormEffects {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("magicaland", "geo/mare_skeleton.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("magicaland", "textures/entity/mare_skeleton.png");

    private abstract static class Layers extends RenderStateShard {
        private Layers() { super("storm", () -> {}, () -> {}); }

        static final RenderType SILHOUETTE = solid("storm_silhouette", COLOR_WRITE);
        static final RenderType DEPTH = solid("storm_depth", DEPTH_WRITE);
        static final RenderType BONES = RenderType.create("storm_skeleton", DefaultVertexFormat.POSITION_TEX_COLOR,
                VertexFormat.Mode.QUADS, 16384, RenderType.CompositeState.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionTexColorShader))
                        .setTextureState(new TextureStateShard(TEXTURE, false, false))
                        .setDepthTestState(LEQUAL_DEPTH_TEST).setCullState(NO_CULL).createCompositeState(false));

        private static RenderType solid(String name, WriteMaskStateShard mask) {
            return RenderType.create(name, DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 32768,
                    RenderType.CompositeState.builder().setShaderState(POSITION_COLOR_SHADER)
                            .setWriteMaskState(mask).setDepthTestState(LEQUAL_DEPTH_TEST)
                            .setCullState(NO_CULL).createCompositeState(false));
        }
    }

    private record Piece(Matrix4f transform, GeoCube cube) {}

    private final List<Vector3f> shape = new ArrayList<>();
    private final List<Piece> bones = new ArrayList<>();
    private final Matrix4f view = new Matrix4f(RenderSystem.getModelViewMatrix());
    private final Matrix4f inverse = view.invert(new Matrix4f());
    private final BakedGeoModel skeleton;
    private final double seconds;
    private float unit = 1f / 16;

    StormEffects(ClientStorm.Frame frame) {
        seconds = frame.seconds();
        skeleton = frame.xray() ? GeckoLibCache.getBakedModels().get(MODEL) : null;
    }

    boolean xray() { return skeleton != null; }

    boolean capture(PoseStack stack, GeoBone bone) {
        if (bone.isHidden() || bone.getCubes().isEmpty() || "magic".equals(bone.getName())) return xray();
        for (var parent = bone; parent != null; parent = parent.getParent()) {
            if ("Face".equals(parent.getName()) || Math.abs(parent.getScaleX() * parent.getScaleY()
                    * parent.getScaleZ()) < .001f) return xray();
        }
        Matrix4f pose = view.mul(stack.last().pose(), new Matrix4f());
        if ("Body".equals(bone.getName())) unit = pose.getScale(new Vector3f()).y / 16;
        for (var cube : bone.getCubes()) {
            var transform = pose.mul(EyeApertures.cubeTransform(cube), new Matrix4f());
            for (var quad : cube.quads()) if (quad != null)
                for (var vertex : quad.vertices()) shape.add(transform.transformPosition(vertex.position(), new Vector3f()));
        }
        if (xray()) skeleton.getBone(bone.getName()).ifPresent(part -> {
            for (var cube : part.getCubes())
                bones.add(new Piece(pose.mul(EyeApertures.cubeTransform(cube), new Matrix4f()), cube));
        });
        return xray();
    }

    void finish(MultiBufferSource buffers) {
        if (shape.isEmpty() || !(unit > 0)) return;
        var color = buffers.getBuffer(Layers.SILHOUETTE);
        int step = (int) ((seconds - .425) * 13);
        int side = step % 2 == 0 ? -1 : 1;
        float fade = (float) Math.min(1, Math.min((seconds - .425) / .06, (1.17 - seconds) / .095));
        arc(color, side, step, fade);
        arc(color, -side, step + 3, fade);
        if (!xray()) return;
        float radius = unit * (float) (.51 + .105 * Math.cos(48 * (seconds - .87)));
        rim(color, radius, 0xff258eff);
        rim(color, radius * .45f, 0xffa9eaff);
        shell(color, 0, 0, 0xff03040a);
        // 先用场景深度裁剪剪影，再让骨架自遮挡，最后补写体表深度。
        var white = buffers.getBuffer(Layers.BONES);
        var point = new Vector3f();
        for (var piece : bones) {
            for (var quad : piece.cube.quads()) {
                if (quad == null) continue;
                var normal = piece.transform.transformDirection(quad.normal(), point).normalize();
                float shade = .72f + .28f * Math.max(0, normal.dot(-.4f, .64f, .65f));
                for (var vertex : quad.vertices()) {
                    piece.transform.transformPosition(vertex.position(), point);
                    white.addVertex(inverse, point.x, point.y, point.z)
                            .setUv(vertex.texU(), vertex.texV()).setColor(shade, shade, shade, 1);
                }
            }
        }
        shell(buffers.getBuffer(Layers.DEPTH), 0, 0, 0xffffffff);
    }

    private void rim(VertexConsumer out, float radius, int color) {
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4;
            shell(out, radius * (float) Math.cos(angle), radius * (float) Math.sin(angle), color);
        }
    }

    private void shell(VertexConsumer out, float dx, float dy, int color) {
        for (var p : shape) out.addVertex(inverse, p.x + dx, p.y + dy, p.z).setColor(color);
    }

    private void arc(VertexConsumer out, int side, int seed, float fade) {
        float slope = (float) Math.sin(seed * 1.75) * .93f;
        Vector3f edge = shape.get(0);
        for (var p : shape) if (side * (p.x - edge.x) + slope * (p.y - edge.y) > 0) edge = p;
        float size = unit * fade;
        var path = new Matrix4f(inverse).translate(edge).rotateZ((float) Math.atan(slope * side))
                .scale(side * size, size, size);
        for (int i = 0; i < 2; i++) {
            float width = i == 0 ? .31f : .12f;
            int color = i == 0 ? 0xff328dff : 0xffdaffff;
            segment(out, path, -2, 2, 2.4f, 3, width, color);
            segment(out, path, 2.4f, 3, 1, .45f, width, color);
            segment(out, path, 1, .45f, 3.6f, 1.2f, width, color);
            segment(out, path, 3.6f, 1.2f, -1, -1.5f, width, color);
        }
    }

    private static void segment(VertexConsumer out, Matrix4f path, float ax, float ay, float bx, float by,
                                float width, int color) {
        float scale = width / (float) Math.hypot(bx - ax, by - ay);
        float u = (bx - ax) * scale, v = (by - ay) * scale;
        out.addVertex(path, ax - u - v, ay - v + u, 0).setColor(color);
        out.addVertex(path, ax - u + v, ay - v - u, 0).setColor(color);
        out.addVertex(path, bx + u + v, by + v - u, 0).setColor(color);
        out.addVertex(path, bx + u - v, by + v + u, 0).setColor(color);
    }
}
