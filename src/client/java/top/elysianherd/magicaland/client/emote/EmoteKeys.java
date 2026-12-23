package top.elysianherd.magicaland.client.emote;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.ModList;
import org.lwjgl.glfw.GLFW;
import top.elysianherd.magicaland.client.ClientEvents;

final class EmoteKeys {
    static final long HOLD_MS = 240;
    static KeyMapping bar, wheel;
    private static long pending = -1;

    private EmoteKeys() {}

    static void register() {
        bar = bind("emote", GLFW.GLFW_KEY_G);
        wheel = bind("emote_wheel", ModList.get().isLoaded("magicaland_gameplay") ? GLFW.GLFW_KEY_H : GLFW.GLFW_KEY_R);
        ClientEvents.onTick(EmoteKeys::tick);
    }

    private static KeyMapping bind(String name, int key) {
        return ClientEvents.key(new KeyMapping("key.magicaland." + name, InputConstants.Type.KEYSYM,
                key, "category.magicaland.keys"));
    }

    private static void tick(Minecraft client) {
        boolean openBar = bar.consumeClick(), openWheel = wheel.consumeClick();
        if (pending < 0 && !openBar && !openWheel) return;
        if (client.screen != null || client.getOverlay() != null || !client.isWindowActive() || !EmoteClient.canOpen()) {
            pending = -1;
            return;
        }
        long now = Util.getMillis();
        if (openWheel) {
            pending = -1;
            client.setScreen(new EmoteWheelScreen(wheel, now));
            return;
        }
        if (pending < 0) pending = now;
        if (!bar.isDown()) {
            pending = -1;
            client.setScreen(new EmoteWheelScreen());
        } else if (now - pending >= HOLD_MS) {
            client.setScreen(new EmoteWheelScreen(bar, pending));
            pending = -1;
        }
    }

    // 进入 Screen 会清空 KeyMapping 的按下状态。
    static boolean held(KeyMapping mapping) {
        InputConstants.Key key = mapping.getKey();
        long window = Minecraft.getInstance().getWindow().getWindow();
        return switch (key.getType()) {
            case MOUSE -> GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS;
            case KEYSYM -> key.getValue() >= 0 && InputConstants.isKeyDown(window, key.getValue());
            case SCANCODE -> true;
        };
    }
}
