package top.elysianherd.magicaland.emote;

import java.util.List;
import java.util.Set;

public final class EmoteDefinitions {
    public static final int MAX_ID_LENGTH = 16;
    private static final Set<String> EXPRESSIONS = Set.of(
            "auto", "neutral", "happy", "angry", "closed", "scrunched");
    public static final int TRANSITION_TICKS = 3;
    public static final List<String> ACTIONS = List.of("wave", "nod", "ballet", "shake");

    private EmoteDefinitions() {}

    public static boolean isExpression(String expression) {
        return expression != null && EXPRESSIONS.contains(expression);
    }

    public static boolean isAction(String action) {
        return action != null && (action.isEmpty() || ACTIONS.contains(action));
    }

    public static String animation(String action) {
        if ("wave".equals(action)) return "wave_hand";
        if ("ballet".equals(action)) return "Ballet";
        return isAction(action) && !action.isEmpty() ? action : null;
    }

    public static int durationTicks(String action) {
        if ("wave".equals(action)) return TRANSITION_TICKS + 35;
        if ("ballet".equals(action)) return TRANSITION_TICKS + 160;
        if ("nod".equals(action)) return TRANSITION_TICKS + 24;
        if ("shake".equals(action)) return TRANSITION_TICKS + 28;
        return 0;
    }

    public static boolean looping(String action) { return "ballet".equals(action); }

    public static int snapshotElapsed(String action, long elapsedTicks) {
        if (!looping(action)) return 0;
        long elapsed = Math.max(0, elapsedTicks);
        return (int) (elapsed < TRANSITION_TICKS ? elapsed
                : TRANSITION_TICKS + (elapsed - TRANSITION_TICKS) % 160);
    }
}
