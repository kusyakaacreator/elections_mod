package dev.kusyaka.elections_mod.world;

/** Pure calculations for the optional player influence in a separatist referendum. */
public final class ReferendumMath {
    public static final int MAX_GOVERNMENT_BONUS = 20;
    public static final int BONUS_PER_PLAYER = 5;
    private ReferendumMath() {}

    public static int governmentShare(int baseShare, int bonus) {
        int base = Math.max(0, Math.min(100, baseShare));
        int extra = Math.max(0, Math.min(MAX_GOVERNMENT_BONUS, bonus));
        return Math.max(0, Math.min(100, base + extra));
    }

    public static boolean separatistsWin(int baseGovernmentShare, int bonus) {
        return governmentShare(baseGovernmentShare, bonus) < 50;
    }
}
