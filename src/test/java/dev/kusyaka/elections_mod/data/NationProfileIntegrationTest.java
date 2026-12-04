package dev.kusyaka.elections_mod.data;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NationProfileIntegrationTest {
    private static final List<PoliticalData.Nation> STAGE_SEVEN_NATIONS = List.of(
            PoliticalData.Nation.MEXICO, PoliticalData.Nation.CHILE, PoliticalData.Nation.PERU,
            PoliticalData.Nation.BOLIVIA, PoliticalData.Nation.URUGUAY, PoliticalData.Nation.PANAMA,
            PoliticalData.Nation.GUATEMALA, PoliticalData.Nation.DOMINICAN_REPUBLIC,
            PoliticalData.Nation.HAITI, PoliticalData.Nation.JAMAICA, PoliticalData.Nation.SURINAME,
            PoliticalData.Nation.PARAGUAY, PoliticalData.Nation.GUYANA, PoliticalData.Nation.CYPRUS,
            PoliticalData.Nation.JAPAN);

    @Test
    void everyStageSevenNationHasNamesPartiesPortraitsAndAnElectionPreset() {
        for (PoliticalData.Nation nation : STAGE_SEVEN_NATIONS) {
            assertFalse(PoliticalData.names(nation, PoliticalData.Gender.MALE).isEmpty(), nation + " male names");
            assertFalse(PoliticalData.names(nation, PoliticalData.Gender.FEMALE).isEmpty(), nation + " female names");
            assertFalse(PoliticalData.surnames(nation, PoliticalData.Gender.MALE).isEmpty(), nation + " male surnames");
            assertFalse(PoliticalData.ideologies(nation).isEmpty(), nation + " ideologies");
            assertFalse(PortraitData.available(nation, PoliticalData.Gender.MALE, 35).isEmpty(), nation + " young male portraits");
            assertFalse(PortraitData.available(nation, PoliticalData.Gender.FEMALE, 60).isEmpty(), nation + " older female portraits");
            assertTrue(NationElectionData.forNation(nation).parliamentSeats() >= 40, nation + " parliament preset");
        }
    }

    @Test
    void nationCountsRemainStableWithHistoricalYugoslaviaAndUnlockedRegions() {
        assertEquals(75, PoliticalData.selectableNations(false).size());
        assertEquals(76, PoliticalData.selectableNations(true).size());
        assertEquals(78, PoliticalData.selectableNations(false, java.util.Set.of("crimea", "gagauzia", "vojvodina")).size());
        assertEquals(79, PoliticalData.selectableNations(true, java.util.Set.of("crimea", "gagauzia", "vojvodina")).size());
    }
}
