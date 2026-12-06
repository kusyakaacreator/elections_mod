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
    void allFourteenNew064CountriesHaveNamesIdeologiesPortraitsAndElectionPresets() {
        List<PoliticalData.Nation> added = List.of(
                PoliticalData.Nation.ECUADOR, PoliticalData.Nation.HONDURAS,
                PoliticalData.Nation.TUNISIA, PoliticalData.Nation.ALGERIA,
                PoliticalData.Nation.NICARAGUA, PoliticalData.Nation.BELIZE,
                PoliticalData.Nation.COSTA_RICA, PoliticalData.Nation.EL_SALVADOR,
                PoliticalData.Nation.SOUTH_KOREA, PoliticalData.Nation.PHILIPPINES,
                PoliticalData.Nation.PAPUA_NEW_GUINEA, PoliticalData.Nation.BARBADOS,
                PoliticalData.Nation.DOMINICA, PoliticalData.Nation.TRINIDAD_AND_TOBAGO);
        assertEquals(14, added.size());
        for (PoliticalData.Nation nation : added) {
            assertFalse(PoliticalData.names(nation, PoliticalData.Gender.MALE).isEmpty(), nation + " male names");
            assertFalse(PoliticalData.names(nation, PoliticalData.Gender.FEMALE).isEmpty(), nation + " female names");
            assertFalse(PoliticalData.surnames(nation, PoliticalData.Gender.MALE).isEmpty(), nation + " surnames");
            assertFalse(PoliticalData.ideologies(nation).isEmpty(), nation + " ideologies");
            assertFalse(PortraitData.available(nation, PoliticalData.Gender.MALE, 35).isEmpty(), nation + " male portraits");
            assertFalse(PortraitData.available(nation, PoliticalData.Gender.FEMALE, 60).isEmpty(), nation + " female portraits");
            assertTrue(NationElectionData.forNation(nation).parliamentSeats() >= 40, nation + " election preset");
        }
    }

    @Test
    void allTwelveNewAfricanCountriesHaveNamesPortraitsAndElectionPresets() {
        List<PoliticalData.Nation> added = List.of(
                PoliticalData.Nation.BOTSWANA, PoliticalData.Nation.SOUTH_AFRICA, PoliticalData.Nation.TANZANIA,
                PoliticalData.Nation.NIGERIA, PoliticalData.Nation.ETHIOPIA, PoliticalData.Nation.GUINEA,
                PoliticalData.Nation.ZAMBIA, PoliticalData.Nation.BENIN, PoliticalData.Nation.NIGER,
                PoliticalData.Nation.CHAD, PoliticalData.Nation.GAMBIA, PoliticalData.Nation.NAMIBIA);
        assertEquals(12, added.size());
        for (PoliticalData.Nation nation : added) {
            assertEquals(NationRegions.Region.AFRICA, NationRegions.forNation(nation));
            assertEquals(15, PoliticalData.names(nation, PoliticalData.Gender.MALE).size());
            assertEquals(15, PoliticalData.names(nation, PoliticalData.Gender.FEMALE).size());
            assertTrue(PoliticalData.surnames(nation, PoliticalData.Gender.MALE).size() >= 30);
            assertTrue(PortraitData.available(nation, PoliticalData.Gender.MALE, 35).size() >= 9);
            assertTrue(PortraitData.available(nation, PoliticalData.Gender.FEMALE, 60).size() >= 1);
            assertTrue(NationElectionData.forNation(nation).parliamentSeats() >= 40);
        }
    }

    @Test
    void nationCountsRemainStableWithHistoricalYugoslaviaAndUnlockedRegions() {
        // The 0.6.4 and 0.6.6 expansions add fourteen + twelve selectable countries.
        assertEquals(101, PoliticalData.selectableNations(false).size());
        assertEquals(102, PoliticalData.selectableNations(true).size());
        assertEquals(104, PoliticalData.selectableNations(false, java.util.Set.of("crimea", "gagauzia", "vojvodina")).size());
        assertEquals(105, PoliticalData.selectableNations(true, java.util.Set.of("crimea", "gagauzia", "vojvodina")).size());
    }
}
