package dev.kusyaka.elections_mod.data;

import java.util.Arrays;
import java.util.List;

/** Additional name pools for countries already present in earlier releases. */
public final class SupplementalNameData {
    private SupplementalNameData() {}
    private record Pool(List<String> male, List<String> female, List<String> surnames) {}
    private static List<String> words(String csv) {
        return Arrays.stream(csv.split(",")).map(String::trim).filter(s -> !s.isEmpty()).distinct().toList();
    }
    private static Pool p(String male, String female, String surnames) {
        return new Pool(words(male), words(female), words(surnames));
    }
    private static Pool forNation(PoliticalData.Nation n) {
        return switch (n) {
            case RUSSIA -> p(
                "Аким,Альберт,Анатолий,Валентин,Валерий,Виталий,Герман,Данила,Егор,Захар,Илья,Лев,Марк,Назар,Платон,Родион,Савелий,Филипп,Эмиль,Ян",
                "Агата,Адель,Аксинья,Алёна,Арина,Василиса,Ева,Злата,Инга,Кира,Лилия,Майя,Мирослава,Таисия,Устинья,Эвелина,Яна,Есения,Ника,Амина",
                "Агапов,Анисимов,Беляков,Буров,Власов,Горбачёв,Гордеев,Дементьев,Дьяков,Ершов,Жданов,Зимин,Калашников,Котов,Крюков,Лапин,Маслов,Носов,Рябинин,Трофимов,Медведев,Соловьёв,Назаров,Калинин,Максимов,Кузьмин,Филиппов,Егоров,Князев,Бобров");
            case BELARUS -> p(
                "Аляксей,Валер,Васіль,Вітаўт,Зміцер,Кастусь,Леанід,Мікола,Павел,Раман,Сцяпан,Тарас,Уладзіслаў,Фёдар,Ягор,Якуб,Арцём,Барыс,Лукаш,Мацвей,Альгерд,Аўгуст,Бажан,Генадзь,Дамінік,Еўсцігней,Захар,Ігнат,Клімент,Міраслаў,Радзім,Рыгор,Станіслаў,Фелікс,Хведар,Янка,Ярома,Яўхім",
                "Аксана,Алеся,Валянціна,Вераніка,Вольга,Галіна,Дар'я,Злата,Ілона,Кацярына,Карына,Любава,Марына,Надзея,Паліна,Святлана,Таісія,Яна,Яўгенія,Зарына,Агата,Анісія,Бажэна,Віёлетта,Гражына,Еўфрасіння,Зінаіда,Інга,Каміла,Ксенія,Лія,Магдалена,Ніка,Рэгіна,Роксана,Станіслава,Тамара,Эльвіра,Ядвіга",
                "Аўтухоў,Бараноўскі,Белякевіч,Бераснеў,Богуш,Васілеўскі,Гарбуноў,Глебаў,Даніловіч,Дуброўскі,Ждановіч,Завадскі,Каваль,Каменскі,Лазоўскі,Марціновіч,Новак,Радзівонаў,Савіцкі,Шыманскі,Кісялёў,Паўлючэнка,Рамановіч,Сцяпанаў,Чарняўскі,Апанасевіч,Багдановіч,Барановіч,Барысенка,Валадзько,Гапоненка,Журавель,Каспяровіч,Лісоўскі,Марцінкевіч,Паляшчук,Радзівіл,Старшынскі,Тумар,Фядосаў,Якубоўскі,Яноўскі");
            case UKRAINE -> p(
                "Арсен,Вадим,Василь,Владислав,Григорий,Данило,Захар,Лев,Любомир,Марко,Назар,Остап,Павло,Ростислав,Святослав,Тарас,Юрий,Ярема,Ярослав,Роман,Анатолій,Борислав,Василько,Всеволод,Гордій,Дем'ян,Євген,Ілля,Клим,Корній,Лука,Микита,Омелян,Прокіп,Ратибор,Семен,Тимофій,Федір,Хома,Юхим",
                "Богдана,Вікторія,Галина,Дарина,Єва,Злата,Іванна,Кіра,Лада,Марта,Мирослава,Орися,Софія,Стефанія,Тамара,Уляна,Христина,Ярина,Емілія,Яна,Ангеліна,Божена,Віра,Дарія,Євгенія,Зореслава,Іларія,Калина,Лукерія,Меланія,Надія,Одарка,Параска,Роксолана,Сніжана,Теодозія,Феодосія,Юстина,Ясміна",
                "Бабенко,Білик,Вакарчук,Гаврилюк,Гнатюк,Гордієнко,Данилюк,Захарченко,Клименко,Кучер,Левченко,Мартинюк,Остапенко,Руденко,Стеценко,Федорчук,Чумак,Яценко,Яремчук,Козуб,Білоус,Вербицький,Гуменюк,Дорошенко,Кравець,Абрамчук,Бабич,Барабаш,Барановський,Бондар,Ващук,Величко,Вишневський,Гайдук,Горбунов,Григорчук,Данченко,Дяченко,Жук,Заболотний,Капустін,Карпенко,Кириленко,Коваль,Костенко,Кучма,Литвин,Лозовий,Мироненко,Морозюк,Онищенко,Панченко,Рибак,Семенюк,Терещенко");
            case POLAND -> p(
                "Błażej,Bogumił,Bruno,Dominik,Gracjan,Henryk,Hubert,Iwo,Kacper,Kornel,Marcel,Miłosz,Oskar,Patryk,Radomir,Szymon,Tymon,Witold,Zbigniew,Żak",
                "Antonina,Blanka,Cecylia,Danuta,Elwira,Franciszka,Halina,Iga,Jadwiga,Lidia,Mariola,Milena,Oliwia,Renata,Róża,Stanisława,Teresa,Urszula,Wanda,Żaneta",
                "Błaszczyk,Czarnecki,Domagała,Głowacki,Janik,Kania,Kurek,Łukasik,Majewski,Olejniczak,Paluch,Przybylski, Sikora,Urban,Witkowski,Walczak,Zalewski,Żukowski,Kaczor,Baran");
            case USA -> p(
                "Aiden,Caleb,Cameron,Connor,Elijah,Ethan,Grayson,Isaac,Logan,Mason,Noah,Owen,Wyatt,Lucas,Colton,Jordan,Travis,Sean,Tyler,Zachary",
                "Avery,Brooklyn,Chloe,Faith,Hailey,Kayla,Lily,Madison,Mackenzie,Paige,Savannah,Skye,Stella,Zoey,Addison,Brianna,Leah,Morgan,Quinn,Taylor",
                "Bailey,Barrett,Burton,Chandler,Donovan,Ellington,Everett,Hamilton,Jefferson,Keller,Lawson,McCarthy,Mitchell,Prescott,Reese,Shepard,Sinclair,Turner,Whitaker,Wilson");
            case FRANCE -> p(
                "Adrien,Baptiste,Clément,Éloi,Étienne,Florian,Gaspard,Gilles,Jean-Baptiste,Loïc,Mathis,Noé,Quentin,Théo,Tristan,Valentin,Victor,Yann,Émile,Benoît",
                "Adèle,Aliénor,Capucine,Céleste,Clémence,Élise,Garance,Jeanne,Joséphine,Lou,Maëlys,Madeleine,Océane,Romane,Solène,Thaïs,Valentine,Violette,Ysée,Élodie",
                "Aubert,Barbier,Carpentier,Collet,Deschamps,Dupond,Etienne,Fleury,Jacquet,Leclerc,Marchal,Pasquier,Renard,Sauvage,Thibault,Valette,Charpentier,Leger,Perrot,Bourgeois");
            case GERMANY -> p(
                "Anton,Armin,Bastian,Bruno,Constantin,Elian,Emil,Fabian,Friedrich,Gregor,Hendrik,Jannik,Konrad,Maximilian,Niklas,Otto,Philipp,Theodor,Valentin,Wilhelm",
                "Alma,Amelie,Anneliese,Carla,Elisabeth,Freya,Greta,Henriette,Jette,Lotta,Lotte,Luisa,Mathilda,Melina,Pauline,Romy,Thea,Wilma,Yvonne,Zoe",
                "Ahrens,Albrecht,Baumann,Busch,Engel,Fuchs,Glaser,Heinrich,Heß,Kirchner,Krämer,Maier,Oppermann,Schubert,Seidel,Stark,Ulrich,Vogel,Winter,Ziegler");
            case ITALY -> p(
                "Achille,Alessio,Amadeo,Bruno,Dario,Elia,Enzo,Ezio,Fabio,Flavio,Giacomo,Luigi,Marcello,Massimo,Paolo,Renato,Silvio,Valerio,Vittorio,Zeno",
                "Alba,Angelica,Aria,Caterina,Costanza,Eleonora,Federica,Fiorella,Franca,Letizia,Livia,Mia,Noemi,Olimpia,Rosa,Serena,Teresa,Vittoria,Zelda,Beatrice",
                "Amato,Bellucci,Benedetti,Cattaneo,De Santis,Donati,Fiore,Giuliani,Grassi,Marchetti,Monti,Parisi, Pellegrini, Pellegrino, Rizzi, Santoro,Testa,Valentini,Villa,Zanetti");
            case SPAIN -> p(
                "Adrián,Agustín,Ángel,Borja,Bruno,Diego,Enzo,Gael,Gonzalo,Ignacio,Iker,Jaime,Joel,Leo,Matías,Raúl,Rubén,Unai,Thiago,Álex",
                "Ainhoa,Alba,Alma,Amaya,Blanca,Carolina,Clara,Estrella,Jimena,Laia,Marina,Olaya,Paloma,Rebeca,Silvia,Triana,Valeria,Vega,Vera,Noa",
                "Aguilar,Calvo,Castillo,Cortés,Delgado,Esteban,Fuentes,Guerrero,Iglesias,Lozano,Marín,Medina,Méndez,Ortega,Rey,Rubio,Santos,Soler,Vidal,Calderón");
            case PORTUGAL -> p(
                "Afonso,André,Bruno,Diogo,Francisco,Gonçalo,Henrique,João,Leonel,Martim,Tomé,Tiago,Simão,Salvador,Tomás,Vasco,Valentim,Artur,Gaspar,Luís",
                "Beatriz,Bruna,Catarina,Constança,Filipa,Inês,Leonor,Matilde,Mafalda,Mariana,Raquel,Sara,Teresa,Carolina,Francisca,Joana,Lara,Luísa,Vitória,Margarida",
                "Almeida,Barbosa,Carvalho,Correia,Esteves,Ferreira,Figueiredo,Leal,Lopes,Martins,Monteiro,Moreira,Nogueira,Pinto,Ribeiro,Rocha,Sousa,Teixeira,Valente,Coelho");
            case BRAZIL -> p(
                "Caio,Cauã,Enzo,Felipe,Heitor,João Pedro,José,Luiz,Marcelo,Otávio,Renan,Ruan,Samuel,Thiago,Vinícius,Adriano,Bruno,Danilo,Igor,Leandro",
                "Bianca,Camila,Clara,Débora,Eduarda,Estela,Fernanda,Giovana,Isabela,Júlia,Larissa,Mariana,Nicole,Patrícia,Rafaela,Rebeca,Vitória,Yasmin,Luana,Manuela",
                "Alves,Barros,Batista,Campos,Cardoso,Correia,Cunha,Freitas,Garcia,Gomes,Lima,Lopes,Miranda,Nascimento,Oliveira,Rezende,Santana,Teixeira,Vieira,Moura");
            case ISRAEL -> p(
                "Aharon,Asaf,Baruch,Daniel,Eitan,Elior,Eliezer,Eyal,Itamar,Meir,Moshe,Noam,Rafael,Roi,Shai,Shlomo,Uri,Yair,Yehuda,Zev",
                "Avigail,Chaya,Devorah,Esther,Hadas,Ilana,Leah,Meital,Michal,Noa,Orly,Rivka,Shira,Talia,Yael,Yarden,Adina,Batya,Galit,Shoshana",
                "Bar-On,Barak,Ben-David,Ben-Ami,Cohen,Friedman,Goldberg,Levi,Mizrahi,Peretz,Rosenberg,Rubin,Shapiro,Shlomo,Weiss,Zahavi,Avraham,Azoulay,Dahan,Katz");
            case SERBIA -> p(
                "Aleksa,Bogdan,Branislav,Dražen,Dušan,Lazar,Luka,Mateja,Miljan,Miloš,Mirko,Nenad,Novak,Petar,Relja,Strahinja,Vasilije,Vuk,Žarko,Živko",
                "Anđelija,Danijela,Isidora,Jovana,Lenka,Milica,Nevena,Nikolina,Olivera,Radmila,Stana,Teodora,Una,Valentina,Vanja,Zorana,Danica,Ksenija,Lena,Tamara",
                "Babić,Bošković,Bulatović,Đukić,Gavrilović,Janković,Knežević,Lazić,Milinković,Obradović,Pantić,Radulović,Stojković,Subotić,Šćepanović,Veljković,Vidaković,Vučković,Zarić,Zorić");
            case ROMANIA -> p(
                "Alin,Alexei,Andrei,Ciprian,Costin,Cristian,Dorin,Emilian,Florin,George,Horațiu,Lucian,Mircea,Octavian,Petru,Raul,Sebastian,Valeriu,Vasile,Vlad",
                "Adelina,Alessia,Anamaria,Claudia,Crina,Doina,Elena,Florina,Ilinca,Ioana,Irina,Laura,Loredana,Mirela,Otilia,Petronela,Roxana,Ștefania,Teodora,Valentina",
                "Baciu,Balan,Botezatu,Ciobanu,Cojocaru,Constantin,Crăciun,Dumitrescu,Enache,Georgescu,Grigore,Iliescu,Lazăr,Manole,Marinescu,Petrescu,Pop,Rusu,Stanciu,Voicu");
            case HUNGARY -> p(
                "Ábel,Ákos,Barna,Bence,Botond,Domonkos,Endre,Gellért,Imre,Kristóf,Lehel,Marcell,Mihály,Richárd,Szabolcs,Tibor,Vince,Zalán,Zsolt,Áron",
                "Amira,Anikó,Bíborka,Csenge,Dóra,Emese,Enikő,Flóra,Ilka,Luca,Lujza,Melani,Nóra,Réka,Virág,Zita,Zoé,Ágnes,Lilla,Petra",
                "Balogh,Barta,Bíró,Bodnár,Csorba,Faragó,Fodor,Gulyás,Hegedűs,Kardos,Kerekes,Lantos,Major,Pásztor,Pintér,Szűcs,Török,Váradi,Varga,Vincze");
            case CANADA -> p(
                "Aiden,Asher,Beau,Caleb,Colin,Declan,Emmett,Evan,Griffin,Hudson,Jacob,Julien,Liam,Logan,Noah,Oliver,Quinn,Rowan,Samuel,Theodore",
                "Avery,Chloé,Élodie,Émilie,Hailey,Harper,Isabelle,Jade,Juliette,Maeve,Maisie,Olivia,Penelope,Quinn,Rosalie,Sophie,Thea,Valerie,Violet,Zoe",
                "Anderson,Beaulieu,Bouchard,Campbell,Cloutier,Desjardins,Fortin,Gagnon,Gauthier,MacDonald,MacLeod,McKenzie,Morrison,Parent,Perreault,Picard,Robertson,Thibault,Walker,Young");
            default -> new Pool(List.of(), List.of(), List.of());
        };
    }

    private static List<String> merge(List<String> base, List<String> additions) {
        java.util.ArrayList<String> result = new java.util.ArrayList<>(base);
        for (String value : additions) if (!result.contains(value)) result.add(value);
        return List.copyOf(result);
    }

    private static boolean centralEurope(PoliticalData.Nation nation) {
        return switch (nation) {
            case GERMANY, AUSTRIA, SWITZERLAND_GERMAN, SWITZERLAND_FRENCH,
                    BELGIUM_GERMAN, BELGIUM_FRENCH, LUXEMBOURG_GERMAN, LUXEMBOURG_FRENCH -> true;
            default -> false;
        };
    }

    private static List<String> regionalMaleNames(PoliticalData.Nation nation) {
        // Cyrillic Russian supplemental names are reserved for Russia; other eastern-European
        // countries use their own country-specific NationNameData/SupplementalNameData pools.
        if (nation == PoliticalData.Nation.RUSSIA) return words("Бронислав,Венцеслав,Генрик,Емельян,Исидор,Климент,Мирослав,Радослав,Святополк,Тадеуш,Фабиан,Яромир,Всеволод,Богуслав,Лешек");
        if (centralEurope(nation)) return words("Alwin,Anselm,Bernd,Bodo,Carsten,Detlef,Egon,Ernst,Heiko,Holger,Joachim,Klaus,Lothar,Reinhold,Volker");
        if (nation == PoliticalData.Nation.USA) return words("Austin,Blake,Chase,Derek,Dylan,Gavin,Hunter,Isaiah,Jayden,Justin,Keith,Landon,Malcolm,Preston,Trevor");
        return List.of();
    }

    private static List<String> regionalFemaleNames(PoliticalData.Nation nation) {
        if (nation == PoliticalData.Nation.RUSSIA) return words("Аделина,Бронислава,Влада,Гражина,Доминика,Звенислава,Илона,Лидия,Милена,Надежда,Олеся,Рената,Станислава,Ядвига,Зоряна");
        if (centralEurope(nation)) return words("Anke,Brigitte,Elke,Franziska,Gerda,Gisela,Heike,Ingrid,Irmgard,Marianne,Petra,Ruth,Ute,Waltraud,Annelore");
        if (nation == PoliticalData.Nation.USA) return words("Aubrey,Bailey,Claire,Dakota,Emily,Gabriella,Hannah,Isabella,Jade,Kelsey,Lauren,Melanie,Payton,Reagan,Whitney");
        return List.of();
    }

    private static List<String> regionalSurnames(PoliticalData.Nation nation) {
        if (nation == PoliticalData.Nation.RUSSIA) return words("Архипов,Баженов,Бурцев,Веденин,Гайдук,Гончаров,Гордеенко,Демьянов,Емельянов,Жилин,Зорин,Кабанов,Косарев,Кондратов,Коновалов,Львов,Кудряшов,Лихачёв,Лукин,Макеев,Мартынов,Миронов,Панфилов,Прокофьев,Родионов,Сафонов,Селезнёв,Суханов,Тихонов,Шестаков");
        if (centralEurope(nation)) return words("Albers,Altmann,Bender,Berg,Beutel,Brinkmann,Buschmann,Dietz,Franke,Fritsch,Geisler,Henning,Hesse,Hoff,Jung,Kaufmann,Kluge,Kühn,Lindner,Mertens,Mohr,Nowak,Paulsen,Reimann,Schilling,Schreiber,Stahl,Thiele,Vogt,Wolff");
        if (nation == PoliticalData.Nation.USA) return words("Abbott,Atwood,Blackwell,Atkins,Boone,Bowman,Calhoun,Callahan,Carson,Dalton,Clayton,Compton,Conrad,Donahue,Drake,Ellison,Fletcher,Fowler,Garrison,Gibbs,Hardy,Hawkins,Holland,McCoy,Mullins,Nichols,Payne,Quincy,Randolph,Whitmore");
        return List.of();
    }

    public static List<String> extraNames(PoliticalData.Nation nation, PoliticalData.Gender gender) {
        Pool pool = forNation(nation);
        List<String> base = gender == PoliticalData.Gender.MALE ? pool.male() : pool.female();
        List<String> regional = gender == PoliticalData.Gender.MALE
                ? regionalMaleNames(nation) : regionalFemaleNames(nation);
        return merge(base, regional);
    }

    public static List<String> extraSurnames(PoliticalData.Nation nation) {
        return merge(forNation(nation).surnames(), regionalSurnames(nation));
    }
}
