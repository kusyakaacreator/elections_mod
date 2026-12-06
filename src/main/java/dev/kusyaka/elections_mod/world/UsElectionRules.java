package dev.kusyaka.elections_mod.world;

import java.util.Locale;

/** Rules for the two-camp US presidential ballot. */
public final class UsElectionRules {
    private UsElectionRules() {}

    public enum Camp { DEMOCRAT, REPUBLICAN, NONE }

    public static Camp camp(String ideology) {
        if (ideology == null) return Camp.NONE;
        String value = ideology.toLowerCase(Locale.ROOT);
        if (value.startsWith("democrat")) return Camp.DEMOCRAT;
        if (value.startsWith("republican")) return Camp.REPUBLICAN;
        return Camp.NONE;
    }

    public static Camp other(Camp camp) {
        return camp == Camp.DEMOCRAT ? Camp.REPUBLICAN
                : camp == Camp.REPUBLICAN ? Camp.DEMOCRAT : Camp.NONE;
    }

    public static String defaultIdeology(Camp camp) {
        return switch (camp) {
            case DEMOCRAT -> "democrat_moderate";
            case REPUBLICAN -> "republican_conservative";
            default -> "";
        };
    }
}
