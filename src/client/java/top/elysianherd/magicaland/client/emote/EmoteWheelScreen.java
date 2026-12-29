package top.elysianherd.magicaland.client.emote;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.emote.EmoteBarLayout.Cell;
import top.elysianherd.magicaland.client.emote.EmoteBarLayout.Kind;
import top.elysianherd.magicaland.emote.EmoteDefinitions;

public final class EmoteWheelScreen extends Screen {
    enum Mode { BAR, QUICK, EDIT }

    private static final long SLIDE_MS = 155;
    private final EmoteMenuRenderer renderer = new EmoteMenuRenderer();
    private final List<Cell> cells = new ArrayList<>();
    private final long openedAt;
    private EmotePalette palette;
    private EmoteBarLayout bar;
    private EmoteWheelLayout wheel;
    private Mode mode, returnTo;
    private int tab, slide;
    private KeyMapping openingKey, pressedKey;
    private long pressedAt, slideAt, unavailableUntil;
    private long retractUntil = -1;
    private Cell hover, focused, armed, pressed;
    private boolean selectOnRelease, dragging;
    private double pressX, pressY;
    private long hoverSince;

    public EmoteWheelScreen() { this(null, 0); }

    EmoteWheelScreen(KeyMapping opener, long since) {
        super(Component.translatable("text.magicaland.emote." + (opener == null ? "bar" : "wheel")));
        mode = opener == null ? Mode.BAR : Mode.QUICK;
        openingKey = opener;
        openedAt = since;
        selectOnRelease = opener != null;
        slideAt = Util.getMillis();
        palette = new EmotePalette(Config.getInstance().emoteWheel);
    }

    public static void register() { EmoteKeys.register(); }
    @Override public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        cells.clear();
        hover = focused = pressed = armed = null;
        dragging = false;
        List<String> recent = EmotePalette.recent(Config.getInstance().recentEmotes, null);
        bar = EmoteBarLayout.create(width, height, tab, mode == Mode.EDIT, recent);
        slide = slideOffset(Util.getMillis());
        if (mode != Mode.QUICK) cells.addAll(bar.cells());
        if (mode == Mode.BAR) {
            wheel = null;
            return;
        }
        wheel = EmoteWheelLayout.of(bar.panel().x() + slide, height);
        for (int i = 0; i < EmoteWheelLayout.ENTRIES; i++) {
            cells.add(new Cell(Kind.SLOT, i, palette.slots().get(i), wheel.icon(i)));
        }
        cells.add(new Cell(Kind.CENTER, 0, mode == Mode.EDIT ? "done" : "edit", wheel.center()));
    }

    private void edit() {
        selectOnRelease = false;
        returnTo = mode;
        if (mode == Mode.QUICK) slideAt = Util.getMillis();
        mode = Mode.EDIT;
        unavailableUntil = 0;
        init();
    }

    private void leaveEditor(boolean save) {
        Config config = Config.getInstance();
        if (save && !palette.slots().equals(config.emoteWheel)) {
            config.emoteWheel = palette.slots();
            Config.save();
        }
        palette = new EmotePalette(config.emoteWheel);
        if (returnTo == Mode.QUICK) {
            retract();
            return;
        }
        mode = returnTo;
        init();
    }

    private void cancel() {
        if (mode == Mode.EDIT) leaveEditor(false);
        else onClose();
    }

    @Override
    public void onClose() {
        if (mode == Mode.BAR) retract();
        else super.onClose();
    }

    private void retract() {
        if (retractUntil >= 0) return;
        long now = Util.getMillis();
        retractUntil = now + Math.min(SLIDE_MS, now - slideAt);
        hover = focused = pressed = armed = null;
        selectOnRelease = false;
        pressedKey = null;
        dragging = false;
        unavailableUntil = 0;
    }

    private int slideOffset(long now) {
        int distance = width - bar.panel().x();
        if (mode == Mode.QUICK) return distance;
        long visible = retractUntil >= 0 ? retractUntil - now : now - slideAt;
        double t = Math.clamp(visible / (double) SLIDE_MS, 0, 1);
        return (int) Math.round(distance * (1 - t * t * (3 - 2 * t)));
    }

    private void finishRetraction() {
        if (mode == Mode.BAR) {
            super.onClose();
            return;
        }
        retractUntil = -1;
        mode = Mode.QUICK;
        init();
    }

    private Cell at(double x, double y) {
        double panelX = x - slide;
        if (mode != Mode.QUICK && bar.panel().contains(panelX, y)) {
            for (var cell : bar.cells()) if (cell.rect().contains(panelX, y)) return cell;
        }
        if (wheel == null) return null;
        if (wheel.center().contains(x, y)) return cells.getLast();
        int slot = wheel.entryAt(x, y, selectOnRelease);
        return slot < 0 ? null : cells.get(cells.size() - EmoteWheelLayout.ENTRIES - 1 + slot);
    }

    @Override
    public void tick() {
        if (minecraft == null) return;
        if (!minecraft.isWindowActive() || !EmoteClient.canOpen()) {
            super.onClose();
            return;
        }
        if (openingKey != null && !EmoteKeys.held(openingKey)) releaseOpeningKey();
        if (retractUntil >= 0) {
            if (Util.getMillis() >= retractUntil) finishRetraction();
            return;
        }
        if (pressedKey == EmoteKeys.bar && mode == Mode.BAR && Util.getMillis() - pressedAt >= EmoteKeys.HOLD_MS) edit();
    }

    private void releaseOpeningKey() {
        openingKey = null;
        if (!selectOnRelease) return;
        selectOnRelease = false;
        if (Util.getMillis() - openedAt < EmoteKeys.HOLD_MS) return;
        Cell selection = focused == null ? hover : focused;
        if (selection != null && selection.kind() == Kind.SLOT) use(selection.id());
        else onClose();
    }

    private void use(String id) {
        if (minecraft == null) return;
        if (!minecraft.isWindowActive() || !EmoteClient.canOpen()) {
            super.onClose();
            return;
        }
        String choice = id.equals(EmoteClient.selectedExpression()) ? "auto" : id;
        if (!EmoteClient.select(choice)) {
            unavailableUntil = Util.getMillis() + 1600;
            return;
        }
        if (EmoteDefinitions.ACTIONS.contains(id)) {
            Config config = Config.getInstance();
            var recent = EmotePalette.recent(config.recentEmotes, id);
            if (!recent.equals(config.recentEmotes)) {
                config.recentEmotes = recent;
                Config.save();
            }
        }
        unavailableUntil = 0;
        if (mode == Mode.QUICK || EmoteDefinitions.ACTIONS.contains(id)) onClose();
    }

    private void place(Cell source, Cell target) {
        palette.place(source.kind() == Kind.SLOT ? source.index() : -1, source.id(), target.index());
        init();
    }

    private void activate(Cell cell) {
        if (cell == null) return;
        switch (cell.kind()) {
            case TAB -> { tab = cell.index(); init(); }
            case CLOSE, CANCEL -> cancel();
            case STOP -> use("stop");
            case EDIT -> edit();
            case UNDO -> { palette.undo(); init(); }
            case CENTER -> { if (mode == Mode.EDIT) leaveEditor(true); else edit(); }
            case ITEM, SLOT -> {
                if (mode != Mode.EDIT) use(cell.id());
                else if (armed != null && cell.kind() == Kind.SLOT) place(armed, cell);
                else armed = cell.equals(armed) ? null : cell;
            }
        }
    }

    @Override
    public void render(GuiGraphics g, int x, int y, float delta) {
        long now = Util.getMillis();
        int offset = slideOffset(now);
        if (offset != slide) {
            slide = offset;
            if (wheel != null) wheel = EmoteWheelLayout.of(bar.panel().x() + slide, height);
        }
        if (retractUntil < 0) updateHover(focused != null ? focused : at(x, y));
        var pointer = new EmoteMenuRenderer.Pointer(x, y, hover, focused, dragging ? pressed : armed, dragging, now - hoverSince);
        renderer.render(g, width, height, mode, tab, bar, slide, wheel, cells, palette, pointer, selectOnRelease, now < unavailableUntil);
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (retractUntil >= 0) return;
        focused = null;
        updateHover(at(x, y));
    }

    private void updateHover(Cell current) {
        if (current != hover) {
            hover = current;
            hoverSince = Util.getMillis();
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (retractUntil >= 0) return true;
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            cancel();
            return true;
        }
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            if (EmoteKeys.bar.matchesMouse(button)) return shortcut(EmoteKeys.bar);
            if (EmoteKeys.wheel.matchesMouse(button)) return shortcut(EmoteKeys.wheel);
            return false;
        }
        focused = null;
        Cell cell = at(x, y);
        if (cell == null) {
            if (mode == Mode.QUICK) onClose();
            else armed = null;
        } else if (mode == Mode.EDIT && cell.icon()) {
            pressed = cell;
            pressX = x;
            pressY = y;
            dragging = false;
        } else {
            selectOnRelease = false;
            activate(cell);
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT || pressed == null) return false;
        if (Math.hypot(x - pressX, y - pressY) > 3) dragging = true;
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (openingKey != null && openingKey.matchesMouse(button)) {
            if (selectOnRelease) mouseMoved(x, y);
            releaseOpeningKey();
            return true;
        }
        if (pressedKey != null && pressedKey.matchesMouse(button)) return releaseShortcut();
        if (pressed == null || button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return false;
        Cell source = pressed, target = at(x, y);
        pressed = null;
        if (dragging) {
            if (target != null && target.kind() == Kind.SLOT) place(source, target);
            else armed = null;
        } else if (source == target) activate(source);
        dragging = false;
        return true;
    }

    private boolean shortcut(KeyMapping mapping) {
        if (selectOnRelease || mapping == openingKey || pressedKey != null) return true;
        pressedKey = mapping;
        pressedAt = Util.getMillis();
        if (mapping == EmoteKeys.wheel) {
            if (mode == Mode.BAR) edit();
            else if (mode == Mode.EDIT) leaveEditor(true);
            else onClose();
        }
        return true;
    }

    private boolean releaseShortcut() {
        if (pressedKey == EmoteKeys.bar && (mode != Mode.EDIT || Util.getMillis() - pressedAt < EmoteKeys.HOLD_MS)) {
            if (mode == Mode.QUICK) { mode = Mode.BAR; slideAt = Util.getMillis(); init(); }
            else cancel();
        }
        pressedKey = null;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (retractUntil >= 0) return true;
        if (key == GLFW.GLFW_KEY_ESCAPE) { cancel(); return true; }
        if (EmoteKeys.wheel.matches(key, scan)) return shortcut(EmoteKeys.wheel);
        if (EmoteKeys.bar.matches(key, scan)) return shortcut(EmoteKeys.bar);
        if (mode == Mode.EDIT && hasControlDown() && key == GLFW.GLFW_KEY_Z) {
            palette.undo();
            init();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_SPACE) {
            selectOnRelease = false;
            activate(focused == null ? hover : focused);
            return true;
        }
        int index = cells.indexOf(focused);
        int direction = switch (key) {
            case GLFW.GLFW_KEY_LEFT -> 6;
            case GLFW.GLFW_KEY_UP -> 0;
            case GLFW.GLFW_KEY_RIGHT -> 2;
            case GLFW.GLFW_KEY_DOWN -> 4;
            default -> -1;
        };
        if (key == GLFW.GLFW_KEY_TAB) {
            index = Math.floorMod(index < 0 ? 0 : index + (hasShiftDown() ? -1 : 1), cells.size());
        } else if (direction >= 0 && (mode == Mode.QUICK || mode == Mode.EDIT && armed != null)) {
            index = cells.size() - EmoteWheelLayout.ENTRIES - 1 + direction;
        } else if (direction >= 0) {
            int step = switch (direction) {
                case 0 -> -EmotePalette.COLUMNS;
                case 4 -> EmotePalette.COLUMNS;
                case 2 -> 1;
                default -> -1;
            };
            if (index < 0) {
                index = 0;
                while (index < cells.size() && cells.get(index).kind() != Kind.ITEM) index++;
                if (index == cells.size()) return true;
            } else index = Math.floorMod(index + step, cells.size());
        } else return super.keyPressed(key, scan, modifiers);
        focused = cells.get(index);
        minecraft.getNarrator().sayNow(EmoteMenuRenderer.label(focused.id()));
        return true;
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        if (openingKey != null && openingKey.matches(key, scan)) {
            releaseOpeningKey();
            return true;
        }
        return pressedKey != null && pressedKey.matches(key, scan) && releaseShortcut();
    }
}
