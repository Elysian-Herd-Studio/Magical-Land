package top.elysianherd.magicaland.client.config.style;

import java.util.Arrays;

public final class PonyStyleDefinition {
    public final PonyStylePart part;
    public final String id;
    private final int[] slots;
    private final int[] controls;
    private final boolean reverseOnMirror;

    PonyStyleDefinition(PonyStylePart part, String id, int[] channels, int[] order, boolean reverseOnMirror) {
        this.part = part;
        this.id = id;
        this.reverseOnMirror = reverseOnMirror;
        slots = channels == null ? new int[]{0, 1, 2, 3, 4, 5}
                : Arrays.stream(channels).map(channel -> channel - 1).toArray();
        int[] active = Arrays.stream(slots).distinct().toArray();
        if (slots.length != 6 || (active.length != 3 && active.length != 6))
            throw new IllegalArgumentException("Expected six channels and three or six color controls for " + boneNamePrefix());
        for (int slot : slots) {
            if (slot < 0 || slot >= slots.length || slots[slot] != slot)
                throw new IllegalArgumentException("Invalid dye slot for " + boneNamePrefix());
        }
        controls = order == null ? active : Arrays.stream(order).map(slot -> slot - 1).toArray();
        if (!Arrays.equals(Arrays.stream(controls).sorted().toArray(), Arrays.stream(active).sorted().toArray()))
            throw new IllegalArgumentException("Invalid dye control order for " + boneNamePrefix());
    }

    public int controlCount() { return controls.length; }
    public int controlRegion(int index, boolean mirrored) {
        return controls[reverseOnMirror && mirrored ? controls.length - 1 - index : index];
    }
    public int colorSlot(int region) { return slots[region]; }

    public String boneNamePrefix() {
        return "Style" + id + part.boneSuffix;
    }
}
