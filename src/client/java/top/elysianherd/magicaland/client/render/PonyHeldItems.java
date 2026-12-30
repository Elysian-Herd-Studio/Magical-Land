package top.elysianherd.magicaland.client.render;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.*;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.RotationAxis;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.RenderUtil;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.animation.ClientAirMotion;
import top.elysianherd.magicaland.client.animation.ClientSleep;
import top.elysianherd.magicaland.client.animation.ClientStorm;
import top.elysianherd.magicaland.client.animation.ClientSwim;
import top.elysianherd.magicaland.client.animation.ClientWingFlight;
import top.elysianherd.magicaland.client.animation.ClientBrake;
import top.elysianherd.magicaland.client.animation.PonyDirectionalGait;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.render.PonyGrips.Kind;
import top.elysianherd.magicaland.client.render.PonyGrips.Pose;
import top.elysianherd.magicaland.client.render.PonyGrips.Use;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;

import java.util.Map;
import java.util.WeakHashMap;

/** 非魔法持物只影响模型展示，沿用玩家已有的主副手与挥动状态。 */
public final class PonyHeldItems {
    public enum Grip {
        NONE, MOUTH, BOW, SHIELD, GUARD, BITE, CARRY, WING, FOOD, AIR, SATCHEL;

        boolean feeds() { return this == FOOD || this == WING || this == AIR; }
        boolean posed() { return this == CARRY || this == BOW || feeds(); }
        boolean shield() { return this == SHIELD || this == GUARD; }
    }
    public record Consumption(Hand hand, UseAction action, float ticks) {
        public static final Consumption NONE = new Consumption(null, UseAction.NONE, 0);
        float pitch() {
            if (hand == null || (action != UseAction.EAT && action != UseAction.DRINK)) return 0;
            double phase = ticks * Math.PI * 2 / (action == UseAction.DRINK ? 10 : 8);
            return (float) Math.toRadians(action == UseAction.DRINK ? 28 + 2 * Math.sin(phase) : 24 + 3 * Math.sin(phase));
        }
    }
    public record Frame(AbstractClientPlayerEntity player, ItemStack main, ItemStack off,
                        Grip mainGrip, Grip offGrip, boolean mainLeft, float swing, Hand swingingHand,
                        Consumption consumption, Pose pose, boolean wings, PonyCarryMotion.Transfer transfer) {
        public static final Frame NONE = new Frame(null, ItemStack.EMPTY, ItemStack.EMPTY, Grip.NONE, Grip.NONE, false, 0, Hand.MAIN_HAND, Consumption.NONE, Pose.BUSY, false, PonyCarryMotion.Transfer.NONE);
        public boolean ground() { return pose.canTransfer(); }
        boolean bow() { return mainGrip == Grip.BOW || offGrip == Grip.BOW; }
        boolean canGuard() { return mainGrip == Grip.GUARD || offGrip == Grip.GUARD; }
        boolean guarding() {
            return ground() && player != null && player.isUsingItem() && (player.getActiveHand() == Hand.MAIN_HAND
                    ? mainGrip == Grip.GUARD : offGrip == Grip.GUARD);
        }
        boolean flying() { return mainGrip == Grip.AIR || offGrip == Grip.AIR; }
        boolean stowedTool() { return mainGrip == Grip.WING && mouthItem(main); }
        boolean usesCarryPose() {
            return ground() || mainGrip.posed() || offGrip.posed();
        }
        boolean hasSatchel() {
            if (offGrip == Grip.SATCHEL) return true;
            return !wings && !offGrip.shield() && !off.isEmpty() && player != null
                    && player.isUsingItem() && player.getActiveHand() == Hand.OFF_HAND
                    && (pose != Pose.FLIGHT || !main.isEmpty() || mouthItem(off));
        }
        ItemStack stowedItem() { return offGrip == Grip.SATCHEL ? off : ItemStack.EMPTY; }
        Hand airHand() {
            return offGrip == Grip.AIR || main.isEmpty() && offGrip == Grip.WING ? Hand.OFF_HAND : Hand.MAIN_HAND;
        }
        ItemStack airItem() { return airHand() == Hand.OFF_HAND ? off : main; }
        boolean wingBlock(boolean flat) {
            return wings && !flat && airHand() == Hand.OFF_HAND && off.getItem() instanceof BlockItem;
        }
        Item transferItem() {
            if ((pose != Pose.GROUND && pose != Pose.FLIGHT) || stowedTool() || bow()) return null;
            if (!main.isEmpty() && !off.isEmpty() && !offGrip.shield()) {
                if (!wings || airHand() != Hand.MAIN_HAND || offGrip != Grip.NONE && offGrip != Grip.WING) return null;
            }
            Grip grip = airHand() == Hand.MAIN_HAND ? mainGrip : offGrip;
            if (grip != Grip.AIR && grip != Grip.CARRY && grip != Grip.WING) return null;
            var stack = airItem();
            return stack.isEmpty() || stack.isOf(Items.SPYGLASS) ? null : stack.getItem();
        }
        PonyCarryMotion.Meal activeMeal() {
            if (consumption.hand() == null) return PonyCarryMotion.Meal.NONE;
            Grip grip = consumption.hand() == Hand.MAIN_HAND ? mainGrip : offGrip;
            if (!grip.feeds()) return PonyCarryMotion.Meal.NONE;
            var stack = player.getActiveItem();
            var food = stack.get(DataComponentTypes.FOOD);
            return PonyCarryMotion.Meal.active(consumption.hand(), consumption.action(), consumption.ticks(),
                    Math.max(1, stack.getMaxUseTime(player)), food != null && food.getEatTicks() < 32);
        }
        public boolean raises(boolean left) {
            return transfer.left() == left && transfer.raise() > .05f;
        }
        public float mouthSwing() {
            return swingingHand == Hand.MAIN_HAND && mainGrip == Grip.MOUTH
                    || swingingHand == Hand.OFF_HAND && offGrip == Grip.MOUTH ? swing : 0;
        }
    }

    private PonyHeldItems() {}
    private static boolean supportLeft(boolean mainLeft, Grip offGrip) {
        return offGrip.shield() || offGrip == Grip.SATCHEL ? mainLeft : !mainLeft;
    }

    public static boolean mouthItem(ItemStack stack) {
        Item item = stack.getItem();
        return !stack.isEmpty() && (item instanceof ToolItem || item instanceof TridentItem
                || item instanceof ShearsItem || item instanceof FishingRodItem || item instanceof FlintAndSteelItem
                || item instanceof BrushItem);
    }

    private static final Map<AbstractClientPlayerEntity, PonyCarryMotion> MOTION = new WeakHashMap<>();

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || !Config.getInstance().replacePlayerModel) {
                MOTION.clear();
                PonyBodyYaw.clear();
                ShieldMotion.clear();
                return;
            }
            if (client.isPaused()) return;
            MOTION.keySet().removeIf(p -> p.isRemoved() || p.getWorld() != client.world);
            for (var player : client.world.getPlayers()) {
                if (player.isUsingItem() || PonyBodyYaw.tracking(player))
                    PonyBodyYaw.tick(player, pose(player) == Pose.GROUND);
                if (player.getMainHandStack().isEmpty() && player.getOffHandStack().isEmpty()
                        && !player.isUsingItem() && !MOTION.containsKey(player)) {
                    ShieldMotion.forget(player);
                    continue;
                }
                var frame = frame(player, PonyFlightVisuals.config(player), 0);
                ShieldMotion.tick(player, frame);
                if (!frame.pose.tracksMotion() || !frame.usesCarryPose()) {
                    MOTION.remove(player);
                    continue;
                }
                var use = frame.activeMeal();
                boolean active = use.hand() != null;
                var state = MOTION.get(player);
                var item = frame.transferItem();
                if (!active && frame.mainGrip != Grip.CARRY && frame.mainGrip != Grip.WING && item == null
                        && (!frame.flying() || frame.airItem().isEmpty())
                        && (state == null || state.hand() == null)) {
                    MOTION.remove(player);
                    continue;
                }
                if (state == null) state = MOTION.computeIfAbsent(player, p -> new PonyCarryMotion());
                var old = state.hand() == null ? ItemStack.EMPTY : player.getStackInHand(state.hand());

                Hand glass = frame.flying() && frame.airItem().isOf(Items.SPYGLASS) ? frame.airHand() : null;
                state.flight(player.age, frame.flying(), active ? null : item,
                        glass, glass != null && player.isUsingItem() && player.getActiveHand() == glass, player.isOnGround());
                if (!active && old.isEmpty()) state.finishLastBite();
                boolean feeding = frame.mainGrip == Grip.FOOD;
                boolean carrying = frame.ground() && (feeding || frame.mainGrip == Grip.CARRY && !active);
                state.observe(player.age, carrying ? frame.main.getItem() : null,
                        supportLeft(frame.mainLeft, frame.offGrip), feeding || moving(player)
                                || ClientSleep.waking(player) || ClientAirMotion.clip(player) != null
                                || ClientBrake.clip(player) != null,
                        active ? player.getActiveItem().getItem() : null,
                        use, sameMeal(frame, state) && remainder(old, state));
                var meal = state.meal(player.age);
                state.stowTool(player.age, frame.stowedTool(), active || meal.reach() > .35f);
                boolean dash = frame.wings && item != null && frame.flying() && ClientWingFlight.dashing(player);
                boolean busy = !frame.flying() || meal.hand() != null
                        || Float.isFinite(state.passTime(player.age, item));
                state.sprint.observe(player.age, frame.wings ? item : null, dash, busy);
            }
        });
    }

    private static boolean sameMeal(Frame frame, PonyCarryMotion state) {
        if (frame.ground() && frame.wings && state.hand() == Hand.OFF_HAND
                && (frame.mainGrip == Grip.MOUTH || frame.mainGrip == Grip.CARRY)) return false;
        return !frame.flying() || frame.airItem().isEmpty() || state.hand() == frame.airHand();
    }

    private static boolean remainder(ItemStack stack, PonyCarryMotion state) {
        return stack.isEmpty() || stack.getItem() == state.food()
                || stack.isOf(Items.GLASS_BOTTLE) || stack.isOf(Items.BUCKET) || stack.isOf(Items.BOWL);
    }

    private static boolean moving(AbstractClientPlayerEntity player) {
        if (player == MinecraftClient.getInstance().player)
            return player.forwardSpeed != 0 || player.sidewaysSpeed != 0;
        String action = ClientNetworkHandler.getRemoteAnimation(player.getUuid(), "controller");
        if (action != null && !action.isEmpty())
            return action.contains("walk") || action.equals("run") || PonyDirectionalGait.sneaking(action);
        return Math.abs(player.getX() - player.prevX) + Math.abs(player.getZ() - player.prevZ) > .001;
    }

    public static boolean needsHoofSupport(AbstractClientPlayerEntity player) {
        Frame pose = frame(player, PonyFlightVisuals.config(player), 0);
        if (pose.guarding() || pose.transfer.lock() > 0) return true;
        var motion = motion(pose);
        return motion != null && Float.isFinite(motion.passTime(player.age, pose.transferItem()));
    }

    static boolean flat(ItemStack stack, AbstractClientPlayerEntity player) {
        return stack.isOf(Items.TRIDENT)
                || !MinecraftClient.getInstance().getItemRenderer().getModel(stack, player.getWorld(), player, player.getId()).hasDepth();
    }

    static ModelTransformationMode carryMode(ItemStack stack) {
        // 收纳用平面三叉戟。咬柄和投掷仍用手持模型。
        return stack.isOf(Items.TRIDENT) ? ModelTransformationMode.GUI : ModelTransformationMode.NONE;
    }

    static PonyCarryMotion motion(Frame frame) {
        return frame.pose.tracksMotion() ? MOTION.get(frame.player) : null;
    }

    private static Pose pose(AbstractClientPlayerEntity player) {
        if (player.hasVehicle()) return Pose.BUSY;
        if (ClientStorm.active(player) || !EmoteClient.action(player).isEmpty()) return Pose.EMOTE;
        if (player != MinecraftClient.getInstance().player) {
            String action = ClientNetworkHandler.getRemoteAnimation(player.getUuid(), "controller");
            if ("swim".equals(action) || "swim_hold".equals(action)) return Pose.BUSY;
        }
        if (player.isSwimming() || ClientSwim.active(player)) return Pose.BUSY;
        if (player.isTouchingWater())
            return player.isOnGround() && !player.isSubmergedInWater() ? Pose.WADE : Pose.BUSY;
        if (!PonyFlightVisuals.eligible(player)) return Pose.BUSY;
        return PonyFlightVisuals.flying(player) ? Pose.FLIGHT : Pose.GROUND;
    }

    private static Kind kind(ItemStack stack, AbstractClientPlayerEntity player, boolean checkFlat) {
        if (stack.isEmpty()) return Kind.EMPTY;
        if (stack.getItem() instanceof ShieldItem) return Kind.SHIELD;
        if (stack.getItem() instanceof RangedWeaponItem) return Kind.BOW;
        if (mouthItem(stack)) return Kind.TOOL;
        return checkFlat && flat(stack, player) ? Kind.FLAT : Kind.ITEM;
    }

    private static Use use(AbstractClientPlayerEntity player, Consumption meal) {
        if (!player.isUsingItem()) return Use.NONE;
        if (player.getActiveHand() == Hand.OFF_HAND) return meal.hand == null ? Use.OFF : Use.EAT_OFF;
        if (meal.hand != null) return Use.EAT_MAIN;
        return player.getActiveItem().isOf(Items.SPYGLASS) ? Use.SCOPE_MAIN : Use.MAIN;
    }

    public static boolean hideForSleep(AbstractClientPlayerEntity player) {
        return player.isSleeping() || player.getPose() == net.minecraft.entity.EntityPose.SLEEPING;
    }

    public static Frame frame(AbstractClientPlayerEntity player, ModelConfig config, float partialTick) {
        if (config == null || config.showHorn || player == null || !player.isAlive()
                || player.isInvisible() || player.isSpectator() || hideForSleep(player)) return Frame.NONE;
        var main = player.getMainHandStack();
        var off = player.getOffHandStack();
        var meal = consumption(player, partialTick);
        Pose pose = pose(player);
        boolean wings = config.showWings;
        boolean mainLeft = player.getMainArm() == Arm.LEFT;
        Kind primary = kind(main, player, wings && pose != Pose.FLIGHT && pose != Pose.EMOTE);
        Kind secondary = kind(off, player, false);
        Use use = use(player, meal);
        double tick = player.age + (double) partialTick;
        var state = pose.tracksMotion() ? MOTION.get(player) : null;
        boolean recovering = wings && pose.canTransfer() && state != null
                && use == Use.NONE && !(player.handSwinging && player.preferredHand == Hand.MAIN_HAND)
                && (primary == Kind.TOOL && state.toolWeight(tick) > 0 || state.hand() == Hand.OFF_HAND
                    && remainder(off, state) && state.meal(tick).hand() != null);
        // 最后一口吃完后，原来那只手继续带动双蹄收回。
        if (pose == Pose.FLIGHT && state != null && use == Use.NONE && state.finishingInAir(tick)) {
            if (state.hand() == Hand.MAIN_HAND && main.isEmpty()) use = Use.FINISH_MAIN;
            if (state.hand() == Hand.OFF_HAND && off.isEmpty()) use = Use.FINISH_OFF;
        }
        boolean guard = (primary == Kind.SHIELD || secondary == Kind.SHIELD)
                && pose == Pose.GROUND && !ClientSleep.waking(player);
        boolean bracing = guard && secondary == Kind.SHIELD && (use.offhand()
                || use == Use.NONE && ShieldMotion.lowering(player, !mainLeft, wings));
        var grips = PonyGrips.resolve(pose, primary, secondary, wings, use,
                guard ? Grip.GUARD : Grip.SHIELD, bracing, recovering);
        var transfer = PonyCarryMotion.Transfer.NONE;
        if (grips.main() == Grip.BOW || grips.off() == Grip.BOW)
            transfer = PonyCarryMotion.Transfer.bow(grips.main() == Grip.BOW ? mainLeft : !mainLeft);
        else if (state != null && pose.canTransfer() && (grips.main() == Grip.CARRY || grips.main() == Grip.FOOD))
            transfer = state.transfer(tick, main.getItem(), supportLeft(mainLeft, grips.off()));
        else if (state != null && grips.main() == Grip.AIR && !main.isEmpty() && meal.hand == null)
            transfer = state.launchTransfer(tick, main.getItem());
        return new Frame(player, main, off, grips.main(), grips.off(), mainLeft,
                player.getHandSwingProgress(partialTick), player.preferredHand == null ? Hand.MAIN_HAND : player.preferredHand,
                meal, pose, wings, transfer);
    }

    static PonyCarryMotion.Meal meal(Frame frame, double tick) {
        var state = motion(frame);
        if (frame.consumption.hand() != null) return frame.activeMeal();
        if (state == null || state.hand() == null || !sameMeal(frame, state)) return PonyCarryMotion.Meal.NONE;
        var stack = frame.player.getStackInHand(state.hand());
        Grip grip = state.hand() == Hand.MAIN_HAND ? frame.mainGrip : frame.offGrip;
        boolean finishing = grip.feeds() || grip == Grip.CARRY || grip == Grip.NONE && stack.isEmpty();
        if (!finishing || !remainder(stack, state)) return PonyCarryMotion.Meal.NONE;
        return state.meal(tick);
    }

    static Consumption consumption(AbstractClientPlayerEntity player, float partialTick) {
        if (!player.isUsingItem()) return Consumption.NONE;
        ItemStack stack = player.getActiveItem();
        int timeLeft = player.getItemUseTimeLeft();
        if (stack.isEmpty() || timeLeft <= 0) return Consumption.NONE;
        UseAction action = stack.getUseAction();
        if (action != UseAction.EAT && action != UseAction.DRINK) return Consumption.NONE;
        float partial = Float.isFinite(partialTick) ? Math.max(0, Math.min(1, partialTick)) : 0;
        int duration = stack.getMaxUseTime(player);
        float ticks = Math.max(0, Math.min(duration, duration - timeLeft + partial));
        return new Consumption(player.getActiveHand(), action, ticks);
    }

    static void renderAtBone(MatrixStack matrices, GeoBone bone, VertexConsumerProvider buffers,
                             Frame frame, int light, int overlay) {
        if (frame.player == null || bone.isHidden() || !"Head".equals(bone.getName())) return;
        renderHand(matrices, bone, buffers, frame, frame.main, frame.mainGrip, frame.mainLeft, light, overlay, 0);
        renderHand(matrices, bone, buffers, frame, frame.off, frame.offGrip, !frame.mainLeft, light, overlay, 1);
    }

    private static void renderHand(MatrixStack matrices, GeoBone bone, VertexConsumerProvider buffers,
                                   Frame frame, ItemStack stack, Grip grip, boolean left, int light, int overlay, int hand) {
        if (grip != Grip.MOUTH && grip != Grip.BITE) return;
        matrices.push();
        try {
            RenderUtil.prepMatrixForBone(matrices, bone);
            if (grip == Grip.BITE) {
                PonyCarryPose.multiply(matrices, PonyCarryPose.mouthItem(new org.joml.Matrix4f(),
                        left ? -1 : 1, flat(stack, frame.player)));
            } else if (stack.getItem() instanceof TridentItem) {
                matrices.translate(0, 22.05 / 16, -11.5 / 16);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(left ? -12 : 12));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 90 : -90));
                matrices.scale(.68f, .68f, .68f);
                // NONE 使用三维三叉戟；抵消物品渲染偏移，让柄中段落在嘴边。
                matrices.translate(.5, 1.40625, .5);
            } else {
                PonyCarryPose.multiply(matrices, PonyCarryPose.toolGrip(left ? -1 : 1));
            }
            MinecraftClient.getInstance().getItemRenderer().renderItem(frame.player, stack, ModelTransformationMode.NONE,
                    left, matrices, buffers, frame.player.getWorld(), light, overlay, frame.player.getId() * 2 + hand);
        } finally { matrices.pop(); }
    }
}
