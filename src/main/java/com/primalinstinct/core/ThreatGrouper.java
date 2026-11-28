package com.primalinstinct.core;

import net.minecraft.world.phys.AABB;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public final class ThreatGrouper {
    private static final double GROUP_DISTANCE = 14.0D;
    private static final double GROUP_DISTANCE_SQR = GROUP_DISTANCE * GROUP_DISTANCE;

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
                    if (boundsDistanceSqr(current.entity().getBoundingBox(), candidate.entity().getBoundingBox())
                            <= GROUP_DISTANCE_SQR) {
                        visited[other] = true;
                        pending.addLast(other);
                    }
                }
            }

            groups.add(new ThreatGroup(members));
        }

        return List.copyOf(groups);
    }

    private static double boundsDistanceSqr(AABB first, AABB second) {
        double dx = axisGap(first.minX, first.maxX, second.minX, second.maxX);
        double dy = axisGap(first.minY, first.maxY, second.minY, second.maxY);
        double dz = axisGap(first.minZ, first.maxZ, second.minZ, second.maxZ);
        return dx * dx + dy * dy + dz * dz;
    }

    private static double axisGap(double firstMin, double firstMax, double secondMin, double secondMax) {
        if (firstMax < secondMin) {
            return secondMin - firstMax;
        }
        if (secondMax < firstMin) {
            return firstMin - secondMax;
        }
        return 0.0D;
    }
}
