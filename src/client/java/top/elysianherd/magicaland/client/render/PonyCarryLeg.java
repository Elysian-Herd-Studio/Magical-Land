package top.elysianherd.magicaland.client.render;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** 按前腿方块的外侧折边求解托蹄姿势，坐标单位为模型像素。 */
final class PonyCarryLeg {
    private static final float HALF = 2, INSET = .06f, LINK = 6 - INSET;
    private static final float UPPER = (float) Math.hypot(LINK, HALF);
    private static final float OFFSET = (float) Math.atan2(HALF, LINK);
    private static final float DEG = (float) (Math.PI / 180);
    private final boolean left;
    private final Matrix4f upper, calf, hoof;
    private Matrix4f firstPersonHoof;
    private final float x;

    PonyCarryLeg(boolean left, Matrix4f upper, Matrix4f calf, Matrix4f hoof, Vector3f bite,
                 float raise, float dip, float lock, float release) {
        this.left = left;
        float side = left ? -1 : 1;
        x = side * 2.5f;
        float weight = lock * (release < 0 ? raise : 1 - smooth((release - .148f) / .085f));
        if (weight <= 0) {
            this.upper = upper;
            this.calf = calf;
            this.hoof = hoof;
            return;
        }

        Vector3f shoulder = point(upper, 13).lerp(new Vector3f(side * (3.46f - .42f * dip),
                13.72f + .5f * dip, -3.1f - .73f * dip), raise);
        Vector3f target = new Vector3f(side * 3.46f, 18, -11.54f);
        if (bite.isFinite()) target.lerp(bite, dip);
        Vector3f delta = target.sub(shoulder);
        float yaw = (float) Math.atan2(-delta.x, -delta.z);
        // 蹄底向上，物品中心到蹄关节高 5 像素，铰接棱距中心 2 像素。
        float down = 5 - delta.y, forward = (float) Math.hypot(delta.x, delta.z) + HALF;
        float reach = Math.min(UPPER + LINK, (float) Math.hypot(down, forward));
        float axis = (float) Math.atan2(forward, down);
        float along = (HALF * HALF + reach * reach) / (2 * reach);
        float bend = (float) Math.sqrt(Math.max(0, UPPER * UPPER - along * along));
        float a = axis - (float) Math.atan2(bend, along) + OFFSET;
        float b = axis + (float) Math.atan2(bend, reach - along);

        float guide = smooth(release / .22f);
        a += (22 * DEG - a) * guide;
        b += (32 * DEG - b) * guide;
        float c = (float) Math.PI - 177 * DEG * guide;
        this.upper = orient(upper, shoulder, 13, yaw, a, weight);
        this.calf = attach(this.upper, upper, calf, 8, b - a, weight);
        this.hoof = attach(this.calf, calf, hoof, 3, c - b, weight);

        // 只补偿托蹄动作引入的下穿，沿用步态自身的地面高度。
        float lift = Math.min(0, bottom(hoof)) - bottom(this.hoof);
        if (lift > 0) {
            this.upper.translateLocal(0, lift, 0);
            this.calf.translateLocal(0, lift, 0);
            this.hoof.translateLocal(0, lift, 0);
        }
    }

    private Matrix4f orient(Matrix4f base, Vector3f anchor, float y, float yaw, float pitch, float weight) {
        if (weight >= 1) return new Matrix4f().translation(anchor).rotateY(yaw).rotateX(pitch)
                .translate(-x, -y, 3.5f);
        var rotation = base.getUnnormalizedRotation(new Quaternionf()).normalize()
                .slerp(new Quaternionf().rotationY(yaw).rotateX(pitch), weight);
        var scale = base.getScale(new Vector3f()).lerp(new Vector3f(1), weight);
        return new Matrix4f().translationRotateScale(anchor, rotation, scale).translate(-x, -y, 3.5f);
    }

    private Matrix4f attach(Matrix4f parent, Matrix4f source, Matrix4f child, float y, float pitch, float weight) {
        var top = new Vector3f(x, y - 1 + INSET, -3.5f);
        var local = weight < 1 ? new Matrix4f(source).invertAffine().mul(child) : null;
        if (weight < .36f) {
            // 在局部空间保留步态的重叠量，先封住向外张开的缝，再缓慢减小重叠。
            var rest = point(local, y).sub(compensation(local));
            if (rest.y < top.y) rest.y += (top.y - rest.y) * smooth(weight / .06f);
            top.lerp(rest, 1 - smooth(weight / .36f));
        }
        var joint = orient(local, top, y, 0, pitch, weight);
        return new Matrix4f(parent).mul(joint.translateLocal(compensation(joint)));
    }

    private static Vector3f compensation(Matrix4f local) {
        float edge = HALF * Math.max(-1, Math.min(1, local.m12() / .06f));
        return new Vector3f(-edge * local.m20(), HALF * Math.abs(local.m21()), edge * (1 - local.m22()));
    }

    private static float smooth(float u) {
        u = Math.max(0, Math.min(1, u));
        return u * u * (3 - 2 * u);
    }

    private Vector3f point(Matrix4f bone, float y) {
        return bone.transformPosition(new Vector3f(x, y, -3.5f));
    }

    private float bottom(Matrix4f bone) {
        return point(bone, 1.5f).y - 2 * Math.abs(bone.m01()) - 1.5f * Math.abs(bone.m11()) - 2 * Math.abs(bone.m21());
    }

    // 蹄底翻到上方后，按前臂末端四个角离蹄面的距离补足厚度，关节端保持不动。
    private Matrix4f firstPersonHoof() {
        if (firstPersonHoof != null) return firstPersonHoof;
        var local = new Matrix4f(hoof).invertAffine().mul(calf);
        float end = point(local, 2).y;
        float radius = HALF * (Math.abs(local.m01()) + Math.abs(local.m21()));
        float extension = Math.max(0, radius - end + .025f);
        firstPersonHoof = extension == 0 ? hoof : new Matrix4f(hoof).translate(0, 3, 0)
                .scale(1, 1 + extension / 3, 1).translate(0, -3, 0);
        return firstPersonHoof;
    }

    Vector3f sole(boolean boots) {
        return point(firstPersonHoof(), boots ? -.068f : 0);
    }

    Matrix4f transform(String boneName, boolean firstPerson) {
        var pose = switch (boneName) {
            case "LForeLeg" -> left ? upper : null;
            case "RForeLeg" -> left ? null : upper;
            case "LFrontCalf" -> left ? calf : null;
            case "RFrontCalf" -> left ? null : calf;
            case "LFrontHoof" -> left ? hoof : null;
            case "RFrontHoof" -> left ? null : hoof;
            default -> null;
        };
        return firstPerson && pose == hoof ? firstPersonHoof() : pose;
    }

    Vector3f item() {
        return point(hoof, -2);
    }
}
