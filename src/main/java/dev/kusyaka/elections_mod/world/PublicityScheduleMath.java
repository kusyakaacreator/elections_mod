package dev.kusyaka.elections_mod.world;

/** Pure timing rules for daily publicity, election promises and campaign actions. */
public final class PublicityScheduleMath {
    public static final int ELECTION_WINDOW_DAYS = 60;
    public static final int DAILY_COOLDOWN_DAYS = 60;
    public static final int CAMPAIGN_COOLDOWN_DAYS = 20;
    public static final int PROMISE_COOLDOWN_DAYS = 20;
    public static final int INITIATIVE_COOLDOWN_DAYS = 120;

    private PublicityScheduleMath() {}

    public static boolean electionWindowOpen(long daysUntilNextElection, boolean electionActive) {
        return electionActive || daysUntilNextElection <= ELECTION_WINDOW_DAYS;
    }

    public static long daysUntilElectionWindow(long daysUntilNextElection, boolean electionActive) {
        if (electionActive) return 0;
        return Math.max(0, daysUntilNextElection - ELECTION_WINDOW_DAYS);
    }

    public static long cooldownRemaining(long daysSinceLastUse, int cooldownDays) {
        if (daysSinceLastUse == Long.MAX_VALUE) return 0;
        return Math.max(0, cooldownDays - Math.max(0, daysSinceLastUse));
    }

    public static boolean cooldownExpired(long daysSinceLastUse, int cooldownDays) {
        return cooldownRemaining(daysSinceLastUse, cooldownDays) == 0;
    }

    /** Daily publicity is governed only by its own cooldown, not by an active election window. */
    public static boolean dailyPublicityAvailable(long daysSinceLastUse) {
        return cooldownExpired(daysSinceLastUse, DAILY_COOLDOWN_DAYS);
    }

    public static long daysUntilDailyPublicity(long daysSinceLastUse) {
        return cooldownRemaining(daysSinceLastUse, DAILY_COOLDOWN_DAYS);
    }
}
