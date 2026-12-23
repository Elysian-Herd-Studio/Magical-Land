package top.elysianherd.magicaland.client.render;

import com.google.common.collect.MapMaker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

import java.util.Map;

public final class PonyPlacementCue {
    record Pose(InteractionHand hand, float age) {
        static final Pose NONE = new Pose(null, 6);
    }

    private record Start(InteractionHand hand, int tick) {}
    private record Pending(BlockPos pos, BlockState before, Item main, Item off, int tick) {}

    private static final Map<AbstractClientPlayer, Start> starts = new MapMaker().weakKeys().makeMap();
    private static final Map<AbstractClientPlayer, Pending> pending = new MapMaker().weakKeys().makeMap();

    private PonyPlacementCue() {}

    public static void placed(AbstractClientPlayer player, InteractionHand hand) {
        starts.put(player, new Start(hand, player.tickCount));
    }

    // 原版放置声没有玩家 ID。先记住两手物品，再核对挥手和落点，兼顾放完最后一块的情况。
    public static void hear(ClientLevel world, ClientboundSoundPacket packet) {
        if (world == null || packet.getSource() != SoundSource.BLOCKS) return;
        BlockPos pos = BlockPos.containing(packet.getX(), packet.getY(), packet.getZ());
        var center = pos.getCenter();
        var local = Minecraft.getInstance().player;
        var sound = packet.getSound().value();
        for (var player : world.players()) {
            if (player == local || !player.isAlive() || player.isSpectator()) continue;
            var eye = player.getEyePosition();
            if (eye.distanceToSqr(center) > 36) continue;
            Item main = matching(player.getMainHandItem().getItem(), sound);
            Item off = matching(player.getOffhandItem().getItem(), sound);
            if (main == null && off == null) continue;
            if (new AABB(pos).inflate(.45).clip(eye, eye.add(player.getLookAngle().scale(6))).isEmpty()) continue;
            pending.put(player, new Pending(pos, world.getBlockState(pos), main, off, player.tickCount));
        }
    }

    private static Item matching(Item item, SoundEvent sound) {
        return item instanceof BlockItem block
                && block.getBlock().defaultBlockState().getSoundType().getPlaceSound().getLocation().equals(sound.getLocation()) ? item : null;
    }

    static Pose sample(AbstractClientPlayer player, double tick) {
        if (player == null || !Double.isFinite(tick)) return Pose.NONE;
        var hint = pending.get(player);
        if (hint != null) {
            if (player.tickCount - hint.tick > 2) {
                pending.remove(player);
            } else if (player.swinging && player.swingTime <= 2 && player.swingingArm != null) {
                var now = player.level().getBlockState(hint.pos);
                var item = player.swingingArm == InteractionHand.MAIN_HAND ? hint.main : hint.off;
                if (now != hint.before && !now.isAir() && now.getBlock().asItem() == item) {
                    pending.remove(player);
                    placed(player, player.swingingArm);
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
