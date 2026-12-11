package dev.kusyaka.elections_mod.data;

public final class PoliticalDataTest {
    public static void main(String[] args) {
        int nationCount = PoliticalData.selectableNations().size();
        int postSplitNationCount = PoliticalData.selectableNations(true).size();
        if (nationCount != 101)
            throw new AssertionError("Expected 101 selectable nations before the Yugoslavia split, got " + nationCount);
        if (postSplitNationCount != 102)
            throw new AssertionError("Expected 102 selectable nations after the Yugoslavia split, got " + postSplitNationCount);
        if (!PoliticalData.selectableNations().contains(PoliticalData.Nation.YUGOSLAVIA)
                || PoliticalData.selectableNations().contains(PoliticalData.Nation.SERBIA)
                || PoliticalData.selectableNations().contains(PoliticalData.Nation.MONTENEGRO))
            throw new AssertionError("Before the split, Yugoslavia must replace Serbia and Montenegro in the nation selector");
        if (PoliticalData.selectableNations(true).contains(PoliticalData.Nation.YUGOSLAVIA)
                || !PoliticalData.selectableNations(true).contains(PoliticalData.Nation.SERBIA)
                || !PoliticalData.selectableNations(true).contains(PoliticalData.Nation.MONTENEGRO))
            throw new AssertionError("After the split, Serbia and Montenegro must replace Yugoslavia in the nation selector");
        PoliticalData.Nation[] stage7Nations = {PoliticalData.Nation.MEXICO, PoliticalData.Nation.CHILE,
                PoliticalData.Nation.PERU, PoliticalData.Nation.BOLIVIA, PoliticalData.Nation.URUGUAY,
                PoliticalData.Nation.PANAMA, PoliticalData.Nation.GUATEMALA, PoliticalData.Nation.DOMINICAN_REPUBLIC,
                PoliticalData.Nation.HAITI, PoliticalData.Nation.JAMAICA, PoliticalData.Nation.SURINAME,
                PoliticalData.Nation.PARAGUAY, PoliticalData.Nation.GUYANA, PoliticalData.Nation.CYPRUS,
                PoliticalData.Nation.JAPAN, PoliticalData.Nation.ECUADOR, PoliticalData.Nation.HONDURAS,
                PoliticalData.Nation.TUNISIA, PoliticalData.Nation.ALGERIA, PoliticalData.Nation.NICARAGUA,
                PoliticalData.Nation.BELIZE, PoliticalData.Nation.COSTA_RICA, PoliticalData.Nation.EL_SALVADOR,
                PoliticalData.Nation.SOUTH_KOREA, PoliticalData.Nation.PHILIPPINES, PoliticalData.Nation.PAPUA_NEW_GUINEA,
                PoliticalData.Nation.BARBADOS, PoliticalData.Nation.DOMINICA, PoliticalData.Nation.TRINIDAD_AND_TOBAGO,
                PoliticalData.Nation.BOTSWANA, PoliticalData.Nation.SOUTH_AFRICA, PoliticalData.Nation.TANZANIA,
                PoliticalData.Nation.NIGERIA, PoliticalData.Nation.ETHIOPIA, PoliticalData.Nation.GUINEA,
                PoliticalData.Nation.ZAMBIA, PoliticalData.Nation.BENIN, PoliticalData.Nation.NIGER,
                PoliticalData.Nation.CHAD, PoliticalData.Nation.GAMBIA, PoliticalData.Nation.NAMIBIA};
        for (PoliticalData.Nation nation : stage7Nations) {
            if (!PoliticalData.selectableNations().contains(nation)) throw new AssertionError("New nation is not selectable: " + nation);
            if (PoliticalData.ideologies(nation).size() < 5) throw new AssertionError("Missing country ideology pool: " + nation);
            NationElectionData.Profile profile = NationElectionData.forNation(nation);
            if (profile.parliamentSeats() < 40 || profile.parliamentSeats() > 650) throw new AssertionError("Invalid seat count: " + nation);
        }
        PoliticalData.Nation[] supplementalNations = {
                PoliticalData.Nation.RUSSIA, PoliticalData.Nation.BELARUS, PoliticalData.Nation.UKRAINE,
                PoliticalData.Nation.POLAND, PoliticalData.Nation.USA, PoliticalData.Nation.FRANCE,
                PoliticalData.Nation.GERMANY, PoliticalData.Nation.ITALY, PoliticalData.Nation.SPAIN,
                PoliticalData.Nation.PORTUGAL, PoliticalData.Nation.BRAZIL, PoliticalData.Nation.ISRAEL,
                PoliticalData.Nation.SERBIA, PoliticalData.Nation.ROMANIA, PoliticalData.Nation.HUNGARY,
                PoliticalData.Nation.CANADA
        };
        for (PoliticalData.Nation nation : supplementalNations) {
            if (SupplementalNameData.extraNames(nation, PoliticalData.Gender.MALE).size() < 20
                    || SupplementalNameData.extraNames(nation, PoliticalData.Gender.FEMALE).size() < 20
                    || SupplementalNameData.extraSurnames(nation).size() < 20) {
                throw new AssertionError("Supplemental name pool must contain at least 20 distinct names and surnames: " + nation);
            }
        }
        for (PoliticalData.Nation nation : new PoliticalData.Nation[]{PoliticalData.Nation.RUSSIA,
                PoliticalData.Nation.BELARUS, PoliticalData.Nation.UKRAINE, PoliticalData.Nation.POLAND}) {
            if (JewishNameData.names(nation, PoliticalData.Gender.MALE).size() != 3
                    || JewishNameData.names(nation, PoliticalData.Gender.FEMALE).size() != 3
                    || JewishNameData.surnames(nation).size() != 8) {
                throw new AssertionError("Jewish name pool mismatch for " + nation);
            }
        }
        if (RussianMountainNameData.names(PoliticalData.Gender.MALE).size() < 20
                || RussianMountainNameData.names(PoliticalData.Gender.FEMALE).size() < 20
                || RussianMountainNameData.surnames(PoliticalData.Gender.MALE).size() < 20) {
            throw new AssertionError("Russian mountain resident name pool is incomplete");
        }
        for (PoliticalData.Nation nation : PoliticalData.Nation.values()) {
            for (PoliticalData.Gender gender : PoliticalData.Gender.values()) {
                boolean african = AfricanNameData.supports(nation);
                int expectedNames = nation == PoliticalData.Nation.BALTIC_STATES ? 10 : african ? 15 : 25;
                int expectedSurnames = nation == PoliticalData.Nation.BALTIC_STATES ? 10 : african ? 30 : 25;
                if (PoliticalData.names(nation, gender).size() < expectedNames)
                    throw new AssertionError("Unexpected given-name count for " + nation + " / " + gender + ": " + PoliticalData.names(nation, gender).size());
                if (PoliticalData.surnames(nation, gender).size() < expectedSurnames)
                    throw new AssertionError("Too few surnames for " + nation + " / " + gender + ": " + PoliticalData.surnames(nation, gender).size());
                if (PoliticalData.names(nation, gender).stream().distinct().count() != PoliticalData.names(nation, gender).size())
                    throw new AssertionError("Duplicate given names for " + nation + " / " + gender);
                if (PoliticalData.surnames(nation, gender).stream().distinct().count() != PoliticalData.surnames(nation, gender).size())
                    throw new AssertionError("Duplicate surnames for " + nation + " / " + gender);
            }
            if (PoliticalData.ideologies(nation).isEmpty()) throw new AssertionError("No ideologies: " + nation);
        }
        for (PoliticalData.Nation nation : new PoliticalData.Nation[]{PoliticalData.Nation.BELARUS, PoliticalData.Nation.UKRAINE}) {
            for (PoliticalData.Gender gender : PoliticalData.Gender.values()) {
                if (PoliticalData.names(nation, gender).size() < 50 || PoliticalData.surnames(nation, gender).size() < 60)
                    throw new AssertionError("Belarus/Ukraine must include their own national names and surnames: " + nation + " / " + gender);
            }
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
        java.util.Random caucasusNameRandom = new java.util.Random(2207L);
        int caucasusNameCount = 0;
        var caucasusGivenNames = java.util.Set.copyOf(RussianMountainNameData.names(PoliticalData.Gender.MALE));
        var caucasusSurnames = java.util.Set.copyOf(RussianMountainNameData.surnames(PoliticalData.Gender.MALE));
        for (int i = 0; i < 10_000; i++) {
            String generated = PoliticalData.randomName(PoliticalData.Nation.RUSSIA, PoliticalData.Gender.MALE, caucasusNameRandom);
            String[] parts = generated.split(" ");
            if (parts.length >= 2 && (caucasusGivenNames.contains(parts[0]) || caucasusSurnames.contains(parts[1]))) caucasusNameCount++;
        }
        if (caucasusNameCount > 300) throw new AssertionError("Caucasus-origin Russian NPC names should remain rare; got " + caucasusNameCount);
        java.util.Set<String> jewishGivenNames = java.util.Set.copyOf(JewishNameData.names(PoliticalData.Nation.RUSSIA, PoliticalData.Gender.MALE));
        java.util.Set<String> jewishSurnames = java.util.Set.copyOf(JewishNameData.surnames(PoliticalData.Nation.RUSSIA));
        int jewishNameCount = 0;
        java.util.Random jewishNameRandom = new java.util.Random(0x4D4F4953L);
        for (int i = 0; i < 10_000; i++) {
            String[] parts = PoliticalData.randomName(PoliticalData.Nation.RUSSIA, PoliticalData.Gender.MALE, jewishNameRandom).split(" ");
            if (parts.length >= 2 && (jewishGivenNames.contains(parts[0]) || jewishSurnames.contains(parts[1]))) jewishNameCount++;
        }
        if (jewishNameCount > 300) throw new AssertionError("Jewish-origin Russian NPC names should remain rare; got " + jewishNameCount);
        if (!PoliticalData.surnames(PoliticalData.Nation.UKRAINE, PoliticalData.Gender.MALE).contains("Шелемаха"))
            throw new AssertionError("Ukraine surname pool must include Шелемаха");

        if (!SupplementalNameData.extraNames(PoliticalData.Nation.RUSSIA, PoliticalData.Gender.MALE).contains("Емельян")
                || !SupplementalNameData.extraSurnames(PoliticalData.Nation.RUSSIA).contains("Гончаров")) {
            throw new AssertionError("Russia must retain its Russian supplemental name pool");
        }
        for (PoliticalData.Nation nation : new PoliticalData.Nation[]{PoliticalData.Nation.BELARUS,
                PoliticalData.Nation.UKRAINE, PoliticalData.Nation.POLAND, PoliticalData.Nation.HUNGARY,
                PoliticalData.Nation.ROMANIA, PoliticalData.Nation.MOLDOVA}) {
            if (SupplementalNameData.extraNames(nation, PoliticalData.Gender.MALE).contains("Емельян")
                    || SupplementalNameData.extraSurnames(nation).contains("Гончаров")) {
                throw new AssertionError("Russian-only supplemental names leaked into " + nation);
            }
        }
        if (!PoliticalData.names(PoliticalData.Nation.BELARUS, PoliticalData.Gender.MALE).contains("Зміцер")
                || !PoliticalData.surnames(PoliticalData.Nation.BELARUS, PoliticalData.Gender.MALE).contains("Каваленка")) {
            throw new AssertionError("Belarus must use its own Belarusian name and surname pools");
        }
        if (!PoliticalData.names(PoliticalData.Nation.UKRAINE, PoliticalData.Gender.MALE).contains("Олександр")
                || !PoliticalData.surnames(PoliticalData.Nation.UKRAINE, PoliticalData.Gender.MALE).contains("Шелемаха")) {
            throw new AssertionError("Ukraine must use its own Ukrainian name and surname pools");
        }

        java.util.Random random = new java.util.Random(12345L);
        java.util.Set<String> variations = new java.util.HashSet<>();
        for (int i = 0; i < 1000; i++) variations.add(PoliticalData.randomParty("liberalism", random));
        if (variations.size() != 50) throw new AssertionError("Party variation count should cover 50 suffixes, got " + variations.size());
        System.out.println("PoliticalDataTest passed: " + nationCount + " selectable nations, names for both genders, 50 party variations.");
    }

}
