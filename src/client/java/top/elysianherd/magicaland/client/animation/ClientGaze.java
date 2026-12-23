package top.elysianherd.magicaland.client.animation;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.gaze.GazeMessage;
import top.elysianherd.magicaland.gaze.GazePolicy;
import top.elysianherd.magicaland.gaze.GazeTargeting;

public final class ClientGaze {
    private record Snapshot(ResourceLocation dimension, int entityId, UUID target, long receivedAt) {}
    private static final Map<UUID, Snapshot> snapshots = new HashMap<>();
    private static final Map<UUID, LivingEntity> targets = new HashMap<>();
    private static ClientLevel world;
    private static boolean serverSupported;
    private static long ticks;

    private ClientGaze() {}

    public static void register() {
        ClientEvents.onJoin(client -> reset());
        ClientEvents.onDisconnect(client -> reset());
        ClientEvents.onTick(ClientGaze::tick);
    }

    public static void receive(Minecraft client, GazeMessage message) {
        if (client.level == null || !message.dimension().equals(client.level.dimension().location())) return;
        updateWorld(client.level);
        if (snapshots.containsKey(message.owner()) || snapshots.size() < 256) {
            snapshots.put(message.owner(), new Snapshot(message.dimension(), message.entityId(), message.target(), ticks));
        }
    }

    public static void setServerSupported(boolean supported) {
        serverSupported = supported;
        targets.clear();
    }

    private static void reset() {
        world = null;
        ticks = 0;
        serverSupported = false;
        snapshots.clear();
        targets.clear();
    }

    private static void updateWorld(ClientLevel next) {
        if (next != world) {
            world = next;
            snapshots.clear();
            targets.clear();
        }
    }

    private static void tick(Minecraft client) {
        updateWorld(client.level);
        ticks++;
        snapshots.entrySet().removeIf(entry -> ticks - entry.getValue().receivedAt > 80);
        if (world == null || client.player == null || !Config.getInstance().automaticGaze
                || !Config.getInstance().replacePlayerModel) {
            targets.clear();
            return;
        }
        var active = new HashSet<UUID>();
        for (AbstractClientPlayer viewer : world.players()) {
            boolean self = viewer == client.player;
            if (!self && !ClientNetworkHandler.remoteModels.containsKey(viewer.getUUID())) continue;
            UUID owner = viewer.getUUID();
            active.add(owner);
            LivingEntity target = null;
            if (serverSupported) {
                Snapshot snapshot = snapshots.get(owner);
                if (snapshot != null && snapshot.dimension.equals(world.dimension().location()) && snapshot.target != null) {
                    var entity = world.getEntity(snapshot.entityId);
                    if (entity instanceof LivingEntity living && snapshot.target.equals(living.getUUID())) target = living;
                }
            } else {
                target = targets.get(owner);
                if (ticks % GazePolicy.SCAN_INTERVAL == 0) {
                    target = GazeTargeting.select(viewer, target == null ? null : target.getUUID());
                }
            }
            if (!viewer.isAlive() || viewer.isSpectator() || viewer.isSleeping()
                    || target == null || !GazeTargeting.eligible(viewer, target)) {
                targets.remove(owner);
            } else {
                targets.put(owner, target);
            }
        }
        targets.keySet().retainAll(active);
    }

    public static LivingEntity targetFor(AbstractClientPlayer viewer) {
        if (!Config.getInstance().automaticGaze || viewer == null || viewer.level() != world) return null;
        LivingEntity target = targets.get(viewer.getUUID());
        if (target == null || !target.isAlive() || target.isRemoved() || target.isInvisible()
                || target.isInvisibleTo(viewer) || target.level() != world
                || viewer.distanceToSqr(target) > GazePolicy.RANGE * GazePolicy.RANGE) return null;
        return target;
    }
}
