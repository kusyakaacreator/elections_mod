package dev.kusyaka.elections_mod.world;

/** Deterministic public-opinion scoring for a three-way, three-round debate. */
public final class DebateMath {
    public static final int DURATION_TICKS = 20 * 60 * 3 * 3;
    public static final int ROUND_COUNT = 3;
    public static final int ROUND_TICKS = 20 * 60 * 3;
    /** O1 Q1, player counter-question, O2 Q1, counter, O1 Q2, counter, O2 Q2, counter. */
    public static final int STEPS_PER_ROUND = 8;
    public static final int TOTAL_STEPS = ROUND_COUNT * STEPS_PER_ROUND;
    public static final int STEP_TICKS = ROUND_TICKS / STEPS_PER_ROUND;

    private DebateMath() {}

    /** Correct answer: 2 points; relevant but incomplete answer: 1; evasive answer: 0. */
    public static int answerScore(int choice, int preferredChoice) {
        if (choice < 0 || choice > 2 || preferredChoice < 0 || preferredChoice > 2) return 0;
        if (choice == preferredChoice) return 2;
        return choice == (preferredChoice + 1) % 3 ? 1 : 0;
    }

    /** Each response changes audience opinion between the player and the addressed opponent. */
    public static int audienceShift(int choice, int preferredChoice, boolean counterQuestion) {
        int score = answerScore(choice, preferredChoice);
        if (score == 2) return counterQuestion ? 3 : 4;
        if (score == 1) return 1;
        return -2;
    }

    public static int clampPlayerSupport(int value) { return Math.max(10, Math.min(85, value)); }
    public static int clampOpponentSupport(int value) { return Math.max(0, Math.min(85, value)); }

    /** A stronger combined opposition requires a stronger performance to win the debate. */
    public static int opponentTarget(int opponentRating) {
        int rating = Math.max(0, Math.min(100, opponentRating));
        return 18 + Math.round(rating / 100.0f * 15.0f);
    }

    public static boolean playerWins(int playerScore, int target) {
        return playerScore >= Math.max(1, Math.min(48, target));
    }
}
