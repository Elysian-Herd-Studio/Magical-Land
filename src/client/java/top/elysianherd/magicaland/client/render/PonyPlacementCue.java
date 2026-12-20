package top.elysianherd.magicaland.client.render;

import com.google.common.collect.MapMaker;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.Map;

public final class PonyPlacementCue {
    record Pose(Hand hand, float age) {
        static final Pose NONE = new Pose(null, 6);
    }

    private record Start(Hand hand, int tick) {}
    private record Pending(BlockPos pos, BlockState before, Item main, Item off, int tick) {}

    private static final Map<AbstractClientPlayerEntity, Start> starts = new MapMaker().weakKeys().makeMap();
    private static final Map<AbstractClientPlayerEntity, Pending> pending = new MapMaker().weakKeys().makeMap();

    private PonyPlacementCue() {}

    public static void placed(AbstractClientPlayerEntity player, Hand hand) {
        starts.put(player, new Start(hand, player.age));
    }

    // 原版放置声没有玩家 ID。先记住两手物品，再核对挥手和落点，兼顾放完最后一块的情况。
    public static void hear(ClientWorld world, PlaySoundS2CPacket packet) {
        if (world == null || packet.getCategory() != SoundCategory.BLOCKS) return;
        BlockPos pos = BlockPos.ofFloored(packet.getX(), packet.getY(), packet.getZ());
        var center = pos.toCenterPos();
        var local = MinecraftClient.getInstance().player;
        var sound = packet.getSound().value();
        for (var player : world.getPlayers()) {
            if (player == local || !player.isAlive() || player.isSpectator()) continue;
            var eye = player.getEyePos();
            if (eye.squaredDistanceTo(center) > 36) continue;
            Item main = matching(player.getMainHandStack().getItem(), sound);
            Item off = matching(player.getOffHandStack().getItem(), sound);
            if (main == null && off == null) continue;
            if (new Box(pos).expand(.45).raycast(eye, eye.add(player.getRotationVector().multiply(6))).isEmpty()) continue;
            pending.put(player, new Pending(pos, world.getBlockState(pos), main, off, player.age));
        }
    }

    private static Item matching(Item item, SoundEvent sound) {
        return item instanceof BlockItem block
                && block.getBlock().getDefaultState().getSoundGroup().getPlaceSound().getId().equals(sound.getId()) ? item : null;
    }

    static Pose sample(AbstractClientPlayerEntity player, double tick) {
        if (player == null || !Double.isFinite(tick)) return Pose.NONE;
        var hint = pending.get(player);
        if (hint != null) {
            if (player.age - hint.tick > 2) {
                pending.remove(player);
            } else if (player.handSwinging && player.handSwingTicks <= 2 && player.preferredHand != null) {
                var now = player.getWorld().getBlockState(hint.pos);
                var item = player.preferredHand == Hand.MAIN_HAND ? hint.main : hint.off;
                if (now != hint.before && !now.isAir() && now.getBlock().asItem() == item) {
                    pending.remove(player);
                    placed(player, player.preferredHand);
                }
            }
        }
        var start = starts.get(player);
        if (start == null) return Pose.NONE;
        float age = (float) (tick - start.tick);
        if (age >= 0 && age < 6) return new Pose(start.hand, age);
        starts.remove(player);
        return Pose.NONE;
    }
}
