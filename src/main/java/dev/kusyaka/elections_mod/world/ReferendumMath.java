package dev.kusyaka.elections_mod.world;

/** Pure calculations for the mixed local + national electorate and player influence in a referendum. */
public final class ReferendumMath {
    public static final int MAX_GOVERNMENT_BONUS = 20;
    public static final int MAX_INDEPENDENCE_BONUS = 20;
    public static final int BONUS_PER_PLAYER = 5;
    private ReferendumMath() {}

    /** Equal-weight blend: local residents and citizens from the rest of the host country both count. */
    public static int mixElectorates(int localUnityShare, int otherCitizensUnityShare) {
        int local = clamp(localUnityShare);
        int national = clamp(otherCitizensUnityShare);
        return (int)Math.round((local + national) / 2.0);
    }

    public static int governmentShare(int baseShare, int unityBonus) {
        return governmentShare(baseShare, unityBonus, 0);
    }

    /** A player can add support to either side; the net change is clamped to 0..100. */
    public static int governmentShare(int baseShare, int unityBonus, int independenceBonus) {
        int base = clamp(baseShare);
        int unity = Math.max(0, Math.min(MAX_GOVERNMENT_BONUS, unityBonus));
        int independence = Math.max(0, Math.min(MAX_INDEPENDENCE_BONUS, independenceBonus));
        return Math.max(0, Math.min(100, base + unity - independence));
    }

    /** Backwards-compatible form for callers that only model unity-side influence. */
    public static boolean separatistsWin(int baseGovernmentShare, int unityBonus) {
        return separatistsWin(baseGovernmentShare, unityBonus, 0);
    }

    public static boolean separatistsWin(int baseGovernmentShare, int unityBonus, int independenceBonus) {
        return governmentShare(baseGovernmentShare, unityBonus, independenceBonus) < 50;
    }

    private static int clamp(int value) { return Math.max(0, Math.min(100, value)); }
}
