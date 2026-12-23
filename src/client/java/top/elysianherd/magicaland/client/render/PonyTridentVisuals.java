package top.elysianherd.magicaland.client.render;

import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.common.NeoForge;
import top.elysianherd.magicaland.client.ClientEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import top.elysianherd.magicaland.client.animation.PonyFlightVisuals;
import top.elysianherd.magicaland.client.config.Config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.UUID;

/** 只观察原版蓄力和新投掷物，不改变使用、弹道或同步。 */
public final class PonyTridentVisuals {
    private static final Map<UUID, Entry> states = new HashMap<>();
    private static final ArrayList<Candidate> pending = new ArrayList<>();
    private static final LinkedHashSet<UUID> seen = new LinkedHashSet<>();
    private static ClientLevel world;
    private static long tick;
    private static boolean registered;

    private static final class Entry {
        final AbstractClientPlayer player;
        final PonyTridentMotion motion = new PonyTridentMotion();
        PonyTridentMotion.Input input;
        long session, evidence, lastCharge;
        InteractionHand hand = InteractionHand.MAIN_HAND;
        boolean left, validSession, wasCharging;
        double charge, maxCharge;
        Entry(AbstractClientPlayer player) { this.player = player; }
    }
    private static final class Candidate {
        final ThrownTrident entity;
        final Entry entry;
        final long session, queued;
        final Vec3 eye;
        Vec3 velocity, position;
        boolean rejected;
        Candidate(ThrownTrident entity, Entry entry, Vec3 eye) {
            this.entity = entity; this.entry = entry; this.eye = eye;
            session = entry.session; queued = tick;
        }
    }

    private PonyTridentVisuals() {}

    public static void register() {
        if (registered) return;
        registered = true;
        ClientEvents.onJoin(client -> clear());
        ClientEvents.onDisconnect(client -> clear());
        NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent event) -> {
            if (event.getLevel() instanceof ClientLevel level) loaded(event.getEntity(), level);
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Pre event) -> {
            var client = Minecraft.getInstance();
            updateWorld(client.level);
            if (!client.isPaused()) pending.forEach(PonyTridentVisuals::capture);
        });
        ClientEvents.onTick(PonyTridentVisuals::tick);
    }

    static PonyTridentMotion.Pose sample(AbstractClientPlayer player, double absoluteTick) {
        if (player == null || world == null || world != Minecraft.getInstance().level
                || player.level() != world || !Config.getInstance().replacePlayerModel
                || !player.isAlive() || player.isRemoved()) return PonyTridentMotion.Pose.NONE;
        Entry entry = states.get(player.getUUID());
        return entry != null && entry.player == player ? entry.motion.sample(absoluteTick) : PonyTridentMotion.Pose.NONE;
    }

    private static void tick(Minecraft client) {
        updateWorld(client.level);
        if (world == null) return;
        if (client.isPaused()) {
            Entry local = client.player == null ? null : states.get(client.player.getUUID());
            if (local != null && client.screen != null && local.validSession) {
                local.validSession = false;
                local.session++;
                local.motion.observe(new PonyTridentMotion.Input(local.player.tickCount, true, false,
                        local.hand == InteractionHand.OFF_HAND, local.left, local.wasCharging, local.charge,
                        false, true, local.evidence));
            }
            return;
        }
        tick++;
        states.entrySet().removeIf(entry -> entry.getValue().player.isRemoved()
                || world.getPlayerByUUID(entry.getKey()) != entry.getValue().player);
        if (!Config.getInstance().replacePlayerModel) { states.clear(); pending.clear(); return; }
        for (AbstractClientPlayer player : world.players()) {
            Entry entry = states.get(player.getUUID());
            if (entry == null || entry.player != player) {
                entry = new Entry(player);
                states.put(player.getUUID(), entry);
            }
            observe(entry, client);
        }
        pending.removeIf(PonyTridentVisuals::verify);
        for (Entry entry : states.values()) {
            var in = entry.input;
            if (in != null) entry.motion.observe(new PonyTridentMotion.Input(in.tick(), in.eligible(),
                    in.mouthTrident(), in.offHand(), in.left(), in.charging(), in.chargeTicks(),
                    in.riptide(), in.cancelled(), entry.evidence));
        }
    }

    private static void observe(Entry entry, Minecraft client) {
        var player = entry.player;
        var config = PonyFlightVisuals.config(player);
        var frame = PonyHeldItems.frame(player, config, 0);
        boolean eligible = frame.player() != null && !player.isRemoved();
        InteractionHand mouth = frame.mainGrip() == PonyHeldItems.Grip.MOUTH && frame.main().is(Items.TRIDENT) ? InteractionHand.MAIN_HAND
                : frame.offGrip() == PonyHeldItems.Grip.MOUTH && frame.off().is(Items.TRIDENT) ? InteractionHand.OFF_HAND : null;
        boolean charging = player.isUsingItem() && player.getUseItem().is(Items.TRIDENT);
        double charge = charging ? player.getTicksUsingItem() : 0;
        boolean riptide = player.isAutoSpinAttack()
                || charging && EnchantmentHelper.getTridentSpinAttackStrength(player.getUseItem(), player) > 0;
        boolean cancelled = player == client.player && client.screen != null
                || charging && mouth != player.getUsedItemHand();
        if (charging && (!entry.wasCharging || charge + .5 < entry.charge)) {
            entry.session++;
            entry.hand = player.getUsedItemHand();
            entry.left = entry.hand == InteractionHand.MAIN_HAND ? frame.mainLeft() : !frame.mainLeft();
            entry.validSession = eligible && !cancelled && !riptide && mouth == entry.hand;
            entry.maxCharge = 0;
        }
        if (entry.validSession) {
            var held = player.getItemInHand(entry.hand);
            boolean left = entry.hand == InteractionHand.MAIN_HAND ? frame.mainLeft() : !frame.mainLeft();
            // 投出后原手变空是正常情况；换物、换手或改持握方式才取消。
            cancelled |= !held.isEmpty() && (!held.is(Items.TRIDENT) || mouth != entry.hand)
                    || left != entry.left
                    || charging && player.getUsedItemHand() != entry.hand;
            if (!eligible || cancelled || riptide) {
                entry.validSession = false;
                entry.session++;
            } else if (charging) {
                entry.maxCharge = Math.max(entry.maxCharge, charge);
                entry.lastCharge = tick;
            } else if (tick - entry.lastCharge > PonyTridentMotion.EVIDENCE_WINDOW) {
                entry.validSession = false;
            }
        }
        InteractionHand hand = mouth == null ? entry.hand : mouth;
        boolean left = hand == InteractionHand.MAIN_HAND ? frame.mainLeft() : !frame.mainLeft();
        entry.input = new PonyTridentMotion.Input(player.tickCount, eligible, mouth != null && !cancelled,
                hand == InteractionHand.OFF_HAND, left, charging, charge, riptide, cancelled, entry.evidence);
        entry.wasCharging = charging;
        entry.charge = charge;
    }

    private static void loaded(Entity entity, ClientLevel source) {
        if (!(entity instanceof ThrownTrident trident) || source != Minecraft.getInstance().level) return;
        updateWorld(source);
        if (!seen.add(trident.getUUID())) return;
        if (seen.size() > 4096) seen.remove(seen.iterator().next());
        if (!(trident.getOwner() instanceof AbstractClientPlayer owner)) return;
        Entry entry = states.get(owner.getUUID());
        if (entry == null || entry.player != owner || !entry.validSession
                || entry.maxCharge + 1 < PonyTridentMotion.MIN_CHARGE
                || tick - entry.lastCharge > PonyTridentMotion.EVIDENCE_WINDOW) return;
        Vec3 eye = owner.getEyePosition();
        if (trident.distanceToSqr(eye) > 9) return;
        pending.add(new Candidate(trident, entry, eye));
    }

    private static void capture(Candidate candidate) {
        if (candidate.velocity != null || candidate.rejected) return;
        var trident = candidate.entity;
        if (trident.isRemoved() || trident.level() != world || trident.isNoPhysics() || trident.clientSideReturnTridentTickCount > 0) {
            candidate.rejected = true;
            return;
        }
        Vec3 velocity = trident.getDeltaMovement();
        double speedSquared = velocity.lengthSqr();
        if (!Double.isFinite(speedSquared)) candidate.rejected = true;
        else if (speedSquared >= .25) {
            candidate.velocity = velocity;
            candidate.position = trident.position();
        }
    }

    private static boolean verify(Candidate candidate) {
        var trident = candidate.entity;
        var entry = candidate.entry;
        if (tick <= candidate.queued) return false;
        if (tick - candidate.queued > 3 || trident.level() != world
                || states.get(entry.player.getUUID()) != entry || !entry.validSession
                || candidate.session != entry.session || trident.getOwner() != entry.player) return true;
        // START 在碰撞前保留初速度；END 再核对本轮换物/取消，贴墙投掷也不会漏掉。
        capture(candidate);
        if (candidate.rejected) return true;
        if (candidate.velocity == null) return false;
        Vec3 velocity = candidate.velocity;
        double speedSquared = velocity.lengthSqr();
        Vec3 outward = candidate.position.subtract(candidate.eye);
        if (outward.lengthSqr() > .25
                && outward.dot(velocity) < -.25 * Math.sqrt(outward.lengthSqr() * speedSquared)) return true;
        entry.evidence++;
        entry.validSession = false;
        return true;
    }

    private static void updateWorld(ClientLevel next) {
        if (world != next) { clear(); world = next; }
    }
    private static void clear() {
        states.clear(); pending.clear(); seen.clear(); world = null; tick = 0;
    }
}
