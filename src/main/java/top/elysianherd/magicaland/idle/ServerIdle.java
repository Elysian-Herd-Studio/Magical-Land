package top.elysianherd.magicaland.idle;

import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import top.elysianherd.magicaland.emote.ServerEmotes;
import top.elysianherd.magicaland.network.NetworkHandler;

public final class ServerIdle {
    public record Snapshot(UUID owner, ResourceLocation dimension, String clip, int elapsed) implements CustomPacketPayload {
        public static final Type<Snapshot> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("magicaland", "idle_v1"));
        public static final StreamCodec<ByteBuf, Snapshot> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Snapshot::owner, ResourceLocation.STREAM_CODEC, Snapshot::dimension,
                ByteBufCodecs.stringUtf8(32), Snapshot::clip, ByteBufCodecs.VAR_INT, Snapshot::elapsed, Snapshot::new);

        @Override public Type<Snapshot> type() { return TYPE; }
    }

    private static final Map<UUID, State> states = new HashMap<>();

    private static final class State {
        final IdleSchedule schedule = new IdleSchedule();
        ServerPlayer player;
        ResourceLocation dimension;
        Vec3 position;
        IdleSchedule.Action action;

        boolean updatePosition(ServerPlayer owner) {
            var world = owner.level().dimension().location();
            boolean still = owner == player && world.equals(dimension)
                    && owner.position().distanceToSqr(position) <= 1.0E-6;
            player = owner;
            dimension = world;
            position = owner.position();
            return still;
        }

        Snapshot snapshot() {
            return new Snapshot(player.getUUID(), dimension, action == null ? "" : action.clip(),
                    action == null ? 0 : schedule.elapsed());
        }
    }

    private ServerIdle() {}

    public static void tick(MinecraftServer server) {
        for (ServerPlayer owner : server.getPlayerList().getPlayers()) {
            UUID uuid = owner.getUUID();
            if (!NetworkHandler.playerModels.containsKey(uuid) || !owner.connection.hasChannel(Snapshot.TYPE)) {
                states.remove(uuid);
                continue;
            }
            State state = states.computeIfAbsent(uuid, ignored -> new State());
            var animations = NetworkHandler.playerAnimations.get(uuid);
            String main = animations == null ? null : animations.get("controller");
            boolean standing = state.updatePosition(owner) && IdleConditions.standing(owner) && !ServerWeather.busy(uuid)
                    && (main == null || "idle".equals(main)) && !ServerEmotes.busy(uuid, server.getTickCount());
            int rest = owner.getStats().getValue(Stats.CUSTOM, Stats.TIME_SINCE_REST);
            var action = state.schedule.tick(standing, IdleConditions.night(owner.level()), rest);
            if (action == state.action) continue;
            state.action = action;
            var snapshot = state.snapshot();
            send(owner, snapshot);
            for (var observer : owner.serverLevel().getChunkSource().chunkMap.getPlayersWatching(owner)) {
                send(observer, snapshot);
            }
        }
    }

    public static void startTracking(ServerPlayer observer, ServerPlayer owner) {
        State state = states.get(owner.getUUID());
        if (state != null && state.action != null && owner == state.player
                && state.dimension.equals(owner.level().dimension().location())) {
            send(observer, state.snapshot());
        }
    }

    // 首批实体可能先于外观快照到达，登录时补发正在播放的动作。
    public static void sendSnapshot(ServerPlayer observer) {
        if (!observer.connection.hasChannel(Snapshot.TYPE)) return;
        for (State state : states.values()) {
            if (state.action != null && state.player.level() == observer.level()
                    && observer.serverLevel().getChunkSource().chunkMap.getPlayersWatching(state.player).contains(observer)) {
                startTracking(observer, state.player);
            }
        }
    }

    private static void send(ServerPlayer observer, Snapshot snapshot) {
        if (observer.connection.hasChannel(Snapshot.TYPE)) PacketDistributor.sendToPlayer(observer, snapshot);
    }

    public static void remove(UUID uuid) { states.remove(uuid); }
    public static void clear() { states.clear(); }
}
