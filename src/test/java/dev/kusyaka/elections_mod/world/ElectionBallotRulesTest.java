package dev.kusyaka.elections_mod.world;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ElectionBallotRulesTest {
    @Test void currentCandidateCannotVote() {
        assertFalse(ElectionBallotRules.canCastBallot(true, false, true));
    }

    @Test void aVoterCanCastOnlyOneBallotPerRound() {
        assertTrue(ElectionBallotRules.canCastBallot(true, false, false));
        assertFalse(ElectionBallotRules.canCastBallot(true, true, false));
    }

    @Test void aPreviousRoundVoterCanVoteAgainAfterRoundReset() {
        // The round reset clears the round-local ballot map; historical participation
        // is deliberately not part of this eligibility decision.
        assertTrue(ElectionBallotRules.canCastBallot(true, false, false));
    }

    @Test void ballotIsClosedOutsideAnActiveRound() {
        assertFalse(ElectionBallotRules.canCastBallot(false, false, false));
    }
}
