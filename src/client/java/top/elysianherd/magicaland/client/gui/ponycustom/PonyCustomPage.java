package top.elysianherd.magicaland.client.gui.ponycustom;

import top.elysianherd.magicaland.client.gui.widget.SettingsList;

public interface PonyCustomPage {
    default boolean keyPressed(int key) { return false; }
    default boolean hasPendingConfirmation() { return false; }
    void build(PonyCustomPageContext context, SettingsList list);

    default void onEnter() {}
    default void onLeave() {}
}
