package dev.kusyaka.elections_mod.data;

import java.util.List;

/** Small optional Jewish name pools for generated characters and selectable character names. */
public final class JewishNameData {
    private JewishNameData() {}
    public static boolean supports(PoliticalData.Nation nation) {
        return nation == PoliticalData.Nation.RUSSIA || nation == PoliticalData.Nation.BELARUS
                || nation == PoliticalData.Nation.UKRAINE || nation == PoliticalData.Nation.POLAND;
    }
    public static List<String> names(PoliticalData.Nation nation, PoliticalData.Gender gender) {
        if (!supports(nation)) return List.of();
        if (gender == PoliticalData.Gender.MALE) return switch (nation) {
            case RUSSIA -> List.of("Давид", "Яков", "Лев");
            case BELARUS -> List.of("Абрам", "Шимон", "Лейб");
            case UKRAINE -> List.of("Мойше", "Натан", "Шимон");
            case POLAND -> List.of("Jakub", "Dawid", "Aron");
            default -> List.of();
        };
        return switch (nation) {
            case RUSSIA -> List.of("Сара", "Ривка", "Рахиль");
            case BELARUS -> List.of("Ривка", "Сара", "Лея");
            case UKRAINE -> List.of("Мириам", "Эстер", "Лея");
            case POLAND -> List.of("Chana", "Estera", "Rachela");
            default -> List.of();
        };
    }
    public static List<String> surnames(PoliticalData.Nation nation) {
        return switch (nation) {
            case RUSSIA -> List.of("Абрамович", "Каган", "Левин", "Рабинович", "Фельдман", "Шапиро", "Кац", "Гуревич");
            case BELARUS -> List.of("Абрамович", "Каган", "Левин", "Рабинович", "Фельдман", "Шапиро", "Кац", "Гуревич");
            case UKRAINE -> List.of("Бродский", "Гольдман", "Коган", "Леви", "Рабинович", "Розенберг", "Шапиро", "Цукерман");
            case POLAND -> List.of("Goldberg", "Katz", "Lewin", "Rosenberg", "Rubin", "Shapiro", "Szapiro", "Zylber");
            default -> List.of();
        };
    }
}
