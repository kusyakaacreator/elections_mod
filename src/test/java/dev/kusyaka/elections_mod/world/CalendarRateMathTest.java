package dev.kusyaka.elections_mod.world;

public final class CalendarRateMathTest {
    public static void main(String[] args) {
        verifyRate(1, 20, 1, 0);
        verifyRate(2, 10, 1, 0);
        verifyRate(3, 7, 1, 1);
        if (CalendarRateMath.migrateProgress(600, 12) != 10) {
            throw new AssertionError("Stage 8 half-day progress must migrate to half a second");
        }
        if (CalendarRateMath.migrateProgress(12_000, 1) != 10) {
            throw new AssertionError("Legacy vanilla-day progress must migrate proportionally");
        }
        CalendarRateMath.Advance x5 = CalendarRateMath.advance(19, 5);
        if (x5.days() != 1 || x5.remainingTicks() != 4) {
            throw new AssertionError("x5 must advance five calendar days per second");
        }
    }

    private static void verifyRate(int speed, int ticks, int expectedDays, int expectedRemainder) {
        int progress = 0;
        int days = 0;
        for (int i = 0; i < ticks; i++) {
            CalendarRateMath.Advance result = CalendarRateMath.advance(progress, speed);
            days += result.days();
            progress = result.remainingTicks();
        }
        if (days != expectedDays || progress != expectedRemainder) {
            throw new AssertionError("x" + speed + " expected " + expectedDays + " days and remainder "
                    + expectedRemainder + ", got " + days + " and " + progress);
        }
    }
}
