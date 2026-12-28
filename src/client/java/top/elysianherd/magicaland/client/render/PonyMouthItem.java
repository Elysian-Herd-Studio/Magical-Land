package top.elysianherd.magicaland.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.tag.convention.v1.ConventionalItemTags;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.UseAction;
import org.joml.Matrix4f;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.api.FirstPersonItemView;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.render.PonyHeldItems.Grip;

public record PonyMouthItem(PonyHeldItems.Frame frame, Hand hand) {
    private static final TagKey<Item> COMMON_TOOLS = TagKey.of(RegistryKeys.ITEM, new Identifier("c", "tools"));

    private static final float DEG = (float) (Math.PI / 180);
    private static Matrix4f hoofClip;

    static void beginWorld() { hoofClip = null; }

    static void capture(Matrix4f itemPose) {
        // 保存这一帧前蹄上物品的投影，手部绘制时换算到同一视角。
        hoofClip = new Matrix4f(RenderSystem.getProjectionMatrix())
                .mul(RenderSystem.getModelViewMatrix()).mul(itemPose);
    }

    static boolean passesToHoof(PonyHeldItems.Frame frame) {
        return frame.ground() && (frame.mainGrip() == Grip.CARRY || frame.mainGrip() == Grip.FOOD)
                && !frame.main().isOf(Items.FILLED_MAP) && frame.transfer().lock() > 0;
    }

    public static PonyMouthItem firstPerson(AbstractClientPlayerEntity player, float delta) {
        if (!Config.getInstance().replacePlayerModel || !PonyRenderView.firstPersonModelEnabled()
                || !PonyRenderView.isFirstPerson(MinecraftClient.getInstance(), player)
                || player.isUsingSpyglass() || FirstPersonItemView.forOwner(player) != null
                || player.getMainHandStack().isEmpty() && player.getOffHandStack().isEmpty()) return null;
        var frame = PonyHeldItems.frame(player, PonyFlightVisuals.config(player), delta);
        var hand = hand(frame, delta);
        return hand == null ? null : new PonyMouthItem(frame, hand);
    }

    static Hand hand(PonyHeldItems.Frame frame, float delta) {
        if (frame.player() == null) return null;
        if (frame.offGrip() == Grip.MOUTH || frame.offGrip() == Grip.BITE || frame.offGrip() == Grip.FOOD || frame.offGrip() == Grip.CARRY)
            return Hand.OFF_HAND;
        if (frame.mainGrip() == Grip.MOUTH || frame.mainGrip() == Grip.BITE) return Hand.MAIN_HAND;
        if (frame.transfer().weight() >= (passesToHoof(frame) ? 1 : .5f)) return null;

        var motion = PonyHeldItems.motion(frame);
        var item = frame.transferItem();
        if (motion != null && item != null) {
            double tick = frame.player().age + (double) delta;
            if (motion.mouthHold(tick, item) >= .5f || frame.wings() && motion.sprint.sample(tick, item).bite() >= .5f)
                return frame.airHand();
            float pass = motion.passTime(tick, item);
            if (Float.isFinite(pass)) {
                boolean flat = PonyHeldItems.flat(frame.airItem(), frame.player());
                boolean fromWing = (frame.wings() && flat) || frame.wingBlock(flat);
                if (PonyFlightCarry.hoofProgress(pass) < .5f && (!fromWing || PonyFlightCarry.wingProgress(pass) >= .5f))
                    return frame.airHand();
                return null;
            }
        }
        return frame.mainGrip() == Grip.CARRY || frame.mainGrip() == Grip.FOOD ? Hand.MAIN_HAND : null;
    }

    public ItemStack stack() { return hand == Hand.MAIN_HAND ? frame.main() : frame.off(); }
    public boolean left() { return (hand == Hand.MAIN_HAND) == frame.mainLeft(); }

    public void apply(MatrixStack matrices, float delta) {
        float depth = 1.15f;
        var projection = RenderSystem.getProjectionMatrix();
        float unit = depth / Math.abs(projection.m11());
        Matrix4f item = mouthPose(delta, depth, unit);
        if (hand == Hand.MAIN_HAND && hoofClip != null && passesToHoof(frame)) {
            var transfer = frame.transfer();
            float u = MathHelper.lerp(transfer.weight(), transfer.dip() * .78f, 1);
            var target = new Matrix4f(projection).invert().mul(hoofClip);
            float distance = -target.m32();
            if (target.isFinite() && distance > .06f) {
                // 按屏幕上的距离插值，避免物品靠近相机时骤然加速。
                float mouthDepth = -item.m32();
                float v = u * mouthDepth / MathHelper.lerp(u, distance, mouthDepth);
                item = PonyCarryPose.blend(item, target, v);
            } else {
                item.translateLocal(0, -unit * u, 0);
            }
        }
        matrices.loadIdentity();
        matrices.multiplyPositionMatrix(new Matrix4f(RenderSystem.getModelViewMatrix()).invert().mul(item));
    }

    static float flatPitch(ItemStack item) {
        return item.getUseAction() == UseAction.DRINK || item.isOf(Items.GLASS_BOTTLE) ? 90 * DEG : -90 * DEG;
    }

    private float mealLift() {
        if (frame.consumption().hand() != hand) return 0;
        var meal = new PonyMealPose(frame.activeMeal(), left(), false);
        return 24 * meal.tilt + 2 * meal.shake - 4 * meal.bite;
    }

    private Matrix4f mouthPose(float delta, float depth, float unit) {
        var stack = stack();
        if (stack.isOf(Items.FILLED_MAP))
            return new Matrix4f().translation(0, -.44f * unit, -depth).scale(unit * 2);

        var client = MinecraftClient.getInstance();
        var player = frame.player();
        float speed = client.options.getBobView().getValue() && player.isOnGround()
                ? Math.min(1, player.limbAnimator.getSpeed(delta)) : 0;
        float step = player.limbAnimator.getPos(delta) * .8f;
        float yaw = 0, pitch = 0;
        if (player instanceof ClientPlayerEntity local) {
            float lag = MathHelper.lerpAngleDegrees(delta, local.lastRenderYaw, local.renderYaw);
            yaw = MathHelper.clamp(MathHelper.wrapDegrees(local.getYaw(delta) - lag), -16, 16);
            pitch = MathHelper.clamp(local.getPitch(delta) - MathHelper.lerp(delta, local.lastRenderPitch, local.renderPitch), -14, 14);
        }
        float sway = speed * MathHelper.sin(step);
        float x = .020f * sway - .0028f * yaw;
        float drop = .017f * speed * MathHelper.cos(2 * step) - .0022f * pitch;
        float roll = DEG * (1.3f * sway + .10f * yaw);
        if (stack.getItem() instanceof BlockItem) {
            var model = client.getItemRenderer().getModel(stack, player.getWorld(), player, player.getId());
            float dx = unit * x, dy = -unit * (.91f + drop);
            var pose = new Matrix4f().translation(dx, dy, -depth)
                    .rotateTowards(-dx, -dy, depth, 0, 1, 0).rotateZ(roll).rotateX((4 + mealLift()) * DEG);
            // 普通立体方块的正面朝北（-Z），平面物品和内置渲染器的正面朝 +Z。
            if (model.hasDepth() && !model.isBuiltin()) pose.rotateY((float) Math.PI);
            return pose.scale(unit * (model.hasDepth() ? .55f : .76f));
        }

        boolean tool = PonyHeldItems.mouthItem(stack) || stack.isIn(ItemTags.TOOLS) || stack.isIn(COMMON_TOOLS)
                || stack.isIn(ConventionalItemTags.BOWS) || stack.isIn(ConventionalItemTags.SPEARS)
                || stack.isIn(ConventionalItemTags.SHEARS);
        float side = left() ? -1 : 1;
        float swing = hand == frame.swingingHand() ? MathHelper.sin(frame.swing() * (float) Math.PI) : 0;
        if (!stack.isOf(Items.TRIDENT) && PonyHeldItems.flat(stack, player)) {
            boolean handle = tool && !stack.isOf(Items.FLINT_AND_STEEL);
            float basePitch = flatPitch(stack);
            float tilt = basePitch > 0 ? 0 : handle ? 5 : 8;
            // 锚定靠近嘴的边，让远端沿视线向前伸。
            var pose = new Matrix4f().translation(unit * (x + side * (handle ? .14f : .055f)),
                    -unit * (.985f + drop), -depth).rotateZ(roll)
                    .rotateY(-side * (handle ? 27 - 23 * swing : 9) * DEG)
                    .rotateX(basePitch + (tilt + mealLift() - 8 * swing) * DEG);
            if (handle) {
                if (left()) pose.rotateY((float) Math.PI);
                return pose.rotateZ(45 * DEG).scale(unit * 1.44f).translate(.25f, .25f, 0);
            }
            return pose.scale(unit * 1.10f).translate(0, basePitch > 0 ? -.38f : .335f, 0);
        }

        x += side * (tool ? .46f : .125f);
        drop += tool ? .80f : .755f;
        var pose = new Matrix4f().translation(unit * x, -unit * drop, -depth).rotateZ(roll);
        if (tool && left()) pose.rotateY((float) Math.PI);
        if (stack.isOf(Items.TRIDENT)) {
            float windup = PonyTridentVisuals.sample(player, player.age + (double) delta).windup();
            return pose.rotateZ((-53 + 10 * windup - 8 * swing) * DEG).scale(unit * .67f)
                    .translate(.5f, .5f + 11.5f / 16, .5f);
        }
        if (tool) pose.rotateZ((-10 + 19 * swing) * DEG);
        else pose.rotateZ(-side * 9 * DEG).rotateY(side * 14 * DEG);
        if (frame.consumption().hand() == hand) pose.rotateX(frame.consumption().pitch());
        return pose.scale(unit * (tool ? .78f : .68f));
    }
}
