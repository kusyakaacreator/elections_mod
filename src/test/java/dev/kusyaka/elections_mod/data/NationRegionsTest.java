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
        for (PoliticalData.Nation nation : new PoliticalData.Nation[]{PoliticalData.Nation.BOTSWANA,
                PoliticalData.Nation.SOUTH_AFRICA, PoliticalData.Nation.TANZANIA, PoliticalData.Nation.NIGERIA,
                PoliticalData.Nation.ETHIOPIA, PoliticalData.Nation.GUINEA, PoliticalData.Nation.ZAMBIA,
                PoliticalData.Nation.BENIN, PoliticalData.Nation.NIGER, PoliticalData.Nation.CHAD,
                PoliticalData.Nation.GAMBIA, PoliticalData.Nation.NAMIBIA}) {
            assertEquals(NationRegions.Region.AFRICA, NationRegions.forNation(nation), nation.name());
        }
    }
    @Test
    void geographicTabsPartitionCountriesWithoutChangingTheirOrderOrMembership() {
        Set<PoliticalData.Nation> all = Set.copyOf(PoliticalData.selectableNations(true, Set.of()));
        Set<PoliticalData.Nation> grouped = java.util.Arrays.stream(NationRegions.Region.values())
                .flatMap(region -> NationRegions.nationsInRegion(region, true, Set.of()).stream())
                .collect(Collectors.toSet());
        assertEquals(all, grouped);
        assertEquals(all.size(), grouped.size(), "A country must appear in exactly one regional tab");
        assertTrue(NationRegions.nationsInRegion(NationRegions.Region.SOUTH_AMERICA, true, Set.of())
                .contains(PoliticalData.Nation.BRAZIL));
        assertFalse(NationRegions.nationsInRegion(NationRegions.Region.SOUTH_AMERICA, true, Set.of())
                .contains(PoliticalData.Nation.RUSSIA));
    }

}
