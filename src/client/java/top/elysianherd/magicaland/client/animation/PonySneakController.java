package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import top.elysianherd.magicaland.client.sound.PonyHoofCadence;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animatable.model.CoreGeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.state.BoneSnapshot;
import software.bernie.geckolib.cache.object.GeoBone;
import top.elysianherd.magicaland.client.api.AppearanceAnatomy;
import top.elysianherd.magicaland.client.model.GeckoPlayerAnimatable;

/** 仅主动作使用连续的局部时钟；Gecko 的直接倍率会重新缩放已播放时间。 */
public class PonySneakController<T extends GeoAnimatable> extends PonyTimedAnimationController<T> {
    private final PonyGaitTurn turn = new PonyGaitTurn();
    private final PonyLandingPose landingPose = new PonyLandingPose();
    private final ReactionPose reactionPose = new ReactionPose();
    private final WakePose wakePose = new WakePose();
    private final WingFlightPose wingPose = new WingFlightPose();
    private WingFlightMotion.Frame flight;
    private final AetherPose aetherPose = new AetherPose();
    private WinglessFrame aether;
    private final SwimPose swimPose = new SwimPose();
    private SwimMotion.Frame swim;
    private boolean automaticEyes;
    private LandingStride landing;
    private Map<String, float[]> brakeStart;
    private Map<String, float[]> airStart;
    private PonyJumpAnimation.Frame air;
    private double brakeTime = Double.NaN;
    private PonyDirectionalGait.Motion motion;
    private double previousTick = Double.NaN, playbackTick, playbackSpeed = 1;
    private PhaseObserver phaseObserver;
    private Map<String, CoreGeoBone> processingBones;
    private Map<String, BoneSnapshot> processingSnapshots;

    @FunctionalInterface
    public interface PhaseObserver {
        void accept(String action, double phaseTicks, float partialTick);
    }

    public PonySneakController<T> observePhase(PhaseObserver observer) {
        phaseObserver = observer;
        return this;
    }

    public PonySneakController(T animatable, String name, int transitionTicks, AnimationStateHandler<T> handler) {
        super(animatable, name, transitionTicks, handler);
    }

    public static double speed(String action, double limbSpeed) {
        return PonyHoofCadence.speed(action, limbSpeed);
    }

    public static double speed(String action, double limbSpeed, LivingEntity player) {
        action = PonyGroundGait.playbackClip(action, player);
        if (player != null && PonyDirectionalGait.moving(action)) {
            var m = player instanceof AbstractClientPlayerEntity client ? PonyDirectionalGait.motion(client, action) : null;
            if (m != null) return m.step;
            if (PonyDirectionalGait.sneaking(action)) return PonyDirectionalGait.speed(player, action);
        }
        double reference = PonyGroundGait.referenceSpeed(action);
        if (player == null || reference == 0) return speed(action, limbSpeed);
        return PonyGroundGait.walkSpeed(player) / reference;
    }

    public void followGait(AbstractClientPlayerEntity player, String action, float partial) {
        motion = PonyDirectionalGait.motion(player, action);
        if (motion == null) return;
        // 相位由位移时钟提供。即使顶墙停步，Gecko 也需要推进以切换动作。
        setPlaybackSpeed(1);
        seekAnimation(motion.phase(partial));
    }

    public void flight(WingFlightMotion.Frame frame) { flight = frame; }

    public void aether(WinglessFrame frame) { aether = frame; }

    public void swim(SwimMotion.Frame frame, boolean automatic) {
        swim = frame;
        automaticEyes = automatic;
    }

    public void followAir(PonyJumpAnimation.Frame frame, AbstractClientPlayerEntity player) {
        air = frame;
        landing = PonyDirectionalGait.landing(player);
        seekAnimation(frame.time());
    }

    public void beginBrake(double time) {
        brakeTime = time;
    }

    public void setPlaybackSpeed(double speed) {
        playbackSpeed = Double.isFinite(speed) ? Math.max(0, speed) : 1;
    }

    public void normalizeRootYawForTransition() {
        if (processingBones == null || processingSnapshots == null) return;
        CoreGeoBone root = processingBones.get("Root");
        if (root == null) return;
        BoneSnapshot initial = root.getInitialSnapshot();
        float rest = initial == null ? 0 : initial.getRotY();
        if (!Float.isFinite(rest)) return;
        normalizeYaw(processingSnapshots.get("Root"), initial, rest);
        normalizeYaw(boneSnapshots.get("Root"), initial, rest);
        if (Float.isFinite(root.getRotY())) root.setRotY(shortestYaw(root.getRotY(), rest));
    }

    public void normalizeWaveRotationsForTransition() {
        if (processingBones == null || processingSnapshots == null) return;
        for (String name : new String[] {"LForeLeg", "RForeLeg", "LHindLeg", "RHindLeg"}) {
            if (!(processingBones.get(name) instanceof GeoBone bone)) continue;
            // 退场读取本玩家的上一帧快照。
            var rotation = PonyEmotePose.localRotation(bone, processingSnapshots);
            if (!rotation.isFinite()) continue;
            PonyEmotePose.setRotation(bone, rotation);
            for (BoneSnapshot snapshot : new BoneSnapshot[] {processingSnapshots.get(name), boneSnapshots.get(name)})
                if (snapshot != null && snapshot != bone.getInitialSnapshot())
                    snapshot.updateRotation(bone.getRotX(), bone.getRotY(), bone.getRotZ());
        }
    }

    private static void normalizeYaw(BoneSnapshot snapshot, BoneSnapshot initial, float rest) {
        if (snapshot != null && snapshot != initial && Float.isFinite(snapshot.getRotY()))
            snapshot.updateRotation(snapshot.getRotX(), shortestYaw(snapshot.getRotY(), rest), snapshot.getRotZ());
    }

    private static float shortestYaw(float yaw, float rest) {
        return (float) (rest + Math.IEEEremainder((double) yaw - rest, Math.PI * 2));
    }

    @Override
    public void process(CoreGeoModel<T> model, AnimationState<T> state, Map<String, CoreGeoBone> bones,
                        Map<String, BoneSnapshot> snapshots, double tick, boolean crashOnMissingBone) {
        motion = null;
        flight = null;
        aether = null;
        swim = null;
        air = null;
        landing = null;
        brakeTime = Double.NaN;
        var previous = currentAnimation == null ? null : currentAnimation.animation();
        boolean wasRunning = previous != null && "run".equals(previous.name());
        if (Double.isFinite(tick) && (!Double.isFinite(previousTick) || tick > previousTick)) {
            if (!Double.isFinite(previousTick)) playbackTick = tick;
            else playbackTick += (tick - previousTick) * playbackSpeed;
            previousTick = tick;
        }
        // 跨过循环末端时保留余时，避免步频受帧率影响。
        if (animationState == State.RUNNING && !shouldResetTick && currentAnimation != null
                && (PonyGroundGait.referenceSpeed(currentAnimation.animation().name()) > 0
                    || PonyDirectionalGait.moving(currentAnimation.animation().name()))) {
            double length = currentAnimation.animation().length();
            double elapsed = playbackTick - tickOffset;
            if (length > 0 && elapsed >= length) tickOffset += Math.floor(elapsed / length) * length;
        }
        Map<String, CoreGeoBone> previousBones = processingBones;
        Map<String, BoneSnapshot> previousSnapshots = processingSnapshots;
        processingBones = bones;
        processingSnapshots = snapshots;
        try {
            // 芭蕾退出时只消去已完成的整圈，保留姿势过渡。
            super.process(model, state, bones, snapshots, playbackTick, crashOnMissingBone);
        } finally {
            processingBones = previousBones;
            processingSnapshots = previousSnapshots;
        }
        if (previous != null && currentAnimation != null && previous != currentAnimation.animation()
                && ("minecart".equals(previous.name()) || BoatMotion.riding(previous.name())
                || (SeatMotion.isSeat(previous.name()) && !SeatMotion.isSeat(currentAnimation.animation().name()))
                || (previous.name().startsWith("sleep") && !currentAnimation.animation().name().startsWith("sleep"))))
            PonyGaitTurn.releaseUnused(previous, boneAnimationQueues);
        if (motion != null && animationState == State.RUNNING && currentAnimation != null
                && motion.action.equals(currentAnimation.animation().name()) && Double.isFinite(motion.phase(state.getPartialTick()))) {
            turn.apply(motion, state.getPartialTick(),
                    motion.previous == null ? null : model.getAnimation(animatable, motion.previous),
                    currentAnimation.animation(), boneAnimationQueues);
        } else turn.reset();
        if (air != null && air.blend() < 1 && currentAnimation != null) {
            if (airStart == null || air.blend() == 0) airStart = PonyGaitTurn.captureBrake(snapshots);
            if (airStart != null) {
                var pose = PonyReactionPose.sample(currentAnimation.animation(), air.time());
                if (air.action().sneakJump()) turn.blendLaunch(airStart, pose, (float) air.blend(), boneAnimationQueues);
                else PonyGaitTurn.write(PonyGaitTurn.blend(airStart, pose, (float) air.blend()), boneAnimationQueues);
            }
        } else airStart = null;
        if (air != null && currentAnimation != null && air.blend() >= 1 && (landing != null || air.action().sneakLand())) {
            landingPose.apply(currentAnimation.animation(), air.time(), landing, state.getPartialTick(),
                    name -> model.getAnimation(animatable, name), boneAnimationQueues);
        }
        if (brakeTime < 1.5 && animationState == State.RUNNING && currentAnimation != null) {
            if (wasRunning) brakeStart = PonyGaitTurn.captureBrake(snapshots);
            if (brakeStart != null) turn.blendBrake(brakeStart, currentAnimation.animation(), brakeTime, boneAnimationQueues);
        } else brakeStart = null;
        if (flight != null && currentAnimation != null && "wing_hover".equals(currentAnimation.animation().name())) {
            wingPose.apply(flight, name -> model.getAnimation(animatable, name), snapshots, boneAnimationQueues);
        } else wingPose.reset();
        if (aether != null && currentAnimation != null
                && (aether.hoisted() ? "hoist_sway" : "aether_hover").equals(currentAnimation.animation().name())) {
            aetherPose.apply(aether, name -> model.getAnimation(animatable, name), snapshots, boneAnimationQueues);
        } else aetherPose.release(air, currentAnimation == null ? null : currentAnimation.animation(), tick, boneAnimationQueues);
        if (swim != null && currentAnimation != null && "lake_rest".equals(currentAnimation.animation().name())) {
            swimPose.apply(swim, automaticEyes, tick, name -> model.getAnimation(animatable, name), snapshots, boneAnimationQueues);
        } else swimPose.leave(air, currentAnimation == null ? null : currentAnimation.animation(), tick, boneAnimationQueues);
        if (currentAnimation != null && BoatMotion.riding(currentAnimation.animation().name())
                && animatable instanceof GeckoPlayerAnimatable rider && rider.boatFrame() != null) {
            var player = rider.getPlayer();
            float partial = state.getPartialTick();
            var config = rider.boatFrame().raft() ? AppearanceAnatomy.forPlayer(player) : null;
            rider.setBoatDetails(BoatPose.apply(rider.boatFrame(), config != null && config.tailMirrored,
                    net.minecraft.util.math.MathHelper.lerpAngleDegrees(partial, player.prevHeadYaw, player.headYaw),
                    net.minecraft.util.math.MathHelper.lerp(partial, player.prevPitch, player.getPitch()),
                    name -> model.getAnimation(animatable, name), boneAnimationQueues));
        } else if (currentAnimation != null && "minecart".equals(currentAnimation.animation().name())
                && animatable instanceof GeckoPlayerAnimatable rider && rider.minecartFrame() != null) {
            var player = rider.getPlayer();
            float partial = state.getPartialTick();
            MinecartPose.apply(currentAnimation.animation(), rider.minecartFrame(),
                    net.minecraft.util.math.MathHelper.lerpAngleDegrees(partial, player.prevHeadYaw, player.headYaw),
                    net.minecraft.util.math.MathHelper.lerp(partial, player.prevPitch, player.getPitch()), boneAnimationQueues);
        } else if (currentAnimation != null && animatable instanceof GeckoPlayerAnimatable pony && pony.worldSoundPass()) {
            var reaction = ClientReactions.sample(pony.getPlayer(), state.getPartialTick());
            if (reaction != null) {
                reactionPose.apply(reaction, currentAnimation.animation().name(), name -> model.getAnimation(animatable, name),
                        boneAnimationQueues);
            } else {
                var wake = ClientSleep.wake(pony.getPlayer(), state.getPartialTick());
                if (wake != null) wakePose.apply(wake, currentAnimation.animation().name(),
                        name -> model.getAnimation(animatable, name), boneAnimationQueues);
            }
        }
        if (phaseObserver != null && animationState == State.RUNNING && currentAnimation != null) {
            phaseObserver.accept(currentAnimation.animation().name(),
                    Math.max(0, playbackTick - tickOffset) * getAnimationSpeed(), state.getPartialTick());
        }
    }
}
