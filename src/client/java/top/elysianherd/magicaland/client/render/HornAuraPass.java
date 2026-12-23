package top.elysianherd.magicaland.client.render;

import top.elysianherd.magicaland.client.ClientEvents;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

final class HornAuraPass {
    private static final List<Draw> PENDING = new ArrayList<>();
    private static final List<Draw> HANDS = new ArrayList<>();
    private static final ByteBufferBuilder BUFFER = new ByteBufferBuilder(32768);
    private static MultiBufferSource.BufferSource consumers = MultiBufferSource.immediate(BUFFER);
    private static boolean world, accepting, hands;

    private HornAuraPass() {}

    static void init() {
        ClientEvents.onDisconnect(client -> clear());
    }

    static boolean isWorld() { return world; }

    static void beginWorld() {
        clear();
        world = accepting = true;
    }

    static void drawWorld(boolean fabulous) {
        accepting = false;
        try {
            draw(PENDING, fabulous);
        } finally {
            PENDING.clear();
        }
    }

    static void beginHands() {
        HANDS.clear();
        hands = true;
    }

    static void endHands() {
        hands = false;
        try {
            draw(HANDS, false);
        } finally {
            HANDS.clear();
        }
    }

    static void discardHands() {
        HANDS.clear();
        hands = false;
    }

    static void submit(Consumer<VertexConsumer> geometry) {
        submit(null, geometry);
    }

    static void submit(ResourceLocation texture, Consumer<VertexConsumer> geometry) {
        Draw draw = new Draw(new Matrix4f(RenderSystem.getModelViewMatrix()),
                new Matrix4f(RenderSystem.getProjectionMatrix()), RenderSystem.getVertexSorting(), texture, geometry);
        if (world) {
            if (accepting && PENDING.size() < 256) PENDING.add(draw);
        } else if (hands) {
            if (HANDS.size() < 64) HANDS.add(draw);
        } else {
            draw(List.of(draw), false);
        }
    }

    private static void draw(List<Draw> draws, boolean fabulous) {
        if (draws.isEmpty()) return;
        var viewStack = RenderSystem.getModelViewStack();
        var previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
        var previousSorting = RenderSystem.getVertexSorting();
        float[] previousColor = RenderSystem.getShaderColor().clone();
        RenderType layer = null;
        boolean complete = false;
        viewStack.pushMatrix();
        try {
            RenderSystem.setShaderColor(1, 1, 1, 1);
            Draw previous = null;
            for (Draw draw : draws) {
                RenderType nextLayer = MagicGlow.aura(fabulous, draw.texture);
                if (previous == null || !draw.view.equals(previous.view) || !draw.projection.equals(previous.projection)
                        || draw.sorting != previous.sorting || layer != nextLayer) {
                    if (previous != null) flush(layer);
                    viewStack.set(draw.view);
                    RenderSystem.applyModelViewMatrix();
                    RenderSystem.setProjectionMatrix(draw.projection, draw.sorting);
                }
                layer = nextLayer;
                draw.geometry.accept(consumers.getBuffer(layer));
                previous = draw;
            }
            flush(layer);
            complete = true;
        } finally {
            try {
                if (!complete) discardBuffer();
            } finally {
                viewStack.popMatrix();
                RenderSystem.applyModelViewMatrix();
                RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
                RenderSystem.setShaderColor(previousColor[0], previousColor[1], previousColor[2], previousColor[3]);
            }
        }
    }

    private static void flush(RenderType layer) {
        try {
            consumers.endBatch(layer);
        } catch (RuntimeException | Error failure) {
            // 绘制异常时恢复当前渲染层的状态。
            try { layer.clearRenderState(); } catch (RuntimeException | Error cleanup) { failure.addSuppressed(cleanup); }
            throw failure;
        }
    }

    private static void discardBuffer() {
        BUFFER.discard();
        consumers = MultiBufferSource.immediate(BUFFER);
    }

    static void clear() {
        PENDING.clear();
        HANDS.clear();
        world = accepting = hands = false;
    }

    private record Draw(Matrix4f view, Matrix4f projection, VertexSorting sorting, ResourceLocation texture,
                        Consumer<VertexConsumer> geometry) {}
}
