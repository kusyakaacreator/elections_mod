package dev.kusyaka.elections_mod.data;

public final class PortraitDataTest {
    public static void main(String[] args) {
        check(PortraitData.available(PoliticalData.Nation.USA, PoliticalData.Gender.MALE, 35).contains("man_usa"),
                "USA male portraits must include USA-specific faces");
        check(PortraitData.available(PoliticalData.Nation.RUSSIA, PoliticalData.Gender.MALE, 40).contains("man_ru"),
                "Russian male portraits must include the Russia-specific face");
        check(PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 65).contains("man50_70_4"),
                "Older male pool must include the 50-70 portraits");
        check(!PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 65).contains("man30_40"),
                "Older male pool must not include 30-40 portraits");
        check(PortraitData.available(PoliticalData.Nation.CANADA, PoliticalData.Gender.MALE, 35).contains("man30_40_us"),
                "Younger anglophone male pool must include dedicated portraits");
        check(PortraitData.available(PoliticalData.Nation.CANADA, PoliticalData.Gender.FEMALE, 35).contains("woman30_40_us"),
                "Anglophone female pool must include dedicated portraits");
        var germanYoungMale = PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 35);
        var germanMiddleMale = PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 45);
        var germanOlderMale = PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 65);
        var germanYoungFemale = PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.FEMALE, 35);
        check(germanYoungMale.contains("skin6_male30_50_01") && germanYoungMale.contains("skin6_male30_50_08"),
                "All new 30-50 male portraits must be in the younger male pool");
        check(germanMiddleMale.contains("skin6_male30_50_01"),
                "New 30-50 male portraits must also be available to 40-49 year-old characters");
        check(germanOlderMale.contains("skin6_male50_70_01") && germanOlderMale.contains("skin6_male50_70_03"),
                "All new 50-70 male portraits must be in the older male pool");
        check(germanYoungFemale.contains("skin6_female30_50_01") && germanYoungFemale.contains("skin6_female30_50_07"),
                "All new 30-50 female portraits must be available in the generic female pool");
        check(!PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.FEMALE, 65)
                        .contains("skin6_female30_50_01"),
                "30-50 female portraits must not appear in the 50-70 pool");
        check(!PortraitData.available(PoliticalData.Nation.FRANCE, PoliticalData.Gender.FEMALE, 35).contains("woman30_40_us"),
                "French female pool must not include anglophone-only portraits");
        check(!PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 65).stream().anyMatch(id -> id.startsWith("comand")),
                "Commander portraits must not be included in politician pools");
        for (PoliticalData.Nation nation : new PoliticalData.Nation[]{PoliticalData.Nation.MOROCCO, PoliticalData.Nation.EGYPT,
                PoliticalData.Nation.JORDAN, PoliticalData.Nation.LEBANON}) {
            var pool = PortraitData.available(nation, PoliticalData.Gender.MALE, 35);
            check(pool.contains("arab30_40"), "Arab pool must use supplied Arab portraits: " + nation);
            check(!pool.contains("man30_40"), "Arab pool must not use the generic European male pool: " + nation);
            check(pool.stream().noneMatch(id -> id.startsWith("skin6_male")),
                    "New generic male portraits must not leak into Arab pools: " + nation);
        }
        for (PoliticalData.Nation nation : new PoliticalData.Nation[]{PoliticalData.Nation.KAZAKHSTAN, PoliticalData.Nation.KYRGYZSTAN,
                PoliticalData.Nation.UZBEKISTAN, PoliticalData.Nation.MONGOLIA}) {
            var male = PortraitData.available(nation, PoliticalData.Gender.MALE, 35);
            var female = PortraitData.available(nation, PoliticalData.Gender.FEMALE, 35);
            check(male.contains("asian30_40") && !male.contains("man30_40"), "Asian men must not use generic male portraits: " + nation);
            check(male.stream().noneMatch(id -> id.startsWith("skin6_male")),
                    "New generic male portraits must not leak into Asian pools: " + nation);
            check(female.contains("asianW30_40") && !female.contains("woman30_40"), "Asian women must use dedicated portraits: " + nation);
            check(female.stream().noneMatch(id -> id.startsWith("skin6_female")),
                    "New generic female portraits must not leak into Asian pools: " + nation);
        }
        for (PoliticalData.Nation nation : new PoliticalData.Nation[]{PoliticalData.Nation.SPAIN, PoliticalData.Nation.PORTUGAL,
                PoliticalData.Nation.BRAZIL, PoliticalData.Nation.COLOMBIA, PoliticalData.Nation.VENEZUELA, PoliticalData.Nation.ARGENTINA,
                PoliticalData.Nation.MEXICO, PoliticalData.Nation.CHILE, PoliticalData.Nation.PERU, PoliticalData.Nation.BOLIVIA,
                PoliticalData.Nation.URUGUAY, PoliticalData.Nation.PANAMA, PoliticalData.Nation.GUATEMALA,
                PoliticalData.Nation.DOMINICAN_REPUBLIC, PoliticalData.Nation.HAITI, PoliticalData.Nation.SURINAME,
                PoliticalData.Nation.PARAGUAY, PoliticalData.Nation.GUYANA}) {
            check(PortraitData.available(nation, PoliticalData.Gender.MALE, 35).contains("latino30_40"), "Missing Latino male pool: " + nation);
            check(PortraitData.available(nation, PoliticalData.Gender.FEMALE, 35).contains("latinow30_40"), "Missing Latina female pool: " + nation);
            check(PortraitData.available(nation, PoliticalData.Gender.MALE, 65).contains("latino50_70"), "Missing older Latino male pool: " + nation);
            check(PortraitData.available(nation, PoliticalData.Gender.FEMALE, 65).contains("latinow50_70"), "Missing older Latina female pool: " + nation);
        }
        for (PoliticalData.Nation nation : new PoliticalData.Nation[]{PoliticalData.Nation.GEORGIA,
                PoliticalData.Nation.ARMENIA, PoliticalData.Nation.AZERBAIJAN}) {
            var caucasusMale = PortraitData.available(nation, PoliticalData.Gender.MALE, 35);
            var caucasusFemale = PortraitData.available(nation, PoliticalData.Gender.FEMALE, 35);
            check(caucasusMale.stream().anyMatch(id -> id.startsWith("kavkaz30_40")),
                    "Caucasus male portraits must be available: " + nation);
            check(caucasusMale.contains("man30_40"), "White male portraits must remain in the mixed pool: " + nation);
            check(caucasusFemale.contains("kavkazW30_40"), "Caucasus female portraits must be available: " + nation);
        }
        check(PortraitData.available(PoliticalData.Nation.RUSSIA, PoliticalData.Gender.MALE, 35).stream()
                        .noneMatch(id -> id.startsWith("kavkaz30_40")),
                "Caucasus portraits should not be part of the general Russian candidate pool");
        int samples = 10_000;
        java.util.Random caucasusRandom = new java.util.Random(2207L);
        int caucasusDraws = 0;
        for (int i = 0; i < samples; i++) {
            if (PortraitData.random(PoliticalData.Nation.RUSSIA, PoliticalData.Gender.MALE, 35, caucasusRandom)
                    .startsWith("kavkaz")) caucasusDraws++;
        }
        check(caucasusDraws <= 300, "Russian candidate Caucasus portraits should remain rare (2% target), got " + caucasusDraws);
        var pickerOrder = PortraitData.selectionOrder(PoliticalData.Nation.UKRAINE, PoliticalData.Gender.MALE, 35,
                new java.util.Random(77L));
        check(pickerOrder.get(pickerOrder.size() - 1).startsWith("skin5_ukraine_")
                        || pickerOrder.get(pickerOrder.size() - 1).endsWith("_ru"),
                "Country-specific Ukraine/Russia portraits should appear at the end of the portrait picker");
        boolean encounteredCountrySpecific = false;
        for (String portrait : pickerOrder) {
            boolean specific = portrait.startsWith("skin5_russia_") || portrait.startsWith("skin5_ukraine_")
                    || portrait.matches(".*_(ukr|ua|ru|rus|bel|by|us|usa|pl|de|fr|es|it|pt|tr|jp|br)(?:_[0-9]+)?$");
            if (specific) encounteredCountrySpecific = true;
            else check(!encounteredCountrySpecific,
                    "General portraits must be listed before country-specific suffix portraits");
        }
        java.util.Set<String> uniquePortraits = new java.util.HashSet<>();
        java.util.Random uniqueRandom = new java.util.Random(7701L);
        for (int i = 0; i < 20; i++) {
            PortraitData.randomUnique(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 35,
                    uniqueRandom, uniquePortraits);
        }
        check(uniquePortraits.size() == 20, "Initial generated politician roster should avoid repeated portraits");
        for (PoliticalData.Nation nation : new PoliticalData.Nation[]{PoliticalData.Nation.SPAIN, PoliticalData.Nation.PORTUGAL}) {
            var iberianMale = PortraitData.available(nation, PoliticalData.Gender.MALE, 35);
            check(iberianMale.contains("latino30_40"), "Iberian pool must retain Latino portraits: " + nation);
            check(iberianMale.contains("man30_40_3"), "Iberian pool must include a small number of white male portraits: " + nation);
            check(iberianMale.contains("skin6_male30_50_01"), "Iberian pool must include selected new portraits: " + nation);
        }
        var brazilYounger = PortraitData.available(PoliticalData.Nation.BRAZIL, PoliticalData.Gender.MALE, 35);
        check(brazilYounger.contains("latino30_40") && brazilYounger.contains("man30_40_2")
                        && brazilYounger.contains("man30_40_21"),
                "Brazil must mix Latino and selected lighter male portraits");
        check(brazilYounger.contains("skin6_male30_50_01") && brazilYounger.contains("skin6_male30_50_08"),
                "Brazil must include the new mixed-population male portrait pack");
        check(!PortraitData.available(PoliticalData.Nation.ARGENTINA, PoliticalData.Gender.MALE, 35).contains("man30_40_2"),
                "Brazil-reserved lighter portraits must not leak into other Latino nations");
        check(!PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 35).contains("man30_40_2"),
                "Brazil-reserved lighter portraits must not leak into generic European pools");
        var brazilOlder = PortraitData.available(PoliticalData.Nation.BRAZIL, PoliticalData.Gender.MALE, 65);
        check(brazilOlder.contains("latino50_70") && brazilOlder.contains("man50_70_1"),
                "Brazil must also mix older Latino and lighter male portraits");
        check(!PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 65).contains("man50_70_1"),
                "Brazil-reserved older portraits must not leak into generic nations");
        // Randomly generated male politicians should overwhelmingly receive clean-shaven portraits.
        java.util.Random cleanShaveRandom = new java.util.Random(85015L);
        int cleanShaven = 0;
        for (int i = 0; i < samples; i++) {
            String portrait = PortraitData.random(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 35, cleanShaveRandom);
            if (java.util.Set.of("man30_40", "man30_40_3", "skin6_male30_50_01", "skin6_male30_50_02",
                    "skin6_male30_50_05", "skin6_male30_50_06", "skin6_male30_50_07").contains(portrait)) cleanShaven++;
        }
        check(cleanShaven >= 8_300, "At least 85% of generated male portraits should be clean-shaven; got " + cleanShaven);
        check(PortraitData.available(PoliticalData.Nation.JAPAN, PoliticalData.Gender.MALE, 35).contains("asian30_40"),
                "Japan should use Asian male portraits");
        check(PortraitData.available(PoliticalData.Nation.JAPAN, PoliticalData.Gender.FEMALE, 35).contains("asianW30_40"),
                "Japan should use Asian female portraits");
        check(!PortraitData.available(PoliticalData.Nation.ISRAEL, PoliticalData.Gender.MALE, 35).contains("arab30_40"),
                "Israel must not automatically be classified as an Arab country");
        check(PortraitData.isAllowed(PoliticalData.Nation.USA, PoliticalData.Gender.MALE, 36, "man_usa"),
                "Valid selected portrait should pass validation");
        check(!PortraitData.isAllowed(PoliticalData.Nation.GERMANY, PoliticalData.Gender.FEMALE, 36, "man_usa"),
                "Portrait from another gender/nation pool should be rejected");
        check(PortraitData.available(PoliticalData.Nation.BOTSWANA, PoliticalData.Gender.MALE, 35).contains("skin5_african_male30_40_01"),
                "African male portrait pack must be used for African nations");
        check(PortraitData.available(PoliticalData.Nation.BOTSWANA, PoliticalData.Gender.MALE, 35).stream()
                        .noneMatch(id -> id.startsWith("skin6_male")),
                "New generic male portraits must not leak into African pools");
        check(PortraitData.available(PoliticalData.Nation.BOTSWANA, PoliticalData.Gender.FEMALE, 35).stream()
                        .noneMatch(id -> id.startsWith("skin6_female")),
                "New generic female portraits must not leak into African pools");
        check(PortraitData.available(PoliticalData.Nation.RUSSIA, PoliticalData.Gender.MALE, 35).contains("skin5_russia_male30_40"),
                "Russian-specific new portrait must be available");
        check(!PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 35).contains("skin5_postwar_30_50_01"),
                "Post-war portraits must not be available to player characters");
        java.nio.file.Path portraitDir = java.nio.file.Path.of("src/main/resources/assets/elections_mod/textures/gui/portraits");
        for (int i = 1; i <= 7; i++) check(java.nio.file.Files.isRegularFile(portraitDir.resolve(String.format("skin6_female30_50_%02d.png", i))),
                "Missing skins6 female portrait " + i);
        for (int i = 1; i <= 8; i++) check(java.nio.file.Files.isRegularFile(portraitDir.resolve(String.format("skin6_male30_50_%02d.png", i))),
                "Missing skins6 male 30-50 portrait " + i);
        for (int i = 1; i <= 3; i++) check(java.nio.file.Files.isRegularFile(portraitDir.resolve(String.format("skin6_male50_70_%02d.png", i))),
                "Missing skins6 male 50-70 portrait " + i);
        check(PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.FEMALE, 35)
                        .contains("skin65_female30_50_01"),
                "The new skins6.5 female 30-50 portrait must be available to age-appropriate generic pools");
        check(!PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.FEMALE, 65)
                        .contains("skin65_female30_50_01"),
                "The new female 30-50 portrait must not appear for senior characters");
        for (String id : java.util.List.of("skin65_female60_70_01", "skin65_female60_70_02",
                "skin65_female60_70_03", "skin65_female60_70_04")) {
            check(PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.FEMALE, 65).contains(id),
                    "Missing skins6.5 senior female portrait from the age-appropriate pool: " + id);
        }
        check(PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 35)
                        .contains("skin65_male30_50_01"),
                "The new skins6.5 male 30-50 portrait must be available to age-appropriate generic pools");
        check(!PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 65)
                        .contains("skin65_male30_50_01"),
                "The new male 30-50 portrait must not appear for senior characters");
        for (String id : java.util.List.of("skin65_male60_70_01", "skin65_male60_70_02",
                "skin65_male60_70_03", "skin65_male60_70_04")) {
            check(PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 65).contains(id),
                    "Missing skins6.5 senior male portrait from the age-appropriate pool: " + id);
        }
        for (PoliticalData.Nation nation : new PoliticalData.Nation[]{PoliticalData.Nation.MOROCCO,
                PoliticalData.Nation.EGYPT, PoliticalData.Nation.JAPAN, PoliticalData.Nation.KAZAKHSTAN,
                PoliticalData.Nation.NIGERIA, PoliticalData.Nation.SOUTH_AFRICA}) {
            for (PoliticalData.Gender gender : PoliticalData.Gender.values()) {
                for (int age : new int[]{35, 65}) {
                    check(PortraitData.available(nation, gender, age).stream().noneMatch(id -> id.startsWith("skin65_")),
                            "Generic skins6.5 portraits must not leak into dedicated cultural pools: " + nation);
                }
            }
        }
        java.util.Random skins65Random = new java.util.Random(6501L);
        java.util.Set<String> skins65CleanPool = new java.util.HashSet<>();
        for (int i = 0; i < 2_000; i++) {
            skins65CleanPool.add(PortraitData.random(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 65, skins65Random));
        }
        check(skins65CleanPool.contains("skin65_male60_70_04"),
                "The clean-shaven senior skins6.5 portrait should be eligible for generated politicians");
        for (String id : java.util.List.of("skin65_female30_50_01", "skin65_female60_70_01",
                "skin65_female60_70_02", "skin65_female60_70_03", "skin65_female60_70_04",
                "skin65_male30_50_01", "skin65_male60_70_01", "skin65_male60_70_02",
                "skin65_male60_70_03", "skin65_male60_70_04")) {
            check(java.nio.file.Files.isRegularFile(portraitDir.resolve(id + ".png")),
                    "Missing skins6.5 portrait texture: " + id);
        }
        for (PoliticalData.Nation nation : PoliticalData.Nation.values()) {
            for (PoliticalData.Gender gender : PoliticalData.Gender.values()) {
                for (int age : new int[]{35, 45, 65}) {
                    for (String id : PortraitData.available(nation, gender, age)) {
                        if (!java.nio.file.Files.isRegularFile(portraitDir.resolve(id + ".png")))
                            throw new AssertionError("Missing portrait texture for " + nation + " / " + gender + " / " + age + ": " + id);
                    }
                }
            }
        }
        System.out.println("PortraitDataTest passed, including portrait resource coverage.");
    }
    private static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
}
