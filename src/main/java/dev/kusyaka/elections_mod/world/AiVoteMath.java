package dev.kusyaka.elections_mod.world;

import java.util.List;

/** Converts polling appeal and human ballots into normalized support shares. */
public final class AiVoteMath {
    private AiVoteMath() {}

    public static double[] supportShares(double[] appealWeights, boolean aiVotesEnabled, List<Integer> humanChoices) {
        double[] shares = new double[appealWeights.length];
        if (appealWeights.length == 0) return shares;
        if (aiVotesEnabled) {
            double total = 0.0;
            for (double weight : appealWeights) total += Math.max(0.0, weight);
            if (total > 0.0) {
                for (int i = 0; i < shares.length; i++) shares[i] = Math.max(0.0, appealWeights[i]) / total;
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
