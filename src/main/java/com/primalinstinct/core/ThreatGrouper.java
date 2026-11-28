package com.primalinstinct.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public final class ThreatGrouper {
    private static final double GROUP_DISTANCE = 14.0D;

    private ThreatGrouper() {
    }

    public static List<ThreatGroup> group(List<ThreatCandidate> candidates) {
        boolean[] visited = new boolean[candidates.size()];
        List<ThreatGroup> groups = new ArrayList<>();

        for (int start = 0; start < candidates.size(); start++) {
            if (visited[start]) {
                continue;
            }

            List<ThreatCandidate> members = new ArrayList<>();
            ArrayDeque<Integer> pending = new ArrayDeque<>();
            pending.add(start);
            visited[start] = true;

            while (!pending.isEmpty()) {
                int index = pending.removeFirst();
                ThreatCandidate current = candidates.get(index);
                members.add(current);

                for (int other = 0; other < candidates.size(); other++) {
                    if (visited[other]) {
                        continue;
                    }
                    ThreatCandidate candidate = candidates.get(other);
                    if (current.entity().distanceTo(candidate.entity()) <= GROUP_DISTANCE) {
                        visited[other] = true;
                        pending.addLast(other);
                    }
                }
            }

            groups.add(new ThreatGroup(members));
        }

        return List.copyOf(groups);
    }
}
