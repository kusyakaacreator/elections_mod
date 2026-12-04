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
                "Younger anglophone male pool must include 30-40 dedicated portraits");
        check(!PortraitData.available(PoliticalData.Nation.CANADA, PoliticalData.Gender.MALE, 35).contains("man50_70_us"),
                "Younger anglophone male pool must not include 50-70 portraits");
        check(PortraitData.available(PoliticalData.Nation.CANADA, PoliticalData.Gender.MALE, 65).contains("man50_70_us"),
                "Older anglophone male pool must include 50-70 dedicated portraits");
        check(!PortraitData.available(PoliticalData.Nation.CANADA, PoliticalData.Gender.MALE, 65).contains("man30_40_us"),
                "Older anglophone male pool must not include 30-40 portraits");
        check(PortraitData.available(PoliticalData.Nation.CANADA, PoliticalData.Gender.FEMALE, 35).contains("woman30_40_us"),
                "Anglophone female pool must include the dedicated portrait");
        check(!PortraitData.available(PoliticalData.Nation.CANADA, PoliticalData.Gender.FEMALE, 65).contains("woman30_40_us"),
                "Older anglophone female pool must not include a 30-40 portrait");
        check(!PortraitData.available(PoliticalData.Nation.FRANCE, PoliticalData.Gender.FEMALE, 35).contains("woman30_40_us"),
                "French female pool must not include anglophone-only portraits");
        check(!PortraitData.available(PoliticalData.Nation.GERMANY, PoliticalData.Gender.MALE, 65).stream()
                        .anyMatch(id -> id.startsWith("comand")),
                "Commander portraits must not be included in candidate/politician pools");
        check(PortraitData.available(PoliticalData.Nation.ISRAEL, PoliticalData.Gender.MALE, 35).contains("arab30_40"),
                "Israeli male portrait pool must include supplied Arab male portraits");
        check(PortraitData.available(PoliticalData.Nation.ISRAEL, PoliticalData.Gender.MALE, 35).contains("man30_40"),
                "Israeli male portrait pool must keep the existing white/general male pool");
        check(PortraitData.isAllowed(PoliticalData.Nation.USA, PoliticalData.Gender.MALE, 36, "man_usa"),
                "Valid selected portrait should pass validation");
        check(!PortraitData.isAllowed(PoliticalData.Nation.GERMANY, PoliticalData.Gender.FEMALE, 36, "man_usa"),
                "Portrait from another gender/nation pool should be rejected");
        System.out.println("PortraitDataTest passed.");
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
