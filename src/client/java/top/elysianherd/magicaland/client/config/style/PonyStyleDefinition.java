package top.elysianherd.magicaland.client.config.style;

public final class PonyStyleDefinition {
    public final PonyStylePart part;
    public final String id;
    public final String maneSheet;

    PonyStyleDefinition(PonyStylePart part, String id, String maneSheet) {
        this.part = part;
        this.id = id;
        this.maneSheet = maneSheet;
    }

    public String boneNamePrefix() {
        return "Style" + id + part.boneSuffix;
    }
}
