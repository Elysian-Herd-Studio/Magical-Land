package top.elysianherd.magicaland.gaze;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class GazeTargeting {
    private static final TagKey<EntityType<?>> HOSTILE = tag("gaze_hostile");
    private static final TagKey<EntityType<?>> NEUTRAL = tag("gaze_neutral");
    private static final TagKey<EntityType<?>> FRIENDLY = tag("gaze_friendly");
    private static final Set<EntityType<?>> BUILTIN_NEUTRAL = Set.of(EntityType.PIGLIN, EntityType.GOAT,
            EntityType.LLAMA, EntityType.TRADER_LLAMA, EntityType.PANDA, EntityType.DOLPHIN);

    private GazeTargeting() {}

    private static TagKey<EntityType<?>> tag(String name) {
        return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("magicaland", name));
    }

    public static boolean eligible(Player viewer, LivingEntity target) {
        return eligibleWithoutRay(viewer, target) && clearSight(viewer, target);
    }

    private static boolean eligibleWithoutRay(Player viewer, LivingEntity target) {
        if (target == viewer || target.level() != viewer.level() || !target.isAlive()
                || target.isRemoved() || target.isSpectator() || target.isInvisible() || target.isInvisibleTo(viewer)
                || !(target instanceof Mob || target instanceof Player)) return false;
        Vec3 delta = target.position().subtract(viewer.position());
        return GazePolicy.inView(delta.x, delta.y, delta.z, viewer.getYHeadRot());
    }

    private static boolean clearSight(Player viewer, LivingEntity target) {
        Vec3 start = viewer.getEyePosition();
        Vec3 end = target.getEyePosition();
        if (viewer.level().clip(new ClipContext(start, end, ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE, viewer)).getType() != HitResult.Type.MISS) return false;
        for (var blocker : viewer.level().getEntities(viewer, new AABB(start, end).inflate(0.001),
                entity -> entity != target && entity instanceof LivingEntity && !entity.isSpectator()
                        && !entity.isRemoved() && !entity.isInvisible() && !entity.isInvisibleTo(viewer))) {
            if (blocker.getBoundingBox().contains(start) || blocker.getBoundingBox().clip(start, end).isPresent()) return false;
        }
        return true;
    }

    public static int priority(Player viewer, LivingEntity target) {
        boolean recent = viewer.getLastHurtByMob() == target
                && GazePolicy.recentAttack(viewer.tickCount, viewer.getLastHurtByMobTimestamp());
        boolean attacking = false;
        if (!viewer.level().isClientSide && target instanceof Mob mob) {
            attacking = mob.getTarget() == viewer;
            var brainTarget = mob.getBrain().getMemoryInternal(MemoryModuleType.ATTACK_TARGET);
            attacking |= brainTarget != null && brainTarget.orElse(null) == viewer;
        }
        if (!viewer.level().isClientSide && target instanceof NeutralMob angry) attacking |= angry.isAngryAt(viewer);
        EntityType<?> type = target.getType();
        boolean neutral = type.is(NEUTRAL) || BUILTIN_NEUTRAL.contains(type) || target instanceof NeutralMob;
        boolean hostile = attacking || type.is(HOSTILE)
                || (!type.is(FRIENDLY) && !neutral && target instanceof Enemy);
        return GazePolicy.priority(recent, hostile, target instanceof Player, !type.is(FRIENDLY) && neutral);
    }

    public static LivingEntity select(Player viewer, UUID current) {
        if (!viewer.isAlive() || viewer.isSpectator() || viewer.isSleeping()) return null;
        var candidates = new ArrayList<GazePolicy.Candidate>();
        var entities = new HashMap<UUID, LivingEntity>();
        for (LivingEntity entity : viewer.level().getEntitiesOfClass(LivingEntity.class,
                viewer.getBoundingBox().inflate(GazePolicy.RANGE), target -> eligibleWithoutRay(viewer, target))) {
            candidates.add(new GazePolicy.Candidate(entity.getUUID(), priority(viewer, entity), viewer.distanceToSqr(entity)));
            entities.put(entity.getUUID(), entity);
        }
        return entities.get(GazePolicy.selectVisible(candidates, current, id -> clearSight(viewer, entities.get(id))));
    }
}
