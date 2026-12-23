package top.elysianherd.magicaland.animation;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/** 身体、表情和联机共用的片段名与时长，单位为游戏刻。 */
public enum AirAction {
    JUMP("jump1", 12, "jump1"),
    LEAP("run_jump", 12, "jump1"),
    CHAIN("run_jump_chain", 12, "jump1"),
    LOW("drop_light", 7, "fall_transfer"),
    MEDIUM("drop_medium", 12, "fall_transfer"),
    HIGH("drop_heavy", 20, "fall_transfer"),
    JUMP_LAND("jump_land", 15, "land"),
    RUN_LAND("run_land", 5, "land"),
    LIGHT("land", 18, "land"),
    FIRM("medium_land", 19, "larger_land"),
    HEAVY("larger_land", 26, "larger_land");

    public final String clip, legacy;
    public final int ticks;
    private static final Map<String, AirAction> CLIPS = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(a -> a.clip, a -> a));

    AirAction(String clip, int ticks, String legacy) {
        this.clip = clip;
        this.ticks = ticks;
        this.legacy = legacy;
    }

    public boolean grounded() { return "land".equals(legacy) || "larger_land".equals(legacy); }
    public boolean drop() { return "fall_transfer".equals(legacy); }
    public static AirAction of(String clip) { return clip == null ? null : CLIPS.get(clip); }
}
