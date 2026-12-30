package top.elysianherd.magicaland.client.animation;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import top.elysianherd.magicaland.animation.AirAction;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.PonySeat;
import top.elysianherd.magicaland.emote.EmoteDefinitions;

/** 渲染、联机和蹄声共用的动作选择。 */
public final class PonyActions {
    private PonyActions() {}

    public static String main(AbstractClientPlayer player) {
        String brake = ClientBrake.clip(player);
        return brake != null ? brake : movement(player);
    }

    private static String movement(AbstractClientPlayer player) {
        if (player.isSleeping()) return "sleep";
        if (PonySeat.generic(player.getVehicle())) return "sit";
        if (ClientSwim.active(player)) return player.isSwimming() ? "swim" : "swim_hold";
        String air = ClientAirMotion.clip(player);
        if (air != null) return air;
        if (ClientAirMotion.attacked(player) && PonyFlightVisuals.wingPose(player) == null) return "attacked";

        if (player.isPassenger()) {
            var vehicle = player.getVehicle();
            if (vehicle instanceof Pig) return "ride_pig";
            // 矿车沿用旧端的 boat 消息，渲染时按载具选择姿势。
            if (vehicle instanceof Boat || vehicle instanceof AbstractMinecart) return "boat";
            if (vehicle instanceof AbstractHorse) return "ride";
            return "idle";
        }
        if (PonyFlightVisuals.flying(player)) return PonyFlightVisuals.sprinting(player) ? "elytra_fly" : "fly";
        return PonyDirectionalGait.select(player);
    }

    public static String remote(AbstractClientPlayer player, String controller) {
        var local = Minecraft.getInstance().player;
        if (local != null && local.getUUID().equals(player.getUUID())) return null;
        return ClientNetworkHandler.getRemoteAnimation(player.getUUID(), controller);
    }

    // 离座或起床后，迟到的同步包可能仍然指向上一个动作。
    public static String remoteMain(AbstractClientPlayer player) {
        String action = remote(player, "controller");
        if (action == null || SeatMotion.isSeat(action) || PonyFlightVisuals.wingPose(player) != null) return null;
        if ("sleep".equals(action) && !player.isSleeping()) return null;
        if ("boat".equals(action) && !(player.getVehicle() instanceof Boat)
                && !(player.getVehicle() instanceof AbstractMinecart)) return null;
        if ("attacked".equals(action) && ClientReactions.handlesDamage(player)) return null;
        if (player.isInWater() && PonyFlightVisuals.isFlightAction(action)) return null;
        return action;
    }

    public static String forHooves(AbstractClientPlayer player) {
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

    public static boolean idleMotion(AbstractClientPlayer player, String action, boolean permitted) {
        if (!PonyIdleEars.allowed(action, player.isAlive() && !player.isSpectator(), permitted)) return false;
        return player.hurtTime == 0
                && !ClientReactions.active(player) && !ClientStorm.active(player) && !player.isSleeping() && !ClientSleep.waking(player)
                && !player.isPassenger() && player.onGround() && !player.isShiftKeyDown() && !player.isSprinting()
                && player.zza == 0 && player.xxa == 0 && EmoteClient.action(player).isEmpty()
                && !ClientAetherFlight.active(player) && !ClientSwim.active(player)
                && !player.getAbilities().flying && !PonyFlightVisuals.flying(player)
                && ClientAirMotion.clip(player) == null && ClientBrake.clip(player) == null;
    }
}
