package top.elysianherd.magicaland.emote;

import java.util.List;
import java.util.Set;

public final class EmoteDefinitions {
    public static final int MAX_ID_LENGTH = 16;
    private static final Set<String> EXPRESSIONS = Set.of(
            "auto", "neutral", "happy", "angry", "closed", "scrunched");
    public static final int EXPRESSION_TICKS = 100;
    public static final int TRANSITION_TICKS = 3;
    public static final int SIX_SEVEN_INTRO = 54, SIX_SEVEN_LOOP = 32;
    public static final List<String> ACTIONS = List.of("wave", "nod", "ballet", "shake", "curious", "surprise", "six_seven");

    private EmoteDefinitions() {}

    public static boolean isExpression(String expression) {
        return expression != null && EXPRESSIONS.contains(expression);
    }

    public static boolean isAction(String action) {
        return action != null && (action.isEmpty() || ACTIONS.contains(action) || recovering(action));
    }

    public static String animation(String action) {
        if ("wave".equals(action)) return "wave_hand";
        if ("ballet".equals(action)) return "Ballet";
        if ("curious_out".equals(action)) return "curious_exit";
        if ("surprise_out".equals(action)) return "surprise_exit";
        if ("surprise_quick".equals(action)) return "surprise_short";
        if ("six_seven_out".equals(action)) return "six_seven_exit";
        return isAction(action) && !action.isEmpty() ? action : null;
    }

    public static int durationTicks(String action) {
        if ("wave".equals(action)) return TRANSITION_TICKS + 40;
        if ("ballet".equals(action)) return TRANSITION_TICKS + 160;
        if ("nod".equals(action)) return TRANSITION_TICKS + 24;
        if ("shake".equals(action)) return TRANSITION_TICKS + 28;
        if ("curious_out".equals(action)) return 18;
        if ("surprise_out".equals(action)) return 62;
        if ("surprise_quick".equals(action)) return 20;
        if ("six_seven_out".equals(action)) return 22;
        return 0;
    }

    public static boolean sustained(String action) {
        return "curious".equals(action) || "surprise".equals(action) || "six_seven".equals(action);
    }

    public static boolean recovering(String action) {
        return "curious_out".equals(action) || "surprise_out".equals(action) || "surprise_quick".equals(action)
                || "six_seven_out".equals(action);
    }

    public static boolean reaction(String action) { return sustained(action) || recovering(action); }

    public static boolean looping(String action) { return "ballet".equals(action) || sustained(action); }

    public static int snapshotElapsed(String action, long elapsedTicks) {
        if (!looping(action)) return 0;
        long elapsed = Math.max(0, elapsedTicks);
        int intro = switch (action) {
            case "curious" -> 16;
            case "surprise" -> 62;
            case "six_seven" -> SIX_SEVEN_INTRO;
            default -> TRANSITION_TICKS;
        };
        int loop = switch (action) {
            case "curious" -> 40;
            case "surprise" -> 60;
            case "six_seven" -> SIX_SEVEN_LOOP;
            default -> 160;
        };
        return (int) (elapsed < intro ? elapsed : intro + (elapsed - intro) % loop);
    }
}
