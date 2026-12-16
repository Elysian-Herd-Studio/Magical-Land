package top.elysianherd.magicaland.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.gui.ponycustom.BodyPaintEditor;
import top.elysianherd.magicaland.client.gui.ponycustom.MagicPreview;
import top.elysianherd.magicaland.client.gui.ponycustom.PreviewControls;
import top.elysianherd.magicaland.client.gui.ponymanager.PresetButton;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.gui.widget.CustomButton;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;

public final class PonyCustomScreen extends Screen implements EditorStyle.StyledScreen {
    private final Screen parent;
    private final String initialPreset;
    private PresetButton presetButton;
    private final PonyCustom ponyCustom = new PonyCustom();
    private final PreviewControls controls = ponyCustom.controls();
    private BodyPaintEditor painter;
    private boolean painting;
    private boolean editingAvailable;
    private boolean editingStarted;
    private boolean saveError;
    private boolean confirmingDiscard;
    private boolean editorFinished;
    private CustomButton saveButton;
    private boolean dirtyPreview;
    private long lastDirtyCheck;

    public PonyCustomScreen(Screen parent) {
        this(parent, null);
    }

    PonyCustomScreen(Screen parent, String initialPreset) {
        super(Text.translatable("text.magicaland.console.tab.pony_custom"));
        this.parent = parent;
        this.initialPreset = initialPreset;
        ponyCustom.onEnter();
    }

    public void addConsoleWidget(net.minecraft.client.gui.widget.ClickableWidget widget) { addDrawableChild(widget); }

    public <T extends net.minecraft.client.gui.Element & net.minecraft.client.gui.Drawable & net.minecraft.client.gui.Selectable> void addConsoleElement(T element) {
        addDrawableChild(element);
    }

    public void reinitScreen() {
        if (ColorPicker.openPicker != null) {
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
        }
        clearChildren();
        init();
    }

    @Override
    protected void init() {
        super.init();
        if (!editingStarted) {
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
        saveButton = addDrawableChild(new CustomButton(width - actions, 6, actions - closeWidth - 12, 20,
                editText("save"), false, button -> saveAndApply()));
        saveButton.setPrimary(true);
        addDrawableChild(new CustomButton(width - closeWidth - 8, 6, closeWidth, 20,
                editText("close"), false, button -> close()));
        if (!editingAvailable) return;
        String name = ModelManager.getActiveModel().name;
        int heading = painting ? 54 : PresetButton.widthFor(textRenderer.getWidth(name),
                Math.min(130, Math.max(56, width - actions - 122)));
        controls.init(this, width - actions - 4, heading);
        if (painting) {
            painter.resize(width, height);
            addConsoleWidget(new CustomButton(6, 6, 54, 20, Text.literal("← ").append(
                    Text.translatable("text.magicaland.customize.category.body")), false, b -> backToBody()));
        } else {
            presetButton = addDrawableChild(new PresetButton(heading, name,
                    Text.translatable("text.magicaland.pony_manager.title"), this::close));
            ponyCustom.init(this, 8, 31, width - 16, height - 39);
        }
    }

    public void openPainting() {
        var draft = ModelManager.getActiveModel();
        if (!editingAvailable || draft == null || painting) return;
        if (painter == null || !painter.edits(draft)) {
            if (painter != null) painter.close();
            painter = new BodyPaintEditor(draft, controls, width, height);
        }
        painting = true;
        reinitScreen();
    }

    private void backToBody() {
        painter.finish();
        painting = false;
        reinitScreen();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        long now = System.nanoTime();
        if (now - lastDirtyCheck > 100_000_000L) {
            dirtyPreview = editingAvailable && ModelManager.hasPresetChanges();
            lastDirtyCheck = now;
        }
        var applied = ModelManager.getAppliedModel();
        boolean switching = editingAvailable && (applied == null || !ModelManager.getActiveModel().name.equals(applied.name));
        saveButton.active = editingAvailable && (dirtyPreview || switching) && !ponyCustom.hasPendingTextEdit();
        saveButton.setMessage(editText("save").copy().append(dirtyPreview ? " *" : ""));
        if (!painting && presetButton != null) presetButton.active = !ponyCustom.hasPendingTextEdit();
        if (editingAvailable) {
            controls.enabled(painting || !ponyCustom.hasPendingTextEdit());
            if (painting) painter.render(context, mouseX, mouseY, delta);
            else ponyCustom.render(context, 8, 31, width - 16, height - 39, mouseX, mouseY, delta, 1);
        }
        else {
            var lines = textRenderer.wrapLines(editText("begin_error"), Math.max(32, width - 32));
            int top = (height - lines.size() * textRenderer.fontHeight) / 2;
            for (int i = 0; i < lines.size(); i++)
                context.drawCenteredTextWithShadow(textRenderer, lines.get(i), width / 2,
                        top + i * textRenderer.fontHeight, 0xFFFF9999);
        }
        for (var element : children())
            if (element instanceof net.minecraft.client.gui.widget.ClickableWidget widget)
                widget.render(context, mouseX, mouseY, delta);
        if (ColorPicker.openPicker != null && ColorPicker.openPicker.open) {
            ColorPicker.openPicker.renderOverlay(context, mouseX, mouseY);
            setTooltip(java.util.List.of());
        }
        controls.render(context, mouseX, mouseY);
        renderSaveError(context);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (ColorPicker.openPicker != null && ColorPicker.openPicker.open) {
            if (ColorPicker.openPicker.isMouseOver(mouseX, mouseY)) return ColorPicker.openPicker.mouseClicked(mouseX, mouseY, button);
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
            return true;
        }
        if (controls.mouseClicked(mouseX, mouseY, button)) return true;
        if (painting && painter.click(mouseX, mouseY, button)) return true;
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (painting) return true;
        return editingAvailable && ponyCustom.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256 && ColorPicker.openPicker != null && ColorPicker.openPicker.open) {
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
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
                && !(getFocused() instanceof TextFieldWidget) && controls.keyPressed(keyCode)) return true;
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean charTyped(char chr, int modifiers) {
        return painting ? painter.charTyped(chr, modifiers) : super.charTyped(chr, modifiers);
    }

    @Override public boolean mouseScrolled(double x, double y, double amount) {
        if (controls.isOpen()) return true;
        return painting ? painter.scroll(x, y, amount) : super.mouseScrolled(x, y, amount);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (painting && painter.release(mouseX, mouseY, button)) return true;
        if (!painting && editingAvailable && ponyCustom.mouseReleased(mouseX, mouseY, button)) return true;
        if (ColorPicker.openPicker != null && ColorPicker.openPicker.mouseReleased(mouseX, mouseY, button)) return true;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (ColorPicker.openPicker != null && ColorPicker.openPicker.open && button == 0
                && ColorPicker.openPicker.mouseDragged(mouseX, mouseY, button, deltaX, deltaY)) return true;
        if (painting) return painter.drag(mouseX, mouseY, button);
        if (editingAvailable && ponyCustom.mouseDragged(mouseX, mouseY, button, deltaX, deltaY)) return true;
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public void tick() {
        super.tick();
        if (painting) painter.tick();
        for (net.minecraft.client.gui.Element element : children())
            if (element instanceof TextFieldWidget textField) textField.tick();
    }

    @Override
    public void close() {
        if (painting) painter.finish();
        if (editingAvailable && ModelManager.hasPresetChanges() && !editorFinished) {
            confirmingDiscard = true;
            boolean[] handled = {false};
            client.setScreen(new ConfirmScreen(discard -> {
                handled[0] = true;
                confirmingDiscard = false;
                if (discard) finishEditor(false);
                else client.setScreen(this);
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
        cleanupEditor(saved);
        client.setScreen(parent);
    }

    private void cleanupEditor(boolean saved) {
        if (editorFinished) return;
        if (!saved && editingAvailable) ModelManager.discardEditing();
        editorFinished = true;
        if (painter != null) painter.close();
        if (ColorPicker.openPicker != null) {
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
        }
        ponyCustom.onExit();
        ponyCustom.endEditingSession();
        clearChildren();
    }

    @Override
    public void removed() {
        super.removed();
        MagicPreview.stop();
        if (!confirmingDiscard && !editorFinished) cleanupEditor(false);
    }

    private static Text editText(String key) { return Text.translatable("text.magicaland.customize.editor." + key); }

    private void renderSaveError(DrawContext context) {
        if (!saveError) return;
        var lines = textRenderer.wrapLines(editText("save_error"), width - 28);
        int top = height - 12 - lines.size() * textRenderer.fontHeight;
        context.fill(6, top, width - 6, height - 4, 0xEF3B1721);
        for (int i = 0; i < lines.size(); i++)
            context.drawTextWithShadow(textRenderer, lines.get(i), 14, top + 4 + i * textRenderer.fontHeight, 0xFFFFCCCC);
    }
}
