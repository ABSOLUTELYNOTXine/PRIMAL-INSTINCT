package com.primalinstinct.core;

import com.primalinstinct.config.InstinctConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ThreatClassifier {
    private ThreatClassifier() {
    }

    public static ThreatCandidate classify(LivingEntity entity, Player player) {
        if (entity == player || !entity.isAlive() || entity.isRemoved()) {
            return null;
        }

        String entityTypeId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        if (InstinctConfig.IGNORED_ENTITY_TYPES.get().contains(entityTypeId)) {
            return null;
        }

        if (entity instanceof TamableAnimal tamable && tamable.isTame()) {
            return null;
        }

        if (entity.isAlliedTo(player)) {
            return null;
        }

        boolean targetingPlayer = entity instanceof Mob mob && mob.getTarget() == player;
        boolean activelyAggressive = entity instanceof Mob mob && mob.isAggressive();
        boolean explicitlyIncluded = InstinctConfig.ADDITIONAL_THREAT_ENTITY_TYPES.get().contains(entityTypeId);
        boolean hostile = entity instanceof Enemy || targetingPlayer || activelyAggressive || explicitlyIncluded;
        if (!hostile) {
            return null;
        }

        AABB bounds = entity.getBoundingBox();
        double width = Math.max(0.0D, bounds.getXsize());
        double depth = Math.max(0.0D, bounds.getZsize());
        double height = Math.max(0.0D, bounds.getYsize());
        Vec3 movement = entity.getDeltaMovement();

        return new ThreatCandidate(
                entity,
                entity.getUUID(),
                distanceToBounds(player.position(), bounds),
                width,
                depth,
                height,
                ThreatScale.fromBounds(width, depth, height),
                targetingPlayer,
                movement.horizontalDistance()
        );
    }

    private static double distanceToBounds(Vec3 point, AABB bounds) {
        double x = clamp(point.x, bounds.minX, bounds.maxX);
        double y = clamp(point.y, bounds.minY, bounds.maxY);
        double z = clamp(point.z, bounds.minZ, bounds.maxZ);
        return point.distanceTo(new Vec3(x, y, z));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
