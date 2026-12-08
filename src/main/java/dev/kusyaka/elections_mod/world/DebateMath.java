package dev.kusyaka.elections_mod.world;

/** Pure scoring rules for the four timed debate rounds. */
public final class DebateMath {
    public static final int DURATION_TICKS = 20 * 60 * 2;
    public static final int ROUND_TICKS = DURATION_TICKS / 4;
    private DebateMath() {}

    /** Best answer is worth two points, a partially persuasive answer one, and a weak answer zero. */
    public static int answerScore(int choice, int preferredChoice) {
        if (choice < 0 || choice > 2 || preferredChoice < 0 || preferredChoice > 2) return 0;
        if (choice == preferredChoice) return 2;
        return choice == (preferredChoice + 1) % 3 ? 1 : 0;
    }

    /** Stronger opponents set a higher, but still attainable, debate target. */
    public static int opponentTarget(int opponentRating) {
        int rating = Math.max(0, Math.min(100, opponentRating));
        return Math.max(3, Math.min(7, 3 + Math.round(rating / 25.0f)));
    }

    public static boolean playerWins(int playerScore, int target) {
        return playerScore >= Math.max(1, Math.min(8, target));
    }
}
