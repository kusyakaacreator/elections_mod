package dev.kusyaka.elections_mod.world;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DebateMathTest {
    @Test void debateLastsThreeMinutesTotalWithThreeOneMinuteRounds() {
        assertEquals(3_600, DebateMath.DURATION_TICKS);
        assertEquals(1_200, DebateMath.ROUND_TICKS);
        assertEquals(300, DebateMath.STEP_TICKS);
        assertEquals(12, DebateMath.TOTAL_STEPS);
        assertEquals(2, DebateMath.QUESTIONS_PER_ROUND);
        assertEquals(2, DebateMath.STEPS_PER_QUESTION);
        assertEquals(4, DebateMath.STEPS_PER_ROUND);
        assertEquals(24, DebateMath.MAX_SCORE);
    }

    @Test void answersAndCounterQuestionsAreScoredSeparately() {
        assertEquals(2, DebateMath.answerScore(1, 1));
        assertEquals(1, DebateMath.answerScore(2, 1));
        assertEquals(0, DebateMath.answerScore(0, 1));
        assertEquals(2, DebateMath.counterQuestionScore(2, 2));
        assertEquals(1, DebateMath.counterQuestionScore(0, 2));
        assertEquals(0, DebateMath.counterQuestionScore(1, 2));
    }

    @Test void audienceMovesForAnswersQuestionsAndOpponentReplies() {
        assertEquals(4, DebateMath.audienceShift(2, false));
        assertEquals(3, DebateMath.audienceShift(2, true));
        assertEquals(1, DebateMath.audienceShift(1, false));
        assertEquals(-2, DebateMath.audienceShift(0, false));
        assertEquals(-2, DebateMath.botReplyAudienceShift(2));
        assertEquals(0, DebateMath.botReplyAudienceShift(1));
        assertEquals(2, DebateMath.botReplyAudienceShift(0));
    }

    @Test void opponentReactionChangesWithTheQualityOfThePlayerAnswer() {
        int strongAnswerReaction = DebateMath.opponentAnswerReaction(90, 2, 0);
        int evasiveAnswerReaction = DebateMath.opponentAnswerReaction(90, 0, 0);
        assertTrue(strongAnswerReaction < evasiveAnswerReaction);
    }

    @Test void aStrongQuestionCanExposeAnEvasiveOpponent() {
        assertTrue(DebateMath.opponentReplyQuality(15, 2, 0) < DebateMath.opponentReplyQuality(90, 0, 0));
    }

    @Test void supportAndWinningThresholdHaveSafeBounds() {
        assertEquals(10, DebateMath.clampPlayerSupport(-100));
        assertEquals(90, DebateMath.clampPlayerSupport(200));
        assertEquals(10, DebateMath.clampOpponentSupport(-100));
        assertEquals(90, DebateMath.clampOpponentSupport(200));
        assertEquals(8, DebateMath.opponentTarget(0));
        assertEquals(14, DebateMath.opponentTarget(100));
        assertTrue(DebateMath.playerWins(24, 14));
        assertFalse(DebateMath.playerWins(2, 8));
    }
}
