package top.elysianherd.magicaland.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.gui.ponycustom.BodyPaintEditor;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationList;
import top.elysianherd.magicaland.client.gui.ponycustom.MagicPreview;
import top.elysianherd.magicaland.client.gui.ponycustom.PaintingTransition;
import top.elysianherd.magicaland.client.gui.ponycustom.PonyPreviewRenderer;
import top.elysianherd.magicaland.client.gui.ponycustom.PreviewCamera;
import top.elysianherd.magicaland.client.gui.ponycustom.PreviewControls;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.gui.widget.CustomButton;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;

public final class PonyCustomScreen extends Screen {
    private final Screen parent;
    private final String initialPreset;
    private final PonyCustom ponyCustom = new PonyCustom();
    private final PreviewControls controls = ponyCustom.controls();
    private BodyPaintEditor painter;
    private boolean painting;
    private Rect paintingFromArea;
    private PreviewCamera.Pose paintingFromPose;
    private long paintingTransitionStart, paintingTransitionElapsed, paintingEntryReverseFrom;
    private boolean editingAvailable;
    private boolean editingStarted;
    private boolean saveError;
    private boolean confirmingDiscard;
    private boolean editorFinished;
    private CustomButton backButton, saveButton;
    private boolean dirtyPreview;
    private long lastDirtyCheck;

    public PonyCustomScreen(Screen parent) {
        this(parent, null);
    }

    PonyCustomScreen(Screen parent, String initialPreset) {
        super(Component.translatable("text.magicaland.console.tab.pony_custom"));
        this.parent = parent;
        this.initialPreset = initialPreset;
        ponyCustom.onEnter();
    }

    PonyCustomScreen(PonyManagerScreen parent, String initialPreset, PonyPreviewRenderer renderer, PreviewCamera.Pose pose) {
        this(parent, initialPreset);
        ponyCustom.enterFromLibrary(parent, renderer, pose);
    }

    public void addConsoleWidget(net.minecraft.client.gui.components.AbstractWidget widget) { addRenderableWidget(widget); }

    public <T extends net.minecraft.client.gui.components.events.GuiEventListener & net.minecraft.client.gui.components.Renderable & net.minecraft.client.gui.narration.NarratableEntry> void addConsoleElement(T element) {
        addRenderableWidget(element);
    }

    <T extends net.minecraft.client.gui.components.events.GuiEventListener & net.minecraft.client.gui.narration.NarratableEntry> T addPanelElement(T element) {
        return addWidget(element);
    }

    public void reinitScreen() {
        if (ColorPicker.openPicker != null) {
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
        }
        clearWidgets();
        init();
    }

    @Override
    protected void init() {
        super.init();
        if (editingStarted) {
            ponyCustom.finishTransition();
            finishPaintingTransition();
        } else {
            editingStarted = true;
            editingAvailable = !ModelManager.isEditing() && ModelManager.beginEditing();
            if (editingAvailable && initialPreset != null && !ModelManager.loadModel(initialPreset)) {
                ModelManager.discardEditing();
                editingAvailable = false;
            }
        }
        if (ColorPicker.openPicker != null) {
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
        }
        int actions = width >= 420 ? 166 : 132;
        int closeWidth = actions == 166 ? 54 : 44;
        backButton = addRenderableWidget(new CustomButton(8, 6, 54, 20,
                Component.translatable("text.magicaland.config.button.back"), false, button -> {
                    if (painting) backToBody();
                    else onClose();
                }));
        saveButton = addRenderableWidget(new CustomButton(width - actions, 6, actions - closeWidth - 12, 20,
                editText("save"), false, button -> saveAndApply()));
        saveButton.setPrimary(true);
        addRenderableWidget(new CustomButton(width - closeWidth - 8, 6, closeWidth, 20,
                editText("close"), false, button -> onClose()));
        if (!editingAvailable) {
            ponyCustom.finishTransition();
            return;
        }
        controls.init(this, width - actions - 4, backButton.getWidth());
        if (painting) {
            painter.resize(width, height);
        } else {
            ponyCustom.init(this, 8, 31, width - 16, height - 39);
        }
    }

    public void openPainting() {
        var draft = ModelManager.getActiveModel();
        if (!editingAvailable || draft == null || painting || ponyCustom.isTransitioning()
                || isPaintingTransitioning()) return;
        if (painter == null || !painter.edits(draft)) {
            if (painter != null) painter.close();
            painter = new BodyPaintEditor(draft, controls, width, height);
        }
        Rect fromArea = ponyCustom.previewArea();
        var fromPose = ponyCustom.previewPose();
        painting = true;
        reinitScreen();
        paintingFromArea = fromArea;
        paintingFromPose = fromPose;
    }

    private boolean isPaintingTransitioning() { return paintingFromArea != null; }

    private PaintingTransition paintingTransitionFrame() {
        if (!isPaintingTransitioning()) return null;
        long now = System.nanoTime();
        if (paintingTransitionStart == 0) paintingTransitionStart = now;
        long elapsed = now - paintingTransitionStart;
        paintingTransitionElapsed = elapsed;
        int panelLeft = ponyCustom.layout().tab(0).x();
        if (paintingEntryReverseFrom > 0) {
            var frame = PaintingTransition.at(paintingEntryReverseFrom - elapsed, width, paintingFromArea,
                    painter.canvasArea(), panelLeft);
            if (frame.progress() > 0) return frame;
            finishPaintingTransition();
            return null;
        }
        var frame = painting
                ? PaintingTransition.at(elapsed, width, paintingFromArea, painter.canvasArea(), panelLeft)
                : PaintingTransition.returningAt(elapsed, width, paintingFromArea, ponyCustom.layout().model(), panelLeft);
        if (frame.progress() < 1) return frame;
        finishPaintingTransition();
        return null;
    }

    private void finishPaintingTransition() {
        paintingFromArea = null;
        paintingFromPose = null;
        paintingTransitionStart = 0;
        paintingTransitionElapsed = 0;
        paintingEntryReverseFrom = 0;
    }

    private void renderPaintingTransition(GuiGraphics context, PaintingTransition frame, float delta) {
        boolean paintingPreview = painting || paintingEntryReverseFrom > 0;
        if (paintingPreview) painter.renderTransition(context, frame, paintingFromPose);
        else ponyCustom.renderPaintingReturn(context, frame, paintingFromPose, delta);
        var matrices = context.pose();
        matrices.pushPose();
        try {
            matrices.translate(frame.offsetX(), 0, 0);
            if (frame.outgoing() == paintingPreview) ponyCustom.renderOutgoingPanel(context, delta);
            else painter.renderTools(context, delta);
        } finally {
            matrices.popPose();
        }
    }

    private void backToBody() {
        if (!painting) return;
        painter.leave();
        boolean reversingEntry = isPaintingTransitioning();
        Rect fromArea = reversingEntry ? paintingFromArea : painter.previewArea();
        var fromPose = reversingEntry ? paintingFromPose : painter.previewPose();
        long reverseFrom = paintingTransitionElapsed;
        painting = false;
        reinitScreen();
        if (reversingEntry && reverseFrom == 0) return;
        paintingFromArea = fromArea;
        paintingFromPose = fromPose;
        paintingEntryReverseFrom = reversingEntry ? reverseFrom : 0;
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        var paintingFrame = paintingTransitionFrame();
        long now = System.nanoTime();
        if (now - lastDirtyCheck > 100_000_000L) {
            dirtyPreview = editingAvailable && ModelManager.hasPresetChanges();
            lastDirtyCheck = now;
        }
        var applied = ModelManager.getAppliedModel();
        boolean switching = editingAvailable && (applied == null || !ModelManager.getActiveModel().name.equals(applied.name));
        saveButton.active = editingAvailable && (dirtyPreview || switching) && !ponyCustom.hasPendingTextEdit()
                && !isPaintingTransitioning();
        saveButton.setMessage(editText("save").copy().append(dirtyPreview ? " *" : ""));
        if (editingAvailable) {
            backButton.active = !isPaintingTransitioning() && (painting || !ponyCustom.hasPendingTextEdit());
            controls.enabled(backButton.active);
            if (paintingFrame != null) renderPaintingTransition(context, paintingFrame, delta);
            else if (painting) painter.render(context, mouseX, mouseY, delta);
            else ponyCustom.render(context, 8, 31, width - 16, height - 39, mouseX, mouseY, delta, 1);
        }
        else {
            var lines = font.split(editText("begin_error"), Math.max(32, width - 32));
            int top = (height - lines.size() * font.lineHeight) / 2;
            for (int i = 0; i < lines.size(); i++)
                context.drawCenteredString(font, lines.get(i), width / 2,
                        top + i * font.lineHeight, 0xFFFF9999);
        }
        for (var widget : renderables) widget.render(context, mouseX, mouseY, delta);
        if (ColorPicker.openPicker != null && ColorPicker.openPicker.open) {
            ColorPicker.openPicker.renderOverlay(context, mouseX, mouseY);
            clearTooltipForNextRenderPass();
        }
        controls.render(context, mouseX, mouseY);
        renderSaveError(context);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isPaintingTransitioning()) return true;
        if (ColorPicker.openPicker != null && ColorPicker.openPicker.open) {
            if (ColorPicker.openPicker.isMouseOver(mouseX, mouseY)) return ColorPicker.openPicker.mouseClicked(mouseX, mouseY, button);
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
            return true;
        }
        if (getFocused() instanceof CustomizationList list && list.swatchPressed()) {
            if (button != 0) return true;
            list.cancelSwatch();
        }
        if (controls.mouseClicked(mouseX, mouseY, button)) return true;
        if (ponyCustom.isTransitioning() && mouseY >= 31) return true;
        if (painting && painter.click(mouseX, mouseY, button)) return true;
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (painting) return true;
        return editingAvailable && ponyCustom.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (isPaintingTransitioning()) {
            if (painting && keyCode == GLFW.GLFW_KEY_ESCAPE) backToBody();
            return true;
        }
        if (ponyCustom.isTransitioning() && keyCode != GLFW.GLFW_KEY_ESCAPE) return true;
        if (keyCode == 256 && ColorPicker.openPicker != null && ColorPicker.openPicker.open) {
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
            return true;
        }
        if (getFocused() instanceof CustomizationList list && list.swatchPressed()) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                list.cancelSwatch();
                setDragging(false);
            }
            return true;
        }
        if (editingAvailable && controls.isOpen() && keyCode == GLFW.GLFW_KEY_ESCAPE) {
            controls.close();
            return true;
        }
        if (controls.isOpen()) {
            if (modifiers == 0) controls.keyPressed(keyCode);
            return true;
        }
        if (painting && painter.keyPressed(keyCode, modifiers)) return true;
        if (painting && keyCode == GLFW.GLFW_KEY_ESCAPE) { backToBody(); return true; }
        if (!painting && editingAvailable && ponyCustom.keyPressed(keyCode)) return true;
        if (editingAvailable && modifiers == 0 && !ponyCustom.hasPendingTextEdit()
                && !(ColorPicker.openPicker != null && ColorPicker.openPicker.open)
                && !(getFocused() instanceof EditBox) && controls.keyPressed(keyCode)) return true;
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean charTyped(char chr, int modifiers) {
        if (isPaintingTransitioning()) return true;
        return painting ? painter.charTyped(chr, modifiers) : super.charTyped(chr, modifiers);
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double amount) {
        if (controls.isOpen() || ponyCustom.isTransitioning() || isPaintingTransitioning()) return true;
        return painting ? painter.scroll(x, y, amount) : super.mouseScrolled(x, y, horizontal, amount);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (isPaintingTransitioning()) return true;
        if (button == 0 && getFocused() instanceof CustomizationList list && list.swatchPressed()) {
            setDragging(false);
            return list.mouseReleased(mouseX, mouseY, button);
        }
        if (painting && painter.release(mouseX, mouseY, button)) return true;
        if (!painting && editingAvailable && ponyCustom.mouseReleased(mouseX, mouseY, button)) return true;
        if (ColorPicker.openPicker != null && ColorPicker.openPicker.mouseReleased(mouseX, mouseY, button)) return true;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (isPaintingTransitioning()) return true;
        if (ColorPicker.openPicker != null && ColorPicker.openPicker.open && button == 0
                && ColorPicker.openPicker.mouseDragged(mouseX, mouseY, button, deltaX, deltaY)) return true;
        if (painting) return painter.drag(mouseX, mouseY, button);
        if (editingAvailable && ponyCustom.mouseDragged(mouseX, mouseY, button, deltaX, deltaY)) return true;
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public void onClose() {
        if (painting) painter.finish();
        if (editingAvailable && ModelManager.hasPresetChanges() && !editorFinished) {
            confirmingDiscard = true;
            boolean[] handled = {false};
            minecraft.setScreen(new ConfirmScreen(discard -> {
                handled[0] = true;
                confirmingDiscard = false;
                if (discard) finishEditor(false);
                else minecraft.setScreen(this);
            }, editText("discard_title"), editText("discard_body"), editText("discard"), editText("continue")) {
                @Override public void removed() {
                    super.removed();
                    if (!handled[0]) {
                        confirmingDiscard = false;
                        cleanupEditor(false);
                    }
                }
            });
            return;
        }
        finishEditor(false);
    }

    private void saveAndApply() {
        if (!editingAvailable || ponyCustom.hasPendingTextEdit()) return;
        if (painting) painter.finish();
        if (!ModelManager.commitEditing()) {
            saveError = true;
            return;
        }
        finishEditor(true);
        ClientNetworkHandler.publishSavedModel();
    }

    private void finishEditor(boolean saved) {
        if (!editorFinished && editingAvailable && parent instanceof PonyManagerScreen library) {
            if (!saved) ModelManager.discardEditing();
            editorFinished = true;
            controls.close();
            closeColorPicker();
            library.returnFromEditor(this);
        } else {
            cleanupEditor(saved);
        }
        minecraft.setScreen(parent);
    }

    Rect previewArea() { return painting ? painter.previewArea() : ponyCustom.previewArea(); }
    PreviewCamera.Pose previewPose() { return painting ? painter.previewPose() : ponyCustom.previewPose(); }
    int panelLeft() { return painting ? 0 : ponyCustom.layout().tab(0).x(); }
    PonyPreviewRenderer releaseRenderer() { return ponyCustom.releaseRenderer(); }

    void renderOutgoingPanel(GuiGraphics context, float delta) {
        if (painting) painter.renderTools(context, delta);
        else ponyCustom.renderOutgoingPanel(context, delta);
    }

    void renderTransitionControls(GuiGraphics context, Rect model, float delta) {
        if (!painting) ponyCustom.renderTransitionControls(context, model, delta);
    }

    private void cleanupEditor(boolean saved) {
        if (editorFinished) return;
        if (!saved && editingAvailable) ModelManager.discardEditing();
        editorFinished = true;
        releaseEditor();
    }

    void releaseEditor() {
        finishPaintingTransition();
        if (painter != null) painter.close();
        closeColorPicker();
        ponyCustom.onExit();
        ponyCustom.endEditingSession();
        clearWidgets();
    }

    private void closeColorPicker() {
        if (ColorPicker.openPicker != null) {
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
        }
    }

    @Override
    public void removed() {
        super.removed();
        MagicPreview.stop();
        if (!confirmingDiscard && !editorFinished) cleanupEditor(false);
    }

    private static Component editText(String key) { return Component.translatable("text.magicaland.customize.editor." + key); }

    private void renderSaveError(GuiGraphics context) {
        if (!saveError) return;
        var lines = font.split(editText("save_error"), width - 28);
        int top = height - 12 - lines.size() * font.lineHeight;
        context.fill(6, top, width - 6, height - 4, 0xEF3B1721);
        for (int i = 0; i < lines.size(); i++)
            context.drawString(font, lines.get(i), 14, top + 4 + i * font.lineHeight, 0xFFFFCCCC);
    }
}
