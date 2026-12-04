package dev.kusyaka.elections_mod.data;

import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class AutonomyNationUnlockTest {
    @Test
    void autonomousRepublicsAreHiddenBeforeIndependence() {
        var nations = PoliticalData.selectableNations(false, Set.of());
        assertFalse(nations.contains(PoliticalData.Nation.CRIMEA));
        assertFalse(nations.contains(PoliticalData.Nation.GAGAUZIA));
        assertFalse(nations.contains(PoliticalData.Nation.VOJVODINA));
    }

    @Test
    void onlyIndependentAutonomiesAppearInTheNationPicker() {
        var nations = PoliticalData.selectableNations(false, Set.of("crimea", "vojvodina"));
        assertTrue(nations.contains(PoliticalData.Nation.CRIMEA));
        assertTrue(nations.contains(PoliticalData.Nation.VOJVODINA));
        assertFalse(nations.contains(PoliticalData.Nation.GAGAUZIA));
    }

    @Test
    void voivodinaCanBeSelectedBothBeforeAndAfterTheYugoslaviaSplit() {
        var before = PoliticalData.selectableNations(false, Set.of("vojvodina"));
        var after = PoliticalData.selectableNations(true, Set.of("vojvodina"));
        assertTrue(before.contains(PoliticalData.Nation.YUGOSLAVIA));
        assertTrue(before.contains(PoliticalData.Nation.VOJVODINA));
        assertTrue(after.contains(PoliticalData.Nation.SERBIA));
        assertTrue(after.contains(PoliticalData.Nation.VOJVODINA));
    }
}
