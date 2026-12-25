package top.elysianherd.magicaland.client.gui.ponycustom;

import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import top.elysianherd.magicaland.client.config.CoatPatterns;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.gui.widget.ColorPicker;
import top.elysianherd.magicaland.client.gui.widget.SectionLabel;
import top.elysianherd.magicaland.client.gui.widget.SettingsList;
import top.elysianherd.magicaland.client.gui.widget.Toggle;
import top.elysianherd.magicaland.client.render.BodyColorRamp;

final class BodyPatternsControls {
    private boolean hind, right;

    void reset() {
        hind = right = false;
    }

    static Component label(String key, Object... args) {
        return Component.translatable("text.magicaland.customize.coat." + key, args);
    }

    void addBody(PonyCustomPageContext context, SettingsList list, ModelConfig c, int x, int width) {
        addPatterns(context, list, c, x, width, -1);
    }

    void addLegs(PonyCustomPageContext context, SettingsList list, ModelConfig c, int x, int width) {
        list.addWidget(new SectionLabel(x, 0, width, 20, label("legs")), SettingsList.Alignment.RIGHT);
        list.addWidget(new Toggle(x, 0, width, 20, label("pairs"), c.hindLegsLinked, toggle -> {
            c.hindLegsLinked = toggle.getState();
            CoatPatterns.syncLegs(c);
            reset();
            rebuild(context);
        }), SettingsList.Alignment.RIGHT);

        if (!c.hindLegsLinked) {
            list.addWidget(new ActionRowWidget(x, width,
                    ActionRowWidget.action(label("front"), () -> true, () -> !hind, () -> {
                        reset();
                        context.refreshKeepingScroll();
                    }),
                    ActionRowWidget.action(label("hind"), () -> true, () -> hind, () -> {
                        hind = true;
                        right = false;
                        context.refreshKeepingScroll();
                    })), SettingsList.Alignment.RIGHT);
        } else hind = false;

        boolean linked = hind ? c.hindSidesLinked : c.frontSidesLinked;
        if (!c.hindLegsLinked || !linked) {
            list.addWidget(new Toggle(x, 0, width, 20, label("sides"), linked, toggle -> {
                if (hind) c.hindSidesLinked = toggle.getState();
                else c.frontSidesLinked = toggle.getState();
                CoatPatterns.syncLegs(c);
                right = false;
                rebuild(context);
            }), SettingsList.Alignment.RIGHT);
        }
        if (!linked) {
            list.addWidget(new ActionRowWidget(x, width,
                    ActionRowWidget.action(label("left"), () -> true, () -> !right, () -> {
                        right = false;
                        context.refreshKeepingScroll();
                    }),
                    ActionRowWidget.action(label("right"), () -> true, () -> right, () -> {
                        right = true;
                        context.refreshKeepingScroll();
                    })), SettingsList.Alignment.RIGHT);
        } else right = false;

        int leg = (hind ? 2 : 0) + (right ? 1 : 0);
        ColorPicker upper = new ColorPicker(x, 0, width, 20, label("upper"), CoatPatterns.upper(c, leg), color -> {
            CoatPatterns.setUpper(c, leg, color, false);
            CoatPatterns.syncLegs(c);
            ModelManager.markDraftChanged();
        });
        upper.setAutomaticColor(() -> c.bodyColor);
        upper.setLocked(CoatPatterns.followsBody(c, leg));
        upper.setOnLockChanged(locked -> {
            CoatPatterns.setUpper(c, leg, c.bodyColor, locked);
            CoatPatterns.syncLegs(c);
            ModelManager.markDraftChanged();
        });
        list.addWidget(upper, SettingsList.Alignment.RIGHT);
        addSlot(list, c, x, width, leg, -1, label("lower"), () -> CoatPatterns.upper(c, leg), false);
        addPatterns(context, list, c, x, width, leg);
    }

    private static void rebuild(PonyCustomPageContext context) {
        ModelManager.markDraftChanged();
        context.refreshKeepingScroll();
    }

    private static void addPatterns(PonyCustomPageContext context, SettingsList list, ModelConfig c,
            int x, int width, int leg) {
        String pattern = leg < 0 ? c.coatPattern : c.limbPatterns[leg];
        int height = leg < 0 ? 0 : CoatPatterns.patternHeight(c, leg);
        list.addWidget(new CoatPatternRow(x, width, leg, height, pattern, next -> {
            CoatPatterns.select(c, leg, next);
            rebuild(context);
        }), SettingsList.Alignment.RIGHT);
        if (leg >= 0 && !"plain".equals(pattern)) {
            list.addWidget(new ActionRowWidget(x, width,
                    lengthAction(context, c, leg, false), lengthAction(context, c, leg, true)), SettingsList.Alignment.RIGHT);
        }
        boolean rings = "rings".equals(pattern);
        for (int i = 0; i < CoatPatterns.regions(pattern); i++) {
            // 前腿上下两段在离地第 14、15 行重叠。
            boolean upper = height == CoatPatterns.FRONT_HEIGHT && (!rings || i <= CoatPatterns.ringZone(height, 14));
            boolean lower = !upper || !rings || i >= CoatPatterns.ringZone(height, 15);
            Supplier<String> base = () -> leg < 0 ? c.bodyColor
                    : lower ? CoatPatterns.lower(c, leg) : CoatPatterns.upper(c, leg);
            addSlot(list, c, x, width, leg, i, label(pattern + ".zone", i + 1), base, upper && lower);
        }
    }

    private static ActionRowWidget.Action lengthAction(PonyCustomPageContext context, ModelConfig c, int leg, boolean extended) {
        return ActionRowWidget.action(label(extended ? "long" : "short"), () -> true,
                () -> CoatPatterns.isLong(c, leg) == extended, () -> {
                    if (CoatPatterns.isLong(c, leg) == extended) return;
                    CoatPatterns.setLength(c, leg, extended);
                    rebuild(context);
                });
    }

    private static void addSlot(SettingsList list, ModelConfig c, int x, int width, int leg, int zone,
            Component title, Supplier<String> automatic, boolean split) {
        String[] colors = leg < 0 ? c.coatPatternColors : c.limbPatternColors;
        int index = leg < 0 ? zone : leg * CoatPatterns.LEG_SLOTS + 1 + zone;
        String value = colors[index];
        var picker = new ColorPicker(x, 0, width, 20, title, value == null ? automatic.get() : value, color -> {
            colors[index] = color;
            if (leg >= 0) CoatPatterns.syncLegs(c);
            ModelManager.markDraftChanged();
        });
        if (zone >= 0) {
            String pattern = leg < 0 ? c.coatPattern : c.limbPatterns[leg];
            picker.setReferenceColor(BodyColorRamp.rgb(CoatPatterns.reference(pattern, zone)));
            if (split) {
                picker.setLinkedTopColor(() -> BodyColorRamp.rgb(CoatPatterns.upper(c, leg)));
            }
        }
        picker.setAutomaticColor(automatic);
        picker.setLocked(value == null);
        picker.setOnLockChanged(locked -> {
            colors[index] = locked ? null : automatic.get();
            if (leg >= 0) CoatPatterns.syncLegs(c);
            ModelManager.markDraftChanged();
        });
        list.addWidget(picker, SettingsList.Alignment.RIGHT);
    }
}
