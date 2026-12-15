package top.elysianherd.magicaland.client.config;

import java.util.Arrays;

public final class CoatPatterns {
    public static final int LEG_SLOTS = 8;
    public static final int SHORT_HEIGHT = 14;
    public static final int FRONT_HEIGHT = 26;
    public static final int HIND_HEIGHT = 20;
    public static final int RINGS = 7;

    private CoatPatterns() {}

    public static String validPattern(String value, boolean leg) {
        if ("spots".equals(value) || "stripes".equals(value) || (leg && "rings".equals(value))) return value;
        return "plain";
    }

    public static int regions(String pattern) {
        return switch (pattern) {
            case "spots", "stripes" -> 2;
            case "rings" -> RINGS;
            default -> 0;
        };
    }

    public static String reference(String pattern, int zone) {
        return RegionColors.reference("rings".equals(pattern) || zone == 0 ? zone : 4);
    }

    public static void select(ModelConfig c, int leg, String pattern) {
        boolean body = leg < 0;
        if (body) c.coatPattern = pattern;
        else {
            c.limbPatternLengths[leg] = isLong(c, leg) ? "long" : "short";
            c.limbPatterns[leg] = pattern;
        }
        String[] colors = body ? c.coatPatternColors : c.limbPatternColors;
        int start = body ? 0 : leg * LEG_SLOTS + 1;
        Arrays.fill(colors, start, start + (body ? 2 : LEG_SLOTS - 1), null);
        for (int i = 0; i < regions(pattern); i++) colors[start + i] = reference(pattern, i);
        if (!body) syncLegs(c);
    }

    public static boolean isLong(ModelConfig c, int leg) {
        String length = c.limbPatternLengths[leg];
        if ("long".equals(length) || "short".equals(length)) return "long".equals(length);
        // 旧存档的斑点和环纹只覆盖小腿，新选图案默认用长版。
        return !"spots".equals(c.limbPatterns[leg]) && !"rings".equals(c.limbPatterns[leg]);
    }

    public static void setLength(ModelConfig c, int leg, boolean extended) {
        c.limbPatternLengths[leg] = extended ? "long" : "short";
        syncLegs(c);
    }

    public static int patternHeight(ModelConfig c, int leg) {
        if (!isLong(c, leg)) return SHORT_HEIGHT;
        return leg < 2 ? FRONT_HEIGHT : HIND_HEIGHT;
    }

    public static String upper(ModelConfig c, int leg) {
        return switch (leg) {
            case 0 -> c.leftFrontLimbColor;
            case 1 -> c.rightFrontLimbColor;
            case 2 -> c.leftHindLimbColor;
            case 3 -> c.rightHindLimbColor;
            default -> throw new IllegalArgumentException();
        };
    }

    public static boolean followsBody(ModelConfig c, int leg) {
        return switch (leg) {
            case 0 -> c.leftFrontLimbColorLocked;
            case 1 -> c.rightFrontLimbColorLocked;
            case 2 -> c.leftHindLimbColorLocked;
            case 3 -> c.rightHindLimbColorLocked;
            default -> throw new IllegalArgumentException();
        };
    }

    public static void setUpper(ModelConfig c, int leg, String color, boolean linked) {
        switch (leg) {
            case 0 -> { c.leftFrontLimbColor = color; c.leftFrontLimbColorLocked = linked; }
            case 1 -> { c.rightFrontLimbColor = color; c.rightFrontLimbColorLocked = linked; }
            case 2 -> { c.leftHindLimbColor = color; c.leftHindLimbColorLocked = linked; }
            case 3 -> { c.rightHindLimbColor = color; c.rightHindLimbColorLocked = linked; }
            default -> throw new IllegalArgumentException();
        }
    }

    public static String lower(ModelConfig c, int leg) {
        String color = c.limbPatternColors[leg * LEG_SLOTS];
        return color == null ? upper(c, leg) : color;
    }

    private static boolean matches(ModelConfig c, int a, int b) {
        String x = upper(c, a), y = upper(c, b);
        return x.regionMatches(x.length() - 6, y, y.length() - 6, 6) && followsBody(c, a) == followsBody(c, b)
                && c.limbPatterns[a].equals(c.limbPatterns[b]) && isLong(c, a) == isLong(c, b)
                && Arrays.equals(c.limbPatternColors,
                a * LEG_SLOTS, (a + 1) * LEG_SLOTS, c.limbPatternColors, b * LEG_SLOTS, (b + 1) * LEG_SLOTS);
    }

    private static void copy(ModelConfig c, int src, int dst) {
        setUpper(c, dst, upper(c, src), followsBody(c, src));
        c.limbPatterns[dst] = c.limbPatterns[src];
        c.limbPatternLengths[dst] = c.limbPatternLengths[src];
        System.arraycopy(c.limbPatternColors, src * LEG_SLOTS, c.limbPatternColors, dst * LEG_SLOTS, LEG_SLOTS);
    }

    static void restoreLegLinks(ModelConfig c) {
        // 旧存档的独立颜色决定首次打开时哪些同步开关应关闭。
        if (c.limbLinkVersion == 0) {
            c.frontSidesLinked &= matches(c, 0, 1);
            c.hindSidesLinked &= matches(c, 2, 3);
            c.hindLegsLinked &= c.frontSidesLinked == c.hindSidesLinked && matches(c, 0, 2) && matches(c, 1, 3);
        }
        syncLegs(c);
    }

    public static void syncLegs(ModelConfig c) {
        c.limbLinkVersion = 1;
        if (c.frontSidesLinked) copy(c, 0, 1);
        if (c.hindLegsLinked) {
            c.hindSidesLinked = c.frontSidesLinked;
            copy(c, 0, 2);
            copy(c, 1, 3);
        } else if (c.hindSidesLinked) copy(c, 2, 3);
    }

    // 以侧面的原始纹素为单位。-1 留给主色，预览和模型共用分区。
    public static int bodyZone(String pattern, int x, int y) {
        if ("spots".equals(pattern)) {
            if (dot(x - 5, y - 4, 5) || dot(x - 16, y - 8, 8) || dot(x - 24, y - 3, 3)) return 0;
            if (dot(x - 8, y - 10, 2) || dot(x - 13, y - 3, 1) || dot(x - 21, y - 5, 1)
                    || dot(x - 23, y - 10, 3)) return 1;
        } else if ("stripes".equals(pattern)) {
            int line = (x + 2 - y / 3) % 9;
            if (y < 11 && line >= 2 && line <= 4 - y / 5) return 0;
            if (y < 7 && line >= 6 && line <= 7 - y / 4) return 1;
        }
        return -1;
    }

    public static int ringZone(int height, int fromGround) {
        return (height - 1 - fromGround) * RINGS / height;
    }

    public static int legZone(String pattern, int x, int width, int fromGround, int height) {
        if (fromGround < 0 || fromGround >= height) return -1;
        if ("rings".equals(pattern)) return ringZone(height, fromGround);
        if ("stripes".equals(pattern)) {
            // 沿离地高度重复，同一高度的重叠骨骼共用条纹。
            int y = SHORT_HEIGHT - 1 - fromGround;
            int bend = Math.min(x, width - 1 - x) >= width / 4 ? 1 : 0;
            if (height == SHORT_HEIGHT && y < bend) return -1;
            return switch (Math.floorMod(y - bend, 7)) {
                case 2, 3 -> 0;
                case 5, 6 -> 1;
                default -> -1;
            };
        }
        if ("spots".equals(pattern)) {
            if (dot(x - 2, fromGround - 10, 2) || dot(x - 5, fromGround - 3, 4)
                    || dot(x - 5, fromGround - 16, 4) || dot(x - 2, fromGround - 23, 4)) return 0;
            if (dot(x - 5, fromGround - 8, 1) || dot(x - 1, fromGround - 5, 1) || dot(x - 1, fromGround - 1, 1)
                    || dot(x - 1, fromGround - 18, 1) || dot(x - 6, fromGround - 21, 2)) return 1;
        }
        return -1;
    }

    private static boolean dot(int dx, int dy, int radiusSquared) {
        return dx * dx + dy * dy <= radiusSquared;
    }
}
