package com.primalinstinct.core;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class EncounterManager {
    private final Set<UUID> recognized = new HashSet<>();
    private Set<UUID> present = new HashSet<>();
    private boolean openingIssued;
    private boolean massiveEscalationIssued;

    public EncounterSignal update(List<ThreatCandidate> candidates, List<ThreatGroup> groups) {
        Set<UUID> current = new HashSet<>();
        for (ThreatCandidate candidate : candidates) {
            current.add(candidate.id());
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
            present = current;
            return null;
        }

        if (!openingIssued) {
            openingIssued = true;
            present = current;
            return new EncounterSignal(EncounterSignal.Kind.OPENING, choosePrimaryGroup(groups));
        }

        boolean newMassiveThreat = candidates.stream()
                .filter(candidate -> !present.contains(candidate.id()))
                .filter(candidate -> !recognized.contains(candidate.id()))
                .anyMatch(candidate -> candidate.scale().isMassiveOrLarger());

        if (newMassiveThreat && !massiveEscalationIssued) {
            massiveEscalationIssued = true;
            present = current;
            ThreatGroup massiveGroup = groups.stream()
                    .filter(group -> group.members().stream().anyMatch(member -> member.scale().isMassiveOrLarger()))
                    .max((first, second) -> Integer.compare(
                            first.largestMember().scale().rank(),
                            second.largestMember().scale().rank()
                    ))
                    .orElse(choosePrimaryGroup(groups));
            return new EncounterSignal(EncounterSignal.Kind.ESCALATION, massiveGroup);
        }

        present = current;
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
        present.clear();
        openingIssued = false;
        massiveEscalationIssued = false;
    }

    private static ThreatGroup choosePrimaryGroup(List<ThreatGroup> groups) {
        return groups.stream()
                .max((first, second) -> {
                    int firstRank = first.largestMember().scale().rank();
                    int secondRank = second.largestMember().scale().rank();
                    if (firstRank != secondRank) {
                        return Integer.compare(firstRank, secondRank);
                    }
                    if (first.isSwarm() != second.isSwarm()) {
                        return first.isSwarm() ? 1 : -1;
                    }
                    return Double.compare(second.nearestMember().distance(), first.nearestMember().distance());
                })
                .orElseThrow();
    }
}
