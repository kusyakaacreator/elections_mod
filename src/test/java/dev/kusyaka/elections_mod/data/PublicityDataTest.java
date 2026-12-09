package dev.kusyaka.elections_mod.data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PublicityDataTest {
    @Test
    void containsFiftyDailyAndThirtyCampaignActions() {
        assertEquals(74, PublicityData.size(false));
        assertEquals(30, PublicityData.size(true));
        assertEquals("daily", PublicityData.category(false, 0));
        assertEquals("promises", PublicityData.category(false, 50));
        assertEquals("initiatives", PublicityData.category(false, 62));
        assertEquals("campaign", PublicityData.category(true, 0));
    }

    @Test
    void everyActionCanHavePositiveOrNegativeImpact() {
        for (boolean campaign : new boolean[]{false, true}) {
            for (int i = 0; i < PublicityData.size(campaign); i++) {
                PublicityData.Action action = PublicityData.get(campaign, i);
                assertTrue(action.minimumChange() < 0, "Action " + i + " should allow a negative outcome");
                assertTrue(action.maximumChange() > 0, "Action " + i + " should allow a positive outcome");
                assertTrue(action.minimumChange() <= action.maximumChange());
            }
        }
    }

    @Test
    void invalidActionIndicesAreRejected() {
        assertThrows(IndexOutOfBoundsException.class, () -> PublicityData.get(false, 74));
        assertThrows(IndexOutOfBoundsException.class, () -> PublicityData.get(true, 30));
        assertThrows(IndexOutOfBoundsException.class, () -> PublicityData.get(false, -1));
    }
}
