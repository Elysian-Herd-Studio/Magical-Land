package top.elysianherd.magicaland.client.emote;

import java.util.ArrayList;
import java.util.List;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;

record EmoteWheelLayout(int cx, int cy, int radius, Rect center, List<Rect> slots) {
    static final int ENTRIES = EmotePalette.DEFAULT.size();
    private static final double SECTOR = Math.PI * 2 / ENTRIES;

    static EmoteWheelLayout of(int availableWidth, int height) {
        int radius = Math.max(24, Math.min(121, Math.min((availableWidth - 14) / 2, (height - 52) / 2)));
        int cx = availableWidth / 2, cy = height / 2 - 8;
        int half = (int) Math.round(radius * .232);
        int orbit = radius - half;
        var slots = new ArrayList<Rect>(ENTRIES);
        for (int i = 0; i < ENTRIES; i++) {
            int x = cx + (int) Math.round(orbit * Math.sin(i * SECTOR));
            int y = cy - (int) Math.round(orbit * Math.cos(i * SECTOR));
            slots.add(square(x, y, half));
        }
        Rect center = square(cx, cy, Math.max(10, (int) Math.round(half * .86)));
        return new EmoteWheelLayout(cx, cy, radius, center, List.copyOf(slots));
    }

    private static Rect square(int x, int y, int half) {
        return new Rect(x - half, y - half, half * 2, half * 2);
    }

    Rect icon(int i) { return slots.get(i); }

    int entryAt(double mouseX, double mouseY, boolean extend) {
        for (int i = 0; i < slots.size(); i++) {
            if (slots.get(i).contains(mouseX, mouseY)) return i;
        }
        // 只有按住快捷键时才把格子间隙和盘外区域纳入方向选择。
        if (!extend || !Double.isFinite(mouseX) || !Double.isFinite(mouseY)) return -1;
        double x = mouseX - cx, y = mouseY - cy;
        if (Math.hypot(x, y) < radius * .30) return -1;
        return Math.floorMod((int) Math.round(Math.atan2(x, -y) / SECTOR), ENTRIES);
    }
}
