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
        assertEquals(0.1875, shares[0], 0.00001);
        assertEquals(0.0625, shares[1], 0.00001);
        assertEquals(0.0, AiVoteMath.supportShares(new double[]{3.0, 1.0}, true, List.of(), 0.0)[0], 0.00001);
    }

    @Test void enabledAiPreservesPollingAppealAndAddsHumanBallotBonus() {
        double[] shares = AiVoteMath.supportShares(new double[]{3.0, 1.0}, true, List.of(1));

        // Polling starts at 75% / 25%. A human ballot adds the game's
        // 2-percentage-point bonus to the selected candidate; it does not
        // instantly override the simulated electorate.
        assertEquals(0.73, shares[0], 0.00001);
        assertEquals(0.27, shares[1], 0.00001);
        assertEquals(1.0, shares[0] + shares[1], 0.00001);
    }
}
