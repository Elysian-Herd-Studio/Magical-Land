package top.elysianherd.magicaland.client.render;

import dev.tr7zw.firstperson.FirstPersonModelCore;
import dev.tr7zw.firstperson.api.FirstPersonAPI;
import net.neoforged.fml.ModList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;

public enum PonyRenderView {
    NORMAL, FIRST_PERSON, FIRST_PERSON_VANILLA_HANDS;

    private static final boolean HAS_FIRST_PERSON = ModList.get().isLoaded("firstperson");

    public static PonyRenderView world(Minecraft client, AbstractClientPlayer player) {
        if (!HAS_FIRST_PERSON || !isFirstPerson(client, player)) return NORMAL;
        return FirstPersonModel.view(client, player);
    }

    static boolean firstPersonModelEnabled() {
        return HAS_FIRST_PERSON && FirstPersonModel.enabled();
    }

    static boolean isFirstPerson(Minecraft client, AbstractClientPlayer player) {
        if (player != client.player || player != client.getCameraEntity()) return false;
        var camera = client.gameRenderer.getMainCamera();
        return !camera.isDetached() && camera.getEntity() == player;
    }

    boolean hidesGeometry(String bone) {
        return this != NORMAL && ("Head".equals(bone) || "Neck".equals(bone));
    }

    // 模型的局部 +Z 指向马尾，后移身体让第一人称视角稍靠前。
    public double bodyOffsetZ() { return this == NORMAL ? 0 : 0.2; }

    public boolean rendersItems() { return this != FIRST_PERSON_VANILLA_HANDS; }

    // 仅在客户端装有 First-person Model 时加载。
    private static final class FirstPersonModel {
        static boolean enabled() { return FirstPersonAPI.isEnabled(); }

        static PonyRenderView view(Minecraft client, AbstractClientPlayer player) {
            if (!FirstPersonAPI.isRenderingPlayer()) return NORMAL;
            var mod = FirstPersonModelCore.instance;
            var logic = mod.getLogicHandler();
            if (!logic.showVanillaHands() || (mod.getConfig().vanillaHandsSkipSwimming && player.isSwimming()))
                return FIRST_PERSON;
            if (logic.dynamicHandsEnabled()) {
                // 手部渲染在世界冻结时仍使用玩家的帧插值。
                float delta = client.getTimer().getGameTimeDeltaPartialTick(true);
                if (Mth.lerp(delta, player.xRotO, player.getXRot()) > 35) return FIRST_PERSON;
            }
            return FIRST_PERSON_VANILLA_HANDS;
        }
    }
}
