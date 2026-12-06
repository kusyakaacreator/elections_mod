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
}
