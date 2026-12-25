package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.function.Consumer;
import top.elysianherd.magicaland.client.config.style.PonyStylePart;
import top.elysianherd.magicaland.client.gui.PonyCustomScreen;

public final class PonyCustomPageContext {
    private final PonyCustomScreen screen;
    private final int x;
    private final int width;
    private final int height;
    private final Runnable pageRefresher;
    private final Consumer<PonyStylePart> partFocus;
    private final Runnable scrollReset;
    private final Consumer<Boolean> cutieMarkFocus;

    public PonyCustomPageContext(PonyCustomScreen screen, int x, int width, int height,
            Runnable pageRefresher,
            Consumer<PonyStylePart> partFocus, Runnable scrollReset, Consumer<Boolean> cutieMarkFocus) {
        this.screen = screen;
        this.x = x;
        this.width = width;
        this.height = height;
        this.pageRefresher = pageRefresher;
        this.partFocus = partFocus;
        this.scrollReset = scrollReset;
        this.cutieMarkFocus = cutieMarkFocus;
    }

    public PonyCustomScreen getScreen() {
        return screen;
    }

    public int getX() {
        return x;
    }

    public int getWidth() {
        return width;
    }

    public int getControlWidth() {
        return Math.max(80, width - 22);
    }

    public int getHeight() {
        return height;
    }

    public void reinit() {
        screen.reinitScreen();
    }

    public void refreshKeepingScroll() {
        pageRefresher.run();
    }

    public void focusPart(PonyStylePart part) { partFocus.accept(part); }
    public void focusCutieMark(boolean left) { cutieMarkFocus.accept(left); }

    public void resetScroll() { scrollReset.run(); }
}
