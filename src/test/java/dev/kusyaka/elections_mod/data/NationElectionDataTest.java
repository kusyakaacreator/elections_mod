package dev.kusyaka.elections_mod.data;

public final class NationElectionDataTest {
    public static void main(String[] args) {
        var mexico = NationElectionData.forNation(PoliticalData.Nation.MEXICO);
        check(mexico.leadershipTermYears() == 6 && mexico.parliamentTermYears() == 3 && mexico.parliamentSeats() == 500,
                "Mexico should use six-year presidential and three-year chamber cycles");
        var japan = NationElectionData.forNation(PoliticalData.Nation.JAPAN);
        check(japan.defaultGovernmentSystem().equals("parliamentary_presidential") && japan.parliamentSeats() == 465
                        && japan.allocation() == NationElectionData.Allocation.MIXED,
                "Japan should be configured as parliamentary with a mixed 465-seat lower house");
        check(NationElectionData.forNation(PoliticalData.Nation.BOLIVIA).parliamentSeats() == 130,
                "Bolivia should model its 130-seat lower chamber, not combine both chambers");
        check(NationElectionData.forNation(PoliticalData.Nation.URUGUAY).parliamentSeats() == 99,
                "Uruguay should model its 99-seat lower chamber");
        check(NationElectionData.forNation(PoliticalData.Nation.CYPRUS).parliamentSeats() == 56,
                "Cyprus should model its 56 elected lower-chamber seats");
        check(NationElectionData.forNation(PoliticalData.Nation.GUATEMALA).allocation()
                        == NationElectionData.Allocation.MIXED,
                "Guatemala should use a mixed electoral-system preset");
        check(NationElectionData.forNation(PoliticalData.Nation.HAITI).parliamentTermYears() == 4,
                "Haiti's lower-chamber term should be four years");
        check(NationElectionData.forNation(PoliticalData.Nation.PANAMA).allocation()
                        == NationElectionData.Allocation.MIXED,
                "Panama should use a parallel/mixed seat model");
        var jamaica = NationElectionData.forNation(PoliticalData.Nation.JAMAICA);
        check(jamaica.defaultGovernmentSystem().equals("parliamentary_presidential")
                && jamaica.allocation() == NationElectionData.Allocation.MAJORITARIAN_PROXY,
                "Jamaica should use a parliamentary and majoritarian approximation");
        check(NationElectionData.forNation(PoliticalData.Nation.GUYANA).defaultGovernmentSystem()
                        .equals("presidential_parliamentary"),
                "Guyana should use its presidential system preset");
        check(NationElectionData.forNation(PoliticalData.Nation.RUSSIA).leadershipTermYears() == 6,
                "Russia should use its six-year presidential term");
        check(NationElectionData.forNation(PoliticalData.Nation.ARMENIA).leadershipTermYears() == 7
                        && NationElectionData.forNation(PoliticalData.Nation.ARMENIA).parliamentTermYears() == 5,
                "Armenia should use the seven-year presidential term and five-year Parliament cycle");
        check(NationElectionData.forNation(PoliticalData.Nation.AZERBAIJAN).leadershipTermYears() == 7
                        && NationElectionData.forNation(PoliticalData.Nation.AZERBAIJAN).parliamentTermYears() == 5,
                "Azerbaijan should use seven-year presidential and five-year parliamentary cycles");
        check(NationElectionData.forNation(PoliticalData.Nation.EL_SALVADOR).parliamentTermYears() == 3,
                "El Salvador should use its three-year Legislative Assembly cycle");
        check(NationElectionData.forNation(PoliticalData.Nation.AUSTRIA).parliamentTermYears() == 5,
                "Austria should use its five-year National Council cycle");
        check(NationElectionData.forNation(PoliticalData.Nation.SLOVENIA).leadershipTermYears() == 5
                        && NationElectionData.forNation(PoliticalData.Nation.SLOVENIA).parliamentTermYears() == 4,
                "Slovenia should use separate presidential and parliamentary cycles");
        check(NationElectionData.forNation(PoliticalData.Nation.SWITZERLAND_GERMAN).parliamentSeats() == 200,
                "Swiss calendars should model the 200-seat National Council");
        check(NationElectionData.forNation(PoliticalData.Nation.LUXEMBOURG_FRENCH).parliamentSeats() == 60,
                "Luxembourg should use its 60-seat Chamber of Deputies");
        var generic = new NationElectionData.Profile(4, 4, 180, "presidential_parliamentary", NationElectionData.Allocation.PROPORTIONAL);
        for (PoliticalData.Nation nation : PoliticalData.Nation.values()) {
            var profile = NationElectionData.forNation(nation);
            check(profile != null && !profile.equals(generic),
                    "Every country/autonomy needs an explicit election cycle instead of the generic fallback: " + nation);
        }
        System.out.println("NationElectionDataTest passed");
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
