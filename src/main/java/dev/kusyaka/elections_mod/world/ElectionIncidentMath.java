package dev.kusyaka.elections_mod.world;

import java.util.Random;

/** Small country-wide chance for a candidate incident, rolled once per election. */
public final class ElectionIncidentMath {
    private ElectionIncidentMath() {}

    /** 3 of 200 outcomes = 1.5% chance per election, regardless of ballot size. */
    public static boolean shouldTrigger(Random random) {
        if (random == null) throw new IllegalArgumentException("random must not be null");
        return random.nextInt(200) < 3;
    }

    public static int chooseCandidateIndex(int candidateCount, Random random) {
        if (random == null) throw new IllegalArgumentException("random must not be null");
        if (candidateCount <= 0) return -1;
        return random.nextInt(candidateCount);
    }
}
