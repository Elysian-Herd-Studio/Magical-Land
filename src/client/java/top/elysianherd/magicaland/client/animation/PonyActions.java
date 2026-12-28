package top.elysianherd.magicaland.client.animation;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import top.elysianherd.magicaland.animation.AirAction;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.PonySeat;
import top.elysianherd.magicaland.emote.EmoteDefinitions;

/** 渲染、联机和蹄声共用的动作选择。 */
public final class PonyActions {
    private PonyActions() {}

    public static String main(AbstractClientPlayerEntity player) {
        String brake = ClientBrake.clip(player);
        return brake != null ? brake : movement(player);
    }

    private static String movement(AbstractClientPlayerEntity player) {
        if (player.isSleeping()) return "sleep";
        if (PonySeat.generic(player.getVehicle())) return "sit";
        if (ClientSwim.active(player)) return player.isSwimming() ? "swim" : "swim_hold";
        String air = ClientAirMotion.clip(player);
        if (air != null) return air;
        if (ClientAirMotion.attacked(player) && PonyFlightVisuals.wingPose(player) == null) return "attacked";

        if (player.hasVehicle()) {
            var vehicle = player.getVehicle();
            if (vehicle instanceof PigEntity) return "ride_pig";
            // 矿车沿用旧端的 boat 消息，渲染时按载具选择姿势。
            if (vehicle instanceof BoatEntity || vehicle instanceof AbstractMinecartEntity) return "boat";
            if (vehicle instanceof AbstractHorseEntity) return "ride";
        }
        var config = PonyFlightVisuals.config(player);
        boolean authoredFlight = player.getAbilities().flying && !ClientSwim.blocksFlight(player) && (config == null || config.showWings);
        if (authoredFlight || PonyFlightVisuals.flying(player))
            return PonyFlightVisuals.sprinting(player) ? "elytra_fly" : "fly";
        return PonyDirectionalGait.select(player);
    }

    public static String remote(AbstractClientPlayerEntity player, String controller) {
        var local = MinecraftClient.getInstance().player;
        if (local != null && local.getUuid().equals(player.getUuid())) return null;
        return ClientNetworkHandler.getRemoteAnimation(player.getUuid(), controller);
    }

    // 离座或起床后，迟到的同步包可能仍然指向上一个动作。
    public static String remoteMain(AbstractClientPlayerEntity player) {
        String action = remote(player, "controller");
        if (action == null || SeatMotion.isSeat(action) || PonyFlightVisuals.wingPose(player) != null) return null;
        if ("sleep".equals(action) && !player.isSleeping()) return null;
        if ("boat".equals(action) && !(player.getVehicle() instanceof BoatEntity)
                && !(player.getVehicle() instanceof AbstractMinecartEntity)) return null;
        if ("attacked".equals(action) && ClientReactions.handlesDamage(player)) return null;
        if (PonyFlightVisuals.isFlightAction(action) && ClientSwim.blocksFlight(player)) return null;
        return action;
    }

    public static String forHooves(AbstractClientPlayerEntity player) {
        String emote = EmoteClient.action(player);
        if (!emote.isEmpty()) return EmoteDefinitions.animation(emote);
        String brake = ClientBrake.clip(player);
        if (brake != null) return brake;
        // 预备落地时，蹄声以实际接触地面的动作计时。
        String air = ClientAirMotion.soundClip(player);
        if (air != null) return air;
        String remote = remoteMain(player);
        if (AirAction.of(remote) != null) return "";
        return PonyGroundGait.playbackClip(remote != null ? remote : movement(player), player);
    }

    public static boolean idleMotion(AbstractClientPlayerEntity player, String action, boolean permitted) {
        if (!PonyIdleEars.allowed(action, player.isAlive() && !player.isSpectator(), permitted)) return false;
        return player.hurtTime == 0
                && !ClientReactions.active(player) && !player.isSleeping() && !ClientSleep.waking(player)
                && !player.hasVehicle() && player.isOnGround() && !player.isSneaking() && !player.isSprinting()
                && player.forwardSpeed == 0 && player.sidewaysSpeed == 0 && EmoteClient.action(player).isEmpty()
                && !ClientSwim.active(player) && !player.getAbilities().flying && !PonyFlightVisuals.flying(player)
                && ClientAirMotion.clip(player) == null && ClientBrake.clip(player) == null;
    }
}
