package dev.kusyaka.elections_mod.data;

public final class PoliticalDataTest {
    public static void main(String[] args) {
        int nationCount = PoliticalData.selectableNations().size();
        int postSplitNationCount = PoliticalData.selectableNations(true).size();
        if (nationCount != 60)
            throw new AssertionError("Expected 60 selectable nations before the Yugoslavia split, got " + nationCount);
        if (postSplitNationCount != 61)
            throw new AssertionError("Expected 61 selectable nations after the Yugoslavia split, got " + postSplitNationCount);
        if (!PoliticalData.selectableNations().contains(PoliticalData.Nation.YUGOSLAVIA)
                || PoliticalData.selectableNations().contains(PoliticalData.Nation.SERBIA)
                || PoliticalData.selectableNations().contains(PoliticalData.Nation.MONTENEGRO))
            throw new AssertionError("Before the split, Yugoslavia must replace Serbia and Montenegro in the nation selector");
        if (PoliticalData.selectableNations(true).contains(PoliticalData.Nation.YUGOSLAVIA)
                || !PoliticalData.selectableNations(true).contains(PoliticalData.Nation.SERBIA)
                || !PoliticalData.selectableNations(true).contains(PoliticalData.Nation.MONTENEGRO))
            throw new AssertionError("After the split, Serbia and Montenegro must replace Yugoslavia in the nation selector");
        for (PoliticalData.Nation nation : PoliticalData.Nation.values()) {
            for (PoliticalData.Gender gender : PoliticalData.Gender.values()) {
                int expected = nation == PoliticalData.Nation.BALTIC_STATES || isNewNation(nation) ? 10 : 30;
                if (PoliticalData.names(nation, gender).size() < expected)
                    throw new AssertionError("Unexpected given-name count for " + nation + " / " + gender + ": " + PoliticalData.names(nation, gender).size());
                if (PoliticalData.surnames(nation, gender).size() < expected)
                    throw new AssertionError("Too few surnames for " + nation + " / " + gender);
                if (isNewNation(nation)) {
                    if (PoliticalData.names(nation, gender).size() != 10
                            || PoliticalData.names(nation, gender).stream().distinct().count() != 10)
                        throw new AssertionError("New nation must have ten unique given names: " + nation + " / " + gender);
                    if (PoliticalData.surnames(nation, gender).size() != 10
                            || PoliticalData.surnames(nation, gender).stream().distinct().count() != 10)
                        throw new AssertionError("New nation must have ten unique surnames: " + nation + " / " + gender);
                }
            }
            if (PoliticalData.ideologies(nation).isEmpty()) throw new AssertionError("No ideologies: " + nation);
        }
        if (PoliticalData.selectableNations().contains(PoliticalData.Nation.BALTIC_STATES))
            throw new AssertionError("Legacy Baltic States entry must not be selectable");
        for (PoliticalData.Nation nation : new PoliticalData.Nation[]{PoliticalData.Nation.MOROCCO,
                PoliticalData.Nation.EGYPT, PoliticalData.Nation.JORDAN, PoliticalData.Nation.LEBANON}) {
            var ideologies = PoliticalData.ideologies(nation);
            if (!ideologies.contains("arab_socialism") || !ideologies.contains("arab_liberalism")
                    || !ideologies.contains("arab_conservatism") || !ideologies.contains("moderate_islamism")
                    || !ideologies.contains("arab_social_democracy") || !ideologies.contains("arab_nationalism"))
                throw new AssertionError("Missing common Arab ideology for " + nation);
            if (ideologies.contains("shia_islamism") != (nation != PoliticalData.Nation.JORDAN))
                throw new AssertionError("Shia ideology restriction is wrong for " + nation);
            if (ideologies.contains("salafism") != (nation == PoliticalData.Nation.EGYPT))
                throw new AssertionError("Salafism restriction is wrong for " + nation);
        }
        var israel = PoliticalData.ideologies(PoliticalData.Nation.ISRAEL);
        if (!israel.contains("religious_zionism") || !israel.contains("ultraorthodox_conservatism")
                || israel.stream().anyMatch(value -> value.startsWith("arab_")))
            throw new AssertionError("Israeli setup ideology list is incorrect");
        if (!PoliticalData.electionIdeologies(PoliticalData.Nation.ISRAEL).contains("arab_liberalism"))
            throw new AssertionError("Israeli national elections must include Arab party options");
        java.util.Random random = new java.util.Random(12345L);
        java.util.Set<String> variations = new java.util.HashSet<>();
        for (int i = 0; i < 1000; i++) variations.add(PoliticalData.randomParty("liberalism", random));
        if (variations.size() != 50) throw new AssertionError("Party variation count should cover 50 suffixes, got " + variations.size());
        System.out.println("PoliticalDataTest passed: " + nationCount + " selectable nations, names for both genders, 50 party variations.");
    }

    private static boolean isNewNation(PoliticalData.Nation nation) {
        return switch (nation) {
            case ISRAEL, SLOVENIA, MOROCCO, EGYPT, JORDAN, LEBANON, KAZAKHSTAN, KYRGYZSTAN,
                    UZBEKISTAN, MONGOLIA, PORTUGAL, MACEDONIA, MONTENEGRO, DENMARK, FINLAND,
                    SWEDEN, NORWAY, IRELAND, BRAZIL, COLOMBIA, VENEZUELA, ARGENTINA, LATVIA,
                    LITHUANIA, ESTONIA -> true;
            default -> false;
        };
    }
}
