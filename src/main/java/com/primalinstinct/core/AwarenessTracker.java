package com.primalinstinct.core;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class AwarenessTracker {
    private final Map<UUID, Float> progress = new HashMap<>();

    public void tick(Player player, List<ThreatCandidate> candidates, EncounterManager encounters) {
        if (candidates.isEmpty()) {
            progress.clear();
            return;
        }

        Set<UUID> currentIds = new HashSet<>();
        for (ThreatCandidate candidate : candidates) {
            currentIds.add(candidate.id());
        }

        Iterator<UUID> iterator = progress.keySet().iterator();
        while (iterator.hasNext()) {
            UUID id = iterator.next();
            if (!currentIds.contains(id) || encounters.isRecognized(id)) {
                iterator.remove();
            }
        }

        for (ThreatCandidate candidate : candidates) {
            if (encounters.isRecognized(candidate.id())) {
                continue;
            }

            VisualClarity.Result visual = VisualClarity.evaluate(player, candidate);
            float current = progress.getOrDefault(candidate.id(), 0.0F);

            if (visual.lineOfSight() && visual.viewDot() > 0.72D) {
                double alignment = Mth.clamp((visual.viewDot() - 0.72D) / 0.28D, 0.0D, 1.0D);
                float gain = (float) ((0.015D + visual.clarity() * 0.145D) * (0.22D + alignment * 0.78D));
                current = (float) Math.min(visual.maxProgress(), current + gain);

                if (visual.maxProgress() >= 0.995D && current >= 0.995D) {
                    encounters.markRecognized(candidate.id());
                    progress.remove(candidate.id());
                    continue;
                }
            } else {
                current = Math.max(0.0F, current - 0.0018F);
            }

            if (current <= 0.0F) {
                progress.remove(candidate.id());
            } else {
                progress.put(candidate.id(), current);
            }
        }

        // This cache stores gaze progress only. EncounterManager retains recognized IDs.
        if (!encounters.hasUnrecognizedThreats(candidates)) {
            progress.clear();
        }
    }

    public float getProgress(UUID id) {
        return progress.getOrDefault(id, 0.0F);
    }

    public int trackedCount() {
        return progress.size();
    }

    public void clear() {
        progress.clear();
    }
}
