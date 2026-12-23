package top.elysianherd.magicaland.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.elysianherd.magicaland.client.api.AppearanceAnatomy;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.config.style.PonyStylePart;
import top.elysianherd.magicaland.client.gui.ponycustom.*;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.client.gui.widget.EditorStyle;
import top.elysianherd.magicaland.client.gui.widget.Toggle;
import java.util.Map;
import top.elysianherd.magicaland.client.gui.widget.SettingsList;
import top.elysianherd.magicaland.client.gui.widget.ViewCube;

public class PonyCustom implements ViewCube.RotationTarget {
    private static final Logger LOGGER = LoggerFactory.getLogger(PonyCustom.class);
    private final PonyCustomPage[] pages = {
            new ModelPage(), new MainPage(), new ManePage(), new FacePage(), new BodyPage(), new CutieMarkPage()
    };
    private final double[] scrollPositions = new double[pages.length];
    private CustomizationList listWidget;
    private PonyCustomPageContext pageContext;
    private CustomizationLayout layout;
    private final AppearanceTab[] tabs = new AppearanceTab[AppearanceTab.Icon.values().length];
    private long openedAtMs;
    private ViewCube viewCube;
    private PonyManagerScreen library;
    private PreviewCamera.Pose initialPose;
    private PreviewCamera.Pose renderedPose;
    private Rect renderedModel;
    private long transitionStart;
    private int selectedPage = PonyCustomPageContext.Page.BODY.ordinal();
    private boolean refreshRequested;
    private PonyCustomPageContext.Page managementReturnPage = PonyCustomPageContext.Page.BODY;
    private PonyPreviewRenderer ponyRenderer;
    private float previewYaw = 155.0f;
    private float previewPitch = -10.0f;
    private boolean isDraggingModel;
    private final PreviewCamera camera = new PreviewCamera();
    private final PreviewControls controls = new PreviewControls();

    public PreviewControls controls() { return controls; }
    @Override public boolean orbitCamera() { return true; }
    private PonyStylePart focusedPart;
    private Boolean focusedMarkSide;
    private boolean focusedSatchel;
    private boolean automaticFocus = true;
    private boolean snapCamera;
    private long lastPreviewFrame;
    private Map<Toggle.AnimationId, Float> toggleAnimations = Map.of();
    private float focusToggleAnimation = -1;
    private Toggle focusToggle;
    private int builtPage = -1;

    public void onEnter() {
        openedAtMs = Util.getMillis();
        selectedPage = PonyCustomPageContext.Page.BODY.ordinal();
        toggleAnimations = Map.of();
        focusToggleAnimation = -1;
        focusToggle = null;
        builtPage = -1;
        refreshRequested = false;
        managementReturnPage = PonyCustomPageContext.Page.BODY;
        isDraggingModel = false;
        focusedPart = null;
        focusedMarkSide = null;
        focusedSatchel = false;
        camera.reset();
        renderedPose = null;
        renderedModel = null;
        lastPreviewFrame = 0;
        resetCameraAngle();
        java.util.Arrays.fill(scrollPositions, 0);
        for (PonyCustomPage page : pages) page.onEnter();
    }

    void enterFromLibrary(PonyManagerScreen library, PonyPreviewRenderer renderer, PreviewCamera.Pose pose) {
        this.library = library;
        ponyRenderer = renderer;
        initialPose = pose;
        renderedPose = pose;
        renderedModel = library.layout().model();
        if (pose != null) setPreviewRotation(pose.yaw(), pose.pitch());
    }

    boolean isTransitioning() { return library != null; }

    CustomizationLayout layout() { return layout; }
    Rect previewArea() { return renderedModel == null ? layout.model() : renderedModel; }
    PreviewCamera.Pose previewPose() { return renderedPose; }

    PonyPreviewRenderer releaseRenderer() {
        finishTransition();
        var renderer = ponyRenderer;
        ponyRenderer = null;
        return renderer;
    }

    void finishTransition() {
        if (library == null) return;
        library = null;
        initialPose = null;
        PonyStyleThumbnails.clearModels();
    }

    private PresetEditTransition transitionFrame() {
        if (library == null) return null;
        long now = System.nanoTime();
        if (transitionStart == 0) transitionStart = now;
        var frame = PresetEditTransition.at(now - transitionStart, library.width, library.layout(), layout);
        if (frame.progress() < 1) return frame;
        finishTransition();
        return null;
    }

    public void onExit() {
        finishTransition();
        refreshRequested = false;
        isDraggingModel = false;
        currentPage().onLeave();
        if (ponyRenderer != null) {
            PonyStyleThumbnails.clear();
            PreviewLandscape.clear();
            ponyRenderer.close();
            ponyRenderer = null;
        }
    }

    public boolean mouseClicked(double x, double y, int button) {
        if (currentPage().isEditingPreset() || layout == null || !isPreviewActive()
                || !layout.model().contains(x, y)) return false;
        if (button == 1) {
            resetCameraAngle();
            return true;
        }
        isDraggingModel = button == 0;
        return isDraggingModel;
    }

    public boolean mouseReleased(double x, double y, int button) {
        boolean dragging = isDraggingModel;
        if (button == 0) isDraggingModel = false;
        return dragging;
    }

    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (button != 0 || !isDraggingModel) return false;
        setPreviewRotation(previewYaw + (float) dx * 0.5f, previewPitch - (float) dy * 0.5f);
        return true;
    }

    public boolean keyPressed(int key) {
        return currentPage().keyPressed(key);
    }

    public boolean hasPendingTextEdit() { return currentPage().isEditingPreset(); }

    public void endEditingSession() {
        for (PonyCustomPage page : pages) if (page instanceof CutieMarkPage marks) marks.releaseSession();
        listWidget = null;
        pageContext = null;
        layout = null;
        toggleAnimations = Map.of();
        focusToggleAnimation = -1;
        focusToggle = null;
        builtPage = -1;
    }

    @Override public float getPreviewYaw() { return previewYaw; }
    @Override public float getPreviewPitch() { return previewPitch; }
    @Override public void setPreviewRotation(float yaw, float pitch) {
        previewYaw = yaw;
        previewPitch = Math.max(-80, Math.min(80, pitch));
        camera.manual(previewYaw, previewPitch);
    }
    @Override public boolean isPreviewActive() { return ModelManager.getActiveModel() != null; }

    public void init(PonyCustomScreen screen, int x, int y, int width, int height) {
        if (builtPage == selectedPage && listWidget != null) {
            toggleAnimations = listWidget.captureToggleAnimations();
            if (focusToggle != null) focusToggleAnimation = focusToggle.animationPosition();
        } else {
            toggleAnimations = Map.of();
        }
        builtPage = selectedPage;
        isDraggingModel = false;
        layout = CustomizationLayout.of(x, y, width, height);
        initRenderer();
        Rect details = layout.details();
        pageContext = new PonyCustomPageContext(screen, details.x(), details.y(), details.width(), details.height(),
                this::switchPage, () -> refreshRequested = true, this::focusPart, () -> {
                    scrollPositions[selectedPage] = 0;
                    if (listWidget != null) listWidget.restoreScrollAmount(0);
                }, this::focusCutieMark);
        listWidget = new CustomizationList(Minecraft.getInstance(), details);
        listWidget.setToggleAnimations(toggleAnimations);
        currentPage().build(pageContext, listWidget);
        listWidget.restoreScrollAmount(scrollPositions[selectedPage]);
        screen.addPanelElement(listWidget);
        for (AppearanceTab.Icon icon : AppearanceTab.Icon.values()) {
            AppearanceTab tab = new AppearanceTab(layout.tab(icon.ordinal()), icon,
                    icon.page.ordinal() == selectedPage, openedAtMs, () -> switchPage(icon.page, 0));
            tab.active = !currentPage().isEditingPreset();
            tabs[icon.ordinal()] = screen.addPanelElement(tab);
        }
        buildPreviewControls(screen);
    }

    private void buildPreviewControls(PonyCustomScreen screen) {
        Rect panel = layout.preview();
        int x = panel.x() + 5;
        int y = panel.y() + 5;
        int width = panel.width() - 10;
        Toggle focus = new Toggle(x, y, width, 20, tr("preview.auto_focus"),
                automaticFocus, button -> {
                    automaticFocus = button.getState();
                    resetCameraAngle();
                    snapCamera = !automaticFocus;
                    pageContext.refreshKeepingScroll();
                });
        if (focusToggleAnimation >= 0) focus.restoreAnimationPosition(focusToggleAnimation);
        focusToggle = screen.addPanelElement(focus);
        viewCube = null;
        if (!automaticFocus && layout.model().width() >= 170 && layout.model().height() >= 140) {
            viewCube = screen.addPanelElement(new ViewCube(layout.model().right() - 46, layout.model().y() + 2, 44, 44, this));
        }
    }

    private void applyPendingRefresh() {
        if (!refreshRequested) return;
        refreshRequested = false;
        scrollPositions[selectedPage] = listWidget.getScrollAmount();
        toggleAnimations = listWidget.captureToggleAnimations();
        if (focusToggle != null) focusToggleAnimation = focusToggle.animationPosition();
        int focusedIndex = listWidget.children().indexOf(listWidget.getFocused());
        pageContext.reinit();
        if (!currentPage().isEditingPreset() && focusedIndex >= 0 && focusedIndex < listWidget.children().size()) {
            SettingsList.Entry entry = listWidget.children().get(focusedIndex);
            if (!entry.isInteractive()) return;
            listWidget.setFocused(entry);
            entry.setFocused(entry.widget);
            pageContext.getScreen().setFocused(listWidget);
            listWidget.restoreScrollAmount(scrollPositions[selectedPage]);
        }
    }

    private void switchPage(PonyCustomPageContext.Page page, int direction) {
        if (page == PonyCustomPageContext.Page.MAIN) page = managementReturnPage;
        if (pageContext == null || page.ordinal() == selectedPage) return;
        if (page == PonyCustomPageContext.Page.MODEL) managementReturnPage = PonyCustomPageContext.Page.values()[selectedPage];
        currentPage().onLeave();
        scrollPositions[selectedPage] = listWidget.getScrollAmount();
        selectedPage = page.ordinal();
        toggleAnimations = Map.of();
        if (page == PonyCustomPageContext.Page.FACE) focusPart(PonyStylePart.EYE);
        else if (page == PonyCustomPageContext.Page.MANE) focusPart(((ManePage) currentPage()).selectedStylePart());
        else focusPart(null);
        refreshRequested = false;
        pageContext.reinit();
    }

    private PonyCustomPage currentPage() { return pages[selectedPage]; }
    private static Component tr(String key) { return Component.translatable("text.magicaland.customize." + key); }

    private void focusPart(PonyStylePart part) {
        if (focusedPart == part && focusedMarkSide == null) return;
        focusedPart = part;
        focusedMarkSide = null;
        if (automaticFocus) resetCameraAngle();
    }

    private void focusCutieMark(boolean left) {
        if (focusedMarkSide != null && focusedMarkSide == left) return;
        focusedPart = null;
        focusedMarkSide = left;
        if (automaticFocus) resetCameraAngle();
    }

    private void resetCameraAngle() {
        float yaw = 155, pitch = -10;
        if (automaticFocus && focusedSatchel) {
            yaw = 108;
            pitch = -10;
        } else if (automaticFocus && focusedMarkSide != null) {
            yaw = focusedMarkSide ? 75 : 285;
            pitch = 5;
        } else if (automaticFocus && focusedPart != null) {
            yaw = switch (focusedPart) { case FRONT_MANE -> 155; case EYE -> 145; case BACK_MANE -> 25; case TAIL -> 35; };
            pitch = focusedPart == PonyStylePart.TAIL ? 10 : focusedPart == PonyStylePart.BACK_MANE ? 6 : -8;
        }
        camera.angle(yaw, pitch);
        if (camera.pose() == null) { previewYaw = yaw; previewPitch = pitch; }
    }

    public void render(GuiGraphics context, int x, int y, int width, int height, int mouseX, int mouseY,
            float delta, float alpha) {
        if (layout == null) return;
        applyPendingRefresh();
        var frame = transitionFrame();
        if (frame != null) {
            renderPreview(context, delta, mouseX, mouseY, frame);
            renderTransition(context, frame, delta, alpha);
            return;
        }
        // 挑染预览使用列表滚动后这一帧悬停的编号。
        boolean mane = currentPage() instanceof ManePage;
        if (!mane) renderPreview(context, delta, mouseX, mouseY, null);
        renderDetails(context, mouseX, mouseY, delta, alpha);
        if (mane) renderPreview(context, delta, mouseX, mouseY, null);
        focusToggle.render(context, mouseX, mouseY, delta);
        if (viewCube != null) viewCube.render(context, mouseX, mouseY, delta);
        if (!controls.isOpen()) listWidget.renderSwatchOverlay(context, mouseX, mouseY);
    }

    private void renderDetails(GuiGraphics context, int mouseX, int mouseY, float delta, float alpha) {
        Rect panel = layout.details();
        EditorStyle.frame(context, panel.x(), panel.y(), panel.width(), panel.height(), EditorStyle.PANEL_COLOR);
        currentPage().render(pageContext, context, mouseX, mouseY, delta, alpha);
        listWidget.render(context, currentPage() instanceof ManePage && controls.isOpen() ? -1 : mouseX, mouseY, delta);
        for (var tab : tabs) tab.render(context, mouseX, mouseY, delta);
        scrollPositions[selectedPage] = listWidget.getScrollAmount();
    }

    void renderOutgoingPanel(GuiGraphics context, float delta) {
        renderDetails(context, -1, -1, delta, 1);
    }

    void renderPaintingReturn(GuiGraphics context, PaintingTransition frame, PreviewCamera.Pose from, float delta) {
        renderPreview(context, delta, -1, -1, null, frame, from);
        if (frame.model().y() > layout.preview().y()) renderTransitionControls(context, frame.model(), delta);
    }

    private void renderTransition(GuiGraphics context, PresetEditTransition frame, float delta, float alpha) {
        var matrices = context.pose();
        matrices.pushPose();
        try {
            matrices.translate(frame.offsetX(), 0, 0);
            if (frame.outgoing()) library.renderOutgoingPanel(context, delta);
            else renderDetails(context, -1, -1, delta, alpha);
        } finally {
            matrices.popPose();
        }
        renderTransitionControls(context, frame.model(), delta);
    }

    void renderTransitionControls(GuiGraphics context, Rect model, float delta) {
        Rect preview = layout.preview();
        context.enableScissor(preview.x(), preview.y(), preview.right(), model.y());
        var matrices = context.pose();
        matrices.pushPose();
        try {
            matrices.translate(0, model.y() - layout.model().y(), 0);
            focusToggle.render(context, -1, -1, delta);
        } finally {
            matrices.popPose();
            context.disableScissor();
        }
    }

    private void renderPreview(GuiGraphics context, float delta, int mouseX, int mouseY, PresetEditTransition frame) {
        renderPreview(context, delta, mouseX, mouseY, frame, null, null);
    }

    private void renderPreview(GuiGraphics context, float delta, int mouseX, int mouseY, PresetEditTransition frame,
            PaintingTransition paintingFrame, PreviewCamera.Pose paintingFrom) {
        ModelConfig config = ModelManager.getActiveModel();
        if (config == null || ponyRenderer == null) return;
        var player = Minecraft.getInstance().player;
        config = AppearanceAnatomy.apply(player == null ? null : player.getUUID(), config);
        if (currentPage() instanceof ManePage mane) config = mane.previewConfig(config);
        Rect area = layout.model();
        try {
            long now = System.nanoTime();
            ItemStack satchel = currentPage() instanceof BodyPage body ? body.satchelPreview(config, now) : ItemStack.EMPTY;
            boolean focusBag = automaticFocus && !satchel.isEmpty();
            if (focusedSatchel != focusBag) {
                focusedSatchel = focusBag;
                if (automaticFocus) resetCameraAngle();
            }
            var box = focusedSatchel ? BodyPage.SATCHEL_BOUNDS
                    : automaticFocus && focusedMarkSide != null ? PreviewGeometryBounds.cutieMarkFramingBounds(config)
                    : PreviewGeometryBounds.framingBounds(config, automaticFocus ? focusedPart : null);
            if (config.showWings && WingColorControls.previewOpen()) {
                box = box.union(new PreviewGeometryBounds.Bounds(-1.26f, .75f, -.35f, 1.26f, 1.6f, .42f));
            }
            box = MagicPreview.frame(box, config.showHorn);
            double seconds = lastPreviewFrame == 0 ? 1.0 / 60 : (now - lastPreviewFrame) / 1.0e9;
            lastPreviewFrame = now;
            PreviewCamera.Pose pose = camera.update(new PreviewCamera.Box(box.minX(), box.minY(), box.minZ(),
                    box.maxX(), box.maxY(), box.maxZ()), area.width(), area.height(), seconds, snapCamera, controls.perspective());
            snapCamera = false;
            previewYaw = pose.yaw(); previewPitch = pose.pitch();
            if (frame != null) {
                area = frame.model();
                pose = frame.fit(initialPose, pose);
            }
            if (paintingFrame != null) {
                area = paintingFrame.model();
                pose = paintingFrame.fit(paintingFrom, pose);
            }
            ponyRenderer.renderCustomization(context, config, area, pose, now, delta, mouseX, mouseY, controls, satchel);
            renderedModel = area;
            renderedPose = pose;
        } catch (Exception e) {
            LOGGER.warn("Failed to render pony customization preview", e);
        }
    }

    private void initRenderer() {
        if (ponyRenderer == null) ponyRenderer = new PonyPreviewRenderer();
    }
}
