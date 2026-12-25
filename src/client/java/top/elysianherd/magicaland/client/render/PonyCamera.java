package top.elysianherd.magicaland.client.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelManager;

public final class PonyCamera {
    private PonyCamera() {}

    public static double heightOffset(Entity focus) {
        if (!(focus instanceof ClientPlayerEntity player)) return 0;
        var client = MinecraftClient.getInstance();
        if (focus != client.player || focus != client.getCameraEntity()
                || !client.options.getPerspective().isFirstPerson()) return 0;
        if (PonySeat.usesSeatedPose(player.getVehicle())) return 0;
        return Config.getInstance().replacePlayerModel && ModelManager.getAppliedModel() != null ? -0.3 : 0;
    }
}
