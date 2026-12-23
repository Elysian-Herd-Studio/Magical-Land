package top.elysianherd.magicaland.client.config.style;

import java.util.Arrays;

public final class PonyStyleDefinition {
    public final PonyStylePart part;
    public final String id;
    private final int[] slots;
    private final int[] controls;

    PonyStyleDefinition(PonyStylePart part, String id, int[] channels) {
        this.part = part;
        this.id = id;
        slots = channels == null ? new int[]{0, 1, 2, 3, 4, 5}
                : Arrays.stream(channels).map(channel -> channel - 1).toArray();
        controls = Arrays.stream(slots).distinct().toArray();
        if (slots.length != 6 || (controls.length != 3 && controls.length != 6))
            throw new IllegalArgumentException("Expected six channels and three or six color controls for " + boneNamePrefix());
        for (int slot : slots) {
            if (slot < 0 || slot >= slots.length || slots[slot] != slot)
                throw new IllegalArgumentException("Invalid dye slot for " + boneNamePrefix());
        }
    }

    public int controlCount() { return controls.length; }
    public int controlRegion(int index) { return controls[index]; }
    public int colorSlot(int region) { return slots[region]; }

    public String boneNamePrefix() {
        return "Style" + id + part.boneSuffix;
    }
}
