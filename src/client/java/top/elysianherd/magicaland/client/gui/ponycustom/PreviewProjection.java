package top.elysianherd.magicaland.client.gui.ponycustom;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;

public final class PreviewProjection implements AutoCloseable {
    private final GuiGraphics context;
    private final Matrix4f previous = new Matrix4f(RenderSystem.getProjectionMatrix());
    private final VertexSorting sorting = RenderSystem.getVertexSorting();
    private final float[] color = RenderSystem.getShaderColor().clone();
    private final boolean depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
    private final boolean writeDepth = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);

    public static PreviewProjection begin(GuiGraphics context, Rect area, PreviewCamera.Pose pose,
            boolean perspective, boolean background) {
        context.flush();
        return new PreviewProjection(context, area, pose, perspective, background);
    }

    private PreviewProjection(GuiGraphics context, Rect area, PreviewCamera.Pose pose,
            boolean perspective, boolean background) {
        this.context = context;
        var window = Minecraft.getInstance().getWindow();
        Matrix4f projection = projection(area, pose, perspective, background, window.getGuiScaledWidth(), window.getGuiScaledHeight());
        context.enableScissor(area.x(), area.y(), area.right(), area.bottom());
        var view = RenderSystem.getModelViewStack();
        var stack = context.pose();
        view.pushMatrix();
        stack.pushPose();
        try {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            view.identity();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(projection, VertexSorting.ORTHOGRAPHIC_Z);
            stack.setIdentity();
            screenAxes(stack);
            stack.mulPose(Axis.XP.rotationDegrees(-pose.pitch()));
            stack.mulPose(Axis.YP.rotationDegrees(pose.yaw()));
            stack.translate(-pose.x(), -pose.y(), -pose.z());
        } catch (RuntimeException e) {
            close();
            throw e;
        }
    }

    public static void screenAxes(PoseStack stack) {
        // GUI 只有 Y 轴朝下。保留世界左右方向，并让法线随位置一起反射。
        stack.last().pose().scale(1, -1, 1);
        stack.last().normal().scale(1, -1, 1);
    }

    static Matrix4f projection(Rect area, PreviewCamera.Pose pose, boolean perspective, boolean background, int w, int h) {
        float ox = (area.x() * 2f + area.width() + 2 * pose.offsetX()) / w - 1;
        float oy = 1 - (area.y() * 2f + area.height() + 2 * pose.offsetY()) / h;
        float inv = perspective ? 1f / PreviewCamera.DISTANCE : 0;
        float front = perspective ? PreviewCamera.DISTANCE - (background ? .1f : .7f) : 32;
        float back = background ? 75 : 12;
        float slope = (2 + (back - front) * inv) / (back + front);
        return new Matrix4f().zero().m00(2 * pose.scale() / w).m11(-2 * pose.scale() / h)
                .m20(-ox * inv).m21(-oy * inv).m22(-slope).m23(-inv)
                .m30(ox).m31(oy).m32(front * (slope + inv) - 1).m33(1);
    }

    @Override public void close() {
        try {
            context.bufferSource().endBatch();
        } finally {
            context.pose().popPose();
            RenderSystem.getModelViewStack().popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(previous, sorting);
            RenderSystem.setShaderColor(color[0], color[1], color[2], color[3]);
            Lighting.setupFor3DItems();
            RenderSystem.depthMask(true);
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
            context.disableScissor();
            RenderSystem.depthMask(writeDepth);
            if (depth) RenderSystem.enableDepthTest(); else RenderSystem.disableDepthTest();
        }
    }
}
