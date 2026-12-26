package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.function.Function;
import org.joml.Vector3f;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.keyframe.BoneAnimationQueue;

public final class BoatPose {
    private BoatPose() {}

    public record Details(float width, float leftArm, float rightArm, float leftCalf, float rightCalf,
                          String eyes, float leftX, float leftY, float rightX, float rightY) {
        public float width(String bone) {
            return "Body".equals(bone) ? width : 1;
        }

        public float length(String bone) {
            return switch (bone) {
                case "LForeLeg" -> leftArm;
                case "RForeLeg" -> rightArm;
                case "LFrontCalf" -> leftCalf;
                case "RFrontCalf" -> rightCalf;
                default -> 1;
            };
        }
    }

    static Details apply(BoatMotion.Frame frame, boolean mirrorTail, float headYaw, float headPitch,
                         Function<String, Animation> clips, Map<String, BoneAnimationQueue> queues) {
        Map<String, float[]> pose = null;
        double total = 0, reaching = 0, lean = 0;
        for (var layer : frame.layers()) {
            if (layer.weight() <= 0) continue;
            double tick = layer.seconds() * 20;
            var next = PonyReactionPose.sample(clips.apply(layer.clip()), tick);
            var face = PonyReactionPose.sample(clips.apply("face." + layer.clip()), tick);
            if (next == null || face == null) continue;
            next.putAll(face);
            if (layer.mirror()) mirror(next, layer.clip().startsWith("boat_front"));
            if (layer.clip().equals("boat_dip") || layer.clip().equals("boat_watch")) {
                reaching += layer.weight();
                double edge = Math.min(layer.seconds() - 4.75, 11.83 - layer.seconds());
                lean = Math.max(0, Math.min(1, edge / 1.12));
            }
            total += layer.weight();
            pose = pose == null ? next : PonyGaitTurn.blend(pose, next, (float) (layer.weight() / total));
        }
        if (pose == null || !pose.containsKey("Body") || !pose.containsKey("Head") || !PonyGaitTurn.hasLegs(pose))
            return null;
        // 探水途中开船，前蹄绕过船舷，后腿回摆时避开船底。
        if (reaching > 0 && reaching < total) {
            double progress = reaching / total;
            double arc = 4 * progress * (1 - progress);
            double lift = Math.toRadians(arc);
            pose.get("LForeLeg")[0] += (float) (lift * (.65 + 11.35 * lean));
            pose.get("RForeLeg")[0] += (float) (lift * (.65 + 6.85 * lean));
            float[] body = pose.get("Body");
            var up = new Vector3f(0, (float) (arc * lean), 0)
                    .rotateZ(body[2]).rotateY(body[1]).rotateX(-body[0]);
            shift(pose.get("LHindLeg"), up, .5f);
            shift(pose.get("RHindLeg"), up, 1.04f);
        }
        // 镜像只翻转尾巴造型，保留卧姿挂点和避桨角度。
        if (mirrorTail) pose.forEach((name, p) -> {
            if (name.endsWith("Tail")) reflect(p);
        });
        float[] head = pose.get("Head");
        float pitch = (float) (Math.toRadians(Math.max(-14, Math.min(17, headPitch * .32))) * frame.lookWeight());
        head[0] -= pitch;
        // 卧姿低头时让后发垂在筏面上，保留动作原有的摆动。
        if (frame.raft() && pitch > 0 && pose.get("BackMane") != null) pose.get("BackMane")[0] += pitch;
        head[1] -= (float) (Math.toRadians(24 * Math.sin(Math.toRadians(headYaw - frame.yaw()))) * frame.lookWeight());

        // 表情由眼型渲染器处理，手动表情保留优先权。
        float[] left = pose.remove("leye"), right = pose.remove("reye");
        float smile = visibility(pose, "Smeile"), closed = visibility(pose, "close");
        float normal = visibility(pose, "CommonFace");
        String eyes = smile >= .5f ? "happy" : closed >= .5f ? "closed" : normal >= .5f ? "normal" : "half";
        var details = new Details(localScale(pose, "Body", 6),
                localScale(pose, "LForeLeg", 7), localScale(pose, "RForeLeg", 7),
                localScale(pose, "LFrontCalf", 7), localScale(pose, "RFrontCalf", 7), eyes,
                left == null ? 0 : left[3], left == null ? 0 : left[4],
                right == null ? 0 : right[3], right == null ? 0 : right[4]);
        PonyGaitTurn.write(pose, queues);
        return details;
    }

    private static float visibility(Map<String, float[]> pose, String name) {
        float[] channel = pose.remove(name);
        return channel == null ? 0 : channel[6];
    }

    // 只缩放当前方块。把长度补偿传给子骨骼会把支撑蹄推离船沿。
    private static float localScale(Map<String, float[]> pose, String name, int axis) {
        float[] p = pose.get(name);
        float value = p[axis];
        p[axis] = 1;
        return value;
    }

    private static void mirror(Map<String, float[]> pose, boolean front) {
        swap(pose, "LeftEar", "RightEar");
        swap(pose, "leye", "reye");
        swap(pose, "LForeLeg", "RForeLeg");
        swap(pose, "LFrontCalf", "RFrontCalf");
        swap(pose, "LFrontHoof", "RFrontHoof");
        swap(pose, "LHindLeg", "RHindLeg");
        swap(pose, "LHindCalf", "RHindCalf");
        swap(pose, "LHindHoof", "RHindHoof");
        pose.forEach((name, p) -> {
            // 前座尾巴始终从同一侧绕开后座。
            if (front && name.contains("Tail")) return;
            reflect(p);
        });
        // 模型两侧大腿的转轴在 Z 方向相差半格。
        mirrorHip(pose.get("LHindLeg"), .5f);
        mirrorHip(pose.get("RHindLeg"), -.5f);
    }

    private static void reflect(float[] p) {
        p[1] = -p[1];
        p[2] = -p[2];
        p[3] = -p[3];
    }

    private static void mirrorHip(float[] p, float dz) {
        if (p == null) return;
        var delta = new Vector3f(0, 0, dz).rotateX(p[0]).rotateY(-p[1]).rotateZ(-p[2]);
        delta.z -= dz;
        shift(p, delta, 1);
    }

    private static void shift(float[] p, Vector3f offset, float weight) {
        p[3] += offset.x * weight;
        p[4] += offset.y * weight;
        p[5] += offset.z * weight;
    }

    private static void swap(Map<String, float[]> pose, String left, String right) {
        if (!pose.containsKey(left) || !pose.containsKey(right)) return;
        float[] previous = pose.get(left);
        pose.put(left, pose.get(right));
        pose.put(right, previous);
    }
}
