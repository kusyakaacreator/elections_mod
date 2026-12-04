package dev.kusyaka.elections_mod.data;

import java.util.List;

/** Name pools for leaders of separatist regions that are not selectable countries by default. */
public final class SeparatistNameData {
    private static final List<String> TATAR_MALE_NAMES = List.of(
            "Айдар", "Булат", "Илдар", "Искәндәр", "Камил", "Марат", "Ренат", "Рөстәм", "Тимур", "Фәнис");
    private static final List<String> TATAR_MALE_SURNAMES = List.of(
            "Миннеханов", "Шәймиев", "Хәйруллин", "Гыйниятуллин", "Сәлимов",
            "Шакиров", "Гарифуллин", "Вәлиев", "Закиров", "Әхмәтов");

    private SeparatistNameData() {}

    public static List<String> tatarMaleNames() { return TATAR_MALE_NAMES; }
    public static List<String> tatarMaleSurnames() { return TATAR_MALE_SURNAMES; }
}
