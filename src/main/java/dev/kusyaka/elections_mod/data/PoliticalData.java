package dev.kusyaka.elections_mod.data;

import java.util.List;
import java.util.Random;

public final class PoliticalData {
    private PoliticalData() {}

    public enum Nation {
        RUSSIA, USA, FRANCE,
        BELARUS, UKRAINE,
        AUSTRALIA, CANADA, NEW_ZEALAND, UNITED_KINGDOM,
        GERMANY, SPAIN, ITALY, POLAND,
        SWITZERLAND_FRENCH, SWITZERLAND_GERMAN,
        BELGIUM_FRENCH, BELGIUM_GERMAN,
        LUXEMBOURG_FRENCH, LUXEMBOURG_GERMAN, AUSTRIA,
        HUNGARY, ROMANIA, MOLDOVA, CZECHIA, SLOVAKIA,
        SERBIA, CROATIA, BOSNIA_HERZEGOVINA,
        GEORGIA, ARMENIA, TURKEY, GREECE, BULGARIA, AZERBAIJAN,
        ALBANIA, NETHERLANDS, BALTIC_STATES
    }
    public enum Gender { MALE, FEMALE }

    public static List<String> names(Nation nation, Gender gender) {
        if (nation == Nation.BELARUS || nation == Nation.UKRAINE) return names(Nation.RUSSIA, gender);
        if (nation == Nation.AUSTRALIA || nation == Nation.CANADA || nation == Nation.NEW_ZEALAND || nation == Nation.UNITED_KINGDOM) return names(Nation.USA, gender);
        if (nation == Nation.SWITZERLAND_FRENCH || nation == Nation.BELGIUM_FRENCH || nation == Nation.LUXEMBOURG_FRENCH) return names(Nation.FRANCE, gender);
        if (nation != Nation.RUSSIA && nation != Nation.USA && nation != Nation.FRANCE) return NationNameData.names(nation, gender);
        if (nation == Nation.RUSSIA && gender == Gender.MALE) return List.of(
                "Александр", "Дмитрий", "Сергей", "Андрей", "Алексей", "Максим", "Иван", "Артём", "Михаил", "Николай",
                "Владимир", "Павел", "Евгений", "Роман", "Денис", "Игорь", "Олег", "Константин", "Виктор", "Юрий",
                "Станислав", "Вячеслав", "Глеб", "Кирилл", "Тимур",
                "Борис", "Григорий", "Фёдор", "Леонид", "Антон", "Василий", "Пётр", "Аркадий", "Эдуард", "Ярослав",
                "Геннадий", "Руслан", "Матвей", "Тихон", "Святослав");
        if (nation == Nation.RUSSIA) return List.of(
                "Анна", "Елена", "Ольга", "Наталья", "Екатерина", "Татьяна", "Мария", "Светлана", "Ирина", "Юлия",
                "Анастасия", "Дарья", "Ксения", "Виктория", "Полина", "Валерия", "Марина", "Алина", "Вера", "Надежда",
                "Любовь", "Галина", "Оксана", "Лариса", "Софья",
                "Александра", "Арина", "Варвара", "Вероника", "Диана", "Зоя", "Инна", "Карина", "Людмила", "Милана",
                "Нина", "Регина", "Тамара", "Ульяна", "Элина");
        if (nation == Nation.FRANCE && gender == Gender.MALE) return List.of(
                "Jean", "Pierre", "Michel", "André", "Philippe", "Louis", "Alain", "Bernard", "François", "Jacques",
                "Nicolas", "Julien", "Thomas", "Antoine", "Alexandre", "Mathieu", "Olivier", "Laurent", "Christophe", "Patrick",
                "Éric", "David", "Sébastien", "Vincent", "Maxime", "Paul", "Gabriel", "Hugo", "Raphaël", "Arthur");
        if (nation == Nation.FRANCE) return List.of(
                "Marie", "Nathalie", "Isabelle", "Catherine", "Françoise", "Monique", "Sylvie", "Anne", "Christine", "Nicole",
                "Camille", "Julie", "Émilie", "Léa", "Manon", "Chloé", "Sarah", "Emma", "Alice", "Louise",
                "Zoé", "Claire", "Sophie", "Amélie", "Pauline", "Margot", "Juliette", "Lucie", "Charlotte", "Anaïs");
        if (gender == Gender.MALE) return List.of(
                "James", "Robert", "Johnathan", "Michael", "William", "David", "Richard", "Joseph", "Thomas", "Charles",
                "Christopher", "Daniel", "Matthew", "Anthony", "Mark", "Donald", "Steven", "Paul", "Andrew", "Joshua",
                "Kenneth", "Kevin", "Brian", "George", "Edward",
                "Alexander", "Benjamin", "Samuel", "Henry", "Patrick", "Jack", "Ryan", "Nathan", "Aaron", "Peter",
                "Frank", "Adam", "Jonathan", "Walter", "Raymond");
        return List.of(
                "Emily", "Sarah", "Jessica", "Ashley", "Amanda", "Jennifer", "Elizabeth", "Stephanie", "Rebecca", "Laura",
                "Sharon", "Cynthia", "Kathleen", "Amy", "Shirley", "Angela", "Melissa", "Brenda", "Pamela", "Nicole",
                "Samantha", "Katherine", "Christine", "Debra", "Rachel",
                "Olivia", "Emma", "Grace", "Hannah", "Victoria", "Megan", "Julia", "Diana", "Martha", "Alice",
                "Evelyn", "Abigail", "Caroline", "Joan", "Eleanor");
    }

    public static List<String> surnames(Nation nation, Gender gender) {
        if (nation == Nation.BELARUS || nation == Nation.UKRAINE) return surnames(Nation.RUSSIA, gender);
        if (nation == Nation.AUSTRALIA || nation == Nation.CANADA || nation == Nation.NEW_ZEALAND || nation == Nation.UNITED_KINGDOM) return surnames(Nation.USA, gender);
        if (nation == Nation.SWITZERLAND_FRENCH || nation == Nation.BELGIUM_FRENCH || nation == Nation.LUXEMBOURG_FRENCH) return surnames(Nation.FRANCE, gender);
        if (nation != Nation.RUSSIA && nation != Nation.USA && nation != Nation.FRANCE) return NationNameData.surnames(nation, gender);
        if (nation == Nation.RUSSIA && gender == Gender.MALE) return List.of(
                "Волков", "Морозов", "Соколов", "Лебедев", "Козлов", "Новиков", "Петров", "Смирнов", "Кузнецов", "Попов",
                "Васильев", "Зайцев", "Павлов", "Семёнов", "Голубев", "Виноградов", "Богданов", "Воробьёв", "Фёдоров",
                "Михайлов", "Беляев", "Тарасов", "Белов", "Комаров", "Орлов",
                "Абрамов", "Андреев", "Баранов", "Гусев", "Данилов", "Журавлёв", "Ильин", "Киселёв", "Макаров", "Николаев",
                "Осипов", "Романов", "Сидоров", "Титов", "Фомин");
        if (nation == Nation.RUSSIA) return List.of(
                "Романова", "Захарова", "Борисова", "Королёва", "Герасимова", "Пономарёва", "Григорьева", "Лазарева",
                "Медведева", "Ершова", "Никитина", "Соболева", "Рябова", "Полякова", "Цветкова", "Данилова", "Жукова",
                "Фролова", "Ефимова", "Щербакова", "Блинова", "Колесникова", "Демидова", "Савельева", "Тимофеева",
                "Андреева", "Антонова", "Баранова", "Васильева", "Гусева", "Дорофеева", "Ильина", "Киселёва",
                "Макарова", "Николаева", "Осипова", "Павлова", "Сидорова", "Титова", "Фомина");
        if (nation == Nation.FRANCE && gender == Gender.MALE) return List.of(
                "Martin", "Bernard", "Thomas", "Petit", "Robert", "Richard", "Durand", "Dubois", "Moreau", "Laurent",
                "Simon", "Michel", "Lefebvre", "Leroy", "Roux", "David", "Bertrand", "Morel", "Fournier", "Girard",
                "Bonnet", "Dupont", "Lambert", "Fontaine", "Rousseau", "Vincent", "Muller", "Lefèvre", "Faure", "André");
        if (nation == Nation.FRANCE) return List.of(
                "Garnier", "Chevalier", "François", "Legrand", "Gauthier", "Garcia", "Perrin", "Robin", "Clément", "Morin",
                "Nicolas", "Henry", "Roussel", "Mathieu", "Gautier", "Masson", "Marchand", "Duval", "Denis", "Dumont",
                "Noël", "Lemaire", "Meyer", "Dufour", "Meunier", "Brun", "Blanchard", "Caron", "Joly", "Boyer");
        if (gender == Gender.MALE) return List.of(
                "Carter", "Miller", "Brooks", "Bennett", "Hayes", "Sullivan", "Foster", "Reynolds", "Wallace", "Coleman",
                "Jenkins", "Perry", "Powell", "Long", "Patterson", "Hughes", "Flores", "Washington", "Butler", "Simmons",
                "Bryant", "Alexander", "Russell", "Griffin", "Diaz",
                "Adams", "Allen", "Anderson", "Baker", "Campbell", "Clark", "Davis", "Ellis", "Fisher", "Graham",
                "Harris", "Jackson", "Kelly", "Lewis", "Martin");
        return List.of(
                "Parker", "Evans", "Edwards", "Collins", "Stewart", "Sanchez", "Morris", "Rogers", "Reed", "Cook", "Morgan",
                "Bell", "Murphy", "Bailey", "Rivera", "Cooper", "Richardson", "Cox", "Howard", "Ward", "Torres", "Peterson",
                "Gray", "Ramirez", "James",
                "Armstrong", "Baldwin", "Barrett", "Bishop", "Bradley", "Burke", "Caldwell", "Chapman", "Crawford", "Duncan",
                "Ferguson", "Gardner", "Henderson", "Hunter", "Kennedy");
    }

    public static List<String> ideologies(Nation nation) {
        return nation == Nation.USA
                ? List.of("republican_conservative", "republican_libertarian", "democrat_moderate", "democrat_progressive")
                : List.of("liberalism", "socialism", "democracy", "populism", "green", "social_democracy",
                "christian_democracy", "nationalism", "national_liberal", "social_liberal", "communism",
                "conservatism", "right_populism", "left_populism", "centrism");
    }

    public static String randomParty(String ideology, Random random) {
        return "partyset:" + ideology + ":" + random.nextInt(50);
    }

    public static String randomName(Nation nation, Gender gender, Random random) {
        List<String> givenNames = names(nation, gender);
        List<String> familyNames = surnames(nation, gender);
        return givenNames.get(random.nextInt(givenNames.size())) + " " + familyNames.get(random.nextInt(familyNames.size()));
    }
}
