package dev.kusyaka.elections_mod.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Portrait pools from supplied skin packs, filtered by gender, age and cultural group. */
public final class PortraitData {
    private PortraitData() {}

    private static final List<String> MALE_30_40 = List.of(
            "man30_40", "man30_40_3", "man30_40_4", "man30_40_5",
            "man30_40_6", "man30_40_7", "man30_40_11", "man30_40_12", "man30_40_13",
            "man30_40_14", "man30_40_15", "man30_40_17", "man30_40_18", "man30_40_19",
            "man30_40_22");
    private static final List<String> MALE_50_70 = List.of(
            "man50_70", "man50_70_3", "man50_70_4");
    // Selected lighter male portraits, mostly clean-shaven with a little facial-hair variety, are reserved for Brazil's mixed pool.
    private static final List<String> BRAZIL_WHITE_MALE_30_40 = List.of(
            "man30_40_2", "man30_40_8", "man30_40_9", "man30_40_10", "man30_40_16",
            "man30_40_20", "man30_40_21");
    private static final List<String> BRAZIL_WHITE_MALE_50_70 = List.of("man50_70", "man50_70_1", "man50_70_2");
    private static final List<String> ARAB_MALE_30_40 = List.of("arab30_40", "arab30_40_1", "arab30_40_2",
            "arab30_40_3", "arab30_40_4", "arab30_40_5", "arab30_40_6", "arab30_40_7", "arab30_40_8");
    private static final List<String> ARAB_MALE_50_70 = List.of("arab50_70", "arab50_70_1", "arab50_70_2",
            "arab50_70_3", "arab50_70_4", "arab50_70_5");
    private static final List<String> ASIAN_MALE_30_40 = List.of("asian30_40", "asian30_40_1", "asian30_40_2",
            "asian30_40_3", "asian30_40_4", "asian30_40_5", "asian30_40_6", "asian30_40_7");
    private static final List<String> ASIAN_MALE_50_70 = List.of("asian50_70", "asian50_70_1", "asian50_70_2",
            "asian50_70_3", "asian50_70_4", "asian50_70_5");
    private static final List<String> ASIAN_FEMALE_30_40 = List.of("asianW30_40", "asianW30_40_1");
    private static final List<String> ASIAN_FEMALE_50_70 = List.of("asianW50_70", "asianW50_70_1");
    private static final List<String> FEMALE_30_40 = List.of(
            "woman30_40", "woman30_40_1", "woman30_40_2", "woman30_40_3", "woman30_40_4",
            "skin5_female30_40_01", "skin5_female30_40_02", "skin5_female30_40_03", "skin5_female30_40_04",
            "skin5_female30_40_05", "skin5_female30_40_06", "skin5_female30_40_07", "skin5_female30_40_08",
            "skin5_female30_40_09", "skin5_female30_40_10", "skin5_female30_40_11", "skin5_female30_40_12",
            "skin5_female30_40_13", "skin5_female30_40_14", "skin5_female30_40_15", "skin5_female30_40_16");
    private static final List<String> FEMALE_50_70 = List.of(
            "woman50_70", "woman50_70_1", "woman50_70_2", "skin5_female50_70_01", "skin5_female50_70_02");
    private static final List<String> SKIN5_MALE_30_40 = List.of(
            "skin5_male30_40_01", "skin5_male30_40_02", "skin5_male30_40_03", "skin5_male30_40_04",
            "skin5_male30_40_05", "skin5_male30_40_06", "skin5_male30_40_07");
    private static final List<String> SKIN5_MALE_40_50 = List.of(
            "skin5_male40_50_01", "skin5_male40_50_02", "skin5_male40_50_03", "skin5_male40_50_04",
            "skin5_male40_50_05", "skin5_male40_50_06", "skin5_male40_50_07");
    private static final List<String> SKIN5_MALE_50_70 = List.of(
            "skin5_male50_70_01", "skin5_male50_70_02", "skin5_male50_70_03", "skin5_male50_70_04",
            "skin5_male50_70_05", "skin5_male50_70_06", "skin5_male50_70_07", "skin5_male50_70_08",
            "skin5_male50_70_09", "skin5_male50_70_10", "skin5_male50_70_11", "skin5_male50_70_12",
            "skin5_male50_70_13", "skin5_male50_70_14", "skin5_male50_70_15");
    // Added from skins6.zip: general-purpose portraits separated by the age bands supplied in the pack.
    private static final List<String> SKIN6_FEMALE_30_50 = List.of(
            "skin6_female30_50_01", "skin6_female30_50_02", "skin6_female30_50_03",
            "skin6_female30_50_04", "skin6_female30_50_05", "skin6_female30_50_06",
            "skin6_female30_50_07");
    private static final List<String> SKIN6_MALE_30_50 = List.of(
            "skin6_male30_50_01", "skin6_male30_50_02", "skin6_male30_50_03", "skin6_male30_50_04",
            "skin6_male30_50_05", "skin6_male30_50_06", "skin6_male30_50_07", "skin6_male30_50_08");
    private static final List<String> SKIN6_MALE_50_70 = List.of(
            "skin6_male50_70_01", "skin6_male50_70_02", "skin6_male50_70_03");
    // Only portraits without visible facial hair are selected for the clean-shaven preference.
    private static final List<String> SKIN6_MALE_30_50_CLEAN = List.of(
            "skin6_male30_50_01", "skin6_male30_50_02", "skin6_male30_50_05",
            "skin6_male30_50_06", "skin6_male30_50_07");
    private static final List<String> SKIN6_MALE_50_70_CLEAN = List.of("skin6_male50_70_02");
    // Imported from skins6.5.zip. Keep the 30-50 and 60-70 age bands separate.
    private static final List<String> SKIN65_FEMALE_30_50 = List.of("skin65_female30_50_01");
    private static final List<String> SKIN65_FEMALE_60_70 = List.of(
            "skin65_female60_70_01", "skin65_female60_70_02", "skin65_female60_70_03", "skin65_female60_70_04");
    private static final List<String> SKIN65_MALE_30_50 = List.of("skin65_male30_50_01");
    private static final List<String> SKIN65_MALE_60_70 = List.of(
            "skin65_male60_70_01", "skin65_male60_70_02", "skin65_male60_70_03", "skin65_male60_70_04");
    // Only the final supplied 60-70 male portrait has no visible facial hair.
    private static final List<String> SKIN65_MALE_60_70_CLEAN = List.of("skin65_male60_70_04");
    private static final List<String> SKIN5_AFRICAN_MALE_30_40 = List.of(
            "skin5_african_male30_40_01", "skin5_african_male30_40_02", "skin5_african_male30_40_03",
            "skin5_african_male30_40_04", "skin5_african_male30_40_05", "skin5_african_male30_40_06",
            "skin5_african_male30_40_07", "skin5_african_male30_40_08", "skin5_african_male30_40_09");
    private static final List<String> SKIN5_AFRICAN_MALE_50_70 = List.of(
            "skin5_african_male50_70_01", "skin5_african_male50_70_02", "skin5_african_male50_70_03");
    private static final List<String> SKIN5_AFRICAN_FEMALE_30_40 = List.of(
            "skin5_african_female30_40_01", "skin5_african_female30_40_02", "skin5_african_female30_40_03");
    private static final List<String> SKIN5_AFRICAN_FEMALE_50_70 = List.of("skin5_african_female50_70_01");
    private static final List<String> ANGLO_MALE_30_40 = List.of("man30_40_us", "man30_40_us1", "man30_40_us2");
    private static final List<String> ANGLO_MALE_50_70 = List.of("man50_70_us");
    private static final List<String> ANGLO_FEMALE_30_40 = List.of("woman30_40_us");
    private static final List<String> USA_MALE = List.of("man_usa", "man_usa_1");
    private static final List<String> RUSSIA_MALE = List.of("man_ru");
    private static final List<String> CAUCASUS_MALE_30_40 = List.of(
            "kavkaz30_40", "kavkaz30_40_1", "kavkaz30_40_2", "kavkaz30_40_3", "kavkaz30_40_4");
    private static final List<String> CAUCASUS_MALE_50_70 = List.of(
            "kavkaz50_70", "kavkaz50_70_1", "kavkaz50_70_2", "kavkaz50_70_3", "kavkaz50_70_4");
    private static final List<String> CAUCASUS_FEMALE_30_40 = List.of("kavkazW30_40", "kavkazW30_40_1");
    private static final List<String> CAUCASUS_FEMALE_50_70 = List.of("kavkazW50_70");
    // A small white/European subset and the new mixed-appearance set are included in Spanish and Portuguese pools.
    private static final List<String> IBERIAN_WHITE_MALE_30_40 = List.of("man30_40_3", "man30_40_4", "man30_40_7");
    private static final List<String> IBERIAN_WHITE_MALE_50_70 = List.of("man50_70", "man50_70_3");

    // Imported from the user's skins3.zip. Filenames are normalized to lowercase resource IDs.
    private static final List<String> LATINO_MALE_30_40 = List.of(
            "latino30_40", "latino30_40_1", "latino30_40_2", "latino30_40_3", "latino30_40_4",
            "latino30_40_5", "latino30_40_6", "latino30_40_7", "latino30_40_8");
    private static final List<String> LATINO_MALE_50_70 = List.of(
            "latino50_70", "latino50_70_1", "latino50_70_2", "latino50_70_3", "latino50_70_4", "latino50_70_5");
    private static final List<String> LATINO_FEMALE_30_40 = List.of(
            "latinow30_40", "latinow30_40_1", "latinow30_40_2", "latinow30_40_3");
    private static final List<String> LATINO_FEMALE_50_70 = List.of("latinow50_70", "latinow50_70_1");

    public static List<String> available(PoliticalData.Nation nation, PoliticalData.Gender gender, int age) {
        boolean older = age >= 50;
        // Brazil gets a mixed pool: the existing Latino set plus selected lighter Brazilian portraits.
        // Those lighter portraits are reserved from the generic pool and are not used by other nations.
        if (isAfricanNation(nation)) {
            if (gender == PoliticalData.Gender.MALE) return older ? SKIN5_AFRICAN_MALE_50_70 : SKIN5_AFRICAN_MALE_30_40;
            return older ? SKIN5_AFRICAN_FEMALE_50_70 : SKIN5_AFRICAN_FEMALE_30_40;
        }
        if (nation == PoliticalData.Nation.BRAZIL && gender == PoliticalData.Gender.MALE) {
            List<String> brazil = new ArrayList<>(older ? LATINO_MALE_50_70 : LATINO_MALE_30_40);
            brazil.addAll(older ? BRAZIL_WHITE_MALE_50_70 : BRAZIL_WHITE_MALE_30_40);
            brazil.addAll(older ? SKIN6_MALE_50_70 : SKIN6_MALE_30_50);
            if (age <= 50) brazil.addAll(SKIN65_MALE_30_50);
            if (age >= 60) brazil.addAll(SKIN65_MALE_60_70);
            return List.copyOf(brazil);
        }
        // These cultures have dedicated supplied portraits; do not mix in generic European faces.
        if (isLatin(nation)) {
            if (gender == PoliticalData.Gender.MALE) {
                List<String> iberian = new ArrayList<>(older ? LATINO_MALE_50_70 : LATINO_MALE_30_40);
                if (nation == PoliticalData.Nation.SPAIN || nation == PoliticalData.Nation.PORTUGAL) {
                    iberian.addAll(older ? IBERIAN_WHITE_MALE_50_70 : IBERIAN_WHITE_MALE_30_40);
                    iberian.addAll(older ? SKIN6_MALE_50_70 : SKIN6_MALE_30_50);
                    if (age <= 50) iberian.addAll(SKIN65_MALE_30_50);
                    if (age >= 60) iberian.addAll(SKIN65_MALE_60_70);
                }
                return List.copyOf(iberian);
            }
            return older ? LATINO_FEMALE_50_70 : LATINO_FEMALE_30_40;
        }

        List<String> result = new ArrayList<>();
        if (gender == PoliticalData.Gender.MALE) {
            if (isArab(nation)) result.addAll(older ? ARAB_MALE_50_70 : ARAB_MALE_30_40);
            else if (isAsian(nation)) result.addAll(older ? ASIAN_MALE_50_70 : ASIAN_MALE_30_40);
            else result.addAll(older ? MALE_50_70 : MALE_30_40);
            if (!isArab(nation) && !isAsian(nation)) {
                result.addAll(older ? SKIN5_MALE_50_70 : (age >= 40 ? SKIN5_MALE_40_50 : SKIN5_MALE_30_40));
                result.addAll(older ? SKIN6_MALE_50_70 : SKIN6_MALE_30_50);
                if (age <= 50) result.addAll(SKIN65_MALE_30_50);
                if (age >= 60) result.addAll(SKIN65_MALE_60_70);
            }
            if (nation == PoliticalData.Nation.RUSSIA) result.add("skin5_russia_male30_40");
            if (nation == PoliticalData.Nation.BELARUS && older) result.add("skin5_belarus_male50_70");
            if (nation == PoliticalData.Nation.UKRAINE) result.add(older ? "skin5_ukraine_male50_70" : "skin5_ukraine_male30_40");
            if (nation == PoliticalData.Nation.ISRAEL && older) result.add("skin5_jewish_israel_male50_70");
            if (isCaucasus(nation)) result.addAll(older ? CAUCASUS_MALE_50_70 : CAUCASUS_MALE_30_40);

            if (isAnglo(nation)) result.addAll(older ? ANGLO_MALE_50_70 : ANGLO_MALE_30_40);
            if (nation == PoliticalData.Nation.USA) result.addAll(USA_MALE);
            if (nation == PoliticalData.Nation.RUSSIA) result.addAll(RUSSIA_MALE);
        } else {
            if (isCaucasus(nation)) result.addAll(older ? CAUCASUS_FEMALE_50_70 : CAUCASUS_FEMALE_30_40);
            else if (isAsian(nation)) result.addAll(older ? ASIAN_FEMALE_50_70 : ASIAN_FEMALE_30_40);
            else result.addAll(older ? FEMALE_50_70 : FEMALE_30_40);
            if (!isArab(nation) && !isAsian(nation) && !isCaucasus(nation)) {
                if (!older) result.addAll(SKIN6_FEMALE_30_50);
                if (age <= 50) result.addAll(SKIN65_FEMALE_30_50);
                if (age >= 60) result.addAll(SKIN65_FEMALE_60_70);
            }
            if (isAnglo(nation) && !older) result.addAll(ANGLO_FEMALE_30_40);
        }
        return List.copyOf(result);
    }

    public static String random(PoliticalData.Nation nation, PoliticalData.Gender gender, int age, Random random) {
        List<String> pool = available(nation, gender, age);
        // Caucasus-origin portraits are deliberately very uncommon among Russian election candidates.
        if (nation == PoliticalData.Nation.RUSSIA && gender == PoliticalData.Gender.MALE
                && random.nextInt(100) < 2) {
            List<String> caucasus = age >= 50 ? CAUCASUS_MALE_50_70 : CAUCASUS_MALE_30_40;
            return caucasus.get(random.nextInt(caucasus.size()));
        }
        // Generated male politicians are clean-shaven in at least 85% of draws;
        // facial hair remains available as an occasional variant.
        if (gender == PoliticalData.Gender.MALE && random.nextInt(100) < 85) {
            List<String> cleanShaven = cleanShavenMalePool(nation, age, pool);
            if (!cleanShaven.isEmpty()) return cleanShaven.get(random.nextInt(cleanShaven.size()));
        }
        return pool.get(random.nextInt(pool.size()));
    }

    public static String randomUnique(PoliticalData.Nation nation, PoliticalData.Gender gender, int age,
                                      Random random, java.util.Set<String> alreadyUsed) {
        if (alreadyUsed == null) return random(nation, gender, age, random);
        for (int attempt = 0; attempt < 48; attempt++) {
            String candidate = random(nation, gender, age, random);
            if (alreadyUsed.add(candidate)) return candidate;
        }
        List<String> unused = new ArrayList<>(available(nation, gender, age));
        unused.removeIf(alreadyUsed::contains);
        if (!unused.isEmpty()) {
            String candidate = unused.get(random.nextInt(unused.size()));
            alreadyUsed.add(candidate);
            return candidate;
        }
        String fallback = random(nation, gender, age, random);
        alreadyUsed.add(fallback);
        return fallback;
    }

    private static List<String> cleanShavenMalePool(PoliticalData.Nation nation, int age, List<String> available) {
        boolean older = age >= 50;
        List<String> preferred;
        if (nation == PoliticalData.Nation.BRAZIL) {
            preferred = older
                    ? List.of("latino50_70", "latino50_70_1", "latino50_70_5", "man50_70", "skin6_male50_70_02", "skin65_male60_70_04")
                    : List.of("latino30_40", "latino30_40_4", "latino30_40_8",
                            "man30_40_2", "man30_40_10", "man30_40_16", "man30_40_20",
                            "skin6_male30_50_01", "skin6_male30_50_02", "skin6_male30_50_05",
                            "skin6_male30_50_06", "skin6_male30_50_07");
        } else if (isLatin(nation)) {
            preferred = older
                    ? List.of("latino50_70", "latino50_70_1", "latino50_70_5", "man50_70", "man50_70_3",
                            "skin6_male50_70_02", "skin65_male60_70_04")
                    : List.of("latino30_40", "latino30_40_4", "latino30_40_8", "man30_40_3", "man30_40_4",
                            "skin6_male30_50_01", "skin6_male30_50_02", "skin6_male30_50_05",
                            "skin6_male30_50_06", "skin6_male30_50_07");
        } else if (usesCaucasusMalePool(nation)) {
            preferred = older
                    ? List.of("kavkaz50_70", "kavkaz50_70_1", "kavkaz50_70_3", "man50_70", "man50_70_3")
                    : List.of("kavkaz30_40", "kavkaz30_40_2", "kavkaz30_40_4", "man30_40", "man30_40_3", "man30_40_4");
        } else if (isArab(nation)) {
            preferred = older ? List.of("arab50_70_1", "arab50_70_5")
                    : List.of("arab30_40_1", "arab30_40_5");
        } else if (isAsian(nation)) {
            preferred = older ? List.of("asian50_70", "asian50_70_2", "asian50_70_4")
                    : List.of("asian30_40_5", "asian30_40_7");
        } else if (older) {
            preferred = List.of("man50_70", "man50_70_us", "skin6_male50_70_02", "skin65_male60_70_04");
        } else {
            preferred = List.of("man30_40", "man30_40_3", "man30_40_us1",
                    "skin6_male30_50_01", "skin6_male30_50_02", "skin6_male30_50_05",
                    "skin6_male30_50_06", "skin6_male30_50_07");
        }
        return available.stream().filter(preferred::contains).toList();
    }


    /**
     * Portrait picker order: shuffle the common pool for variety, while keeping
     * country-specific skins (for example Ukraine/Russia) at the end of the cycle.
     */
    public static List<String> selectionOrder(PoliticalData.Nation nation, PoliticalData.Gender gender,
                                              int age, Random random) {
        List<String> general = new ArrayList<>();
        List<String> countrySpecific = new ArrayList<>();
        for (String id : available(nation, gender, age)) {
            if (isCountrySpecific(id)) {
                countrySpecific.add(id);
            } else {
                general.add(id);
            }
        }
        java.util.Collections.shuffle(general, random);
        java.util.Collections.shuffle(countrySpecific, random);
        general.addAll(countrySpecific);
        return List.copyOf(general);
    }

    private static boolean isCountrySpecific(String id) {
        if (id.startsWith("skin5_russia_") || id.startsWith("skin5_ukraine_")
                || id.startsWith("skin5_belarus_") || id.startsWith("skin5_jewish_israel_")) return true;
        return id.matches(".*_(ukr|ua|ru|rus|bel|by|us|usa|pl|de|fr|es|it|pt|tr|jp|br)(?:_[0-9]+)?$");
    }

    public static boolean isAllowed(PoliticalData.Nation nation, PoliticalData.Gender gender, int age, String id) {
        return id != null && available(nation, gender, age).contains(id);
    }

    public static String fallback(PoliticalData.Nation nation, boolean female, int age) {
        return random(nation, female ? PoliticalData.Gender.FEMALE : PoliticalData.Gender.MALE,
                age, new Random((nation.name() + female + age).hashCode()));
    }

    private static boolean isAfricanNation(PoliticalData.Nation nation) {
        return switch (nation) {
            case BOTSWANA, SOUTH_AFRICA, TANZANIA, NIGERIA, ETHIOPIA, GUINEA,
                    ZAMBIA, BENIN, NIGER, CHAD, GAMBIA, NAMIBIA -> true;
            default -> false;
        };
    }

    private static boolean isCaucasus(PoliticalData.Nation nation) {
        return nation == PoliticalData.Nation.GEORGIA || nation == PoliticalData.Nation.ARMENIA
                || nation == PoliticalData.Nation.AZERBAIJAN;
    }

    private static boolean usesCaucasusMalePool(PoliticalData.Nation nation) {
        return isCaucasus(nation) || nation == PoliticalData.Nation.RUSSIA;
    }

    private static boolean isArab(PoliticalData.Nation nation) {
        return PoliticalData.isArabNation(nation);
    }

    private static boolean isAsian(PoliticalData.Nation nation) {
        return nation == PoliticalData.Nation.KAZAKHSTAN || nation == PoliticalData.Nation.KYRGYZSTAN
                || nation == PoliticalData.Nation.UZBEKISTAN || nation == PoliticalData.Nation.MONGOLIA
                || nation == PoliticalData.Nation.JAPAN || nation == PoliticalData.Nation.SOUTH_KOREA
                || nation == PoliticalData.Nation.PHILIPPINES;
    }

    private static boolean isLatin(PoliticalData.Nation nation) {
        return nation == PoliticalData.Nation.SPAIN || nation == PoliticalData.Nation.PORTUGAL
                || nation == PoliticalData.Nation.BRAZIL || nation == PoliticalData.Nation.COLOMBIA
                || nation == PoliticalData.Nation.VENEZUELA || nation == PoliticalData.Nation.ARGENTINA
                || nation == PoliticalData.Nation.MEXICO || nation == PoliticalData.Nation.CHILE
                || nation == PoliticalData.Nation.PERU || nation == PoliticalData.Nation.BOLIVIA
                || nation == PoliticalData.Nation.URUGUAY || nation == PoliticalData.Nation.PANAMA
                || nation == PoliticalData.Nation.GUATEMALA || nation == PoliticalData.Nation.DOMINICAN_REPUBLIC
                || nation == PoliticalData.Nation.HAITI || nation == PoliticalData.Nation.SURINAME
                || nation == PoliticalData.Nation.PARAGUAY || nation == PoliticalData.Nation.GUYANA
                || nation == PoliticalData.Nation.ECUADOR || nation == PoliticalData.Nation.HONDURAS
                || nation == PoliticalData.Nation.NICARAGUA || nation == PoliticalData.Nation.BELIZE
                || nation == PoliticalData.Nation.COSTA_RICA || nation == PoliticalData.Nation.EL_SALVADOR;
    }

    private static boolean isAnglo(PoliticalData.Nation nation) {
        return nation == PoliticalData.Nation.USA || nation == PoliticalData.Nation.AUSTRALIA
                || nation == PoliticalData.Nation.CANADA || nation == PoliticalData.Nation.NEW_ZEALAND
                || nation == PoliticalData.Nation.UNITED_KINGDOM;
    }
}
