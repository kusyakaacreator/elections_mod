package dev.kusyaka.elections_mod.data;

/** Country-level election presets for Stage 7 nations. The game models the main lower or sole chamber; a second chamber is not simulated separately. */
public final class NationElectionData {
    private NationElectionData() {}

    public enum Allocation { PROPORTIONAL, MIXED, MAJORITARIAN_PROXY }
    public record Profile(int leadershipTermYears, int parliamentTermYears, int parliamentSeats,
                          String defaultGovernmentSystem, Allocation allocation) {
        public Profile {
            if (leadershipTermYears < 3 || leadershipTermYears > 7) throw new IllegalArgumentException("Invalid leadership term");
            if (parliamentTermYears < 2 || parliamentTermYears > 7) throw new IllegalArgumentException("Invalid parliament term");
            if (parliamentSeats < 40 || parliamentSeats > 650) throw new IllegalArgumentException("Invalid parliament seat count");
            if (!defaultGovernmentSystem.equals("presidential_parliamentary")
                    && !defaultGovernmentSystem.equals("parliamentary_presidential")) throw new IllegalArgumentException("Invalid government system");
        }
    }

    private static final Profile DEFAULT = new Profile(4, 4, 180, "presidential_parliamentary", Allocation.PROPORTIONAL);

    public static Profile forNation(PoliticalData.Nation nation) {
        return switch (nation) {
            // Executive and lower-house terms are modeled separately where their legal cycles differ.
            case USA -> new Profile(4, 2, 435, "presidential_parliamentary", Allocation.MIXED);
            case RUSSIA -> new Profile(6, 5, 450, "presidential_parliamentary", Allocation.MIXED);
            case UKRAINE -> new Profile(5, 5, 450, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case BELARUS -> new Profile(5, 5, 110, "presidential_parliamentary", Allocation.MIXED);
            case FRANCE -> new Profile(5, 5, 577, "presidential_parliamentary", Allocation.MIXED);
            case GERMANY -> new Profile(4, 4, 630, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case UNITED_KINGDOM -> new Profile(5, 5, 650, "parliamentary_presidential", Allocation.MAJORITARIAN_PROXY);
            case SPAIN -> new Profile(4, 4, 350, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case ITALY -> new Profile(5, 5, 400, "parliamentary_presidential", Allocation.MIXED);
            case POLAND -> new Profile(5, 4, 460, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case TURKEY -> new Profile(5, 5, 600, "presidential_parliamentary", Allocation.MIXED);
            case CZECHIA -> new Profile(5, 4, 200, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case SLOVAKIA -> new Profile(5, 4, 150, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case ROMANIA -> new Profile(5, 4, 330, "presidential_parliamentary", Allocation.MIXED);
            case BULGARIA -> new Profile(5, 4, 240, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case GREECE -> new Profile(5, 4, 300, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case SERBIA -> new Profile(5, 4, 250, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case BRAZIL -> new Profile(4, 4, 513, "presidential_parliamentary", Allocation.MIXED);
            case ARGENTINA -> new Profile(4, 4, 257, "presidential_parliamentary", Allocation.MIXED);
            case COLOMBIA -> new Profile(4, 4, 188, "presidential_parliamentary", Allocation.MIXED);
            case VENEZUELA -> new Profile(6, 5, 277, "presidential_parliamentary", Allocation.MIXED);
            case CANADA -> new Profile(5, 4, 343, "parliamentary_presidential", Allocation.MAJORITARIAN_PROXY);
            case AUSTRALIA -> new Profile(3, 3, 151, "parliamentary_presidential", Allocation.MIXED);
            case NEW_ZEALAND -> new Profile(3, 3, 120, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case NETHERLANDS -> new Profile(4, 4, 150, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case SWEDEN, NORWAY, DENMARK -> new Profile(4, 4, 179, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case FINLAND -> new Profile(6, 4, 200, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case IRELAND -> new Profile(7, 5, 174, "parliamentary_presidential", Allocation.PROPORTIONAL);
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

            // Additional country cycles. Parliamentary terms follow IPU Parline term data;
            // executive terms follow the relevant constitutional term where directly elected.
            case AUSTRIA -> new Profile(6, 5, 183, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case BELGIUM_FRENCH, BELGIUM_GERMAN -> new Profile(5, 5, 150, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case HUNGARY -> new Profile(5, 4, 199, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case MOLDOVA -> new Profile(4, 4, 101, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case BOSNIA_HERZEGOVINA -> new Profile(4, 4, 42, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case GEORGIA -> new Profile(5, 4, 150, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case ARMENIA -> new Profile(7, 5, 107, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case AZERBAIJAN -> new Profile(7, 5, 125, "presidential_parliamentary", Allocation.MIXED);
            case ALBANIA -> new Profile(5, 4, 140, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case PORTUGAL -> new Profile(5, 4, 230, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case MACEDONIA -> new Profile(5, 4, 120, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case CROATIA -> new Profile(5, 4, 151, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case MONTENEGRO -> new Profile(5, 4, 81, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case LITHUANIA -> new Profile(5, 4, 141, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case ESTONIA -> new Profile(5, 4, 101, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case LATVIA -> new Profile(4, 4, 100, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case ISRAEL -> new Profile(4, 4, 120, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case EGYPT -> new Profile(6, 5, 596, "presidential_parliamentary", Allocation.MIXED);
            case JORDAN -> new Profile(4, 4, 138, "parliamentary_presidential", Allocation.MIXED);
            case LEBANON -> new Profile(6, 4, 128, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case MOROCCO -> new Profile(5, 5, 395, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case KAZAKHSTAN -> new Profile(7, 5, 98, "presidential_parliamentary", Allocation.MIXED);
            case KYRGYZSTAN -> new Profile(5, 5, 90, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case UZBEKISTAN -> new Profile(7, 5, 150, "presidential_parliamentary", Allocation.MIXED);
            case MONGOLIA -> new Profile(6, 4, 126, "presidential_parliamentary", Allocation.MIXED);
            case TUNISIA -> new Profile(5, 5, 161, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case ALGERIA -> new Profile(5, 5, 407, "presidential_parliamentary", Allocation.MIXED);
            case COSTA_RICA -> new Profile(4, 4, 57, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case ECUADOR -> new Profile(4, 4, 151, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case HONDURAS -> new Profile(4, 4, 128, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case EL_SALVADOR -> new Profile(5, 3, 60, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case SOUTH_KOREA -> new Profile(5, 4, 300, "presidential_parliamentary", Allocation.MIXED);
            case PHILIPPINES -> new Profile(6, 3, 316, "presidential_parliamentary", Allocation.MIXED);
            case PAPUA_NEW_GUINEA -> new Profile(5, 5, 118, "parliamentary_presidential", Allocation.MIXED);
            case BARBADOS -> new Profile(5, 5, 40, "parliamentary_presidential", Allocation.MAJORITARIAN_PROXY);
            case DOMINICA -> new Profile(5, 5, 40, "parliamentary_presidential", Allocation.MAJORITARIAN_PROXY);
            case TRINIDAD_AND_TOBAGO -> new Profile(5, 5, 41, "parliamentary_presidential", Allocation.MAJORITARIAN_PROXY);
            case BOTSWANA -> new Profile(5, 5, 69, "parliamentary_presidential", Allocation.MIXED);
            case SOUTH_AFRICA -> new Profile(5, 5, 400, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case TANZANIA -> new Profile(5, 5, 393, "presidential_parliamentary", Allocation.MIXED);
            case NIGERIA -> new Profile(4, 4, 360, "presidential_parliamentary", Allocation.MIXED);
            case ETHIOPIA -> new Profile(5, 5, 547, "parliamentary_presidential", Allocation.MIXED);
            case GUINEA -> new Profile(5, 5, 114, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case ZAMBIA -> new Profile(5, 5, 167, "presidential_parliamentary", Allocation.MIXED);
            case BENIN -> new Profile(5, 4, 109, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case NIGER -> new Profile(5, 5, 171, "presidential_parliamentary", Allocation.MIXED);
            case CHAD -> new Profile(5, 5, 188, "presidential_parliamentary", Allocation.MIXED);
            case GAMBIA -> new Profile(5, 5, 58, "presidential_parliamentary", Allocation.MIXED);
            case NAMIBIA -> new Profile(5, 5, 96, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case BELIZE -> new Profile(5, 5, 40, "parliamentary_presidential", Allocation.MAJORITARIAN_PROXY);
            case NICARAGUA -> new Profile(6, 5, 92, "presidential_parliamentary", Allocation.PROPORTIONAL);
            case BALTIC_STATES -> new Profile(5, 4, 141, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case SWITZERLAND_FRENCH, SWITZERLAND_GERMAN -> new Profile(4, 4, 200, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case LUXEMBOURG_FRENCH, LUXEMBOURG_GERMAN -> new Profile(5, 5, 60, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case SLOVENIA -> new Profile(5, 4, 90, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case YUGOSLAVIA -> new Profile(5, 4, 250, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case CRIMEA -> new Profile(5, 5, 100, "parliamentary_presidential", Allocation.PROPORTIONAL);
            case GAGAUZIA, VOJVODINA -> new Profile(4, 4, 50, "parliamentary_presidential", Allocation.PROPORTIONAL);
            default -> DEFAULT;
        };
    }
}
