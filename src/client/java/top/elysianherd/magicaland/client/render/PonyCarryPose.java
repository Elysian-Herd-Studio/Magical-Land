package top.elysianherd.magicaland.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.UseAnim;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.util.RenderUtil;
import top.elysianherd.magicaland.client.animation.ClientWingFlight;
import top.elysianherd.magicaland.client.animation.ClientAetherFlight;
import top.elysianherd.magicaland.client.render.PonyHeldItems.Grip;

/** 先在 Body 空间求出嘴和蹄的位置，翅膀和物品共用同一帧的结果。 */
final class PonyCarryPose {
    private static final float DEG = (float) (Math.PI / 180);
    private final Matrix4f body, neck, head;
    private final PonyCarryLeg leg;
    private final PonyFlightCarry air;
    private final Matrix4f main, off;
    private PonyCarryWing leftWing, rightWing;

    PonyCarryPose(PoseStack stack, GeoBone root, GeoModel<?> model, GeoBone n, GeoBone h,
                  PonyHeldItems.Frame frame, PonyCarryMotion.Meal meal, float flightPitch, float nod, double tick) {
        stack.pushPose();
        try {
            RenderUtil.prepMatrixForBone(stack, root);
            body = new Matrix4f(stack.last().pose());
        } finally { stack.popPose(); }
        var motion = PonyHeldItems.motion(frame);
        var item = frame.transferItem();
        float pass = motion == null || meal.hand() != null ? Float.POSITIVE_INFINITY : motion.passTime(tick, item);
        if (frame.flying() || Float.isFinite(pass)) {
            float rest = ClientWingFlight.active(frame.player()) ? 72 : 90;
            float wave = frame.wings() ? model.getBone("RForeLeg")
                    .map(b -> Math.max(-7.5f, Math.min(4.4f, rest - b.getRotX() / DEG))).orElse(0f) : 0;
            leg = null;
            var stackItem = frame.airItem();
            boolean flat = meal.hand() != null || stackItem.isEmpty() || stackItem.is(Items.SPYGLASS)
                    || PonyHeldItems.flat(stackItem, frame.player());
            air = new PonyFlightCarry(frame, meal, n, h, flightPitch, wave, nod, tick, pass,
                    motion == null ? 0 : motion.scopeAmount(tick), flat,
                    motion == null || !frame.wings() ? PonySprintCarry.Pose.NONE : motion.sprint.sample(tick, item));
            if (!frame.wings() && ClientAetherFlight.hoisted(frame.player()))
                air.hang(root.getRotX(), pass, meal);
            if (stackItem.isEmpty() && meal.hand() != null) {
                float settle = 1 - meal.flightLift();
                settleLeg(model, air, "L", settle);
                settleLeg(model, air, "R", settle);
            }
            neck = air.neck;
            head = air.head;
            boolean primary = frame.airHand() == InteractionHand.MAIN_HAND;
            if ((primary ? frame.mainGrip() : frame.offGrip()) == Grip.WING) {
                var folded = frame.wingBlock(flat)
                        ? new PonyCarryWing(air.left, chestOffset(frame.player()), PonyFlightCarry.wingProgress(pass))
                        : new PonyCarryWing(air.left, null, 0, 0);
                if (air.left) leftWing = folded;
                else rightWing = folded;
            }
            main = primary ? air.item : null;
            off = primary ? hand(frame.player(), frame.off(), frame.offGrip(), !frame.mainLeft(),
                    PonyCarryMotion.Transfer.NONE, null, meal, false, 0) : air.item;
            return;
        }
        air = null;
        var transfer = frame.transfer();
        boolean left = meal.hand() == InteractionHand.MAIN_HAND ? frame.mainLeft() : !frame.mainLeft();
        Grip mealGrip = meal.hand() == InteractionHand.MAIN_HAND ? frame.mainGrip() : frame.offGrip();
        boolean feedingWing = frame.wings() && mealGrip != Grip.FOOD && mealGrip != Grip.CARRY;
        var eating = meal.hand() != null ? new PonyMealPose(meal, left, feedingWing) : null;
        float dip = transfer.dip(), sign = transfer.left() ? 1 : -1;
        var neckRotation = rotation(n).lerp(new Vector3f(-8, sign * 9, 0).mul(DEG), dip);
        var headRotation = rotation(h).lerp(new Vector3f(-3, sign * 9, -sign).mul(DEG), dip);
        if (eating != null) {
            neckRotation.x += eating.neckPitch;
            headRotation.add(eating.headPitch, eating.yaw, eating.roll);
        }
        neck = bone(new Matrix4f(), n, neckRotation, 0, eating == null ? 0 : eating.neckZ);
        head = bone(neck, h, headRotation, eating == null ? 0 : eating.headY, 0);
        if (nod != 0) head.translate(0, 22.5f, -4.5f).rotateX(-nod * DEG).translate(0, -22.5f, 4.5f);
        Vector3f bite = head.transformPosition(new Vector3f(0, 20.52f, -12.52f));
        leg = transfer.lock() > 0 ? raiseLeg(model, transfer, bite) : null;
        float mouth = motion == null || item == null ? 0 : motion.mouthHold(tick, item);
        main = frame.stowedTool() ? stowTool(frame, motion == null ? 0 : motion.toolWeight(tick))
                : hand(frame.player(), frame.main(), frame.mainGrip(), frame.mainLeft(), transfer,
                        meal.hand() == InteractionHand.MAIN_HAND ? eating : null, meal, feedingWing, mouth);
        off = hand(frame.player(), frame.off(), frame.offGrip(), !frame.mainLeft(), transfer,
                meal.hand() == InteractionHand.OFF_HAND ? eating : null, meal, feedingWing,
                frame.airHand() == InteractionHand.OFF_HAND ? mouth : 0);
    }

    static Vector3f rotation(GeoBone bone) {
        return new Vector3f(bone.getRotX(), bone.getRotY(), bone.getRotZ());
    }

    static Matrix4f bone(Matrix4f parent, GeoBone bone, Vector3f rotation, float dy, float dz) {
        float px = bone.getPivotX(), py = bone.getPivotY(), pz = bone.getPivotZ();
        return new Matrix4f(parent).translate(px - bone.getPosX(), py + bone.getPosY() + dy, pz + bone.getPosZ() + dz)
                .rotateZYX(rotation.z, rotation.y, rotation.x)
                .scale(bone.getScaleX(), bone.getScaleY(), bone.getScaleZ()).translate(-px, -py, -pz);
    }

    // 最后一口咽下时，沿当前飞行动画的三个关节回到空手姿势。
    private static void settleLeg(GeoModel<?> model, PonyFlightCarry air, String side, float weight) {
        if (weight <= 0) return;
        var target = new Matrix4f();
        for (String part : new String[]{"ForeLeg", "FrontCalf", "FrontHoof"}) {
            String name = side + part;
            var joint = model.getBone(name).orElse(null);
            if (joint == null) return;
            target = bone(target, joint, rotation(joint), 0, 0);
            var held = air.transform(name, false);
            var pivot = new Vector3f(joint.getPivotX(), joint.getPivotY(), joint.getPivotZ());
            var rest = new Matrix4f(target).translate(pivot);
            held.set(blend(held.translate(pivot), rest, weight)).translate(pivot.negate());
        }
    }

    private static PonyCarryLeg raiseLeg(GeoModel<?> model, PonyCarryMotion.Transfer t, Vector3f bite) {
        String side = t.left() ? "L" : "R";
        GeoBone upper = model.getBone(side + "ForeLeg").orElse(null);
        GeoBone calf = model.getBone(side + "FrontCalf").orElse(null);
        GeoBone hoof = model.getBone(side + "FrontHoof").orElse(null);
        if (upper == null || calf == null || hoof == null) return null;
        Matrix4f a = bone(new Matrix4f(), upper, rotation(upper), 0, 0);
        Matrix4f b = bone(a, calf, rotation(calf), 0, 0);
        Matrix4f c = bone(b, hoof, rotation(hoof), 0, 0);
        return new PonyCarryLeg(t.left(), a, b, c, bite, t.raise(), t.dip(), t.lock(), t.release());
    }

    private Matrix4f hand(AbstractClientPlayer player, ItemStack stack, Grip grip, boolean left, PonyCarryMotion.Transfer transfer,
                          PonyMealPose eating, PonyCarryMotion.Meal meal, boolean wings, float mouth) {
        if (grip == Grip.BOW && leg != null)
            return hoofItem(leg, left ? -1 : 1, true).rotateY(left ? (float) Math.PI : 0);
        boolean wing = grip == Grip.WING || eating != null && wings;
        if (!wing && grip != Grip.CARRY && grip != Grip.FOOD && eating == null) return null;
        float side = left ? -1 : 1;
        boolean flat = stack.isEmpty() || (wing && !(stack.getItem() instanceof BlockItem)) || PonyHeldItems.flat(stack, player);
        Matrix4f rest = !wing ? mouthItem(head, side, flat)
                : flat ? wingItem(stack, side) : wingBlock(player, side);
        if (eating != null) eating.locate(head, rest, !stack.isEmpty());
        if (wing) {
            var held = !flat && eating == null
                    ? new PonyCarryWing(left, chestOffset(player), mouth)
                    : new PonyCarryWing(left, eating == null ? null : eating.tip, meal.reach(), meal.open());
            if (left) leftWing = held;
            else rightWing = held;
        }
        if (stack.isEmpty()) return null;
        if (eating == null && mouth > 0) {
            var bite = PonyFlightCarry.bittenItem(stack, head, flat);
            return wing ? wingPass(rest, bite, mouth, side) : blend(rest, bite, mouth);
        }
        var item = eating == null ? rest : eating.item;
        return !wing && leg != null && transfer.weight() > 0
                ? blend(item, hoofItem(leg, side, flat), transfer.weight()) : item;
    }

    private Matrix4f stowTool(PonyHeldItems.Frame frame, float weight) {
        boolean left = frame.mainLeft();
        float side = left ? -1 : 1;
        float armor = chestOffset(frame.player());
        var folded = new PonyCarryWing(left, armor, 1);
        if (left) leftWing = folded;
        else rightWing = folded;
        var pocket = wingItem(frame.main(), side).translateLocal(side * armor, 0, 0);
        if (weight >= 1) return pocket;
        return wingPass(pocket, new Matrix4f(head).mul(toolGrip(side)), 1 - weight, side);
    }

    static Matrix4f toolGrip(float side) {
        // 工具柄靠近图标左下角。
        return new Matrix4f().translation(0, 22.05f, -11.5f)
                .rotateY(side * 15 * DEG).rotateZ(-side * 25 * DEG).scale(.68f).translate(4, 4, 0);
    }

    static Matrix4f mouthItem(Matrix4f head, float side, boolean flat) {
        return new Matrix4f(head).translate(0, 20.52f, -12.52f)
                .rotateY(side * (flat ? -28 : 7) * DEG).rotateX(6 * DEG).scale(flat ? .42f : .26f);
    }

    static Matrix4f hoofItem(PonyCarryLeg leg, float side, boolean flat) {
        return new Matrix4f().translation(leg.item()).rotateY(side * (flat ? -42 : -7) * DEG).scale(flat ? .42f : .26f);
    }

    private static float chestOffset(AbstractClientPlayer player) {
        return player != null && player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ArmorItem ? .6f : 0;
    }

    static Matrix4f wingBlock(AbstractClientPlayer player, float side) {
        return new Matrix4f().translation(side * (5.27f + chestOffset(player)), 17.94f, -3.75f).scale(2.5f / 16);
    }

    static Matrix4f wingPass(Matrix4f wing, Matrix4f mouth, float progress, float side) {
        var pose = blend(wing, mouth, progress);
        float arc = (float) Math.sin(Math.PI * progress);
        return pose.translateLocal(side * 3.9f * arc, 1.4f * arc, -3.65f * arc);
    }

    static Matrix4f wingItem(ItemStack stack, float side) {
        boolean bottle = stack.is(Items.GLASS_BOTTLE) || stack.getUseAnimation() == UseAnim.DRINK;
        if (bottle) return new Matrix4f().translation(side * 4.25f, 16.95f, -3.52f)
                .rotateY(-side * 90 * DEG).scale(.38f);
        if (stack.is(Items.TORCH) || stack.is(Items.SOUL_TORCH) || stack.is(Items.REDSTONE_TORCH))
            return new Matrix4f().translation(side * 4.30f, 18.05f, -3.05f)
                    .rotateZ(-side * .65f * DEG).rotateX(9 * DEG).rotateY(-side * 90 * DEG).scale(.48f);
        return new Matrix4f().translation(side * 4.29f, 16.58f, -4.16f)
                .rotateY(-side * 1.1f * DEG).rotateX(-11 * DEG).rotateY(-side * 90 * DEG).scale(.41f);
    }

    static Matrix4f blend(Matrix4f a, Matrix4f b, float t) {
        if (t <= 0) return new Matrix4f(a);
        if (t >= 1) return new Matrix4f(b);
        return new Matrix4f().translationRotateScale(
                a.getTranslation(new Vector3f()).lerp(b.getTranslation(new Vector3f()), t),
                a.getUnnormalizedRotation(new Quaternionf()).normalize().slerp(b.getUnnormalizedRotation(new Quaternionf()).normalize(), t),
                a.getScale(new Vector3f()).lerp(b.getScale(new Vector3f()), t));
    }

    boolean scope(PonyFacePose face, String style) {
        return air != null && air.scope > 0 && face.scope(style, air.scope, air.left);
    }

    PonyCarryWing wing(String name) {
        return switch (name) {
            case "LClosedWing", "LOpendWing", "LOpendWing01" -> leftWing;
            case "RClosedWing", "ROpendWing", "ROpendWing01" -> rightWing;
            default -> null;
        };
    }

    PonyHeldItemPose apply(PoseStack stack, GeoBone bone, boolean firstPerson) {
        String name = bone.getName();
        PonyCarryWing wing = wing(name);
        Matrix4f pose = switch (name) {
            case "Neck" -> neck;
            case "Head" -> head;
            default -> wing != null ? wing.transform(name) : air != null ? air.transform(name, firstPerson)
                    : leg != null ? leg.transform(name, firstPerson) : null;
        };
        return pose == null ? null : PonyHeldItemPose.place(stack, bone, body, pose);
    }

    static void multiply(PoseStack stack, Matrix4f pixels) {
        var entry = stack.last();
        entry.pose().scale(1f / 16).mul(pixels).scale(16);
        var position = entry.pose();
        float determinant = Math.abs(position.determinant3x3());
        if (determinant > 1e-12f) position.normal(entry.normal()).scale((float) Math.cbrt(determinant));
    }

    void render(PoseStack stack, MultiBufferSource buffers, PonyHeldItems.Frame frame, InteractionHand inView, boolean firstPerson, int light, int overlay) {
        if (main != null && firstPerson && leg != null && (frame.mainGrip() == Grip.BOW || PonyMouthItem.passesToHoof(frame))) {
            var held = firstPersonHoof(frame, true);
            if (inView == InteractionHand.MAIN_HAND) {
                if (frame.transfer().dip() > 0 || frame.transfer().weight() > 0)
                    PonyMouthItem.capture(new Matrix4f(body).scale(1f / 16).mul(held).scale(16));
            } else render(stack, buffers, frame, held, true, light, overlay);
        } else if (main != null && inView != InteractionHand.MAIN_HAND) {
            render(stack, buffers, frame, main, true, light, overlay);
        }
        if (off != null && inView != InteractionHand.OFF_HAND) {
            var held = firstPerson && leg != null && frame.offGrip() == Grip.BOW ? firstPersonHoof(frame, false) : off;
            render(stack, buffers, frame, held, false, light, overlay);
        }
    }

    private Matrix4f firstPersonHoof(PonyHeldItems.Frame frame, boolean primary) {
        boolean boots = frame.player().getItemBySlot(EquipmentSlot.FEET).getItem() instanceof ArmorItem;
        var surface = leg.sole(boots);
        float side = (primary == frame.mainLeft()) ? -1 : 1;
        var stack = primary ? frame.main() : frame.off();
        if (frame.bow()) {
            // 用蹄面外缘托住弓下沿，平视时弓身留在准星外侧。
            return new Matrix4f().translation(surface).translate(side * .45f, 2.42f, -.7f)
                    .rotateY(-side * 28 * DEG).rotateZ(-side * 12 * DEG)
                    .rotateY(side < 0 ? (float) Math.PI : 0).scale(.32f);
        }
        if (PonyHeldItems.flat(stack, frame.player())) {
            float size = .22f;
            return new Matrix4f().translation(surface).translate(0, .5f * size + .015f, 0)
                    .rotateY(-side * 9 * DEG).rotateX(PonyMouthItem.flatPitch(stack)).scale(size);
        }
        float size = .26f * (stack.getItem() instanceof BlockItem ? .64f : .54f);
        return new Matrix4f().translation(surface).translate(0, 8 * size - .02f, 0)
                .rotateY(-side * 7 * DEG).scale(size);
    }

    private void render(PoseStack stack, MultiBufferSource buffers, PonyHeldItems.Frame frame,
                        Matrix4f matrix, boolean primary, int light, int overlay) {
        stack.pushPose();
        try {
            stack.last().pose().set(body);
            multiply(stack, matrix);
            var player = frame.player();
            var item = primary ? frame.main() : frame.off();
            Minecraft.getInstance().getItemRenderer().renderStatic(player, item,
                    PonyHeldItems.carryMode(item), primary == frame.mainLeft(), stack, buffers, player.level(),
                    light, overlay, player.getId() * 2 + (primary ? 0 : 1));
        } finally { stack.popPose(); }
    }
}
