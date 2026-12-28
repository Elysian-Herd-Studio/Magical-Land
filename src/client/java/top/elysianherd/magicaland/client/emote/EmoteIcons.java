package top.elysianherd.magicaland.client.emote;

import java.util.Map;
import static java.util.Map.entry;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

final class EmoteIcons {
    private static final ResourceLocation SHEET = ResourceLocation.fromNamespaceAndPath("magicaland", "textures/gui/emote_icons.png");
    private static final int SIZE = 144, COLUMNS = 17, ROWS = 19;

    private EmoteIcons() {}

    private record Icon(int start, int frames, int duration, int still, EmoteSymbol symbol, int x, int y) {
        static Icon face(int index) {
            int first = 212 + index * 13;
            return new Icon(first + 1, 12, 1200, first, null, 0, 0);
        }

        int frame(long hoverMs) {
            return hoverMs < 0 ? still : start + (int) (hoverMs % duration * frames / duration);
        }
    }

    private static final Map<String, Icon> ICONS = Map.ofEntries(
            entry("wave", new Icon(0, 12, 325, 0, EmoteSymbol.WAVE, 22, 25)),
            entry("nod", new Icon(160, 24, 1200, 171, EmoteSymbol.NOD, 126, 23)),
            entry("ballet", new Icon(12, 64, 4000, 12, EmoteSymbol.NOTE, 122, 18)),
            entry("shake", new Icon(184, 28, 1400, 196, EmoteSymbol.SHAKE, 119, 16)),
            entry("curious", new Icon(76, 40, 2000, 87, EmoteSymbol.QUESTION, 121, 27)),
            entry("surprise", new Icon(116, 44, 2200, 122, EmoteSymbol.ALERT, 122, 28)),
            entry("six_seven", new Icon(277, 32, 1600, 309, null, 0, 0)),
            entry("neutral", Icon.face(0)),
            entry("happy", Icon.face(1)),
            entry("angry", Icon.face(2)),
            entry("closed", Icon.face(3)),
            entry("scrunched", Icon.face(4)));

    static void drawTab(GuiGraphics g, String tab, int x, int y, int size) {
        Icon icon = ICONS.get("actions".equals(tab) ? "wave" : "neutral");
        drawFrame(g, icon.still(), x, y, size);
    }

    private static void drawFrame(GuiGraphics g, int frame, int x, int y, int size) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(SHEET, x, y, size, size, frame % COLUMNS * SIZE, frame / COLUMNS * SIZE,
                SIZE, SIZE, COLUMNS * SIZE, ROWS * SIZE);
        RenderSystem.disableBlend();
    }

    static void draw(GuiGraphics g, String id, int x, int y, int size, long hoverMs) {
        Icon icon = ICONS.get(id);
        if (icon == null) return;
        drawFrame(g, icon.frame(hoverMs), x, y, size);
        if (icon.symbol == null) return;
        float unit = size / 36f;
        var transform = new Matrix4f(g.pose().last().pose())
                .translate(x + (float) size * icon.x / SIZE, y + (float) size * icon.y / SIZE + icon.symbol.height() * unit / 2, 1)
                .scale(unit, -unit, 1);
        icon.symbol.draw(g.bufferSource().getBuffer(RenderType.gui()), transform, false);
        g.flush();
    }
}
