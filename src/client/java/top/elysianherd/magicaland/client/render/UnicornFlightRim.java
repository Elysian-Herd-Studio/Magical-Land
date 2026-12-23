package top.elysianherd.magicaland.client.render;

import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;
import top.elysianherd.magicaland.client.ClientEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.api.FirstPersonItemView;
import top.elysianherd.magicaland.client.config.Config;

/** 标准 GUI 彩色软边，仅显示本体的魔法飞行状态。 */
public final class UnicornFlightRim {
    private static final UnicornFlightRimMath.Entrance ENTRANCE = new UnicornFlightRimMath.Entrance();
    private static Object world, player;
    private static boolean initialized;
    private UnicornFlightRim() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        NeoForge.EVENT_BUS.addListener((RenderGuiEvent.Post event) ->
                render(event.getGuiGraphics(), event.getPartialTick().getGameTimeDeltaPartialTick(false)));
        ClientEvents.onDisconnect(client -> reset());
    }

    private static void reset() { ENTRANCE.reset(); world = player = null; }

    private static void render(GuiGraphics context, float delta) {
        var client = Minecraft.getInstance();
        var self = client.player;
        if (self == null || client.level == null || self.level() != client.level
                || client.screen != null || client.getOverlay() != null || client.options.hideGui
                || !client.options.getCameraType().isFirstPerson()
                || client.getCameraEntity() != self || client.gameRenderer.getMainCamera().getEntity() != self
                || FirstPersonItemView.forOwner(self) != null || !Config.getInstance().replacePlayerModel
                || !PonyFlightVisuals.eligible(self)) { reset(); return; }
        var model = PonyFlightVisuals.config(self);
        if (model == null || !model.showHorn || model.showWings) { reset(); return; }
        if (world != client.level || player != self) { reset(); world = client.level; player = self; }
        float partial = UnicornFlightRimMath.clamp(delta);
        double ticks = self.tickCount + partial;
        float magic = ENTRANCE.sample(ticks, PonyFlightVisuals.sample(self, model, partial).magic())
                * PonyFlightVisuals.auraBrightness(self, partial);
        if (magic <= .001f) return;
        var vertices = context.bufferSource().getBuffer(RenderType.guiOverlay());
        var matrix = context.pose().last().pose();
        UnicornFlightRimMath.emit(context.guiWidth(), context.guiHeight(), magic,
                GlowingItem.getGlowColor(model), ticks, (x, y, red, green, blue, alpha) ->
                        vertices.addVertex(matrix, x, y, 0).setColor(red, green, blue, alpha));
    }
}
