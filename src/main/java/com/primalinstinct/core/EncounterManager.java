package com.primalinstinct.core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class EncounterManager {
    private static final int ORDINARY_COOLDOWN = 1800;
    private static final int URGENT_COOLDOWN = 20;
    private static final int URGENT_REARM_TICKS = 60;
    private static final int URGENCY_MEMORY_TICKS = 200;
    private static final int ENCOUNTER_MEMORY_TICKS = 200;

    private final Set<UUID> recognized = new HashSet<>();
    private final Map<UUID, ThreatScale> previousScales = new HashMap<>();
    private final Map<UUID, UrgencyMemory> urgency = new HashMap<>();

    private boolean openingIssued;
    private boolean massiveEscalationIssued;
    private boolean rareReactionIssued;

    private int lastOrdinaryTick = -ORDINARY_COOLDOWN;
    private int lastUrgentTick = -URGENT_COOLDOWN;
    private int lastThreatTick = -ENCOUNTER_MEMORY_TICKS;

    public EncounterSignal update(
            List<ThreatCandidate> candidates,
            List<ThreatGroup> groups,
            ThreatMovementTracker movement,
            AwarenessTracker awareness,
            int tick
    ) {
        urgency.entrySet().removeIf(entry ->
                tick - entry.getValue().lastSeenTick > URGENCY_MEMORY_TICKS);

        // Preserve encounter and recognition memory through brief scan gaps.
        if (candidates.isEmpty()) {
            if (tick - lastThreatTick > ENCOUNTER_MEMORY_TICKS) {
                endEncounter();
            }
            return null;
        }
        lastThreatTick = tick;

        Map<UUID, ThreatScale> scales = new HashMap<>();
        for (ThreatCandidate candidate : candidates) {
            scales.put(candidate.id(), candidate.scale());
        }

        ThreatCandidate rare = candidates.stream()
                .filter(candidate -> !recognized.contains(candidate.id()))
                .filter(candidate -> candidate.specialReaction() || candidate.scale() == ThreatScale.ABSURD)
                .filter(candidate -> !rareReactionIssued)
                .findFirst()
                .orElse(null);

        if (rare != null) {
            rareReactionIssued = true;
            openingIssued = true;
            massiveEscalationIssued = true;
            lastOrdinaryTick = tick;
            markActive(candidates, movement, tick);
            previousScales.clear();
            previousScales.putAll(scales);
            return new EncounterSignal(
                    EncounterSignal.Kind.RARE_REACTION,
                    groupContaining(groups, rare.id()),
                    rare.id()
            );
        }

        ThreatCandidate urgentCandidate = freshUrgency(candidates, movement, tick);
        if (urgentCandidate != null) {
            openingIssued = true;
            lastOrdinaryTick = tick;

            if (tick - lastUrgentTick >= URGENT_COOLDOWN) {
                lastUrgentTick = tick;
                markActive(candidates, movement, tick);
                previousScales.clear();
                previousScales.putAll(scales);
                return new EncounterSignal(
                        EncounterSignal.Kind.URGENT,
                        groupContaining(groups, urgentCandidate.id()),
                        urgentCandidate.id()
                );
            }
        }

        boolean unknown = candidates.stream().anyMatch(candidate -> !recognized.contains(candidate.id()));
        if (!unknown) {
            openingIssued = false;
            massiveEscalationIssued = false;
            previousScales.clear();
            previousScales.putAll(scales);
            return null;
        }

        if (!openingIssued) {
            boolean allUnknownDirectlyFocused = candidates.stream()
                    .filter(candidate -> !recognized.contains(candidate.id()))
                    .allMatch(candidate -> awareness.isDirectlyFocused(candidate.id()));
            if (allUnknownDirectlyFocused) {
                return null;
            }

            openingIssued = true;
            previousScales.clear();
            previousScales.putAll(scales);
            if (tick - lastOrdinaryTick >= ORDINARY_COOLDOWN) {
                lastOrdinaryTick = tick;
                ThreatGroup selected = primary(groups);
                return new EncounterSignal(
                        EncounterSignal.Kind.OPENING,
                        selected,
                        selected.nearestMember().id()
                );
            }
            return null;
        }

        boolean scaleEscalation = candidates.stream()
                .filter(candidate -> !recognized.contains(candidate.id()))
                .anyMatch(candidate -> {
                    ThreatScale old = previousScales.get(candidate.id());
                    return candidate.scale().isMassiveOrLarger()
                            && (old == null || candidate.scale().rank() > old.rank());
                });

        if (scaleEscalation && !massiveEscalationIssued) {
            massiveEscalationIssued = true;
            previousScales.clear();
            previousScales.putAll(scales);
            ThreatGroup selected = groups.stream()
                    .filter(group -> group.members().stream()
                            .anyMatch(member -> member.scale().isMassiveOrLarger()))
                    .max((first, second) -> Integer.compare(
                            first.largestMember().scale().rank(),
                            second.largestMember().scale().rank()))
                    .orElse(primary(groups));
            return new EncounterSignal(
                    EncounterSignal.Kind.ESCALATION,
                    selected,
                    selected.largestMember().id()
            );
        }

        previousScales.clear();
        previousScales.putAll(scales);
        return null;
    }

    private ThreatCandidate freshUrgency(
            List<ThreatCandidate> candidates,
            ThreatMovementTracker movement,
            int tick
    ) {
        ThreatCandidate first = null;
        for (ThreatCandidate candidate : candidates) {
            boolean active = candidate.targetingPlayer() || movement.isApproaching(candidate.id());
            UrgencyMemory memory = urgency.computeIfAbsent(candidate.id(), ignored -> new UrgencyMemory());
            memory.lastSeenTick = tick;

            if (active) {
                memory.inactiveTicks = 0;
                if (!memory.issued && first == null) {
                    first = candidate;
                }
            } else if (memory.issued) {
                memory.inactiveTicks++;
                if (memory.inactiveTicks >= URGENT_REARM_TICKS) {
                    memory.issued = false;
                    memory.inactiveTicks = 0;
                }
            }
        }
        return first;
    }

    private void markActive(List<ThreatCandidate> candidates, ThreatMovementTracker movement, int tick) {
        for (ThreatCandidate candidate : candidates) {
            if (candidate.targetingPlayer() || movement.isApproaching(candidate.id())) {
                UrgencyMemory memory = urgency.computeIfAbsent(candidate.id(), ignored -> new UrgencyMemory());
                memory.issued = true;
                memory.inactiveTicks = 0;
                memory.lastSeenTick = tick;
            }
        }
    }

    private static ThreatGroup groupContaining(List<ThreatGroup> groups, UUID id) {
        return groups.stream()
                .filter(group -> group.members().stream().anyMatch(member -> member.id().equals(id)))
                .findFirst()
                .orElseGet(() -> primary(groups));
    }

    public void markRecognized(UUID id) {
        recognized.add(id);
    }

    public boolean isRecognized(UUID id) {
        return recognized.contains(id);
    }

    public void reconcileRecognition(List<ThreatCandidate> candidates) {
        if (!candidates.isEmpty() && candidates.stream().allMatch(candidate -> recognized.contains(candidate.id()))) {
            openingIssued = false;
            massiveEscalationIssued = false;
        }
    }

    public boolean hasUnrecognizedThreats(List<ThreatCandidate> candidates) {
        return candidates.stream().anyMatch(candidate -> !recognized.contains(candidate.id()));
    }

    public void reset() {
        endEncounter();
        urgency.clear();
        lastThreatTick = -ENCOUNTER_MEMORY_TICKS;
        lastOrdinaryTick = -ORDINARY_COOLDOWN;
        lastUrgentTick = -URGENT_COOLDOWN;
    }

    private void endEncounter() {
        recognized.clear();
        previousScales.clear();
        openingIssued = false;
        massiveEscalationIssued = false;
        rareReactionIssued = false;
    }

    private static ThreatGroup primary(List<ThreatGroup> groups) {
        return groups.stream().max((first, second) -> {
            ThreatScale a = first.largestMember().scale();
            ThreatScale b = second.largestMember().scale();
            if (a.isMassiveOrLarger() != b.isMassiveOrLarger()) {
                return a.isMassiveOrLarger() ? 1 : -1;
            }
            if (a.isMassiveOrLarger() && a.rank() != b.rank()) {
                return Integer.compare(a.rank(), b.rank());
            }
            if (first.isSwarm() != second.isSwarm()) {
                return first.isSwarm() ? 1 : -1;
            }
            return Double.compare(second.nearestMember().distance(), first.nearestMember().distance());
        }).orElseThrow();
    }

    private static final class UrgencyMemory {
        private boolean issued;
        private int inactiveTicks;
        private int lastSeenTick;
    }
}
