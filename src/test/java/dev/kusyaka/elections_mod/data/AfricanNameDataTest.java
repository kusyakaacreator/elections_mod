package dev.kusyaka.elections_mod.data;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AfricanNameDataTest {
    @Test void allNewAfricanNationsHaveThirtyFamilyNamesAndAtLeastFifteenNamesPerGender() {
        for (PoliticalData.Nation n : new PoliticalData.Nation[]{PoliticalData.Nation.BOTSWANA,PoliticalData.Nation.SOUTH_AFRICA,PoliticalData.Nation.TANZANIA,PoliticalData.Nation.NIGERIA,PoliticalData.Nation.ETHIOPIA,PoliticalData.Nation.GUINEA,PoliticalData.Nation.ZAMBIA,PoliticalData.Nation.BENIN,PoliticalData.Nation.NIGER,PoliticalData.Nation.CHAD,PoliticalData.Nation.GAMBIA,PoliticalData.Nation.NAMIBIA}) {
            assertTrue(AfricanNameData.names(n, PoliticalData.Gender.MALE).size() >= 15, n.name());
            assertTrue(AfricanNameData.names(n, PoliticalData.Gender.FEMALE).size() >= 15, n.name());
            assertTrue(AfricanNameData.surnames(n).size() >= 30, n.name());
        }
    }
}
