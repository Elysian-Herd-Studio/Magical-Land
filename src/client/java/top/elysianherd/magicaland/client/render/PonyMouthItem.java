package top.elysianherd.magicaland.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.tag.convention.v1.ConventionalItemTags;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.api.FirstPersonItemView;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.render.PonyHeldItems.Grip;

public record PonyMouthItem(PonyHeldItems.Frame frame, Hand hand) {
    private static final TagKey<Item> COMMON_TOOLS = TagKey.of(RegistryKeys.ITEM, new Identifier("c", "tools"));

    public static PonyMouthItem firstPerson(AbstractClientPlayerEntity player, float delta) {
        if (!Config.getInstance().replacePlayerModel || !PonyRenderView.firstPersonModelEnabled()
                || !PonyRenderView.isFirstPerson(MinecraftClient.getInstance(), player)
                || player.isUsingSpyglass() || FirstPersonItemView.forOwner(player) != null
                || player.getMainHandStack().isEmpty() && player.getOffHandStack().isEmpty()) return null;
        var frame = PonyHeldItems.frame(player, PonyFlightVisuals.config(player), delta,
                player.getVehicle() instanceof AbstractMinecartEntity);
        var hand = hand(frame, delta);
        return hand == null ? null : new PonyMouthItem(frame, hand);
    }

    static Hand hand(PonyHeldItems.Frame frame, float delta) {
        if (frame.player() == null) return null;
        if (frame.offGrip() == Grip.MOUTH || frame.offGrip() == Grip.FOOD || frame.offGrip() == Grip.CARRY)
            return Hand.OFF_HAND;
        if (frame.mainGrip() == Grip.MOUTH) return Hand.MAIN_HAND;
        if (frame.transfer().weight() >= .5f) return null;

        var motion = frame.player().getVehicle() instanceof AbstractMinecartEntity ? null : PonyHeldItems.motion(frame);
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
        // 抵消视角旋转和行走晃动，以画面半高为单位定位。
        matrices.loadIdentity();
        matrices.multiplyPositionMatrix(new Matrix4f(RenderSystem.getModelViewMatrix()).invert());
        float depth = 1.4f;
        float unit = depth / Math.abs(RenderSystem.getProjectionMatrix().m11());
        var stack = stack();
        boolean map = stack.isOf(Items.FILLED_MAP);
        boolean tool = PonyHeldItems.mouthItem(stack);
        boolean flat = map || tool || PonyHeldItems.flat(stack, frame.player());
        boolean block = stack.getItem() instanceof BlockItem;
        boolean weaponOrTool = tool || stack.isIn(ItemTags.TOOLS) || stack.isIn(COMMON_TOOLS)
                || stack.isIn(ConventionalItemTags.BOWS) || stack.isIn(ConventionalItemTags.SPEARS)
                || stack.isIn(ConventionalItemTags.SHEARS) || stack.isIn(ConventionalItemTags.SHIELDS);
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
        if (tool && left()) matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180));
        if (stack.isOf(Items.TRIDENT)) {
            float windup = PonyTridentVisuals.sample(frame.player(), frame.player().age + (double) delta).windup();
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-78 + 10 * windup - 8 * swing));
            matrices.scale(unit * .76f, unit * .76f, unit * .76f);
            // 三叉戟模型从 -4 延伸到 27 像素，取整支的中心。
            matrices.translate(.5, .5 + 11.5 / 16, .5);
            return;
        }
        if (tool) matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-27 + 14 * swing));
        else if (!flat) matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(30));
        if (frame.consumption().hand() == hand)
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(frame.consumption().pitch()));
        matrices.scale(scale, scale, scale);
    }
}
