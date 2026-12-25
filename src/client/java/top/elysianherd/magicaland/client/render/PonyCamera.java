package top.elysianherd.magicaland.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelManager;

public final class PonyCamera {
    private PonyCamera() {}

    public static double heightOffset(Entity focus) {
        if (!(focus instanceof LocalPlayer player)) return 0;
        var client = Minecraft.getInstance();
        if (focus != client.player || focus != client.getCameraEntity()
                || !client.options.getCameraType().isFirstPerson()) return 0;
        if (PonySeat.usesSeatedPose(player.getVehicle())) return 0;
        return Config.getInstance().replacePlayerModel && ModelManager.getAppliedModel() != null ? -0.3 : 0;
    }
}
