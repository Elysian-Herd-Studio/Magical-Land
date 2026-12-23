package top.elysianherd.magicaland.client.util;

import java.util.Optional;

import net.minecraft.resources.ResourceLocation;

public interface RenderLayerHelper {

    static Optional<ResourceLocation> getTexture(net.minecraft.client.renderer.RenderType layer) {
        if (layer instanceof net.minecraft.client.renderer.RenderType.CompositeRenderType multiphase) {
            return multiphase.state().textureState.cutoutTexture();
        }
        return Optional.empty();
    }
}
