package top.elysianherd.magicaland.client.config;

import java.util.Arrays;
import java.util.Locale;
import top.elysianherd.magicaland.bodypaint.BodyPaintData;
import top.elysianherd.magicaland.cutiemark.CutieMarkData;

import top.elysianherd.magicaland.client.config.style.PonyStylePart;
import top.elysianherd.magicaland.client.config.style.PonyStyleRegistry;

public class ModelConfig implements Cloneable {
    public static final String DEFAULT_SATCHEL_COLOR = "#8B4E00";

    public String name = "default";

    public String frontManeStyle = PonyStyleRegistry.DEFAULT_ID;
    public String backManeStyle = PonyStyleRegistry.DEFAULT_ID;
    public String tailStyle = PonyStyleRegistry.DEFAULT_ID;
    public boolean frontManeMirrored = false;
    public boolean backManeMirrored = false;
    public boolean tailMirrored = false;
    public String eyeStyle = PonyStyleRegistry.DEFAULT_ID;
    public String irisColor = "#516BD1";
    public String irisLightColor = "#7BA1D2";
    public boolean irisLightColorLocked = true;
    public String eyelashColor = "#000000";
    public String scleraColor = "#FFFFFF";
    public String pupilColor = "#000000";

    public String hornColor = "#FFFFFFFF";
    public String wingColor = "#FFFFFFFF";
    public String[] wingSegments = new String[7];
    public String bodyColor = "#FFFFFFFF";
    public String bodyShadingMode = "soft";
    public String bodyShadowColor = "#E3E3E3";
    public String bodyHighlightColor = "#FFFFFF";
    public boolean bodyShadowColorLocked = true;
    public boolean bodyHighlightColorLocked = true;
    public String neckColor = "#FFFFFFFF";
    public String headColor = "#FFFFFFFF";
    public String leftEarColor = "#FFFFFFFF";
    public String rightEarColor = "#FFFFFFFF";
    public String limbColor = "#FFFFFFFF";
    public String leftFrontLimbColor = "#FFFFFFFF";
    public String rightFrontLimbColor = "#FFFFFFFF";
    public String leftHindLimbColor = "#FFFFFFFF";
    public String rightHindLimbColor = "#FFFFFFFF";
    public String coatPattern = "plain";
    public String[] coatPatternColors = new String[2];
    public String[] limbPatterns = {"plain", "plain", "plain", "plain"};
    public String[] limbPatternLengths = new String[4];
    // 左前、右前、左后、右后各 8 槽，首槽为小腿，其余为图案分区。
    public String[] limbPatternColors = new String[4 * CoatPatterns.LEG_SLOTS];
    public boolean hindLegsLinked = true;
    public boolean frontSidesLinked = true;
    public boolean hindSidesLinked = true;
    public int limbLinkVersion;
    public String noseColor = "#FFFFFFFF";
    public String frontManeColor = "#FFFFFFFF";
    public String backManeColor = "#FFFFFFFF";
    public String tailColor = "#FFFFFFFF";
    public String maneShadingMode = "soft";
    public int maneColorLinkVersion = 0;
    public boolean backManeColorLocked = true;
    public boolean tailColorLocked = true;
    public String frontManeShadowColor = "#E3E3E3";
    public String frontManeHighlightColor = "#FFFFFF";
    public String backManeShadowColor = "#E3E3E3";
    public String backManeHighlightColor = "#FFFFFF";
    public String tailShadowColor = "#E3E3E3";
    public String tailHighlightColor = "#FFFFFF";
    public boolean frontManeShadowColorLocked = true;
    public boolean frontManeHighlightColorLocked = true;
    public boolean backManeShadowColorLocked = true;
    public boolean backManeHighlightColorLocked = true;
    public boolean tailShadowColorLocked = true;
    public boolean tailHighlightColorLocked = true;

    public boolean maneDyeEnabled = false;
    public boolean maneDyeHidden = false;
    public String maneDyePreset = "stripe01";
    public String maneDyeColor = "#E45AA5";
    public String maneDyeAccentColor = "#71318F";
    public String[] frontManeDyeColors;
    public String[] backManeDyeColors;
    public String[] tailDyeColors;

    public String magicGlowColor = "#AA00FF";
    public String satchelColor = DEFAULT_SATCHEL_COLOR;
    public boolean satchelColorLocked = true;

    public String bodyPaint = "";
    public String cutieMarkLeft = "";
    public String cutieMarkRight = "";
    public boolean cutieMarkLinked = true;

    public boolean showHorn = true;
    public boolean showWings = false;

    public boolean hornColorLocked = true;
    public boolean wingColorLocked = true;
    public boolean bodyColorLocked = true;
    public boolean noseColorLocked = true;
    public boolean neckColorLocked = true;
    public boolean headColorLocked = true;
    public boolean leftEarColorLocked = true;
    public boolean rightEarColorLocked = true;
    public boolean leftFrontLimbColorLocked = true;
    public boolean rightFrontLimbColorLocked = true;
    public boolean leftHindLimbColorLocked = true;
    public boolean rightHindLimbColorLocked = true;

    /** A detached rendering copy; editing and persistence keep their existing transaction path. */
    public ModelConfig copyForDisplay() {
        try {
            ModelConfig copy = (ModelConfig) super.clone();
            copy.frontManeDyeColors = frontManeDyeColors == null ? null : frontManeDyeColors.clone();
            copy.backManeDyeColors = backManeDyeColors == null ? null : backManeDyeColors.clone();
            copy.tailDyeColors = tailDyeColors == null ? null : tailDyeColors.clone();
            copy.wingSegments = wingSegments == null ? null : wingSegments.clone();
            copy.coatPatternColors = coatPatternColors == null ? null : coatPatternColors.clone();
            copy.limbPatterns = limbPatterns == null ? null : limbPatterns.clone();
            copy.limbPatternLengths = limbPatternLengths == null ? null : limbPatternLengths.clone();
            copy.limbPatternColors = limbPatternColors == null ? null : limbPatternColors.clone();
            return copy;
        } catch (CloneNotSupportedException impossible) {
            throw new AssertionError(impossible);
        }
    }

    public static ModelConfig sanitize(ModelConfig config) {
        if (config == null) {
            return null;
        }

        config.name = sanitizeText(config.name, "remote", 32);
        config.frontManeStyle = sanitizeStyle(config.frontManeStyle, PonyStylePart.FRONT_MANE);
        config.backManeStyle = sanitizeStyle(config.backManeStyle, PonyStylePart.BACK_MANE);
        config.tailStyle = sanitizeStyle(config.tailStyle, PonyStylePart.TAIL);
        config.eyeStyle = sanitizeStyle(config.eyeStyle, PonyStylePart.EYE);
        config.irisColor = sanitizeColor(config.irisColor, "#516BD1");
        config.irisLightColor = sanitizeColor(config.irisLightColor, "#7BA1D2");
        config.eyelashColor = sanitizeColor(config.eyelashColor, "#000000");
        config.scleraColor = sanitizeColor(config.scleraColor, "#FFFFFF");
        config.pupilColor = sanitizeColor(config.pupilColor, "#000000");

        config.hornColor = sanitizeColor(config.hornColor, "#FFFFFFFF");
        config.wingColor = sanitizeColor(config.wingColor, "#FFFFFFFF");
        config.bodyColor = sanitizeColor(config.bodyColor, "#FFFFFFFF");
        if ("custom".equals(config.bodyShadingMode)) {
            config.bodyShadowColorLocked = false;
            config.bodyHighlightColorLocked = false;
        }
        if (!"legacy".equals(config.bodyShadingMode)) {
            config.bodyShadingMode = "soft";
        }
        config.bodyShadowColor = sanitizeColor(config.bodyShadowColor, "#E3E3E3");
        config.bodyHighlightColor = sanitizeColor(config.bodyHighlightColor, "#FFFFFF");
        config.neckColor = sanitizeColor(config.neckColor, "#FFFFFFFF");
        config.headColor = sanitizeColor(config.headColor, "#FFFFFFFF");
        config.leftEarColor = sanitizeColor(config.leftEarColor, "#FFFFFFFF");
        config.rightEarColor = sanitizeColor(config.rightEarColor, "#FFFFFFFF");
        config.limbColor = sanitizeColor(config.limbColor, "#FFFFFFFF");
        config.leftFrontLimbColor = sanitizeColor(config.leftFrontLimbColor, "#FFFFFFFF");
        config.rightFrontLimbColor = sanitizeColor(config.rightFrontLimbColor, "#FFFFFFFF");
        config.leftHindLimbColor = sanitizeColor(config.leftHindLimbColor, "#FFFFFFFF");
        config.rightHindLimbColor = sanitizeColor(config.rightHindLimbColor, "#FFFFFFFF");
        config.wingSegments = sanitizeColors(config.wingSegments, 7);
        config.coatPattern = CoatPatterns.validPattern(config.coatPattern, false);
        config.coatPatternColors = sanitizeColors(config.coatPatternColors, 2);
        config.limbPatternColors = sanitizeColors(config.limbPatternColors, 4 * CoatPatterns.LEG_SLOTS);
        if (config.limbPatterns == null) config.limbPatterns = new String[4];
        if (config.limbPatterns.length != 4) config.limbPatterns = Arrays.copyOf(config.limbPatterns, 4);
        if (config.limbPatternLengths == null) config.limbPatternLengths = new String[4];
        if (config.limbPatternLengths.length != 4) config.limbPatternLengths = Arrays.copyOf(config.limbPatternLengths, 4);
        for (int leg = 0; leg < 4; leg++) {
            config.limbPatterns[leg] = CoatPatterns.validPattern(config.limbPatterns[leg], true);
            config.limbPatternLengths[leg] = CoatPatterns.isLong(config, leg) ? "long" : "short";
        }
        CoatPatterns.restoreLegLinks(config);
        config.noseColor = sanitizeColor(config.noseColor, "#FFFFFFFF");
        config.frontManeColor = sanitizeColor(config.frontManeColor, "#FFFFFFFF");
        config.backManeColor = sanitizeColor(config.backManeColor, "#FFFFFFFF");
        config.tailColor = sanitizeColor(config.tailColor, "#FFFFFFFF");
        if (!"legacy".equals(config.maneShadingMode)) config.maneShadingMode = "soft";
        if (config.maneColorLinkVersion <= 0) {
            // 旧配置已有异色时保留独立颜色，只迁移一次。
            config.backManeColorLocked = sameRgb(config.frontManeColor, config.backManeColor);
            config.tailColorLocked = sameRgb(config.frontManeColor, config.tailColor);
        }
        config.maneColorLinkVersion = 1;
        if (config.backManeColorLocked) config.backManeColor = config.frontManeColor;
        if (config.tailColorLocked) config.tailColor = config.frontManeColor;
        config.frontManeShadowColor = sanitizeColor(config.frontManeShadowColor, "#E3E3E3");
        config.frontManeHighlightColor = sanitizeColor(config.frontManeHighlightColor, "#FFFFFF");
        config.backManeShadowColor = sanitizeColor(config.backManeShadowColor, "#E3E3E3");
        config.backManeHighlightColor = sanitizeColor(config.backManeHighlightColor, "#FFFFFF");
        config.tailShadowColor = sanitizeColor(config.tailShadowColor, "#E3E3E3");
        config.tailHighlightColor = sanitizeColor(config.tailHighlightColor, "#FFFFFF");
        if (config.maneDyeEnabled) config.maneDyeHidden = false;
        if (!"stripe01".equals(config.maneDyePreset)) config.maneDyePreset = "stripe01";
        config.maneDyeColor = sanitizeColor(config.maneDyeColor, "#E45AA5");
        config.maneDyeAccentColor = sanitizeColor(config.maneDyeAccentColor, "#71318F");
        config.frontManeDyeColors = sanitizeDyeColors(config.frontManeDyeColors, config.maneDyeColor, config.maneDyeColor);
        config.backManeDyeColors = sanitizeDyeColors(config.backManeDyeColors, config.maneDyeColor, config.maneDyeAccentColor);
        config.tailDyeColors = sanitizeDyeColors(config.tailDyeColors, config.maneDyeColor, config.maneDyeColor);
        config.magicGlowColor = sanitizeColor(config.magicGlowColor, "#AA00FF");
        config.satchelColor = config.satchelColorLocked ? DEFAULT_SATCHEL_COLOR
                : sanitizeColor(config.satchelColor, DEFAULT_SATCHEL_COLOR);
        config.bodyPaint = BodyPaintData.sanitize(config.bodyPaint);
        config.cutieMarkLeft = CutieMarkData.sanitize(config.cutieMarkLeft);
        config.cutieMarkRight = config.cutieMarkLinked ? "" : CutieMarkData.sanitize(config.cutieMarkRight);
        return config;
    }

    public String cutieMarkData(boolean left) {
        String data = cutieMarkLinked || left ? cutieMarkLeft : cutieMarkRight;
        return data == null ? "" : data;
    }

    public int[] cutieMarkPixels(boolean left) { return CutieMarkData.decode(cutieMarkData(left)); }

    public void setCutieMarkPixels(boolean left, int[] pixels) {
        String data = CutieMarkData.encode(pixels);
        if (cutieMarkLinked || left) cutieMarkLeft = data;
        else cutieMarkRight = data;
        if (cutieMarkLinked) cutieMarkRight = "";
    }

    public void setCutieMarkLinked(boolean linked, boolean sourceLeft) {
        if (linked == cutieMarkLinked) return;
        String source = cutieMarkData(sourceLeft);
        if (linked) { cutieMarkLeft = source; cutieMarkRight = ""; }
        else { cutieMarkLeft = source; cutieMarkRight = source; }
        cutieMarkLinked = linked;
    }

    private static String sanitizeText(String value, String fallback, int maxLength) {
        if (value == null || value.isEmpty() || value.length() > maxLength) {
            return fallback;
        }
        return value;
    }

    /**
     * Validates a style field, transparently upgrading old character-abbreviation
     * save values (e.g. "RD") to the new numeric id along the way. Old and new
     * values never overlap ("RD" vs "02"), so this is safe to run unconditionally
     * on every load/sync, with no separate one-time migration step or version flag.
     */
    private static String sanitizeStyle(String value, PonyStylePart part) {
        String legacyMapped = PonyStyleRegistry.legacyCodeToId(part, value);
        String id = legacyMapped != null ? legacyMapped : value;
        return PonyStyleRegistry.isValidStyleId(part, id) ? id : PonyStyleRegistry.DEFAULT_ID;
    }

    private static String sanitizeColor(String value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String hex = value.startsWith("#") ? value.substring(1) : value;
        if ((hex.length() != 6 && hex.length() != 8) || !isHex(hex)) {
            return fallback;
        }
        return "#" + hex.toUpperCase(Locale.ROOT);
    }

    private static boolean isHex(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.digit(value.charAt(i), 16) < 0) {
                return false;
            }
        }
        return true;
    }

    private static String[] sanitizeDyeColors(String[] value, String oldDye, String oldAccent) {
        // null 色槽跟随部件主色；缺少数组的旧配置保留原挑染色。
        if (value == null) return new String[] {null, null, null, oldDye, oldAccent, null};
        return sanitizeColors(value, 6);
    }

    private static String[] sanitizeColors(String[] value, int count) {
        if (value == null) return new String[count];
        if (value.length != count) value = Arrays.copyOf(value, count);
        for (int i = 0; i < value.length; i++)
            if (value[i] != null) value[i] = sanitizeColor(value[i], null);
        return value;
    }

    private static boolean sameRgb(String a, String b) {
        return a.substring(a.length() - 6).equals(b.substring(b.length() - 6));
    }
}
