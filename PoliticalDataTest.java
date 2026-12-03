package dev.kusyaka.elections_mod.data;

public final class PoliticalDataTest {
    public static void main(String[] args) {
        int nationCount = PoliticalData.Nation.values().length;
        if (nationCount != 37) throw new AssertionError("Expected all selectable nations, got " + nationCount);
        for (PoliticalData.Nation nation : PoliticalData.Nation.values()) {
            for (PoliticalData.Gender gender : PoliticalData.Gender.values()) {
                int expected = nation == PoliticalData.Nation.BALTIC_STATES ? 10 : 30;
                if (PoliticalData.names(nation, gender).size() < expected)
                    throw new AssertionError("Unexpected given-name count for " + nation + " / " + gender + ": " + PoliticalData.names(nation, gender).size());
                if (PoliticalData.surnames(nation, gender).size() < expected)
                    throw new AssertionError("Too few surnames for " + nation + " / " + gender);
            }
            if (PoliticalData.ideologies(nation).isEmpty()) throw new AssertionError("No ideologies: " + nation);
        }
        java.util.Random random = new java.util.Random(12345L);
        java.util.Set<String> variations = new java.util.HashSet<>();
        for (int i = 0; i < 1000; i++) variations.add(PoliticalData.randomParty("liberalism", random));
        if (variations.size() != 50) throw new AssertionError("Party variation count should cover 50 suffixes, got " + variations.size());
        System.out.println("PoliticalDataTest passed: " + nationCount + " nations, names for both genders, 50 party variations.");
    }
}
