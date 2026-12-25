package top.elysianherd.magicaland.client.render;

import top.elysianherd.magicaland.client.ClientEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.UseAnim;
import com.mojang.math.Axis;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.RenderUtil;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.animation.ClientWingFlight;
import top.elysianherd.magicaland.client.animation.ClientIdle;
import top.elysianherd.magicaland.client.animation.ClientWeather;
import top.elysianherd.magicaland.client.animation.ClientBrake;
import top.elysianherd.magicaland.client.animation.ClientAirMotion;
import top.elysianherd.magicaland.client.animation.ClientSleep;
import top.elysianherd.magicaland.client.animation.ClientSwim;
import top.elysianherd.magicaland.client.animation.PonyDirectionalGait;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.emote.EmoteDefinitions;
import top.elysianherd.magicaland.idle.IdleSchedule;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;

import java.util.Map;
import java.util.WeakHashMap;

/** 非魔法持物只影响模型展示，沿用玩家已有的主副手与挥动状态。 */
public final class PonyHeldItems {
    public enum Grip {
        NONE, MOUTH, HOOF, SHIELD, GUARD, BITE, CARRY, WING, FOOD, AIR, SATCHEL;

        boolean shield() { return this == SHIELD || this == GUARD; }
    }
    public record Consumption(InteractionHand hand, UseAnim action, float ticks) {
        public static final Consumption NONE = new Consumption(null, UseAnim.NONE, 0);
        float pitch() {
            if (hand == null || (action != UseAnim.EAT && action != UseAnim.DRINK)) return 0;
            double phase = ticks * Math.PI * 2 / (action == UseAnim.DRINK ? 10 : 8);
            return (float) Math.toRadians(action == UseAnim.DRINK ? 28 + 2 * Math.sin(phase) : 24 + 3 * Math.sin(phase));
        }
    }
    public record Frame(AbstractClientPlayer player, ItemStack main, ItemStack off,
                        Grip mainGrip, Grip offGrip, boolean mainLeft, float swing, InteractionHand swingingHand,
                        Consumption consumption, boolean ground, boolean wings, PonyCarryMotion.Transfer transfer) {
        public static final Frame NONE = new Frame(null, ItemStack.EMPTY, ItemStack.EMPTY, Grip.NONE, Grip.NONE, false, 0, InteractionHand.MAIN_HAND, Consumption.NONE, false, false, PonyCarryMotion.Transfer.NONE);
        boolean canGuard() { return mainGrip == Grip.GUARD || offGrip == Grip.GUARD; }
        boolean guarding() {
            return ground && player != null && player.isUsingItem() && (player.getUsedItemHand() == InteractionHand.MAIN_HAND
                    ? mainGrip == Grip.GUARD : offGrip == Grip.GUARD);
        }
        boolean flying() { return mainGrip == Grip.AIR || offGrip == Grip.AIR; }
        boolean usesCarryPose() {
            return ground || flying() || mainGrip == Grip.CARRY || mainGrip == Grip.FOOD || offGrip == Grip.CARRY
                    || offGrip == Grip.FOOD || mainGrip == Grip.WING || offGrip == Grip.WING;
        }
        boolean hasSatchel() {
            if (offGrip == Grip.SATCHEL) return true;
            if (wings || offGrip.shield() || off.isEmpty()) return false;
            if (ground) return offGrip == Grip.HOOF && stowable(off);
            return !main.isEmpty() && mainGrip == Grip.NONE && offGrip != Grip.NONE
                    && player != null && player.isUsingItem() && player.getUsedItemHand() == InteractionHand.OFF_HAND;
        }
        ItemStack stowedItem() { return offGrip == Grip.SATCHEL ? off : ItemStack.EMPTY; }
        InteractionHand airHand() {
            return offGrip == Grip.AIR || main.isEmpty() && offGrip == Grip.WING ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        }
        ItemStack airItem() { return airHand() == InteractionHand.OFF_HAND ? off : main; }
        boolean wingBlock(boolean flat) {
            return wings && !flat && airHand() == InteractionHand.OFF_HAND && off.getItem() instanceof BlockItem;
        }
        Item transferItem() {
            if (!main.isEmpty() && !off.isEmpty() && !offGrip.shield()) {
                if (!wings || airHand() != InteractionHand.MAIN_HAND) return null;
                if (offGrip != Grip.NONE && offGrip != Grip.WING) return null;
            }
            var grip = airHand() == InteractionHand.MAIN_HAND ? mainGrip : offGrip;
            if (grip != Grip.AIR && grip != Grip.CARRY && grip != Grip.WING) return null;
            var stack = airItem();
            return stack.isEmpty() || stack.is(Items.SPYGLASS) ? null : stack.getItem();
        }
        boolean feeding(InteractionHand hand) {
            if (hand == null) return false;
            Grip grip = hand == InteractionHand.MAIN_HAND ? mainGrip : offGrip;
            return grip == Grip.FOOD || grip == Grip.WING || grip == Grip.AIR;
        }
        PonyCarryMotion.Meal activeMeal() {
            if (!feeding(consumption.hand())) return PonyCarryMotion.Meal.NONE;
            var stack = player.getUseItem();
            var food = stack.getFoodProperties(player);
            return PonyCarryMotion.Meal.active(consumption.hand(), consumption.action(), consumption.ticks(),
                    Math.max(1, stack.getUseDuration(player)), food != null && food.eatDurationTicks() < 32);
        }
        public boolean raises(boolean left) {
            return supports(left) || transfer.left() == left && transfer.raise() > .05f;
        }
        boolean supports(boolean left) {
            return hoof(mainLeft == left ? mainGrip : offGrip) && !usesSeatedGrip(player);
        }
        public float mouthSwing() {
            return swingingHand == InteractionHand.MAIN_HAND && mainGrip == Grip.MOUTH
                    || swingingHand == InteractionHand.OFF_HAND && offGrip == Grip.MOUTH ? swing : 0;
        }
        float consumingPitch(boolean left) {
            boolean main = mainLeft == left;
            return (main ? mainGrip : offGrip) == Grip.HOOF
                    && consumption.hand() == (main ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND) ? consumption.pitch() : 0;
        }
    }

    private PonyHeldItems() {}
    private static boolean hoof(Grip grip) { return grip == Grip.HOOF; }
    private static boolean supportLeft(boolean mainLeft, Grip offGrip) {
        return hoof(offGrip) || offGrip.shield() || offGrip == Grip.SATCHEL ? mainLeft : !mainLeft;
    }

    public static boolean mouthItem(ItemStack stack) {
        Item item = stack.getItem();
        return !stack.isEmpty() && (item instanceof TieredItem || item instanceof TridentItem
                || item instanceof ShearsItem || item instanceof FishingRodItem || item instanceof FlintAndSteelItem
                || item instanceof BrushItem);
    }
    public static Grip grip(ItemStack stack, boolean mouthAvailable) {
        if (stack.isEmpty()) return Grip.NONE;
        if (stack.getItem() instanceof ShieldItem) return Grip.SHIELD;
        return mouthAvailable && mouthItem(stack) ? Grip.MOUTH : Grip.HOOF;
    }
    private static final Map<AbstractClientPlayer, PonyCarryMotion> MOTION = new WeakHashMap<>();

    public static void register() {
        ClientEvents.onTick(client -> {
            if (client.level == null || !Config.getInstance().replacePlayerModel) {
                MOTION.clear();
                PonyBodyYaw.clear();
                ShieldMotion.clear();
                return;
            }
            if (client.isPaused()) return;
            MOTION.keySet().removeIf(p -> p.isRemoved() || p.level() != client.level);
            for (var player : client.level.players()) {
                if (player.isUsingItem() || PonyBodyYaw.tracking(player))
                    PonyBodyYaw.tick(player, groundPose(player));
                if (player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty()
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
                var old = state.hand() == null ? ItemStack.EMPTY : player.getItemInHand(state.hand());

                InteractionHand glass = frame.flying() && frame.airItem().is(Items.SPYGLASS) ? frame.airHand() : null;
                boolean swimming = swimming(player);
                state.flight(player.tickCount, frame.flying(), active || swimming || player.isInWater() ? null : item,
                        glass, glass != null && player.isUsingItem() && player.getUsedItemHand() == glass, player.onGround());
                // 蹄托进食沿用起步时的交接，食物留在原蹄上直到送到嘴边。
                boolean feeding = frame.mainGrip == Grip.FOOD;
                boolean carrying = !swimming && (feeding || frame.mainGrip == Grip.CARRY && !active);
                state.observe(player.tickCount, carrying ? frame.main.getItem() : null,
                        supportLeft(frame.mainLeft, frame.offGrip), feeding || !frame.ground || moving(player)
                                || ClientSleep.waking(player) || ClientAirMotion.clip(player) != null
                                || ClientBrake.clip(player) != null
                                || ClientWeather.needsHooves(player)
                                || ClientIdle.action(player) == IdleSchedule.Action.SCRATCH,
                        active ? player.getUseItem().getItem() : null,
                        use, sameMeal(frame, state) && remainder(old, state));
                boolean dash = frame.wings && item != null && frame.flying() && ClientWingFlight.dashing(player);
                boolean busy = !frame.flying() || state.meal(player.tickCount).hand() != null
                        || Float.isFinite(state.passTime(player.tickCount, item));
                state.sprint.observe(player.tickCount, frame.wings ? item : null, dash, busy);
            }
        });
    }

    private static boolean sameMeal(Frame frame, PonyCarryMotion state) {
        return !frame.flying() || frame.airItem().isEmpty() || state.hand() == frame.airHand();
    }

    private static boolean remainder(ItemStack stack, PonyCarryMotion state) {
        return stack.isEmpty() || stack.getItem() == state.food()
                || stack.is(Items.GLASS_BOTTLE) || stack.is(Items.BUCKET) || stack.is(Items.BOWL);
    }

    private static boolean moving(AbstractClientPlayer player) {
        if (player == Minecraft.getInstance().player)
            return player.zza != 0 || player.xxa != 0;
        String action = ClientNetworkHandler.getRemoteAnimation(player.getUUID(), "controller");
        if (action != null && !action.isEmpty())
            return action.contains("walk") || action.equals("run") || PonyDirectionalGait.sneaking(action);
        return Math.abs(player.getX() - player.xo) + Math.abs(player.getZ() - player.zo) > .001;
    }

    public static boolean needsHoofSupport(AbstractClientPlayer player) {
        Frame pose = frame(player, PonyFlightVisuals.config(player), 0);
        if (pose.guarding()) return true;
        return hoof(pose.mainGrip) || hoof(pose.offGrip);
    }

    static boolean flat(ItemStack stack, AbstractClientPlayer player) {
        return !Minecraft.getInstance().getItemRenderer().getModel(stack, player.level(), player, player.getId()).isGui3d();
    }

    static ItemDisplayContext carryMode(AbstractClientPlayer player, ItemStack stack) {
        return stack.is(Items.TRIDENT) && usesSeatedGrip(player) ? ItemDisplayContext.GUI : ItemDisplayContext.NONE;
    }

    static Grip groundGrip(ItemStack stack, Grip grip, boolean primary, boolean mouthFree, boolean wing, boolean using) {
        if (grip != Grip.HOOF || mouthItem(stack) || stack.getItem() instanceof ProjectileWeaponItem) return grip;
        if (wing && (!using || mouthFree)) return Grip.WING;
        if (!primary || !mouthFree) return Grip.HOOF;
        return using ? Grip.FOOD : Grip.CARRY;
    }

    static boolean stowable(ItemStack stack) {
        return grip(stack, true) == Grip.HOOF && !(stack.getItem() instanceof ProjectileWeaponItem);
    }

    private static Grip flightGrip(ItemStack stack) {
        return stack.isEmpty() || stowable(stack) ? Grip.AIR : grip(stack, true);
    }

    static PonyCarryMotion motion(Frame frame) {
        return usesSeatedGrip(frame.player) ? null : MOTION.get(frame.player);
    }

    static boolean usesSeatedGrip(AbstractClientPlayer player) {
        return seatedVehicle(player) && PonyBodyYaw.worldPose();
    }

    static boolean seatedVehicle(AbstractClientPlayer player) {
        if (player == null) return false;
        var vehicle = player.getVehicle();
        return vehicle instanceof AbstractMinecart || vehicle instanceof Boat;
    }

    private static Grip seatedGrip(AbstractClientPlayer player, ItemStack stack, InteractionHand hand,
                                   boolean wings, Consumption use) {
        if (stack.isEmpty()) return Grip.NONE;
        if (stack.getItem() instanceof ShieldItem) return Grip.SHIELD;
        boolean using = player.isUsingItem() && player.getUsedItemHand() == hand;
        if (hand == InteractionHand.OFF_HAND && !using) return wings ? Grip.WING : Grip.SATCHEL;
        if (use.hand() == hand) return Grip.FOOD;
        if (mouthItem(stack)) return Grip.MOUTH;
        return wings && !using && flat(stack, player) ? Grip.WING : Grip.CARRY;
    }

    private static boolean groundPose(AbstractClientPlayer player) {
        if (!PonyFlightVisuals.eligible(player) || player.isSwimming()
                || PonyFlightVisuals.flying(player) || !EmoteClient.action(player).isEmpty()) return false;
        return !remoteSwim(player);
    }

    private static boolean swimming(AbstractClientPlayer player) {
        return ClientSwim.active(player) || player.isInWater() && player.isSwimming() || remoteSwim(player);
    }

    private static boolean remoteSwim(AbstractClientPlayer player) {
        if (player == Minecraft.getInstance().player) return false;
        String action = ClientNetworkHandler.getRemoteAnimation(player.getUUID(), "controller");
        return "swim".equals(action) || "swim_hold".equals(action);
    }

    public static boolean hideForSleep(AbstractClientPlayer player) {
        return player.isSleeping() || player.getPose() == net.minecraft.world.entity.Pose.SLEEPING;
    }

    public static Frame frame(AbstractClientPlayer player, ModelConfig config, float partialTick) {
        return frame(player, config, partialTick, usesSeatedGrip(player));
    }

    static Frame frame(AbstractClientPlayer player, ModelConfig config, float partialTick, boolean seated) {
        if (config == null || config.showHorn || player == null || !player.isAlive()
                || player.isInvisible() || player.isSpectator() || hideForSleep(player)) return Frame.NONE;
        var main = player.getMainHandItem();
        var off = player.getOffhandItem();
        var use = consumption(player, player.isUsingItem(), player.getUsedItemHand(), player.getUseItem(),
                player.getUseItemRemainingTicks(), partialTick);
        Grip primary = grip(main, true), secondary = grip(off, primary != Grip.MOUTH);
        String emote = EmoteClient.action(player);
        boolean swimming = swimming(player);
        // 涉水沿用地面持物。踩水和冲游时让前蹄持续划水。
        boolean water = (player.isInWater() || swimming) && emote.isEmpty() && !player.isPassenger()
                && !player.isFallFlying() && !player.isAutoSpinAttack() && !player.isRemoved();
        boolean ground = water || groundPose(player);
        boolean air = !ground && !player.isSwimming() && PonyFlightVisuals.flying(player) && emote.isEmpty();
        boolean shield = primary.shield() || secondary.shield();
        boolean wings = config.showWings && (ground || air || shield);
        boolean usingOff = player.isUsingItem() && player.getUsedItemHand() == InteractionHand.OFF_HAND;
        if (seated) {
            // 乘坐时前蹄保持坐姿，使用副手时优先让出嘴部。
            wings = config.showWings;
            primary = seatedGrip(player, main, InteractionHand.MAIN_HAND, wings, use);
            secondary = seatedGrip(player, off, InteractionHand.OFF_HAND, wings, use);
            if (usingOff && secondary != Grip.SHIELD && (primary == Grip.MOUTH || primary == Grip.CARRY))
                primary = Grip.NONE;
        } else if (ground) {
            if (!wings && stowable(off) && !usingOff)
                secondary = Grip.SATCHEL;
            else
                secondary = groundGrip(off, secondary, false, primary != Grip.MOUTH,
                        wings && secondary == Grip.HOOF && (off.getItem() instanceof BlockItem || flat(off, player)),
                        use.hand() == InteractionHand.OFF_HAND);
            primary = groundGrip(main, primary, true, secondary != Grip.MOUTH,
                    wings && primary == Grip.HOOF && flat(main, player), use.hand() == InteractionHand.MAIN_HAND);
            if (secondary == Grip.WING && use.hand() == InteractionHand.OFF_HAND && primary == Grip.CARRY)
                primary = Grip.HOOF;
        } else if ("wave".equals(emote) || "nod".equals(emote) || "shake".equals(emote) || EmoteDefinitions.reaction(emote)) {
            // 动作占用前蹄时保留嘴里的工具与挎包，暂停蹄托持物。
            if (hoof(primary)) primary = Grip.NONE;
            if (!config.showWings && stowable(off)) secondary = Grip.SATCHEL;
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
                else if (use.hand() == InteractionHand.MAIN_HAND) primary = Grip.FOOD;
                else if (player.isUsingItem() && !usingOff && main.is(Items.SPYGLASS)) primary = Grip.AIR;
                else if (primary != Grip.MOUTH && (!player.isUsingItem() || usingOff || stowable(main))) primary = Grip.CARRY;
            }
        } else if (air) {
            if (!off.isEmpty() && (main.isEmpty() || usingOff)) {
                primary = Grip.NONE;
                secondary = flightGrip(off);
            } else if (off.isEmpty() || wings) {
                primary = flightGrip(main);
                secondary = Grip.NONE;
            } else {
                // 陆马双持时让前蹄自由摆动，举镜时再托起望远镜。
                secondary = Grip.SATCHEL;
                if (use.hand() == InteractionHand.MAIN_HAND) primary = Grip.FOOD;
                else if (player.isUsingItem() && main.is(Items.SPYGLASS)) primary = Grip.AIR;
                else if (primary != Grip.MOUTH && (!player.isUsingItem() || stowable(main))) primary = Grip.CARRY;
            }
        }
        var state = seated ? null : MOTION.get(player);
        double tick = player.tickCount + (double) partialTick;
        boolean mainLeft = player.getMainArm() == HumanoidArm.LEFT;
        var transfer = !swimming && (primary == Grip.CARRY || primary == Grip.FOOD) && state != null
                ? state.transfer(tick, main.getItem(), supportLeft(mainLeft, secondary)) : PonyCarryMotion.Transfer.NONE;
        // 乘坐、入水和飞行时盾牌只随身体或翅膀移动，前蹄留给当前动作。
        if (shield && ground && !seated && !water && !ClientSleep.waking(player)) {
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
                player.getAttackAnim(partialTick), player.swingingArm == null ? InteractionHand.MAIN_HAND : player.swingingArm,
                use, ground, wings, transfer);
    }

    static PonyCarryMotion.Meal meal(Frame frame, double tick) {
        var state = motion(frame);
        if (frame.consumption.hand() != null) return frame.activeMeal();
        if (state == null || state.hand() == null || !sameMeal(frame, state)) return PonyCarryMotion.Meal.NONE;
        var stack = frame.player.getItemInHand(state.hand());
        Grip grip = state.hand() == InteractionHand.MAIN_HAND ? frame.mainGrip : frame.offGrip;
        if (hoof(grip) || grip.shield() || grip == Grip.BITE || grip == Grip.MOUTH || grip == Grip.SATCHEL || !remainder(stack, state))
            return PonyCarryMotion.Meal.NONE;
        return state.meal(tick);
    }

    static Consumption consumption(AbstractClientPlayer player, boolean using, InteractionHand hand, ItemStack stack, int timeLeft, float partialTick) {
        if (!using || hand == null || stack.isEmpty() || timeLeft <= 0) return Consumption.NONE;
        UseAnim action = stack.getUseAnimation();
        if (action != UseAnim.EAT && action != UseAnim.DRINK) return Consumption.NONE;
        float partial = Float.isFinite(partialTick) ? Math.max(0, Math.min(1, partialTick)) : 0;
        int duration = stack.getUseDuration(player);
        float ticks = Math.max(0, Math.min(duration, duration - timeLeft + partial));
        return new Consumption(hand, action, ticks);
    }

    static void renderAtBone(PoseStack matrices, GeoBone bone, MultiBufferSource buffers,
                             Frame frame, int light, int overlay) {
        if (frame.player == null || bone.isHidden()) return;
        renderHand(matrices, bone, buffers, frame, frame.main, frame.mainGrip, frame.mainLeft, light, overlay, 0);
        renderHand(matrices, bone, buffers, frame, frame.off, frame.offGrip, !frame.mainLeft, light, overlay, 1);
    }

    private static void renderHand(PoseStack matrices, GeoBone bone, MultiBufferSource buffers,
                                   Frame frame, ItemStack stack, Grip grip, boolean left, int light, int overlay, int hand) {
        boolean bite = grip == Grip.BITE;
        if (grip != Grip.MOUTH && !bite && !hoof(grip)) return;
        String anchor = grip == Grip.MOUTH || bite ? "Head" : left ? "LFrontHoof" : "RFrontHoof";
        if (!anchor.equals(bone.getName())) return;
        matrices.pushPose();
        try {
            RenderUtil.prepMatrixForBone(matrices, bone);
            if (bite) {
                PonyCarryPose.multiply(matrices, PonyCarryPose.mouthItem(new org.joml.Matrix4f(),
                        left ? -1 : 1, flat(stack, frame.player)));
            } else if (grip == Grip.MOUTH) {
                matrices.translate(0, 22.05 / 16, -11.5 / 16);
                if (stack.getItem() instanceof TridentItem) {
                    matrices.mulPose(Axis.YP.rotationDegrees(left ? -12 : 12));
                    matrices.mulPose(Axis.ZP.rotationDegrees(left ? 90 : -90));
                    matrices.scale(.68f, .68f, .68f);
                    // NONE 使用三维三叉戟；抵消物品渲染偏移，让柄中段落在嘴边。
                    matrices.translate(.5, 1.40625, .5);
                } else {
                    matrices.mulPose(Axis.YP.rotationDegrees(left ? -15 : 15));
                    matrices.mulPose(Axis.ZP.rotationDegrees(left ? 25 : -25));
                    matrices.scale(.68f, .68f, .68f);
                    // 普通工具的柄靠近图标左下角，把柄而非图标中心放到嘴边。
                    matrices.translate(.25, .25, 0);
                }
            } else {
                matrices.translate(bone.getPivotX() / 16, -3.6 / 16, -3.5 / 16);
                matrices.mulPose(Axis.XP.rotationDegrees(180));
                matrices.scale(.45f, .45f, .45f);
            }
            Minecraft.getInstance().getItemRenderer().renderStatic(frame.player, stack, ItemDisplayContext.NONE,
                    left, matrices, buffers, frame.player.level(), light, overlay, frame.player.getId() * 2 + hand);
        } finally { matrices.popPose(); }
    }
}
