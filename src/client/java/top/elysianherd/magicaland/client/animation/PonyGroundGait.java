package top.elysianherd.magicaland.client.animation;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public final class PonyGroundGait {
    private static final ResourceLocation SPEED = ResourceLocation.withDefaultNamespace("effect.speed");
    private static final ResourceLocation SLOWNESS = ResourceLocation.withDefaultNamespace("effect.slowness");
    private static final double ITEM_USE = .2, SPRINT = 1.3;
    private static final double SHORT_STRIDE = .2, MEDIUM_STRIDE = .6, SLOWED_BACKWARD = .4;

    private PonyGroundGait() {}

    public static String select(Player player) {
        double speed = walkSpeed(player);
        if (speed <= 0) return "idle";
        if (player.zza < 0) return "backward_walk";

        boolean tired = !player.isCreative() && !player.isSpectator() && player.getFoodData().getFoodLevel() <= 6;
        if (speed <= .30) return tired ? "slow_walk_earsdown" : "slow_walk";
        if (speed <= .60) return tired ? "slowed_walk_earsdown" : "slowed_walk";
        if (player.isSprinting()) return "run";
        if (tired) return "weary_walk";
        if (player.zza == 0 && player.xxa != 0)
            return player.xxa > 0 ? "walk_left" : "walk_right";
        return "walk";
    }

    // 只看缓慢本身的倍率。缓慢 II 为 70%，III 为 55%，取两者之间的阈值。
    public static String playbackClip(String action, LivingEntity player) {
        if (!"backward_walk".equals(action) || player == null) return action;
        var movement = player.getAttribute(Attributes.MOVEMENT_SPEED);
        return movement != null && modifier(movement, SLOWNESS) <= .60
                ? "slowed_backward_walk" : action;
    }

    // 每段动作按原速播放时对应的地速，以普通步行为 1。
    static double referenceSpeed(String action) {
        if (action == null) return 0;
        return switch (action) {
            case "slow_walk", "slow_walk_earsdown" -> SHORT_STRIDE;
            case "slowed_walk", "slowed_walk_earsdown" -> MEDIUM_STRIDE;
            case "slowed_backward_walk" -> SLOWED_BACKWARD;
            case "walk", "walk_left", "walk_right", "weary_walk", "backward_walk" -> 1;
            case "run" -> SPRINT;
            default -> 0;
        };
    }

    static double walkSpeed(LivingEntity player) {
        // 远端玩家也能读到这两个同步的移速修饰符。
        var movement = player.getAttribute(Attributes.MOVEMENT_SPEED);
        double effects = movement == null ? 1 : modifier(movement, SPEED)
                * modifier(movement, SLOWNESS);
        return Math.max(0, effects) * (player.isUsingItem() ? ITEM_USE : 1) * (player.isSprinting() ? SPRINT : 1);
    }

    private static double modifier(AttributeInstance movement, ResourceLocation effect) {
        var active = movement.getModifier(effect);
        return active == null ? 1 : 1 + active.amount();
    }
}
