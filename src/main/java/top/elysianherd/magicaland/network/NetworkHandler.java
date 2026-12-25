package top.elysianherd.magicaland.network;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.netty.buffer.ByteBuf;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.elysianherd.magicaland.animation.SprintBrake;
import top.elysianherd.magicaland.animation.AirAction;
import top.elysianherd.magicaland.animation.FoodReaction;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import top.elysianherd.magicaland.bodypaint.BodyPaintData;
import top.elysianherd.magicaland.cutiemark.CutieMarkData;
import top.elysianherd.magicaland.emote.ServerEmotes;
import top.elysianherd.magicaland.gaze.GazeMessage;
import top.elysianherd.magicaland.gaze.ServerGaze;
import top.elysianherd.magicaland.idle.ServerIdle;
import top.elysianherd.magicaland.idle.ServerWeather;
import top.elysianherd.magicaland.idle.WeatherSnapshot;
import top.elysianherd.magicaland.sound.HoofStepProtocol;

public class NetworkHandler {

    private static final Gson GSON = new Gson();
    public static final int MAX_MESSAGE_LENGTH = 32767;
    public static final int MAX_MODEL_DATA_LENGTH = 16384;
    public static final int MAX_ANIMATION_LENGTH = 64;

    private static final long MODEL_UPDATE_INTERVAL_NANOS = 100_000_000L;
    private static final long ANIMATION_UPDATE_INTERVAL_NANOS = 50_000_000L;
    private static final LatestModelUpdates modelUpdates = new LatestModelUpdates(MODEL_UPDATE_INTERVAL_NANOS);
    private static final Map<UUID, Long> lastTransformations = new ConcurrentHashMap<>();
    private static final Map<String, Set<String>> ALLOWED_ANIMATIONS = Map.of(
            "controller", Set.of("fly", "elytra_fly", "swim", "swim_hold", "sneak", "sneaking", "run",
                    "sneak_back", "sneak_left", "sneak_right",
                    "backward_walk", "walk", "walk_left", "walk_right", "slow_walk", "slow_walk_earsdown", "weary_walk",
                    "slowed_walk", "slowed_walk_earsdown", "idle", "attacked", "jump1", "sleep", "boat", "ride",
                    "ride_pig", "sit", "fall_transfer", "land", "larger_land"),
            "blink_controller", Set.of("blink_parallel"),
            "ear_controller", Set.of("ear_parallel"),
            "tail_controller", Set.of("tail_parallel"));
    private static final LatestAnimationUpdates animationUpdates = new LatestAnimationUpdates(
            ANIMATION_UPDATE_INTERVAL_NANOS, ALLOWED_ANIMATIONS.keySet());

    public static final Map<UUID, String> playerModels = new ConcurrentHashMap<>();
    public static final Map<UUID, Map<String, String>> playerAnimations = new ConcurrentHashMap<>();
    public static volatile boolean serverHasMod = false;

    public record Sync(String json) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("magicaland", "sync"));
        static final StreamCodec<ByteBuf, Sync> CODEC =
                ByteBufCodecs.stringUtf8(MAX_MESSAGE_LENGTH).map(Sync::new, Sync::json);

        @Override public Type<Sync> type() { return TYPE; }
    }

    // 客户端初始化时绑定，独立服务端只加载公共消息类型。
    private static volatile IPayloadHandler<CustomPacketPayload> clientReceiver;

    public static void setClientReceiver(IPayloadHandler<CustomPacketPayload> handler) {
        clientReceiver = handler;
    }

    private static void receiveClient(CustomPacketPayload payload, IPayloadContext context) {
        clientReceiver.handle(payload, context);
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1").optional();
        registrar.playBidirectional(Sync.TYPE, Sync.CODEC, new DirectionalPayloadHandler<>(
                NetworkHandler::receiveClient, (payload, context) -> {
                    if (context.player() instanceof ServerPlayer player) {
                        handleMessage(player.server, player, payload.json());
                    }
                }));
        registrar.playToClient(GazeMessage.TYPE, GazeMessage.CODEC, NetworkHandler::receiveClient);
        registrar.playToClient(FoodReaction.Event.TYPE, FoodReaction.Event.CODEC, NetworkHandler::receiveClient);
        registrar.playToClient(ServerIdle.Snapshot.TYPE, ServerIdle.Snapshot.CODEC, NetworkHandler::receiveClient);
        registrar.playToClient(WeatherSnapshot.TYPE, WeatherSnapshot.CODEC, NetworkHandler::receiveClient);
        registrar.playToClient(ServerEmotes.Snapshot.TYPE, ServerEmotes.Snapshot.CODEC, NetworkHandler::receiveClient);
        registrar.playToServer(ServerEmotes.Request.TYPE, ServerEmotes.Request.CODEC, (request, context) -> {
            if (context.player() instanceof ServerPlayer player) ServerEmotes.receive(player, request);
        });
    }

    public static void registerServer() {
        ServerGaze.register();

        NeoForge.EVENT_BUS.addListener((PlayerEvent.StartTracking event) -> {
            if (event.getEntity() instanceof ServerPlayer observer && event.getTarget() instanceof ServerPlayer owner) {
                ServerIdle.startTracking(observer, owner);
                ServerWeather.startTracking(observer, owner);
                FoodReaction.startTracking(observer, owner);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) FoodReaction.syncActive(player);
        });

        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> {
            MinecraftServer server = event.getServer();
            for (UUID uuid : modelUpdates.pendingPlayers()) applyPendingModel(server, uuid);
            for (UUID uuid : animationUpdates.pendingPlayers()) applyPendingAnimation(server, uuid);
            ServerEmotes.tick(server);
            ServerWeather.tick(server);
            ServerIdle.tick(server);
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> {
            modelUpdates.clear();
            lastTransformations.clear();
            animationUpdates.clear();
            playerModels.clear();
            playerAnimations.clear();
            ServerEmotes.clear();
            ServerIdle.clear();
            ServerWeather.clear();
        });

        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (!(event.getEntity() instanceof ServerPlayer player) || !player.connection.hasChannel(Sync.TYPE)) return;
            JsonObject handshake = new JsonObject();
            handshake.addProperty("type", "handshake");
            handshake.addProperty("food_effects", true);
            if (player.connection.hasChannel(GazeMessage.TYPE)) handshake.addProperty("gaze_version", 1);
            handshake.addProperty(HoofStepProtocol.CAPABILITY, HoofStepProtocol.VERSION);
            send(player, GSON.toJson(handshake));
            sendAppearanceSnapshot(player);
            ServerEmotes.sendSnapshot(player);
            FoodReaction.syncActive(player);
            ServerIdle.sendSnapshot(player);
            ServerWeather.sendSnapshot(player);
        });

        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (!(event.getEntity() instanceof ServerPlayer player)) return;
            MinecraftServer server = player.server;
            UUID uuid = player.getUUID();
            playerModels.remove(uuid);
            playerAnimations.remove(uuid);
            modelUpdates.remove(uuid);
            animationUpdates.remove(uuid);
            lastTransformations.remove(uuid);
            ServerEmotes.remove(uuid);
            ServerIdle.remove(uuid);
            ServerWeather.remove(uuid);

            JsonObject remove = new JsonObject();
            remove.addProperty("type", "player_remove");
            remove.addProperty("uuid", uuid.toString());
            String removeJson = GSON.toJson(remove);

            for (ServerPlayer other : server.getPlayerList().getPlayers()) {
                if (other != player) send(other, removeJson);
            }
        });
    }

    public static boolean isAllowedAnimation(String controller, String animation) {
        if (controller == null || animation == null || animation.length() > MAX_ANIMATION_LENGTH) {
            return false;
        }
        Set<String> allowedAnimations = ALLOWED_ANIMATIONS.get(controller);
        return allowedAnimations != null && (animation.isEmpty() || allowedAnimations.contains(animation)
                || "controller".equals(controller) && (SprintBrake.CLIPS.contains(animation) || AirAction.of(animation) != null));
    }

    // 旧端只读 animation。方向在收发时单独编码，队列和去重仍用完整动作名。
    public static JsonObject animationMessage(String controller, String animation) {
        JsonObject message = new JsonObject();
        message.addProperty("type", "animation_update");
        message.addProperty("controller", controller);
        if (SprintBrake.CLIPS.contains(animation)) {
            message.addProperty("animation", "idle");
            message.addProperty("brake", animation);
            return message;
        }
        var air = AirAction.of(animation);
        if (air != null && !air.legacy.equals(animation)) {
            message.addProperty("animation", air.legacy);
            message.addProperty("air", animation);
            return message;
        }
        String base = animation.startsWith("sneak_") ? "sneak"
                : animation.startsWith("walk_") ? "walk" : animation;
        message.addProperty("animation", base);
        if (!base.equals(animation)) message.addProperty(base + "_direction", animation);
        return message;
    }

    public static String readAnimation(JsonObject message) {
        String animation = message.has("animation") ? readString(message, "animation", MAX_ANIMATION_LENGTH) : "";
        if (message.has("air")) {
            var air = AirAction.of(readString(message, "air", MAX_ANIMATION_LENGTH));
            return air != null && air.legacy.equals(animation) ? air.clip : null;
        }
        if ("idle".equals(animation) && message.has("brake")) {
            String clip = readString(message, "brake", MAX_ANIMATION_LENGTH);
            return clip != null && SprintBrake.CLIPS.contains(clip) ? clip : null;
        }
        if (!"sneak".equals(animation) && !"walk".equals(animation)) return animation;
        String direction = readString(message, animation + "_direction", MAX_ANIMATION_LENGTH);
        return direction != null && direction.startsWith(animation + "_") ? direction : animation;
    }

    private static void handleMessage(MinecraftServer server, ServerPlayer player, String json) {
        try {
            if (server.getPlayerList().getPlayer(player.getUUID()) != player) return;
            JsonElement parsed = JsonParser.parseString(json);
            if (!parsed.isJsonObject()) {
                return;
            }

            JsonObject msg = parsed.getAsJsonObject();
            String type = readString(msg, "type", 32);
            if (type == null) {
                return;
            }

            UUID uuid = player.getUUID();
            if ("model_update".equals(type)) {
                String modelData = readString(msg, "data", MAX_MODEL_DATA_LENGTH);
                if (modelData == null || !isModelData(modelData)) return;
                // 新包先替换等待项，再判断时限，不能先发出过期的旧外观。
                modelUpdates.offer(uuid, modelData, TransformationMessage.requested(msg));
                applyPendingModel(server, uuid);
            } else if ("model_remove".equals(type)) {
                boolean removedModel = playerModels.remove(uuid) != null;
                boolean removedAnimations = playerAnimations.remove(uuid) != null;
                modelUpdates.remove(uuid);
                animationUpdates.remove(uuid);
                ServerEmotes.remove(uuid);
                ServerIdle.remove(uuid);
                ServerWeather.remove(uuid);
                if (!removedModel && !removedAnimations) {
                    return;
                }

                JsonObject remove = new JsonObject();
                remove.addProperty("type", "player_remove");
                remove.addProperty("uuid", uuid.toString());
                String removeJson = GSON.toJson(remove);
                for (ServerPlayer other : server.getPlayerList().getPlayers()) {
                    if (!other.getUUID().equals(uuid)) {
                        send(other, removeJson);
                    }
                }
            } else if ("animation_update".equals(type)) {
                String controller = readString(msg, "controller", 32);
                String animation = readAnimation(msg);
                if (!playerModels.containsKey(uuid) || !isAllowedAnimation(controller, animation)) {
                    return;
                }
                animationUpdates.offer(uuid, controller, animation);
                applyPendingAnimation(server, uuid);
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static void applyPendingModel(MinecraftServer server, UUID uuid) {
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        if (player == null) {
            modelUpdates.remove(uuid);
            return;
        }
        long now = System.nanoTime();
        LatestModelUpdates.Update update = modelUpdates.poll(uuid, now);
        if (update == null) return;
        String modelData = update.modelData();
        String previous = playerModels.put(uuid, modelData);
        if (modelData.equals(previous)) return;
        if (previous == null) FoodReaction.syncActive(player);

        JsonObject broadcast = new JsonObject();
        broadcast.addProperty("type", "model_update");
        broadcast.addProperty("uuid", uuid.toString());
        broadcast.addProperty("data", modelData);
        if (update.transformation()) {
            JsonObject request = new JsonObject();
            request.addProperty("transform", true);
            if (TransformationMessage.mayBroadcast(request, previous, modelData,
                    lastTransformations.get(uuid), now)) {
                lastTransformations.put(uuid, now);
                broadcast.addProperty("transform", true);
            }
        }
        String broadcastJson = GSON.toJson(broadcast);
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (!other.getUUID().equals(uuid)) send(other, broadcastJson);
        }
    }

    private static void applyPendingAnimation(MinecraftServer server, UUID uuid) {
        if (server.getPlayerList().getPlayer(uuid) == null || !playerModels.containsKey(uuid)) {
            animationUpdates.remove(uuid);
            return;
        }
        LatestAnimationUpdates.Update update = animationUpdates.poll(uuid, System.nanoTime());
        if (update == null) return;
        Map<String, String> animations = playerAnimations.computeIfAbsent(uuid,
                ignored -> new ConcurrentHashMap<>());
        String previous = animations.put(update.controller(), update.animation());
        if (update.animation().equals(previous)) return;
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (!other.getUUID().equals(uuid)) {
                sendAnimationState(other, uuid, update.controller(), update.animation());
            }
        }
    }

    private static String readString(JsonObject object, String name, int maxLength) {
        if (!object.has(name) || !object.get(name).isJsonPrimitive()
                || !object.getAsJsonPrimitive(name).isString()) {
            return null;
        }
        String value = object.get(name).getAsString();
        return value.length() <= maxLength ? value : null;
    }

    private static boolean isModelData(String modelData) {
        try {
            JsonElement parsed = JsonParser.parseString(modelData);
            return parsed.isJsonObject() && CutieMarkData.isValidModel(parsed.getAsJsonObject())
                    && BodyPaintData.isValidModel(parsed.getAsJsonObject());
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static void sendAppearanceSnapshot(ServerPlayer player) {
        for (Map.Entry<UUID, String> entry : playerModels.entrySet()) {
            if (entry.getKey().equals(player.getUUID())) continue;
            JsonObject existing = new JsonObject();
            existing.addProperty("type", "model_update");
            existing.addProperty("uuid", entry.getKey().toString());
            existing.addProperty("data", entry.getValue());
            send(player, GSON.toJson(existing));
            Map<String, String> animations = playerAnimations.get(entry.getKey());
            if (animations == null) continue;
            for (Map.Entry<String, String> animation : animations.entrySet()) {
                // 刹车只在松键时播一次，新连接从站立姿势开始。
                String clip = animation.getValue();
                sendAnimationState(player, entry.getKey(), animation.getKey(),
                        SprintBrake.CLIPS.contains(clip) || AirAction.of(clip) != null && AirAction.of(clip).grounded() ? "idle" : clip);
            }
        }
    }

    private static void sendAnimationState(ServerPlayer player, UUID uuid, String controller, String animation) {
        JsonObject message = animationMessage(controller, animation);
        message.addProperty("uuid", uuid.toString());
        send(player, GSON.toJson(message));
    }

    private static void send(ServerPlayer player, String json) {
        if (json.length() <= MAX_MESSAGE_LENGTH && player.connection.hasChannel(Sync.TYPE)) {
            PacketDistributor.sendToPlayer(player, new Sync(json));
        }
    }
}
