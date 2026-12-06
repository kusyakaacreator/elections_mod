package dev.kusyaka.elections_mod.data;

import java.util.List;

/** North-Caucasian name pool occasionally mixed into generated Russian residents and politicians. */
public final class RussianMountainNameData {
    private RussianMountainNameData() {}
    public static List<String> names(PoliticalData.Gender gender) {
        return gender == PoliticalData.Gender.MALE
                ? List.of("Адам", "Али", "Амир", "Арсен", "Аслан", "Бекхан", "Дамир", "Ислам", "Камиль", "Магомед",
                        "Марат", "Муса", "Рамазан", "Руслан", "Саид", "Тимур", "Хасан", "Шамиль", "Эльдар", "Якуб")
                : List.of("Амина", "Ася", "Зарема", "Залина", "Зухра", "Лейла", "Мадина", "Малика", "Марьяна", "Милана",
                        "Патимат", "Самира", "Сафия", "Фатима", "Хадижат", "Элина", "Ясмина", "Алина", "Диана", "Марьям");
    }
    public static List<String> surnames(PoliticalData.Gender gender) {
        return List.of("Абдулаев", "Алиев", "Байрамуков", "Беков", "Гаджиев", "Джабраилов", "Кадыров", "Караев",
                "Магомедов", "Мусаев", "Нурмагомедов", "Омаров", "Рамазанов", "Саидов", "Сулейманов", "Тагиров",
                "Хасанов", "Цахаев", "Шамхалов", "Юсупов");
    }
}
