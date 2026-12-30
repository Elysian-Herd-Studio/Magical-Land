package top.elysianherd.magicaland.client;

import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.lwjgl.glfw.GLFW;
import top.elysianherd.magicaland.client.api.AppearanceOverrideState;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.gui.ConfigScreen;
import top.elysianherd.magicaland.client.emote.EmoteClient;
import top.elysianherd.magicaland.client.emote.EmoteWheelScreen;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.model.ManeAssets;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.render.*;
import top.elysianherd.magicaland.client.animation.PonyExpressions;
import top.elysianherd.magicaland.client.animation.ClientIdle;
import top.elysianherd.magicaland.client.animation.ClientWeather;
import top.elysianherd.magicaland.client.animation.ClientBrake;
import top.elysianherd.magicaland.client.animation.ClientAirMotion;
import top.elysianherd.magicaland.client.animation.ClientReactions;
import top.elysianherd.magicaland.client.animation.ClientSleep;
import top.elysianherd.magicaland.client.animation.ClientStorm;
import top.elysianherd.magicaland.client.animation.ClientBoat;
import top.elysianherd.magicaland.client.animation.ClientMinecart;
import top.elysianherd.magicaland.client.animation.ClientSeat;
import top.elysianherd.magicaland.client.animation.ClientAetherFlight;
import top.elysianherd.magicaland.client.animation.ClientSwim;
import top.elysianherd.magicaland.client.animation.ClientWingFlight;
import top.elysianherd.magicaland.client.animation.PonyDirectionalGait;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.sound.MagicHeldItemSounds;
import top.elysianherd.magicaland.client.sound.PonyHoofSounds;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Mod(value = "magicaland", dist = Dist.CLIENT)
public final class Client {
    private static KeyMapping configKeyBinding;

    public Client(IEventBus modBus, ModContainer container) {
        ClientEvents.init(modBus);
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (mod, parent) -> new ConfigScreen(parent));
        Config.load();
        AppearanceOverrideState.init();
        BodyTintTextures.init();
        PonyArmorRenderer.init();
        modBus.addListener((RegisterClientReloadListenersEvent event) -> event.registerReloadListener(new ManeAssets.Loader()));
        ManeTintTextures.init();
        MagicGlow.init();
        BodyFlightAura.init();
        GlowingItem.initLevitation();
        EyeTintTextures.init();
        TransformationParticles.init();
        ClientEvents.onReload(ResourceLocation.fromNamespaceAndPath("magicaland", "expressions"), manager -> {
            try (var input = manager.getResourceOrThrow(ResourceLocation.fromNamespaceAndPath("magicaland", "expressions.json")).open();
                 var reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                PonyExpressions.reload(reader);
            } catch (Exception e) {
                org.slf4j.LoggerFactory.getLogger(Client.class).error("表情库加载失败，保留上一份有效配置", e);
            }
        });
        ModelManager.init();
        ClientSwim.register();
        ClientAetherFlight.register();
        MagicHeldItemSounds.init();
        ClientReactions.register();
        ClientStorm.register();
        ClientSleep.register();
        ClientBoat.register();
        ClientMinecart.register();
        ClientSeat.register();
        ClientAirMotion.register();
        ClientWingFlight.register();
        ClientBrake.register();
        PonyHeldItems.register();
        PonyDirectionalGait.register();

        // 注册客户端网络处理
        ClientNetworkHandler.register();
        EmoteClient.register();
        EmoteWheelScreen.register();
        PonyFlightVisuals.register();
        ClientWeather.register();
        ClientIdle.register();
        PonyHoofSounds.init();
        PonyTridentVisuals.register();
        UnicornFlightRim.init();

        configKeyBinding = ClientEvents.key(new KeyMapping(
                "key.magicaland.config",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_F9,
                "category.magicaland.keys"));

        ClientEvents.onTick(client -> {
            while (configKeyBinding.consumeClick()) {
                if (!(client.screen instanceof ConfigScreen)
                        && !ModelManager.isEditing())
                    client.setScreen(new ConfigScreen(client.screen));
            }
        });
    }
}
