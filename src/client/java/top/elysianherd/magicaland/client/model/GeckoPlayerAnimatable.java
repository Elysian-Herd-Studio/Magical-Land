package top.elysianherd.magicaland.client.model;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import top.elysianherd.magicaland.client.animation.PonyExpressions;
import top.elysianherd.magicaland.client.animation.PonyBackwardLook;
import top.elysianherd.magicaland.client.animation.PonyIdleEars;
import top.elysianherd.magicaland.client.animation.PonyIdleSchedule;
import top.elysianherd.magicaland.client.animation.PonyIdleOverlay;
import top.elysianherd.magicaland.client.animation.PonyHealthEars;
import top.elysianherd.magicaland.client.animation.PonyIdleEarAnimations;
import top.elysianherd.magicaland.client.animation.PonyFlightAnimations;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.animation.PonyGroundGait;
import top.elysianherd.magicaland.client.animation.PonyJumpAnimation;
import top.elysianherd.magicaland.animation.AirAction;
import top.elysianherd.magicaland.animation.SprintBrake;
import top.elysianherd.magicaland.client.animation.ClientAirMotion;
import top.elysianherd.magicaland.client.animation.ClientBrake;
import top.elysianherd.magicaland.client.animation.ClientReactions;
import top.elysianherd.magicaland.client.animation.ClientSleep;
import top.elysianherd.magicaland.client.animation.MinecartMotion;
import top.elysianherd.magicaland.client.animation.ClientSeat;
import top.elysianherd.magicaland.client.animation.SeatMotion;
import top.elysianherd.magicaland.client.animation.PonySneakController;
import top.elysianherd.magicaland.client.animation.PonyDirectionalGait;
import top.elysianherd.magicaland.client.animation.PonyTimedAnimationController;
import top.elysianherd.magicaland.client.animation.PonyEmoteAnimations;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.emote.EmoteMotion;
import top.elysianherd.magicaland.emote.EmoteDefinitions;
import top.elysianherd.magicaland.client.render.PonySeat;
import top.elysianherd.magicaland.client.sound.PonyHoofSounds;

import java.util.Map;
import java.util.stream.Collectors;

public class GeckoPlayerAnimatable implements GeoAnimatable {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private AbstractClientPlayerEntity player;
    private String mainAnimationName;
    private String brakeClip;
    private String expressionAction;
    private String bodyEmote = "";
    private long bodyEmoteGeneration = Long.MIN_VALUE;
    private boolean worldSoundPass;
    private MinecartMotion.Frame minecartFrame;
    private final SeatMotion seatMotion = new SeatMotion();
    private SeatMotion.Frame seatFrame;
    private final PonyBackwardLook backwardLook = new PonyBackwardLook();
    private final PonyHealthEars healthEars = new PonyHealthEars();
    private final PonyIdleEars idleEars = new PonyIdleEars();
    private final PonyIdleSchedule blinks = PonyIdleSchedule.blinks();
    private final PonyIdleSchedule swishes = PonyIdleSchedule.swishes();

    private static final RawAnimation FLY_ANIM = RawAnimation.begin().thenLoop("fly");
    private static final RawAnimation ELYTRA_FLY_ANIM = RawAnimation.begin().thenLoop("elytra_fly");
    private static final RawAnimation SWIM_ANIM = RawAnimation.begin().thenLoop("swim");
    private static final RawAnimation SWIM_HOLD_ANIM = RawAnimation.begin().thenLoop("swim_hold");
    private static final RawAnimation SNEAK_ANIM = RawAnimation.begin().thenLoop("sneak");
    private static final RawAnimation SNEAK_BACK_ANIM = RawAnimation.begin().thenLoop("sneak_back");
    private static final RawAnimation SNEAK_LEFT_ANIM = RawAnimation.begin().thenLoop("sneak_left");
    private static final RawAnimation SNEAK_RIGHT_ANIM = RawAnimation.begin().thenLoop("sneak_right");
    private static final RawAnimation SNEAKING_ANIM = RawAnimation.begin().thenLoop("sneaking");
    private static final RawAnimation RUN_ANIM = RawAnimation.begin().thenLoop("run");
    private static final RawAnimation BACKWARD_WALK_ANIM = RawAnimation.begin().thenLoop("backward_walk");
    private static final RawAnimation SLOWED_BACKWARD_WALK_ANIM = RawAnimation.begin().thenLoop("slowed_backward_walk");
    private static final RawAnimation WALK_LEFT_ANIM = RawAnimation.begin().thenLoop("walk_left");
    private static final RawAnimation WALK_RIGHT_ANIM = RawAnimation.begin().thenLoop("walk_right");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation SLOW_WALK_ANIM = RawAnimation.begin().thenLoop("slow_walk");
    private static final RawAnimation SLOW_WALK_EARSDOWN_ANIM = RawAnimation.begin().thenLoop("slow_walk_earsdown");
    private static final RawAnimation WEARY_WALK_ANIM = RawAnimation.begin().thenLoop("weary_walk");
    private static final RawAnimation SLOWED_WALK_ANIM = RawAnimation.begin().thenLoop("slowed_walk");
    private static final RawAnimation SLOWED_WALK_EARSDOWN_ANIM = RawAnimation.begin().thenLoop("slowed_walk_earsdown");
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ATTACKED_ANIM = RawAnimation.begin().thenPlay("attacked");
    private static final Map<String, Emote> BRAKES = SprintBrake.CLIPS.stream()
            .collect(Collectors.toUnmodifiableMap(name -> name, name -> new Emote(
                    RawAnimation.begin().thenPlayAndHold(name), RawAnimation.begin().thenPlayAndHold("face." + name))));
    private static final Map<AirAction, Emote> AIR = java.util.Arrays.stream(AirAction.values())
            .collect(Collectors.toUnmodifiableMap(a -> a, a -> new Emote(
                    RawAnimation.begin().thenPlayAndHold(a.clip), RawAnimation.begin().thenPlayAndHold("face." + a.clip))));
    private static final RawAnimation SLEEP_ANIM = RawAnimation.begin().thenLoop("sleep");
    private static final Map<String, RawAnimation> SLEEP = Map.of(
            "sleep", SLEEP_ANIM,
            "sleep_enter", RawAnimation.begin().thenLoop("sleep_enter"),
            "sleep_dream_run", RawAnimation.begin().thenLoop("sleep_dream_run"),
            "sleep_twitch", RawAnimation.begin().thenLoop("sleep_twitch"),
            "sleep_stretch", RawAnimation.begin().thenLoop("sleep_stretch"));
    private static final RawAnimation MINECART_ANIM = RawAnimation.begin().thenLoop("minecart");
    private static final RawAnimation BOAT_ANIM = RawAnimation.begin().thenLoop("boat");
    private static final RawAnimation RIDE_ANIM = RawAnimation.begin().thenLoop("ride");
    private static final RawAnimation RIDE_PIG_ANIM = RawAnimation.begin().thenLoop("ride_pig");
    private static final RawAnimation SIT_ANIM = RawAnimation.begin().thenLoop("sit");
    private static final Map<String, Emote> SEATED = Map.of(
            "sit_swing", Emote.loop("sit_swing"), "sit_doze", Emote.loop("sit_doze"));

    private record Emote(RawAnimation body, RawAnimation face) {
        static Emote loop(String id) {
            return new Emote(RawAnimation.begin().thenLoop(id), RawAnimation.begin().thenLoop("face." + id));
        }

        static Emote create(String id) {
            String animation = EmoteDefinitions.animation(id);
            String expression = "face." + id;
            if (EmoteDefinitions.looping(id))
                return new Emote(RawAnimation.begin().thenLoop(animation), RawAnimation.begin().thenLoop(expression));
            return new Emote(RawAnimation.begin().thenPlay(animation), RawAnimation.begin().thenPlayAndHold(expression));
        }
    }

    private static final Map<String, Emote> EMOTES = EmoteDefinitions.ACTIONS.stream()
            .collect(Collectors.toUnmodifiableMap(id -> id, Emote::create));
    private static final Map<String, Emote> REACTIONS = java.util.stream.Stream.of(
            "curious", "curious_loop", "curious_left", "curious_right", "curious_exit",
            "surprise", "surprise_loop", "surprise_exit", "surprise_short")
            .collect(Collectors.toUnmodifiableMap(id -> id, Emote::loop));
    private static final RawAnimation EMOTE_PUPILS = RawAnimation.begin().thenLoop(PonyEmoteAnimations.PUPIL_TRACK);
    private static final RawAnimation EMOTE_OPEN_EYES = RawAnimation.begin().thenLoop(PonyEmoteAnimations.OPEN_EYES);

    private record AnimationSelection(String name, RawAnimation animation) {}

    public GeckoPlayerAnimatable() {
    }

    public void setPlayer(AbstractClientPlayerEntity player) {
        if (this.player != player) {
            brakeClip = null;
            mainAnimationName = null;
            expressionAction = null;
            bodyEmote = "";
            bodyEmoteGeneration = Long.MIN_VALUE;
            backwardLook.reset();
            healthEars.reset();
            idleEars.reset();
            seatMotion.reset();
            seatFrame = null;
            blinks.reset();
            swishes.reset();
        }
        this.player = player;
    }

    public AbstractClientPlayerEntity getPlayer() {
        return player;
    }

    public MinecartMotion.Frame minecartFrame() { return minecartFrame; }
    public SeatMotion.Frame seatFrame() { return seatFrame; }
    public void setMinecartFrame(MinecartMotion.Frame frame) { minecartFrame = frame; }

    public boolean worldSoundPass() { return worldSoundPass; }
    public void setWorldSoundPass(boolean enabled) { worldSoundPass = enabled; }

    public String hoofAnimation() {
        if (player == null) return "";
        if (isPlayingEmote()) return EmoteDefinitions.animation(EmoteClient.action(player));
        String brake = ClientBrake.clip(player);
        if (brake != null) return brake;
        String air = ClientAirMotion.soundClip(player);
        if (air != null) return air;
        if (!isLocalPlayer() && ClientNetworkHandler.hasRemoteAnimation(player.getUuid(), "controller")) {
            String action = ClientNetworkHandler.getRemoteAnimation(player.getUuid(), "controller");
            return action == null || AirAction.of(action) != null ? "" : PonyGroundGait.playbackClip(action, player);
        }
        AnimationSelection selection = resolveMainAnimation();
        return selection == null ? "" : PonyGroundGait.playbackClip(selection.name(), player);
    }

    public boolean allowsAutomaticGaze() {
        if (seatFrame != null) return false;
        if (player == null || isPlayingEmote() || brakeClip != null || AirAction.of(mainAnimationName) != null) return false;
        String expression = EmoteClient.expression(player);
        if (!"auto".equals(expression)) {
            var definition = PonyExpressions.expressions().get(expression);
            return definition != null && definition.automaticGaze();
        }
        return PonyExpressions.allowsAutomaticGaze(effectiveExpressionAction());
    }

    public boolean isPlayingEmote() { return !EmoteClient.action(player).isEmpty(); }

    public void applyEarPose(GeoBone bone, float partialTick) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            healthEars.reset();
            return;
        }
        boolean override = player.isInSneakingPose() || player.isSneaking()
                || seatFrame != null || PonyHealthEars.authored(mainAnimationName) || isPlayingEmote() || brakeClip != null;
        healthEars.apply(bone, player.getHealth(), player.getMaxHealth(), override || ClientReactions.active(player)
                        || player.isSleeping() || ClientSleep.waking(player),
                player.hurtTime > 0 && !ClientReactions.handlesDamage(player),
                player.age + (double) partialTick, getBoneResetTime());
    }

    public PonyBackwardLook.Frame backwardLook(float partialTick) {
        var frame = backwardLook.sample(player == null ? 0 : (double) player.age + Math.max(0, Math.min(1, partialTick)));
        if (!frame.active() || !worldSoundPass) return frame;
        float weight = ClientReactions.viewWeight(player, partialTick) * ClientSleep.viewWeight(player, partialTick);
        return weight == 1 ? frame : new PonyBackwardLook.Frame(frame.phase(), frame.amount() * weight,
                frame.elapsed(), frame.perk() * weight, frame.maneSwing() * weight);
    }

    private String effectiveExpressionAction() {
        String action = mainAnimationName == null ? "idle" : mainAnimationName;
        if ("minecart".equals(action)) return "boat";
        if (PonyDirectionalGait.sneaking(action)) return "sneak";
        if ("walk_left".equals(action) || "walk_right".equals(action)) return "walk";
        return backwardLook.expressionAction(action, player == null ? 0 : player.age);
    }

    private void setMainAnimation(String name) {
        mainAnimationName = name;
        backwardLook.update("backward_walk".equals(name), player == null ? 0 : player.age);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new PonySneakController<>(this, "controller", 3, this::predicate).observePhase((action, phase, partialTick) -> {
            if (worldSoundPass && player != null)
                PonyHoofSounds.observeAnimation(player, action, phase, player.age + (double) partialTick);
        }));
        controllers.add(new PonyTimedAnimationController<>(this, "blink_controller", 0, this::blinkPredicate));
        controllers.add(new PonyTimedAnimationController<>(this, "expression_controller", 0, this::expressionPredicate));
        controllers.add(new PonyIdleOverlay<>(this, "ear_controller", this::earPredicate));
        controllers.add(new PonyIdleOverlay<>(this, "tail_controller", this::tailPredicate));
    }

    private boolean isIdle() {
        if (player == null || isPlayingEmote())
            return false;

        if (player.hurtTime > 0 || ClientReactions.active(player))
            return false;

        if (player.isSleeping() || ClientSleep.waking(player))
            return false;

        if (player.hasVehicle())
            return false;

        return player.isOnGround() && !player.getAbilities().flying && !PonyFlightVisuals.flying(player)
                && ClientAirMotion.clip(player) == null && ClientBrake.clip(player) == null
                && !player.isSneaking() && !player.isSprinting() && player.forwardSpeed == 0 && player.sidewaysSpeed == 0;
    }

    private PlayState blinkPredicate(AnimationState<GeckoPlayerAnimatable> state) {
        if (player == null)
            return stopAnimation(state);
        // 停止眨眼会让 shut 恢复模型默认缩放，必须显式保持睁眼底层。
        if (brakeClip != null || seatFrame != null) {
            blinks.reset();
            return state.setAndContinue(EMOTE_PUPILS);
        }
        if (AirAction.of(mainAnimationName) != null && "auto".equals(EmoteClient.expression(player))) {
            blinks.reset();
            return state.setAndContinue(EMOTE_OPEN_EYES);
        }
        if (isPlayingEmote()) blinks.reset();
        if (EmoteClient.action(player).startsWith("surprise"))
            return playAnimation(state, new AnimationSelection(PonyEmoteAnimations.PUPIL_TRACK, EMOTE_PUPILS));
        if (isPlayingEmote()) return playAnimation(state, new AnimationSelection(PonyEmoteAnimations.OPEN_EYES, EMOTE_OPEN_EYES));

        if (isLocalPlayer()) ClientNetworkHandler.sendAnimation("blink_controller", "blink_parallel");
        double now = motionTime(state);
        var event = blinks.sample(player, player.getWorld(), player.getUuid(), now,
                player.isAlive() && !player.isSleeping() && !ClientSleep.waking(player)
                        && permitted("blink_controller", "blink_parallel"));
        return PonyIdleSchedule.blink(state, event, now);
    }

    private PlayState expressionPredicate(AnimationState<GeckoPlayerAnimatable> state) {
        String emote = EmoteClient.action(player);
        String manual = EmoteClient.expression(player);
        if (seatFrame != null && "auto".equals(manual)) {
            expressionAction = seatFrame.clip();
            state.getController().setAnimation(SEATED.get(seatFrame.clip()).face());
            if (state.getController() instanceof PonyTimedAnimationController<?> timed)
                timed.seekAnimation(seatFrame.faceTick());
            return PlayState.CONTINUE;
        }
        String action = effectiveExpressionAction();
        String key = !emote.isEmpty() ? "emote:" + emote + ":" + EmoteClient.generation(player)
                : !"auto".equals(manual) ? "manual:" + manual : action;
        if (!key.equals(expressionAction)) {
            state.getController().forceAnimationReset();
            expressionAction = key;
        }
        if (EmoteDefinitions.reaction(emote)) return reaction(state, emote, true);
        if (brakeClip != null && emote.isEmpty() && "auto".equals(manual)) return brake(state, true);
        if (emote.isEmpty() && "auto".equals(manual) && AirAction.of(action) != null) {
            var frame = ClientAirMotion.frame(player, state.getPartialTick());
            if (frame != null) return air(state, frame, true);
        }
        state.getController().setAnimation(!emote.isEmpty() ? EMOTES.get(emote).face()
                : !"auto".equals(manual) ? PonyExpressions.forExpression(manual) : PonyExpressions.forAction(action));
        if (!emote.isEmpty()) seekEmote(state);
        return PlayState.CONTINUE;
    }

    private double motionTime(AnimationState<?> state) {
        return player.getWorld().getTime() + (double) state.getPartialTick();
    }

    private boolean permitted(String controller, String permission) {
        return isLocalPlayer() || !ClientNetworkHandler.hasRemoteAnimation(player.getUuid(), controller)
                || permission.equals(ClientNetworkHandler.getRemoteAnimation(player.getUuid(), controller));
    }

    private boolean allowMotion(String controller, String permission) {
        boolean allowed = brakeClip == null && PonyIdleEars.allowed(mainAnimationName,
                player.isAlive() && !player.isSpectator() && isIdle(), permitted(controller, permission));
        if (isLocalPlayer()) ClientNetworkHandler.sendAnimation(controller, allowed ? permission : "");
        return allowed;
    }

    private PlayState earPredicate(AnimationState<GeckoPlayerAnimatable> state) {
        if (player == null) return PonyIdleOverlay.stopMotion(state);
        double now = motionTime(state);
        var event = idleEars.sample(player, player.getWorld(), player.getUuid(), now,
                allowMotion("ear_controller", "ear_parallel"));
        if (event == null) return PonyIdleOverlay.stopMotion(state);
        return PonyIdleOverlay.flick(state, event, now, PonyIdleEarAnimations.raw(event.variant()), healthEars.flickSpread());
    }

    private PlayState tailPredicate(AnimationState<GeckoPlayerAnimatable> state) {
        if (player == null) return PonyIdleOverlay.stopMotion(state);
        double now = motionTime(state);
        var event = swishes.sample(player, player.getWorld(), player.getUuid(), now,
                allowMotion("tail_controller", "tail_parallel"));
        return PonyIdleSchedule.swish(state, event, now);
    }

    private PlayState predicate(AnimationState<GeckoPlayerAnimatable> state) {
        seatFrame = null;
        brakeClip = null;
        if (state.getController() instanceof PonySneakController<?> controller) controller.setPlaybackSpeed(1);
        if (player == null)
            return stopAnimation(state);

        if (player.isSleeping()) {
            seatMotion.reset();
            setMainAnimation("sleep");
            var frame = ClientSleep.sleep(player, state.getPartialTick());
            var controller = state.getController();
            controller.transitionLength(0);
            controller.setAnimation(SLEEP.get(frame.clip()));
            if (controller instanceof PonyTimedAnimationController<?> timed)
                timed.seekAnimation(frame.seconds() * 20);
            return PlayState.CONTINUE;
        }
        if (minecartFrame != null) {
            seatMotion.reset();
            setMainAnimation("minecart");
            var controller = state.getController();
            controller.transitionLength(0);
            controller.setAnimation(MINECART_ANIM);
            if (controller instanceof PonyTimedAnimationController<?> timed)
                timed.seekAnimation(minecartFrame.idleTime() * 20);
            return PlayState.CONTINUE;
        }
        AnimationSelection selection = resolveMainAnimation();
        String emote = EmoteClient.action(player);
        long generation = EmoteClient.generation(player);
        if (!emote.equals(bodyEmote) || !emote.isEmpty() && generation != bodyEmoteGeneration) {
            if ("wave".equals(bodyEmote) && !"wave".equals(emote) && state.getController() instanceof PonySneakController<?> controller)
                controller.normalizeWaveRotationsForTransition();
            if ("ballet".equals(bodyEmote) && state.getController() instanceof PonySneakController<?> controller)
                controller.normalizeRootYawForTransition();
            state.getController().forceAnimationReset();
            bodyEmote = emote;
            bodyEmoteGeneration = generation;
        }
        if (emote.isEmpty() && selection != null && selection.animation() == SIT_ANIM)
            return seated(state);
        seatMotion.reset();
        if (!emote.isEmpty()) {
            if (EmoteDefinitions.reaction(emote)) return reaction(state, emote, false);
            setMainAnimation(EmoteDefinitions.animation(emote));
            applyAnimation(state, EMOTES.get(emote).body());
            seekEmote(state);
            return PlayState.CONTINUE;
        }

        brakeClip = ClientBrake.clip(player);
        if (brakeClip != null) return brake(state, false);
        var frame = ClientAirMotion.frame(player, state.getPartialTick());
        if (frame != null) return air(state, frame, false);

        PlayState remoteState = PonyFlightVisuals.wingPose(player) == null ? applyRemoteAnimation(state) : null;
        if (remoteState != null)
            return remoteState;

        return selection == null ? stopAnimation(state) : playAnimation(state, selection);
    }

    private PlayState reaction(AnimationState<GeckoPlayerAnimatable> state, String action, boolean face) {
        EmoteMotion motion = EmoteClient.motion(player);
        if (motion == null) return PlayState.STOP;
        float partial = state.getPartialTick();
        var frame = motion.frame(action, EmoteClient.elapsedTicks(player, partial), partial);
        var pair = REACTIONS.get(frame.clip());
        var controller = state.getController();
        if (!face) {
            setMainAnimation(frame.clip());
            if (controller instanceof PonySneakController<?> main) main.setPlaybackSpeed(1);
        }
        controller.transitionLength(0);
        controller.setAnimation(face ? pair.face() : pair.body());
        if (controller instanceof PonyTimedAnimationController<?> timed) timed.reaction(frame, motion.release());
        return PlayState.CONTINUE;
    }

    private PlayState air(AnimationState<GeckoPlayerAnimatable> state, PonyJumpAnimation.Frame frame, boolean face) {
        var pair = AIR.get(frame.action());
        var controller = state.getController();
        if (!face) {
            setMainAnimation(frame.action().clip);
            if (isLocalPlayer()) ClientNetworkHandler.sendAnimation("controller", mainAnimationName);
        }
        controller.transitionLength(0);
        controller.setAnimation(face ? pair.face() : pair.body());
        if (face && controller instanceof PonyTimedAnimationController<?> timed)
            timed.seekAnimation(Math.floor(frame.time() * 32) / 32);
        else if (controller instanceof PonySneakController<?> main) main.followAir(frame, player);
        return PlayState.CONTINUE;
    }

    private PlayState brake(AnimationState<GeckoPlayerAnimatable> state, boolean face) {
        var controller = state.getController();
        var pair = BRAKES.get(brakeClip);
        double phase = ClientBrake.elapsed(player, state.getPartialTick());
        if (!face) {
            setMainAnimation(brakeClip);
            if (controller instanceof PonySneakController<?> main) main.beginBrake(phase);
        }
        controller.transitionLength(0);
        controller.setAnimation(face ? pair.face() : pair.body());
        if (controller instanceof PonyTimedAnimationController<?> timed)
            timed.seekAnimation(face ? Math.floor(phase * 32) / 32 : phase);
        return PlayState.CONTINUE;
    }

    private void seekEmote(AnimationState<GeckoPlayerAnimatable> state) {
        double elapsed = EmoteClient.elapsedTicks(player, state.getPartialTick());
        // 身体过渡期间，表情停在首帧，避免提前闭眼又睁开。
        if (state.getController() instanceof PonyTimedAnimationController<?> controller
                && (elapsed >= EmoteDefinitions.TRANSITION_TICKS || "expression_controller".equals(controller.getName())))
            controller.seekAnimation(PonyEmoteAnimations.phaseTicks(EmoteClient.action(player), elapsed));
    }

    public void syncLocalAnimationState(AbstractClientPlayerEntity localPlayer) {
        setPlayer(localPlayer);
        if (player == null || !isLocalPlayer())
            return;

        AnimationSelection main = resolveMainAnimation();
        String brake = ClientBrake.clip(player);
        ClientNetworkHandler.sendAnimation("controller", brake != null ? brake : main == null ? "" : main.name());
        ClientNetworkHandler.sendAnimation("blink_controller", isPlayingEmote() ? "" : "blink_parallel");

        boolean motionAllowed = PonyIdleEars.allowed(main == null ? null : main.name(),
                brake == null && isIdle() && player.isAlive() && !player.isSpectator(), true);
        ClientNetworkHandler.sendAnimation("ear_controller", motionAllowed ? "ear_parallel" : "");
        ClientNetworkHandler.sendAnimation("tail_controller", motionAllowed ? "tail_parallel" : "");
    }

    private AnimationSelection resolveMainAnimation() {
        if (player == null)
            return null;
        if (player.isSleeping())
            return new AnimationSelection("sleep", SLEEP_ANIM);
        if (PonySeat.generic(player.getVehicle()))
            return new AnimationSelection("sit", SIT_ANIM);

        String air = ClientAirMotion.clip(player);
        if (air != null) return new AnimationSelection(air, AIR.get(AirAction.of(air)).body());

        if (ClientAirMotion.attacked(player) && PonyFlightVisuals.wingPose(player) == null)
            return new AnimationSelection("attacked", ATTACKED_ANIM);

        if (player.hasVehicle()) {
            var vehicle = player.getVehicle();
            if (vehicle instanceof net.minecraft.entity.passive.PigEntity) {
                return new AnimationSelection("ride_pig", RIDE_PIG_ANIM);
            }
            // 保留旧客户端的骑乘动作名，世界渲染按实际载具选择矿车姿势。
            if (vehicle instanceof net.minecraft.entity.vehicle.BoatEntity
                    || vehicle instanceof net.minecraft.entity.vehicle.AbstractMinecartEntity) {
                return new AnimationSelection("boat", BOAT_ANIM);
            }
            if (vehicle instanceof net.minecraft.entity.passive.AbstractHorseEntity) {
                return new AnimationSelection("ride", RIDE_ANIM);
            }
        }

        var flightConfig = PonyFlightVisuals.config(player);
        boolean authoredFlight = player.getAbilities().flying && (flightConfig == null || flightConfig.showWings);
        if (authoredFlight || PonyFlightVisuals.flying(player)) {
            String action = PonyFlightVisuals.sprinting(player) ? "elytra_fly" : "fly";
            return new AnimationSelection(action, flightAnimation(action));
        }

        if (player.isTouchingWater() && (player.forwardSpeed != 0 || player.sidewaysSpeed != 0)) {
            return player.isSprinting()
                    ? new AnimationSelection("swim", SWIM_ANIM)
                    : new AnimationSelection("swim_hold", SWIM_HOLD_ANIM);
        }

        String action = PonyDirectionalGait.select(player);
        return new AnimationSelection(action, getAnimation("controller", action));
    }

    private PlayState seated(AnimationState<GeckoPlayerAnimatable> state) {
        setMainAnimation("sit");
        if (worldSoundPass) {
            boolean relaxed = player.isAlive() && !player.isSpectator() && !player.handSwinging && !player.isUsingItem()
                    && player.hurtTime == 0 && !ClientReactions.active(player) && !ClientSleep.waking(player)
                    && "auto".equals(EmoteClient.expression(player))
                    && Math.hypot(player.getX() - player.prevX, player.getZ() - player.prevZ) < .015;
            seatFrame = seatMotion.sample(player.getVehicle(), player.getWorld(), player.getUuid(), motionTime(state),
                    ClientSeat.since(player), relaxed);
        }
        var controller = state.getController();
        var previous = controller.getCurrentRawAnimation();
        var clip = seatFrame == null ? SIT_ANIM : SEATED.get(seatFrame.clip()).body();
        if (previous != clip) controller.transitionLength(seatedClip(previous) ? SeatMotion.BLEND : 0);
        controller.setAnimation(clip);
        if (seatFrame != null && seatFrame.tick() >= SeatMotion.BLEND
                && controller instanceof PonyTimedAnimationController<?> timed)
            timed.seekAnimation(seatFrame.tick());
        return PlayState.CONTINUE;
    }

    private static boolean seatedClip(RawAnimation clip) {
        return clip == SIT_ANIM || clip == SEATED.get("sit_swing").body()
                || clip == SEATED.get("sit_doze").body();
    }

    private PlayState applyRemoteAnimation(AnimationState<GeckoPlayerAnimatable> state) {
        if (player == null || isLocalPlayer())
            return null;

        String controller = state.getController().getName();
        if (!ClientNetworkHandler.hasRemoteAnimation(player.getUuid(), controller))
            return null;

        String name = ClientNetworkHandler.getRemoteAnimation(player.getUuid(), controller);
        if ("sleep".equals(name) && !player.isSleeping()) return null;
        // 通用坐姿由本地载具决定，忽略离座后迟到的同步包。
        if (SeatMotion.isSeat(name)) return null;
        if ("boat".equals(name) && !(player.getVehicle() instanceof net.minecraft.entity.vehicle.BoatEntity)
                && !(player.getVehicle() instanceof net.minecraft.entity.vehicle.AbstractMinecartEntity)) return null;
        if ("attacked".equals(name) && ClientReactions.handlesDamage(player)) return null;
        if (name == null || name.isEmpty()) {
            if ("controller".equals(controller)) setMainAnimation(null);
            state.getController().stop();
            return PlayState.STOP;
        }

        RawAnimation animation = getAnimation(controller, name);
        if (animation == null)
            return null;

        if ("controller".equals(controller)) setMainAnimation(name);

        if (isOneShot(controller, name) && state.getController().getCurrentRawAnimation() == animation
                && state.getController().hasAnimationFinished()) {
            if ("controller".equals(controller)) setMainAnimation(null);
            state.getController().stop();
            return PlayState.STOP;
        }

        applyAnimation(state, animation);
        return PlayState.CONTINUE;
    }

    private RawAnimation getAnimation(String controller, String name) {
        if (!"controller".equals(controller))
            return null;

        return switch (PonyGroundGait.playbackClip(name, player)) {
            case "fly", "elytra_fly" -> flightAnimation(name);
            case "swim" -> SWIM_ANIM;
            case "swim_hold" -> SWIM_HOLD_ANIM;
            case "sneak" -> SNEAK_ANIM;
            case "sneak_back" -> SNEAK_BACK_ANIM;
            case "sneak_left" -> SNEAK_LEFT_ANIM;
            case "sneak_right" -> SNEAK_RIGHT_ANIM;
            case "sneaking" -> SNEAKING_ANIM;
            case "run" -> RUN_ANIM;
            case "backward_walk" -> BACKWARD_WALK_ANIM;
            case "slowed_backward_walk" -> SLOWED_BACKWARD_WALK_ANIM;
            case "walk" -> WALK_ANIM;
            case "walk_left" -> WALK_LEFT_ANIM;
            case "walk_right" -> WALK_RIGHT_ANIM;
            case "slow_walk" -> SLOW_WALK_ANIM;
            case "slow_walk_earsdown" -> SLOW_WALK_EARSDOWN_ANIM;
            case "weary_walk" -> WEARY_WALK_ANIM;
            case "slowed_walk" -> SLOWED_WALK_ANIM;
            case "slowed_walk_earsdown" -> SLOWED_WALK_EARSDOWN_ANIM;
            case "idle" -> IDLE_ANIM;
            case "attacked" -> ATTACKED_ANIM;
            case "sleep" -> SLEEP_ANIM;
            case "boat" -> BOAT_ANIM;
            case "ride" -> RIDE_ANIM;
            case "ride_pig" -> RIDE_PIG_ANIM;
            case "sit" -> SIT_ANIM;
            default -> null;
        };
    }

    private boolean isOneShot(String controller, String name) {
        return "controller".equals(controller) && "attacked".equals(name);
    }

    private PlayState playAnimation(AnimationState<GeckoPlayerAnimatable> state, AnimationSelection selection) {
        if ("controller".equals(state.getController().getName())) setMainAnimation(selection.name());
        applyAnimation(state, selection.animation());
        if (isLocalPlayer()) {
            ClientNetworkHandler.sendAnimation(state.getController().getName(), selection.name());
        }
        return PlayState.CONTINUE;
    }

    private RawAnimation flightAnimation(String action) {
        var config = PonyFlightVisuals.config(player);
        return PonyFlightAnimations.select(config != null && !config.showWings && PonyFlightVisuals.eligible(player),
                "elytra_fly".equals(action) ? ELYTRA_FLY_ANIM : FLY_ANIM);
    }

    private void applyAnimation(AnimationState<GeckoPlayerAnimatable> state, RawAnimation animation) {
        var controller = state.getController();
        if (controller instanceof PonySneakController<?> locomotion) {
            locomotion.setPlaybackSpeed(PonySneakController.speed(mainAnimationName,
                    player == null ? Double.NaN : player.limbAnimator.getSpeed(state.getPartialTick()), player));
            var landing = PonyDirectionalGait.landing(player);
            if (landing != null && landing.resuming()
                    && landing.gait().equals(PonyGroundGait.playbackClip(mainAnimationName, player))) {
                controller.transitionLength(0);
                controller.setAnimation(animation);
                locomotion.seekAnimation(landing.phase(state.getPartialTick()));
                return;
            }
        }
        if (animation == RUN_ANIM && controller instanceof PonySneakController<?> locomotion) {
            double resume = ClientAirMotion.resumeRun(player);
            if (Double.isFinite(resume)) {
                controller.transitionLength(0);
                controller.setAnimation(animation);
                locomotion.seekAnimation((resume + state.getPartialTick() * PonySneakController.speed("run", 0, player)) % 7.5);
                return;
            }
        }
        if ("controller".equals(controller.getName()) && controller.getCurrentRawAnimation() != animation) {
            var previous = controller.getCurrentRawAnimation();
            boolean immediate = previous != null && (previous == MINECART_ANIM || seatedClip(previous)
                    || SLEEP.containsValue(previous));
            controller.transitionLength(immediate ? 0 : PonyFlightAnimations.transitionTicks(previous, animation));
        }
        controller.setAnimation(animation);
        if (controller instanceof PonySneakController<?> locomotion && PonyDirectionalGait.moving(mainAnimationName))
            locomotion.followGait(player, PonyGroundGait.playbackClip(mainAnimationName, player), state.getPartialTick());
    }

    private PlayState stopAnimation(AnimationState<GeckoPlayerAnimatable> state) {
        if ("controller".equals(state.getController().getName())) setMainAnimation(null);
        state.getController().stop();
        if (isLocalPlayer()) {
            ClientNetworkHandler.sendAnimation(state.getController().getName(), "");
        }
        return PlayState.STOP;
    }

    private boolean isLocalPlayer() {
        AbstractClientPlayerEntity localPlayer = MinecraftClient.getInstance().player;
        return localPlayer != null && player != null && localPlayer.getUuid().equals(player.getUuid());
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public double getTick(Object o) {
        return player != null ? player.age : 0;
    }
}
