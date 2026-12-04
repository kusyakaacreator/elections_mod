package dev.kusyaka.elections_mod.world;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AutonomyElectionMathTest {
    @Test
    void normalizesExactlyFourCandidatesToOneHundredPercent() {
        List<Integer> result = AutonomyElectionMath.normalize(List.of(31, 29, 23, 17));
        assertEquals(4, result.size());
        assertEquals(100, result.stream().mapToInt(Integer::intValue).sum());
    }

    @Test
    void playerInfluenceIsLimitedAndKeepsTheTotalAtOneHundred() {
        List<Integer> base = List.of(30, 25, 25, 20);
        List<Integer> influenced = AutonomyElectionMath.applyInfluence(base, 1);
        assertEquals(100, influenced.stream().mapToInt(Integer::intValue).sum());
        assertTrue(influenced.get(1) > base.get(1));
        assertEquals(4, influenced.get(1) - base.get(1));
    }

    @Test
    void invalidCandidateSelectionIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> AutonomyElectionMath.applyInfluence(List.of(25, 25, 25, 25), 4));
        assertThrows(IllegalArgumentException.class,
                () -> AutonomyElectionMath.normalize(List.of(50, 50)));
    }

    @Test
    void winnerIsTheCandidateWithTheHighestSupport() {
        assertEquals(2, AutonomyElectionMath.winnerIndex(List.of(20, 24, 36, 20)));
    }
}
