package dev.kusyaka.elections_mod.world;

import org.junit.jupiter.api.Test;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class ElectionIncidentMathTest {
    @Test
    void candidateIncidentChanceIsAboutOneAndAHalfPercentPerElection() {
        Random random = new Random(7401L);
        int incidents = 0;
        int trials = 200_000;
        for (int i = 0; i < trials; i++) if (ElectionIncidentMath.shouldTrigger(random)) incidents++;
        double rate = incidents / (double) trials;
        assertTrue(rate > 0.014 && rate < 0.016, "incident rate was " + rate);
    }

    @Test
    void oneIncidentCanTargetAtMostOneCandidate() {
        Random random = new Random(11L);
        int selected = ElectionIncidentMath.chooseCandidateIndex(7, random);
        assertTrue(selected >= 0 && selected < 7);
        assertEquals(-1, ElectionIncidentMath.chooseCandidateIndex(0, random));
    }
}
