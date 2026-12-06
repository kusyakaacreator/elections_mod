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
                "Агапов,Анисимов,Беляков,Буров,Власов,Горбачёв,Гордеев,Дементьев,Дьяков,Ершов,Жданов,Зимин,Калашников,Котов,Крюков,Лапин,Маслов,Носов,Рябинин,Трофимов");
            case BELARUS -> p(
                "Аляксей,Валер,Васіль,Вітаўт,Зміцер,Кастусь,Леанід,Мікола,Павел,Раман,Сцяпан,Тарас,Уладзіслаў,Фёдар,Ягор,Якуб,Арцём,Барыс,Лукаш,Мацвей",
                "Аксана,Алеся,Валянціна,Вераніка,Вольга,Галіна,Дар'я,Злата,Ілона,Кацярына,Карына,Любава,Марына,Надзея,Паліна,Святлана,Таісія,Яна,Яўгенія,Зарына",
                "Аўтухоў,Бараноўскі,Белякевіч,Бераснеў,Богуш,Васілеўскі,Гарбуноў,Глебаў,Даніловіч,Дуброўскі,Ждановіч,Завадскі,Каваль,Каменскі,Лазоўскі,Марціновіч,Новак,Радзівонаў,Савіцкі,Шыманскі");
            case UKRAINE -> p(
                "Арсен,Вадим,Василь,Владислав,Григорий,Данило,Захар,Лев,Любомир,Марко,Назар,Остап,Павло,Ростислав,Святослав,Тарас,Юрий,Ярема,Ярослав,Роман",
                "Богдана,Вікторія,Галина,Дарина,Єва,Злата,Іванна,Кіра,Лада,Марта,Мирослава,Орися,Софія,Стефанія,Тамара,Уляна,Христина,Ярина,Емілія,Яна",
                "Бабенко,Білик,Вакарчук,Гаврилюк,Гнатюк,Гордієнко,Данилюк,Захарченко,Клименко,Кучер,Левченко,Мартинюк,Остапенко,Руденко,Стеценко,Федорчук,Чумак,Яценко,Яремчук,Козуб");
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

    public static List<String> extraNames(PoliticalData.Nation nation, PoliticalData.Gender gender) {
        Pool pool = forNation(nation);
        return gender == PoliticalData.Gender.MALE ? pool.male() : pool.female();
    }
    public static List<String> extraSurnames(PoliticalData.Nation nation) {
        return forNation(nation).surnames();
    }
}
