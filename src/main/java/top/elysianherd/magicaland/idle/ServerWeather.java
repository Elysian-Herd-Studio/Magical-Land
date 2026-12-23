package top.elysianherd.magicaland.idle;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import top.elysianherd.magicaland.emote.ServerEmotes;
import top.elysianherd.magicaland.network.NetworkHandler;

public final class ServerWeather {
    private static final Map<UUID, State> states = new HashMap<>();

    private static final class State {
        final ServerPlayer player;
        final WeatherSchedule schedule = new WeatherSchedule(new Random());
        final net.minecraft.world.level.Level level;
        WeatherSchedule.Action sent;
        Vec3 position;
        boolean standing;

        State(ServerPlayer player) {
            this.player = player;
            level = player.level();
            position = player.position();
        }

        void update(int tick) {
            var id = player.getUUID();
            var main = NetworkHandler.playerAnimations.getOrDefault(id, Map.of()).get("controller");
            boolean idle = main == null || "idle".equals(main);
            boolean free = (idle || WeatherSchedule.walking(main))
                    && IdleConditions.standing(player) && !ServerEmotes.busy(id, tick);
            standing = free && idle && position.distanceToSqr(player.position()) <= 1.e-6;
            position = player.position();
            schedule.tick(IdleConditions.inRain(player), free, standing);
        }

        WeatherSnapshot snapshot() {
            return WeatherSnapshot.from(player.getUUID(), level.dimension().location(), schedule);
        }
    }

    private ServerWeather() {}

    public static void tick(MinecraftServer server) {
        for (var player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID();
            if (!NetworkHandler.playerModels.containsKey(id) || !player.connection.hasChannel(WeatherSnapshot.TYPE)
                    || !player.isAlive() || player.isSpectator()) {
                remove(id);
                continue;
            }
            State state = states.get(id);
            if (state == null || state.player != player || state.level != player.level()) {
                state = new State(player);
                states.put(id, state);
            }
            state.update(server.getTickCount());
        }
        // 先推进所有人的时钟，再判定溅水，消除玩家遍历顺序带来的一刻偏差。
        for (State state : states.values()) if (state.schedule.releasing()) splash(state.player);
        for (State state : states.values()) {
            if (state.sent == state.schedule.action()) continue;
            state.sent = state.schedule.action();
            var message = state.snapshot();
            send(state.player, message);
            for (var observer : state.player.serverLevel().getChunkSource().chunkMap.getPlayersWatching(state.player))
                send(observer, message);
        }
    }

    private static void splash(ServerPlayer owner) {
        var level = owner.serverLevel();
        var box = owner.getBoundingBox().inflate(WeatherSchedule.RANGE, 1, WeatherSchedule.RANGE);
        for (var other : level.getEntitiesOfClass(ServerPlayer.class, box)) {
            if (other == owner || Math.abs(owner.getY() - other.getY()) > 1 || owner.isInvisibleTo(other)) continue;
            State state = states.get(other.getUUID());
            if (state == null || !state.standing || !state.schedule.canReact()) continue;
            double dx = owner.getX() - other.getX(), dz = owner.getZ() - other.getZ();
            double distance = owner.distanceTo(other);
            if (distance >= WeatherSchedule.RANGE || dx * dx + dz * dz < .01) continue;
            int angle = WeatherSchedule.bearing(dx, dz, other.yBodyRot);
            var from = owner.position().add(0, 1.55, 0);
            var to = other.position().add(0, Math.abs(angle) > 112 ? 1.04 : 1.44, 0);
            if (level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, owner)).getType() != HitResult.Type.MISS) continue;
            state.schedule.splash(owner.getId(), distance, WeatherSchedule.lateral(dx, dz, owner.yBodyRot), angle);
        }
    }

    static boolean busy(UUID id) {
        State state = states.get(id);
        return state != null && state.schedule.action() != null;
    }

    public static void startTracking(ServerPlayer observer, ServerPlayer owner) {
        var state = states.get(owner.getUUID());
        if (state != null && state.player == owner && state.level == observer.level() && state.schedule.action() != null)
            send(observer, state.snapshot());
    }

    public static void sendSnapshot(ServerPlayer observer) {
        if (!observer.connection.hasChannel(WeatherSnapshot.TYPE)) return;
        for (var state : states.values())
            if (state.level == observer.level() && state.schedule.action() != null
                    && observer.serverLevel().getChunkSource().chunkMap.getPlayersWatching(state.player).contains(observer))
                startTracking(observer, state.player);
    }

    private static void send(ServerPlayer observer, WeatherSnapshot snapshot) {
        if (observer.connection.hasChannel(WeatherSnapshot.TYPE)) PacketDistributor.sendToPlayer(observer, snapshot);
    }

    public static void remove(UUID id) { states.remove(id); }
    public static void clear() { states.clear(); }
}
