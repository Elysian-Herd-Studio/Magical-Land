package top.elysianherd.magicaland.client.config.style;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PonyStyleRegistry {
    public static final String DEFAULT_ID = "01";
    private static final Gson GSON = new Gson();
    private static final Map<PonyStylePart, Map<String, PonyStyleDefinition>> STYLES = new EnumMap<>(PonyStylePart.class);
    private static final Map<PonyStylePart, Map<String, String>> LEGACY_IDS = new EnumMap<>(PonyStylePart.class);
    private static final List<String> SETS;

    private record Index(int version, List<String> styles) {}
    private record SetDefinition(String legacy, Map<String, PartDefinition> parts) {}
    private record PartDefinition(int[] slots, int[] order, boolean reverseOnMirror) {}

    static {
        for (PonyStylePart part : PonyStylePart.values()) {
            STYLES.put(part, new LinkedHashMap<>());
            LEGACY_IDS.put(part, new HashMap<>());
        }
        // 存档在客户端资源重载前读取，编号和旧别名始终取自内置清单。
        Index index = read("styles/index.json", Index.class);
        if (index.version != 1) throw new IllegalArgumentException("Unsupported style index");
        SETS = List.copyOf(index.styles);
        for (String id : SETS) {
            if (!id.matches("[0-9]{2}") || id.equals("00")) throw new IllegalArgumentException("Invalid style ID " + id);
            SetDefinition set = read(path(id, "style.json"), SetDefinition.class);
            if (set.parts.isEmpty()) throw new IllegalArgumentException("Empty style " + id);
            set.parts.forEach((name, info) -> {
                PonyStylePart part = switch (name) {
                    case "front" -> PonyStylePart.FRONT_MANE;
                    case "back" -> PonyStylePart.BACK_MANE;
                    case "tail" -> PonyStylePart.TAIL;
                    default -> throw new IllegalArgumentException("Unknown style part " + name);
                };
                register(part, id, set.legacy, info);
            });
        }
        var eyes = new PartDefinition(null, null, false);
        register(PonyStylePart.EYE, "01", "TS", eyes);
        register(PonyStylePart.EYE, "02", "RR", eyes);
        register(PonyStylePart.EYE, "03", "FS", eyes);
        for (PonyStylePart part : PonyStylePart.values()) {
            if (!isValidStyleId(part, DEFAULT_ID)) throw new IllegalArgumentException("Missing default for " + part);
        }
    }

    private PonyStyleRegistry() {}

    private static <T> T read(String file, Class<T> type) {
        try (var input = PonyStyleRegistry.class.getResourceAsStream("/assets/magicaland/" + file)) {
            if (input == null) throw new IOException("Missing " + file);
            return GSON.fromJson(new InputStreamReader(input, StandardCharsets.UTF_8), type);
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Cannot read built-in " + file, e);
        }
    }

    private static void register(PonyStylePart part, String id, String legacy, PartDefinition info) {
        var style = new PonyStyleDefinition(part, id, info.slots, info.order, info.reverseOnMirror);
        if (STYLES.get(part).putIfAbsent(id, style) != null)
            throw new IllegalArgumentException("Duplicate style " + part + ":" + id);
        if (legacy != null && LEGACY_IDS.get(part).putIfAbsent(legacy, id) != null)
            throw new IllegalArgumentException("Duplicate style alias " + part + ":" + legacy);
    }

    public static List<String> sets() { return SETS; }

    public static String path(String id, String file) {
        return "styles/" + id + "/" + file;
    }

    public static List<PonyStyleDefinition> stylesFor(PonyStylePart part) {
        return List.copyOf(STYLES.get(part).values());
    }

    public static PonyStyleDefinition byId(PonyStylePart part, String id) {
        return STYLES.get(part).get(id);
    }

    public static boolean isValidStyleId(PonyStylePart part, String id) {
        return byId(part, id) != null;
    }

    public static String legacyCodeToId(PonyStylePart part, String legacyCode) {
        return LEGACY_IDS.get(part).get(legacyCode);
    }

    public static int displayOrdinal(PonyStylePart part, String id) {
        int ordinal = 0;
        for (String candidate : STYLES.get(part).keySet()) {
            ordinal++;
            if (candidate.equals(id)) return ordinal;
        }
        return -1;
    }
}
