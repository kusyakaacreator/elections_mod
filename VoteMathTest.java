package dev.kusyaka.elections_mod.world;

public final class VoteMathTest {
    public static void main(String[] args) {
        double[] partial = {0.05, 0.05, 0.05};
        VoteMath.applyVote(partial, 1);
        assertNear(partial[1], 0.07);
        assertNear(partial[0], 0.05);

        double[] full = {0.40, 0.35, 0.25};
        VoteMath.applyVote(full, 1);
        assertNear(full[1], 0.37);
        assertNear(full[0] + full[1] + full[2], 1.0);
        if (full[0] < 0 || full[2] < 0) throw new AssertionError("Negative share");

        double[] capped = {0.99, 0.01};
        VoteMath.applyVote(capped, 0);
        assertNear(capped[0], 1.0);
        assertNear(capped[1], 0);
    }

    private static void assertNear(double actual, double expected) {
        if (Math.abs(actual - expected) > 1e-9) {
            throw new AssertionError("Expected " + expected + " but was " + actual);
        }
    }
}
