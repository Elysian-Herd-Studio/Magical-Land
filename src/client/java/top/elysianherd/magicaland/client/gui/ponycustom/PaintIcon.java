package top.elysianherd.magicaland.client.gui.ponycustom;

import net.minecraft.client.gui.DrawContext;
import top.elysianherd.magicaland.client.gui.ponycustom.BodyPaintTools.Button;

public final class PaintIcon {
    private static final String[] BRUSH = {
            "..........kkk", ".........kwak", "........kwaak", ".......kwaak", "......kwaak",
            ".....kwaak", "....ksssk", "....kwsk", "..kkwsk", ".kcckk", ".kcck", "kcck", "kkk"
    };
    private static final String[] ERASE = {
            ".......kkk", "......kpppk", ".....kwppppk", "....kwpppprk", "...kwpppprk",
            "..kssppprk", ".kwsssprk", "kwwssssk", "kwwwssk", ".kwwsk..kkk", "..kkk..ksssk"
    };
    private static final String[] PICK = {
            "........kkk", ".......kbwwk", ".....kkkbbbk", ".....kwwbbk", ".....kkwwk", "....kwkkwk",
            "...kwsk.kk", "..kwwk", ".kcsk", ".kck", "kkk", "..c"
    };
    private static final String[] UNDO = {
            "....k", "...kwk", "..kwwkkkkk", ".kwwwwwwwwk", "kwwwwwwwwwwk", ".kwwwkkkkwwk",
            "..kwwk...kwwk", "...kwk...kwwk", "....k....kswk", "........kssk", ".......kkkk"
    };
    private static final String[] GRID = {
            "wwwwwwwwwwwww", "w...w...w...w", "w...w...w...w", "w...w...w...w", "wwwwwwwwwwwww",
            "w...w...w...w", "w...w...w...w", "w...w...w...w", "wwwwwwwwwwwww", "w...w...w...w",
            "w...w...w...w", "w...w...w...w", "wwwwwwwwwwwww"
    };
    private static final String[] EYE = {
            "....kkkkk", "..kkwwwwwkk", ".kwwbbbbbwwk", "kwwbbkkbbbwwk", "kwwbkkkwbbwwk",
            "kwwbbkkbbbwwk", ".kwwbbbbbwwk", "..kkwwwwwkk", "....kkkkk"
    };
    private static final String[] CUBE = {
            ".....kkk", "...kkwwwkk", ".kkwwwwwwwkk", "kwwwwwwwwwwwk", "kskwwwwwwwkbk",
            "ksskkwwwkkbbk", "ksssskkkbbbbk", "kssssskbbbbbk", "kssssskbbbbbk", "kssssskbbbbbk",
            ".kkssskbbbkk", "...kkskbkk", ".....kkk"
    };
    private static final String[] SWAP = {
            "........w", "........ww", "wwwwwwwwwww", "........ww", "........w", "",
            "..w", ".ww", "wwwwwwwwwww", ".ww", "..w"
    };

    private PaintIcon() {}

    public static void brush(DrawContext context, int x, int y) {
        draw(context, Button.BRUSH, x, y, true, 0xFFFFD788);
    }

    public static void undo(DrawContext context, int x, int y, boolean enabled) {
        draw(context, Button.UNDO, x, y, enabled, 0);
    }

    static void draw(DrawContext context, Button button, int x, int y, boolean enabled, int color) {
        String[] icon = switch (button) {
            case BRUSH -> BRUSH;
            case ERASE -> ERASE;
            case SAMPLE -> PICK;
            case UNDO, REDO -> UNDO;
            case GRID -> GRID;
            case OPTIONS -> EYE;
            case RESET -> CUBE;
            case SWAP -> SWAP;
            default -> throw new IllegalArgumentException(button.name());
        };
        int left = x - (button == Button.SWAP ? 5 : 6), top = y - icon.length / 2;
        for (int i = 0; i < icon.length; i++) {
            String row = icon[i];
            for (int from = 0, end; from < row.length(); from = end) {
                char pixel = row.charAt(from);
                end = from + 1;
                while (end < row.length() && pixel == row.charAt(end)) end++;
                if (pixel == '.') continue;
                int shade = switch (pixel) {
                    case 'w' -> 0xFFFFFDF2;
                    case 's' -> 0xFFBDB7BE;
                    case 'c' -> color;
                    case 'a' -> 0xFFEFB66C;
                    case 'p' -> 0xFFF08B95;
                    case 'r' -> 0xFFCE5362;
                    case 'b' -> 0xFF78B6E5;
                    default -> 0xFF0E0A0E;
                };
                int start = left + (button == Button.REDO ? 13 - end : from);
                context.fill(start, top + i, start + end - from, top + i + 1, enabled ? shade : shade & 0x55FFFFFF);
            }
        }
    }
}
