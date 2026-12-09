package dev.kusyaka.elections_mod.world;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DebateMathTest {
    @Test void debateHasThreeThreeMinuteRoundsAndTwentyFourAlternatingSteps() {
        assertEquals(10_800, DebateMath.DURATION_TICKS); // nine minutes overall
        assertEquals(3_600, DebateMath.ROUND_TICKS); // three minutes per round
        assertEquals(450, DebateMath.STEP_TICKS); // eight speaker turns per round
        assertEquals(24, DebateMath.TOTAL_STEPS);
        assertEquals(8, DebateMath.STEPS_PER_ROUND);
    }

    @Test void answersAndCounterQuestionsAffectAudienceSupport() {
        assertEquals(2, DebateMath.answerScore(1, 1));
        assertEquals(1, DebateMath.answerScore(2, 1));
        assertEquals(0, DebateMath.answerScore(0, 1));
        assertEquals(4, DebateMath.audienceShift(1, 1, false));
        assertEquals(3, DebateMath.audienceShift(1, 1, true));
        assertEquals(-2, DebateMath.audienceShift(0, 1, false));
    }

    @Test void audienceSupportHasSafeBounds() {
        assertEquals(10, DebateMath.clampPlayerSupport(-100));
        assertEquals(85, DebateMath.clampPlayerSupport(200));
        assertEquals(0, DebateMath.clampOpponentSupport(-100));
        assertEquals(85, DebateMath.clampOpponentSupport(200));
    }

    @Test void strongerOppositionHasHigherTargetAndWinningThresholdIsAttainable() {
        assertEquals(18, DebateMath.opponentTarget(0));
        assertEquals(33, DebateMath.opponentTarget(100));
        assertTrue(DebateMath.playerWins(48, 33));
        assertFalse(DebateMath.playerWins(2, 18));
    }
}
