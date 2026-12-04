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
        check(NationElectionData.forNation(PoliticalData.Nation.RUSSIA).leadershipTermYears() == 4,
                "Existing nations must preserve the four-year default");
        System.out.println("NationElectionDataTest passed");
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
