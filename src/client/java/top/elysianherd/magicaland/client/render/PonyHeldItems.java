package top.elysianherd.magicaland.client.render;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.*;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.RotationAxis;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.RenderUtils;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.animation.ClientAirMotion;
import top.elysianherd.magicaland.client.animation.ClientSleep;
import top.elysianherd.magicaland.client.animation.ClientBrake;
import top.elysianherd.magicaland.client.animation.PonyDirectionalGait;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.emote.EmoteDefinitions;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;

import java.util.Map;
import java.util.WeakHashMap;

/** 非魔法持物只影响模型展示，沿用玩家已有的主副手与挥动状态。 */
public final class PonyHeldItems {
    public enum Grip {
        NONE, MOUTH, HOOF, SHIELD, GUARD, BITE, CARRY, WING, FOOD, AIR, SATCHEL;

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
                        Consumption consumption, boolean ground, boolean wings, PonyCarryMotion.Transfer transfer) {
        public static final Frame NONE = new Frame(null, ItemStack.EMPTY, ItemStack.EMPTY, Grip.NONE, Grip.NONE, false, 0, Hand.MAIN_HAND, Consumption.NONE, false, false, PonyCarryMotion.Transfer.NONE);
        boolean canGuard() { return mainGrip == Grip.GUARD || offGrip == Grip.GUARD; }
        boolean guarding() {
            return ground && player != null && player.isUsingItem() && (player.getActiveHand() == Hand.MAIN_HAND
                    ? mainGrip == Grip.GUARD : offGrip == Grip.GUARD);
        }
        boolean flying() { return mainGrip == Grip.AIR || offGrip == Grip.AIR; }
        boolean stowedTool() { return mainGrip == Grip.WING && mouthItem(main); }
        boolean usesCarryPose() {
            return ground || flying() || mainGrip == Grip.CARRY || mainGrip == Grip.FOOD || offGrip == Grip.CARRY
                    || offGrip == Grip.FOOD || mainGrip == Grip.WING || offGrip == Grip.WING;
        }
        boolean hasSatchel() {
            if (offGrip == Grip.SATCHEL) return true;
            if (wings || offGrip.shield() || off.isEmpty() || player == null) return false;
            return player.isUsingItem() && player.getActiveHand() == Hand.OFF_HAND
                    && (ground && canStowOffhand(off) || !ground && !main.isEmpty() && mainGrip == Grip.NONE && offGrip != Grip.NONE);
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
            if (stowedTool()) return null;
            if (!main.isEmpty() && !off.isEmpty() && !offGrip.shield()) {
                if (!wings || airHand() != Hand.MAIN_HAND || offGrip != Grip.NONE && offGrip != Grip.WING) return null;
            }
            Grip grip = airHand() == Hand.MAIN_HAND ? mainGrip : offGrip;
            if (grip != Grip.AIR && grip != Grip.CARRY && grip != Grip.WING) return null;
            var stack = airItem();
            return stack.isEmpty() || stack.isOf(Items.SPYGLASS) ? null : stack.getItem();
        }
        boolean feeding(Hand hand) {
            if (hand == null) return false;
            Grip grip = hand == Hand.MAIN_HAND ? mainGrip : offGrip;
            return grip == Grip.FOOD || grip == Grip.WING || grip == Grip.AIR;
        }
        PonyCarryMotion.Meal activeMeal() {
            if (!feeding(consumption.hand())) return PonyCarryMotion.Meal.NONE;
            var stack = player.getActiveItem();
            var food = stack.getItem().getFoodComponent();
            return PonyCarryMotion.Meal.active(consumption.hand(), consumption.action(), consumption.ticks(),
                    Math.max(1, stack.getMaxUseTime()), food != null && food.isSnack());
        }
        public boolean raises(boolean left) {
            return supports(left) || transfer.left() == left && transfer.raise() > .05f;
        }
        boolean supports(boolean left) {
            return hoof(mainLeft == left ? mainGrip : offGrip) && !usesSeatedGrip(player);
        }
        public float mouthSwing() {
            return swingingHand == Hand.MAIN_HAND && mainGrip == Grip.MOUTH
                    || swingingHand == Hand.OFF_HAND && offGrip == Grip.MOUTH ? swing : 0;
        }
        float consumingPitch(boolean left) {
            boolean main = mainLeft == left;
            return (main ? mainGrip : offGrip) == Grip.HOOF
                    && consumption.hand() == (main ? Hand.MAIN_HAND : Hand.OFF_HAND) ? consumption.pitch() : 0;
        }
    }

    private PonyHeldItems() {}
    private static boolean hoof(Grip grip) { return grip == Grip.HOOF; }
    private static boolean supportLeft(boolean mainLeft, Grip offGrip) {
        return hoof(offGrip) || offGrip.shield() || offGrip == Grip.SATCHEL ? mainLeft : !mainLeft;
    }

    public static boolean mouthItem(ItemStack stack) {
        Item item = stack.getItem();
        return !stack.isEmpty() && (item instanceof ToolItem || item instanceof TridentItem
                || item instanceof ShearsItem || item instanceof FishingRodItem || item instanceof FlintAndSteelItem
                || item instanceof BrushItem);
    }
    public static Grip grip(ItemStack stack, boolean mouthAvailable) {
        if (stack.isEmpty()) return Grip.NONE;
        if (stack.getItem() instanceof ShieldItem) return Grip.SHIELD;
        return mouthAvailable && mouthItem(stack) ? Grip.MOUTH : Grip.HOOF;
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
                    PonyBodyYaw.tick(player, groundPose(player));
                if (player.getMainHandStack().isEmpty() && player.getOffHandStack().isEmpty()
                        && !player.isUsingItem() && !MOTION.containsKey(player)) {
                    ShieldMotion.forget(player);
                    continue;
                }
                var frame = frame(player, PonyFlightVisuals.config(player), 0);
                ShieldMotion.tick(player, frame);
                if (!frame.usesCarryPose()) {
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
                boolean feeding = frame.mainGrip == Grip.FOOD;
                boolean carrying = feeding || frame.mainGrip == Grip.CARRY && !active;
                state.observe(player.age, carrying ? frame.main.getItem() : null,
                        supportLeft(frame.mainLeft, frame.offGrip), feeding || !frame.ground || moving(player)
                                || ClientSleep.waking(player) || ClientAirMotion.clip(player) != null
                                || ClientBrake.clip(player) != null,
                        active ? player.getActiveItem().getItem() : null,
                        use, sameMeal(frame, state) && remainder(old, state));
                var meal = state.meal(player.age);
                state.stowTool(player.age, frame.stowedTool(), active || meal.reach() > .35f);
                boolean dash = frame.wings && item != null && frame.flying() && PonyFlightVisuals.sprinting(player);
                boolean busy = !frame.flying() || meal.hand() != null
                        || Float.isFinite(state.passTime(player.age, item));
                state.sprint.observe(player.age, frame.wings ? item : null, dash, busy);
            }
        });
    }

    private static boolean sameMeal(Frame frame, PonyCarryMotion state) {
        if (frame.ground && frame.wings && state.hand() == Hand.OFF_HAND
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
        if (pose.guarding()) return true;
        if (hoof(pose.mainGrip) || hoof(pose.offGrip) || pose.transfer.lock() > 0) return true;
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

    static boolean stowable(ItemStack stack) {
        return grip(stack, true) == Grip.HOOF && !(stack.getItem() instanceof RangedWeaponItem);
    }

    private static boolean canStowOffhand(ItemStack stack) {
        return mouthItem(stack) || stowable(stack);
    }

    private static boolean offhandMeal(Consumption use, PonyCarryMotion state, ItemStack off, double tick) {
        if (use.hand() != null) return use.hand() == Hand.OFF_HAND;
        // 吃完后副手可能只剩空瓶、碗或空手，收翼动作仍要播完。
        return state != null && state.hand() == Hand.OFF_HAND && remainder(off, state)
                && state.meal(tick).hand() != null;
    }

    private static Grip flightGrip(ItemStack stack) {
        return stack.isEmpty() || stowable(stack) ? Grip.AIR : grip(stack, true);
    }

    static PonyCarryMotion motion(Frame frame) {
        return usesSeatedGrip(frame.player) ? null : MOTION.get(frame.player);
    }

    static boolean usesSeatedGrip(AbstractClientPlayerEntity player) {
        return seatedVehicle(player) && PonyBodyYaw.worldPose();
    }

    static boolean seatedVehicle(AbstractClientPlayerEntity player) {
        if (player == null) return false;
        var vehicle = player.getVehicle();
        return vehicle instanceof AbstractMinecartEntity || vehicle instanceof BoatEntity;
    }

    private static Grip seatedGrip(AbstractClientPlayerEntity player, ItemStack stack, Hand hand,
                                   boolean wings, Consumption use) {
        if (stack.isEmpty()) return Grip.NONE;
        if (stack.getItem() instanceof ShieldItem) return Grip.SHIELD;
        boolean using = player.isUsingItem() && player.getActiveHand() == hand;
        if (hand == Hand.OFF_HAND && !using) return wings ? Grip.WING : Grip.SATCHEL;
        if (use.hand() == hand) return Grip.FOOD;
        if (mouthItem(stack)) return Grip.MOUTH;
        return wings && !using && flat(stack, player) ? Grip.WING : Grip.CARRY;
    }

    private static boolean groundPose(AbstractClientPlayerEntity player) {
        if (!PonyFlightVisuals.eligible(player) || player.isSwimming()
                || PonyFlightVisuals.flying(player) || !EmoteClient.action(player).isEmpty()) return false;
        if (player == MinecraftClient.getInstance().player) return true;
        String action = ClientNetworkHandler.getRemoteAnimation(player.getUuid(), "controller");
        return !"swim".equals(action) && !"swim_hold".equals(action);
    }

    public static boolean hideForSleep(AbstractClientPlayerEntity player) {
        return player.isSleeping() || player.getPose() == net.minecraft.entity.EntityPose.SLEEPING;
    }

    public static Frame frame(AbstractClientPlayerEntity player, ModelConfig config, float partialTick) {
        return frame(player, config, partialTick, usesSeatedGrip(player));
    }

    static Frame frame(AbstractClientPlayerEntity player, ModelConfig config, float partialTick, boolean seated) {
        if (config == null || config.showHorn || player == null || !player.isAlive()
                || player.isInvisible() || player.isSpectator() || hideForSleep(player)) return Frame.NONE;
        var main = player.getMainHandStack();
        var off = player.getOffHandStack();
        var use = consumption(player.isUsingItem(), player.getActiveHand(), player.getActiveItem(),
                player.getItemUseTimeLeft(), partialTick);
        Grip primary = grip(main, true), secondary = grip(off, false);
        boolean ground = groundPose(player);
        String emote = EmoteClient.action(player);
        boolean air = !ground && !player.isSwimming() && PonyFlightVisuals.flying(player) && emote.isEmpty();
        boolean shield = primary.shield() || secondary.shield();
        boolean wings = config.showWings && (ground || air || shield);
        boolean usingOff = player.isUsingItem() && player.getActiveHand() == Hand.OFF_HAND;
        boolean offTool = mouthItem(off);
        var state = seated ? null : MOTION.get(player);
        double tick = player.age + (double) partialTick;
        if (!seated && usingOff && offTool) {
            secondary = Grip.MOUTH;
            if (primary == Grip.MOUTH) primary = Grip.NONE;
        }
        if (seated) {
            // 乘坐时前蹄保持坐姿，使用副手时优先让出嘴部。
            wings = config.showWings;
            primary = seatedGrip(player, main, Hand.MAIN_HAND, wings, use);
            secondary = seatedGrip(player, off, Hand.OFF_HAND, wings, use);
            if (usingOff && secondary != Grip.SHIELD && (primary == Grip.MOUTH || primary == Grip.CARRY))
                primary = Grip.NONE;
        } else if (ground) {
            if (!wings && canStowOffhand(off) && !usingOff)
                secondary = Grip.SATCHEL;
            else if (wings && (offTool ? !usingOff
                    : stowable(off) && (off.getItem() instanceof BlockItem || flat(off, player))))
                secondary = Grip.WING;
            boolean mainBusy = !usingOff && (player.isUsingItem()
                    || player.handSwinging && player.preferredHand == Hand.MAIN_HAND);
            boolean feedingOff = wings && !mainBusy && (secondary == Grip.WING || off.isEmpty())
                    && offhandMeal(use, state, off, tick);
            if (primary == Grip.MOUTH && wings && !mainBusy
                    && (feedingOff || state != null && state.toolWeight(tick) > 0)) {
                primary = Grip.WING;
            } else if (stowable(main)) {
                if (wings && flat(main, player)) primary = Grip.WING;
                else if (secondary != Grip.MOUTH && !feedingOff)
                    primary = use.hand() == Hand.MAIN_HAND ? Grip.FOOD : Grip.CARRY;
            }
        } else if ("nod".equals(emote) || "shake".equals(emote) || EmoteDefinitions.reaction(emote)) {
            // 动作占用前蹄时保留嘴里的工具与挎包，暂停蹄托持物。
            if (hoof(primary)) primary = Grip.NONE;
            if (!config.showWings && canStowOffhand(off)) secondary = Grip.SATCHEL;
            else if (hoof(secondary)) secondary = Grip.NONE;
        } else if (air && shield) {
            // 盾始终随持盾侧的身体或翅膀，另一侧沿用双持飞行的持物方式。
            if (primary == Grip.SHIELD) {
                if (secondary != Grip.SHIELD) {
                    if (usingOff) secondary = flightGrip(off);
                    else secondary = off.isEmpty() || wings ? Grip.NONE : Grip.SATCHEL;
                }
            } else {
                if (main.isEmpty()) primary = Grip.NONE;
                else if (wings) primary = flightGrip(main);
                else if (use.hand() == Hand.MAIN_HAND) primary = Grip.FOOD;
                else if (player.isUsingItem() && !usingOff && main.isOf(Items.SPYGLASS)) primary = Grip.AIR;
                else if (primary != Grip.MOUTH && (!player.isUsingItem() || usingOff || stowable(main))) primary = Grip.CARRY;
            }
        } else if (air) {
            if (!off.isEmpty() && (main.isEmpty() || usingOff)) {
                primary = Grip.NONE;
                secondary = offTool && !usingOff ? (wings ? Grip.AIR : Grip.SATCHEL) : flightGrip(off);
            } else if (off.isEmpty() || wings) {
                primary = flightGrip(main);
                secondary = Grip.NONE;
            } else {
                // 陆马双持时用挎包和嘴腾出前蹄，主动使用物品时再切换姿势。
                secondary = Grip.SATCHEL;
                if (use.hand() == Hand.MAIN_HAND) primary = Grip.FOOD;
                else if (player.isUsingItem() && main.isOf(Items.SPYGLASS)) primary = Grip.AIR;
                else if (primary != Grip.MOUTH && (!player.isUsingItem() || stowable(main))) primary = Grip.CARRY;
            }
        }
        boolean mainLeft = player.getMainArm() == Arm.LEFT;
        var transfer = (primary == Grip.CARRY || primary == Grip.FOOD) && state != null
                ? state.transfer(tick, main.getItem(), supportLeft(mainLeft, secondary)) : PonyCarryMotion.Transfer.NONE;
        // 乘坐、入水和飞行时盾牌只随身体或翅膀移动，前蹄留给当前动作。
        if (shield && ground && !seated && !ClientSleep.waking(player)) {
            if (primary == Grip.SHIELD) primary = Grip.GUARD;
            if (secondary == Grip.SHIELD) secondary = Grip.GUARD;
            boolean bracing = player.isUsingItem() ? (usingOff ? secondary : primary) == Grip.GUARD
                    : primary == Grip.GUARD && ShieldMotion.lowering(player, mainLeft, wings)
                    || secondary == Grip.GUARD && ShieldMotion.lowering(player, !mainLeft, wings);
            if (bracing) {
                if (primary == Grip.CARRY || primary == Grip.HOOF) primary = Grip.BITE;
                if (secondary == Grip.HOOF) secondary = Grip.BITE;
                transfer = PonyCarryMotion.Transfer.NONE;
            }
        }
        if (primary == Grip.AIR && state != null && !main.isEmpty() && use.hand() == null)
            transfer = state.launchTransfer(tick, main.getItem());
        return new Frame(player, main, off, primary, secondary, mainLeft,
                player.getHandSwingProgress(partialTick), player.preferredHand == null ? Hand.MAIN_HAND : player.preferredHand,
                use, ground, wings, transfer);
    }

    static PonyCarryMotion.Meal meal(Frame frame, double tick) {
        var state = motion(frame);
        if (frame.consumption.hand() != null) return frame.activeMeal();
        if (state == null || state.hand() == null || !sameMeal(frame, state)) return PonyCarryMotion.Meal.NONE;
        var stack = frame.player.getStackInHand(state.hand());
        Grip grip = state.hand() == Hand.MAIN_HAND ? frame.mainGrip : frame.offGrip;
        if (hoof(grip) || grip.shield() || grip == Grip.BITE || grip == Grip.MOUTH || grip == Grip.SATCHEL || grip == Grip.NONE && !stack.isEmpty()
                || !remainder(stack, state))
            return PonyCarryMotion.Meal.NONE;
        return state.meal(tick);
    }

    static Consumption consumption(boolean using, Hand hand, ItemStack stack, int timeLeft, float partialTick) {
        if (!using || hand == null || stack.isEmpty() || timeLeft <= 0) return Consumption.NONE;
        UseAction action = stack.getUseAction();
        if (action != UseAction.EAT && action != UseAction.DRINK) return Consumption.NONE;
        float partial = Float.isFinite(partialTick) ? Math.max(0, Math.min(1, partialTick)) : 0;
        float ticks = Math.max(0, Math.min(stack.getMaxUseTime(), stack.getMaxUseTime() - timeLeft + partial));
        return new Consumption(hand, action, ticks);
    }

    static void renderAtBone(MatrixStack matrices, GeoBone bone, VertexConsumerProvider buffers,
                             Frame frame, int light, int overlay) {
        if (frame.player == null || bone.isHidden()) return;
        renderHand(matrices, bone, buffers, frame, frame.main, frame.mainGrip, frame.mainLeft, light, overlay, 0);
        renderHand(matrices, bone, buffers, frame, frame.off, frame.offGrip, !frame.mainLeft, light, overlay, 1);
    }

    private static void renderHand(MatrixStack matrices, GeoBone bone, VertexConsumerProvider buffers,
                                   Frame frame, ItemStack stack, Grip grip, boolean left, int light, int overlay, int hand) {
        boolean bite = grip == Grip.BITE;
        if (grip != Grip.MOUTH && !bite && !hoof(grip)) return;
        String anchor = grip == Grip.MOUTH || bite ? "Head" : left ? "LFrontHoof" : "RFrontHoof";
        if (!anchor.equals(bone.getName())) return;
        matrices.push();
        try {
            RenderUtils.prepMatrixForBone(matrices, bone);
            if (bite) {
                PonyCarryPose.multiply(matrices, PonyCarryPose.mouthItem(new org.joml.Matrix4f(),
                        left ? -1 : 1, flat(stack, frame.player)));
            } else if (grip == Grip.MOUTH) {
                if (stack.getItem() instanceof TridentItem) {
                    matrices.translate(0, 22.05 / 16, -11.5 / 16);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(left ? -12 : 12));
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(left ? 90 : -90));
                    matrices.scale(.68f, .68f, .68f);
                    // NONE 使用三维三叉戟；抵消物品渲染偏移，让柄中段落在嘴边。
                    matrices.translate(.5, 1.40625, .5);
                } else {
                    PonyCarryPose.multiply(matrices, PonyCarryPose.toolGrip(left ? -1 : 1));
                }
            } else {
                matrices.translate(bone.getPivotX() / 16, -3.6 / 16, -3.5 / 16);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));
                matrices.scale(.45f, .45f, .45f);
            }
            MinecraftClient.getInstance().getItemRenderer().renderItem(frame.player, stack, ModelTransformationMode.NONE,
                    left, matrices, buffers, frame.player.getWorld(), light, overlay, frame.player.getId() * 2 + hand);
        } finally { matrices.pop(); }
    }
}
