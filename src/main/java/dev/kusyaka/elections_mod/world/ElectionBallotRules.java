package dev.kusyaka.elections_mod.world;

/** Round-local ballot eligibility: a voter may participate again in a runoff. */
public final class ElectionBallotRules {
    private ElectionBallotRules() {}

    public static boolean canCastBallot(boolean electionActive, boolean alreadyVotedThisRound,
                                        boolean isCurrentCandidate) {
        return electionActive && !alreadyVotedThisRound && !isCurrentCandidate;
    }
}
