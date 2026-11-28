package com.primalinstinct.core;

import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;

public record ThreatCandidate(
        LivingEntity entity,
        UUID id,
        double distance,
        double horizontalWidth,
        double horizontalDepth,
        double height,
        ThreatScale scale,
        boolean targetingPlayer,
        double movementSpeed
) {
    public boolean isRushing() {
        return targetingPlayer && movementSpeed >= 0.20D;
    }
}
