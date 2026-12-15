package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.RotationAxis;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.gui.ponycustom.CustomizationLayout.Rect;
import top.elysianherd.magicaland.client.render.GlowingItem;

public final class MagicPreview {
    private static final long DURATION = 10_000_000_000L;
    private static final Item[] ITEMS = { Items.APPLE, Items.BOOK, Items.DIAMOND, Items.AMETHYST_SHARD,
            Items.GOLDEN_CARROT, Items.EMERALD };
    private static ItemStack item;
    private static long started, lastTouch;

    private MagicPreview() {}

    public static void touch() {
        long now = System.nanoTime();
        if (ticks(now) < 0) {
            item = new ItemStack(ITEMS[ThreadLocalRandom.current().nextInt(ITEMS.length)]);
            started = now;
        }
        lastTouch = now;
    }

    public static void stop() { item = null; }

    static double ticks(long now) {
        if (item == null || now - lastTouch >= DURATION) {
            stop();
            return -1;
        }
        return Math.max(0, now - started) / 50_000_000.0;
    }

    static void draw(DrawContext context, ModelConfig config, Rect area, PreviewCamera.Pose pose,
            boolean perspective, double ticks) {
        if (item == null || ticks <= 0) return;
        var matrices = context.getMatrices();
        var client = MinecraftClient.getInstance();
        float depth = .85f;
        float unit = Math.min(area.width(), area.height()) / pose.scale()
                * (perspective ? 1 - depth / PreviewCamera.DISTANCE : 1);
        float rise = Math.min(1, (float) ticks / 5);
        float size = unit * (.12f + .06f * rise);
        matrices.push();
        try {
            matrices.loadIdentity();
            matrices.translate(-.30f * unit, unit * (-.08f - .09f * rise + .018f * Math.sin(ticks * .13)), depth);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) (15 + 20 * Math.sin(ticks * .065))));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) (8 * Math.cos(ticks * .09))));
            matrices.scale(size, size, size);
            GlowingItem.renderPreviewWithGlow(client.getItemRenderer(), item, ModelTransformationMode.NONE, matrices,
                    context.getVertexConsumers(), null, 0xF000F0, 0, GlowingItem.getGlowColor(config));
        } finally {
            matrices.pop();
        }
    }
}
