package com.primalinstinct.thought;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public final class ThoughtSelector {
    private static final int HISTORY_LIMIT = 10;
    private final Deque<String> recentIds = new ArrayDeque<>();

    public ThoughtDefinition choose(ThoughtDatabase database, Set<String> context, String kind) {
        List<RankedThought> matching = rank(database.all(), context, kind);
        if (matching.isEmpty()) {
            matching = rank(database.all(), context, "opening");
        }
        if (matching.isEmpty()) {
            return null;
        }

        Set<String> history = new HashSet<>(recentIds);
        List<RankedThought> fresh = matching.stream()
                .filter(candidate -> !history.contains(candidate.thought().id))
                .toList();
        if (!fresh.isEmpty()) {
            matching = fresh;
        }

        int bestScore = matching.stream().mapToInt(RankedThought::score).max().orElse(0);
        List<RankedThought> best = matching.stream()
                .filter(candidate -> candidate.score() >= bestScore - 2)
                .toList();

        int totalWeight = best.stream().mapToInt(candidate -> Math.max(1, candidate.thought().weight)).sum();
        int roll = ThreadLocalRandom.current().nextInt(Math.max(1, totalWeight));
        ThoughtDefinition selected = best.get(0).thought();
        for (RankedThought candidate : best) {
            roll -= Math.max(1, candidate.thought().weight);
            if (roll < 0) {
                selected = candidate.thought();
                break;
            }
        }

        if (selected.id != null && !selected.id.isBlank()) {
            recentIds.addLast(selected.id);
            while (recentIds.size() > HISTORY_LIMIT) {
                recentIds.removeFirst();
            }
        }
        return selected;
    }

    private List<RankedThought> rank(List<ThoughtDefinition> definitions, Set<String> context, String kind) {
        List<RankedThought> result = new ArrayList<>();
        for (ThoughtDefinition thought : definitions) {
            if (thought.kind != null && !thought.kind.equals(kind)) {
                continue;
            }
            if (thought.forbids != null && thought.forbids.stream().anyMatch(context::contains)) {
                continue;
            }

            List<String> requires = thought.requires == null ? List.of() : thought.requires;
            if (!context.containsAll(requires)) {
                continue;
            }

            int score = requires.size() * 4;
            if (thought.prefers != null) {
                score += (int) thought.prefers.stream().filter(context::contains).count() * 2;
            }
            result.add(new RankedThought(thought, score));
        }

        result.sort(Comparator.comparingInt(RankedThought::score).reversed());
        return result;
    }

    public void clearHistory() {
        recentIds.clear();
    }

    private record RankedThought(ThoughtDefinition thought, int score) {
    }
}
