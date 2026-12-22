package top.elysianherd.magicaland.client.emote;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import top.elysianherd.magicaland.emote.EmoteDefinitions;

final class EmotePalette {
    static final List<String> FACES = List.of("neutral", "happy", "angry", "closed", "scrunched");
    static final List<String> DEFAULT = List.of("wave", "nod", "ballet", "curious", "surprise", "happy", "shake", "closed");
    static final int COLUMNS = 4;

    private final ArrayDeque<List<String>> history = new ArrayDeque<>();
    private List<String> slots;

    EmotePalette(List<String> saved) {
        var valid = new ArrayList<>(DEFAULT);
        if (saved != null) for (int i = 0; i < Math.min(saved.size(), DEFAULT.size()); i++) {
            var id = saved.get(i);
            if (selectable(id)) valid.set(i, id);
        }
        slots = List.copyOf(valid);
    }

    private static boolean selectable(String id) {
        return id != null && (EmoteDefinitions.ACTIONS.contains(id) || FACES.contains(id));
    }

    static List<String> recent(List<String> saved, String played) {
        var recent = new ArrayList<String>();
        if (played != null && EmoteDefinitions.ACTIONS.contains(played)) recent.add(played);
        if (saved != null) for (String id : saved) {
            if (id != null && EmoteDefinitions.ACTIONS.contains(id) && !recent.contains(id)) recent.add(id);
            if (recent.size() == COLUMNS) break;
        }
        return List.copyOf(recent);
    }

    List<String> slots() { return slots; }

    void place(int source, String id, int target) {
        if (target < 0 || target >= slots.size() || source == target || source >= slots.size()) return;
        if (source < 0 && !selectable(id)) return;
        var changed = new ArrayList<>(slots);
        if (source >= 0) Collections.swap(changed, source, target);
        else changed.set(target, id);
        if (changed.equals(slots)) return;
        if (history.size() == 32) history.removeLast();
        history.push(slots);
        slots = List.copyOf(changed);
    }

    boolean canUndo() { return !history.isEmpty(); }

    void undo() {
        if (canUndo()) slots = history.pop();
    }
}
