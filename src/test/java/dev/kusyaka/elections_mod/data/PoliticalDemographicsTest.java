package dev.kusyaka.elections_mod.data;

import org.junit.jupiter.api.Test;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class PoliticalDemographicsTest {
    @Test
    void generatedNpcPoliticiansFollowApproximately85To15GenderRatio() {
        Random random = new Random(63085L);
        int male = 0;
        int total = 100_000;
        for (int i = 0; i < total; i++) {
            if (PoliticalDemographics.randomPoliticianGender(random) == PoliticalData.Gender.MALE) male++;
        }
        double malePercent = male * 100.0 / total;
        assertTrue(malePercent >= 84.0 && malePercent <= 86.0, "Male NPC share was " + malePercent);
    }
}
