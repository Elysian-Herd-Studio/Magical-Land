package top.elysianherd.magicaland.client.gui.tab.settings;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.gui.ponycustom.ActionRowWidget;
import top.elysianherd.magicaland.client.gui.widget.CustomButton;
import top.elysianherd.magicaland.client.gui.widget.DropdownAnimation;
import top.elysianherd.magicaland.client.gui.widget.SettingsList;
import top.elysianherd.magicaland.client.gui.widget.SettingsTextField;
import top.elysianherd.magicaland.client.gui.widget.Toggle;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.client.network.MglSkinClient;

import java.net.URI;

import static top.elysianherd.magicaland.client.gui.ponycustom.ActionRowWidget.action;

public class NetworkPage implements SettingsPage {
    private static final int MAX_URL_LENGTH = 200;
    private final DropdownAnimation expanded = new DropdownAnimation();
    private SettingsList list;
    private CustomButton header;
    private SettingsTextField field;

    @Override
    public void build(SettingsList list, int buttonX, int buttonWidth) {
        Config config = Config.getInstance();
        this.list = list;
        expanded.reset();
        Component label = Component.translatable("text.magicaland.config.mglskin_url.name");
        header = new CustomButton(buttonX, 0, buttonWidth, 20, label, "", false, button -> toggleEditor());
        header.setDisclosure(expanded);
        updateHeader();
        list.addWidget(header);
        field = new SettingsTextField(buttonX, buttonWidth, label, this::apply);
        field.setMaxLength(Math.max(MAX_URL_LENGTH + 1, savedUrl().length()));
        list.addDropdown(expanded, () -> {
            list.addWidget(field);
            list.addWidget(new ActionRowWidget(buttonX, buttonWidth,
                    action(Component.translatable("text.magicaland.config.mglskin_url.reset"), () -> edit(Config.DEFAULT_MGL_SKIN_URL)),
                    action(Component.translatable("text.magicaland.config.button.cancel"), this::cancelEdit),
                    action(Component.translatable("text.magicaland.pony_manager.apply"), () -> true, () -> true, this::apply)));
        });
        list.addWidget(new Toggle(buttonX, 0, buttonWidth, 20,
                Component.translatable("text.magicaland.config.broadcast_own_model.name"),
                config.broadcastOwnModel,
                toggle -> {
                    config.broadcastOwnModel = toggle.getState();
                    Config.save();
                    ClientNetworkHandler.setBroadcastOwnModel(config.broadcastOwnModel);
                }));
    }

    private static String savedUrl() {
        String value = Config.getInstance().mglSkinUrl;
        return value == null || value.isBlank() ? Config.DEFAULT_MGL_SKIN_URL : value.trim();
    }

    private void updateHeader() {
        String url = savedUrl();
        header.setValue(url.equals(Config.DEFAULT_MGL_SKIN_URL) ? URI.create(url).getHost() : url);
        header.setTooltip(Tooltip.create(Component.literal(url)));
    }

    private void edit(String url) {
        field.selectText(url);
        list.focusWidget(field);
    }

    private void toggleEditor() {
        if (cancelEdit()) return;
        expanded.setOpen(true);
        header.setTooltip(null);
        field.setStatusHint(MglSkinClient.isLoggedIn() ? Component.translatable("text.magicaland.config.mglskin_url.sign_out") : null);
        edit(savedUrl());
    }

    public boolean cancelEdit() {
        if (!expanded.isOpen()) return false;
        closeEditor();
        return true;
    }

    private void closeEditor() {
        expanded.setOpen(false);
        updateHeader();
        field.setValue(savedUrl());
        list.focusWidget(header);
    }

    private void apply() {
        if (!expanded.isOpen()) return;
        String value = field.getValue();
        if (value.length() > MAX_URL_LENGTH) {
            field.setError(Component.translatable("text.magicaland.config.mglskin_url.too_long", MAX_URL_LENGTH));
            list.focusWidget(field);
            return;
        }
        try {
            MglSkinClient.setServiceUrl(value.trim());
        } catch (IllegalArgumentException invalid) {
            field.setError(Component.translatable("text.magicaland.mglskin.invalid_url"));
            list.focusWidget(field);
            return;
        }
        closeEditor();
    }
}
