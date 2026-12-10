package dev.kusyaka.elections_mod.world;

import java.util.Random;

/** Monthly approval movement for parties; incumbents face a modest governing-fatigue risk. */
public final class PartyRatingMath {
    private PartyRatingMath() {}

    public static int monthlyChange(boolean rulingParty, Random random) {
        if (random == null) throw new IllegalArgumentException("random must not be null");
        int change = random.nextInt(7) - 3;
        int event = random.nextInt(100);
        if (rulingParty) {
            if (event < 35) change -= 1 + random.nextInt(3);       // public fatigue / unpopular policies
            else if (event >= 90) change += 1 + random.nextInt(2); // successful reforms / public statements
        } else {
            if (event < 12) change += 1 + random.nextInt(2);
            else if (event >= 88) change -= 1;
        }
        return change;
    }

    public static int apply(int currentRating, int change) {
        return Math.max(0, Math.min(100, currentRating + change));
    }
}
