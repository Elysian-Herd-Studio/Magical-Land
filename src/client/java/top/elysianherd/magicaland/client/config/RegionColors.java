package top.elysianherd.magicaland.client.config;

public final class RegionColors {
    private static final String[] COLORS = {
            "#E4646C", "#FFB23E", "#FFED73", "#71CB74", "#48CBD8", "#657EEB", "#BA72D8"
    };

    private RegionColors() {}

    public static String reference(int region) {
        return COLORS[region];
    }
}
