package dev.kusyaka.elections_mod.world;

import java.util.ArrayList;
import java.util.List;

/** Pure support math for four-candidate autonomy elections. */
public final class AutonomyElectionMath {
    public static final int CANDIDATE_COUNT = 4;
    public static final int PLAYER_INFLUENCE_POINTS = 4;

    private AutonomyElectionMath() {}

    public static List<Integer> normalize(List<Integer> weights) {
        if (weights == null || weights.size() != CANDIDATE_COUNT) {
            throw new IllegalArgumentException("An autonomy election must have exactly four candidates");
        }
        int sum = weights.stream().mapToInt(value -> Math.max(0, value)).sum();
        if (sum <= 0) return List.of(25, 25, 25, 25);
        List<Integer> result = new ArrayList<>(CANDIDATE_COUNT);
        int assigned = 0;
        for (int i = 0; i < CANDIDATE_COUNT; i++) {
            int value = (int)Math.round(Math.max(0, weights.get(i)) * 100.0 / sum);
            result.add(value);
            assigned += value;
        }
        int correction = 100 - assigned;
        int largest = 0;
        for (int i = 1; i < result.size(); i++) if (result.get(i) > result.get(largest)) largest = i;
        result.set(largest, result.get(largest) + correction);
        return List.copyOf(result);
    }

    /** Adds a fixed endorsement bonus to one candidate and proportionally redistributes the remainder. */
    public static List<Integer> applyInfluence(List<Integer> support, int candidateIndex) {
        if (support == null || support.size() != CANDIDATE_COUNT) {
            throw new IllegalArgumentException("An autonomy election must have exactly four support values");
        }
        if (candidateIndex < 0 || candidateIndex >= CANDIDATE_COUNT) {
            throw new IllegalArgumentException("Invalid autonomy candidate index");
        }
        List<Integer> normalized = normalize(support);
        int bonus = Math.min(PLAYER_INFLUENCE_POINTS, 100 - normalized.get(candidateIndex));
        int remaining = 100 - normalized.get(candidateIndex);
        int distributable = Math.max(0, remaining - bonus);
        List<Integer> result = new ArrayList<>(CANDIDATE_COUNT);
        int assigned = 0;
        for (int i = 0; i < CANDIDATE_COUNT; i++) {
            if (i == candidateIndex) {
                result.add(normalized.get(i) + bonus);
                assigned += normalized.get(i) + bonus;
            } else {
                int value = remaining == 0 ? 0 : (int)Math.round(normalized.get(i) * distributable / (double)remaining);
                result.add(value);
                assigned += value;
            }
        }
        int correction = 100 - assigned;
        int largestOther = -1;
        for (int i = 0; i < CANDIDATE_COUNT; i++) {
            if (i != candidateIndex && (largestOther < 0 || result.get(i) > result.get(largestOther))) largestOther = i;
        }
        if (largestOther >= 0) result.set(largestOther, Math.max(0, result.get(largestOther) + correction));
        return List.copyOf(result);
    }

    public static int winnerIndex(List<Integer> support) {
        if (support == null || support.size() != CANDIDATE_COUNT) {
            throw new IllegalArgumentException("An autonomy election must have exactly four candidates");
        }
        int winner = 0;
        for (int i = 1; i < support.size(); i++) if (support.get(i) > support.get(winner)) winner = i;
        return winner;
    }
}
