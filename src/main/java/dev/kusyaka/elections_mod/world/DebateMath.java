package dev.kusyaka.elections_mod.world;

/** Deterministic public-opinion scoring for a one-on-one, three-round debate. */
public final class DebateMath {
    public static final int ROUND_COUNT = 3;
    public static final int ROUND_TICKS = 20 * 60;
    /** Each one-minute round contains two opponent questions and two player counter-questions. */
    public static final int QUESTIONS_PER_ROUND = 2;
    /** One answer action and one counter-question action for every opponent question. */
    public static final int STEPS_PER_QUESTION = 2;
    public static final int STEPS_PER_ROUND = QUESTIONS_PER_ROUND * STEPS_PER_QUESTION;
    public static final int TOTAL_STEPS = ROUND_COUNT * STEPS_PER_ROUND;
    public static final int DURATION_TICKS = ROUND_COUNT * ROUND_TICKS;
    public static final int STEP_TICKS = ROUND_TICKS / STEPS_PER_ROUND;
    public static final int MAX_SCORE = TOTAL_STEPS * 2;

    private DebateMath() {}

    /** Correct answer: 2 points; relevant but incomplete: 1; evasive: 0. */
    public static int answerScore(int choice, int preferredChoice) {
        if (choice < 0 || choice > 2 || preferredChoice < 0 || preferredChoice > 2) return 0;
        if (choice == preferredChoice) return 2;
        return choice == (preferredChoice + 1) % 3 ? 1 : 0;
    }

    /** Counter-questions use the same relevance scale but are scored independently. */
    public static int counterQuestionScore(int choice, int preferredQuestion) {
        return answerScore(choice, preferredQuestion);
    }

    /** Each good answer or question moves viewers from the sole opponent to the player. */
    public static int audienceShift(int score, boolean counterQuestion) {
        if (score >= 2) return counterQuestion ? 3 : 4;
        if (score == 1) return 1;
        return -2;
    }

    /** How sharply the opponent can rebut a spoken answer; stronger answers reduce the rebuttal. */
    public static int opponentAnswerReaction(int opponentRating, int answerScore, int round) {
        int rating = Math.max(0, Math.min(100, opponentRating));
        int base = rating >= 75 ? 2 : rating >= 40 ? 1 : 0;
        int situational = Math.floorMod(rating + round * 2, 4) == 0 ? 1 : 0;
        return Math.max(0, Math.min(2, base + situational - (answerScore >= 2 ? 2 : answerScore == 1 ? 1 : 0)));
    }

    /** The opponent's response quality depends on their rating and how strong the player's question was. */
    public static int opponentReplyQuality(int opponentRating, int questionScore, int round) {
        int rating = Math.max(0, Math.min(100, opponentRating));
        int baseline = rating >= 70 ? 2 : rating >= 35 ? 1 : 0;
        int situational = Math.floorMod(rating + Math.max(0, round), 3) == 0 ? 1 : 0;
        return Math.max(0, Math.min(2, baseline + situational - (questionScore >= 2 ? 1 : 0)));
    }

    public static int botReplyAudienceShift(int replyQuality) {
        return switch (replyQuality) {
            case 2 -> -2; // the opponent gives a persuasive answer
            case 1 -> 0;
            default -> 2; // the opponent evades the question
        };
    }

    public static int missedTurnAudienceShift(boolean counterQuestion) {
        return counterQuestion ? -1 : -2;
    }

    public static int clampPlayerSupport(int value) { return Math.max(10, Math.min(90, value)); }
    public static int clampOpponentSupport(int value) { return Math.max(10, Math.min(90, value)); }

    /** Stronger opponents require a better, but always attainable, performance. */
    public static int opponentTarget(int opponentRating) {
        int rating = Math.max(0, Math.min(100, opponentRating));
        return 8 + Math.round(rating * 0.06f);
    }

    public static boolean playerWins(int playerScore, int target) {
        return playerScore >= Math.max(1, Math.min(MAX_SCORE, target));
    }
}
