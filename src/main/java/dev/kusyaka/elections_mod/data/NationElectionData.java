package dev.kusyaka.elections_mod.data;

/** Country-level election presets for Stage 7 nations. The game models the main lower or sole chamber; a second chamber is not simulated separately. */
public final class NationElectionData {
    private NationElectionData() {}

    public enum Allocation { PROPORTIONAL, MIXED, MAJORITARIAN_PROXY }
    public record Profile(int leadershipTermYears, int parliamentTermYears, int parliamentSeats,
                          String defaultGovernmentSystem, Allocation allocation) {
        public Profile {
            if (leadershipTermYears < 3 || leadershipTermYears > 7) throw new IllegalArgumentException("Invalid leadership term");
            if (parliamentTermYears < 3 || parliamentTermYears > 7) throw new IllegalArgumentException("Invalid parliament term");
            if (parliamentSeats < 40 || parliamentSeats > 650) throw new IllegalArgumentException("Invalid parliament seat count");
            if (!defaultGovernmentSystem.equals("presidential_parliamentary")
                    && !defaultGovernmentSystem.equals("parliamentary_presidential")) throw new IllegalArgumentException("Invalid government system");
        }
    }

    private static final Profile DEFAULT = new Profile(4, 4, 180, "presidential_parliamentary", Allocation.PROPORTIONAL);

    public static Profile forNation(PoliticalData.Nation nation) {
        return switch (nation) {
            case MEXICO -> new Profile(6, 3, 500, "presidential_parliamentary", Allocation.MIXED);
            case CHILE -> new Profile(4, 4, 155, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case PERU -> new Profile(5, 5, 130, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case BOLIVIA -> new Profile(5, 5, 130, "presidential_parliamentary", Allocation.MIXED);
            case URUGUAY -> new Profile(5, 5, 99, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case PANAMA -> new Profile(5, 5, 71, "presidential_parliamentary", Allocation.MIXED);
            case GUATEMALA -> new Profile(4, 4, 160, "presidential_parliamentary", Allocation.MIXED);
            case DOMINICAN_REPUBLIC -> new Profile(4, 4, 190, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case HAITI -> new Profile(5, 4, 119, "presidential_parliamentary", Allocation.MAJORITARIAN_PROXY);
            case JAMAICA -> new Profile(5, 5, 63, "parliamentary_presidential", Allocation.MAJORITARIAN_PROXY);
            case SURINAME -> new Profile(5, 5, 51, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case PARAGUAY -> new Profile(5, 5, 80, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case GUYANA -> new Profile(5, 5, 65, "presidential_parliamentary", Allocation.PROPORTIONAL); // 65 directly elected seats
            case CYPRUS -> new Profile(5, 5, 56, "presidential_parliamentary", Allocation.PROPORTIONAL); // 56 currently elected; 24 reserved seats are vacant
            case JAPAN -> new Profile(4, 4, 465, "parliamentary_presidential", Allocation.MIXED);
            default -> DEFAULT;
        };
    }
}
