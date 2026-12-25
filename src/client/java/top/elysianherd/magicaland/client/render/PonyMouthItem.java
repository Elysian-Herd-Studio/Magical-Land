package top.elysianherd.magicaland.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.neoforged.neoforge.common.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.InteractionHand;
import com.mojang.math.Axis;
import org.joml.Matrix4f;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.api.FirstPersonItemView;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.render.PonyHeldItems.Grip;

public record PonyMouthItem(PonyHeldItems.Frame frame, InteractionHand hand) {
    public static PonyMouthItem firstPerson(AbstractClientPlayer player, float delta) {
        if (!Config.getInstance().replacePlayerModel || !PonyRenderView.firstPersonModelEnabled()
                || !PonyRenderView.isFirstPerson(Minecraft.getInstance(), player)
                || player.isScoping() || FirstPersonItemView.forOwner(player) != null
                || player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty()) return null;
        var frame = PonyHeldItems.frame(player, PonyFlightVisuals.config(player), delta,
                player.getVehicle() instanceof AbstractMinecart);
        var hand = hand(frame, delta);
        return hand == null ? null : new PonyMouthItem(frame, hand);
    }

    static InteractionHand hand(PonyHeldItems.Frame frame, float delta) {
        if (frame.player() == null) return null;
        if (frame.offGrip() == Grip.MOUTH || frame.offGrip() == Grip.FOOD || frame.offGrip() == Grip.CARRY)
            return InteractionHand.OFF_HAND;
        if (frame.mainGrip() == Grip.MOUTH) return InteractionHand.MAIN_HAND;
        if (frame.transfer().weight() >= .5f) return null;

        var motion = frame.player().getVehicle() instanceof AbstractMinecart ? null : PonyHeldItems.motion(frame);
        var item = frame.transferItem();
        if (motion != null && item != null) {
            double tick = frame.player().tickCount + (double) delta;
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
        return frame.mainGrip() == Grip.CARRY || frame.mainGrip() == Grip.FOOD ? InteractionHand.MAIN_HAND : null;
    }

    public ItemStack stack() { return hand == InteractionHand.MAIN_HAND ? frame.main() : frame.off(); }
    public boolean left() { return (hand == InteractionHand.MAIN_HAND) == frame.mainLeft(); }

    public void apply(PoseStack matrices, float delta) {
        // 抵消视角旋转和行走晃动，以画面半高为单位定位。
        matrices.setIdentity();
        matrices.mulPose(new Matrix4f(RenderSystem.getModelViewMatrix()).invert());
        float depth = 1.4f;
        float unit = depth / Math.abs(RenderSystem.getProjectionMatrix().m11());
        var stack = stack();
        boolean map = stack.is(Items.FILLED_MAP);
        boolean tool = PonyHeldItems.mouthItem(stack);
        boolean flat = map || tool || PonyHeldItems.flat(stack, frame.player());
        boolean block = stack.getItem() instanceof BlockItem;
        boolean weaponOrTool = tool || stack.getItem() instanceof MaceItem || stack.is(Tags.Items.TOOLS);
        float drop = tool ? .62f : flat ? .55f : .51f;
        if (block) drop += .36f;
        drop *= weaponOrTool ? 1.2f : block ? .96f : .8f;
        matrices.translate(0, -unit * drop, -depth);
        float scale = unit * (tool ? .9f : flat ? .76f : .46f);
        if (block) {
            scale *= 1.5f;
            matrices.scale(scale, scale, scale);
            return;
        }
        if (map) {
            matrices.scale(unit * 2, unit * 2, unit * 2);
            return;
        }
        float swing = hand == frame.swingingHand() ? (float) Math.sin(frame.swing() * Math.PI) : 0;
        if (tool && left()) matrices.mulPose(Axis.YP.rotationDegrees(180));
        if (stack.is(Items.TRIDENT)) {
            float windup = PonyTridentVisuals.sample(frame.player(), frame.player().tickCount + (double) delta).windup();
            matrices.mulPose(Axis.ZP.rotationDegrees(-78 + 10 * windup - 8 * swing));
            matrices.scale(unit * .76f, unit * .76f, unit * .76f);
            // 三叉戟模型从 -4 延伸到 27 像素，取整支的中心。
            matrices.translate(.5, .5 + 11.5 / 16, .5);
            return;
        }
        if (tool) matrices.mulPose(Axis.ZP.rotationDegrees(-27 + 14 * swing));
        else if (!flat) matrices.mulPose(Axis.YP.rotationDegrees(30));
        if (frame.consumption().hand() == hand)
            matrices.mulPose(Axis.XP.rotation(frame.consumption().pitch()));
        matrices.scale(scale, scale, scale);
    }
}
