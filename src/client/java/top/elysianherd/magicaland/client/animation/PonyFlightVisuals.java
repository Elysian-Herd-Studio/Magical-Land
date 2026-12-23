package top.elysianherd.magicaland.client.animation;

import top.elysianherd.magicaland.client.ClientEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import top.elysianherd.magicaland.api.client.AppearanceOverrides;
import top.elysianherd.magicaland.api.client.FlightPose;
import top.elysianherd.magicaland.client.api.AppearanceAnatomy;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PonyFlightVisuals {
    public record Frame(float amount, float magic, float bodyPitch, float bodyRoll,
                        float legPitch, float legRoll, float bob, float curlDelta, float frontLift) {
        public static final Frame NONE = new Frame(0, 0, 0, 0, 0, 0, 0, 0, 0);
        public Frame(float amount, float magic, float bodyPitch, float bodyRoll, float legPitch, float legRoll, float bob) {
            this(amount, magic, bodyPitch, bodyRoll, legPitch, legRoll, bob, 0);
        }
        public Frame(float amount, float magic, float bodyPitch, float bodyRoll, float legPitch, float legRoll, float bob, float curlDelta) {
            this(amount, magic, bodyPitch, bodyRoll, legPitch, legRoll, bob, curlDelta, 0);
        }
    }
    private record Entry(AbstractClientPlayer player, PonyFlightMotion motion, PonyFlightGlow glow) {}
    private static final Map<UUID, Entry> states = new HashMap<>();
    private static ClientLevel world;
    private static boolean registered;

    private PonyFlightVisuals() {}

    public static void register() {
        if (registered) return;
        registered = true;
        ClientEvents.onJoin(client -> clear());
        ClientEvents.onDisconnect(client -> clear());
        ClientEvents.onTick(PonyFlightVisuals::tick);
    }

    public static ModelConfig config(AbstractClientPlayer player) {
        ModelConfig source = player == Minecraft.getInstance().player ? ModelManager.getAppliedModel()
                : ClientNetworkHandler.remoteModels.get(player.getUUID());
        return AppearanceAnatomy.apply(player.getUUID(), source);
    }

    public static boolean eligible(AbstractClientPlayer player) {
        return player != null && player.isAlive() && !player.isRemoved() && !player.isSpectator()
                && !player.isFallFlying() && !player.isAutoSpinAttack() && !player.isInWater() && !ClientSwim.active(player)
                && !player.isSleeping() && !player.isPassenger();
    }

    public static boolean isFlightAction(String action) {
        return "fly".equals(action) || "elytra_fly".equals(action);
    }

    public static boolean flying(AbstractClientPlayer player) {
        if (!eligible(player)) return false;
        if (wingPose(player) != null) return true;
        if (!player.onGround() && AppearanceOverrides.flightActive(player.getUUID())) return true;
        if (player == Minecraft.getInstance().player) return player.getAbilities().flying && !player.onGround();
        if (ClientNetworkHandler.hasRemoteAnimation(player.getUUID(), "controller"))
            return isFlightAction(ClientNetworkHandler.getRemoteAnimation(player.getUUID(), "controller"));
        return player.getAbilities().flying && !player.onGround();
    }

    public static FlightPose wingPose(AbstractClientPlayer player) {
        if (!eligible(player)) return null;
        var config = config(player);
        return config != null && config.showWings ? AppearanceOverrides.flightPose(player.getUUID()) : null;
    }

    public static boolean sprinting(AbstractClientPlayer player) {
        if (player == null) return false;
        var pose = wingPose(player);
        if (pose != null) return pose.mode() == FlightPose.Mode.GLIDE || pose.mode() == FlightPose.Mode.BOOST;
        if (player != Minecraft.getInstance().player
                && ClientNetworkHandler.hasRemoteAnimation(player.getUUID(), "controller"))
            return "elytra_fly".equals(ClientNetworkHandler.getRemoteAnimation(player.getUUID(), "controller"));
        return player.isSprinting();
    }

    public static Frame sample(AbstractClientPlayer player, ModelConfig config, float delta) {
        Minecraft client = Minecraft.getInstance();
        updateWorld(client.level);
        if (world == null || player == null || player.level() != world || config == null
                || config.showWings || !eligible(player) || !Config.getInstance().replacePlayerModel) return Frame.NONE;
        if (config.showHorn) {
            var flight = ClientAetherFlight.frame(player, delta);
            return flight == null ? Frame.NONE : new Frame(flight.horn(), flight.aura(), 0, 0, 0, 0, 0);
        }
        if (ClientAetherFlight.hoisted(player)) return Frame.NONE;
        Entry entry = observe(player, config);
        double phase = (player.getUUID().getLeastSignificantBits() & 65535) / 65536d * Math.PI * 2;
        var pose = entry.motion.sample(player.tickCount + Math.max(0, Math.min(1, Float.isFinite(delta) ? delta : 0)), phase);
        return new Frame(pose.amount(), pose.magic(), pose.bodyPitch(), pose.bodyRoll(), pose.legPitch(), pose.legRoll(), pose.bob(),
                pose.curlDelta(), pose.frontLift());
    }

    private static Entry observe(AbstractClientPlayer player, ModelConfig config) {
        Entry entry = states.get(player.getUUID());
        if (entry == null || entry.player != player) {
            entry = new Entry(player, new PonyFlightMotion(), new PonyFlightGlow());
            states.put(player.getUUID(), entry);
        }
        if (!config.showHorn && !ClientAetherFlight.hoisted(player)) entry.motion.observe(player.tickCount, player.getX(), player.getY(), player.getZ(),
                player.yBodyRot, flying(player), false, sprinting(player));
        entry.glow.observe(player.tickCount, player.getX(), player.getY(), player.getZ(), flying(player));
        return entry;
    }

    public static float auraBrightness(AbstractClientPlayer player, float partialTick) {
        Minecraft client = Minecraft.getInstance();
        updateWorld(client.level);
        if (world == null || player == null || player.level() != world || !eligible(player)
                || !Config.getInstance().replacePlayerModel) return PonyFlightGlow.HOVER;
        ModelConfig config = config(player);
        if (config == null || config.showWings || !config.showHorn) return PonyFlightGlow.HOVER;
        double partial = Float.isFinite(partialTick) ? Math.max(0, Math.min(1, partialTick)) : 0;
        return observe(player, config).glow.sample(player.tickCount + partial);
    }

    private static void tick(Minecraft client) {
        updateWorld(client.level);
        if (world == null || !Config.getInstance().replacePlayerModel) { states.clear(); return; }
        states.entrySet().removeIf(entry -> entry.getValue().player.isRemoved()
                || world.getPlayerByUUID(entry.getKey()) != entry.getValue().player);
        for (AbstractClientPlayer player : world.players()) {
            ModelConfig config = config(player);
            if (config == null || config.showWings || ClientAetherFlight.hoisted(player) || !eligible(player)) { states.remove(player.getUUID()); continue; }
            observe(player, config);
        }
    }

    private static void updateWorld(ClientLevel next) {
        if (world != next) { states.clear(); world = next; }
    }

    public static void clear() { states.clear(); world = null; }
}
