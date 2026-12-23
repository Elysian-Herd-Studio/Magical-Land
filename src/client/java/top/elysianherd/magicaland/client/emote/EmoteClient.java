package top.elysianherd.magicaland.client.emote;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.common.NeoForge;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.animation.PonyDirectionalGait;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.emote.EmoteDefinitions;
import top.elysianherd.magicaland.emote.ServerEmotes;
import top.elysianherd.magicaland.network.NetworkHandler;

public final class EmoteClient {
    private static EmotePlayback local = new EmotePlayback();
    private static final Map<UUID, EmotePlayback> remote = new HashMap<>();
    private static ClientLevel world;
    private static AbstractClientPlayer owner;
    private static long tick;
    private static boolean registered, pending, publishing;
    private static boolean restoreFirstPerson;

    private EmoteClient() {}

    public static void register() {
        if (registered) return;
        registered = true;
        ClientEvents.onJoin(client -> clear());
        ClientEvents.onDisconnect(client -> clear());
        ClientEvents.onTick(EmoteClient::tick);
        NeoForge.EVENT_BUS.addListener((MovementInputUpdateEvent event) -> {
            if (event.getEntity() != Minecraft.getInstance().player) return;
            var input = event.getInput();
            if (!captureMovement(input.jumping, input.up || input.down || input.left || input.right
                    || input.forwardImpulse != 0 || input.leftImpulse != 0)) return;
            input.up = input.down = input.left = input.right = false;
            input.forwardImpulse = input.leftImpulse = 0;
        });
    }

    public static void receive(Minecraft client, ServerEmotes.Snapshot message) {
        UUID uuid = message.owner();
        if (client.player == null || uuid.equals(client.player.getUUID())
                || !ClientNetworkHandler.remoteModels.containsKey(uuid)
                || message.elapsed() < 0 || message.elapsed() > 163
                || !EmoteDefinitions.isExpression(message.expression()) || !EmoteDefinitions.isAction(message.action())) return;
        remote.computeIfAbsent(uuid, ignored -> new EmotePlayback())
                .update(message.expression(), message.action(), tick, message.elapsed());
    }

    public static boolean canOpen() {
        var client = Minecraft.getInstance();
        return client.player != null && client.level != null && client.player.isAlive()
                && !client.player.isSpectator() && Config.getInstance().replacePlayerModel
                && ModelManager.getAppliedModel() != null && !ModelManager.isEditing();
    }

    public static String selectedExpression() { return local.expression(); }
    public static String selectedAction() { return local.action(); }

    public static boolean select(String id) {
        var client = Minecraft.getInstance();
        if (!canOpen()) return false;
        if ("stop".equals(id)) {
            local.update("auto", "", tick);
        } else if (EmoteDefinitions.isExpression(id)) {
            local.update(id, "", tick);
        } else if (id != null && EmoteDefinitions.ACTIONS.contains(id)
                && actionAllowed(client.player, false)) {
            local.update("auto", id, tick);
        } else return false;
        track(client.player, local);
        if (local.action().isEmpty()) restorePerspective(client);
        else if (client.options.getCameraType() == CameraType.FIRST_PERSON) {
            client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            restoreFirstPerson = true;
        }
        pending = true;
        flush();
        return true;
    }

    public static String action(AbstractClientPlayer player) {
        EmotePlayback playback = state(player);
        if (playback == null) return "";
        boolean allowed = player == Minecraft.getInstance().player ? actionAllowed(player, playback.motion() != null)
                : player.isAlive() && !player.isRemoved() && !player.isSpectator();
        return allowed ? playback.action() : "";
    }

    public static long generation(AbstractClientPlayer player) {
        EmotePlayback playback = state(player);
        return playback == null ? 0 : playback.generation();
    }

    public static double elapsedTicks(AbstractClientPlayer player, float partialTick) {
        EmotePlayback playback = state(player);
        return playback == null ? 0 : playback.elapsed(tick, partialTick);
    }

    public static String expression(AbstractClientPlayer player) {
        EmotePlayback playback = state(player);
        return playback == null || !player.isAlive() || player.isSpectator()
                || player.hurtTime > 0 || player.isSleeping() ? "auto" : playback.expression();
    }

    public static void remove(UUID uuid) { remote.remove(uuid); }

    private static EmotePlayback state(AbstractClientPlayer player) {
        var client = Minecraft.getInstance();
        if (player == null || client.level == null || player.level() != client.level
                || !Config.getInstance().replacePlayerModel) return null;
        return player == client.player ? local : remote.get(player.getUUID());
    }

    public static EmoteMotion motion(AbstractClientPlayer player) {
        var playback = state(player);
        return playback == null ? null : playback.motion();
    }

    public static double releaseTick(AbstractClientPlayer player) {
        var motion = motion(player);
        return motion == null ? 0 : motion.releaseTick();
    }

    public static float viewWeight(AbstractClientPlayer player, float partialTick) {
        var playback = state(player);
        return playback == null ? 1 : playback.viewWeight(tick, partialTick);
    }

    public static float bodyYaw(AbstractClientPlayer player, float partialTick, float fallback) {
        var playback = state(player);
        if (playback == null || playback.motion() == null || action(player).isEmpty()) return fallback;
        return playback.motion().bodyYaw(partialTick, fallback);
    }

    private static void track(AbstractClientPlayer player, EmotePlayback playback) {
        float facing = playback.takeFinalYaw();
        if (Float.isFinite(facing) && player.onGround() && player.isAlive() && player.hurtTime == 0)
            PonyDirectionalGait.resumeFromEmote(player, facing);
        if (playback.motion() != null) {
            float body = PonyDirectionalGait.bodyYaw(player, 1, player.yBodyRot);
            playback.motion().update(playback.action(), playback.elapsed(tick, 0), body, player.yHeadRot);
        }
    }

    // 只拦截本次移动输入。跳跃保留原版按键与移动量，立刻交回控制。
    public static boolean captureMovement(boolean jump, boolean moving) {
        if (local.motion() == null) return false;
        var client = Minecraft.getInstance();
        if (jump || !canOpen() || !actionAllowed(client.player, true)) {
            if (local.stop(tick + 1)) {
                pending = true;
                restorePerspective(client);
            }
            return false;
        }
        if (moving) local.requestRelease();
        return true;
    }

    private static boolean actionAllowed(AbstractClientPlayer player, boolean allowDirection) {
        if (player == null || !player.isAlive() || player.isRemoved() || player.isSpectator()
                || !player.onGround() || player.hurtTime > 0 || player.isPassenger() || player.isSleeping()
                || player.isShiftKeyDown() || player.isSprinting() || player.isUsingItem() || player.swinging
                || player.isInWater() || player.isInLava() || player.onClimbable()
                || player.getAbilities().flying || PonyFlightVisuals.flying(player)
                || player.isFallFlying() || player.isAutoSpinAttack()) return false;
        if (player.getDeltaMovement().horizontalDistanceSqr() > .0025) return false;
        var client = Minecraft.getInstance();
        if (player != client.player) return true;
        return (allowDirection || !client.options.keyUp.isDown() && !client.options.keyDown.isDown()
                && !client.options.keyLeft.isDown() && !client.options.keyRight.isDown())
                && !client.options.keyJump.isDown() && !client.options.keyShift.isDown()
                && !client.options.keyAttack.isDown() && !client.options.keyUse.isDown();
    }

    private static void tick(Minecraft client) {
        if (restoreFirstPerson && client.options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
            restoreFirstPerson = false;
        }
        if (client.isPaused()) return;
        tick++;
        if (world != client.level || owner != client.player) {
            restorePerspective(client);
            world = client.level;
            owner = client.player;
            if (local.stop()) pending = true;
            local.takeFinalYaw();
            remote.values().forEach(playback -> {
                if (!EmoteDefinitions.looping(playback.action())) playback.stop();
            });
        }
        if (local.releaseIfReady(tick)) pending = true;
        if (local.advance(tick, canOpen() && actionAllowed(client.player, local.motion() != null))) {
            pending = true;
            restorePerspective(client);
        }
        // 远端停止由动作发送方决定，避免较晚到达的旧飞行状态误取消新动作。
        remote.values().forEach(playback -> playback.advance(tick, true));
        if (client.player != null) track(client.player, local);
        if (world != null && !remote.isEmpty()) {
            for (var player : world.players()) {
                var playback = remote.get(player.getUUID());
                if (playback != null) track(player, playback);
            }
        }
        boolean canPublish = Config.getInstance().broadcastOwnModel && NetworkHandler.serverHasMod
                && client.player != null && ClientNetworkHandler.canSend(ServerEmotes.Request.TYPE);
        if (canPublish && !publishing) pending = true;
        publishing = canPublish;
        flush();
    }

    private static void flush() {
        if (!pending || !Config.getInstance().broadcastOwnModel || !NetworkHandler.serverHasMod
                || !ClientNetworkHandler.canSend(ServerEmotes.Request.TYPE)) return;
        try {
            PacketDistributor.sendToServer(new ServerEmotes.Request(local.expression(), local.action()));
            pending = false;
        } catch (RuntimeException ignored) { }
    }

    private static void clear() {
        restorePerspective(Minecraft.getInstance());
        local = new EmotePlayback();
        remote.clear();
        world = null;
        owner = null;
        tick = 0;
        pending = publishing = false;
    }

    private static void restorePerspective(Minecraft client) {
        if (restoreFirstPerson && client.options.getCameraType() == CameraType.THIRD_PERSON_BACK) {
            client.options.setCameraType(CameraType.FIRST_PERSON);
        }
        restoreFirstPerson = false;
    }
}
