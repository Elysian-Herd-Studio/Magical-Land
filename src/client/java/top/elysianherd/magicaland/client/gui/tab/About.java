package top.elysianherd.magicaland.client.gui.tab;

import net.neoforged.fml.ModList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import top.elysianherd.magicaland.client.gui.ConfigScreen;

public class About implements TabContent {

    private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath("magicaland", "icon-full.png");
    private static final String VERSION = ModList.get().getModContainerById("magicaland")
            .map(container -> container.getModInfo().getVersion().toString())
            .orElse("Unknown");

    @Override
    public void init(ConfigScreen screen, int x, int y, int width, int height) {
        // 滚木
    }

    @Override
    public void render(GuiGraphics context, int x, int y, int width, int height, int mouseX, int mouseY, float delta,
            float alpha) {
        Font textRenderer = Minecraft.getInstance().font;

        int iconWidth = 128;
        int iconHeight = 64;
        int iconX = x + (width - iconWidth) / 2;
        int iconY = y + (height - iconHeight - 40) / 2;

        context.blit(ICON, iconX, iconY, 0, 0, iconWidth, iconHeight, iconWidth, iconHeight);

        Component descriptionText = Component.translatable("text.magicaland.console.about.description");
        int descriptionX = x + (width - textRenderer.width(descriptionText)) / 2;
        int descriptionY = iconY + iconHeight + 10;
        context.drawString(textRenderer, descriptionText, descriptionX, descriptionY, 0xFFFFFF);

        Component versionText = Component.literal("Version " + VERSION);
        int versionX = x + (width - textRenderer.width(versionText)) / 2;
        int versionY = descriptionY + textRenderer.lineHeight + 5;
        context.drawString(textRenderer, versionText, versionX, versionY, 0xAAAAAA);
    }
}
