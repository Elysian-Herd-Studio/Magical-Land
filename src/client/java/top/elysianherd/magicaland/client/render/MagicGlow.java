/*
 * 此处代码实现参考了 MineLittlePony (https://github.com/MineLittlePony/MineLittlePony) 的实现方式
 * The code implementation here references the implementation approach of MineLittlePony (https://github.com/MineLittlePony/MineLittlePony).
 *
 * ---
 *
 * The MIT License (MIT)
 *
 * Copyright (c) 2019 Mine Little Pony
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package top.elysianherd.magicaland.client.render;

import java.io.IOException;
import java.io.UncheckedIOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.common.NeoForge;
import top.elysianherd.magicaland.client.ClientEvents;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderStateShard;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.systems.RenderSystem;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

public abstract class MagicGlow extends RenderStateShard {

    private static boolean worldPass;
    private static boolean initialized;
    private static ShaderInstance shader;
    private static final ShaderStateShard MAGIC_PROGRAM = new ShaderStateShard(() -> shader);
    private static ShaderInstance auraShader;
    private static final ShaderStateShard AURA_PROGRAM = new ShaderStateShard(() -> auraShader);
    private static final TransparencyStateShard AURA_TRANSPARENCY = new TransparencyStateShard("magicaland_aura", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendEquation(org.lwjgl.opengl.GL14.GL_FUNC_ADD);
        RenderSystem.blendFuncSeparate(org.lwjgl.opengl.GL11.GL_SRC_ALPHA, org.lwjgl.opengl.GL11.GL_ONE,
                org.lwjgl.opengl.GL11.GL_ONE, org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });

    public static void init() {
        if (initialized) return;
        initialized = true;
        ClientEvents.modBus().addListener(MagicGlow::registerShaders);
        NeoForge.EVENT_BUS.addListener(MagicGlow::onRenderLevel);
        HornAuraPass.init();
        MagicFlame.init();
    }

    private static void registerShaders(RegisterShadersEvent event) {
        try {
            var provider = event.getResourceProvider();
            event.registerShader(new ShaderInstance(provider, ResourceLocation.fromNamespaceAndPath("magicaland", "magic_glow"),
                    DefaultVertexFormat.NEW_ENTITY), loaded -> shader = loaded);
            event.registerShader(new ShaderInstance(provider, ResourceLocation.fromNamespaceAndPath("magicaland", "horn_aura"),
                    DefaultVertexFormat.NEW_ENTITY), loaded -> auraShader = loaded);
            BodyFlightAura.registerShaders(event);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load Magical Land shaders", e);
        }
    }

    private static void onRenderLevel(RenderLevelStageEvent event) {
        Stage stage = event.getStage();
        if (stage == Stage.AFTER_SKY) {
            worldPass = true;
            PonyMouthItem.beginWorld();
            HornAuraPass.beginWorld();
            BodyFlightAura.beginWorld();
            ItemLevitation.beginWorld(event);
        } else if (stage == Stage.AFTER_PARTICLES && Minecraft.useShaderTransparency()) {
            HornAuraPass.drawWorld(true);
            BodyFlightAura.drawWorld(true);
        } else if (stage == Stage.AFTER_LEVEL) {
            try {
                if (!Minecraft.useShaderTransparency()) {
                    HornAuraPass.drawWorld(false);
                    BodyFlightAura.drawWorld(false);
                }
            } finally {
                HornAuraPass.clear();
                BodyFlightAura.clear();
                worldPass = false;
            }
        }
    }

    private MagicGlow() {
        super("magicaland", () -> {}, () -> {});
    }

    private record LayerKey(ResourceLocation texture, int color, boolean world) {}
    private record AuraKey(ResourceLocation texture, boolean fabulous) {}
    private static final ResourceLocation AURA_DEFAULT = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/atlas/blocks.png");
    private static final Cache<AuraKey, RenderType> AURA_LAYERS = CacheBuilder.newBuilder()
            .maximumSize(128).build();

    private static final Cache<LayerKey, RenderType> TINTED_LAYERS = CacheBuilder.newBuilder()
            .maximumSize(256).build();
    private static final Cache<LayerKey, RenderType> LEGACY_TINTED_LAYERS = CacheBuilder.newBuilder()
            .maximumSize(256).build();

    private static RenderType createTintedLayer(LayerKey key) {
        return RenderType.create(
                key.world() ? "mod_magic_world" : "mod_magic_preview",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                256,
                false,
                true,
                RenderType.CompositeState.builder()
                        .setTextureState(new Colored(key.texture(), key.color()))
                        .setShaderState(MAGIC_PROGRAM)
                        // 保留全亮光晕；透明像素丢弃，实际深度参与后续合成。
                        .setWriteMaskState(COLOR_DEPTH_WRITE)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setOutputState(key.world() ? ITEM_ENTITY_TARGET : MAIN_TARGET)
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setLightmapState(NO_LIGHTMAP)
                        .setCullState(NO_CULL)
                        .createCompositeState(false));
    }

    private static RenderType createAura(boolean fabulous, ResourceLocation texture) {
        return RenderType.create(fabulous ? "mod_horn_aura_fabulous" : "mod_horn_aura_standard",
                DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 32768, false, true,
                RenderType.CompositeState.builder().setShaderState(AURA_PROGRAM).setTextureState(new TextureStateShard(texture, false, false))
                        .setWriteMaskState(fabulous ? COLOR_DEPTH_WRITE : COLOR_WRITE).setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setOutputState(fabulous ? ITEM_ENTITY_TARGET : MAIN_TARGET).setTransparencyState(AURA_TRANSPARENCY)
                        .setLightmapState(NO_LIGHTMAP).setCullState(NO_CULL).createCompositeState(false));
    }

    public static RenderType aura(boolean fabulous) {
        return aura(fabulous, AURA_DEFAULT);
    }

    static RenderType aura(boolean fabulous, ResourceLocation texture) {
        AuraKey key = new AuraKey(texture == null ? AURA_DEFAULT : texture, fabulous);
        RenderType layer = AURA_LAYERS.getIfPresent(key);
        if (layer == null) {
            layer = createAura(fabulous, key.texture());
            AURA_LAYERS.put(key, layer);
        }
        return layer;
    }

    public static RenderType getColoured(ResourceLocation texture, int color) {
        LayerKey key = new LayerKey(texture, color & 0xFFFFFF, worldPass);
        RenderType layer = TINTED_LAYERS.getIfPresent(key);
        if (layer == null) {
            layer = createTintedLayer(key);
            TINTED_LAYERS.put(key, layer);
        }
        return layer;
    }

    public static RenderType getLegacyColoured(ResourceLocation texture, int color) {
        LayerKey key = new LayerKey(texture, color & 0xFFFFFF, false);
        RenderType layer = LEGACY_TINTED_LAYERS.getIfPresent(key);
        if (layer == null) {
            layer = RenderType.create(
                    "mod_magic_legacy",
                    DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS,
                    256,
                    true,
                    true,
                    RenderType.CompositeState.builder()
                            .setTextureState(new Colored(key.texture(), key.color()))
                            .setShaderState(RENDERTYPE_EYES_SHADER)
                            .setWriteMaskState(COLOR_WRITE)
                            .setDepthTestState(LEQUAL_DEPTH_TEST)
                            .setTransparencyState(LIGHTNING_TRANSPARENCY)
                            .setLightmapState(NO_LIGHTMAP)
                            .setCullState(NO_CULL)
                            .createCompositeState(true));
            LEGACY_TINTED_LAYERS.put(key, layer);
        }
        return layer;
    }

    private static class Colored extends TextureStateShard {
        private final float red;
        private final float green;
        private final float blue;
        private final float alpha;

        public Colored(ResourceLocation texture, int color) {
            super(texture, false, false);
            this.red = ((color >> 16) & 0xFF) / 255.0F;
            this.green = ((color >> 8) & 0xFF) / 255.0F;
            this.blue = (color & 0xFF) / 255.0F;
            this.alpha = 0.8F;
        }

        @Override
        public void setupRenderState() {
            RenderSystem.setShaderColor(red, green, blue, alpha);
            super.setupRenderState();
        }

        @Override
        public void clearRenderState() {
            super.clearRenderState();
            RenderSystem.setShaderColor(1, 1, 1, 1);
        }

    }
}
