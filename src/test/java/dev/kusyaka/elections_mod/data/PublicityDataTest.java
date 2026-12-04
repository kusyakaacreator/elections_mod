package dev.kusyaka.elections_mod.data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PublicityDataTest {
    @Test
    void containsFiftyDailyAndThirtyCampaignActions() {
        assertEquals(50, PublicityData.size(false));
        assertEquals(30, PublicityData.size(true));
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
        assertThrows(IndexOutOfBoundsException.class, () -> PublicityData.get(false, 50));
        assertThrows(IndexOutOfBoundsException.class, () -> PublicityData.get(true, 30));
        assertThrows(IndexOutOfBoundsException.class, () -> PublicityData.get(false, -1));
    }
}
