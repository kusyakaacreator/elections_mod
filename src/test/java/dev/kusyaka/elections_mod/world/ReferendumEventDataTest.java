package dev.kusyaka.elections_mod.world;

import dev.kusyaka.elections_mod.data.PoliticalData;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class ReferendumEventDataTest {
    @Test void containsEveryRequestedHistoricalEvent() {
        assertEquals(3, ReferendumEventData.forNation(PoliticalData.Nation.RUSSIA).size());
        assertEquals(LocalDate.of(2014, 3, 1), ReferendumEventData.forNation(PoliticalData.Nation.UNITED_KINGDOM).get(0).date());
        assertTrue(ReferendumEventData.all().stream().anyMatch(e -> e.regionId().equals("ruthenia") && e.date().getYear() == 2008));
        assertEquals(11, ReferendumEventData.all().size());
    }
    @Test void chanceIsExactlyOnePercentByRandomRoll() {
        assertTrue(ReferendumEventData.roll(bound -> 0));
        assertFalse(ReferendumEventData.roll(bound -> 1));
        assertFalse(ReferendumEventData.roll(bound -> 99));
    }
}
