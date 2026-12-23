package top.elysianherd.magicaland.idle;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class IdleConditions {
    private IdleConditions() {}

    public static boolean night(Level level) {
        long time = Math.floorMod(level.getDayTime(), 24000L);
        return !level.dimensionType().hasFixedTime() && time >= 13000 && time < 23000;
    }

    public static boolean inRain(Player player) {
        return player.level().isRaining() && !player.isInWater() && !player.isInLava()
                && player.level().isRainingAt(net.minecraft.core.BlockPos.containing(player.getEyePosition()));
    }

    public static boolean standing(Player player) {
        return player.onGround() && player.isAlive() && !player.isRemoved() && !player.isSpectator()
                && !player.isCrouching() && !player.isShiftKeyDown() && !player.isSprinting()
                && !player.isPassenger() && !player.isSleeping() && !player.getAbilities().flying
                && !player.isFallFlying() && !player.isAutoSpinAttack() && !player.onClimbable()
                && !player.isInWater() && !player.isInLava() && !player.isSwimming()
                && !player.swinging && !player.isUsingItem() && player.hurtTime == 0;
    }
}
