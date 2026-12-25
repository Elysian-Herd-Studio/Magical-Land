package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.gui.widget.SectionLabel;
import top.elysianherd.magicaland.client.gui.widget.HorizontalTabBar;
import top.elysianherd.magicaland.client.gui.widget.SettingsList;
import top.elysianherd.magicaland.cutiemark.CutieMarkData;
import static top.elysianherd.magicaland.client.gui.ponycustom.ActionRowWidget.action;

public final class CutieMarkPage implements PonyCustomPage {
    private final Map<ModelConfig, PixelCanvasHistory> histories = new IdentityHashMap<>();
    private final HorizontalTabBar sideTabs = createSideTabs();
    private Object session;
    private PixelCanvasHistory editor;
    private ModelConfig selected;
    private boolean confirmingLink;
    private PonyCustomPageContext context;

    private static HorizontalTabBar createSideTabs() {
        var tabs = new HorizontalTabBar(new Text[] {tr("left"), tr("right")}, 2, 0, 20);
        tabs.setInverted(true);
        return tabs;
    }

    @Override public void onEnter() { confirmingLink = false; }
    @Override public void onLeave() { if (editor != null) editor.finishStroke(); confirmingLink = false; }
    public void releaseSession() {
        onLeave(); histories.clear(); session = null; editor = null; selected = null; context = null;
    }
    @Override public boolean hasPendingConfirmation() { return confirmingLink; }
    @Override public boolean keyPressed(int key) {
        if (!confirmingLink) return false;
        if (key == 256) { confirmingLink = false; context.refreshKeepingScroll(); return true; }
        if (key == 257 || key == 335) { confirmLink(); return true; }
        return false;
    }
    private void confirmLink() {
        if (ModelManager.getActiveModel() == selected && editor != null) editor.setLinked(true);
        confirmingLink = false;
        context.refreshKeepingScroll();
    }
    @Override public void build(PonyCustomPageContext context, SettingsList list) {
        this.context = context;
        if (session != ModelManager.editingSessionIdentity()) {
            histories.clear(); session = ModelManager.editingSessionIdentity(); editor = null;
        }
        selected = ModelManager.getActiveModel();
        if (selected == null) return;
        ModelConfig config = selected;
        editor = histories.computeIfAbsent(config, model -> new PixelCanvasHistory(new PixelCanvasHistory.Target() {
            // 已有预设按外侧面的反向列顺序存储，画布按游戏中看到的方向读写。
            public int[] pixels(boolean left) { return CutieMarkData.mirror(model.cutieMarkPixels(left)); }
            public void pixels(boolean left, int[] pixels) {
                model.setCutieMarkPixels(left, CutieMarkData.mirror(pixels));
                ModelManager.markDraftChanged();
            }
            public boolean linked() { return model.cutieMarkLinked; }
            public void linked(boolean linked, boolean sourceLeft) {
                model.setCutieMarkLinked(linked, sourceLeft);
                ModelManager.markDraftChanged();
            }
        }));
        context.focusCutieMark(editor.left());
        int x = context.getX() + 10, width = context.getControlWidth();
        if (confirmingLink) {
            Text prompt = Text.translatable("text.magicaland.customize.mark.link_confirm", tr(editor.left() ? "left" : "right"));
            int textHeight = MinecraftClient.getInstance().textRenderer.wrapLines(prompt, width - 12).size() * 11 + 8;
            list.addWidget(new SectionLabel(x, 0, width, textHeight, prompt) {
                @Override public void renderButton(DrawContext draw, int mouseX, int mouseY, float delta) {
                    var font = MinecraftClient.getInstance().textRenderer;
                    int textY = getY() + 4;
                    for (var line : font.wrapLines(getMessage(), getWidth() - 12)) {
                        draw.drawText(font, line, getX() + 6, textY, 0xFF613019, false);
                        textY += font.fontHeight + 2;
                    }
                }
            }, SettingsList.Alignment.RIGHT);
            list.addWidget(new ActionRowWidget(x, width,
                    action(tr("replace_other"), this::confirmLink),
                    action(tr("cancel"), () -> { confirmingLink = false; context.refreshKeepingScroll(); })), SettingsList.Alignment.RIGHT);
            return;
        }
        list.addWidget(new CutieMarkTabs(x, width, config, editor, sideTabs, context::focusCutieMark, () -> {
            editor.finishStroke();
            if (editor.linked()) editor.setLinked(false);
            else { confirmingLink = true; context.refreshKeepingScroll(); }
        }), SettingsList.Alignment.RIGHT);
        // 列表上下留白、页签和画布行间距。
        int canvasHeight = context.getHeight() - 12 - 24 - 4;
        PixelCanvasWidget canvas = new PixelCanvasWidget(x, width, canvasHeight, editor,
                () -> ModelManager.isEditing() && ModelManager.getActiveModel() == config);
        list.addWidget(canvas, SettingsList.Alignment.RIGHT);
    }
    static Text tr(String key) { return Text.translatable("text.magicaland.customize.mark." + key); }
}
