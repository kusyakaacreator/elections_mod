package dev.kusyaka.elections_mod.world;

public final class VoteMath {
    private VoteMath() {}

    public static void applyVote(double[] shares, int selectedIndex) {
        double otherTotal = 0;
        for (int i = 0; i < shares.length; i++) {
            if (i != selectedIndex) otherTotal += shares[i];
        }
        double boost = Math.min(0.02, 1.0 - shares[selectedIndex]);
        double excess = Math.max(0, shares[selectedIndex] + otherTotal + boost - 1.0);
        if (otherTotal > 0 && excess > 0) {
            for (int i = 0; i < shares.length; i++) {
                if (i != selectedIndex) shares[i] *= 1.0 - excess / otherTotal;
            }
        }
        shares[selectedIndex] += boost;
    }
}
