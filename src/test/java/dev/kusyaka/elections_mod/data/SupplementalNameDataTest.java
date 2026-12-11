package dev.kusyaka.elections_mod.data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SupplementalNameDataTest {
    @Test
    void easternAndCentralEuropeanAndUsPoolsHaveNewSurnames() {
        assertTrue(SupplementalNameData.extraSurnames(PoliticalData.Nation.RUSSIA).contains("Шестаков"));
        assertTrue(SupplementalNameData.extraSurnames(PoliticalData.Nation.GERMANY).contains("Schilling"));
        assertTrue(SupplementalNameData.extraSurnames(PoliticalData.Nation.USA).contains("Whitmore"));
        var polishSurnames = SupplementalNameData.extraSurnames(PoliticalData.Nation.POLAND);
        assertTrue(polishSurnames.contains("Błaszczyk"));
        assertFalse(polishSurnames.contains("Архипов"), "Russian supplemental surnames must stay in the Russian pool");
    }

    @Test
    void eachRegionalPoolAddsFifteenMaleAndFifteenFemaleNames() {
        for (PoliticalData.Nation nation : new PoliticalData.Nation[]{
                PoliticalData.Nation.RUSSIA, PoliticalData.Nation.GERMANY, PoliticalData.Nation.USA}) {
            assertTrue(SupplementalNameData.extraNames(nation, PoliticalData.Gender.MALE).size() >= 35);
            assertTrue(SupplementalNameData.extraNames(nation, PoliticalData.Gender.FEMALE).size() >= 35);
        }
    }

    @Test
    void russianPoolIncludesTenCommonFamilyNames() {
        var surnames = SupplementalNameData.extraSurnames(PoliticalData.Nation.RUSSIA);
        for (String surname : new String[]{"Медведев", "Соловьёв", "Назаров", "Калинин", "Максимов",
                "Кузьмин", "Филиппов", "Егоров", "Князев", "Бобров"}) {
            assertTrue(surnames.contains(surname), "Missing common Russian surname: " + surname);
        }
    }

    @Test
    void requestedSurnamePoolsContainThirtyRegionalNamesAndNoDuplicates() {
        var russia = SupplementalNameData.extraSurnames(PoliticalData.Nation.RUSSIA);
        var germany = SupplementalNameData.extraSurnames(PoliticalData.Nation.GERMANY);
        var unitedStates = SupplementalNameData.extraSurnames(PoliticalData.Nation.USA);
        assertEquals(60, russia.size()); // 20 earlier + 10 common + 30 regional
        assertEquals(50, germany.size()); // 20 earlier + 30 regional
        assertEquals(50, unitedStates.size()); // 20 earlier + 30 regional
        assertEquals(russia.size(), new java.util.HashSet<>(russia).size());
        assertEquals(germany.size(), new java.util.HashSet<>(germany).size());
        assertEquals(unitedStates.size(), new java.util.HashSet<>(unitedStates).size());
    }
}
