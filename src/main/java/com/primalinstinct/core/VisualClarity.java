package com.primalinstinct.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class VisualClarity {
    private VisualClarity() {
    }

    public static Result evaluate(Player player, ThreatCandidate candidate) {
        Level level = player.level();
        Focus focus = findFocus(player, level, candidate.entity().getBoundingBox());
        int light = level.getMaxLocalRawBrightness(BlockPos.containing(focus.point()));

        if (!focus.lineOfSight()) {
            return new Result(false, 0.0D, 0.0D, light, focus.viewDot());
        }

        if (player.hasEffect(MobEffects.BLINDNESS)) {
            return new Result(true, 0.0D, 0.0D, light, focus.viewDot());
        }

        boolean nightVision = player.hasEffect(MobEffects.NIGHT_VISION);
        boolean darkness = player.hasEffect(MobEffects.DARKNESS);
        if (nightVision) {
            light = 15;
        }

        double lightFactor = Math.pow(Math.max(0.0D, light / 15.0D), 0.72D);
        if (darkness && !nightVision) {
            lightFactor *= 0.45D;
        }
        if (level.isRainingAt(BlockPos.containing(focus.point()))) {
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
            maxProgress = 0.72D + clamp(apparentRatio * 0.28D, 0.0D, 0.28D);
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

        double clarity = clamp(lightFactor * distanceFactor * sizeFactor, 0.0D, 1.0D);
        return new Result(true, clarity, maxProgress, light, focus.viewDot());
    }

    private static Focus findFocus(Player player, Level level, AABB bounds) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 center = bounds.getCenter();
        double halfDiagonal = Math.sqrt(
                bounds.getXsize() * bounds.getXsize()
                        + bounds.getYsize() * bounds.getYsize()
                        + bounds.getZsize() * bounds.getZsize()
        ) * 0.5D;
        double rayLength = eye.distanceTo(center) + halfDiagonal + 1.0D;
        Vec3 rayEnd = eye.add(look.scale(Math.max(16.0D, rayLength)));

        Optional<Vec3> rayIntersection = bounds.clip(eye, rayEnd);
        if (rayIntersection.isPresent()) {
            Vec3 point = rayIntersection.get();
            return new Focus(hasClearBlockRay(level, player, eye, point), point, 1.0D);
        }

        Vec3 nearest = new Vec3(
                clamp(eye.x, bounds.minX, bounds.maxX),
                clamp(eye.y, bounds.minY, bounds.maxY),
                clamp(eye.z, bounds.minZ, bounds.maxZ)
        );
        Vec3 direction = nearest.subtract(eye);
        if (direction.lengthSqr() < 1.0E-7D) {
            nearest = center;
            direction = nearest.subtract(eye);
        }
        double viewDot = direction.lengthSqr() < 1.0E-7D ? 1.0D : look.dot(direction.normalize());
        boolean visible = hasClearBlockRay(level, player, eye, nearest);
        return new Focus(visible, nearest, viewDot);
    }

    private static boolean hasClearBlockRay(Level level, Player player, Vec3 start, Vec3 end) {
        if (start.distanceToSqr(end) < 1.0E-7D) {
            return true;
        }
        return level.clip(new ClipContext(
                start,
                end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        )).getType() == HitResult.Type.MISS;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private record Focus(boolean lineOfSight, Vec3 point, double viewDot) {
    }

    public record Result(
            boolean lineOfSight,
            double clarity,
            double maxProgress,
            int blockLight,
            double viewDot
    ) {
        public boolean isSilhouetteOnly() {
            return maxProgress < 0.95D;
        }
    }
}
