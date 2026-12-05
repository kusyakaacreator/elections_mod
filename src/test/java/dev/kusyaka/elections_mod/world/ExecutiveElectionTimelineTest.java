package dev.kusyaka.elections_mod.world;

import java.time.LocalDate;

public final class ExecutiveElectionTimelineTest {
    public static void main(String[] args) {
        LocalDate election = LocalDate.of(2004, 1, 15);
        LocalDate secondRound = ExecutiveElectionTimeline.secondRoundDate(election);
        check(secondRound.equals(LocalDate.of(2004, 1, 22)), "Second round must be one week after the first round");
        LocalDate inauguration = ExecutiveElectionTimeline.inaugurationDate(election);
        LocalDate parliament = ExecutiveElectionTimeline.parliamentaryElectionDate(inauguration);
        LocalDate nextExecutiveElection = ExecutiveElectionTimeline.nextExecutiveElectionDate(inauguration, 4);

        check(inauguration.equals(LocalDate.of(2004, 2, 15)), "Inauguration must be one month after the election");
        check(parliament.equals(LocalDate.of(2004, 7, 15)), "Parliamentary elections must be five months after inauguration");
        check(nextExecutiveElection.equals(LocalDate.of(2008, 2, 15)), "Next executive election must be anchored to inauguration");

        LocalDate monthEndElection = LocalDate.of(2004, 1, 31);
        LocalDate monthEndInauguration = ExecutiveElectionTimeline.inaugurationDate(monthEndElection);
        check(monthEndInauguration.equals(LocalDate.of(2004, 2, 29)), "Month-end inauguration must follow java.time calendar rules");
        check(ExecutiveElectionTimeline.parliamentaryElectionDate(monthEndInauguration).equals(LocalDate.of(2004, 7, 29)),
                "Parliamentary date must remain five months after a month-end inauguration");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
