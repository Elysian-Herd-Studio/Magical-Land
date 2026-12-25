package top.elysianherd.magicaland.client.sound;

import top.elysianherd.magicaland.client.ClientEvents;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.animation.ClientAetherFlight;
import top.elysianherd.magicaland.client.animation.WinglessFrame;
import top.elysianherd.magicaland.client.animation.ClientBrake;
import top.elysianherd.magicaland.client.animation.ClientAirMotion;
import top.elysianherd.magicaland.client.animation.ClientIdle;
import top.elysianherd.magicaland.client.animation.ClientWeather;
import top.elysianherd.magicaland.client.animation.PonySneakController;
import top.elysianherd.magicaland.client.animation.PonyDirectionalGait;
import top.elysianherd.magicaland.client.api.AppearanceAnatomy;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.model.GeckoPlayerAnimatable;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.PonyHeldItems;
import top.elysianherd.magicaland.client.render.ShieldMotion;
import top.elysianherd.magicaland.idle.IdleSchedule;

/** 声音只在客户端 tick 播放；世界动画提供相位，第一人称使用同一套步态时钟。 */
public final class PonyHoofSounds {
    private static final Map<UUID, Track> TRACKS = new HashMap<>();
    private static final Set<SoundType> HARD = Set.of(SoundType.WOOD, SoundType.STONE,
            SoundType.METAL, SoundType.GLASS, SoundType.ANVIL, SoundType.BASALT,
            SoundType.NETHER_BRICKS, SoundType.NETHER_ORE, SoundType.NETHERITE_BLOCK,
            SoundType.COPPER, SoundType.TUFF, SoundType.CALCITE, SoundType.DRIPSTONE_BLOCK,
            SoundType.DEEPSLATE, SoundType.DEEPSLATE_BRICKS, SoundType.DEEPSLATE_TILES,
            SoundType.POLISHED_DEEPSLATE, SoundType.BAMBOO_WOOD, SoundType.NETHER_WOOD,
            SoundType.CHERRY_WOOD, SoundType.MUD_BRICKS, SoundType.BONE_BLOCK);
    private static ClientLevel trackedWorld;
    private static AbstractClientPlayer trackedSelf;
    private static boolean initialized;

    private PonyHoofSounds() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        ClientEvents.onTick(PonyHoofSounds::tick);
        ClientEvents.onDisconnect(client -> clear());
        ClientEvents.onReload(ResourceLocation.fromNamespaceAndPath("magicaland", "hoof_sounds"),
                manager -> Minecraft.getInstance().execute(PonyHoofSounds::clear));
    }

    public static boolean shouldReplace(AbstractClientPlayer player) {
        Minecraft client = Minecraft.getInstance();
        if (!initialized || client.level == null || player.level() != client.level
                || !Config.getInstance().replacePlayerModel || !player.isAlive() || player.isRemoved()
                || player.isSpectator() || player.isSilent() || player.isPassenger() || player.isSleeping()
                || player.isInWater() || player.isInLava() || player.onClimbable()
                || player.isFallFlying() || player.getAbilities().flying || PonyFlightVisuals.flying(player)) return false;
        return player == client.player ? ModelManager.getAppliedModel() != null
                : ClientNetworkHandler.supportsHoofSteps() && ClientNetworkHandler.remoteModels.containsKey(player.getUUID());
    }

    /** 仅由已确定来源的原版脚步调用，不按位置猜测发声玩家。 */
    public static boolean interceptEntityStep(AbstractClientPlayer player, SoundEvent sound) {
        return shouldReplace(player);
    }

    public static void observeAnimation(AbstractClientPlayer player, String action, double phase, double tick) {
        if (player == null || !Double.isFinite(phase) || !Double.isFinite(tick)) return;
        Track track = TRACKS.get(player.getUUID());
        if (track == null || track.player != player || tick <= track.observedTick) return;
        track.observedAction = action;
        track.observedPhase = phase;
        track.observedTick = tick;
    }

    public static double runPhase(AbstractClientPlayer player) {
        Track track = player == null ? null : TRACKS.get(player.getUUID());
        if (track == null || track.player != player) return Double.NaN;
        double observed = "run".equals(track.observedAction) ? track.observedPhase : Double.NaN;
        return track.cadence.runPhase(player.tickCount, observed, track.observedTick);
    }

    private static void tick(Minecraft client) {
        if (client.level != trackedWorld || client.player != trackedSelf) {
            clear();
            trackedWorld = client.level;
            trackedSelf = client.player;
        }
        if (client.level == null || client.player == null || !Config.getInstance().replacePlayerModel) {
            TRACKS.clear();
            return;
        }
        if (client.isPaused()) return;
        Vec3 listener = client.gameRenderer.getMainCamera().getPosition();
        Set<UUID> present = new HashSet<>();
        for (AbstractClientPlayer player : client.level.players()) {
            if (!shouldReplace(player) || player.isSilent() || player.distanceToSqr(listener) > 20 * 20) continue;
            UUID id = player.getUUID();
            present.add(id);
            Track track = TRACKS.get(id);
            if (track == null || track.player != player) {
                track = new Track(player);
                TRACKS.put(id, track);
            }
            var flight = ClientAetherFlight.frame(player, 0);
            if (flight != null && flight.landing()) {
                track.position = player.position();
                track.cadence.reset();
                int pair = track.landingContact(flight);
                if (pair != 0 && player.onGround() && client.options.getSoundSourceVolume(SoundSource.MASTER) > 0
                        && client.options.getSoundSourceVolume(SoundSource.PLAYERS) > 0)
                    play(client, player, pair, true, .38f);
                continue;
            }
            String action = track.animation.hoofAnimation();
            double rate = PonySneakController.speed(action, player.walkAnimation.speed(), player);
            Vec3 displacement = player.position().subtract(track.position);
            double distance = displacement.horizontalDistanceSqr();
            if (distance >= 4 || displacement.lengthSqr() >= 64) {
                track.cadence.reset();
                track.observedTick = Double.NEGATIVE_INFINITY;
            }
            boolean moving = distance > 1e-8 && distance < 4;
            double phase = Double.NaN;
            var air = ClientAirMotion.frame(player, 0);
            var landing = PonyDirectionalGait.landing(player);
            if (landing != null && landing.stepping()) {
                action = landing.gait();
                rate = landing.speed();
                phase = landing.phase(0);
            } else if (air != null && action.equals(ClientAirMotion.soundClip(player))) {
                phase = ClientAirMotion.touchingDown(player) ? 0 : air.time();
            } else if ("run".equals(action) && Double.isFinite(ClientAirMotion.resumeRun(player))) {
                phase = ClientAirMotion.resumeRun(player);
            } else if (action.startsWith("brake_")) {
                if (action.equals(ClientBrake.clip(player))) phase = ClientBrake.elapsed(player, 0);
            } else if (PonyDirectionalGait.moving(action)) {
                phase = PonyDirectionalGait.phase(player, action, 0);
                moving &= Double.isFinite(phase);
            } else {
                double elapsed = player.tickCount - track.observedTick;
                if (action.equals(track.observedAction) && elapsed >= 0 && elapsed <= 3)
                    phase = track.observedPhase + elapsed * rate;
            }
            track.position = player.position();
            // 停住、顶墙或传送都不补播积压的落蹄声。
            var impacts = track.cadence.updateAtRate(action, player.tickCount, rate, player.onGround(), moving, phase);
            int restingHoof = track.idleContact();
            if (client.options.getSoundSourceVolume(SoundSource.MASTER) <= 0
                    || client.options.getSoundSourceVolume(SoundSource.PLAYERS) <= 0) continue;
            int guard = ShieldMotion.hoofContacts(player);
            if (guard >= 0) {
                if (guard != 0) play(client, player, guard, false, .58f);
                continue;
            }
            if (restingHoof != 0) play(client, player, restingHoof, false, .4f);
            for (var impact : impacts) play(client, player, impact.hoofMask(), impact.landing(), impact.intensity());
        }
        TRACKS.keySet().retainAll(present);
    }

    private static void play(Minecraft client, AbstractClientPlayer player, int hooves, boolean landing, float intensity) {
        var config = player == client.player ? ModelManager.getAppliedModel() : ClientNetworkHandler.remoteModels.get(player.getUUID());
        config = AppearanceAnatomy.apply(player.getUUID(), config);
        var held = PonyHeldItems.frame(player, config, 0);
        if (held.raises(true)) hooves &= ~PonyHoofCadence.LEFT_FRONT;
        if (held.raises(false)) hooves &= ~PonyHoofCadence.RIGHT_FRONT;
        if (hooves == 0) return;
        BlockPos pos = player.getOnPos();
        BlockState state = client.level.getBlockState(pos);
        BlockState above = client.level.getBlockState(pos.above());
        if (above.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS) || above.is(BlockTags.COMBINATION_STEP_SOUND_BLOCKS)) state = above;
        if (state.isAir()) state = client.level.getBlockState(player.getOnPosLegacy());
        SoundType group = state.getSoundType();
        if (state.isAir() || group == SoundType.EMPTY) return;
        SoundEvent sound = HARD.contains(group) ? SoundEvents.HORSE_STEP_WOOD : SoundEvents.HORSE_STEP;
        String contact = landing ? ClientAirMotion.soundClip(player) : null;
        boolean quiet = player.isShiftKeyDown() || "sneak_land".equals(contact) || "sneak_step_land".equals(contact);
        float volume = quiet ? .028f : landing ? .18f : player.isSprinting() ? .14f : .10f;
        volume *= intensity * (float) Math.sqrt(Math.max(1, Integer.bitCount(hooves)));
        if (group == SoundType.WOOL || group == SoundType.MOSS_CARPET) volume *= .45f;
        volume = Math.min(.28f, volume);
        float pitch = .94f + player.getRandom().nextFloat() * .12f;
        var step = new SimpleSoundInstance(sound, SoundSource.PLAYERS, volume, pitch,
                SoundInstance.createUnseededRandom(), player.getX(), player.getY() + .06, player.getZ());
        if (landing && ClientAirMotion.touchingDown(player)) client.getSoundManager().playDelayed(step, 1);
        else client.getSoundManager().play(step);
    }

    private static void clear() {
        TRACKS.clear();
        trackedWorld = null;
        trackedSelf = null;
    }

    private static final class Track {
        final AbstractClientPlayer player;
        final GeckoPlayerAnimatable animation = new GeckoPlayerAnimatable();
        final PonyHoofCadence cadence = new PonyHoofCadence();
        Vec3 position;
        String observedAction;
        double observedTick = Double.NEGATIVE_INFINITY, observedPhase;
        IdleSchedule.Action lastIdle;
        int lastPhase, lastWipe = -1;

        int landingStart = Integer.MIN_VALUE;
        double landingTime;

        int landingContact(WinglessFrame flight) {
            int start = flight.start();
            double time = flight.time();
            double from = start == landingStart ? landingTime : time - 1;
            landingStart = start;
            landingTime = time;
            if (from < flight.hindContact() && time >= flight.hindContact()) return PonyHoofCadence.LEFT_HIND | PonyHoofCadence.RIGHT_HIND;
            if (from < flight.frontContact() && time >= flight.frontContact()) return PonyHoofCadence.LEFT_FRONT | PonyHoofCadence.RIGHT_FRONT;
            return 0;
        }

        int idleContact() {
            int wipe = ClientWeather.wipeTick(player);
            boolean contact = lastWipe == 79 && wipe == 80;
            lastWipe = wipe;
            if (contact && player.onGround()) return PonyHoofCadence.LEFT_FRONT;
            var action = ClientIdle.action(player);
            int phase = (int) ClientIdle.elapsed(player, 0) - IdleSchedule.TRANSITION_TICKS;
            boolean consecutive = action == lastIdle && phase == lastPhase + 1;
            lastIdle = action;
            lastPhase = phase;
            if (!consecutive || !player.onGround()) return 0;
            if (action == IdleSchedule.Action.STRETCH && (phase == 37 || phase == 109))
                return PonyHoofCadence.RIGHT_HIND;
            if (action == IdleSchedule.Action.SCRATCH && phase == 142) return PonyHoofCadence.RIGHT_FRONT;
            return 0;
        }

        Track(AbstractClientPlayer player) {
            this.player = player;
            position = player.position();
            animation.setPlayer(player);
        }
    }
}
