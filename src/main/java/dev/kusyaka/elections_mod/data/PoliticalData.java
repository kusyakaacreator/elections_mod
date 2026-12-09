package dev.kusyaka.elections_mod.data;

import java.util.ArrayList;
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
        ALBANIA, NETHERLANDS,
        ISRAEL, SLOVENIA, MOROCCO, EGYPT, JORDAN, LEBANON,
        KAZAKHSTAN, KYRGYZSTAN, UZBEKISTAN, MONGOLIA, PORTUGAL,
        MACEDONIA, MONTENEGRO, YUGOSLAVIA, DENMARK, FINLAND, SWEDEN, NORWAY, IRELAND,
        BRAZIL, COLOMBIA, VENEZUELA, ARGENTINA,
        MEXICO, CHILE, PERU, BOLIVIA, URUGUAY, PANAMA, GUATEMALA,
        DOMINICAN_REPUBLIC, HAITI, JAMAICA, SURINAME, PARAGUAY, GUYANA, CYPRUS, JAPAN,
        LATVIA, LITHUANIA, ESTONIA,
        ECUADOR, HONDURAS, TUNISIA, ALGERIA, NICARAGUA, BELIZE, COSTA_RICA, EL_SALVADOR,
        SOUTH_KOREA, PHILIPPINES, PAPUA_NEW_GUINEA, BARBADOS, DOMINICA, TRINIDAD_AND_TOBAGO,
        BOTSWANA, SOUTH_AFRICA, TANZANIA, NIGERIA, ETHIOPIA, GUINEA, ZAMBIA, BENIN, NIGER, CHAD, GAMBIA, NAMIBIA,
        // Kept for old saves; no longer shown in the nation selector.
        BALTIC_STATES,
        // Breakaway republics: hidden from the picker until the corresponding autonomy becomes independent.
        CRIMEA, GAGAUZIA, VOJVODINA
    }
    public enum Gender { MALE, FEMALE }

    public static List<Nation> selectableNations() { return selectableNations(false); }

    /** Before the 2006 Montenegro referendum, Serbia and Montenegro are represented by Yugoslavia. */
    public static List<Nation> selectableNations(boolean yugoslaviaSplit) {
        return selectableNations(yugoslaviaSplit, java.util.Set.of());
    }

    public static List<Nation> selectableNations(boolean yugoslaviaSplit, java.util.Set<String> independentRegions) {
        java.util.Set<String> independent = independentRegions == null ? java.util.Set.of() : independentRegions;
        return java.util.Arrays.stream(Nation.values())
                .filter(nation -> nation != Nation.BALTIC_STATES)
                .filter(nation -> yugoslaviaSplit
                        ? nation != Nation.YUGOSLAVIA
                        : nation != Nation.SERBIA && nation != Nation.MONTENEGRO)
                .filter(nation -> switch (nation) {
                    case CRIMEA -> independent.contains("crimea");
                    case GAGAUZIA -> independent.contains("gagauzia");
                    case VOJVODINA -> independent.contains("vojvodina");
                    default -> true;
                })
                .toList();
    }

    /** Server-safe policy check shared by the nation picker and character-creation packet validation. */
    public static boolean isSelectableNation(Nation nation, boolean yugoslaviaSplit, java.util.Set<String> independentRegions) {
        return nation != null && selectableNations(yugoslaviaSplit, independentRegions).contains(nation);
    }


    public static List<String> names(Nation nation, Gender gender) {
        if (AfricanNameData.supports(nation)) return AfricanNameData.names(nation, gender);
        List<String> result = baseNames(nation, gender);
        result = append(result, SupplementalNameData.extraNames(nation, gender));
        result = append(result, JewishNameData.names(nation, gender));
        if (nation == Nation.RUSSIA) result = append(result, RussianMountainNameData.names(gender));
        return result;
    }

    public static List<String> surnames(Nation nation, Gender gender) {
        if (AfricanNameData.supports(nation)) return AfricanNameData.surnames(nation);
        List<String> result = append(baseSurnames(nation, gender), SupplementalNameData.extraSurnames(nation));
        result = append(result, JewishNameData.surnames(nation));
        if (nation == Nation.RUSSIA) result = append(result, RussianMountainNameData.surnames(gender));
        return result;
    }

    private static List<String> baseNames(Nation nation, Gender gender) {
        if (nation == Nation.CRIMEA) return baseNames(Nation.UKRAINE, gender);
        if (nation == Nation.GAGAUZIA) return baseNames(Nation.MOLDOVA, gender);
        if (nation == Nation.VOJVODINA) return baseNames(Nation.SERBIA, gender);
        if (nation == Nation.BELARUS) return append(baseNames(Nation.RUSSIA, gender), gender == Gender.MALE
                ? List.of("Аляксандр", "Алесь", "Андрэй", "Арцём", "Барыс", "Вадзім", "Валерый", "Віктар", "Дзмітрый", "Ігар")
                : List.of("Алена", "Анастасія", "Вольга", "Ганна", "Кацярына", "Ірына", "Ларыса", "Людміла", "Марыя", "Наталля"));
        if (nation == Nation.UKRAINE) return append(baseNames(Nation.RUSSIA, gender), gender == Gender.MALE
                ? List.of("Андрій", "Богдан", "Володимир", "Віталій", "Дмитро", "Іван", "Ігор", "Максим", "Михайло", "Олександр", "Мирослав")
                : List.of("Анастасія", "Валентина", "Ганна", "Дарина", "Катерина", "Леся", "Людмила", "Марія", "Наталія", "Оксана", "Зоряна", "Соломія"));
        if (nation == Nation.AUSTRALIA || nation == Nation.CANADA || nation == Nation.NEW_ZEALAND || nation == Nation.UNITED_KINGDOM) return baseNames(Nation.USA, gender);
        if (nation == Nation.SWITZERLAND_FRENCH || nation == Nation.BELGIUM_FRENCH || nation == Nation.LUXEMBOURG_FRENCH) return baseNames(Nation.FRANCE, gender);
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

    private static List<String> baseSurnames(Nation nation, Gender gender) {
        if (nation == Nation.CRIMEA) return baseSurnames(Nation.UKRAINE, gender);
        if (nation == Nation.GAGAUZIA) return baseSurnames(Nation.MOLDOVA, gender);
        if (nation == Nation.VOJVODINA) return baseSurnames(Nation.SERBIA, gender);
        if (nation == Nation.BELARUS) return append(baseSurnames(Nation.RUSSIA, gender), gender == Gender.MALE
                ? List.of("Іваноў", "Каваленка", "Сідарэнка", "Краўчанка", "Ганчар", "Бяляеў", "Казлоў", "Мельнік", "Пятроў", "Мароз", "Жукоўскі", "Савіцкі", "Бандарэнка", "Лук'янаў", "Кісялёў", "Навіцкі", "Раманоўскі", "Шаўчэнка", "Ярмоленка", "Кавальчук")
                : List.of("Іванова", "Каваленка", "Сідарэнка", "Краўчанка", "Ганчар", "Бяляева", "Казлова", "Мельнік", "Пятрова", "Мароз", "Жукоўская", "Савіцкая", "Бандарэнка", "Лук'янава", "Кісялёва", "Навіцкая", "Раманоўская", "Шаўчэнка", "Ярмоленка", "Кавальчук"));
        if (nation == Nation.UKRAINE) return append(baseSurnames(Nation.RUSSIA, gender), List.of(
                "Шевченко", "Коваленко", "Бондаренко", "Бойко", "Ткаченко", "Кравченко", "Мельник", "Ковальчук", "Поліщук", "Мороз",
                "Савченко", "Петренко", "Гриценко", "Лисенко", "Романюк", "Олійник", "Павлюк", "Козак", "Сидоренко", "Мазур", "Шелемаха"));
        if (nation == Nation.AUSTRALIA || nation == Nation.CANADA || nation == Nation.NEW_ZEALAND || nation == Nation.UNITED_KINGDOM) return baseSurnames(Nation.USA, gender);
        if (nation == Nation.SWITZERLAND_FRENCH || nation == Nation.BELGIUM_FRENCH || nation == Nation.LUXEMBOURG_FRENCH) return baseSurnames(Nation.FRANCE, gender);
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

    private static List<String> append(List<String> base, List<String> additions) {
        java.util.ArrayList<String> combined = new java.util.ArrayList<>(base);
        for (String value : additions) if (!combined.contains(value)) combined.add(value);
        return List.copyOf(combined);
    }

    public static List<String> ideologies(Nation nation) {
        if (nation == Nation.USA) {
            return List.of("republican_conservative", "republican_libertarian",
                    "democrat_moderate", "democrat_progressive");
        }
        if (nation == Nation.ISRAEL) {
            return List.of("secular_centrism", "liberalism", "conservatism", "populism",
                    "socialism", "religious_zionism", "national_conservatism",
                    "national_liberalism", "social_democracy", "left_zionism",
                    "ultraorthodox_conservatism");
        }
        if (isArabNation(nation)) {
            java.util.ArrayList<String> ideologies = new java.util.ArrayList<>(List.of(
                    "arab_socialism", "arab_liberalism", "arab_conservatism",
                    "moderate_islamism", "arab_social_democracy", "arab_nationalism"));
            if (nation != Nation.JORDAN) ideologies.add("shia_islamism");
            if (nation == Nation.EGYPT) ideologies.add("salafism");
            return List.copyOf(ideologies);
        }
        // Country-specific political families for the Stage 7 nations.
        return switch (nation) {
            case ECUADOR, HONDURAS, NICARAGUA, BELIZE, COSTA_RICA, EL_SALVADOR -> List.of("liberalism", "social_democracy", "nationalism", "conservatism", "populism", "christian_democracy", "green", "democracy");
            case MEXICO -> List.of("liberalism", "social_democracy", "nationalism", "conservatism", "populism", "christian_democracy", "green", "democracy");
            case CHILE -> List.of("socialism", "social_democracy", "christian_democracy", "liberalism", "conservatism", "communism", "nationalism", "green");
            case PERU -> List.of("liberalism", "social_democracy", "conservatism", "nationalism", "populism", "socialism", "centrism", "green");
            case BOLIVIA -> List.of("socialism", "social_democracy", "nationalism", "liberalism", "conservatism", "populism", "communism", "christian_democracy");
            case URUGUAY -> List.of("social_democracy", "socialism", "liberalism", "conservatism", "christian_democracy", "green", "centrism", "nationalism");
            case PANAMA -> List.of("liberalism", "conservatism", "social_democracy", "populism", "nationalism", "christian_democracy", "centrism", "green");
            case GUATEMALA -> List.of("liberalism", "conservatism", "social_democracy", "christian_democracy", "nationalism", "populism", "socialism", "green");
            case DOMINICAN_REPUBLIC -> List.of("liberalism", "social_democracy", "conservatism", "populism", "christian_democracy", "nationalism", "centrism");
            case HAITI -> List.of("liberalism", "social_democracy", "socialism", "populism", "nationalism", "democracy", "centrism");
            case JAMAICA -> List.of("social_democracy", "liberalism", "conservatism", "socialism", "nationalism", "green", "centrism");
            case SURINAME -> List.of("social_democracy", "liberalism", "nationalism", "socialism", "green", "conservatism", "populism");
            case PARAGUAY -> List.of("conservatism", "christian_democracy", "liberalism", "social_democracy", "nationalism", "populism", "socialism");
            case GUYANA -> List.of("social_democracy", "socialism", "liberalism", "conservatism", "nationalism", "green", "populism");
            case CYPRUS -> List.of("liberalism", "conservatism", "social_democracy", "christian_democracy", "nationalism", "centrism", "socialism");
            case JAPAN, SOUTH_KOREA, PHILIPPINES -> List.of("liberalism", "conservatism", "social_democracy", "socialism", "nationalism", "green", "communism", "centrism", "democracy");
            case PAPUA_NEW_GUINEA, BARBADOS, DOMINICA, TRINIDAD_AND_TOBAGO -> List.of("liberalism", "conservatism", "social_democracy", "socialism", "nationalism", "green", "centrism", "democracy");
            default -> List.of("liberalism", "socialism", "democracy", "populism", "green", "social_democracy",
                "christian_democracy", "nationalism", "national_liberal", "social_liberal", "communism",
                "conservatism", "right_populism", "left_populism", "centrism");
        };
    }

    public static boolean isArabNation(Nation nation) {
        return nation == Nation.MOROCCO || nation == Nation.EGYPT
                || nation == Nation.JORDAN || nation == Nation.LEBANON
                || nation == Nation.TUNISIA || nation == Nation.ALGERIA;
    }

    /** Candidate ideology pool for the Israeli national election, including Arab party lists. */
    public static List<String> electionIdeologies(Nation nation) {
        if (nation != Nation.ISRAEL) return ideologies(nation);
        return List.of("secular_centrism", "liberalism", "conservatism", "populism", "socialism",
                "religious_zionism", "national_conservatism", "national_liberalism", "social_democracy",
                "left_zionism", "ultraorthodox_conservatism", "arab_socialism", "arab_liberalism",
                "arab_conservatism", "moderate_islamism", "arab_social_democracy", "arab_nationalism");
    }

    public static String randomParty(String ideology, Random random) {
        return "partyset:" + ideology + ":" + random.nextInt(50);
    }

    public static String randomName(Nation nation, Gender gender, Random random) {
        if (random == null) throw new IllegalArgumentException("random must not be null");
        // Special cultural pools are deliberately sampled as rare branches. The
        // character-creator pools remain broad, but must not dominate NPC rosters.
        if (nation == Nation.RUSSIA && random.nextInt(100) < 2) {
            List<String> given = RussianMountainNameData.names(gender);
            List<String> family = RussianMountainNameData.surnames(gender);
            return given.get(random.nextInt(given.size())) + " " + family.get(random.nextInt(family.size()));
        }
        if (JewishNameData.supports(nation) && random.nextInt(100) < (nation == Nation.RUSSIA ? 2 : 3)) {
            List<String> given = JewishNameData.names(nation, gender);
            List<String> family = JewishNameData.surnames(nation);
            return given.get(random.nextInt(given.size())) + " " + family.get(random.nextInt(family.size()));
        }
        List<String> givenNames = nation == Nation.RUSSIA || !AfricanNameData.supports(nation)
                ? append(baseNames(nation, gender), SupplementalNameData.extraNames(nation, gender))
                : AfricanNameData.names(nation, gender);
        List<String> familyNames = nation == Nation.RUSSIA || !AfricanNameData.supports(nation)
                ? append(baseSurnames(nation, gender), SupplementalNameData.extraSurnames(nation))
                : AfricanNameData.surnames(nation);

        // Keep minority-specific lists out of the ordinary regional pool. Otherwise
        // supplemental data can silently make the rare Caucasus/Jewish branches much
        // more common than their explicit probability suggests.
        if (nation == Nation.RUSSIA) {
            java.util.Set<String> specialGiven = new java.util.HashSet<>(RussianMountainNameData.names(gender));
            specialGiven.addAll(JewishNameData.names(nation, gender));
            java.util.Set<String> specialFamily = new java.util.HashSet<>(RussianMountainNameData.surnames(gender));
            specialFamily.addAll(JewishNameData.surnames(nation));
            givenNames = givenNames.stream().filter(value -> !specialGiven.contains(value)).toList();
            familyNames = familyNames.stream().filter(value -> !specialFamily.contains(value)).toList();
        } else if (JewishNameData.supports(nation) && !AfricanNameData.supports(nation)) {
            java.util.Set<String> specialGiven = new java.util.HashSet<>(JewishNameData.names(nation, gender));
            java.util.Set<String> specialFamily = new java.util.HashSet<>(JewishNameData.surnames(nation));
            givenNames = givenNames.stream().filter(value -> !specialGiven.contains(value)).toList();
            familyNames = familyNames.stream().filter(value -> !specialFamily.contains(value)).toList();
        }
        return givenNames.get(random.nextInt(givenNames.size())) + " " + familyNames.get(random.nextInt(familyNames.size()));
    }


}
