package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.render.GlowingItem;
import top.elysianherd.magicaland.client.render.ItemLevitation;
import top.elysianherd.magicaland.client.render.LevitationMotion;
import top.elysianherd.magicaland.client.render.MagicEquipMotion;
import top.elysianherd.magicaland.client.sound.MagicHeldItemSounds;

public final class MagicPreview {
    private static final long DURATION = 10_000_000_000L;
    private static final Item[] ITEMS = { Items.APPLE, Items.BOOK, Items.DIAMOND, Items.AMETHYST_SHARD,
            Items.GOLDEN_CARROT, Items.EMERALD };
    private static final LevitationMotion.Point ANCHOR = MagicEquipMotion.pivot(false).add(MagicEquipMotion.grip(false));
    private static final PreviewGeometryBounds.Bounds BOUNDS =
            new PreviewGeometryBounds.Bounds(0, .52f, -1.3f, 1.36f, 1.8f, .82f);
    private static MagicPreview active;
    private final ItemStack item = new ItemStack(ITEMS[ThreadLocalRandom.current().nextInt(ITEMS.length)]);
    private final MagicEquipMotion equip = new MagicEquipMotion();
    private final LevitationMotion motion = new LevitationMotion(LevitationMotion.WORLD,
            new LevitationMotion.Key(new UUID(0, 73), true, false));
    private final long started;
    private long lastTouch;

    private MagicPreview(long now) {
        started = now;
        equip.observe(false, 0);
        MagicHeldItemSounds.startPreview();
    }

    public static void touch() {
        long now = System.nanoTime();
        if (ticks(now) < 0) active = new MagicPreview(now);
        active.lastTouch = now;
        active.equip.observe(true, (now - active.started) / 1.0e9);
    }

    public static void stop() {
        if (active == null) return;
        active = null;
        MagicHeldItemSounds.stopPreview();
    }

    public static PreviewGeometryBounds.Bounds frame(PreviewGeometryBounds.Bounds pony, boolean horn) {
        if (!horn) stop();
        return active == null ? pony : pony.union(BOUNDS);
    }

    static double ticks(long now) {
        if (active == null) return -1;
        double seconds = Math.max(0, now - active.started) / 1.0e9;
        if (now - active.lastTouch >= DURATION) {
            active.equip.observe(false, (active.lastTouch + DURATION - active.started) / 1.0e9);
            if (active.equip.progress(seconds) <= 0) {
                stop();
                return -1;
            }
        }
        return seconds * 20;
    }

    static float progress(double ticks) {
        return active == null || ticks < 0 ? 0 : active.equip.progress(ticks / 20);
    }

    static void draw(DrawContext context, ModelConfig config, double ticks, float progress) {
        float size = MagicEquipMotion.scale(progress);
        if (active == null || size <= MagicEquipMotion.MIN_VISIBLE_SCALE) return;
        var target = MagicEquipMotion.springTarget(progress, false, false);
        var inertia = active.motion.sample(target, LevitationMotion.ZERO, 0, ticks / 20, false);
        double flight = MagicEquipMotion.flight(progress);
        var point = ANCHOR.add(MagicEquipMotion.offset(progress, false, false))
                .add(inertia.offset().multiply(flight));
        var matrices = context.getMatrices();
        var client = MinecraftClient.getInstance();
        matrices.push();
        try {
            matrices.translate(point.x(), point.y(), point.z());
            ItemLevitation.applySway(matrices, active.motion.sway(flight, false));
            matrices.scale(size, size, size);
            GlowingItem.renderPreviewWithGlow(client.getItemRenderer(), active.item,
                    ModelTransformationMode.THIRD_PERSON_RIGHT_HAND, matrices,
                    context.getVertexConsumers(), null, 0xF000F0, 0, GlowingItem.getGlowColor(config));
        } finally {
            matrices.pop();
        }
    }
}
