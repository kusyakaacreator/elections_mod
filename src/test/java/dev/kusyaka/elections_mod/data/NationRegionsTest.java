package dev.kusyaka.elections_mod.data;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class NationRegionsTest {
    @Test
    void everySelectableNationHasARegion() {
        for (PoliticalData.Nation nation : PoliticalData.selectableNations(true, Set.of("crimea", "gagauzia", "vojvodina"))) {
            assertNotNull(NationRegions.forNation(nation), "No region for " + nation);
            assertFalse(NationRegions.forNation(nation).key().isBlank());
        }
    }

    @Test
    void newCountriesAreAssignedToExpectedRegions() {
        assertEquals(NationRegions.Region.NORTH_AMERICA, NationRegions.forNation(PoliticalData.Nation.MEXICO));
        assertEquals(NationRegions.Region.SOUTH_AMERICA, NationRegions.forNation(PoliticalData.Nation.CHILE));
        assertEquals(NationRegions.Region.CARIBBEAN, NationRegions.forNation(PoliticalData.Nation.HAITI));
        assertEquals(NationRegions.Region.ASIA, NationRegions.forNation(PoliticalData.Nation.JAPAN));
        assertEquals(NationRegions.Region.AUTONOMIES, NationRegions.forNation(PoliticalData.Nation.CRIMEA));
    }
}
