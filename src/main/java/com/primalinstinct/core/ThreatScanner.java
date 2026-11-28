package com.primalinstinct.core;

import com.primalinstinct.config.InstinctConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ThreatScanner {
    private ThreatScanner() {
    }

    public static List<ThreatCandidate> scan(Level level, Player player) {
        double radius = effectiveRadius(player);
        AABB searchBounds = player.getBoundingBox().inflate(radius);
        List<LivingEntity> nearby = level.getEntitiesOfClass(
                LivingEntity.class,
                searchBounds,
                entity -> entity != player && entity.isAlive() && !entity.isRemoved()
        );

        List<ThreatCandidate> threats = new ArrayList<>();
        for (LivingEntity entity : nearby) {
            if (!isSurfaceEntity(level, entity)) {
                continue;
            }

            ThreatCandidate candidate = ThreatClassifier.classify(entity, player);
            if (candidate == null || candidate.distance() > radius) {
                continue;
            }
            threats.add(candidate);
        }

        threats.sort(Comparator.comparingDouble(ThreatCandidate::distance));
        return List.copyOf(threats);
    }

    public static double effectiveRadius(Player player) {
        double radius = InstinctConfig.BASE_RADIUS.get();
        if (player.isCrouching()) {
            radius += InstinctConfig.SNEAK_RADIUS_BONUS.get();
        }
        if (player.isSprinting()) {
            radius -= InstinctConfig.SPRINT_RADIUS_PENALTY.get();
        }
        return Math.max(8.0D, radius);
    }

    private static boolean isSurfaceEntity(Level level, LivingEntity entity) {
        BlockPos position = entity.blockPosition();
        int surfaceY = level.getHeight(
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                position.getX(),
                position.getZ()
        );

        // Use the full bounds: a tall surface creature can have its feet below the terrain height
        // while a large part of its body is still at or above the surface.
        return entity.getBoundingBox().maxY >= surfaceY - 2;
    }
}
