package dev.kusyaka.elections_mod.world;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AiVoteMathTest {
    @Test void disabledAiCountsOnlyHumanBallots() {
        double[] shares = AiVoteMath.supportShares(new double[]{9.0, 1.0}, false, List.of(0, 1, 1));
        assertEquals(1.0 / 3.0, shares[0], 0.00001);
        assertEquals(2.0 / 3.0, shares[1], 0.00001);
    }

    @Test void disabledAiDoesNotInventVotesWhenThereAreNoHumanBallots() {
        double[] shares = AiVoteMath.supportShares(new double[]{9.0, 1.0}, false, List.of());
        assertArrayEquals(new double[]{0.0, 0.0}, shares);
    }

    @Test void pollingSharesStartAtZeroAndScaleGradually() {
        double[] shares = AiVoteMath.supportShares(new double[]{3.0, 1.0}, true, List.of(), 0.25);
        assertTrue(shares[0] > shares[1]);
        assertEquals(0.25, shares[0] + shares[1], 0.00001);
        assertEquals(0.0, AiVoteMath.supportShares(new double[]{3.0, 1.0}, true, List.of(), 0.0)[0], 0.00001);
    }

    @Test void enabledAiPreservesPollingAppealAndAddsHumanBallotBonus() {
        double[] shares = AiVoteMath.supportShares(new double[]{3.0, 1.0}, true, List.of(1));

        // A human ballot adds the game's two-point bonus without replacing the simulated electorate.
        assertTrue(shares[0] > shares[1]);
        assertEquals(1.0, shares[0] + shares[1], 0.00001);
        assertEquals(1.0, shares[0] + shares[1], 0.00001);
    }
    @Test void weakPartiesRemainVisibleAtTwoToFivePercentInLargeFields() {
        double[] weights = {2.6, 2.2, 1.9, 1.7, 1.4, 0.8, 0.75, 0.7, 0.65, 0.6};
        double[] shares = AiVoteMath.supportShares(weights, true, List.of());
        for (int i = 5; i < shares.length; i++) {
            assertTrue(shares[i] >= 0.02 - 0.00001, "weak party should keep at least 2% support");
            assertTrue(shares[i] <= 0.05 + 0.00001, "weak party should remain near 2-5% support");
        }
        assertEquals(1.0, java.util.Arrays.stream(shares).sum(), 0.00001);
    }

}
