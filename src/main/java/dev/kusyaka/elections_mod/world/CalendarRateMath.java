package dev.kusyaka.elections_mod.world;

/** Pure calendar-rate arithmetic shared by the world tick handler and unit tests. */
public final class CalendarRateMath {
    public static final int SERVER_TICKS_PER_SECOND = 20;
    public static final int MAX_SPEED = 6;
    /** Progress is kept in 1/200-day units so the 0.9x standard speed is exact. */
    public static final int PROGRESS_UNITS_PER_DAY = 200;

    private CalendarRateMath() {}

    public record Advance(int days, int remainingTicks) {}

    public static Advance advance(int currentProgress, int speed) {
        int progress = Math.max(0, Math.min(PROGRESS_UNITS_PER_DAY - 1, currentProgress));
        int safeSpeed = Math.max(0, Math.min(MAX_SPEED, speed));
        int rateUnitsPerTick = safeSpeed == 6 ? 9 : safeSpeed * 10;
        int combined = progress + rateUnitsPerTick;
        return new Advance(combined / PROGRESS_UNITS_PER_DAY, combined % PROGRESS_UNITS_PER_DAY);
    }

    /** Converts older 1/20-day progress (or legacy vanilla-day progress) into 1/200-day units. */
    public static int migrateProgress(int previousProgress, int previousVersion) {
        long progress = Math.max(0, previousProgress);
        if (previousVersion < 2) progress = progress * 1_200 / 24_000;
        if (previousVersion < 13) progress = progress * SERVER_TICKS_PER_SECOND / 1_200;
        if (previousVersion < 23) progress *= 10;
        return (int)Math.max(0, Math.min(PROGRESS_UNITS_PER_DAY - 1, progress));
    }
}
