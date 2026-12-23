package top.elysianherd.magicaland.client.animation;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.DamageTypeTags;
import top.elysianherd.magicaland.animation.FoodReaction;
import top.elysianherd.magicaland.client.emote.EmoteClient;

public final class ClientReactions {
    public record Frame(String face, float leftX, float leftY, float leftScale,
                        float rightX, float rightY, float rightScale) {}

    private static final Map<AbstractClientPlayerEntity, ReactionMotion> STATES = new WeakHashMap<>();

    private ClientReactions() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(FoodReaction.CHANNEL, (client, handler, buf, sender) -> {
            int id;
            FoodReaction event;
            try {
                id = buf.readVarInt();
                event = buf.readEnumConstant(FoodReaction.class);
            } catch (RuntimeException ignored) {
                return;
            }
            client.execute(() -> {
                if (client.world == null || client.getNetworkHandler() != handler
                        || !(client.world.getEntityById(id) instanceof AbstractClientPlayerEntity player)) return;
                state(player).receive(event, player.age);
            });
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> STATES.clear());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.isPaused()) return;
            STATES.entrySet().removeIf(entry -> {
                var player = entry.getKey();
                if (player.getWorld() != client.world || player.isRemoved() || !player.isAlive() || player.isSpectator())
                    return true;
                var motion = entry.getValue();
                if (motion.localFood) {
                    var poison = player.getStatusEffect(StatusEffects.POISON);
                    motion.health(player.age, player.getHealth(), poison != null && poison.getAmplifier() == 1);
                }
                motion.update(player.age, player.isOnGround(), player.getY() - player.prevY);
                return motion.finished(player.age);
            });
        });
    }

    private static ReactionMotion state(AbstractClientPlayerEntity player) {
        return STATES.computeIfAbsent(player, p -> new ReactionMotion());
    }

    // 原版服只向食用者发送完成通知，服务端的食物事件到达后接管本次反应。
    public static void consume(AbstractClientPlayerEntity player) {
        if (player != MinecraftClient.getInstance().player || !player.isUsingItem()) return;
        var stack = player.getActiveItem();
        if (stack.isOf(Items.PUFFERFISH)) state(player).swallow(true, player.age, player.getHealth());
        if (stack.isOf(Items.ROTTEN_FLESH)) state(player).swallow(false, player.age, player.getHealth());
    }

    public static void damage(AbstractClientPlayerEntity player, DamageSource source) {
        if (source == null) return;
        var previous = STATES.get(player);
        if (source.isOf(DamageTypes.MAGIC) && source.getAttacker() == null && source.getSource() == null
                && previous != null && previous.poison(player.age)) return;
        if (previous != null) previous.interrupt();
        if (!PonyFlightVisuals.eligible(player) || PonyFlightVisuals.flying(player) || player.isClimbing()
                || player.isInLava() || source.isIn(DamageTypeTags.NO_IMPACT) || source.isOf(DamageTypes.THORNS)) return;
        var attacker = source.getAttacker();
        var origin = attacker == null ? source.getPosition() : attacker.getPos();
        if (origin == null && !source.isIn(DamageTypeTags.IS_EXPLOSION) && !source.isIn(DamageTypeTags.IS_PROJECTILE))
            return;
        double dx = origin == null ? 0 : origin.x - player.getX();
        double dz = origin == null ? 0 : origin.z - player.getZ();
        float yaw = PonyDirectionalGait.bodyYaw(player, 1, player.bodyYaw);
        state(player).impact(player.age, yaw, dx, dz, player.isOnGround());
    }

    public static void velocity(AbstractClientPlayerEntity player, double x, double z) {
        var motion = STATES.get(player);
        if (motion != null) motion.velocity(player.age, x, z);
    }

    public static boolean handlesDamage(AbstractClientPlayerEntity player) {
        var motion = STATES.get(player);
        return motion != null && motion.handlesDamage(player.age);
    }

    static boolean knockedBack(AbstractClientPlayerEntity player) {
        var motion = STATES.get(player);
        return motion != null && motion.knockedBack(player.age);
    }

    static float knockbackYaw(AbstractClientPlayerEntity player) {
        var motion = STATES.get(player);
        return motion == null ? Float.NaN : motion.knockbackYaw(player.age);
    }

    public static boolean active(AbstractClientPlayerEntity player) {
        var motion = STATES.get(player);
        return motion != null && motion.active(player.age);
    }

    public static boolean flash(AbstractClientPlayerEntity player, float partial) {
        var motion = STATES.get(player);
        return motion != null && motion.flash(player.age + (double) partial);
    }

    static ReactionMotion.Sample sample(AbstractClientPlayerEntity player, float partial) {
        var motion = STATES.get(player);
        if (motion == null || !motion.active(player.age) || !player.isAlive() || player.isSpectator()
                || player.isSleeping() || !EmoteClient.action(player).isEmpty()
                || ClientAirMotion.attacked(player)) return null;
        return motion.sample(player.age + (double) partial);
    }

    public static Frame frame(AbstractClientPlayerEntity player, float partial) {
        var sample = sample(player, partial);
        return sample == null || !"auto".equals(EmoteClient.expression(player)) ? null : sample.eyes();
    }

    public static float viewWeight(AbstractClientPlayerEntity player, float partial) {
        var sample = sample(player, partial);
        if (sample == null) return 1;
        float recoil = sample.hit() ? sample.weight() : .55f * sample.weight();
        float hiccup = sample.beat() == 0 ? 0 : ReactionMotion.ramp(sample.hiccup(), 0, .07)
                * (1 - ReactionMotion.ramp(sample.hiccup(), .14, .48));
        return 1 - Math.max(recoil, hiccup);
    }
}
