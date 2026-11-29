package com.primalinstinct.core;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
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
    private static final Vec3 WORLD_UP = new Vec3(0.0D, 1.0D, 0.0D);
    private static final double TOTAL_SAMPLE_WEIGHT = 10.0D;
    private static final double FOV_PADDING = Math.toRadians(1.5D);

    private VisualClarity() {
    }

    public static Result evaluate(Player player, ThreatCandidate candidate) {
        Minecraft minecraft = Minecraft.getInstance();
        Camera camera = minecraft.gameRenderer.getMainCamera();
        Level level = player.level();
        Vec3 cameraPosition = camera == null ? player.getEyePosition() : camera.getPosition();
        Vec3 look = camera == null ? player.getLookAngle().normalize() : camera.getLookVector().normalize();

        Vec3 right = look.cross(WORLD_UP);
        if (right.lengthSqr() < 1.0E-6D) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            right = right.normalize();
        }
        Vec3 up = right.cross(look).normalize();

        double verticalFov = Math.toRadians(clamp(minecraft.options.fov().get(), 30.0D, 110.0D));
        double aspect = minecraft.getWindow().getWidth()
                / (double) Math.max(1, minecraft.getWindow().getHeight());
        double verticalHalfFov = verticalFov * 0.5D;
        double horizontalHalfFov = Math.atan(Math.tan(verticalHalfFov) * Math.max(0.1D, aspect));

        AABB bounds = candidate.entity().getBoundingBox();
        Vec3 center = bounds.getCenter();
        double distance = Math.max(0.1D, cameraPosition.distanceTo(center));
        double extent = Math.max(
                Math.max(bounds.getXsize(), bounds.getZsize()),
                bounds.getYsize() * 0.55D
        );
        double apparentSize = Math.toDegrees(2.0D * Math.atan2(extent * 0.5D, distance));

        Vec3[] samples = samplePoints(bounds);
        double visibleWeight = 0.0D;
        double inViewWeight = 0.0D;
        double bestViewDot = 0.0D;
        int brightestPoint = 0;

        for (int i = 0; i < samples.length; i++) {
            Vec3 point = samples[i];
            Vec3 offset = point.subtract(cameraPosition);
            if (offset.lengthSqr() < 1.0E-7D) {
                continue;
            }
            Vec3 direction = offset.normalize();
            if (!insideFrustum(direction, look, right, up, horizontalHalfFov, verticalHalfFov)) {
                continue;
            }

            double weight = i == 0 ? 2.0D : 1.0D;
            inViewWeight += weight;
            if (!hasClearBlockRay(level, player, cameraPosition, point)) {
                continue;
            }

            visibleWeight += weight;
            bestViewDot = Math.max(bestViewDot, direction.dot(look));
            brightestPoint = Math.max(
                    brightestPoint,
                    level.getMaxLocalRawBrightness(BlockPos.containing(point))
            );
        }

        Optional<Vec3> centerRayHit = bounds.contains(cameraPosition)
                ? Optional.of(center)
                : bounds.clip(
                        cameraPosition,
                        cameraPosition.add(look.scale(distance + bounds.getSize() + 1.0D))
                );
        Vec3 directPoint = centerRayHit.orElse(null);
        boolean directFocus = directPoint != null
                && hasClearBlockRay(level, player, cameraPosition, directPoint);

        if (directFocus) {
            inViewWeight = Math.max(inViewWeight, 2.0D);
            visibleWeight = Math.max(visibleWeight, 2.0D);
            bestViewDot = 1.0D;
            brightestPoint = Math.max(
                    brightestPoint,
                    level.getMaxLocalRawBrightness(BlockPos.containing(directPoint))
            );
        }

        boolean inView = inViewWeight > 0.0D;
        boolean lineOfSight = visibleWeight > 0.0D;
        boolean peripheral = lineOfSight && !directFocus;
        int blockLight = Math.max(0, brightestPoint);

        if (!lineOfSight) {
            return new Result(false, inView, false, false, 0.0D, 0.0D,
                    0.0D, apparentSize, blockLight, bestViewDot);
        }

        double visibility = clamp(visibleWeight / TOTAL_SAMPLE_WEIGHT, 0.0D, 1.0D);
        double screenCoverage = clamp(inViewWeight / TOTAL_SAMPLE_WEIGHT, 0.0D, 1.0D);
        double occlusion = clamp(visibleWeight / Math.max(0.01D, inViewWeight), 0.0D, 1.0D);

        boolean nightVision = player.hasEffect(MobEffects.NIGHT_VISION);
        boolean darkness = player.hasEffect(MobEffects.DARKNESS);
        if (nightVision) {
            blockLight = 15;
        }

        double lightFactor = Math.pow(blockLight / 15.0D, 0.72D);
        if (blockLight <= 1 && !nightVision) {
            lightFactor = Math.max(lightFactor, 0.10D);
        }
        if (darkness && !nightVision) {
            lightFactor *= 0.45D;
        }

        double distanceFactor = clamp(1.0D - Math.max(0.0D, distance - 12.0D) / 110.0D, 0.40D, 1.0D);
        double sizeFactor = clamp(apparentSize / 9.0D, 0.12D, 1.0D);
        double coverageFactor = 0.30D + screenCoverage * 0.70D;
        double clarity = clamp(lightFactor * distanceFactor * sizeFactor * coverageFactor * occlusion, 0.0D, 1.0D);

        double maxProgress;
        if (player.hasEffect(MobEffects.BLINDNESS)) {
            maxProgress = 0.0D;
        } else if (blockLight <= 1 && !nightVision) {
            maxProgress = 0.38D + clamp(apparentSize / 30.0D, 0.0D, 0.34D);
        } else if (blockLight <= 4 && !nightVision) {
            maxProgress = 0.62D + clamp(apparentSize / 38.0D, 0.0D, 0.30D);
        } else {
            maxProgress = 1.0D;
        }

        if (darkness && !nightVision) {
            maxProgress = Math.min(maxProgress, 0.76D);
        }
        if (visibility < 0.18D) {
            maxProgress = Math.min(maxProgress, 0.70D);
        }

        return new Result(
                true,
                true,
                directFocus,
                peripheral,
                visibility,
                clarity,
                maxProgress,
                apparentSize,
                blockLight,
                bestViewDot
        );
    }

    public static Vec3 cameraLookDirection(Player player) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 look = camera == null ? player.getLookAngle() : camera.getLookVector();
        return look.lengthSqr() < 1.0E-8D ? player.getLookAngle().normalize() : look.normalize();
    }

    private static Vec3[] samplePoints(AABB bounds) {
        double insetX = Math.min(0.12D, bounds.getXsize() * 0.10D);
        double insetY = Math.min(0.12D, bounds.getYsize() * 0.10D);
        double insetZ = Math.min(0.12D, bounds.getZsize() * 0.10D);
        double[] xs = {bounds.minX + insetX, bounds.maxX - insetX};
        double[] ys = {bounds.minY + insetY, bounds.maxY - insetY};
        double[] zs = {bounds.minZ + insetZ, bounds.maxZ - insetZ};

        Vec3[] points = new Vec3[9];
        points[0] = bounds.getCenter();
        int index = 1;
        for (double x : xs) {
            for (double y : ys) {
                for (double z : zs) {
                    points[index++] = new Vec3(x, y, z);
                }
            }
        }
        return points;
    }

    private static boolean insideFrustum(
            Vec3 direction,
            Vec3 look,
            Vec3 right,
            Vec3 up,
            double horizontalHalfFov,
            double verticalHalfFov
    ) {
        double forward = direction.dot(look);
        if (forward <= 0.0D) {
            return false;
        }

        double rightAmount = direction.dot(right);
        double upAmount = direction.dot(up);
        double horizontalAngle = Math.atan2(Math.abs(rightAmount), forward);
        double verticalAngle = Math.atan2(
                Math.abs(upAmount),
                Math.sqrt(forward * forward + rightAmount * rightAmount)
        );
        return horizontalAngle <= horizontalHalfFov + FOV_PADDING
                && verticalAngle <= verticalHalfFov + FOV_PADDING;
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

    public record Result(
            boolean lineOfSight,
            boolean inView,
            boolean directFocus,
            boolean peripheral,
            double visibility,
            double clarity,
            double maxProgress,
            double apparentSize,
            int blockLight,
            double viewDot
    ) {
        public boolean isSilhouetteOnly() {
            return maxProgress > 0.0D && maxProgress < 0.92D;
        }
    }
}