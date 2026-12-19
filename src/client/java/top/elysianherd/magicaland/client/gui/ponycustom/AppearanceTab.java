package top.elysianherd.magicaland.client.gui.ponycustom;

import net.minecraft.text.Text;
import top.elysianherd.magicaland.client.gui.ponycustom.PonyCustomPageContext.Page;

public enum AppearanceTab {
    BODY(Page.BODY, "body"),
    MANE(Page.MANE, "mane"),
    FACE(Page.FACE, "face"),
    CUTIE_MARK(Page.CUTIE_MARK, "cutie_mark");

    public final Page page;
    private final Text label;

    AppearanceTab(Page page, String name) {
        this.page = page;
        this.label = Text.translatable("text.magicaland.customize.category." + name);
    }

    public Text label() {
        return label;
    }
}
