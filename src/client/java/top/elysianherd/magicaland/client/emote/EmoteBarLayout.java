package top.elysianherd.magicaland.client.emote;

import java.util.ArrayList;
import java.util.List;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.emote.EmoteDefinitions;

record EmoteBarLayout(Rect panel, List<Cell> cells, List<Heading> headings) {
    enum Kind { TAB, CLOSE, ITEM, STOP, EDIT, UNDO, CANCEL, SLOT, CENTER }
    record Cell(Kind kind, int index, String id, Rect rect) {
        boolean icon() { return kind == Kind.ITEM || kind == Kind.SLOT; }
    }
    record Heading(String label, int y) {}

    static EmoteBarLayout create(int width, int height, int tab, boolean editing, List<String> recent) {
        int w = Math.max(158, Math.min(196, width / 3));
        int step = (w - 20) / EmotePalette.COLUMNS;
        int h = 96 + step * 3;
        int x = width - w - 8, y = (height - h) / 2;
        var cells = new ArrayList<Cell>();
        var headings = new ArrayList<Heading>();
        String[] tabs = {"actions", "faces"};
        int tabWidth = (w - 22) / tabs.length;
        for (int i = 0; i < tabs.length; i++) {
            int inset = i == tab ? 0 : 3;
            cells.add(new Cell(Kind.TAB, i, tabs[i], new Rect(x + i * tabWidth, y + inset, tabWidth - 1, 24 - inset)));
        }
        cells.add(new Cell(Kind.CLOSE, 0, "close", new Rect(x + w - 20, y + 3, 20, 20)));
        int top = y + 29;
        if (tab == 0 && !recent.isEmpty()) {
            headings.add(new Heading("recent", top));
            grid(cells, recent, x + 10, top + 12, step);
            top += step + 6 + 12;
        }
        List<String> entries = tab == 0 ? EmoteDefinitions.ACTIONS : EmotePalette.FACES;
        headings.add(new Heading(tab == 0 ? "all" : "faces", top));
        grid(cells, entries, x + 10, top + 12, step);
        int left = w / 3;
        int bottom = top + 12 + step * ((entries.size() + EmotePalette.COLUMNS - 1) / EmotePalette.COLUMNS) + 6;
        cells.add(new Cell(editing ? Kind.UNDO : Kind.STOP, 0, editing ? "undo" : "stop",
                new Rect(x + 7, bottom, left, 20)));
        cells.add(new Cell(editing ? Kind.CANCEL : Kind.EDIT, 0, editing ? "cancel" : "edit",
                new Rect(x + 10 + left, bottom, w - 17 - left, 20)));
        return new EmoteBarLayout(new Rect(x, y, w, bottom + 28 - y), List.copyOf(cells), List.copyOf(headings));
    }

    private static void grid(List<Cell> cells, List<String> ids, int x, int y, int step) {
        for (int i = 0; i < ids.size(); i++) {
            var rect = new Rect(x + i % EmotePalette.COLUMNS * step, y + i / EmotePalette.COLUMNS * step, step - 1, step - 1);
            cells.add(new Cell(Kind.ITEM, cells.size(), ids.get(i), rect));
        }
    }
}
