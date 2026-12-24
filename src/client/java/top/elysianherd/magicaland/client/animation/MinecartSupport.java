package top.elysianherd.magicaland.client.animation;

/** 车内坐标以车底内表面为零，长度用模型像素，旋转用角度。 */
public final class MinecartSupport {
    @FunctionalInterface
    public interface Sink {
        void set(String bone, double rx, double ry, double rz, double x, double y, double z);
    }

    public record Grip(double bend, double lift, double slide, double spread, double yaw, double tuck) {
        public Grip interpolate(Grip other, double weight) {
            if (weight <= 0) return this;
            if (weight >= 1) return other;
            return new Grip(bend + weight * (other.bend - bend), lift + weight * (other.lift - lift),
                    slide + weight * (other.slide - slide), spread + weight * (other.spread - spread),
                    yaw + weight * (other.yaw - yaw), tuck + weight * (other.tuck - tuck));
        }
    }

    private static final double COS_HIP = Math.cos(Math.toRadians(15));
    private static final double SIN_HIP = Math.sin(Math.toRadians(15));
    private final Sink sink;
    private final double x, y, z, cp, sp, cr, sr;

    private MinecartSupport(Sink sink, double pitch, double roll, double x, double y, double z) {
        this.sink = sink;
        this.x = x;
        this.y = y + 14;
        this.z = z;
        cp = Math.cos(Math.toRadians(pitch));
        sp = Math.sin(Math.toRadians(pitch));
        cr = Math.cos(Math.toRadians(roll));
        sr = Math.sin(Math.toRadians(roll));
    }

    public static void solve(Sink sink, double pitch, double roll, double x, double y, double z,
                             Grip left, Grip right, double tailX, double tailY, double tailZ,
                             double tailPitch, double tailYaw, double tailRoll) {
        var body = new MinecartSupport(sink, pitch, roll, x, y, z);
        body.front(1, left);
        body.front(-1, right);
        body.hind(1, 6);
        body.hind(-1, 5.5);
        body.place("Tail", tailPitch, tailYaw, tailRoll, 0, 16, 8, tailX, tailY, tailZ);
    }

    // 反向消去身体的侧倾和俯仰，得到子骨骼的局部位移。
    private void place(String name, double rx, double ry, double rz, double px, double py, double pz,
                       double targetX, double targetY, double targetZ) {
        double dx = targetX - x, dy = targetY - y, dz = targetZ - z;
        double up = dx * sr + dy * cr;
        sink.set(name, rx, ry, rz, dx * cr - dy * sr - px, up * cp - dz * sp + 14 - py, up * sp + dz * cp - pz);
    }

    private void front(int side, Grip grip) {
        double tilt = Math.toRadians(grip.bend), yaw = Math.toRadians(grip.yaw);
        double c = Math.cos(yaw), s = Math.sin(yaw), ct = Math.cos(tilt), st = Math.sin(tilt);
        double reach = (6.6 + grip.slide) * ct;
        double elbowX = side * (2.66 + grip.spread) + s * reach;
        double elbowZ = -9.61 + c * reach;
        // 车沿宽两像素，按前臂的倾角选择内侧或外侧棱作为支点。
        double edge = tilt > 0 ? -10 : -8;
        double elbowY = 8.005 + grip.lift + ((elbowZ - edge) * st + 2 * Math.abs(s * st)) / (c * ct);

        double shoulderX = x + side * 2.8 * cr - 5 * sp * sr;
        double shoulderZ = z - 5 * cp;
        double along = c * (shoulderZ - elbowZ) + s * (shoulderX - elbowX);
        double offset = Math.max(-.87, Math.min(.87, along / Math.sqrt(40)));
        double desired = -18.435 - Math.toDegrees(Math.asin(offset)) + grip.tuck;
        double limit = grip.bend - 7.5;
        double arm = Math.max(-51, (limit + desired - Math.hypot(limit - desired, 3.4)) * .5);
        double ca = Math.cos(Math.toRadians(arm)), sa = Math.sin(Math.toRadians(arm));
        double back = -6 * sa - 2.5 * ca;
        double rx = arm - Math.toDegrees(Math.atan2(sp * cr, sp * sr * s + cp * c));
        double ry = -Math.toDegrees(Math.asin(sp * sr * c - cp * s));
        double rz = -Math.toDegrees(Math.atan2(cp * sr * c + sp * s, cr * c));
        place(side > 0 ? "LForeLeg" : "RForeLeg", rx, ry, rz, side * 3, 13, -4,
                elbowX + c * side * .5 + s * back, elbowY + 6 * ca - 2.5 * sa, elbowZ - s * side * .5 + c * back);

        // 上下臂外棱重合，弯折时仍能封住肘部。
        double dy = 2.5 * ct - ca + 2.5 * sa, dz = -2.5 * st + sa + 2.5 * ca;
        sink.set(side > 0 ? "LFrontCalf" : "RFrontCalf", -90 + grip.bend - arm, 0, 0,
                0, ca * dy - sa * dz, sa * dy + ca * dz);
        sink.set(side > 0 ? "LFrontHoof" : "RFrontHoof", 0, 0, 0, 0, -.61, 0);
    }

    private void hind(int side, double pivotZ) {
        // 两侧髋关节的轴心相差半像素，分别对齐后腿下段。
        double length = 7 - pivotZ;
        double rx = -15 - Math.toDegrees(Math.atan2(sp * cr, cp));
        double ry = -Math.toDegrees(Math.asin(sp * sr));
        double rz = -Math.toDegrees(Math.atan2(cp * sr, cr));
        place(side > 0 ? "LHindLeg" : "RHindLeg", rx, ry, rz, side * 3, 13, pivotZ,
                side * 3, 2.54 + 3 * COS_HIP + length * SIN_HIP, 2.48 + 3 * SIN_HIP - length * COS_HIP);
        sink.set(side > 0 ? "LHindCalf" : "RHindCalf", -75, 0, 0, 0, 0, 0);
    }
}
