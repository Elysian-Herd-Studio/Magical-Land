package top.elysianherd.magicaland.client.render;

import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** 眼白和睫毛的左右两侧共用骨骼，仅为本次举镜筛选方块。 */
final class PonyScopeEye {
    private PonyScopeEye() {}

    static Map<GeoBone, List<GeoCube>> split(GeoBone normal, GeoBone closed, GeoBone blinking,
                                            boolean lookingLeft, float offset, float wink) {
        var open = new ArrayList<GeoCube>();
        var lid = new ArrayList<GeoCube>();
        var iris = new ArrayList<GeoCube>();
        for (var cube : closed.getCubes()) if (left(cube) != lookingLeft) lid.add(cube);
        for (var cube : normal.getCubes()) if (left(cube) == lookingLeft) open.add(cube);
        if (open.isEmpty() || lid.isEmpty() || open.size() == normal.getCubes().size()
                || lid.size() == closed.getCubes().size()) return null;
        if (wink < 1) {
            float top = (24.08f + offset) / 16, bottom = (23.5f + .58f * wink) / 16;
            for (var cube : normal.getCubes()) {
                if (left(cube) == lookingLeft) continue;
                // 保留眼白与外侧竖眼线，横向睫毛随闭眼骨骼移动。
                if (cube.size().y >= 1.5 || Math.abs(cube.rotation().z) > 1.2)
                    trim(open, cube, bottom, top);
            }
            for (var cube : blinking.getCubes()) trim(iris, cube, bottom, top);
        }
        var result = new IdentityHashMap<GeoBone, List<GeoCube>>();
        result.put(normal, open);
        result.put(closed, lid);
        result.put(blinking, iris);
        return result;
    }

    private static boolean left(GeoCube cube) {
        // GeckoLib 烘焙时反转了模型的 X 轴。
        for (var quad : cube.quads()) {
            if (quad == null) continue;
            var center = new Vector3f();
            for (var vertex : quad.vertices()) center.add(vertex.position());
            return EyeApertures.cubeTransform(cube).transformPosition(center.mul(.25f)).x < 0;
        }
        return false;
    }

    private static void trim(List<GeoCube> target, GeoCube cube, float bottom, float top) {
        var transform = EyeApertures.cubeTransform(cube);
        var inverse = transform.invert(new org.joml.Matrix4f());
        var quads = new GeoQuad[cube.quads().length];
        float min = top, max = bottom;
        for (int q = 0; q < quads.length; q++) {
            var quad = cube.quads()[q];
            if (quad == null) continue;
            var vertices = new GeoVertex[quad.vertices().length];
            for (int i = 0; i < vertices.length; i++) {
                var v = quad.vertices()[i];
                var p = transform.transformPosition(new Vector3f(v.position()));
                p.y = Math.max(bottom, Math.min(top, p.y));
                min = Math.min(min, p.y);
                max = Math.max(max, p.y);
                vertices[i] = new GeoVertex(inverse.transformPosition(p), v.texU(), v.texV());
            }
            quads[q] = new GeoQuad(vertices, quad.normal(), quad.direction());
        }
        if (max > min)
            target.add(new GeoCube(quads, cube.pivot(), cube.rotation(), cube.size(), cube.inflate(), cube.mirror()));
    }
}
