package dev.kusyaka.elections_mod.world;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AiVoteMathTest {
    @Test void disabledAiUsesOnlyPlayerBallots() {
        double[] result = AiVoteMath.supportShares(new double[]{0.8, 0.2}, false, List.of(1, 1, 0));
        assertArrayEquals(new double[]{1.0 / 3.0, 2.0 / 3.0}, result, 1.0e-9);
    }
    @Test void disabledAiHasNoSimulatedSupportWithoutHumanVotes() {
        assertArrayEquals(new double[]{0.0, 0.0}, AiVoteMath.supportShares(new double[]{0.6, 0.4}, false, List.of()), 1.0e-9);
    }
    @Test void enabledAiPreservesAnElectorateAndAddsHumanBallots() {
        double[] result = AiVoteMath.supportShares(new double[]{0.5, 0.5}, true, List.of(0));
        assertEquals(1.0, result[0] + result[1], 1.0e-9);
        assertTrue(result[0] > result[1]);
    }
}
