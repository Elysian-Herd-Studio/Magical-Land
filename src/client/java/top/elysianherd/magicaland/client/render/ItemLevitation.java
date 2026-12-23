package top.elysianherd.magicaland.client.render;

import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import top.elysianherd.magicaland.client.ClientEvents;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import top.elysianherd.magicaland.api.client.ItemVisualContext;
import top.elysianherd.magicaland.client.api.FirstPersonItemView;

public final class ItemLevitation {
    private static final LevitationMotion.Store STATES = new LevitationMotion.Store();
    private static final Map<LevitationMotion.Key, ItemStamp> ITEMS = new HashMap<>();
    private static final LevitationMotion.Store VISUAL_STATES = new LevitationMotion.Store();
    private static final Map<LevitationMotion.Key, ItemStamp> VISUAL_ITEMS = new HashMap<>();
    private static boolean initialized;
    private static Object trackedWorld;
    private static boolean trackedFirstPerson;
    private static Matrix4f visualWorldFrame;
    private static Vec3 visualWorldOrigin;

    private ItemLevitation() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        MagicEquip.init();
        ClientEvents.onDisconnect(client -> clear());
    }

    static void beginWorld(RenderLevelStageEvent context) {
        var client = Minecraft.getInstance();
        boolean first = client.options.getCameraType().isFirstPerson();
        if (trackedWorld != client.level || trackedFirstPerson != first) clear();
        trackedWorld = client.level;
        trackedFirstPerson = first;
        visualWorldFrame = new Matrix4f(context.getPoseStack().last().pose());
        visualWorldOrigin = context.getCamera().getPosition();
        STATES.beginFrame(client.level, first);
        VISUAL_STATES.beginFrame(client.level, first);
        ITEMS.values().removeIf(item -> STATES.frame() - item.lastSeen > 120);
        VISUAL_ITEMS.values().removeIf(item -> VISUAL_STATES.frame() - item.lastSeen > 120);
    }

    public static void clear() {
        STATES.clear();
        ITEMS.clear();
        VISUAL_STATES.clear();
        VISUAL_ITEMS.clear();
        trackedWorld = null;
        visualWorldFrame = null;
        visualWorldOrigin = null;
    }

    public static void forget(LivingEntity entity, boolean main, boolean first) {
        var view = first ? FirstPersonItemView.forOwner(entity) : null;
        forget(view == null ? entity : view.camera, main, first, view != null);
    }

    private static void forget(Entity source, boolean main, boolean first, boolean visual) {
        LevitationMotion.Key key = new LevitationMotion.Key(source.getUUID(), main, first);
        (visual ? VISUAL_STATES : STATES).remove(key);
        (visual ? VISUAL_ITEMS : ITEMS).remove(key);
    }

    public static LevitationTrail applyWorld(LivingEntity entity, ItemStack stack, boolean main, boolean left,
            PoseStack matrices, Matrix4f entityFrame, Matrix4f anchorFrame, float delta) {
        if (!HornAuraPass.isWorld() || inactive(entity, stack)) {
            forget(entity, main, false);
            return LevitationTrail.EMPTY;
        }
        Vec3 player = entity.getPosition(delta);
        Matrix4f inverseFrame = new Matrix4f(entityFrame).invert();
        Vector3f anchor = inverseFrame.transformPosition(anchorFrame.transformPosition(new Vector3f(), new Vector3f()));
        LevitationMotion.Point target = point(player).add(point(anchor));
        Vector3f entrance = vector(MagicEquipMotion.springTarget(MagicEquip.progress(entity, main, delta), left, false));
        anchorFrame.transformDirection(entrance);
        inverseFrame.transformDirection(entrance);
        target = target.add(point(entrance));
        Matrix3f worldToRender = new Matrix3f(entityFrame);
        float yaw = Mth.rotLerp(delta, entity.yBodyRotO, entity.yBodyRot);
        return apply(entity, stack, main, left, false, matrices, target, point(player), worldToRender,
                new Matrix4f(entityFrame), point(player), yaw, delta);
    }

    public static LevitationTrail applyFirstPerson(LivingEntity entity, ItemStack stack, boolean main, boolean left,
            PoseStack matrices, float delta) {
        var view = FirstPersonItemView.forOwner(entity);
        var context = view == null ? null : view.context;
        var source = view == null ? entity : view.camera;
        if (context == null ? inactive(entity, stack) : inactive(source, stack)) {
            forget(entity, main, true);
            return LevitationTrail.EMPTY;
        }
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 cameraPosition = camera.getPosition();
        Quaternionf rotation = new Quaternionf(camera.rotation());
        Matrix3f worldToRender = new Matrix3f().rotation(new Quaternionf(rotation).conjugate());
        Vector3f anchor = new Vector3f(left ? -.71f : .71f, -.32f, -1.12f);
        var window = Minecraft.getInstance().getWindow();
        float aspect = (float) window.getWidth() / Math.max(1, window.getHeight());
        // 窄窗口给摆动留出屏幕边距，惯性目标与物品一起内移。
        float inset = context == null ? Mth.clamp((16f / 9 - aspect) * .55f, 0, .33f) : .19f;
        if (inset > 0) {
            Vector3f shift = new Vector3f(left ? inset : -inset, context == null ? 0 : .08f, context == null ? 0 : -.28f);
            anchor.add(shift);
            new Matrix3f(matrices.last().pose()).invert().transform(shift);
            if (shift.isFinite()) matrices.translate(shift.x, shift.y, shift.z);
        }
        anchor.rotate(rotation);
        LevitationMotion.Point target = point(cameraPosition).add(point(anchor));
        if (context == null)
            target = target.add(point(vector(MagicEquipMotion.springTarget(MagicEquip.progress(entity, main, delta), left, true)).rotate(rotation)));
        return applyMotion(source, context == null ? entity.tickCount : source.tickCount, stack,
                main, left, true, view != null, matrices, target, point(source.getPosition(delta)),
                worldToRender, new Matrix4f().set(worldToRender), point(cameraPosition),
                source.getViewYRot(delta), delta, MagicEquip.progress(entity, main, delta),
                context == null ? entity.isUsingItem() : context.usingItem() || context.swingProgress() > 0,
                context == null ? entity.isSprinting() : context.sprinting());
    }

    public static LevitationTrail applyVisualWorld(ItemVisualContext context, ItemStack stack, boolean left,
            PoseStack matrices, float delta) {
        Entity source = context.source();
        if (!HornAuraPass.isWorld() || visualWorldFrame == null || visualWorldOrigin == null || inactive(source, stack)) {
            forget(source, !left, false, true);
            return LevitationTrail.EMPTY;
        }
        Matrix4f worldFrame = new Matrix4f(visualWorldFrame);
        Matrix3f worldToRender = new Matrix3f(worldFrame);
        Vector3f anchor = LevitationRenderSpace.anchor(worldFrame, matrices.last().pose());
        LevitationMotion.Point origin = point(visualWorldOrigin);
        return applyMotion(source, source.tickCount, stack, !left, left, false, true, matrices, origin.add(point(anchor)),
                point(source.getPosition(delta)), worldToRender, worldFrame, origin,
                Mth.rotLerp(delta, source.yRotO, source.getYRot()), delta, context.equipProgress(),
                context.usingItem() || context.swingProgress() > 0, context.sprinting());
    }

    private static LevitationTrail apply(LivingEntity entity, ItemStack stack, boolean main, boolean left,
            boolean first, PoseStack matrices, LevitationMotion.Point target, LevitationMotion.Point player,
            Matrix3f worldToRender, Matrix4f worldFrame, LevitationMotion.Point origin, float yaw, float delta) {
        return applyMotion(entity, entity.tickCount, stack, main, left, first, false, matrices, target, player, worldToRender,
                worldFrame, origin, yaw, delta, MagicEquip.progress(entity, main, delta),
                entity.isUsingItem(), entity.isSprinting());
    }

    private static LevitationTrail applyMotion(Entity source, int age, ItemStack stack, boolean main, boolean left,
            boolean first, boolean visual, PoseStack matrices, LevitationMotion.Point target,
            LevitationMotion.Point player, Matrix3f worldToRender, Matrix4f worldFrame,
            LevitationMotion.Point origin, float yaw, float delta, float equip, boolean using, boolean sprinting) {
        double time = (age + (double) delta) / 20;
        LevitationMotion.Key key = new LevitationMotion.Key(source.getUUID(), main, first);
        LevitationMotion.Store states = visual ? VISUAL_STATES : STATES;
        LevitationMotion.Profile profile = first ? LevitationMotion.FIRST_PERSON : LevitationMotion.WORLD;
        LevitationMotion.Entry entry = states.acquire(key,
                identity(states, visual ? VISUAL_ITEMS : ITEMS, key, stack, left, time), profile);
        states.sample(entry, target, player, yaw, time, using);
        if (entry.pose == null || !target.finite()) return LevitationTrail.EMPTY;
        Matrix3f renderToLocal = new Matrix3f(matrices.last().pose()).invert();
        double flight = MagicEquipMotion.flight(equip);
        Vector3f displacement = worldToRender.transform(vector(entry.pose.offset().multiply(flight)), new Vector3f());
        renderToLocal.transform(displacement);
        Vector3f yawAxis = worldToRender.transform(new Vector3f(0, 1, 0), new Vector3f());
        renderToLocal.transform(yawAxis);
        if (!displacement.isFinite() || !yawAxis.isFinite() || yawAxis.lengthSquared() < 1e-10f)
            return LevitationTrail.EMPTY;
        matrices.translate(displacement.x, displacement.y, displacement.z);
        matrices.mulPose(new Quaternionf().rotationAxis((float) Math.toRadians(-entry.pose.yaw() * flight), yawAxis.normalize()));
        boolean swinging = !visual && source instanceof LivingEntity living && living.getAttackAnim(delta) > 0;
        applySway(matrices, entry.motion.sway(flight, using || swinging));
        float scale = MagicEquipMotion.scale(equip);
        // 调用方在零尺寸时不绘制；此处只缩物品局部，不缩飞行路径。
        if (scale > 0 && scale < 1) matrices.scale(scale, scale, scale);
        Matrix4f inverseWorld = new Matrix4f(worldFrame).invert();
        // ItemRenderer 的显示变换也会移动几何中心，等 capture 完成再记录尾迹。
        return LevitationTrail.deferred(center -> {
            Vector3f actualRelative = inverseWorld.transformPosition(new Vector3f(center));
            LevitationMotion.Point actual = origin.add(point(actualRelative));
            var trail = states.recordTrail(entry, actual, time, sprinting, using || flight < 1);
            return LevitationTrail.create(trail, worldFrame, origin, entry.motion.trailWidth());
        });
    }

    public static void applySway(PoseStack matrices, LevitationMotion.Sway sway) {
        matrices.mulPose(Axis.YP.rotationDegrees(sway.yaw()));
        matrices.mulPose(Axis.ZP.rotationDegrees(sway.roll()));
    }

    private static boolean inactive(LivingEntity entity, ItemStack stack) {
        return stack.isEmpty() || !entity.isAlive() || entity.isInvisible() || entity.isSpectator()
                || entity.isSleeping() || entity.isPassenger() || Minecraft.getInstance().level != entity.level();
    }

    private static boolean inactive(Entity source, ItemStack stack) {
        return stack.isEmpty() || source.isRemoved() || Minecraft.getInstance().level != source.level();
    }

    private static String identity(LevitationMotion.Store states, Map<LevitationMotion.Key, ItemStamp> items,
            LevitationMotion.Key key, ItemStack stack, boolean left, double time) {
        ItemStamp stamp = items.computeIfAbsent(key, ignored -> new ItemStamp());
        stamp.lastSeen = states.frame();
        // 换槽立即比较；同一物品栈的组件按较低频率检查。
        if (stamp.stack != stack || stamp.left != left || time < stamp.checked || time - stamp.checked >= .25) {
            if (stamp.item != stack.getItem() || stamp.left != left || !Objects.equals(stamp.components, stack.getComponentsPatch())) {
                stamp.item = stack.getItem();
                stamp.left = left;
                stamp.components = stack.getComponentsPatch();
                stamp.signature = Long.toString(++stamp.generation);
            }
            stamp.stack = stack;
            stamp.checked = time;
        }
        if (items.size() > 512) { items.clear(); states.clear(); }
        return stamp.signature;
    }

    private static final class ItemStamp {
        ItemStack stack;
        Item item;
        DataComponentPatch components;
        boolean left;
        double checked;
        long generation, lastSeen;
        String signature = "0";
    }

    private static LevitationMotion.Point point(Vec3 v) { return new LevitationMotion.Point(v.x, v.y, v.z); }
    private static LevitationMotion.Point point(Vector3f v) { return new LevitationMotion.Point(v.x, v.y, v.z); }
    private static Vector3f vector(LevitationMotion.Point p) { return new Vector3f((float) p.x(), (float) p.y(), (float) p.z()); }
}
