package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForgeMod;
import top.elysianherd.magicaland.client.ClientEvents;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;
import top.elysianherd.magicaland.animation.FoodReaction;
import top.elysianherd.magicaland.client.emote.EmoteClient;

public final class ClientReactions {
    public record Frame(String face, float leftX, float leftY, float leftScale,
                        float rightX, float rightY, float rightScale) {}

    private static final Map<AbstractClientPlayer, ReactionMotion> STATES = new WeakHashMap<>();

    private ClientReactions() {}

    public static void register() {
        ClientEvents.onDisconnect(client -> STATES.clear());
        ClientEvents.onTick(client -> {
            if (client.isPaused()) return;
            STATES.entrySet().removeIf(entry -> {
                var player = entry.getKey();
                if (player.level() != client.level || player.isRemoved() || !player.isAlive() || player.isSpectator())
                    return true;
                var motion = entry.getValue();
                if (motion.localFood) {
                    var poison = player.getEffect(MobEffects.POISON);
                    motion.health(player.tickCount, player.getHealth(), poison != null && poison.getAmplifier() == 1);
                }
                motion.update(player.tickCount, player.onGround(), player.getY() - player.yo);
                return motion.finished(player.tickCount);
            });
        });
    }

    public static void receive(Minecraft client, FoodReaction.Event event) {
        if (client.level != null && client.level.getEntity(event.entityId()) instanceof AbstractClientPlayer player)
            state(player).receive(event.reaction(), player.tickCount);
    }

    private static ReactionMotion state(AbstractClientPlayer player) {
        return STATES.computeIfAbsent(player, p -> new ReactionMotion());
    }

    // 没有食物事件通道时，仅为食用者配对原版伤害与扣血。
    public static void consume(AbstractClientPlayer player) {
        if (player != Minecraft.getInstance().player || !player.isUsingItem()
                || ClientNetworkHandler.canSend(FoodReaction.Event.TYPE)) return;
        var stack = player.getUseItem();
        if (stack.is(Items.PUFFERFISH)) state(player).swallow(true, player.tickCount, player.getHealth());
        if (stack.is(Items.ROTTEN_FLESH)) state(player).swallow(false, player.tickCount, player.getHealth());
    }

    public static void damage(AbstractClientPlayer player, DamageSource source) {
        if (source == null) return;
        var previous = STATES.get(player);
        if ((source.is(NeoForgeMod.POISON_DAMAGE) || source.is(DamageTypes.MAGIC))
                && source.getEntity() == null && source.getDirectEntity() == null
                && previous != null && previous.poison(player.tickCount)) return;
        if (previous != null) previous.interrupt();
        if (!PonyFlightVisuals.eligible(player) || PonyFlightVisuals.flying(player) || player.onClimbable()
                || player.isInLava() || source.is(DamageTypeTags.NO_IMPACT) || source.is(DamageTypes.THORNS)) return;
        var attacker = source.getEntity();
        var origin = attacker == null ? source.getSourcePosition() : attacker.position();
        if (origin == null && !source.is(DamageTypeTags.IS_EXPLOSION) && !source.is(DamageTypeTags.IS_PROJECTILE))
            return;
        double dx = origin == null ? 0 : origin.x - player.getX();
        double dz = origin == null ? 0 : origin.z - player.getZ();
        float yaw = PonyDirectionalGait.bodyYaw(player, 1, player.yBodyRot);
        state(player).impact(player.tickCount, yaw, dx, dz, player.onGround());
    }

    public static void velocity(AbstractClientPlayer player, double x, double z) {
        var motion = STATES.get(player);
        if (motion != null) motion.velocity(player.tickCount, x, z);
    }

    public static boolean handlesDamage(AbstractClientPlayer player) {
        var motion = STATES.get(player);
        return motion != null && motion.handlesDamage(player.tickCount);
    }

    static boolean knockedBack(AbstractClientPlayer player) {
        var motion = STATES.get(player);
        return motion != null && motion.knockedBack(player.tickCount);
    }

    static float knockbackYaw(AbstractClientPlayer player) {
        var motion = STATES.get(player);
        return motion == null ? Float.NaN : motion.knockbackYaw(player.tickCount);
    }

    public static boolean active(AbstractClientPlayer player) {
        var motion = STATES.get(player);
        return motion != null && motion.active(player.tickCount);
    }

    public static boolean flash(AbstractClientPlayer player, float partial) {
        var motion = STATES.get(player);
        return motion != null && motion.flash(player.tickCount + (double) partial);
    }

    static ReactionMotion.Sample sample(AbstractClientPlayer player, float partial) {
        var motion = STATES.get(player);
        if (motion == null || !motion.active(player.tickCount) || !player.isAlive() || player.isSpectator()
                || player.isSleeping() || !EmoteClient.action(player).isEmpty()
                || ClientAirMotion.attacked(player)) return null;
        return motion.sample(player.tickCount + (double) partial);
    }

    public static Frame frame(AbstractClientPlayer player, float partial) {
        var sample = sample(player, partial);
        return sample == null || !"auto".equals(EmoteClient.expression(player)) ? null : sample.eyes();
    }

    public static float viewWeight(AbstractClientPlayer player, float partial) {
        var sample = sample(player, partial);
        if (sample == null) return 1;
        float recoil = sample.hit() ? sample.weight() : .55f * sample.weight();
        float hiccup = sample.beat() == 0 ? 0 : ReactionMotion.ramp(sample.hiccup(), 0, .07)
                * (1 - ReactionMotion.ramp(sample.hiccup(), .14, .48));
        return 1 - Math.max(recoil, hiccup);
    }
}
