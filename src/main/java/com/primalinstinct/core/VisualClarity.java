package com.primalinstinct.core;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class VisualClarity {
    private VisualClarity() {
    }

    public static Result evaluate(Player player, ThreatCandidate candidate) {
        if (!player.hasLineOfSight(candidate.entity())) {
            return new Result(false, 0.0D, 0.0D, 0);
        }

        if (player.hasEffect(MobEffects.BLINDNESS)) {
            return new Result(true, 0.0D, 0.0D, 0);
        }

        Level level = player.level();
        int light = level.getMaxLocalRawBrightness(candidate.entity().blockPosition());
        boolean nightVision = player.hasEffect(MobEffects.NIGHT_VISION);
        boolean darkness = player.hasEffect(MobEffects.DARKNESS);
        if (nightVision) {
            light = 15;
        }

        double lightFactor = Math.pow(Math.max(0.0D, light / 15.0D), 0.72D);
        if (darkness && !nightVision) {
            lightFactor *= 0.45D;
        }
        if (level.isRainingAt(candidate.entity().blockPosition())) {
            lightFactor *= 0.93D;
        }
        if (level.isThundering()) {
            lightFactor *= 0.94D;
        }

        double apparentExtent = Math.max(
                Math.max(candidate.horizontalWidth(), candidate.horizontalDepth()),
                candidate.height() * 0.55D
        );
        double apparentRatio = apparentExtent / Math.max(2.0D, candidate.distance());

        double maxProgress;
        if (light <= 1 && !nightVision) {
            // Darkness can reveal a large silhouette, but should not grant full recognition.
            maxProgress = 0.42D + clamp(apparentRatio * 0.28D, 0.0D, 0.43D);
        } else if (light <= 4 && !nightVision) {
            maxProgress = 0.72D + clamp(apparentRatio * 0.12D, 0.0D, 0.18D);
        } else {
            maxProgress = 1.0D;
        }
        if (darkness && !nightVision) {
            maxProgress = Math.min(maxProgress, 0.78D);
        }

        double distanceFactor = clamp(1.0D - Math.max(0.0D, candidate.distance() - 8.0D) / 85.0D, 0.35D, 1.0D);
        double sizeFactor = clamp(0.58D + apparentExtent / Math.max(12.0D, candidate.distance() * 1.4D), 0.58D, 1.0D);
        if (candidate.scale().isMassiveOrLarger()) {
            sizeFactor = Math.max(sizeFactor, 0.88D);
        }

        double viewDot = viewDotToNearestBoundsPoint(player, candidate.entity().getBoundingBox());
        double clarity = clamp(lightFactor * distanceFactor * sizeFactor, 0.0D, 1.0D);
        return new Result(true, clarity, maxProgress, light, viewDot);
    }

    private static double viewDotToNearestBoundsPoint(Player player, AABB bounds) {
        Vec3 eye = player.getEyePosition();
        double x = clamp(eye.x, bounds.minX, bounds.maxX);
        double y = clamp(eye.y, bounds.minY, bounds.maxY);
        double z = clamp(eye.z, bounds.minZ, bounds.maxZ);
        Vec3 toTarget = new Vec3(x, y, z).subtract(eye);
        if (toTarget.lengthSqr() < 1.0E-7D) {
            return 1.0D;
        }
        return player.getLookAngle().dot(toTarget.normalize());
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public record Result(
            boolean lineOfSight,
            double clarity,
            double maxProgress,
            int blockLight,
            double viewDot
    ) {
        public Result(boolean lineOfSight, double clarity, double maxProgress, int blockLight) {
            this(lineOfSight, clarity, maxProgress, blockLight, 0.0D);
        }

        public boolean isSilhouetteOnly() {
            return maxProgress < 0.95D;
        }
    }
}
