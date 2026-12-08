package dev.kusyaka.elections_mod.world;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DebateMathTest {
    @Test void fourRoundsFillTwoMinutes() {
        assertEquals(2400, DebateMath.DURATION_TICKS);
        assertEquals(600, DebateMath.ROUND_TICKS);
    }

    @Test void answersHaveDifferentPersuasionValues() {
        assertEquals(2, DebateMath.answerScore(1, 1));
        assertEquals(1, DebateMath.answerScore(2, 1));
        assertEquals(0, DebateMath.answerScore(0, 1));
    }

    @Test void strongerOpponentHasHigherTargetAndWinningThresholdIsAttainable() {
        assertEquals(3, DebateMath.opponentTarget(0));
        assertEquals(7, DebateMath.opponentTarget(100));
        assertTrue(DebateMath.playerWins(8, 7));
        assertFalse(DebateMath.playerWins(2, 3));
    }
}
