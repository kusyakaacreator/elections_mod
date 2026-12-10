package dev.kusyaka.elections_mod.world;

import org.junit.jupiter.api.Test;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class PartyRatingMathTest {
    @Test
    void ratingsRemainInsideZeroToOneHundred() {
        assertEquals(0, PartyRatingMath.apply(1, -5));
        assertEquals(100, PartyRatingMath.apply(99, 5));
        assertEquals(47, PartyRatingMath.apply(50, -3));
    }

    @Test
    void everyPartyCanGainOrLoseRatingAcrossDifferentPoliticalCycles() {
        boolean sawRise = false;
        boolean sawFall = false;
        Random random = new Random(7404L);
        for (int i = 0; i < 500; i++) {
            int change = PartyRatingMath.monthlyChange(i % 2 == 0, random);
            sawRise |= change > 0;
            sawFall |= change < 0;
        }
        assertTrue(sawRise);
        assertTrue(sawFall);
    }
}
