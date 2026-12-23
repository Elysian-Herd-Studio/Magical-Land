import top.elysianherd.magicaland.client.gui.ponycustom.StyleGridLayout;
import top.elysianherd.magicaland.client.config.style.PonyStyleRegistry;
import top.elysianherd.magicaland.client.config.style.PonyStylePart;

public final class StyleGridLayoutTest {
    private static int checks;
    public static void main(String[] args) {
        for (int width = 80; width <= 640; width++) {
            for (PonyStylePart part : PonyStylePart.values()) {
                var styles = PonyStyleRegistry.stylesFor(part);
                var layout = StyleGridLayout.of(width, styles.size());
                check(layout.columns() >= 1 && layout.columns() <= 4, "responsive columns");
                check(layout.height() > 0, "positive height");
                check(layout.indexAt(-1, 0) == -1 && layout.indexAt(0, -1) == -1, "outside rejected");
                check(layout.indexAt(width, 0) == -1, "right edge exclusive");
                for (int i = 0; i < styles.size(); i++) {
                    int x = layout.x(i), y = layout.y(i);
                    check(x + layout.cardWidth() <= width, "card inside width");
                    check(y + StyleGridLayout.CARD_HEIGHT <= layout.height(), "card inside height");
                    check(layout.indexAt(x + layout.cardWidth() / 2, y + 24) == i, "card hit");
                    check(layout.indexAt(x + layout.cardWidth(), y) == -1, "horizontal gaps not selectable");
                    check(layout.indexAt(x, y + StyleGridLayout.CARD_HEIGHT) == -1, "vertical gaps not selectable");
                    check(layout.visible(i, 30, 30 + y, 30 + y + 1), "partially visible card rendered");
                    check(!layout.visible(i, 30, 30 + y + StyleGridLayout.CARD_HEIGHT, 5000), "above viewport skipped");
                    check(!layout.visible(i, 30, -1000, 30 + y), "below viewport skipped");
                    for (int key : new int[] {262,263,264,265,268,269}) {
                        int next = layout.move(i, key);
                        check(next >= 0 && next < styles.size(), "keyboard stays in valid slots");
                    }
                    check(layout.move(i, 268) == 0, "home");
                    check(layout.move(i, 269) == styles.size() - 1, "end");
                }
            }
        }
        var backs = PonyStyleRegistry.stylesFor(PonyStylePart.BACK_MANE);
        check(backs.get(6).id.equals("07"), "side curl occupies back 07");
        check(backs.get(7).id.equals("08"), "bun retains back 08");
        var tails = PonyStyleRegistry.stylesFor(PonyStylePart.TAIL);
        check(tails.get(6).id.equals("07"), "short spiky tail retains 07");
        check(tails.get(7).id.equals("08") && "Style08Tail".equals(tails.get(7).boneNamePrefix()), "three-lock tail occupies 08");
        for (var part : new PonyStylePart[] {PonyStylePart.FRONT_MANE, PonyStylePart.BACK_MANE, PonyStylePart.TAIL}) {
            var curls = PonyStyleRegistry.stylesFor(part).get(8);
            check("09".equals(curls.id) && "styles/09/texture.png".equals(PonyStyleRegistry.path(curls.id, "texture.png")),
                    part + " uses the 09 sheet");
            check(curls.controlCount() == (part == PonyStylePart.BACK_MANE ? 3 : 6), "09 dye controls");
            if (part == PonyStylePart.BACK_MANE) {
                int[] slots = {0, 0, 2, 3, 3, 2};
                for (int i = 0; i < slots.length; i++) check(curls.colorSlot(i) == slots[i], "09 band " + i);
            } else if (part == PonyStylePart.TAIL) {
                int[] order = {0, 1, 3, 4, 2, 5};
                for (int i = 0; i < order.length; i++) {
                    check(curls.controlRegion(i, false) == order[i], "09 tail " + i);
                    check(curls.controlRegion(i, true) == order[5 - i], "09 mirrored tail " + i);
                    check(curls.colorSlot(i) == i, "09 tail save slot " + i);
                }
            }
        }
        check(StyleGridLayout.of(128, 0).move(0, 262) == -1, "empty gallery keyboard safe");
        System.out.println("PASS StyleGridLayoutTest: " + checks + " responsive, hit, visible-only, keyboard and stable-ID checks.");
    }
    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
}
