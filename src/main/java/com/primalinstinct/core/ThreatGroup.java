package com.primalinstinct.core;

import java.util.List;

public record ThreatGroup(List<ThreatCandidate> members) {
    public ThreatGroup {
        members = List.copyOf(members);
    }

    public int size() {
        return members.size();
    }

    public ThreatCandidate largestMember() {
        return members.stream()
                .max((first, second) -> Integer.compare(first.scale().rank(), second.scale().rank()))
                .orElseThrow();
    }

    public ThreatCandidate nearestMember() {
        return members.stream()
                .min((first, second) -> Double.compare(first.distance(), second.distance()))
                .orElseThrow();
    }

    public boolean isSwarm() {
        return size() >= 3;
    }
}
