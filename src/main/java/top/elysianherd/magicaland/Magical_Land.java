package top.elysianherd.magicaland;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import top.elysianherd.magicaland.network.NetworkHandler;

@Mod("magicaland")
public final class Magical_Land {
    public Magical_Land(IEventBus modBus) {
        modBus.addListener(NetworkHandler::registerPayloads);
        NetworkHandler.registerServer();
    }
}
