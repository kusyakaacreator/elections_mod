package dev.kusyaka.elections_mod.data;

import java.util.List;
import java.util.Random;

public final class PoliticalData {
    private PoliticalData() {}

    public enum Nation { RUSSIA, USA }
    public enum Gender { MALE, FEMALE }

    public static List<String> names(Nation nation, Gender gender) {
        if (nation == Nation.RUSSIA && gender == Gender.MALE) return List.of(
                "Александр", "Дмитрий", "Сергей", "Андрей", "Алексей", "Максим", "Иван", "Артём", "Михаил", "Николай",
                "Владимир", "Павел", "Евгений", "Роман", "Денис", "Игорь", "Олег", "Константин", "Виктор", "Юрий",
                "Станислав", "Вячеслав", "Глеб", "Кирилл", "Тимур");
        if (nation == Nation.RUSSIA) return List.of(
                "Анна", "Елена", "Ольга", "Наталья", "Екатерина", "Татьяна", "Мария", "Светлана", "Ирина", "Юлия",
                "Анастасия", "Дарья", "Ксения", "Виктория", "Полина", "Валерия", "Марина", "Алина", "Вера", "Надежда",
                "Любовь", "Галина", "Оксана", "Лариса", "Софья");
        if (gender == Gender.MALE) return List.of(
                "James", "Robert", "Johnathan", "Michael", "William", "David", "Richard", "Joseph", "Thomas", "Charles",
                "Christopher", "Daniel", "Matthew", "Anthony", "Mark", "Donald", "Steven", "Paul", "Andrew", "Joshua",
                "Kenneth", "Kevin", "Brian", "George", "Edward");
        return List.of(
                "Emily", "Sarah", "Jessica", "Ashley", "Amanda", "Jennifer", "Elizabeth", "Stephanie", "Rebecca", "Laura",
                "Sharon", "Cynthia", "Kathleen", "Amy", "Shirley", "Angela", "Melissa", "Brenda", "Pamela", "Nicole",
                "Samantha", "Katherine", "Christine", "Debra", "Rachel");
    }

    public static List<String> surnames(Nation nation, Gender gender) {
        if (nation == Nation.RUSSIA && gender == Gender.MALE) return List.of(
                "Волков", "Морозов", "Соколов", "Лебедев", "Козлов", "Новиков", "Петров", "Смирнов", "Кузнецов", "Попов",
                "Васильев", "Зайцев", "Павлов", "Семёнов", "Голубев", "Виноградов", "Богданов", "Воробьёв", "Фёдоров",
                "Михайлов", "Беляев", "Тарасов", "Белов", "Комаров", "Орлов");
        if (nation == Nation.RUSSIA) return List.of(
                "Романова", "Захарова", "Борисова", "Королёва", "Герасимова", "Пономарёва", "Григорьева", "Лазарева",
                "Медведева", "Ершова", "Никитина", "Соболева", "Рябова", "Полякова", "Цветкова", "Данилова", "Жукова",
                "Фролова", "Ефимова", "Щербакова", "Блинова", "Колесникова", "Демидова", "Савельева", "Тимофеева");
        if (gender == Gender.MALE) return List.of(
                "Carter", "Miller", "Brooks", "Bennett", "Hayes", "Sullivan", "Foster", "Reynolds", "Wallace", "Coleman",
                "Jenkins", "Perry", "Powell", "Long", "Patterson", "Hughes", "Flores", "Washington", "Butler", "Simmons",
                "Bryant", "Alexander", "Russell", "Griffin", "Diaz");
        return List.of(
                "Parker", "Evans", "Edwards", "Collins", "Stewart", "Sanchez", "Morris", "Rogers", "Reed", "Cook", "Morgan",
                "Bell", "Murphy", "Bailey", "Rivera", "Cooper", "Richardson", "Cox", "Howard", "Ward", "Torres", "Peterson",
                "Gray", "Ramirez", "James");
    }

    public static List<String> ideologies(Nation nation) {
        return nation == Nation.USA
                ? List.of("republican_conservative", "republican_libertarian", "democrat_moderate", "democrat_progressive")
                : List.of("liberalism", "socialism", "democracy", "populism", "green", "social_democracy", "christian_democracy");
    }

    public static String randomParty(String ideology, Random random) {
        List<String> choices = switch (ideology) {
            case "socialism" -> List.of("party.elections_mod.socialist_workers", "party.elections_mod.labor_front");
            case "green" -> List.of("party.elections_mod.green_alliance", "party.elections_mod.ecological_union");
            case "liberalism" -> List.of("party.elections_mod.liberal_union", "party.elections_mod.civic_freedom");
            case "democracy", "democrat_moderate", "democrat_progressive" -> List.of("party.elections_mod.democratic_civic", "party.elections_mod.people_democratic");
            case "republican_conservative", "republican_libertarian" -> List.of("party.elections_mod.republican_union", "party.elections_mod.constitutional_party");
            case "populism" -> List.of("party.elections_mod.peoples_movement", "party.elections_mod.national_voice");
            case "social_democracy" -> List.of("party.elections_mod.social_democratic", "party.elections_mod.workers_democratic");
            default -> List.of("party.elections_mod.christian_democratic", "party.elections_mod.social_values");
        };
        return choices.get(random.nextInt(choices.size()));
    }

    public static String randomName(Nation nation, Gender gender, Random random) {
        return names(nation, gender).get(random.nextInt(25)) + " " + surnames(nation, gender).get(random.nextInt(25));
    }
}
