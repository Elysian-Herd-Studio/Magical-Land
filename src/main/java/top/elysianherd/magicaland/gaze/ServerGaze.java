package top.elysianherd.magicaland.gaze;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import top.elysianherd.magicaland.network.NetworkHandler;

public final class ServerGaze {
    private static final Map<UUID, State> states = new HashMap<>();

    private static class State {
        ResourceLocation dimension;
        LivingEntity target;
        long lastScan = Long.MIN_VALUE;
        long lastSend = Long.MIN_VALUE;
    }

    private ServerGaze() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> tick(event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> states.clear());
        NeoForge.EVENT_BUS.addListener((PlayerEvent.StartTracking event) -> {
            if (event.getEntity() instanceof ServerPlayer observer && event.getTarget() instanceof ServerPlayer owner
                    && NetworkHandler.playerModels.containsKey(owner.getUUID())) {
                State state = states.get(owner.getUUID());
                send(observer, owner, validTarget(owner, state == null ? null : state.target));
            }
        });
    }

    private static LivingEntity validTarget(ServerPlayer owner, LivingEntity target) {
        return owner.isAlive() && !owner.isSpectator() && !owner.isSleeping()
                && target != null && GazeTargeting.eligible(owner, target) ? target : null;
    }

    private static void tick(MinecraftServer server) {
        var active = new HashSet<UUID>();
        for (ServerPlayer owner : server.getPlayerList().getPlayers()) {
            boolean sharedModel = NetworkHandler.playerModels.containsKey(owner.getUUID());
            if (!sharedModel && !owner.connection.hasChannel(GazeMessage.TYPE)) continue;
            active.add(owner.getUUID());
            State state = states.computeIfAbsent(owner.getUUID(), ignored -> new State());
            ResourceLocation dimension = owner.level().dimension().location();
            boolean changedWorld = !dimension.equals(state.dimension);
            UUID previous = state.target == null ? null : state.target.getUUID();
            int previousId = state.target == null ? -1 : state.target.getId();
            state.target = changedWorld ? null : validTarget(owner, state.target);
            long now = server.getTickCount();
            if (changedWorld || now - state.lastScan >= GazePolicy.SCAN_INTERVAL) {
                state.target = GazeTargeting.select(owner, state.target == null ? null : state.target.getUUID());
                state.lastScan = now;
            }
            state.dimension = dimension;
            UUID next = state.target == null ? null : state.target.getUUID();
            int nextId = state.target == null ? -1 : state.target.getId();
            if (changedWorld || !Objects.equals(previous, next) || previousId != nextId || now - state.lastSend >= 40) {
                send(owner, owner, state.target);
                if (sharedModel) {
                    var observers = owner.serverLevel().getChunkSource().chunkMap.getPlayersWatching(owner);
                    for (ServerPlayer observer : observers) send(observer, owner, state.target);
                }
                state.lastSend = now;
            }
        }
        states.keySet().retainAll(active);
    }

    private static void send(ServerPlayer observer, ServerPlayer owner, LivingEntity target) {
        if (!observer.connection.hasChannel(GazeMessage.TYPE)) return;
        PacketDistributor.sendToPlayer(observer, new GazeMessage(owner.getUUID(), owner.level().dimension().location(),
                target == null ? -1 : target.getId(), target == null ? null : target.getUUID()));
    }
}
