package dev.kusyaka.elections_mod.data;

import java.util.Random;

/** Demographic defaults for randomly generated NPC politicians. */
public final class PoliticalDemographics {
    public static final int MALE_PERCENT = 85;

    private PoliticalDemographics() {}

    public static PoliticalData.Gender randomPoliticianGender(Random random) {
        if (random == null) throw new IllegalArgumentException("random must not be null");
        return random.nextInt(100) < MALE_PERCENT
                ? PoliticalData.Gender.MALE : PoliticalData.Gender.FEMALE;
    }
}
