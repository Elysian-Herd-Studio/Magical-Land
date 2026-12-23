package top.elysianherd.magicaland.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.util.RenderUtil;

final class EyeApertureRender {
    private final EyeApertures.Eye eye;
    private final Matrix4f parentToRender, boneToParent;

    private EyeApertureRender(PoseStack parent, GeoBone bone, EyeApertures.Eye eye) {
        this.eye = eye;
        parentToRender = new Matrix4f(parent.last().pose());
        PoseStack local = new PoseStack();
        RenderUtil.prepMatrixForBone(local, bone);
        boneToParent = new Matrix4f(local.last().pose());
    }

    static EyeApertureRender begin(PoseStack parent, GeoBone bone, PonyFacePose pose) {
        var eye = pose == null ? EyeApertures.forPupil(bone) : pose.aperture(bone);
        return eye == null ? null : new EyeApertureRender(parent, bone, eye);
    }

    void cube(PoseStack stack, GeoCube cube, VertexConsumer buffer, int light, int overlay,
            int packedColor) {
        Matrix4f local = new Matrix4f(boneToParent).mul(EyeApertures.cubeTransform(cube));
        RenderUtil.translateToPivotPoint(stack, cube);
        RenderUtil.rotateMatrixAroundCube(stack, cube);
        RenderUtil.translateAwayFromPivotPoint(stack, cube);
        for (var quad : cube.quads()) {
            if (quad == null) continue;
            Vector3f normal = stack.last().normal().transform(new Vector3f(quad.normal()));
            RenderUtil.fixInvertedFlatCube(cube, normal);
            var vertices = quad.vertices();
            if (vertices.length != 4) continue;
            EyeApertureClip.Vertex[] input = new EyeApertureClip.Vertex[4];
            for (int i = 0; i < 4; i++) {
                var v = vertices[i];
                var p = local.transformPosition(new Vector3f(v.position()));
                input[i] = new EyeApertureClip.Vertex(p.x, p.y, p.z, v.texU(), v.texV());
            }
            for (var polygon : eye.aperture().clipQuad(input[0], input[1], input[2], input[3])) {
                if (polygon.size() == 4) {
                    for (var v : polygon) vertex(v, normal, buffer, light, overlay, packedColor);
                } else for (int i = 1; i + 1 < polygon.size(); i++) {
                    vertex(polygon.get(0), normal, buffer, light, overlay, packedColor);
                    vertex(polygon.get(i), normal, buffer, light, overlay, packedColor);
                    vertex(polygon.get(i + 1), normal, buffer, light, overlay, packedColor);
                    vertex(polygon.get(i + 1), normal, buffer, light, overlay, packedColor);
                }
            }
        }
    }

    private void vertex(EyeApertureClip.Vertex v, Vector3f n, VertexConsumer buffer, int light, int overlay,
            int packedColor) {
        Vector3f p = parentToRender.transformPosition(new Vector3f((float) v.x(), (float) v.y(), (float) v.z()));
        buffer.addVertex(p.x, p.y, p.z, packedColor, (float) v.u(), (float) v.v(), overlay, light, n.x, n.y, n.z);
    }
}
