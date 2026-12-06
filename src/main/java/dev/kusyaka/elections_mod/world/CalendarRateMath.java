package dev.kusyaka.elections_mod.world;

/** Pure calendar-rate arithmetic shared by the world tick handler and unit tests. */
public final class CalendarRateMath {
    public static final int SERVER_TICKS_PER_SECOND = 20;
    public static final int MAX_SPEED = 5;

    private CalendarRateMath() {}

    public record Advance(int days, int remainingTicks) {}

    public static Advance advance(int currentProgress, int speed) {
        int progress = Math.max(0, Math.min(SERVER_TICKS_PER_SECOND - 1, currentProgress));
        int rate = Math.max(0, Math.min(MAX_SPEED, speed));
        int combined = progress + rate;
        return new Advance(combined / SERVER_TICKS_PER_SECOND, combined % SERVER_TICKS_PER_SECOND);
    }

    /** Converts progress saved by earlier versions into the 20-tick day used in 0.6.3. */
    public static int migrateProgress(int previousProgress, int previousVersion) {
        long progress = Math.max(0, previousProgress);
        if (previousVersion < 2) progress = progress * 1_200 / 24_000;
        if (previousVersion < 13) progress = progress * SERVER_TICKS_PER_SECOND / 1_200;
        return (int)Math.max(0, Math.min(SERVER_TICKS_PER_SECOND - 1, progress));
    }
}
