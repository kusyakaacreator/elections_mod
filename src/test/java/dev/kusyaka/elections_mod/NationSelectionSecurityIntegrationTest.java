package dev.kusyaka.elections_mod;

import dev.kusyaka.elections_mod.data.PoliticalData;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class NationSelectionSecurityIntegrationTest {
    @Test
    void breakawayNationsCannotBeSelectedBeforeIndependence() {
        assertFalse(PoliticalData.isSelectableNation(PoliticalData.Nation.CRIMEA, false, Set.of()));
        assertFalse(PoliticalData.isSelectableNation(PoliticalData.Nation.GAGAUZIA, false, Set.of()));
        assertFalse(PoliticalData.isSelectableNation(PoliticalData.Nation.VOJVODINA, false, Set.of()));
    }

    @Test
    void onlyTheUnlockedBreakawayNationCanBeSelected() {
        Set<String> independent = Set.of("crimea", "vojvodina");
        assertTrue(PoliticalData.isSelectableNation(PoliticalData.Nation.CRIMEA, false, independent));
        assertTrue(PoliticalData.isSelectableNation(PoliticalData.Nation.VOJVODINA, false, independent));
        assertFalse(PoliticalData.isSelectableNation(PoliticalData.Nation.GAGAUZIA, false, independent));
    }

    @Test
    void yugoslaviaHistoricalPickerRulesRemainConsistent() {
        assertTrue(PoliticalData.isSelectableNation(PoliticalData.Nation.YUGOSLAVIA, false, Set.of()));
        assertFalse(PoliticalData.isSelectableNation(PoliticalData.Nation.SERBIA, false, Set.of()));
        assertTrue(PoliticalData.isSelectableNation(PoliticalData.Nation.SERBIA, true, Set.of()));
        assertFalse(PoliticalData.isSelectableNation(PoliticalData.Nation.YUGOSLAVIA, true, Set.of()));
    }
}
