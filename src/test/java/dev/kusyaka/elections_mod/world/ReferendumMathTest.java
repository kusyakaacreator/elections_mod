package dev.kusyaka.elections_mod.world;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReferendumMathTest {
    @Test void governmentBonusIsCappedAtTwentyPoints() {
        assertEquals(70, ReferendumMath.governmentShare(50, 20));
        assertEquals(70, ReferendumMath.governmentShare(50, 100));
    }
    @Test void invalidInputsAreClamped() {
        assertEquals(0, ReferendumMath.governmentShare(-40, -3));
        assertEquals(100, ReferendumMath.governmentShare(120, 20));
    }
    @Test void separatistsWinOnlyBelowHalf() {
        assertTrue(ReferendumMath.separatistsWin(49, 0));
        assertFalse(ReferendumMath.separatistsWin(50, 0));
        assertFalse(ReferendumMath.separatistsWin(45, 5));
    }

    @Test void countsLocalResidentsAndOtherCitizensEqually() {
        assertEquals(60, ReferendumMath.mixElectorates(70, 50));
        assertEquals(50, ReferendumMath.mixElectorates(30, 70));
    }

    @Test void playersCanInfluenceEitherSideOfTheReferendum() {
        assertEquals(55, ReferendumMath.governmentShare(50, 10, 5));
        assertEquals(40, ReferendumMath.governmentShare(50, 0, 10));
        assertTrue(ReferendumMath.separatistsWin(50, 0, 10));
        assertFalse(ReferendumMath.separatistsWin(50, 10, 0));
    }
}
