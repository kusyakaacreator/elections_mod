package dev.kusyaka.elections_mod.data;

import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class PostWarPoliticianDataTest {
    @Test void specialIdeologiesAreHiddenFromCharacterCreatorOptions() {
        for (PoliticalData.Nation nation : new PoliticalData.Nation[]{PoliticalData.Nation.RUSSIA, PoliticalData.Nation.FRANCE, PoliticalData.Nation.GERMANY}) {
            for (String ideology : PostWarPoliticianData.ideologies()) assertFalse(PoliticalData.ideologies(nation).contains(ideology));
        }
    }
    @Test void formationIsScheduledSixHundredDaysBeforeTheNextElection() {
        java.time.LocalDate election = java.time.LocalDate.of(2028, 1, 1);
        assertEquals(election.minusDays(600), PostWarPoliticianData.formationDate(election));
    }
    @Test void movementIsLimitedToEuropeanCountries() {
        assertTrue(PostWarPoliticianData.isEligible(PoliticalData.Nation.GERMANY));
        assertTrue(PostWarPoliticianData.isEligible(PoliticalData.Nation.UKRAINE));
        assertFalse(PostWarPoliticianData.isEligible(PoliticalData.Nation.USA));
        assertFalse(PostWarPoliticianData.isEligible(PoliticalData.Nation.NIGERIA));
    }
    @Test void weightedIdeologyPoolKeepsCommonIdeasDominant() {
        Map<String, Integer> counts = new HashMap<>();
        Random random = new Random(0x660066L);
        for (int i=0;i<10_000;i++) counts.merge(PostWarPoliticianData.randomIdeology(random), 1, Integer::sum);
        int common = counts.getOrDefault("postwar_nationalism",0) + counts.getOrDefault("postwar_populism",0)
                + counts.getOrDefault("postwar_conservatism",0);
        int rare = counts.getOrDefault("postwar_militarism",0) + counts.getOrDefault("postwar_revanchism",0)
                + counts.getOrDefault("postwar_centrism",0) + counts.getOrDefault("postwar_right_populism",0);
        int veryRare = counts.getOrDefault("postwar_left_populism",0) + counts.getOrDefault("postwar_social_democracy",0)
                + counts.getOrDefault("postwar_communism",0);
        assertTrue(common > 7_000);
        assertTrue(rare > 1_500 && rare < 2_500);
        assertTrue(veryRare > 250 && veryRare < 800);
    }
    @Test void dedicatedPostWarPortraitsExistAndAreNotPlayerSelectable() throws Exception {
        Path portraitDir = Path.of("src/main/resources/assets/elections_mod/textures/gui/portraits");
        for (String id : PostWarPoliticianData.portraitIds()) {
            var image = ImageIO.read(portraitDir.resolve(id + ".png").toFile());
            assertNotNull(image, id);
            assertEquals(210, image.getWidth());
            assertEquals(210, image.getHeight());
            assertFalse(PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 35).contains(id));
        }
    }
}
