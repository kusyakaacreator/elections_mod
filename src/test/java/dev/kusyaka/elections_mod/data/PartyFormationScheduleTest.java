package dev.kusyaka.elections_mod.data;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class PartyFormationScheduleTest {
    @Test
    void probabilityIsThirtyPercentOverLargeSample() {
        Random random = new Random(603L);
        int formed = 0;
        int samples = 100_000;
        for (int i = 0; i < samples; i++) if (PartyFormationSchedule.shouldFormParty(random)) formed++;
        double percent = formed * 100.0 / samples;
        assertTrue(percent > 29.0 && percent < 31.0, "Expected approximately 30%, got " + percent);
    }

    @Test
    void intervalsAreAlwaysBetweenTenAndThirteenYearsInclusive() {
        Random random = new Random(630L);
        LocalDate date = LocalDate.of(2000, 1, 1);
        for (int i = 0; i < 1_000; i++) {
            LocalDate next = PartyFormationSchedule.nextCheckDate(date, random);
            int years = next.getYear() - date.getYear();
            assertTrue(years >= 10 && years <= 13, "Unexpected interval: " + years);
            date = next;
        }
    }
}
