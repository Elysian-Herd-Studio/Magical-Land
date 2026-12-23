package top.elysianherd.magicaland.client.network;

/** PresetShortcutTest counts synchronization without a server. */
public final class ClientNetworkHandler {
    public static int sends;
    public static void sendModelToServer() { sends++; }
}
