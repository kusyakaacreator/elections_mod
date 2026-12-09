package dev.kusyaka.elections_mod.world;

import java.util.List;

/** Converts polling appeal and human ballots into normalized support shares. */
public final class AiVoteMath {
    private AiVoteMath() {}

    public static double[] supportShares(double[] appealWeights, boolean aiVotesEnabled, List<Integer> humanChoices) {
        double[] shares = new double[appealWeights.length];
        if (appealWeights.length == 0) return shares;
        if (aiVotesEnabled) {
            double[] transformed = new double[appealWeights.length];
            double total = 0.0;
            for (int i = 0; i < appealWeights.length; i++) {
                transformed[i] = Math.pow(Math.max(0.0, appealWeights[i]), 1.8);
                total += transformed[i];
            }
            if (total > 0.0) {
                for (int i = 0; i < shares.length; i++) shares[i] = transformed[i] / total;
                // With a meaningful multi-party field, low-appeal lists remain visible
                // at roughly 2-5% instead of disappearing into rounding noise.
                if (shares.length >= 6) {
                    double fixed = 0.0;
                    boolean[] low = new boolean[shares.length];
                    for (int i = 0; i < shares.length; i++) {
                        if (transformed[i] > 0.0 && shares[i] < 0.055) {
                            low[i] = true;
                            shares[i] = Math.max(0.02, Math.min(0.05, shares[i]));
                            fixed += shares[i];
                        }
                    }
                    if (fixed < 0.85) {
                        double strongTotal = 0.0;
                        for (int i = 0; i < shares.length; i++) if (!low[i]) strongTotal += transformed[i];
                        double remaining = 1.0 - fixed;
                        if (strongTotal > 0.0) {
                            for (int i = 0; i < shares.length; i++) {
                                if (!low[i]) shares[i] = remaining * transformed[i] / strongTotal;
                            }
                        }
                    } else {
                        double normalize = java.util.Arrays.stream(shares).sum();
                        if (normalize > 0.0) for (int i = 0; i < shares.length; i++) shares[i] /= normalize;
                    }
                }
            }
            if (humanChoices != null) {
                for (int index : humanChoices) if (index >= 0 && index < shares.length) VoteMath.applyVote(shares, index);
            }
            return shares;
        }

        if (humanChoices == null || humanChoices.isEmpty()) return shares;
        int validVotes = 0;
        for (int index : humanChoices) if (index >= 0 && index < shares.length) validVotes++;
        if (validVotes == 0) return shares;
        double oneVote = 1.0 / validVotes;
        for (int index : humanChoices) if (index >= 0 && index < shares.length) shares[index] += oneVote;
        return shares;
    }

    /**
     * Returns the electorate shares scaled by the elapsed election progress.
     * Polling therefore starts at zero and fills gradually over the ballot window,
     * instead of showing the entire simulated electorate on the first update.
     */
    public static double[] supportShares(double[] appealWeights, boolean aiVotesEnabled,
                                         List<Integer> humanChoices, double progress) {
        double[] shares = supportShares(appealWeights, aiVotesEnabled, humanChoices);
        double scale = Math.max(0.0, Math.min(1.0, progress));
        for (int i = 0; i < shares.length; i++) shares[i] *= scale;
        return shares;
    }
}
