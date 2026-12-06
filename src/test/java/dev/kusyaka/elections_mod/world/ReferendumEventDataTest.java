package dev.kusyaka.elections_mod.world;

import dev.kusyaka.elections_mod.data.PoliticalData;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class ReferendumEventDataTest {
    @Test void montenegroReferendumIsMandatoryOnHistoricalDate() {
        var event = ReferendumEventData.forNation(PoliticalData.Nation.YUGOSLAVIA).stream()
                .filter(e -> e.regionId().equals("montenegro")).findFirst().orElseThrow();
        assertTrue(event.mandatory());
        assertEquals(LocalDate.of(2006, 5, 21), event.date());
    }
    @Test void optionalHistoricalEventsKeepOnePercentRoll() {
        var event = ReferendumEventData.forNation(PoliticalData.Nation.RUSSIA).stream()
                .filter(e -> e.regionId().equals("dagestan")).findFirst().orElseThrow();
        assertFalse(event.mandatory());
        assertFalse(ReferendumEventData.roll(bound -> 1));
        assertTrue(ReferendumEventData.roll(bound -> 0));
    }
}
