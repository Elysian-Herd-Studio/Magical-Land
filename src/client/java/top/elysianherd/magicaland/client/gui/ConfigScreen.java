package top.elysianherd.magicaland.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import top.elysianherd.magicaland.client.gui.widget.SettingsList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import top.elysianherd.magicaland.client.gui.widget.CustomButton;
import top.elysianherd.magicaland.client.gui.widget.TabButton;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.gui.widget.ViewCube;
import top.elysianherd.magicaland.client.gui.tab.TabContent;
import top.elysianherd.magicaland.client.gui.tab.Settings;
import top.elysianherd.magicaland.client.gui.tab.About;
import net.neoforged.fml.ModList;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private Tab currentTab = Tab.SETTINGS;
    private String modVersion = "Unknown";
    private float indicatorY = -1;
    private float targetIndicatorY = -1;

    private ViewCube viewCube;

    public enum Tab {
        SETTINGS("text.magicaland.console.tab.settings", new Settings()),
        ABOUT("text.magicaland.console.tab.about", new About());

        private final String translationKey;
        private final TabContent content;

        Tab(String translationKey, TabContent content) {
            this.translationKey = translationKey;
            this.content = content;
        }

        public Component getText() {
            return Component.translatable(translationKey);
        }

        public TabContent getContent() {
            return content;
        }
    }

    public ConfigScreen(Screen parent) {
        this(parent, null);
    }

    public ConfigScreen(Screen parent, Tab initialTab) {
        super(Component.translatable("text.magicaland.console.title"));
        this.parent = parent;
        if (initialTab != null) {
            this.currentTab = initialTab;
        }
        ModList.get().getModContainerById("magicaland").ifPresent(container -> {
            this.modVersion = container.getModInfo().getVersion().toString();
        });
        this.currentTab.getContent().onEnter();
    }

    public void addConsoleWidget(net.minecraft.client.gui.components.AbstractWidget widget) {
        this.addRenderableWidget(widget);
    }

    public <T extends net.minecraft.client.gui.components.events.GuiEventListener & net.minecraft.client.gui.components.Renderable & net.minecraft.client.gui.narration.NarratableEntry> void addConsoleElement(
            T element) {
        this.addRenderableWidget(element);
    }

    public void reinitScreen() {
        if (ColorPicker.openPicker != null) {
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
        }
        this.rebuildWidgets();
    }

    @Override
    protected void init() {
        super.init();
        if (ColorPicker.openPicker != null) {
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
        }
        int leftWidth = 100;
        int padding = 10;

        int tabsCount = Tab.values().length;
        int tabHeight = 20;
        int tabSpacing = 5;
        int totalTabsHeight = tabsCount * tabHeight + (tabsCount - 1) * tabSpacing;
        int y = (this.height - totalTabsHeight) / 2;

        for (Tab tab : Tab.values()) {
            boolean isSelected = (this.currentTab == tab);
            final int currentY = y;
            TabButton tabButton = new TabButton(padding, y, leftWidth - padding * 2, tabHeight,
                    tab.getText(), isSelected, button -> {
                    if (this.currentTab != tab) {
                            this.currentTab.getContent().onExit();
                            this.viewCube = null;

                            this.currentTab = tab;
                            this.currentTab.getContent().onEnter();

                            if (ColorPicker.openPicker != null) {
                                ColorPicker.openPicker.open = false;
                                ColorPicker.openPicker = null;
                            }

                            this.clearWidgets();
                            this.init();
                        }
                    });
            this.addRenderableWidget(tabButton);

            if (isSelected) {
                this.targetIndicatorY = y;
                if (this.indicatorY == -1) {
                    this.indicatorY = y;
                }
            }

            y += tabHeight + tabSpacing;
        }

        this.addRenderableWidget(new CustomButton(padding, this.height - 54, leftWidth - padding * 2, 20,
                Component.translatable("text.magicaland.pony_manager.title"), false,
                button -> this.minecraft.setScreen(new PonyManagerScreen(this))));

        this.addRenderableWidget(new CustomButton(padding, this.height - 30, leftWidth - padding * 2, 20,
                Component.translatable("text.magicaland.config.button.back"), false,
                button -> onClose()));

        if (this.currentTab.getContent() instanceof ViewCube.RotationTarget rotationTarget) {
            int cubeTop = y + 8;
            int cubeBottom = this.height - 54 - 8;
            int cubeSize = Math.min(leftWidth - padding * 2, cubeBottom - cubeTop);
            if (cubeSize >= 40) {
                cubeSize = Math.min(cubeSize, 72);
                int cubeX = padding + (leftWidth - padding * 2 - cubeSize) / 2;
                if (this.viewCube == null) {
                    this.viewCube = new ViewCube(cubeX, cubeBottom - cubeSize, cubeSize, cubeSize, rotationTarget);
                }
                this.addRenderableWidget(this.viewCube);
            }
        }

        int rightX = leftWidth + padding;
        int rightWidth = this.width - leftWidth - padding * 2;

        this.currentTab.getContent().init(this, rightX, 0, rightWidth, this.height);
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int leftWidth = 100;
        int rightWidth = this.width - leftWidth;
        int padding = 10;
        int rightX = leftWidth + padding;

        context.pose().pushPose();
        context.pose().translate(20.0f, 20.0f, 0.0f);
        context.pose().scale(0.5f, 0.5f, 1.0f);
        context.drawString(this.font, Component.literal("Magical Land v" + this.modVersion + " · NeoForge"), 0,
                0,
                0xAAAAAA);
        context.pose().popPose();

        context.drawString(this.font, this.title, 20, 28, 0xFFFFFF);

        if (this.indicatorY != -1) {
            float diff = this.targetIndicatorY - this.indicatorY;
            if (Math.abs(diff) > 0.5f) {
                this.indicatorY += diff * 0.3f;
            } else {
                this.indicatorY = this.targetIndicatorY;
            }
            context.fill(padding, Math.round(this.indicatorY), padding + 2, Math.round(this.indicatorY) + 20,
                    0xFFFFFFFF);
        }

        int contentTop = 0;
        context.enableScissor(rightX, contentTop, this.width, this.height);

        this.currentTab.getContent().render(context, rightX, 0, rightWidth - padding, this.height, mouseX, mouseY,
                delta, 1.0f);

        boolean suppressRightChildren = this.currentTab.getContent().suppressChildRendering();

        for (net.minecraft.client.gui.components.events.GuiEventListener element : this.children()) {
            if (element instanceof net.minecraft.client.gui.components.AbstractWidget widget && !(widget instanceof SettingsList)) {
                if (widget.getX() >= leftWidth) {
                    if (suppressRightChildren) {
                        continue;
                    } else {
                        widget.setAlpha(1.0f);
                        widget.render(context, mouseX, mouseY, delta);
                    }
                }
            }
        }

        context.disableScissor();

        for (net.minecraft.client.gui.components.events.GuiEventListener element : this.children()) {
            if (element instanceof net.minecraft.client.gui.components.AbstractWidget widget && !(widget instanceof SettingsList)) {
                if (widget.getX() < leftWidth) {
                    widget.render(context, mouseX, mouseY, delta);
                }
            }
        }

        this.currentTab.getContent().postRender(context, rightX, 0, rightWidth - padding, this.height, mouseX, mouseY,
                delta, 1.0f);
        if (ColorPicker.openPicker != null && ColorPicker.openPicker.open) {
            clearTooltipForNextRenderPass();
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        GuiEventListener focused = getFocused();
        while (focused instanceof ContainerEventHandler parent) focused = parent.getFocused();
        if (focused instanceof EditBox field && !field.isMouseOver(mouseX, mouseY)) field.setFocused(false);
        if (ColorPicker.openPicker != null && ColorPicker.openPicker.open) {
            if (ColorPicker.openPicker.isMouseOver(mouseX, mouseY)) {
                if (ColorPicker.openPicker.mouseClicked(mouseX, mouseY, button)) {
                    return true;
                }
            } else {
                ColorPicker.openPicker.open = false;
                ColorPicker.openPicker = null;
                return true;
            }
        }
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        return this.currentTab.getContent().mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double amount) {
        return super.mouseScrolled(mouseX, mouseY, horizontal, amount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256 && ColorPicker.openPicker != null && ColorPicker.openPicker.open) {
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
            return true;
        }
        if (keyCode == 256 && currentTab.getContent() instanceof Settings settings && settings.cancelEdit()) return true;
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (ColorPicker.openPicker != null && ColorPicker.openPicker.open && button == 0) {
            if (ColorPicker.openPicker.mouseDragged(mouseX, mouseY, button, deltaX, deltaY)) {
                return true;
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public void onClose() {
        if (ColorPicker.openPicker != null) {
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
        }
        this.currentTab.getContent().onExit();
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public void removed() {
        super.removed();
        if (ColorPicker.openPicker != null) {
            ColorPicker.openPicker.open = false;
            ColorPicker.openPicker = null;
        }
    }
}
