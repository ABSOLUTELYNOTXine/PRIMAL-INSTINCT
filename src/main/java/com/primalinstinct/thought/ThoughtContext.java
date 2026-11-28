package com.primalinstinct.thought;

import com.primalinstinct.core.ThreatCandidate;
import com.primalinstinct.core.ThreatGroup;
import com.primalinstinct.core.ThreatScale;
import com.primalinstinct.core.VisualClarity;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ThoughtContext {
    private ThoughtContext() {
    }

    public static Set<String> build(Level level, Player player, ThreatGroup group) {
        Set<String> tags = new HashSet<>();
        ThreatCandidate nearest = group.nearestMember();
        ThreatCandidate largest = group.largestMember();
        BlockPos playerPos = player.blockPosition();

        tags.add(group.isSwarm() ? "swarm" : "single");
        if (group.size() >= 5) {
            tags.add("crowded");
        }
        if (group.isSwarm() && isSurrounded(player, group.members())) {
            tags.add("surrounded");
        }
        if (largest.scale().isMassiveOrLarger()) {
            tags.add("massive");
        }
        if (largest.scale() == ThreatScale.COLOSSAL) {
            tags.add("colossal");
        } else if (largest.scale() == ThreatScale.TITANIC) {
            tags.add("titanic");
        } else if (largest.scale() == ThreatScale.LARGE) {
            tags.add("large");
        }

        double distance = nearest.distance();
        if (distance >= 30.0D) {
            tags.add("far");
        } else if (distance >= 15.0D) {
            tags.add("medium");
        } else if (distance >= 8.0D) {
            tags.add("close");
        } else {
            tags.add("critical");
            tags.add("close");
        }

        if (nearest.targetingPlayer()) {
            tags.add("hunting");
            if (!nearest.isRushing()) {
                tags.add("stalking");
            }
        }
        if (nearest.isRushing()) {
            tags.add("rushing");
        }

        Vec3 towardPlayer = player.position().subtract(nearest.entity().position());
        Vec3 movement = nearest.entity().getDeltaMovement();
        if (movement.horizontalDistance() > 0.04D && towardPlayer.horizontalDistance() > 0.001D) {
            double movementAlignment = movement.normalize().dot(towardPlayer.normalize());
            if (movementAlignment > 0.25D) {
                tags.add("approaching");
            }
        }

        if (nearest.entity().getY() > player.getY() + 3.0D) {
            tags.add("above");
        } else if (nearest.entity().getY() < player.getY() - 3.0D) {
            tags.add("below");
        }

        double dx = nearest.entity().getX() - player.getX();
        double dz = nearest.entity().getZ() - player.getZ();
        double horizontalLength = Math.sqrt(dx * dx + dz * dz);
        if (horizontalLength > 0.001D) {
            double facing = player.getLookAngle().x * (dx / horizontalLength)
                    + player.getLookAngle().z * (dz / horizontalLength);
            if (facing < -0.15D) {
                tags.add("behind");
            }
        }

        if (level.isNight()) {
            tags.add("night");
        } else {
            tags.add("day");
        }
        if (level.isRainingAt(playerPos)) {
            tags.add("rain");
        }
        if (level.isThundering()) {
            tags.add("storm");
            tags.add("thunder");
        }

        var biome = level.getBiome(playerPos);
        if (biome.is(BiomeTags.IS_FOREST)) {
            tags.add("forest");
        }
        if (biome.is(Tags.Biomes.IS_PLAINS)) {
            tags.add("open");
        }
        if (biome.is(Tags.Biomes.IS_SNOWY)) {
            tags.add("snowy");
        }
        if (biome.is(Tags.Biomes.IS_SWAMP)) {
            tags.add("swamp");
        }
        if (biome.is(Tags.Biomes.IS_DESERT)) {
            tags.add("desert");
        }

        VisualClarity.Result visual = VisualClarity.evaluate(player, nearest);
        int light = visual.blockLight();
        if (player.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION)) {
            light = 15;
        }
        if (player.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)) {
            tags.add("blind");
            tags.add("uncertain");
        } else if (!visual.lineOfSight()) {
            tags.add("occluded");
            tags.add("uncertain");
        } else if (light <= 1) {
            tags.add("dark");
            tags.add("silhouette");
            tags.add("uncertain");
        } else if (light <= 5) {
            tags.add("dim");
            tags.add("uncertain");
        } else {
            tags.add("clear_view");
        }

        if (player.getHealth() <= player.getMaxHealth() * 0.35F) {
            tags.add("vulnerable");
        }
        if (player.isSprinting()) {
            tags.add("sprinting");
        }
        if (player.isCrouching()) {
            tags.add("sneaking");
        }
        if (group.size() == 1) {
            tags.add("isolated");
        }

        return Set.copyOf(tags);
    }

    private static boolean isSurrounded(Player player, List<ThreatCandidate> members) {
        if (members.size() < 3) {
            return false;
        }

        List<Double> angles = new ArrayList<>();
        for (ThreatCandidate member : members) {
            double dx = member.entity().getX() - player.getX();
            double dz = member.entity().getZ() - player.getZ();
            if (dx * dx + dz * dz > 0.001D) {
                angles.add(Math.atan2(dz, dx));
            }
        }
        if (angles.size() < 3) {
            return false;
        }

        Collections.sort(angles);
        double largestGap = 0.0D;
        for (int index = 0; index < angles.size(); index++) {
            double current = angles.get(index);
            double next = index == angles.size() - 1
                    ? angles.get(0) + Math.PI * 2.0D
                    : angles.get(index + 1);
            largestGap = Math.max(largestGap, next - current);
        }

        double angularCoverage = Math.PI * 2.0D - largestGap;
        return angularCoverage >= Math.toRadians(210.0D);
    }
}
