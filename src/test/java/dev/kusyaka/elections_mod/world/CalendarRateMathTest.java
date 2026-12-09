package dev.kusyaka.elections_mod.world;

public final class CalendarRateMathTest {
    public static void main(String[] args) {
        verifyRate(1, 20, 1, 0);
        verifyRate(2, 10, 1, 0);
        verifyRate(3, 7, 1, 10);
        if (CalendarRateMath.migrateProgress(600, 12) != 100) {
            throw new AssertionError("Stage 8 half-day progress must migrate into 1/200-day units");
        }
        if (CalendarRateMath.migrateProgress(12_000, 1) != 100) {
            throw new AssertionError("Legacy vanilla-day progress must migrate proportionally");
        }
        if (CalendarRateMath.migrateProgress(10, 22) != 100) {
            throw new AssertionError("0.7.1 day progress must migrate to 1/200-day units");
        }
        int x5Progress = 0, x5Days = 0;
        for (int i = 0; i < 20; i++) {
            CalendarRateMath.Advance a = CalendarRateMath.advance(x5Progress, 5);
            x5Days += a.days(); x5Progress = a.remainingTicks();
        }
        if (x5Days != 5 || x5Progress != 0) throw new AssertionError("x5 must advance five days per second");
        int standardProgress = 0, standardDays = 0;
        for (int i = 0; i < 20; i++) { var a = CalendarRateMath.advance(standardProgress, 6); standardDays += a.days(); standardProgress = a.remainingTicks(); }
        if (standardDays != 0 || standardProgress != 180) throw new AssertionError("standard speed must be slower than x1");
        for (int i = 0; i < 20; i++) { var a = CalendarRateMath.advance(standardProgress, 6); standardDays += a.days(); standardProgress = a.remainingTicks(); }
        if (standardDays != 1) throw new AssertionError("standard speed must average 0.9 days per second");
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
            throw new AssertionError("speed " + speed + " expected " + expectedDays + " days and remainder "
                    + expectedRemainder + ", got " + days + " and " + progress);
        }
    }
}
