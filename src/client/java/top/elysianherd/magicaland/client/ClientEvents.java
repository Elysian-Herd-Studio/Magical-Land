package top.elysianherd.magicaland.client;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.GameShuttingDownEvent;

public final class ClientEvents {
    private static final Map<ResourceLocation, Consumer<ResourceManager>> RELOAD = new LinkedHashMap<>();
    private static IEventBus modBus;

    private ClientEvents() {}

    static void init(IEventBus bus) {
        modBus = bus;
        bus.addListener((RegisterClientReloadListenersEvent event) ->
                event.registerReloadListener((ResourceManagerReloadListener) manager -> {
                    // Some thumbnail caches only register on first use.
                    for (var action : List.copyOf(RELOAD.values())) action.accept(manager);
                }));
    }

    public static IEventBus modBus() { return modBus; }

    public static KeyMapping key(KeyMapping key) {
        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(key));
        return key;
    }

    public static void onReload(ResourceLocation id, Consumer<ResourceManager> action) {
        RELOAD.put(id, action);
    }

    public static void onTick(Consumer<Minecraft> action) {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> action.accept(Minecraft.getInstance()));
    }

    public static void onJoin(Consumer<Minecraft> action) {
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> action.accept(Minecraft.getInstance()));
    }

    public static void onDisconnect(Consumer<Minecraft> action) {
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> action.accept(Minecraft.getInstance()));
    }

    public static void onStopping(Consumer<Minecraft> action) {
        NeoForge.EVENT_BUS.addListener((GameShuttingDownEvent event) -> action.accept(Minecraft.getInstance()));
    }
}
