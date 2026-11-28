package com.primalinstinct.thought;

import com.primalinstinct.core.ThreatCandidate;
import com.primalinstinct.core.ThreatGroup;
import com.primalinstinct.core.ThreatScale;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.HashSet;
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
        }
        if (nearest.isRushing()) {
            tags.add("rushing");
        }
        if (nearest.entity().getY() > player.getY() + 3.0D) {
            tags.add("above");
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
        if (level.getBiome(playerPos).is(BiomeTags.IS_FOREST)) {
            tags.add("forest");
        }

        int light = level.getMaxLocalRawBrightness(nearest.entity().blockPosition());
        if (player.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION)) {
            light = 15;
        }
        if (player.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)) {
            tags.add("blind");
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
}
