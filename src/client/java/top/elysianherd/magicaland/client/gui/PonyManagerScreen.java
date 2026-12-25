package top.elysianherd.magicaland.client.gui;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.elysianherd.magicaland.client.api.AppearanceAnatomy;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.client.gui.ponycustom.PonyPreviewRenderer;
import top.elysianherd.magicaland.client.gui.ponycustom.PonyStyleThumbnails;
import top.elysianherd.magicaland.client.gui.ponycustom.PreviewCamera;
import top.elysianherd.magicaland.client.gui.ponycustom.PreviewControls;
import top.elysianherd.magicaland.client.gui.ponycustom.PreviewGeometryBounds;
import top.elysianherd.magicaland.client.gui.ponycustom.PreviewLandscape;
import top.elysianherd.magicaland.client.gui.ponymanager.ModelGridWidget;
import top.elysianherd.magicaland.client.gui.ponymanager.ModelGridWidget.ModelEntry;
import top.elysianherd.magicaland.client.gui.ponymanager.PonyManagerLayout;
import top.elysianherd.magicaland.client.gui.widget.CustomButton;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;
import top.elysianherd.magicaland.client.gui.widget.HorizontalTabBar;
import top.elysianherd.magicaland.client.gui.widget.LoadingIndicator;
import top.elysianherd.magicaland.client.gui.widget.ViewCube;
import top.elysianherd.magicaland.client.network.MglSkinClient;
import top.elysianherd.magicaland.client.network.MglSkinClient.RemoteSkin;

public final class PonyManagerScreen extends Screen implements ViewCube.RotationTarget {
    private static final Logger LOGGER = LoggerFactory.getLogger(PonyManagerScreen.class);
    private enum Tab { LOCAL, CLOUD, SHARED }
    private final Screen parent;
    private final PreviewCamera camera = new PreviewCamera();
    private final PreviewControls controls = new PreviewControls();
    private final PresetCloud cloud = new PresetCloud(this::cloudChanged);
    private final String[] selection = {"", "", ""};
    private final double[] scroll = {-1, -1, -1};
    private final HorizontalTabBar tabBar = new HorizontalTabBar(new Component[] {
            text("local"), text("cloud"), text("shared")
    }, Tab.values().length, 0, 24);
    private Tab tab = Tab.LOCAL;
    private PonyManagerLayout layout;
    private PonyPreviewRenderer renderer;
    private PonyCustomScreen outgoingEditor;
    private PreviewCamera.Pose initialPose;
    private long transitionStart;
    private ModelGridWidget grid;
    private LoadingIndicator loadingIndicator;
    private List<ModelEntry> entries = List.of();
    private ModelEntry selected;
    private boolean refreshRequested, draggingPreview, previewError, menuOpen;
    private long lastPreviewFrame;
    private Component error;
    private Rect menu;

    public PonyManagerScreen(Screen parent) {
        super(text("title"));
        this.parent = parent;
    }

    private static String activeName() {
        ModelConfig model = ModelManager.getAppliedModel();
        return model == null ? "" : model.name;
    }

    private boolean shared() { return tab == Tab.SHARED; }
    private void cloudChanged() {
        if (tab != Tab.LOCAL || menuOpen) refreshRequested = true;
    }
    private boolean loginRequired() { return tab == Tab.CLOUD && !MglSkinClient.isLoggedIn(); }
    private String key() { return selection[tab.ordinal()]; }
    private boolean hasPreview() { return selected != null && selected.preview() != null; }
    private void rememberScroll() { if (grid != null) scroll[tab.ordinal()] = grid.getScrollAmount(); }

    @Override
    protected void init() {
        rememberScroll();
        draggingPreview = menuOpen = false;
        layout = PonyManagerLayout.of(width, height);
        Rect tabArea = layout.tabs();
        tabBar.setColumns(Tab.values().length);
        tabBar.setInverted(true);
        tabBar.init(tabArea.x(), tabArea.y(), tabArea.width() / Tab.values().length, tab.ordinal());
        if (renderer == null) renderer = new PonyPreviewRenderer();
        ModelManager.refreshModelList();
        cloud.checkAccount();
        rebuild();
    }

    private void show(Tab next) {
        rememberScroll();
        grid = null;
        tab = next;
        tabBar.setSelected(tab.ordinal());
        error = null;
        menuOpen = false;
        refreshRequested = true;
    }

    private void locate(String name) {
        show(Tab.LOCAL);
        selection[0] = name;
        scroll[0] = -1;
    }

    private void select(String key) {
        selection[tab.ordinal()] = key;
        selected = entries.stream().filter(entry -> entry.key().equals(key)).findFirst().orElse(null);
        previewError = false;
        error = null;
        rebuildControls();
    }

    private void rebuild() {
        rememberScroll();
        grid = null;
        if (loginRequired()) menuOpen = false;
        if (tab == Tab.LOCAL) {
            entries = ModelManager.getAvailableModels().stream().sorted()
                    .map(name -> new ModelEntry(name, ModelManager.getModelPreview(name))).toList();
            if (key().isEmpty()) selection[0] = activeName();
        } else {
            cloud.ensureLoaded(shared());
            entries = cloud.skins(shared()).stream().map(skin -> new ModelEntry(Long.toString(skin.id()),
                    skin.name(), MglSkinClient.parseModel(skin), shared() ? Component.literal(skin.username())
                    : online(skin.isPublic() ? "public" : "private"))).toList();
        }
        selected = entries.stream().filter(entry -> entry.key().equals(key())).findFirst().orElse(null);
        if (selected == null && !entries.isEmpty()) {
            selected = entries.get(0);
            scroll[tab.ordinal()] = -1;
        }
        selection[tab.ordinal()] = selected == null ? "" : selected.key();
        if (!entries.isEmpty() || tab == Tab.LOCAL) {
            grid = new ModelGridWidget(layout.grid(), entries, this::key, this::select,
                    tab == Tab.LOCAL ? this::create : null,
                    tab == Tab.LOCAL ? this::applySelected : this::importSelected);
            if (scroll[tab.ordinal()] >= 0) grid.restoreScrollAmount(scroll[tab.ordinal()]);
            grid.active = tab == Tab.LOCAL || !cloud.busy(shared());
        }
        refreshRequested = previewError = false;
        rebuildControls();
    }

    private <T extends AbstractWidget> T control(T widget) {
        if (menuOpen) addRenderableOnly(widget);
        else addRenderableWidget(widget);
        return widget;
    }

    private CustomButton button(int x, int y, int w, int h, Component label, Runnable action) {
        var button = control(new CustomButton(x, y, w, h, label, false, b -> action.run()));
        if (font.width(label) > w - 10) button.setTooltip(Tooltip.create(label));
        return button;
    }

    private void rebuildControls() {
        setFocused(null);
        clearWidgets();
        button(8, 6, 54, 20, Component.translatable("text.magicaland.config.button.back"), this::onClose);
        if (tab != Tab.LOCAL && !loginRequired()) {
            button(68, 6, 52, 20, online("refresh"), () -> cloud.refresh(shared(), cloud.page()))
                    .active = !cloud.busy(shared());
        }
        if (layout.model().width() >= 170 && layout.model().height() >= 140)
            control(new ViewCube(layout.model().right() - 46, layout.model().y() + 2, 44, 44, this));
        if (grid != null) control(grid);
        loadingIndicator = createLoadingIndicator();
        if (loadingIndicator != null) addRenderableOnly(loadingIndicator);
        if (tab == Tab.LOCAL) localActions();
        else remoteActions();
        if (menuOpen) addMenu();
    }

    private LoadingIndicator createLoadingIndicator() {
        if (tab == Tab.LOCAL || error != null) return null;
        Component status = cloud.status(shared());
        if (!(status.getContents() instanceof TranslatableContents translation)
                || !translation.getKey().equals("text.magicaland.mglskin.loading")) return null;
        Rect area = layout.grid();
        boolean empty = entries.isEmpty();
        int top = empty ? area.y() : area.bottom();
        int bottom = empty ? area.bottom() : layout.actions().y();
        return new LoadingIndicator(area.x(), top, area.width(), bottom - top, empty ? 0xFF39373C : 0xFF28252A);
    }

    private void localActions() {
        Rect row = layout.actions();
        boolean current = key().equals(activeName());
        boolean readable = hasPreview();
        int half = (row.width() - 29) / 2;
        var apply = button(row.x(), row.y(), half, row.height(), text(current ? "applied" : "apply"), this::applySelected);
        apply.active = readable && !current;
        apply.setTooltip(Tooltip.create(text("select_hint")));
        CustomButton edit = button(row.x() + half + 3, row.y(), row.width() - half - 29, row.height(),
                text("edit"), this::editSelected);
        edit.setPrimary(true);
        edit.active = readable;
        more(row, true);
    }

    private void editSelected() {
        var editor = new PonyCustomScreen(this, key(), renderer, camera.pose());
        renderer = null;
        minecraft.setScreen(editor);
    }

    void returnFromEditor(PonyCustomScreen editor) {
        finishTransition();
        outgoingEditor = editor;
        initialPose = editor.previewPose();
        renderer = editor.releaseRenderer();
        if (initialPose != null) camera.manual(initialPose.yaw(), initialPose.pitch());
    }

    private boolean isTransitioning() { return outgoingEditor != null; }

    private PresetEditTransition transitionFrame() {
        if (!isTransitioning()) return null;
        long now = System.nanoTime();
        if (transitionStart == 0) transitionStart = now;
        var frame = PresetEditTransition.at(now - transitionStart, width, outgoingEditor.previewArea(), layout.model(),
                outgoingEditor.panelLeft(), layout.panel().x());
        if (frame.progress() < 1) return frame;
        finishTransition();
        return null;
    }

    private void finishTransition() {
        if (!isTransitioning()) return;
        var editor = outgoingEditor;
        outgoingEditor = null;
        initialPose = null;
        transitionStart = 0;
        editor.releaseEditor();
    }

    private void applySelected() {
        if (tab != Tab.LOCAL || selected == null || key().equals(activeName()) || ModelManager.isEditing()) return;
        if (!ModelManager.loadModel(key())) error = text("unreadable", key());
        else { error = null; refreshRequested = true; }
    }

    private void more(Rect row, boolean available) {
        var extra = button(row.right() - 23, row.y(), 23, row.height(), Component.literal("..."), () -> {
            menuOpen = true;
            rebuildControls();
        });
        extra.active = available;
        extra.setTooltip(Tooltip.create(text("more")));
    }

    private void remoteActions() {
        Rect row = layout.actions();
        if (loginRequired()) {
            var login = button(row.x(), row.y(), row.width(), row.height(), online("login"), cloud::login);
            login.active = !cloud.busy(false);
            login.setPrimary(true);
            return;
        }
        boolean idle = !cloud.busy(shared());
        int left = row.x();
        if (!shared() && cloud.pages() > 1) {
            button(left, row.y(), 19, row.height(), Component.literal("<"), () -> cloud.refresh(false, cloud.page() - 1))
                    .active = idle && cloud.page() > 1;
            button(left + 21, row.y(), 19, row.height(), Component.literal(">"), () -> cloud.refresh(false, cloud.page() + 1))
                    .active = idle && cloud.page() < cloud.pages();
            left += 43;
        }
        int w = row.right() - left - (shared() ? 0 : 26);
        var save = button(left, row.y(), w, row.height(), text("import"), this::importSelected);
        save.setTooltip(Tooltip.create(text("import_hint")));
        save.active = idle && hasPreview();
        save.setPrimary(true);
        if (!shared()) more(row, idle);
    }

    private RemoteSkin selectedSkin() {
        return cloud.skins(shared()).stream().filter(s -> Long.toString(s.id()).equals(key())).findFirst().orElse(null);
    }

    private void addMenu() {
        Rect row = layout.actions();
        int w = Math.min(134, row.width()), count = tab == Tab.LOCAL ? 6 : 2;
        menu = new Rect(row.right() - w, row.y() - count * 21 - 8, w, count * 21 + 5);
        addRenderableOnly((draw, x, y, delta) -> draw.fill(menu.x(), menu.y(), menu.right(), menu.bottom(), 0xFF201D21));
        if (tab == Tab.LOCAL) {
            boolean readable = hasPreview();
            menuItem(0, text("duplicate"), this::duplicate).active = readable;
            menuItem(1, text("rename"), this::rename).active = readable;
            var export = menuItem(2, text("export_pony"), this::exportPony);
            export.active = readable;
            export.setTooltip(Tooltip.create(text("export_pony_hint")));
            menuItem(3, text("import_pony"), this::importPony).setTooltip(Tooltip.create(text("import_pony_hint")));
            menuItem(4, text("upload"), this::upload).active = readable && !cloud.busy(false);
            menuItem(5, text("delete"), this::delete).active = readable && !key().equals(activeName()) && entries.size() > 1;
        } else {
            var skin = selectedSkin();
            menuItem(0, online(skin != null && skin.isPublic() ? "make_private" : "make_public"),
                    () -> confirmVisibility(skin)).active = skin != null;
            menuItem(1, online("account_title"), () -> minecraft.setScreen(new MglSkinAccountScreen(this)));
        }
    }

    private CustomButton menuItem(int index, Component label, Runnable action) {
        var item = addRenderableWidget(new CustomButton(menu.x() + 3, menu.y() + 3 + index * 21, menu.width() - 6, 20,
                label, false, b -> {
                    menuOpen = false;
                    refreshRequested = true;
                    action.run();
                }));
        return item;
    }

    private void prompt(Component title, String initial, Predicate<String> save) {
        minecraft.setScreen(new PresetNameScreen(this, title, initial, name -> {
            if (!save.test(name)) return false;
            locate(name);
            return true;
        }));
    }

    private void create() {
        prompt(text("create_title"), "", name -> ModelManager.addPreset(name, new ModelConfig()));
    }

    private void duplicate() {
        var source = selected.preview();
        String suffix = Component.translatable("text.magicaland.customize.preset.copy_suffix").getString();
        prompt(text("duplicate"), ModelManager.suggestPresetName(key(), suffix), name -> ModelManager.addPreset(name, source));
    }

    private void rename() {
        String target = key();
        prompt(text("rename_title"), target, name -> ModelManager.renamePreset(target, name));
    }

    private void exportPony() {
        minecraft.keyboardHandler.setClipboard(ModelManager.exportModel(selected.preview()));
        error = null;
    }

    private void importPony() {
        var model = ModelManager.parseModel(minecraft.keyboardHandler.getClipboard());
        if (model == null) {
            error = text("clipboard_error");
            return;
        }
        error = null;
        prompt(text("import_pony"), ModelManager.suggestPresetName(model.name, ""),
                name -> ModelManager.addPreset(name, model));
    }

    private void delete() {
        String target = key();
        if (target.equals(activeName())) return;
        minecraft.setScreen(new ConfirmScreen(confirmed -> {
            if (confirmed) {
                if (!activeName().equals(target) && ModelManager.deleteModel(target)) locate(activeName());
                else error = Component.translatable("text.magicaland.customize.preset.operation_error");
            }
            minecraft.setScreen(this);
        }, text("delete_title"), text("delete_confirm", target), text("delete"),
                Component.translatable("text.magicaland.config.button.cancel")));
    }

    private void upload() {
        if (!MglSkinClient.isLoggedIn()) { show(Tab.CLOUD); return; }
        var model = selected.preview();
        minecraft.setScreen(new ConfirmScreen(confirmed -> {
            if (confirmed) {
                cloud.upload(model);
                show(Tab.CLOUD);
            }
            minecraft.setScreen(this);
        }, text("upload_confirm", model.name), online("upload_private_hint"), online("upload"),
                Component.translatable("text.magicaland.config.button.cancel")));
    }

    private void confirmVisibility(RemoteSkin skin) {
        if (skin == null) return;
        minecraft.setScreen(new ConfirmScreen(confirmed -> {
            if (confirmed) cloud.changeVisibility(skin);
            minecraft.setScreen(this);
        }, online(skin.isPublic() ? "make_private" : "make_public"),
                text(skin.isPublic() ? "hide_confirm" : "share_confirm", skin.name())));
    }

    private void importSelected() {
        if (tab == Tab.LOCAL || cloud.busy(shared())) return;
        var skin = selectedSkin();
        if (skin != null) prompt(online("import_title"), ModelManager.suggestPresetName(skin.name(), ""),
                name -> ModelManager.importModel(name, skin.data()));
    }

    @Override public void tick() {
        super.tick();
        cloud.checkAccount();
    }

    @Override
    public void render(GuiGraphics draw, int mouseX, int mouseY, float delta) {
        if (refreshRequested) rebuild();
        var frame = transitionFrame();
        renderBackground(draw, mouseX, mouseY, delta);
        Rect view = layout.preview();
        draw.drawString(font, title, width - 8 - font.width(title), 12, 0xFFFFFFFF);
        var model = selected == null ? ModelManager.getAppliedModel() : selected.preview();
        if (model != null && !previewError) renderPreview(draw, model, mouseX, mouseY, delta, frame);
        if (frame != null) {
            renderTransition(draw, frame, delta);
            return;
        }
        if (previewError || model == null) {
            PreviewLandscape.drawFrame(draw, layout.model());
            draw.drawCenteredString(font, font.plainSubstrByWidth(
                    text("preview_error").getString(), view.width() - 12), view.x() + view.width() / 2,
                    view.y() + view.height() / 2, 0xFFFFBBBB);
        } else {
            String caption = font.plainSubstrByWidth(model.name, view.width() - 16);
            int x = view.x() + (view.width() - font.width(caption)) / 2;
            draw.fill(x - 4, view.bottom() - 19, x + font.width(caption) + 4, view.bottom() - 5, 0xBD19171B);
            draw.drawString(font, caption, x, view.bottom() - 16, 0xFFFFFFFF);
        }
        renderPanel(draw, mouseX, mouseY);
        for (var widget : renderables) widget.render(draw, mouseX, mouseY, delta);
    }

    private void renderTransition(GuiGraphics draw, PresetEditTransition frame, float delta) {
        var matrices = draw.pose();
        matrices.pushPose();
        try {
            matrices.translate(frame.offsetX(), 0, 0);
            if (frame.outgoing()) outgoingEditor.renderOutgoingPanel(draw, delta);
            else renderOutgoingPanel(draw, delta);
        } finally {
            matrices.popPose();
        }
        outgoingEditor.renderTransitionControls(draw, frame.model(), delta);
        for (var child : children()) {
            if (child instanceof AbstractWidget widget && widget.getY() < 31)
                widget.render(draw, -1, -1, delta);
        }
    }

    PonyManagerLayout layout() { return layout; }

    private void renderPanel(GuiGraphics draw, int mouseX, int mouseY) {
        Rect panel = layout.panel();
        EditorStyle.frame(draw, panel.x(), panel.y(), panel.width(), panel.height(), EditorStyle.PANEL_COLOR);
        tabBar.setSelected(tab.ordinal());
        tabBar.render(draw, mouseX, mouseY, !menuOpen);
        renderInfo(draw, mouseX, mouseY);
    }

    void renderOutgoingPanel(GuiGraphics draw, float delta) {
        Rect panel = layout.panel();
        renderPanel(draw, -1, -1);
        for (var child : children()) {
            if (child instanceof AbstractWidget widget && panel.contains(widget.getX(), widget.getY()))
                widget.render(draw, -1, -1, delta);
        }
    }

    private void renderInfo(GuiGraphics draw, int mouseX, int mouseY) {
        if (loadingIndicator != null) return;
        Rect area = layout.grid(), row = layout.actions();
        int y = row.y() - 13;
        boolean hovered = !menuOpen && mouseY >= y - 2 && mouseY < row.y() && mouseX >= row.x() && mouseX < row.right();
        Component message = error != null ? error : tab == Tab.LOCAL ? Component.empty() : cloud.status(shared());
        if (entries.isEmpty()) {
            Component hint = !message.getString().isEmpty() ? message : loginRequired() ? online("cloud_login_hint")
                    : tab == Tab.LOCAL ? text("empty") : online(shared() ? "empty" : "cloud_empty");
            var lines = font.split(hint, area.width() - 14);
            int top = area.y() + (area.height() - lines.size() * 11) / 2;
            for (int i = 0; i < lines.size(); i++) {
                var line = lines.get(i);
                draw.drawString(font, line, area.x() + (area.width() - font.width(line)) / 2,
                        top + i * 11, 0xFF39373C, false);
            }
            return;
        }
        if (!message.getString().isEmpty()) {
            draw.drawString(font, font.plainSubstrByWidth(message.getString(), row.width()), row.x(), y,
                    error == null ? 0xFF28252A : 0xFF8D1C18, false);
            if (hovered) setTooltipForNextRenderPass(message);
            return;
        }
        if (selected == null) return;
        Component detail = switch (tab) {
            case LOCAL -> text(key().equals(activeName()) ? "current" : "preview");
            case CLOUD -> cloud.pages() > 1 ? online("page", cloud.page(), cloud.pages()) : selected.badge();
            case SHARED -> selected.badge();
        };
        if (selected.preview() == null) detail = online("invalid");
        String label = font.plainSubstrByWidth(detail.getString(), row.width() / 2);
        int right = row.right() - font.width(label);
        draw.drawString(font, label, right, y, 0xFF414045, false);
        draw.drawString(font, font.plainSubstrByWidth(selected.name(), right - row.x() - 6),
                row.x(), y, 0xFF211E24, false);
        if (hovered) setTooltipForNextRenderPass(Component.literal(selected.name()).append(" · ").append(detail));
    }

    private void renderPreview(GuiGraphics context, ModelConfig model, int mouseX, int mouseY, float delta,
            PresetEditTransition frame) {
        try {
            ModelConfig config = AppearanceAnatomy.apply(minecraft.player == null ? null : minecraft.player.getUUID(), model);
            var box = PreviewGeometryBounds.framingBounds(config, null);
            Rect area = layout.model();
            long now = System.nanoTime();
            double seconds = lastPreviewFrame == 0 ? 1.0 / 60 : (now - lastPreviewFrame) / 1.0e9;
            lastPreviewFrame = now;
            var pose = camera.update(new PreviewCamera.Box(box.minX(), box.minY(), box.minZ(),
                    box.maxX(), box.maxY(), box.maxZ()), area.width(), area.height(), seconds, false, controls.perspective());
            if (frame != null) {
                area = frame.model();
                pose = frame.fit(initialPose, pose);
            }
            renderer.renderEditor(context, config, area, pose, now, delta, mouseX, mouseY, controls);
        } catch (RuntimeException failure) {
            previewError = true;
            LOGGER.warn("Unable to render preset preview", failure);
        }
    }

    @Override public float getPreviewYaw() { return camera.pose() == null ? 155 : camera.pose().yaw(); }
    @Override public float getPreviewPitch() { return camera.pose() == null ? -10 : camera.pose().pitch(); }
    @Override public boolean isPreviewActive() { return !previewError && !menuOpen && !isTransitioning(); }
    @Override public boolean orbitCamera() { return true; }
    @Override public void setPreviewRotation(float yaw, float pitch) { camera.manual(yaw, pitch); }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (isTransitioning()) {
            if (key == GLFW.GLFW_KEY_ESCAPE) onClose();
            return true;
        }
        if (refreshRequested) rebuild();
        if (key == GLFW.GLFW_KEY_ESCAPE && menuOpen) {
            menuOpen = false;
            rebuildControls();
            return true;
        }
        boolean wasGrid = grid != null && getFocused() == grid;
        boolean handled = super.keyPressed(key, scan, modifiers);
        if (handled && minecraft.screen == this) {
            if (menuOpen) focusMenu();
            else if (wasGrid && grid != null && getFocused() == null) setFocused(grid);
        }
        return handled;
    }

    private void focusMenu() {
        if (getFocused() != null && children().contains(getFocused())) return;
        for (var child : children()) {
            if (child instanceof AbstractWidget widget && widget.active) {
                setFocused(widget);
                return;
            }
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (isTransitioning() && y >= 31) return true;
        if (refreshRequested) rebuild();
        if (menuOpen && !menu.contains(x, y)) {
            menuOpen = false;
            rebuildControls();
            return true;
        }
        if (tabBar.mouseClicked(x, y, button, !menuOpen,
                index -> show(Tab.values()[index]))) return true;
        if (super.mouseClicked(x, y, button)) {
            if (menuOpen) focusMenu();
            return true;
        }
        if (!isPreviewActive() || !layout.model().contains(x, y)) return false;
        if (button == 1) { camera.angle(155, -10); return true; }
        if (button != 0) return false;
        setFocused(null);
        draggingPreview = true;
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (isTransitioning()) return true;
        if (button == 0 && draggingPreview) {
            setPreviewRotation(getPreviewYaw() + (float) dx * .5f, getPreviewPitch() - (float) dy * .5f);
            return true;
        }
        return super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (isTransitioning()) return true;
        boolean handled = button == 0 && draggingPreview;
        if (button == 0) draggingPreview = false;
        var focused = getFocused();
        if (focused != null && !focused.isMouseOver(x, y)) handled |= focused.mouseReleased(x, y, button);
        return super.mouseReleased(x, y, button) || handled;
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double amount) {
        return isTransitioning() || super.mouseScrolled(x, y, horizontal, amount);
    }

    @Override public void resize(Minecraft minecraft, int width, int height) {
        finishTransition();
        super.resize(minecraft, width, height);
    }

    @Override public void onClose() { minecraft.setScreen(parent); }

    @Override
    public void removed() {
        super.removed();
        finishTransition();
        rememberScroll();
        // 预览资源随渲染器在预设库和编辑器之间交接。
        if (renderer != null) {
            renderer.close();
            renderer = null;
            PonyStyleThumbnails.clearModels();
            PreviewLandscape.clear();
        }
        grid = null;
        lastPreviewFrame = 0;
        camera.reset();
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("text.magicaland.pony_manager." + key, args);
    }

    private static Component online(String key, Object... args) {
        return Component.translatable("text.magicaland.mglskin." + key, args);
    }
}
