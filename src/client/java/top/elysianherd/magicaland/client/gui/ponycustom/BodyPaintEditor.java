package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import top.elysianherd.magicaland.bodypaint.BodyPaintData;
import top.elysianherd.magicaland.client.api.AppearanceAnatomy;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.gui.ponycustom.BodyPaintTools.Tool;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.client.render.BodyColorRamp;
import top.elysianherd.magicaland.client.render.BodyTintTextures;

public final class BodyPaintEditor implements BodyPaintTools.Actions, AutoCloseable {
    private enum Gesture { NONE, INK, ROTATE, PAN }
    private final PonyPreviewRenderer renderer = new PonyPreviewRenderer();
    private final PaintPicking picking = new PaintPicking();
    private final PreviewControls controls;
    private final BodyPaintTools tools;
    private final PreviewCamera camera = new PreviewCamera();
    private final ModelConfig model;
    private final long frozenTime = System.nanoTime();
    private final Deque<String> undo = new ArrayDeque<>(), redo = new ArrayDeque<>();
    private Rect area, renderedArea;
    private PreviewCamera.Pose renderedPose;
    private Gesture gesture = Gesture.NONE;
    private int pointer = -1;
    private float zoom, panX, panY, yaw, pitch;
    private double lastX, lastY;
    private String strokeStart, bone;
    private int[] pixels;
    private boolean pending;
    private long warnUntil;

    public BodyPaintEditor(ModelConfig model, PreviewControls controls, int width, int height) {
        this.model = model;
        this.controls = controls;
        tools = new BodyPaintTools(width, height, this);
        pixels = BodyPaintData.decode(model.bodyPaint);
        renderer.setPaintObserver(picking);
        resetView();
        resize(width, height);
    }

    public boolean edits(ModelConfig current) { return model == current; }
    public Rect canvasArea() { return area; }
    public Rect previewArea() { return renderedArea == null ? area : renderedArea; }
    public PreviewCamera.Pose previewPose() { return renderedPose; }

    public void renderTools(DrawContext context, float delta) { tools.render(context, -1, -1, delta); }

    public void resize(int width, int height) {
        finish();
        int left = 38, top = 30, margin = 8;
        area = new Rect(left, top, width - left - margin, height - top - margin).inset(CustomizationLayout.PREVIEW_BORDER);
        renderedArea = null;
        tools.resize(width, height);
        picking.clear();
    }

    @Override public void resetView() {
        zoom = 1;
        panX = panY = 0;
        yaw = 116;
        pitch = -9;
        picking.clear();
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        flush();
        var client = MinecraftClient.getInstance();
        var config = previewConfig();
        var pose = fitPose(config);
        picking.begin(area, pose, controls.perspective());
        boolean hover = gesture == Gesture.NONE && !tools.blocks(mouseX, mouseY) && !controls.isOpen()
                && area.contains(mouseX, mouseY);
        var window = client.getWindow();
        double pointerX = client.mouse.getX() * window.getScaledWidth() / window.getWidth();
        double pointerY = client.mouse.getY() * window.getScaledHeight() / window.getHeight();
        renderPreview(context, config, area, pose, mouseX, mouseY, () -> {
            PaintPicking.Hit hit = hover ? picking.pick(pointerX, pointerY) : null;
            picking.overlay(hit, tools);
        });
        if (System.nanoTime() < warnUntil) {
            context.drawCenteredTextWithShadow(client.textRenderer, message("limit"), area.x() + area.width() / 2,
                    area.bottom() - 18, 0xffffaa99);
        } else if (hover) {
            var hit = picking.pick(pointerX, pointerY);
            if (hit != null && tools.protectMark() && hit.surface().isMark(hit.x(), hit.y()))
                context.drawCenteredTextWithShadow(client.textRenderer, message("protected"),
                        area.x() + area.width() / 2, area.bottom() - 18, 0xffffe19c);
        }
        tools.render(context, mouseX, mouseY, delta);
    }

    public void renderTransition(DrawContext context, PaintingTransition frame, PreviewCamera.Pose from) {
        flush();
        picking.clear();
        var config = previewConfig();
        renderPreview(context, config, frame.model(), frame.fit(from, fitPose(config)), -1, -1, () -> {});
    }

    private ModelConfig previewConfig() {
        var player = MinecraftClient.getInstance().player;
        return AppearanceAnatomy.apply(player == null ? null : player.getUuid(), model);
    }

    private PreviewCamera.Pose fitPose(ModelConfig config) {
        var box = PreviewGeometryBounds.framingBounds(config, null);
        camera.angle(yaw, pitch);
        var fit = camera.update(new PreviewCamera.Box(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(),
                box.maxZ()), area.width(), area.height(), 0, true, controls.perspective());
        return new PreviewCamera.Pose(fit.x(), fit.y(), fit.z(), fit.yaw(), fit.pitch(), fit.scale() * zoom, panX, panY);
    }

    private void renderPreview(DrawContext context, ModelConfig config, Rect viewport, PreviewCamera.Pose pose,
            int mouseX, int mouseY, Runnable overlay) {
        renderer.setPaintVisibility(tools.hideMane(), tools.hideWings());
        renderer.renderEditor(context, config, viewport, pose, frozenTime, 0, mouseX, mouseY, controls, overlay);
        renderedArea = viewport;
        renderedPose = pose;
    }

    public boolean click(double x, double y, int button) {
        if (gesture != Gesture.NONE || tools.mouseClicked(x, y, button)) return true;
        if (!area.contains(x, y) || button > 2) return false;
        if (button == 1) gesture = Gesture.ROTATE;
        else if (button == 2 || Screen.hasShiftDown()) gesture = Gesture.PAN;
        else if (tools.tool() == Tool.SAMPLE || Screen.hasAltDown()) {
            var hit = picking.pick(x, y);
            if (hit != null) {
                int pigment = pixels[hit.index()];
                int mark = hit.surface().markIndex(hit.x(), hit.y());
                if (pigment == 0 && mark >= 0) pigment = model.cutieMarkPixels(hit.bone().startsWith("L"))[mark];
                tools.setColor(pigment == 0 ? BodyColorRamp.rgb(BodyTintTextures.colorForBone(model, hit.bone())) : pigment);
            }
            return true;
        } else {
            gesture = Gesture.INK;
            strokeStart = model.bodyPaint;
            bone = null;
            stamp(x, y);
        }
        pointer = button;
        lastX = x;
        lastY = y;
        return true;
    }

    public boolean drag(double x, double y, int button) {
        if (tools.mouseDragged(x, y, button)) return true;
        if (button != pointer) return false;
        double dx = x - lastX, dy = y - lastY;
        switch (gesture) {
            case ROTATE -> {
                yaw = PreviewCamera.wrap(yaw + (float) dx * .7f);
                pitch = Math.max(-80, Math.min(80, pitch - (float) dy * .7f));
            }
            case PAN -> { panX += (float) dx; panY += (float) dy; }
            case INK -> {
                int n = Math.min(1024, (int) Math.ceil(Math.hypot(dx, dy) * 2));
                for (int i = 1; i <= n; i++) stamp(lastX + dx * i / n, lastY + dy * i / n);
            }
            default -> { return false; }
        }
        lastX = x;
        lastY = y;
        return true;
    }

    public boolean release(double x, double y, int button) {
        tools.mouseReleased();
        if (button != pointer) return false;
        if (gesture == Gesture.INK) drag(x, y, button);
        finish();
        return true;
    }

    public void finish() {
        if (gesture == Gesture.INK) {
            flush();
            if (!Objects.equals(strokeStart, model.bodyPaint)) {
                if (undo.size() >= 96) undo.removeFirst();
                undo.addLast(strokeStart);
                redo.clear();
            }
        }
        gesture = Gesture.NONE;
        pointer = -1;
    }

    public void leave() {
        finish();
        tools.mouseReleased();
        tools.closePopup();
        picking.clear();
    }

    public boolean scroll(double x, double y, double amount) {
        if (gesture != Gesture.NONE || !area.contains(x, y) || controls.isOpen() || tools.blocks(x, y)) return false;
        float previous = zoom;
        zoom = Math.max(.5f, Math.min(9f, zoom * (float) Math.pow(1.17, amount)));
        float dx = (float) x - area.x() - area.width() / 2f;
        float dy = (float) y - area.y() - area.height() / 2f;
        panX = dx + (panX - dx) * zoom / previous;
        panY = dy + (panY - dy) * zoom / previous;
        return true;
    }

    private void stamp(double x, double y) {
        if (!area.contains(x, y)) return;
        var hit = picking.pick(x, y);
        if (hit == null) return;
        var surface = hit.surface();
        if (tools.protectMark() && surface.isMark(hit.x(), hit.y())) return;
        if (bone == null) bone = hit.bone();
        if (tools.lockPart() && !bone.equals(hit.bone())) return;
        int size = tools.size(), color = tools.tool() == Tool.ERASE ? 0 : tools.color();
        for (int col = hit.left(size); col < hit.right(size); col++) {
            for (int row = hit.top(size); row < hit.bottom(size); row++) {
                if (tools.protectMark() && surface.isMark(col, row)) continue;
                int index = surface.index(col, row);
                if (index < 0 || pixels[index] == color) continue;
                pixels[index] = color;
                pending = true;
            }
        }
    }

    private void flush() {
        if (!pending) return;
        pending = false;
        String result = BodyPaintData.encode(pixels);
        if (result == null) {
            load(strokeStart);
            warnUntil = System.nanoTime() + 3_500_000_000L;
            gesture = Gesture.NONE;
            pointer = -1;
        } else setPaint(result);
    }

    private void load(String data) {
        pixels = BodyPaintData.decode(data);
        setPaint(data);
    }

    private void setPaint(String data) {
        model.bodyPaint = data;
        ModelManager.markDraftChanged();
    }

    @Override public boolean canUndo() { return !undo.isEmpty(); }
    @Override public boolean canRedo() { return !redo.isEmpty(); }
    @Override public void undo() { if (canUndo()) { redo.addLast(model.bodyPaint); load(undo.removeLast()); } }
    @Override public void redo() { if (canRedo()) { undo.addLast(model.bodyPaint); load(redo.removeLast()); } }
    public void tick() { tools.tick(); }
    public boolean charTyped(char c, int modifiers) { return tools.charTyped(c, modifiers); }
    public boolean keyPressed(int key, int modifiers) {
        if (gesture != Gesture.NONE) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                if (gesture == Gesture.INK) { pending = false; load(strokeStart); }
                finish();
            }
            return true;
        }
        return tools.keyPressed(key, modifiers);
    }

    private static Text message(String id) { return Text.translatable("text.magicaland.customize.body.paint." + id); }

    @Override public void close() {
        finish();
        renderer.setPaintObserver(null);
        renderer.close();
    }
}
