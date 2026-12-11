package dev.kusyaka.elections_mod.data;

/** Geographic groups used by the nation selection menu. */
public final class NationRegions {
    private NationRegions() {}

    public enum Region {
        EUROPE("europe"), ASIA("asia"), AFRICA("africa"), MIDDLE_EAST("middle_east"),
        CARIBBEAN("caribbean"), CENTRAL_AMERICA("central_america"), SOUTH_AMERICA("south_america"),
        NORTH_AMERICA("north_america"), OCEANIA("oceania"), AUTONOMIES("autonomies");

        private final String key;
        Region(String key) { this.key = key; }
        public String key() { return key; }
    }

    /** Returns the selectable nations belonging to one existing geographic tab. */
    public static java.util.List<PoliticalData.Nation> nationsInRegion(
            Region region, boolean yugoslaviaSplit, java.util.Set<String> independentRegions) {
        if (region == null) throw new IllegalArgumentException("region must not be null");
        return PoliticalData.selectableNations(yugoslaviaSplit, independentRegions).stream()
                .filter(nation -> forNation(nation) == region)
                .toList();
    }

    public static Region forNation(PoliticalData.Nation nation) {
        if (nation == null) throw new IllegalArgumentException("nation must not be null");
        return switch (nation) {
            case USA, CANADA, MEXICO -> Region.NORTH_AMERICA;
            case PANAMA, GUATEMALA, HONDURAS, NICARAGUA, BELIZE, COSTA_RICA, EL_SALVADOR -> Region.CENTRAL_AMERICA;
            case DOMINICAN_REPUBLIC, HAITI, JAMAICA, BARBADOS, DOMINICA, TRINIDAD_AND_TOBAGO -> Region.CARIBBEAN;
            case BRAZIL, COLOMBIA, VENEZUELA, ARGENTINA, CHILE, PERU, BOLIVIA, ECUADOR,
                    URUGUAY, SURINAME, PARAGUAY, GUYANA -> Region.SOUTH_AMERICA;
            case AUSTRALIA, NEW_ZEALAND, PAPUA_NEW_GUINEA -> Region.OCEANIA;
            case MOROCCO, EGYPT, TUNISIA, ALGERIA, BOTSWANA, SOUTH_AFRICA, TANZANIA,
                    NIGERIA, ETHIOPIA, GUINEA, ZAMBIA, BENIN, NIGER, CHAD, GAMBIA, NAMIBIA -> Region.AFRICA;
            case ISRAEL, JORDAN, LEBANON, TURKEY, CYPRUS -> Region.MIDDLE_EAST;
            case ARMENIA, GEORGIA, AZERBAIJAN, KAZAKHSTAN, KYRGYZSTAN, UZBEKISTAN,
                    MONGOLIA, JAPAN, SOUTH_KOREA, PHILIPPINES -> Region.ASIA;
            case CRIMEA, GAGAUZIA, VOJVODINA -> Region.AUTONOMIES;
            default -> Region.EUROPE;
        };
    }
}
