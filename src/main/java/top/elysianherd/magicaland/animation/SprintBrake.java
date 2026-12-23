package top.elysianherd.magicaland.animation;

import java.util.Set;

public enum SprintBrake {
    SETTLE("settle", 21.5),
    BOUNCE("bounce", 48.5),
    PANT("pant", 77.5);

    public static final Set<String> CLIPS = Set.of(SETTLE.left, SETTLE.right, BOUNCE.left, BOUNCE.right, PANT.left, PANT.right);
    private final String left, right;
    public final double ticks;

    SprintBrake(String name, double ticks) {
        left = "brake_" + name + "_left";
        right = "brake_" + name + "_right";
        this.ticks = ticks;
    }

    public String clip(boolean leftFirst) { return leftFirst ? left : right; }

    public static SprintBrake fromClip(String clip) {
        if (clip == null || !clip.startsWith("brake_")) return null;
        for (var action : values())
            if (action.left.equals(clip) || action.right.equals(clip)) return action;
        return null;
    }
}
