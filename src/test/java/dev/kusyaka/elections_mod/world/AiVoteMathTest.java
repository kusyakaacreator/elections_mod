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
    @Test void enabledAiStillUsesPollingAppealAndThenHumanBallots() {
        double[] shares = AiVoteMath.supportShares(new double[]{3.0, 1.0}, true, List.of(1));
        assertTrue(shares[1] > shares[0]);
        assertEquals(1.0, shares[0] + shares[1], 0.00001);
    }
}
