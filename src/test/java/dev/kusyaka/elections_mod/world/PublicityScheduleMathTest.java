package dev.kusyaka.elections_mod.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PublicityScheduleMathTest {
    @Test
    void promisesOpenWithinSixtyDaysOrWhileAnElectionIsActive() {
        assertFalse(PublicityScheduleMath.electionWindowOpen(61, false));
        assertTrue(PublicityScheduleMath.electionWindowOpen(60, false));
        assertTrue(PublicityScheduleMath.electionWindowOpen(120, true));
        assertEquals(1, PublicityScheduleMath.daysUntilElectionWindow(61, false));
        assertEquals(0, PublicityScheduleMath.daysUntilElectionWindow(120, true));
    }

    @Test
    void initiativesHaveAFullOneHundredTwentyDayCooldown() {
        assertEquals(120, PublicityScheduleMath.cooldownRemaining(0, 120));
        assertEquals(1, PublicityScheduleMath.cooldownRemaining(119, 120));
        assertEquals(0, PublicityScheduleMath.cooldownRemaining(120, 120));
        assertTrue(PublicityScheduleMath.cooldownExpired(Long.MAX_VALUE, 120));
    }
}
