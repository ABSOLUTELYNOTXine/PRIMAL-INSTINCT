package com.primalinstinct.core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class EncounterManager {
    private final Set<UUID> recognized = new HashSet<>();
    private Map<UUID, ThreatScale> previousScales = new HashMap<>();
    private boolean openingIssued;
    private boolean massiveEscalationIssued;

    public EncounterSignal update(List<ThreatCandidate> candidates, List<ThreatGroup> groups) {
        Set<UUID> current = new HashSet<>();
        Map<UUID, ThreatScale> currentScales = new HashMap<>();
        for (ThreatCandidate candidate : candidates) {
            current.add(candidate.id());
            currentScales.put(candidate.id(), candidate.scale());
        }

        recognized.retainAll(current);
        if (current.isEmpty()) {
            reset();
            return null;
        }

        boolean hasUnknown = candidates.stream().anyMatch(candidate -> !recognized.contains(candidate.id()));
        if (!hasUnknown) {
            openingIssued = false;
            massiveEscalationIssued = false;
            previousScales = currentScales;
            return null;
        }

        if (!openingIssued) {
            openingIssued = true;
            previousScales = currentScales;
            return new EncounterSignal(EncounterSignal.Kind.OPENING, choosePrimaryGroup(groups));
        }

        boolean massiveThreatAppearedOrGrew = candidates.stream()
                .filter(candidate -> !recognized.contains(candidate.id()))
                .anyMatch(candidate -> {
                    ThreatScale previous = previousScales.get(candidate.id());
                    boolean isMassiveNow = candidate.scale().isMassiveOrLarger();
                    return isMassiveNow && (previous == null || candidate.scale().rank() > previous.rank());
                });

        if (massiveThreatAppearedOrGrew && !massiveEscalationIssued) {
            massiveEscalationIssued = true;
            previousScales = currentScales;
            ThreatGroup massiveGroup = groups.stream()
                    .filter(group -> group.members().stream().anyMatch(member -> member.scale().isMassiveOrLarger()))
                    .max((first, second) -> Integer.compare(
                            first.largestMember().scale().rank(),
                            second.largestMember().scale().rank()
                    ))
                    .orElse(choosePrimaryGroup(groups));
            return new EncounterSignal(EncounterSignal.Kind.ESCALATION, massiveGroup);
        }

        previousScales = currentScales;
        return null;
    }

    public void markRecognized(UUID id) {
        recognized.add(id);
    }

    public boolean isRecognized(UUID id) {
        return recognized.contains(id);
    }

    public void reconcileRecognition(List<ThreatCandidate> candidates) {
        if (candidates.isEmpty()) {
            return;
        }
        boolean allRecognized = candidates.stream().allMatch(candidate -> recognized.contains(candidate.id()));
        if (allRecognized) {
            openingIssued = false;
            massiveEscalationIssued = false;
        }
    }

    public boolean hasUnrecognizedThreats(List<ThreatCandidate> candidates) {
        return candidates.stream().anyMatch(candidate -> !recognized.contains(candidate.id()));
    }

    public void reset() {
        recognized.clear();
        previousScales.clear();
        openingIssued = false;
        massiveEscalationIssued = false;
    }

    private static ThreatGroup choosePrimaryGroup(List<ThreatGroup> groups) {
        return groups.stream()
                .max((first, second) -> {
                    ThreatScale firstScale = first.largestMember().scale();
                    ThreatScale secondScale = second.largestMember().scale();
                    boolean firstMassive = firstScale.isMassiveOrLarger();
                    boolean secondMassive = secondScale.isMassiveOrLarger();

                    if (firstMassive != secondMassive) {
                        return firstMassive ? 1 : -1;
                    }
                    if (firstMassive && firstScale.rank() != secondScale.rank()) {
                        return Integer.compare(firstScale.rank(), secondScale.rank());
                    }
                    if (first.isSwarm() != second.isSwarm()) {
                        return first.isSwarm() ? 1 : -1;
                    }
                    if (first.isSwarm() && firstScale.rank() != secondScale.rank()) {
                        return Integer.compare(firstScale.rank(), secondScale.rank());
                    }
                    return Double.compare(second.nearestMember().distance(), first.nearestMember().distance());
                })
                .orElseThrow();
    }
}
