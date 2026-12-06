package dev.kusyaka.elections_mod.data;

import java.util.List;
import java.util.Random;
import java.util.Set;

/** Non-selectable post-war political movement data used only for generated European NPCs. */
public final class PostWarPoliticianData {
    private PostWarPoliticianData() {}

    private static final Set<PoliticalData.Nation> EUROPEAN = Set.of(
            PoliticalData.Nation.RUSSIA, PoliticalData.Nation.BELARUS, PoliticalData.Nation.UKRAINE,
            PoliticalData.Nation.FRANCE, PoliticalData.Nation.GERMANY, PoliticalData.Nation.POLAND,
            PoliticalData.Nation.ITALY, PoliticalData.Nation.SPAIN, PoliticalData.Nation.PORTUGAL,
            PoliticalData.Nation.SWITZERLAND_FRENCH, PoliticalData.Nation.SWITZERLAND_GERMAN,
            PoliticalData.Nation.BELGIUM_FRENCH, PoliticalData.Nation.BELGIUM_GERMAN,
            PoliticalData.Nation.LUXEMBOURG_FRENCH, PoliticalData.Nation.LUXEMBOURG_GERMAN,
            PoliticalData.Nation.AUSTRIA, PoliticalData.Nation.HUNGARY, PoliticalData.Nation.ROMANIA,
            PoliticalData.Nation.MOLDOVA, PoliticalData.Nation.CZECHIA, PoliticalData.Nation.SLOVAKIA,
            PoliticalData.Nation.SERBIA, PoliticalData.Nation.CROATIA, PoliticalData.Nation.BOSNIA_HERZEGOVINA,
            PoliticalData.Nation.ALBANIA, PoliticalData.Nation.NETHERLANDS, PoliticalData.Nation.GREECE,
            PoliticalData.Nation.BULGARIA, PoliticalData.Nation.SLOVENIA, PoliticalData.Nation.MACEDONIA,
            PoliticalData.Nation.MONTENEGRO, PoliticalData.Nation.YUGOSLAVIA, PoliticalData.Nation.DENMARK,
            PoliticalData.Nation.FINLAND, PoliticalData.Nation.SWEDEN, PoliticalData.Nation.NORWAY,
            PoliticalData.Nation.IRELAND, PoliticalData.Nation.UNITED_KINGDOM,
            PoliticalData.Nation.LATVIA, PoliticalData.Nation.LITHUANIA, PoliticalData.Nation.ESTONIA
    );

    // Weighted distribution: 75% common, 20% rare, 5% very rare.
    private static final List<String> COMMON_IDEOLOGIES = List.of(
            "postwar_nationalism", "postwar_populism", "postwar_conservatism");
    private static final List<String> RARE_IDEOLOGIES = List.of(
            "postwar_militarism", "postwar_revanchism", "postwar_centrism", "postwar_right_populism");
    private static final List<String> VERY_RARE_IDEOLOGIES = List.of(
            "postwar_left_populism", "postwar_social_democracy", "postwar_communism");

    private static final List<String> WAR_PORTRAITS = List.of(
            "skin5_postwar_30_50_01", "skin5_postwar_30_50_02", "skin5_postwar_30_50_03",
            "skin5_postwar_30_50_04", "skin5_postwar_30_50_05"
    );

    public static boolean isEligible(PoliticalData.Nation nation) {
        return EUROPEAN.contains(nation);
    }

    /** Nationalist, populist and conservative profiles are intentionally common. */
    public static String randomIdeology(Random random) {
        int roll = random.nextInt(20);
        if (roll < 15) return COMMON_IDEOLOGIES.get(roll % COMMON_IDEOLOGIES.size());
        if (roll < 19) return RARE_IDEOLOGIES.get(roll - 15);
        return VERY_RARE_IDEOLOGIES.get(random.nextInt(VERY_RARE_IDEOLOGIES.size()));
    }

    public static String randomPortrait(Random random) {
        return WAR_PORTRAITS.get(random.nextInt(WAR_PORTRAITS.size()));
    }

    public static int randomAge(Random random) {
        return 30 + random.nextInt(21);
    }

    /** Date when the post-war movement is meant to form before the next executive election. */
    public static java.time.LocalDate formationDate(java.time.LocalDate nextExecutiveElection) {
        if (nextExecutiveElection == null) throw new IllegalArgumentException("Election date cannot be null");
        return nextExecutiveElection.minusDays(600);
    }

    public static List<String> portraitIds() {
        return WAR_PORTRAITS;
    }

    public static List<String> ideologies() {
        java.util.ArrayList<String> all = new java.util.ArrayList<>(COMMON_IDEOLOGIES);
        all.addAll(RARE_IDEOLOGIES);
        all.addAll(VERY_RARE_IDEOLOGIES);
        return List.copyOf(all);
    }
}
