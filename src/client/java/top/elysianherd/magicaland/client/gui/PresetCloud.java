package top.elysianherd.magicaland.client.gui;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.network.MglSkinClient;
import top.elysianherd.magicaland.client.network.MglSkinClient.RemoteSkin;

final class PresetCloud {
    private static final class Listing {
        List<RemoteSkin> skins = List.of();
        Component status = Component.empty();
        boolean requested;
        boolean busy;
    }

    private final Runnable changed;
    private Listing mine = new Listing();
    private Listing shared = new Listing();
    private String token, serviceUrl;
    private int page = 1, pages = 1;

    PresetCloud(Runnable changed) {
        this.changed = changed;
        rememberAccount();
    }

    private void rememberAccount() {
        Config config = Config.getInstance();
        token = config.mglSkinToken;
        serviceUrl = config.mglSkinUrl;
    }

    private boolean sameAccount() {
        Config config = Config.getInstance();
        return Objects.equals(token, config.mglSkinToken) && Objects.equals(serviceUrl, config.mglSkinUrl);
    }

    void checkAccount() {
        if (sameAccount()) return;
        rememberAccount();
        mine = new Listing();
        shared = new Listing();
        page = pages = 1;
        changed.run();
    }

    private Listing listing(boolean isShared) { return isShared ? shared : mine; }
    List<RemoteSkin> skins(boolean isShared) { return listing(isShared).skins; }
    Component status(boolean isShared) { return listing(isShared).status; }
    boolean busy(boolean isShared) { return listing(isShared).busy; }
    int page() { return page; }
    int pages() { return pages; }

    private boolean current(Listing list) {
        return (list == mine || list == shared) && sameAccount();
    }

    private void begin(Listing list, String message) {
        list.requested = true;
        list.busy = true;
        list.status = text(message);
        changed.run();
    }

    private void finish(Listing list, Component status) {
        list.busy = false;
        list.status = status;
        changed.run();
    }

    private Consumer<String> failure(Listing list) {
        return error -> {
            if (current(list)) finish(list, Component.literal(error));
        };
    }

    void ensureLoaded(boolean isShared) {
        checkAccount();
        if (!listing(isShared).requested) refresh(isShared, 1);
    }

    void refresh(boolean isShared, int requestedPage) {
        checkAccount();
        if (busy(isShared)) return;
        if (!isShared) {
            if (MglSkinClient.isLoggedIn()) loadPage(requestedPage, Component.empty());
            return;
        }
        Listing list = shared;
        begin(list, "loading");
        MglSkinClient.fetchSkins(result -> {
            if (!current(list)) return;
            list.skins = List.copyOf(result);
            finish(list, Component.empty());
        }, failure(list));
    }

    private void loadPage(int requestedPage, Component success) {
        Listing list = mine;
        begin(list, "loading");
        MglSkinClient.fetchCloudSkins(requestedPage, result -> {
            if (!current(list)) return;
            page = result.page();
            pages = result.pages();
            list.skins = result.items();
            finish(list, success);
        }, error -> {
            if (!current(list)) return;
            Component message = Component.literal(error);
            if (!success.getString().isEmpty()) message = success.copy().append(" · ").append(message);
            finish(list, message);
        });
    }

    void changeVisibility(RemoteSkin skin) {
        Listing list = mine;
        if (skin == null || list.busy || !sameAccount() || !MglSkinClient.isLoggedIn()
                || !list.skins.contains(skin)) return;
        begin(list, "saving_visibility");
        MglSkinClient.setPublic(skin.id(), !skin.isPublic(), visible -> {
            if (!current(list)) return;
            list.skins = list.skins.stream().map(item -> item.id() == skin.id()
                    ? new RemoteSkin(item.id(), item.name(), item.username(), item.data(), visible) : item).toList();
            shared = new Listing();
            finish(list, text(visible ? "published" : "unpublished", skin.name()));
        }, failure(list));
    }

    void upload(ModelConfig model) {
        Listing list = mine;
        if (list.busy || !sameAccount() || !MglSkinClient.isLoggedIn()) return;
        if (model == null) {
            finish(list, text("upload_read_error"));
            return;
        }
        begin(list, "uploading");
        MglSkinClient.upload(model, name -> {
            if (!current(list)) return;
            shared = new Listing();
            list.skins = List.of();
            page = pages = 1;
            loadPage(1, text("uploaded", name));
        }, failure(list));
    }

    void login() {
        checkAccount();
        Listing list = mine;
        if (list.busy || MglSkinClient.isLoggedIn()) return;
        begin(list, "opening_login");
        MglSkinClient.beginLogin(username -> {
            if (list != mine || !Objects.equals(serviceUrl, Config.getInstance().mglSkinUrl)) return;
            checkAccount();
            if (MglSkinClient.isLoggedIn()) loadPage(1, text("logged_in", username));
            else finish(mine, text("login_token_invalid"));
        }, failure(list));
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("text.magicaland.mglskin." + key, args);
    }
}
