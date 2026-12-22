package top.elysianherd.magicaland.client.emote;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

final class EmoteKeys {
    static final long HOLD_MS = 240;
    static KeyBinding bar, wheel;
    private static long pending = -1;

    private EmoteKeys() {}

    static void register() {
        bar = bind("emote", GLFW.GLFW_KEY_G);
        wheel = bind("emote_wheel", FabricLoader.getInstance().isModLoaded("magicaland_gameplay") ? GLFW.GLFW_KEY_H : GLFW.GLFW_KEY_R);
        ClientTickEvents.END_CLIENT_TICK.register(EmoteKeys::tick);
    }

    private static KeyBinding bind(String name, int key) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.magicaland." + name, InputUtil.Type.KEYSYM,
                key, "category.magicaland.keys"));
    }

    private static void tick(MinecraftClient client) {
        boolean openBar = bar.wasPressed(), openWheel = wheel.wasPressed();
        if (pending < 0 && !openBar && !openWheel) return;
        if (client.currentScreen != null || client.getOverlay() != null || !client.isWindowFocused() || !EmoteClient.canOpen()) {
            pending = -1;
            return;
        }
        long now = Util.getMeasuringTimeMs();
        if (openWheel) {
            pending = -1;
            client.setScreen(new EmoteWheelScreen(wheel, now));
            return;
        }
        if (pending < 0) pending = now;
        if (!bar.isPressed()) {
            pending = -1;
            client.setScreen(new EmoteWheelScreen());
        } else if (now - pending >= HOLD_MS) {
            client.setScreen(new EmoteWheelScreen(bar, pending));
            pending = -1;
        }
    }

    // 进入 Screen 会清空 KeyBinding 的按下状态。
    static boolean held(KeyBinding mapping) {
        InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(mapping);
        long window = MinecraftClient.getInstance().getWindow().getHandle();
        return switch (key.getCategory()) {
            case MOUSE -> GLFW.glfwGetMouseButton(window, key.getCode()) == GLFW.GLFW_PRESS;
            case KEYSYM -> key.getCode() >= 0 && InputUtil.isKeyPressed(window, key.getCode());
            case SCANCODE -> true;
        };
    }
}
