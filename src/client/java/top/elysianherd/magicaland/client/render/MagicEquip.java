package top.elysianherd.magicaland.client.render;

import top.elysianherd.magicaland.client.ClientEvents;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.elysianherd.magicaland.api.client.AppearanceOverrides;
import top.elysianherd.magicaland.client.api.AppearanceAnatomy;
import top.elysianherd.magicaland.client.api.FirstPersonItemView;
import top.elysianherd.magicaland.client.config.Config;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.network.NetworkHandler;

public final class MagicEquip {
    private static final Map<UUID, Entry> PLAYERS = new HashMap<>();
    private static Object world;
    private static boolean initialized;

    private MagicEquip() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        ClientEvents.onTick(client -> {
            if (world != client.level) { PLAYERS.clear(); world = client.level; }
            if (client.level == null) return;
            if (client.isPaused()) return;
            var present = new HashSet<UUID>();
            for (var player : client.level.players()) {
                if (!enabled(player)) continue;
                present.add(player.getUUID());
                entry(player, 0);
            }
            PLAYERS.keySet().retainAll(present);
        });
        ClientEvents.onDisconnect(client -> {
            PLAYERS.clear(); world = null;
        });
    }

    public static boolean enabled(LivingEntity player) {
        Minecraft client = Minecraft.getInstance();
        if (!(player instanceof AbstractClientPlayer) || player.level() != client.level
                || !Config.getInstance().replacePlayerModel || !player.isAlive() || player.isRemoved()
                || player.isInvisible() || player.isSpectator() || player.isSleeping() || player.isPassenger()) return false;
        ModelConfig model = player == client.player ? ModelManager.getAppliedModel()
                : NetworkHandler.serverHasMod ? ClientNetworkHandler.remoteModels.get(player.getUUID()) : null;
        model = AppearanceAnatomy.apply(player.getUUID(), model);
        return model != null && model.showHorn;
    }

    private static Entry entry(LivingEntity player, float delta) {
        if (!enabled(player)) { PLAYERS.remove(player.getUUID()); return null; }
        if (world != player.level()) { PLAYERS.clear(); world = player.level(); }
        Entry result = PLAYERS.get(player.getUUID());
        if (result == null || result.entity != player || player.tickCount < result.clock.age()) {
            if (PLAYERS.size() >= 512) PLAYERS.clear();
            result = new Entry(player);
            PLAYERS.put(player.getUUID(), result);
        }
        result.observe(result.clock.read(player.tickCount, delta));
        return result;
    }

    public static float hornProgress(LivingEntity player, float delta) {
        Entry state = entry(player, delta);
        return state == null ? 0 : state.horn.progress(state.clock.seconds());
    }

    public static float progress(LivingEntity player, boolean main, float delta) {
        var view = FirstPersonItemView.forOwner(player);
        if (view != null) return view.context == null ? 1 : main ? view.context.equipProgress() : 0;
        Entry state = entry(player, delta);
        return state == null ? 1 : state.hand(main).motion.progress(state.clock.seconds());
    }

    public static boolean transitioning(LivingEntity player, boolean main, float delta) {
        var view = FirstPersonItemView.forOwner(player);
        if (view != null) return view.context != null && main && !view.stack.isEmpty()
                && view.context.equipProgress() < 1;
        Entry state = entry(player, delta);
        if (state == null) return false;
        HandState hand = state.hand(main);
        float progress = hand.motion.progress(state.clock.seconds());
        return hand.held ? progress < 1 : progress > 0;
    }

    public static boolean instantSwap(LivingEntity player, float delta) {
        var view = FirstPersonItemView.forOwner(player);
        if (view != null && view.context != null) return false;
        Entry state = entry(player, delta);
        return state != null && state.clock.seconds() < state.instantUntil;
    }

    public static ItemStack visualStack(LivingEntity player, boolean main, float delta) {
        var view= FirstPersonItemView.forOwner(player);
        if (view!=null) return main?view.stack:ItemStack.EMPTY;
        if (main && AppearanceOverrides.mainHandVisibility(player.getUUID())
                == AppearanceOverrides.Visibility.HIDDEN) return ItemStack.EMPTY;
        ItemStack actual = main ? player.getMainHandItem() : player.getOffhandItem();
        Entry state = entry(player, delta);
        if (state == null || !actual.isEmpty()) return actual;
        HandState hand = state.hand(main);
        return hand.motion.progress(state.clock.seconds()) > 0 ? hand.retained : ItemStack.EMPTY;
    }

    public static float scale(LivingEntity player, boolean main, float delta) {
        return MagicEquipMotion.scale(progress(player, main, delta));
    }

    public static boolean overrideFirstPerson(LivingEntity player, boolean main, float delta,
            ItemStack vanillaStack, float vanillaEquip) {
        var view = FirstPersonItemView.forOwner(player);
        if (view != null && view.context != null) return false;
        Entry state = entry(player, delta);
        if (state == null) return false;
        HandState hand = state.hand(main);
        ItemStack actual = main ? player.getMainHandItem() : player.getOffhandItem();
        float progress = hand.motion.progress(state.clock.seconds());
        boolean transitioning = hand.held ? progress < 1 : progress > 0;
        return state.clock.seconds() < state.instantUntil || hand.handoff.owns(transitioning,
                ItemStack.matches(actual, vanillaStack), hand.held, vanillaEquip);
    }

    public static boolean firstPersonHandoff(LivingEntity player, boolean main, float delta) {
        var view = FirstPersonItemView.forOwner(player);
        if (view != null && view.context != null) return false;
        Entry state = entry(player, delta);
        return state != null && state.hand(main).handoff.active();
    }

    public static void firstPersonPath(LivingEntity player, boolean main, boolean left, PoseStack matrices, float delta) {
        var view = FirstPersonItemView.forOwner(player);
        if (view != null && view.context != null) return;
        if (!enabled(player)) return;
        var offset = MagicEquipMotion.offset(progress(player, main, delta), left, true);
        matrices.translate(offset.x(), offset.y(), offset.z());
    }

    private static final class Entry {
        final LivingEntity entity;
        final HandState main = new HandState(), off = new HandState();
        final MagicEquipMotion horn = new MagicEquipMotion();
        final MagicEquipMotion.Clock clock = new MagicEquipMotion.Clock();
        int slot = -1;
        double instantUntil = Double.NEGATIVE_INFINITY;
        Entry(LivingEntity entity) { this.entity = entity; }
        HandState hand(boolean isMain) { return isMain ? main : off; }
        void observe(double seconds) {
            ItemStack actualMain = entity.getMainHandItem(), actualOff = entity.getOffhandItem();
            boolean exchanged = MagicEquipMotion.exchanged(
                    ItemStack.matches(actualMain, main.held ? main.retained : ItemStack.EMPTY),
                    ItemStack.matches(actualOff, off.held ? off.retained : ItemStack.EMPTY),
                    ItemStack.matches(actualMain, off.held ? off.retained : ItemStack.EMPTY),
                    ItemStack.matches(actualOff, main.held ? main.retained : ItemStack.EMPTY));
            int selected = entity == Minecraft.getInstance().player
                    ? Minecraft.getInstance().player.getInventory().selected : -1;
            boolean swap = slot >= 0 && selected != slot && main.held && !entity.getMainHandItem().isEmpty();
            boolean changed = main.held != !actualMain.isEmpty() || off.held != !actualOff.isEmpty()
                    || (slot >= 0 && selected != slot)
                    || (main.held && !actualMain.isEmpty() && main.retained.getItem() != actualMain.getItem())
                    || (off.held && !actualOff.isEmpty() && off.retained.getItem() != actualOff.getItem());
            main.observe(actualMain, seconds);
            if (swap) main.settle(seconds);
            slot = selected;
            off.observe(actualOff, seconds);
            horn.observe(main.held || off.held
                    || AppearanceOverrides.magicActive(entity.getUUID()), seconds);
            if (exchanged) {
                main.settle(seconds);
                off.settle(seconds);
                horn.settle(seconds);
                instantUntil = seconds + .35;
                for (boolean first : new boolean[] {false, true}) {
                    ItemLevitation.forget(entity, true, first);
                    ItemLevitation.forget(entity, false, first);
                }
            } else if (changed) instantUntil = Double.NEGATIVE_INFINITY;
        }
    }

    private static final class HandState {
        final MagicEquipMotion motion = new MagicEquipMotion();
        final MagicEquipMotion.Handoff handoff = new MagicEquipMotion.Handoff();
        ItemStack retained = ItemStack.EMPTY;
        boolean held, observed;
        void settle(double seconds) {
            motion.settle(seconds);
            handoff.release();
            if (!held) retained = ItemStack.EMPTY;
        }
        void observe(ItemStack stack, double seconds) {
            boolean present = !stack.isEmpty();
            boolean swap = held && present && retained.getItem() != stack.getItem();
            if (observed && held != present) handoff.begin();
            motion.observe(present, seconds);
            if (swap) { motion.settle(seconds); handoff.release(); }
            held = present;
            observed = true;
            if (present && !ItemStack.matches(retained, stack)) retained = stack.copy();
            else if (!present && motion.progress(seconds) == 0) retained = ItemStack.EMPTY;
        }
    }
}
