package top.elysianherd.magicaland.client.render;

public final class WingSegments {
    private WingSegments() {}

    public static int region(String bone, int cube, int u, int v) {
        return switch (bone) {
            case "LOpendWing", "ROpendWing" -> cube >= 0 && cube < 3 ? cube : -1;
            case "LOpendWing01", "ROpendWing01" -> cube >= 0 && cube < 4 ? cube + 3 : -1;
            case "LClosedWing", "RClosedWing" -> folded(bone.charAt(0) == 'L', u, v);
            default -> -1;
        };
    }

    // 收翼时转角延续内翼第一根，上下两排分别延续外翼第二、四根。
    private static int folded(boolean left, int u, int v) {
        if (v < 104) {
            if (v < 92 || u < 76 || u >= 84) return -1;
            return v >= 100 ? 0 : u < 80 ? 4 : 6;
        }
        if (v >= 112 || u < 64 || u >= 96) return -1;
        boolean bend = u < 80 ? u >= 72 : left ? u >= 92 : u < 84;
        return bend ? 0 : v < 108 ? 4 : 6;
    }
}
