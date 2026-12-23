package top.elysianherd.magicaland.client.sound;

import top.elysianherd.magicaland.client.ClientEvents;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import top.elysianherd.magicaland.api.SilentMagicHeldItem;
import top.elysianherd.magicaland.api.client.AppearanceOverrides;
import top.elysianherd.magicaland.api.client.Appearances;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.animation.ClientAetherFlight;
import top.elysianherd.magicaland.client.api.AppearanceAnatomy;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.network.NetworkHandler;

/** 持物、施法与悬浮共用客户端魔法音源。 */
public final class MagicHeldItemSounds {
    private static final SoundEvent CAST = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("magicaland", "magic.cast"));
    private static final SoundEvent AURA = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("magicaland", "magic.aura"));
    private static final SoundEvent END = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("magicaland", "magic.end"));
    private static final MagicSoundState STATE = new MagicSoundState();
    private static final Map<UUID, Voice> LOOPS = new LinkedHashMap<>();
    private static final Map<UUID, Voice> BURSTS = new LinkedHashMap<>();
    private static SoundInstance previewAura, previewBurst;
    private static ClientLevel trackedWorld;
    private static AbstractClientPlayer trackedPlayer;
    private static boolean initialized;

    private MagicHeldItemSounds() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        ClientEvents.onTick(MagicHeldItemSounds::tick);
        ClientEvents.onDisconnect(client -> clear(client));
        ClientEvents.onStopping(MagicHeldItemSounds::clear);
        ClientEvents.onReload(ResourceLocation.fromNamespaceAndPath("magicaland", "magic_held_sounds"), manager -> {
            Minecraft client = Minecraft.getInstance();
            client.execute(() -> clear(client));
        });
    }

    public static void startPreview() {
        if (previewAura != null) return;
        Minecraft client = Minecraft.getInstance();
        if (!Appearances.canPlayMagicSounds()) return;
        SoundManager sounds = client.getSoundManager();
        if (client.player != null) {
            UUID id = client.player.getUUID();
            Voice loop = LOOPS.remove(id), burst = BURSTS.remove(id);
            if (loop != null) loop.finish(sounds);
            if (burst != null) burst.finish(sounds);
        }
        if (previewBurst != null) sounds.stop(previewBurst);
        previewBurst = playPreview(sounds, CAST);
        previewAura = playPreview(sounds, AURA);
    }

    public static void stopPreview() {
        if (previewAura == null) return;
        Minecraft client = Minecraft.getInstance();
        SoundManager sounds = client.getSoundManager();
        clearPreview(sounds);
        if (Appearances.canPlayMagicSounds()) previewBurst = playPreview(sounds, END);
    }

    // 相对听者播放，主菜单与暂停界面都无需世界音源的逐帧更新。
    private static SoundInstance playPreview(SoundManager sounds, SoundEvent event) {
        SoundInstance sound = new SimpleSoundInstance(event.getLocation(), SoundSource.PLAYERS,
                gain(event), 1, SoundInstance.createUnseededRandom(), event == AURA, 0,
                SoundInstance.Attenuation.NONE, 0, 0, 0, true);
        sounds.play(sound);
        return sound;
    }

    private static void clearPreview(SoundManager sounds) {
        if (previewAura != null) sounds.stop(previewAura);
        if (previewBurst != null) sounds.stop(previewBurst);
        previewAura = previewBurst = null;
    }

    private static float gain(SoundEvent event) {
        return event == AURA ? .070f : event == CAST ? .24f : .18f;
    }

    private static boolean triggersHoldingSound(ItemStack stack) {
        return !stack.isEmpty() && !(stack.getItem() instanceof SilentMagicHeldItem);
    }

    private static void tick(Minecraft client) {
        if (client.level != trackedWorld || client.player != trackedPlayer) {
            clear(client);
            trackedWorld = client.level;
            trackedPlayer = client.player;
        }
        if (!Appearances.canPlayMagicSounds()) {
            clearPreview(client.getSoundManager());
            clearWorld(client.getSoundManager());
            return;
        }
        if (previewAura != null && !ModelManager.isEditing()) clearPreview(client.getSoundManager());
        if (client.level == null || client.player == null) return;
        if (!Config.getInstance().replacePlayerModel) {
            clearWorld(client.getSoundManager());
            return;
        }
        if (client.isPaused()) return;

        Vec3 listener = client.gameRenderer.getMainCamera().getPosition();
        List<MagicSoundState.Observation> observations = new ArrayList<>();
        Map<UUID, AbstractClientPlayer> entities = new LinkedHashMap<>();
        for (AbstractClientPlayer player : client.level.players()) {
            boolean local = player == client.player;
            if (local && previewAura != null) continue;
            ModelConfig model = eligibleModel(client, player, local);
            if (model == null) continue;
            double distance = player.position().add(0, player.getEyeHeight() * .75, 0).distanceTo(listener);
            if (distance >= MagicSoundState.RANGE) continue;
            UUID id = player.getUUID();
            entities.put(id, player);
            boolean holding = (!local || !client.options.getCameraType().isFirstPerson()
                    || Config.getInstance().firstPersonMagicGlow)
                    && (triggersHoldingSound(player.getMainHandItem()) || triggersHoldingSound(player.getOffhandItem()));
            var flight = model.showWings ? null : ClientAetherFlight.frame(player, 0);
            boolean flying = !model.showWings && (flight == null ? PonyFlightVisuals.flying(player) : flight.horn() > .01f);
            boolean casting = !holding && !flying && !player.isPassenger() && AppearanceOverrides.magicActive(id);
            observations.add(new MagicSoundState.Observation(id, player.getId(), local,
                    holding || casting, flying, distance));
        }
        MagicSoundState.Frame frame = STATE.advance(observations);
        SoundManager sounds = client.getSoundManager();
        Iterator<Map.Entry<UUID, Voice>> iterator = LOOPS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Voice> entry = iterator.next();
            Voice voice = entry.getValue();
            MagicSoundState.Observation observation = frame.eligible().get(entry.getKey());
            boolean active = frame.loops().containsKey(entry.getKey());
            // 离开范围、模型关闭等立即停止；正常放下则用包络淡出。
            if (observation == null || voice.incarnation != observation.incarnation()) {
                voice.finish(sounds);
                iterator.remove();
                continue;
            }
            voice.update(entities.get(entry.getKey()), observation.distance(), active);
            if (voice.isStopped() || (voice.age >= 20 && voice.age % 20 == 0 && !sounds.isActive(voice))) {
                voice.finish(sounds);
                iterator.remove();
            }
        }
        for (MagicSoundState.Observation observation : frame.loops().values()) {
            if (LOOPS.containsKey(observation.id())) continue;
            if (LOOPS.size() >= MagicSoundState.MAX_LOOPS) {
                Iterator<Map.Entry<UUID, Voice>> outgoing = LOOPS.entrySet().iterator();
                while (outgoing.hasNext()) {
                    Map.Entry<UUID, Voice> entry = outgoing.next();
                    if (!frame.loops().containsKey(entry.getKey())) {
                        entry.getValue().finish(sounds);
                        outgoing.remove();
                        break;
                    }
                }
            }
            if (LOOPS.size() >= MagicSoundState.MAX_LOOPS) continue;
            Voice voice = new Voice(AURA, observation);
            voice.update(entities.get(observation.id()), observation.distance(), true);
            LOOPS.put(observation.id(), voice);
            sounds.play(voice);
        }
        Iterator<Voice> bursts = BURSTS.values().iterator();
        while (bursts.hasNext()) {
            Voice voice = bursts.next();
            MagicSoundState.Observation observation = frame.eligible().get(voice.playerId);
            if (observation == null || voice.incarnation != observation.incarnation() || voice.age >= 80
                    || (voice.age >= 20 && !sounds.isActive(voice))) {
                voice.finish(sounds);
                bursts.remove();
            } else voice.update(entities.get(voice.playerId), observation.distance(), true);
        }
        for (MagicSoundState.Event event : frame.events()) {
            MagicSoundState.Observation observation = frame.eligible().get(event.id());
            if (observation == null) continue;
            boolean cast = event.burst() == MagicSoundState.Burst.CAST;
            Voice voice = new Voice(cast ? CAST : END, observation);
            voice.update(entities.get(event.id()), observation.distance(), true);
            Voice previous = BURSTS.put(event.id(), voice);
            if (previous != null) previous.finish(sounds);
            sounds.play(voice);
        }
    }

    private static ModelConfig eligibleModel(Minecraft client, AbstractClientPlayer player, boolean local) {
        if (player.isRemoved() || !player.isAlive() || player.isSpectator() || player.isInvisible()
                || player.isSleeping()) return null;
        ModelConfig model;
        if (local) {
            model = ModelManager.getAppliedModel();
        } else {
            if (!NetworkHandler.serverHasMod) return null;
            model = ClientNetworkHandler.remoteModels.get(player.getUUID());
        }
        model = AppearanceAnatomy.apply(player.getUUID(), model);
        return model != null && model.showHorn ? model : null;
    }

    private static void clear(Minecraft client) {
        clearPreview(client.getSoundManager());
        clearWorld(client.getSoundManager());
        trackedWorld = null;
        trackedPlayer = null;
    }

    private static void clearWorld(SoundManager sounds) {
        for (Voice voice : LOOPS.values()) voice.finish(sounds);
        for (Voice voice : BURSTS.values()) voice.finish(sounds);
        LOOPS.clear();
        BURSTS.clear();
        STATE.clear();
    }

    private static final class Voice extends AbstractTickableSoundInstance {
        final UUID playerId;
        final int incarnation;
        final float baseVolume;
        final MagicSoundState.Envelope envelope = new MagicSoundState.Envelope();
        int age;
        int unattendedTicks;

        Voice(SoundEvent event, MagicSoundState.Observation observation) {
            super(event, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            playerId = observation.id();
            incarnation = observation.incarnation();
            baseVolume = gain(event);
            looping = event == AURA;
            delay = 0;
            pitch = 1;
            volume = 0;
            attenuation = Attenuation.NONE;
        }

        void update(AbstractClientPlayer player, double distance, boolean active) {
            age++;
            unattendedTicks = 0;
            x = player.getX();
            y = player.getY() + player.getEyeHeight() * .75;
            z = player.getZ();
            float level = looping ? envelope.advance(active) : 1;
            volume = baseVolume * level * MagicSoundState.distanceGain(distance);
            if (looping && !active && level == 0) stop();
        }

        @Override public boolean canStartSilent() { return looping; }
        @Override public void tick() {
            if (++unattendedTicks > 3) stop();
        }
        void finish(SoundManager sounds) {
            stop();
            sounds.stop(this);
        }
    }
}
