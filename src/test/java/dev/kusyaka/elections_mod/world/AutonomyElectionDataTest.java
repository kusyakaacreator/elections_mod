package dev.kusyaka.elections_mod.world;

import dev.kusyaka.elections_mod.data.PoliticalData;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AutonomyElectionDataTest {
    @Test
    void crimeaIsScheduledEveryFiveYearsUnderUkraine() {
        var region = AutonomyElectionData.forHostNation(PoliticalData.Nation.UKRAINE).orElseThrow();
        assertEquals("crimea", region.id());
        assertEquals(5, region.intervalYears());
        assertEquals(PoliticalData.Nation.CRIMEA, region.independentNation());
    }

    @Test
    void gagauziaIsScheduledEveryFourYearsUnderMoldova() {
        var region = AutonomyElectionData.forHostNation(PoliticalData.Nation.MOLDOVA).orElseThrow();
        assertEquals("gagauzia", region.id());
        assertEquals(4, region.intervalYears());
        assertEquals(PoliticalData.Nation.GAGAUZIA, region.independentNation());
    }

    @Test
    void vojvodinaIsScheduledEveryFourYearsUnderSerbiaOrYugoslavia() {
        var serbia = AutonomyElectionData.forHostNation(PoliticalData.Nation.SERBIA).orElseThrow();
        var yugoslavia = AutonomyElectionData.forHostNation(PoliticalData.Nation.YUGOSLAVIA).orElseThrow();
        assertEquals("vojvodina", serbia.id());
        assertEquals("vojvodina", yugoslavia.id());
        assertEquals(4, serbia.intervalYears());
        assertEquals(4, yugoslavia.intervalYears());
        assertEquals(PoliticalData.Nation.VOJVODINA, serbia.independentNation());
    }

    @Test
    void breakawayNationsAreNotHostsOfTheirOwnAutonomyElections() {
        assertTrue(AutonomyElectionData.forHostNation(PoliticalData.Nation.CRIMEA).isEmpty());
        assertTrue(AutonomyElectionData.forHostNation(PoliticalData.Nation.GAGAUZIA).isEmpty());
        assertTrue(AutonomyElectionData.forHostNation(PoliticalData.Nation.VOJVODINA).isEmpty());
    }
}
