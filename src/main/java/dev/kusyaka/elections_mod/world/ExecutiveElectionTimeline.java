package dev.kusyaka.elections_mod.world;

import java.time.LocalDate;

/** Calendar rules for the executive/parliamentary election transition. */
public final class ExecutiveElectionTimeline {
    private ExecutiveElectionTimeline() {}

    /** A presidential/prime-ministerial runoff is held one in-game week after the first round. */
    public static LocalDate secondRoundDate(LocalDate firstRoundDate) {
        if (firstRoundDate == null) throw new IllegalArgumentException("firstRoundDate cannot be null");
        return firstRoundDate.plusWeeks(1);
    }

    /** The elected president/prime minister takes office one month after the executive election. */
    public static LocalDate inaugurationDate(LocalDate electionDate) {
        if (electionDate == null) throw new IllegalArgumentException("electionDate cannot be null");
        return electionDate.plusMonths(1);
    }

    /** Parliamentary elections take place five months after the inauguration. */
    public static LocalDate parliamentaryElectionDate(LocalDate inaugurationDate) {
        if (inaugurationDate == null) throw new IllegalArgumentException("inaugurationDate cannot be null");
        return inaugurationDate.plusMonths(5);
    }

    /** The next executive election is anchored to the inauguration that begins the term. */
    public static LocalDate nextExecutiveElectionDate(LocalDate inaugurationDate, int termYears) {
        if (inaugurationDate == null) throw new IllegalArgumentException("inaugurationDate cannot be null");
        if (termYears < 1 || termYears > 20) throw new IllegalArgumentException("termYears must be between 1 and 20");
        return inaugurationDate.plusYears(termYears);
    }
}
