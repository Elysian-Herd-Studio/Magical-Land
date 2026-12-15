package top.elysianherd.magicaland.client.render;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoQuad;
import top.elysianherd.magicaland.bodypaint.BodyPaintData;

public final class BodyPaintSurface {
    @FunctionalInterface
    public interface Observer {
        void face(String bone, GeoQuad quad, Matrix4f matrix, BodyPaintSurface surface);
    }

    private static final int SIZE = BodyPaintData.SIZE;
    private static final Map<String, Slot> SLOTS = new HashMap<>();
    private record Slot(int row, int first, int width, int height, int count) {}

    // 版本 1 的固定槽位，按骨骼、方块序号和面区分，左右对称的 UV 各自独立。
    static {
        int row = 0;
        row = reserve(row, 28, 28, 1, "Body");
        row = reserve(row, 18, 18, 1, "Head");
        row = reserve(row, 8, 18, 1, "LHindCalf", "RHindCalf");
        row = reserve(row, 12, 12, 1, "Neck", "LHindLeg", "RHindLeg", "LClosedWing", "RClosedWing");
        row = reserve(row, 8, 12, 1, "LForeLeg", "LFrontCalf", "RForeLeg", "RFrontCalf", "LeftEar", "RightEar");
        row = reserve(row, 8, 8, 1, "LFrontHoof", "RFrontHoof", "LHindHoof", "RHindHoof", "Horn");
        row = reserve(row, 4, 4, 2, "Nose");
        row = reserve(row, 18, 6, 3, "LOpendWing", "ROpendWing");
        reserve(row, 22, 6, 4, "LOpendWing01", "ROpendWing01");
    }

    private static int reserve(int row, int w, int h, int count, String... names) {
        int columns = SIZE / w, slot = 0;
        for (String name : names) {
            SLOTS.put(name, new Slot(row, slot, w, h, count));
            slot += count * 6;
        }
        int end = row + (slot + columns - 1) / columns * h;
        if (end > SIZE) throw new IllegalStateException("Body paint layout overflow");
        return end;
    }

    private final int offset;
    private final float u0, v0, du, dv;
    private final int width, height;
    private final CutieMarkTexture.Side side;
    final int cube;
    final Direction direction;
    private final int top;

    private BodyPaintSurface(GeoQuad quad, Slot slot, int cube, String bone) {
        this.cube = cube;
        direction = quad.direction();
        int order = switch (direction) {
            case NORTH -> 0;
            case SOUTH -> 1;
            case EAST -> 2;
            case WEST -> 3;
            case UP -> 4;
            case DOWN -> 5;
        };
        int ordinal = slot.first + 6 * cube + order;
        int columns = SIZE / slot.width;
        offset = (slot.row + ordinal / columns * slot.height) * SIZE + ordinal % columns * slot.width;
        float minU = 1, minV = 1, maxU = 0, maxV = 0;
        float highest = Float.NEGATIVE_INFINITY;
        for (var vertex : quad.vertices()) {
            minU = Math.min(minU, vertex.texU()); minV = Math.min(minV, vertex.texV());
            maxU = Math.max(maxU, vertex.texU()); maxV = Math.max(maxV, vertex.texV());
            highest = Math.max(highest, vertex.position().y());
        }
        top = Math.round(highest * 32) - (direction == Direction.DOWN ? 0 : 1);
        u0 = minU;
        v0 = minV;
        width = Math.round((maxU - minU) * SIZE);
        height = Math.round((maxV - minV) * SIZE);
        du = (maxU - minU) / width;
        dv = (maxV - minV) / height;
        side = CutieMarkTexture.sideForBone(bone);
    }

    public int width() { return width; }
    public int height() { return height; }
    int fromGround(int y) { return direction.getAxis() == Direction.Axis.Y ? top : top - y; }
    int patternX(int x) { return direction == Direction.WEST ? width - 1 - x : x; }
    public int index(int x, int y) {
        return x < 0 || x >= width || y < 0 || y >= height ? -1 : offset + y * SIZE + x;
    }
    public int x(float u) { return Math.max(0, Math.min(width - 1, (int) ((u - u0) / du))); }
    public int y(float v) { return Math.max(0, Math.min(height - 1, (int) ((v - v0) / dv))); }
    public float u(int x) { return u0 + x * du; }
    public float v(int y) { return v0 + y * dv; }

    public int markIndex(int x, int y) {
        return CutieMarkTexture.pixelIndex(side, (int) ((u(x) + .5f * du) * SIZE),
                (int) ((v(y) + .5f * dv) * SIZE), SIZE, SIZE);
    }

    public boolean isMark(int x, int y) { return markIndex(x, y) >= 0; }

    static final class Layout {
        final Map<GeoQuad, BodyPaintSurface> faces = new IdentityHashMap<>();
        final Map<String, java.util.List<BodyPaintSurface>> parts = new HashMap<>();

        Layout(GeoBone root) { collect(root); }

        private void collect(GeoBone bone) {
            Slot slot = SLOTS.get(bone.getName());
            if (slot != null && slot.count == bone.getCubes().size()) {
                var surfaces = new IdentityHashMap<GeoQuad, BodyPaintSurface>();
                for (int i = 0; i < slot.count; i++) {
                    for (var q : bone.getCubes().get(i).quads()) {
                        if (q == null) continue;
                        var face = new BodyPaintSurface(q, slot, i, bone.getName());
                        if (face.width > 0 && face.height > 0 && face.width <= slot.width && face.height <= slot.height)
                            surfaces.put(q, face);
                    }
                }
                if (surfaces.size() == 6 * slot.count) {
                    faces.putAll(surfaces);
                    parts.put(bone.getName(), java.util.List.copyOf(surfaces.values()));
                }
            }
            for (var child : bone.getChildBones()) collect(child);
        }
    }

    void emit(GeoQuad quad, Matrix4f matrix, Vector3f normal, VertexConsumer buffer, int light, int overlay,
            float red, float green, float blue, float alpha) {
        Vector3f p = new Vector3f();
        for (var vertex : quad.vertices()) {
            matrix.transformPosition(vertex.position(), p);
            float u = offset % SIZE + (vertex.texU() - u0 < du * .5f ? .001f : width - .001f);
            float v = offset / SIZE + (vertex.texV() - v0 < dv * .5f ? .001f : height - .001f);
            buffer.vertex(p.x, p.y, p.z, red, green, blue, alpha, u / SIZE, v / SIZE, overlay, light,
                    normal.x, normal.y, normal.z);
        }
    }
}
