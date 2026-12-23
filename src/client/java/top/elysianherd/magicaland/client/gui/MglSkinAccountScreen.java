package top.elysianherd.magicaland.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.gui.widget.CustomButton;
import top.elysianherd.magicaland.client.gui.widget.LoadingIndicator;
import top.elysianherd.magicaland.client.network.MglSkinClient;

import java.io.IOException;
import java.util.Locale;
import java.util.Objects;

public final class MglSkinAccountScreen extends Screen {
    private final Screen parent;
    private final String accountToken, serviceUrl;
    private String username;
    private ResourceLocation avatarTexture;
    private CustomButton refreshButton;
    private LoadingIndicator loadingIndicator;
    private Component status = Component.empty();
    private int requestVersion;
    private boolean loaded, loading;

    public MglSkinAccountScreen(Screen parent) {
        super(text("account_title"));
        this.parent = parent;
        Config config = Config.getInstance();
        accountToken = config.mglSkinToken;
        serviceUrl = config.mglSkinUrl;
        username = Objects.requireNonNullElse(MglSkinClient.username(), "");
    }

    @Override
    protected void init() {
        super.init();
        if (!sameAccount()) { onClose(); return; }
        int contentWidth = Math.min(360, width - 24);
        int left = (width - contentWidth) / 2;
        refreshButton = addRenderableWidget(new CustomButton(left, 6, 64, 20,
                text("refresh"), false, button -> refresh()));
        refreshButton.active = !loading;
        addRenderableWidget(new CustomButton(left + contentWidth - 64, 6, 64, 20,
                text("back"), false, button -> onClose()));
        int formWidth = Math.min(280, width - 32);
        int formLeft = (width - formWidth) / 2;
        addRenderableWidget(new CustomButton(formLeft, avatarY() + 96, formWidth, 24,
                text("account_edit"), false, button -> openEditor()));
        addRenderableWidget(new CustomButton(formLeft, avatarY() + 124, formWidth, 24,
                text("logout"), false, button -> confirmLogout()));
        loadingIndicator = new LoadingIndicator(0, statusY(), width, font.lineHeight, 0xFFAAAAAA);
        if (!loaded) refresh();
    }

    private boolean sameAccount() {
        Config config = Config.getInstance();
        return MglSkinClient.isLoggedIn() && Objects.equals(accountToken, config.mglSkinToken)
                && Objects.equals(serviceUrl, config.mglSkinUrl);
    }

    private boolean currentRequest(int version) {
        return version == requestVersion && minecraft != null && minecraft.screen == this && sameAccount();
    }

    private void refresh() {
        if (loading) return;
        if (!sameAccount()) { onClose(); return; }
        loaded = loading = true;
        status = Component.empty();
        refreshButton.active = false;
        clearAvatar();
        int version = ++requestVersion;
        MglSkinClient.fetchAccount(profile -> {
            if (!currentRequest(version)) return;
            username = profile.username();
            Config config = Config.getInstance();
            if (!Objects.equals(config.mglSkinUsername, username)) {
                config.mglSkinUsername = username;
                Config.save();
            }
            if (profile.hasAvatar()) {
                MglSkinClient.fetchAvatar(data -> {
                    if (!currentRequest(version)) return;
                    finishLoad(loadAvatar(data) ? Component.empty() : text("avatar_error"));
                }, error -> {
                    if (currentRequest(version)) finishLoad(Component.literal(error));
                });
            } else finishLoad(Component.empty());
        }, error -> {
            if (currentRequest(version)) finishLoad(Component.literal(error));
        });
    }

    private void finishLoad(Component message) {
        loading = false;
        status = message;
        refreshButton.active = true;
    }

    private boolean loadAvatar(byte[] data) {
        NativeImage image = null;
        DynamicTexture texture = null;
        ResourceLocation registered = null;
        try {
            image = NativeImage.read(data);
            if (image.getWidth() != 128 || image.getHeight() != 128)
                throw new IOException("Invalid avatar dimensions");
            texture = new DynamicTexture(image);
            image = null;
            registered = minecraft.getTextureManager().register("magicaland_account_avatar", texture);
            texture.upload();
            texture.setFilter(true, false);
            avatarTexture = registered;
            return true;
        } catch (IOException | RuntimeException error) {
            if (registered != null) minecraft.getTextureManager().release(registered);
            else if (texture != null) texture.close();
            else if (image != null) image.close();
            return false;
        }
    }

    private void clearAvatar() {
        if (avatarTexture == null) return;
        minecraft.getTextureManager().release(avatarTexture);
        avatarTexture = null;
    }

    private void openEditor() {
        if (!sameAccount()) { onClose(); return; }
        status = Component.empty();
        MglSkinClient.openAccountPage(error -> status = Component.literal(error));
    }

    private void confirmLogout() {
        if (!sameAccount()) { onClose(); return; }
        minecraft.setScreen(new ConfirmScreen(confirmed -> {
            if (!sameAccount()) { onClose(); return; }
            if (confirmed) {
                MglSkinClient.logout();
                onClose();
            } else minecraft.setScreen(this);
        }, text("logout_title"), text("logout_confirm"), text("logout"),
                Component.translatable("text.magicaland.config.button.cancel")));
    }

    @Override
    public void tick() {
        super.tick();
        if (!sameAccount()) onClose();
    }

    @Override
    public void removed() {
        requestVersion++;
        loaded = loading = false;
        clearAvatar();
        super.removed();
    }

    private int avatarY() { return Math.max(38, (height - 182) / 2); }
    private int statusY() { return avatarY() + 160; }

    @Override
    public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredString(font, title, width / 2, 12, 0xFFFFFFFF);
        int formWidth = Math.min(280, width - 32);
        int avatarY = avatarY();
        int avatarX = width / 2 - 32;
        context.fill(avatarX, avatarY, avatarX + 64, avatarY + 64, 0x66444444);
        if (avatarTexture != null) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            context.blit(avatarTexture, avatarX, avatarY, 64, 64, 0, 0, 128, 128, 128, 128);
            RenderSystem.disableBlend();
        } else {
            String initial = username.isBlank() ? "?"
                    : username.substring(0, username.offsetByCodePoints(0, 1)).toUpperCase(Locale.ROOT);
            context.pose().pushPose();
            context.pose().translate(width / 2.0, avatarY + 32, 0);
            context.pose().scale(2, 2, 1);
            context.drawCenteredString(font, initial, 0, -font.lineHeight / 2, 0xFFFFFFFF);
            context.pose().popPose();
        }
        context.drawCenteredString(font, font.plainSubstrByWidth(username, formWidth),
                width / 2, avatarY + 74, 0xFFFFFFFF);
        if (loading) {
            loadingIndicator.render(context, mouseX, mouseY, delta);
            return;
        }
        int statusY = statusY();
        var lines = font.split(status, formWidth);
        int visibleLines = Math.max(0, (height - statusY - 8) / font.lineHeight);
        for (int i = 0; i < Math.min(visibleLines, lines.size()); i++) context.drawCenteredString(font,
                lines.get(i), width / 2, statusY + i * font.lineHeight, 0xFFAAAAAA);
    }

    @Override public void onClose() { minecraft.setScreen(parent); }

    private static Component text(String key, Object... args) {
        return Component.translatable("text.magicaland.mglskin." + key, args);
    }
}
