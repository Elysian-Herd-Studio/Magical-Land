package top.elysianherd.magicaland.client.gui.ponycustom;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import top.elysianherd.magicaland.client.gui.ponycustom.PonyCustomPageContext.Page;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;

public final class AppearanceTab extends PressableWidget {
    public enum Icon {
        BODY(Page.BODY, "body",
                "      oo",
                "     obaaoo",
                "  oooaabbaao",
                " oabbaaccaaao",
                "  oaaaccccaao",
                "   occcckcco",
                "  occccckcoo",
                "  ocddccccao",
                "   ooooccaao",
                "     occcaao",
                "    occccao",
                "   occccco",
                "   ooooooo"),
        MANE(Page.MANE, "mane",
                "     oooooooo",
                "   oonnnnvvpoo",
                "  onwbbbbbvppno",
                " onwbbbbbbvvppno",
                " owbbbbbbbnvppno",
                "onwbbbbbbbnvppno",
                "onbbbbbbbbnvppno",
                "onnnnnnnnnnvppno",
                "oooooooooonvppno",
                "         onvppno",
                "         onvppno",
                "         onvppno",
                "         onvppno",
                "         onvppno",
                "         onnbbno",
                "         ooooooo"),
        FACE(Page.FACE, "face",
                "",
                "         oo",
                " o ooooooo",
                "  ooooooogo",
                "  offcggkoo",
                "  offckkkoo",
                "  offckkfoo",
                "  offckkkoo",
                "  offccckoo",
                "   offffgo",
                "    ooooo"),
        CUTIE_MARK(Page.CUTIE_MARK, "cutie_mark",
                "   O  LL      O  LL",
                "   OLGG       OLGG",
                " ooOoo      ooOoo",
                "oRRrRrro   oRRrRrro",
                "oFrrrdro   oFrrrdro",
                "orrrrdro   orrrrdro",
                "orrrrddo   orrrrddo",
                " orrddo     orrddo",
                "  oooo       oooo",
                "          LL",
                "        OLGG",
                "        O",
                "      ooOoo",
                "     oRRrRrro",
                "     oFrrrdro",
                "     orrrrdro",
                "     orrrrddo",
                "      orrddo",
                "       oooo");

        public final Page page;
        private final Text label;
        private final String[] rows;
        private final int width;

        Icon(Page page, String name, String... rows) {
            this.page = page;
            this.label = Text.translatable("text.magicaland.customize.category." + name);
            this.rows = rows;
            this.width = java.util.Arrays.stream(rows).mapToInt(String::length).max().orElse(0);
        }
    }

    private final Icon icon;
    private final boolean selected;
    private final Runnable select;

    public AppearanceTab(CustomizationLayout.Rect rect, Icon icon, boolean selected, Runnable select) {
        super(rect.x(), rect.y(), rect.width(), rect.height(), icon.label);
        this.icon = icon;
        this.selected = selected;
        this.select = select;
        setTooltip(Tooltip.of(icon.label));
    }

    @Override public void onPress() { select.run(); }
    @Override protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }

    @Override public void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
        int left = getX() + (selected ? 0 : 2);
        int right = getX() + width;
        int y = getY();
        EditorStyle.frame(context, left, y, right - left, height,
                selected ? 0xFFC6C6C6 : isSelected() ? 0xFFA6B0C5 : 0xFF888888);
        if (selected) context.fill(right - 3, y + 3, right + 2, y + height - 3, 0xFFC6C6C6);
        if (isFocused()) context.drawBorder(left, y, right - left, height, 0xFFFFE397);
        drawIcon(context, icon, left + (right - left - icon.width) / 2, y + (height - icon.rows.length) / 2);
    }

    private static void drawIcon(DrawContext context, Icon icon, int x, int top) {
        for (int row = 0; row < icon.rows.length; row++) {
            String pixels = icon.rows[row];
            for (int col = 0; col < pixels.length();) {
                char pixel = pixels.charAt(col);
                int start = col++;
                while (col < pixels.length() && pixels.charAt(col) == pixel) col++;
                if (pixel != ' ') context.fill(x + start, top + row, x + col, top + row + 1, color(pixel));
            }
        }
    }

    private static int color(char pixel) {
        return switch (pixel) {
            case 'o' -> 0xFF231D2D;
            case 'c' -> 0xFF7DDDDD;
            case 'd' -> 0xFFAD273B;
            case 'a' -> 0xFF745493;
            case 'b' -> 0xFF3F427A;
            case 'f' -> 0xFFFFF6DE;
            case 'g' -> 0xFF8C919C;
            case 'p' -> 0xFFFA4DA0;
            case 'k' -> 0xFF191930;
            case 'n' -> 0xFF24294E;
            case 'v' -> 0xFF9741B1;
            case 'w' -> 0xFF6065A0;
            case 'r' -> 0xFFEF4245;
            case 'R' -> 0xFFFF8268;
            case 'O' -> 0xFF4D2618;
            case 'L' -> 0xFFA2ED4B;
            case 'G' -> 0xFF378535;
            case 'F' -> 0xFFFFFDF2;
            default -> 0;
        };
    }
}
