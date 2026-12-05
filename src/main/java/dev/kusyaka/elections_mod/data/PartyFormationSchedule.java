package dev.kusyaka.elections_mod.data;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Random;

/** Deterministic, testable rules for the long-term emergence of new political parties. */
public final class PartyFormationSchedule {
    public static final int FORMATION_CHANCE_PERCENT = 30;
    public static final int MIN_INTERVAL_YEARS = 10;
    public static final int MAX_INTERVAL_YEARS = 13;

    private PartyFormationSchedule() {}

    public static boolean shouldFormParty(Random random) {
        Objects.requireNonNull(random, "random");
        return random.nextInt(100) < FORMATION_CHANCE_PERCENT;
    }

    public static LocalDate nextCheckDate(LocalDate currentDate, Random random) {
        Objects.requireNonNull(currentDate, "currentDate");
        Objects.requireNonNull(random, "random");
        int years = MIN_INTERVAL_YEARS + random.nextInt(MAX_INTERVAL_YEARS - MIN_INTERVAL_YEARS + 1);
        return currentDate.plusYears(years);
    }
}
