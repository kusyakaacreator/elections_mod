package dev.kusyaka.elections_mod.data;

import java.util.List;

/** Regional name pools used by character creation and generated political leaders. */
final class NationNameData {
    private NationNameData() {}

    private record SetData(List<String> male, List<String> female,
                           List<String> maleSurnames, List<String> femaleSurnames) {}

    private static List<String> words(String csv) { return java.util.Arrays.stream(csv.split(",")).map(String::trim).filter(value -> !value.isEmpty()).distinct().toList(); }
    private static SetData common(String male, String female, String surnames) {
        List<String> family = words(surnames);
        return new SetData(words(male), words(female), family, family);
    }
    private static SetData gendered(String male, String female, String maleFamily, String femaleFamily) {
        return new SetData(words(male), words(female), words(maleFamily), words(femaleFamily));
    }

    static List<String> names(PoliticalData.Nation nation, PoliticalData.Gender gender) {
        SetData set = forNation(nation);
        return gender == PoliticalData.Gender.MALE ? set.male() : set.female();
    }
    static List<String> surnames(PoliticalData.Nation nation, PoliticalData.Gender gender) {
        SetData set = forNation(nation);
        return gender == PoliticalData.Gender.MALE ? set.maleSurnames() : set.femaleSurnames();
    }

    private static SetData forNation(PoliticalData.Nation nation) {
        return switch (nation) {
            case GERMANY, SWITZERLAND_GERMAN, BELGIUM_GERMAN, LUXEMBOURG_GERMAN, AUSTRIA -> common(
                "Alexander,Benjamin,Christian,Daniel,David,Dirk,Erik,Felix,Florian,Frank,Georg,Hans,Heinrich,Jakob,Jan,Johannes,Jonas,Josef,Julian,Karl,Leon,Lucas,Lukas,Markus,Martin,Matthias,Michael,Oliver,Paul,Stefan",
                "Anna,Anja,Charlotte,Clara,Elena,Emilia,Emma,Franziska,Greta,Hannah,Heidi,Ida,Johanna,Julia,Karina,Klara,Laura,Lena,Leonie,Lisa,Louisa,Marie,Martina,Melanie,Nina,Paula,Sabine,Sophie,Theresa,Valentina",
                "Müller,Schmidt,Schneider,Fischer,Weber,Meyer,Wagner,Becker,Hoffmann,Schäfer,Koch,Bauer,Richter,Klein,Wolf,Schröder,Neumann,Schwarz,Zimmermann,Braun,Krüger,Hofmann,Hartmann,Lange,Schmitt,Werner,Schmitz,Krause,Meier,Lehmann");
            case SPAIN -> common(
                "Alejandro,Alberto,Andrés,Antonio,Carlos,Daniel,David,Diego,Eduardo,Emilio,Enrique,Fernando,Francisco,Gabriel,Hugo,Iván,Javier,José,Juan,Lucas,Manuel,Marcos,Mario,Martín,Miguel,Pablo,Pedro,Rafael,Sergio,Álvaro",
                "Adriana,Alejandra,Alicia,Ana,Andrea,Ángela,Beatriz,Carmen,Carla,Claudia,Cristina,Elena,Inés,Isabel,Laura,Lucía,María,Marta,Martina,Natalia,Noelia,Paula,Raquel,Sara,Sofía,Teresa,Valentina,Verónica,Victoria,Yolanda",
                "García,Fernández,González,Rodríguez,López,Martínez,Sánchez,Pérez,Gómez,Martín,Jiménez,Ruiz,Hernández,Díaz,Moreno,Muñoz,Álvarez,Romero,Alonso,Gutiérrez,Navarro,Torres,Domínguez,Vázquez,Ramos,Gil,Ramírez,Serrano,Blanco,Molina");
            case ITALY -> common(
                "Alessandro,Andrea,Antonio,Carlo,Daniele,Davide,Diego, Edoardo,Enrico,Federico,Filippo,Francesco,Gabriele,Giacomo,Giorgio,Giovanni,Giuseppe,Leonardo,Lorenzo,Luca,Marco,Matteo, Michele,Nicola,Paolo,Pietro,Riccardo,Roberto,Stefano,Tommaso",
                "Alessia, Alice,Anna,Beatrice,Chiara,Claudia,Elena,Elisa,Francesca,Gaia,Giulia,Greta,Ilaria,Laura,Lucia,Martina,Matilde,Michelle,Paola,Roberta,Sara,Silvia,Sofia,Teresa,Valentina,Veronica,Viola,Emma,Giorgia,Noemi",
                "Rossi,Russo,Ferrari,Esposito,Bianchi,Romano,Colombo,Bruno,Ricci,Marino,Greco,Barbieri,Moretti,Conti,Giordano,Rinaldi,Caruso,Mariani,Fontana,De Luca,Ferrara,Galli,Martini,Leone,Longo,Gentile,Martinelli,Vitali,Lombardi,Serra");
            case POLAND -> gendered(
                "Adam,Adrian,Andrzej,Artur,Bartosz,Cezary,Damian,Dawid,Filip,Grzegorz,Jakub,Jan,Janusz,Jerzy,Kacper,Kamil,Krzysztof,Łukasz,Maciej,Marek,Mariusz,Mateusz,Michał,Paweł,Piotr,Rafał,Robert,Sebastian,Tomasz,Wojciech",
                "Agnieszka,Aleksandra,Anna,Barbara,Beata,Dominika,Dorota,Ewa,Gabriela,Hanna,Joanna,Julia,Justyna,Katarzyna,Kinga,Krystyna,Magdalena,Małgorzata,Martyna,Natalia,Paulina,Renata,Sylwia,Teresa,Weronika,Zofia,Monika,Karolina,Patrycja,Elżbieta",
                "Nowak,Kowalski,Wiśniewski,Wójcik,Kowalczyk,Kamiński,Lewandowski,Zieliński,Szymański,Woźniak,Dąbrowski,Kozłowski,Jankowski,Mazur,Wojciechowski,Kwiatkowski,Krawczyk,Kaczmarek,Piotrowski,Grabowski,Zając,Pawłowski,Król,Wieczorek,Jabłoński,Wróbel,Nowicki,Maj,Adamczyk,Olszewski",
                "Nowak,Kowalska,Wiśniewska,Wójcik,Kowalczyk,Kamińska,Lewandowska,Zielińska,Szymańska,Woźniak,Dąbrowska,Kozłowska,Jankowska,Mazur,Wojciechowska,Kwiatkowska,Krawczyk,Kaczmarek,Piotrowska,Grabowska,Zając,Pawłowska,Król,Wieczorek,Jabłońska,Wróbel,Nowicka,Maj,Adamczyk,Olszewska");
            case BELARUS -> gendered(
                "Аляксандр,Андрэй,Аляксей,Арцём,Барыс,Вадзім,Валерый,Віктар,Дзмітрый,Ігар,Іван,Кірыл,Мікалай,Міхаіл,Павел,Сяргей,Уладзімір,Яўген,Раман,Яраслаў,Зміцер,Кастусь,Леанід,Мікола,Сцяпан,Тарас,Уладзіслаў,Якуб,Васіль,Пятро",
                "Алена,Анастасія,Вольга,Ганна,Кацярына,Ірына,Ларыса,Людміла,Марыя,Наталля,Алеся,Валянціна,Вераніка,Галіна,Дар'я,Злата,Ілона,Карына,Любоў,Марына,Надзея,Паліна,Святлана,Таісія,Яна,Зарына,Мілана,Ніна,Юлія,Сафія",
                "Іваноў,Каваленка,Сідарэнка,Краўчанка,Ганчар,Бяляеў,Казлоў,Мельнік,Пятроў,Мароз,Жукоўскі,Савіцкі,Бандарэнка,Лук'янаў,Кісялёў,Навіцкі,Раманоўскі,Шаўчэнка,Ярмоленка,Кавальчук,Бараноўскі,Васілеўскі,Даніловіч,Дуброўскі,Ждановіч,Завадскі,Каменскі,Марціновіч,Новак,Шыманскі",
                "Іванова,Каваленка,Сідарэнка,Краўчанка,Ганчар,Бяляева,Казлова,Мельнік,Пятрова,Мароз,Жукоўская,Савіцкая,Бандарэнка,Лук'янава,Кісялёва,Навіцкая,Раманоўская,Шаўчэнка,Ярмоленка,Кавальчук,Бараноўская,Васілеўская,Даніловіч,Дуброўская,Ждановіч,Завадская,Каменская,Марціновіч,Новак,Шыманская");
            case UKRAINE -> gendered(
                "Андрій,Богдан,Володимир,Віталій,Дмитро,Іван,Ігор,Максим,Михайло,Олександр,Мирослав,Арсен,Вадим,Василь,Владислав,Григорій,Данило,Захар,Лев,Любомир,Марко,Назар,Остап,Павло,Ростислав,Святослав,Тарас,Юрій,Ярема,Ярослав",
                "Анастасія,Валентина,Ганна,Дарина,Катерина,Леся,Людмила,Марія,Наталія,Оксана,Зоряна,Соломія,Богдана,Вікторія,Єва,Злата,Іванна,Кіра,Лада,Марта,Мирослава,Орися,Стефанія,Тамара,Уляна,Христина,Ярина,Емілія,Яна,Олена",
                "Шевченко,Коваленко,Бондаренко,Бойко,Ткаченко,Кравченко,Мельник,Ковальчук,Поліщук,Мороз,Савченко,Петренко,Гриценко,Лисенко,Романюк,Олійник,Павлюк,Козак,Сидоренко,Мазур,Шелемаха,Бабенко,Білик,Вакарчук,Гаврилюк,Гнатюк,Гордієнко,Данилюк,Захарченко,Клименко",
                "Шевченко,Коваленко,Бондаренко,Бойко,Ткаченко,Кравченко,Мельник,Ковальчук,Поліщук,Мороз,Савченко,Петренко,Гриценко,Лисенко,Романюк,Олійник,Павлюк,Козак,Сидоренко,Мазур,Шелемаха,Бабенко,Білик,Вакарчук,Гаврилюк,Гнатюк,Гордієнко,Данилюк,Захарченко,Клименко");
            case HUNGARY -> common(
                "Ádám,András,Attila,Balázs,Bence,Benedek,Csaba,Dániel,Dávid,Ernő,Ferenc,Gábor,Gergő,György,István,János,József,Károly,Levente,László,Márk,Márton,Máté,Miklós,Norbert,Péter,Róbert,Sándor,Tamás,Zoltán",
                "Anita,Ágnes,Barbara,Boglárka,Brigitta,Eszter,Éva,Gabriella,Hanna,Helga,Ilona,Judit,Katalin,Kinga,Klára,Laura,Lilla,Marianna,Márta,Melinda,Noémi,Orsolya,Petra,Réka,Zsuzsanna,Sára,Timea,Valéria,Viktória,Zsófia",
                "Nagy,Kovács,Tóth,Szabó,Horváth,Varga,Kiss,Molnár,Németh,Farkas,Balogh,Papp,Lakatos,Takács,Juhász,Mészáros,Oláh,Simon,Rácz,Fekete,Szűcs,Boros,Gál,Somogyi,Antal,Katona,Orbán,Sipos,Fehér,Veres");
            case ROMANIA, MOLDOVA -> common(
                "Adrian,Alexandru,Andrei,Antonio,Bogdan,Cătălin,Cristian,Darius,David,Dragoș,Florin, Gabriel,George,Ionuț,Iulian,Liviu,Luca,Marian,Marius,Mihai,Nicolae,Paul,Pavel,Petru,Radu,Rareș,Sorin,Ștefan,Valentin,Vlad",
                "Alexandra,Alina,Andreea,Anca,Antonia,Corina,Daniela,Diana,Elena,Elisabeta, Ioana,Irina,Laura,Livia,Luiza,Maria,Mirela,Monica,Nicoleta, Oana,Paula,Raluca, Roxana,Sabina,Simona,Sofia,Teodora,Valentina,Veronica,Ioana",
                "Popescu,Ionescu,Popa,Stan,Dumitru,Stoica,Gheorghe, Radu,Constantin,Marin,Florea, Dobre,Preda,Diaconu,Tudor,Serban,Munteanu,Ilie,Petrescu,Barbu,Nistor,Enache,Voicu,Grigore,Lupu,Neagu,Anghel,Cristea, Pavel, Matei");
            case CZECHIA, SLOVAKIA -> gendered(
                "Adam,Andrej,Antonín,David,Filip,Jakub,Jan,Jaroslav,Jiří,Josef,Karel,Lukáš,Martin,Matěj,Michal,Milan,Ondřej,Pavel,Petr,Radek,Richard,Robert,Stanislav,Šimon,Tomáš,Václav,Viktor,Vojtěch,Zdeněk,Štefan",
                "Adéla,Alena,Anna,Barbora,Daniela,Eliška,Eva,Hana,Helena,Jana,Karolína,Klára,Lenka,Linda,Lucie,Marie,Markéta,Martina,Michaela,Nela,Nikola,Petra,Radka,Simona,Soňa,Tereza,Veronika,Věra,Zuzana,Kristýna",
                "Novák,Svoboda,Novotný,Dvořák,Černý,Procházka,Kučera,Veselý,Horák,Němec,Marek,Pospíšil,Hájek,Král,Jelínek,Růžička,Beneš,Fiala,Sedláček,Doležal,Zeman,Kolář,Navrátil,Čermák,Vaněk,Urban,Bláha,Kovář,Kříž,Šimek",
                "Nováková,Svobodová,Novotná,Dvořáková,Černá,Procházková,Kučerová,Veselá,Horáková,Němcová,Marková,Pospíšilová,Hájková,Králová,Jelínková,Růžičková,Benešová,Fialová,Sedláčková,Doležalová,Zemanová,Kolářová,Navrátilová,Čermáková,Vaňková,Urbanová,Bláhová,Kovářová,Křížová,Šimková");
            case SERBIA, CROATIA, BOSNIA_HERZEGOVINA, YUGOSLAVIA -> common(
                "Aleksandar,Andrej,Ante,Božidar,Dejan,Filip,Goran,Ivan,Josip,Luka,Marko,Mario,Martin,Matija,Milan,Miloš,Mirko,Nikola,Ognjen,Petar,Predrag,Rade,Stefan,Stjepan,Tihomir,Tomislav,Vladimir,Vuk,Zoran,Željko",
                "Ana,Anđela,Danica,Dragana,Ivana,Jelena,Josipa,Katarina,Kristina,Marija,Milena,Milica,Nada,Nina,Petra,Sanja,Sara,Snježana,Teodora,Valentina,Vesna, Zorana,Andrea,Barbara,Branka,Dubravka,Helena,Lucija,Maja,Tamara",
                "Jovanović,Petrović,Nikolić,Marković,Đorđević,Stojanović,Ilić,Stanković,Pavlović,Popović,Kovačević,Horvat,Kovač,Babić,Marić,Novak,Božić,Perić,Balaž,Šarić,Hadžić,Delić,Mehmedović,Krstić,Mitrović,Radović,Tomić,Vuković,Antić,Šimić");
            case GEORGIA -> common(
                "Aleksandre,Andria,Avtandil,Beka,Davit,Demetre,Giorgi,Givi,Grigol,Irakli,Ilia,Levan,Luka,Mamuka,Mikheil,Nika,Paata,Revaz,Saba,Shota,Tamaz,Tedo,Temur,Tornike, Vakhtang,Vano, Zurab,Zurabi,Zurab,Archil",
                "Ana,Anano,Barbare,Elene,Ekaterine,Eliso,Eteri,Gvantsa,Ketevan,Lali,Lika,Maia,Mariam,Marika,Medea,Mzia,Nana,Natia,Nino,Rusudan,Salome,Tamar,Tatia,Tea,Teona,Tiko,Tinatin,Tsira,Manana,Khatuna",
                "Beridze,Kapanadze,Gelashvili,Maisuradze,Chikovani,Lomidze,Tsiklauri,Abashidze,Khutsishvili,Metreveli,Shengelia,Gogoladze,Kiknadze,Kvaratskhelia,Mchedlishvili,Japaridze,Nozadze,Gorgadze,Tsereteli,Chkheidze,Kharadze,Gachechiladze,Kandelaki,Chanturia,Maisashvili,Chikhladze,Tsintsadze,Kikvidze,Dvalishvili,Nadareishvili");
            case ARMENIA -> common(
                "Ashot,Aram,Armen,Artak,Artur,Arman,Bagrat,Davit,Erik,Gagik,Gor,Hayk,Hovhannes,Levon,Manuel, Karen,Karapet,Mher,Narek,Rafael,Sarkis,Serob,Tigran,Vahan,Varazdat,Vardan,Vahe,Vazgen,Arsen,Grigor",
                "Ani,Anahit,Anoush,Armine,Hasmik,Lilit,Lusine,Mane,Mariam,Mary,Milena,Nareh,Narine,Nune,Satenik,Shoghik,Sona,Susanna,Tatev,Tamar,Tsovinar,Victoria,Arpine,Elina,Emma,Gayane,Karine,Marine,Ruzanna,Siranush",
                "Grigoryan,Sargsyan,Harutyunyan,Hakobyan,Khachatryan,Petrosyan,Vardanyan,Avetisyan,Kirakosyan,Manukyan,Galstyan, Mkrtchyan,Stepanyan,Ghazaryan,Melikyan,Karapetyan,Martirosyan,Simonyan,Ohanyan,Gevorgyan,Babayan,Danielyan,Torosyan,Arakelyan,Aleksanyan,Gabrielyan,Mirzoyan,Abrahamyan,Hovhannisyan,Asatryan");
            case TURKEY -> common(
                "Ahmet,Ali,Alp,Arda,Barış,Berk,Burak,Can,Cem,Deniz,Emre,Erhan,Erkan,Fatih,Halil,Hakan,İbrahim,Kaan,Kerem,Mehmet,Mert,Mustafa,Oğuz,Ömer,Onur,Serkan,Taner,Yusuf,Zafer,Volkan",
                "Açelya,Aslı,Ayşe,Bahar,Banu,Begüm,Beren,Burcu,Defne,Deniz,Derya,Elif,Esra,Eylül,Fatma,Gizem,Gül,İpek, Leyla,Melek,Melis,Merve,Nazlı,Nehir,Nisa,Selin,Tuğba,Yasemin,Zeynep,Şule",
                "Yılmaz,Kaya,Demir,Çelik,Şahin,Yıldız,Yıldırım,Öztürk,Aydın,Özdemir,Arslan,Doğan,Kılıç,Aslan,Çetin,Kara,Koç,Kurt,Özkan,Şimşek,Polat,Özcan,Korkmaz,Erdoğan,Kaplan,Aktaş,Keskin,Taş,Bozkurt,Özer");
            case GREECE -> common(
                "Alexandros,Andreas,Antonis,Christos,Dimitris,Evangelos,Georgios,Giannis,Ioannis,Konstantinos,Kyriakos,Lefteris,Manolis,Markos,Michalis,Nikos,Panagiotis,Petros,Stavros,Theodoros,Thomas,Vasilis,Yannis,Achilleas,Aris,Charalambos,Filippos,Leonidas,Spyridon,Stefanos",
                "Agapi,Alexandra,Anastasia,Andriana,Angeliki,Anna,Athina,Chrysa,Dimitra,Eleni,Georgia,Ioanna,Katerina,Konstantina,Kyriaki,Lambrini,Magda, Maria,Marina,Niki,Olga,Panagiota,Paraskevi,Sofia,Stella,Theodora,Vasiliki,Zoi,Despina,Melina",
                "Papadopoulos,Papadopoulou,Georgiou,Oikonomou,Papageorgiou,Vlachos,Nikolaou,Antoniou,Vasileiou,Ioannou,Karagiannis,Konstantinou,Dimitriou,Petropoulos,Christodoulou,Theodorou,Andreou,Katsaros,Stavropoulos,Alexiou,Giannopoulos,Michailidis,Markou,Panagiotou,Triantafyllou,Karamanlis,Samaras,Manolis,Tsakalotos,Mitropoulos");
            case BULGARIA -> gendered(
                "Aleksandar,Angel,Atanas,Bogdan,Boris,Danail,Dimitar,Georgi,Hristo,Ivan,Kaloyan,Kiril,Konstantin,Krasimir,Martin,Metodi,Mihail,Nikola,Petar,Plamen,Radoslav,Simeon,Stanislav,Stefan,Todor,Valentin,Vasil,Viktor,Yordan,Zdravko",
                "Albena,Anelia,Antonia,Daniela,Desislava,Elena,Emilia,Gergana,Irina,Ivana,Kalina,Kristina,Magdalena,Maria,Marina,Milena,Monika,Nadezhda,Neli,Petya,Radostina,Simona,Stefka,Tanya,Teodora,Victoria,Yana,Yoana,Zornitsa,Denitsa",
                "Ivanov,Georgiev,Dimitrov,Petrov,Nikolov,Stoyanov,Todorov,Angelov,Iliev,Atanasov,Vasilev,Kolev,Marinov,Popov,Kirov,Stefanov,Hristov,Kostov,Velikov,Mitov,Pavlov,Borisov,Yordanov,Valchev,Ganchev,Traykov,Genov,Spasov,Raykov,Bozhkov",
                "Ivanova,Georgieva,Dimitrova,Petrova,Nikolova,Stoyanova,Todorova,Angelova,Ilieva,Atanasova,Vasileva,Koleva,Marinova,Popova,Kirova,Stefanova,Hristova,Kostova,Velikova,Mitova,Pavlova,Borisova,Yordanova,Valcheva,Gancheva,Traykova,Genova,Spasova,Raykova,Bozhkova");
            case AZERBAIJAN -> common(
                "Ağa,Anar,Asif,Araz,Aslan,Babək,Elçin,Elşad,Fuad,Fərid,Həsən,İlqar,Kamran,Mehrac,Mehman,Murad,Namiq,Nicat,Orxan,Ramin,Rəşad,Rövşən,Sabir,Samir,Taleh,Tural,Ülvi,Vüqar,Yusif,Zaur",
                "Afaq,Aygün,Aysel,Banu,Çinarə,Dilarə,Elmira,Fidan,Günay,Gülər,Humay,Lalə,Leyla,Məleykə,Mələk,Nərgiz,Nigar,Nuray,Sevda,Sevil,Şəbnəm,Ülviyyə,Vəfa,Xədicə,Yasəmən,Zəhra,Zeynəb,Zümrüd,Arzu,İlahə",
                "Məmmədov,Əliyev,Hüseynov,Quliyev,Əhmədov,İsmayılov,Abbasov,Həsənov, Məmmədli,Mustafayev,Ələkbərov,Şükürov,İbrahimov,Əsgərov,Mehdiyev,Mirzəyev, Rzayev,Tağıyev,Orucov, Vəliyev, Cəfərov,Sadıqov,Babayev,Qasımov, Məlikov, Nəsirov, Cavadov,Əliyeva, Məmmədova,Əliyev");
            case ALBANIA -> common(
                "Agim,Albert,Altin,Arben,Ardit,Arjan,Artan,Besnik, Dritan,Edmond,Elton,Erion,Flamur,Gentian,Ilir,Kastriot,Klajdi,Ledion, Luan,Mark,Meriton,Petrit, Shkëlzen,Sokol,Taulant,Valon, Viktor,Visar,Ylli,Arlind",
                "Alba,Anila,Arta,Besa,Blerta,Brikena, Dafina, Donika,Elira,Elona,Erjona, Esmeralda,Flutura, Genta, Jona, Kaltrina, Klea, Luljeta,Manjola, Marsela, Mirela, Ornela, Pranvera, Rudina, Sara,Teuta,Valbona,Vjollca, Xhensila, Zana",
                "Hoxha,Shehu,Çela,Marku,Meta,Kola,Gjoka, Dervishi, Leka, Gjoni, Kastrati, Berisha, Shala,Hasani, Rraci, Gashi, Krasniqi, Morina,Bytyqi, Ramaj, Balla, Doda, Pasha, Prifti, Lleshi, Kurti, Bushi, Mema, Nika, Gjini");
            case NETHERLANDS -> common(
                "Aart,Adriaan,Arjan,Bas,Bram,Cornelis,Daan,Diederik,Dirk,Erik,Floris,Frank,Hendrik,Jacob,Jan,Jeroen,Johan,Joost,Lars,Lucas,Maarten,Mark,Matthijs,Max,Niels,Pieter,Robin,Thomas,Thijs,Willem",
                "Anouk,Anne,Bente,Charlotte,Danielle,Emma,Femke,Fleur,Ilse,Iris,Isa,Johanna,Julia,Lieke,Lisa,Lotte,Maartje,Marieke,Marit,Merel,Michelle,Noor,Roos,Sanne,Saskia,Sophie,Stella,Tess,Veerle,Yara",
                "De Jong,Jansen,De Vries,Van den Berg,Van Dijk,Bakker,Janssen,Visser,Smit,Meijer,De Boer,Mulder,De Groot,Bos, Vos,Peters,Hendriks,Van Leeuwen,Dekker,Brouwer,De Wit,Dijkstra,Smits,De Graaf,Van der Meer,Van der Linden,Kok,Jacobs,De Bruijn,Schouten");
            case ISRAEL -> common(
                "Avi,Noam,Eitan,David,Yonatan,Daniel,Itai,Amir,Shai,Uri,Erez,Omer,Yuval,Lior,Gal,Itamar,Boaz,Doron,Nadav,Assaf,Elad,Ronen,Gilad,Barak,Meir",
                "Yael,Noa,Miriam,Tamar,Avigail,Leah,Shira,Esther,Adi,Orly,Michal,Tali,Roni,Hila,Yaara,Shani,Liat,Moran,Einat,Neta,Ofra,Keren,Avital,Hadar,Noa-Lee",
                "Cohen,Levi,Mizrahi,Peretz,Biton,Avraham,Katz,Shapiro,Dayan,Ben-Ami,Ashkenazi,Ben-David,Ben-Ari,Ben-Yosef,Golan,Goldstein,Katz,Klein,Barak,Shapira,Amar,Dayan,Shalev,Azoulay,Ohayon,Friedman,Maimon");
            case SLOVENIA -> common(
                "Luka,Marko,Žan,Jan,Miha,Filip,Anže,Martin,Nejc,David,Jure,Blaž,Tomaž,Rok,Boštjan,Gregor,Matej,Primož,Aleš,Dejan,Simon,Bojan,Žiga,Gašper,Klemen",
                "Nika,Eva,Lucija,Ajda,Živa,Anja, Sara,Maša,Petra,Katja,Maja,Urška,Špela,Katja,Petra,Anja,Barbara,Valentina,Monika,Renata,Alenka,Polona,Saša,Neža,Tjaša,Tina,Vesna,Simona",
                "Novak,Horvat,Krajnc,Zupan,Kovac,Potočnik,Turk,Kos,Žagar,Božič,Kovačič,Novak,Kraševec,Zupančič,Turk,Kos,Žagar,Potočnik,Oblak,Logar,Korošec,Vidmar,Mrak,Hočevar,Prešeren,Kranjc,Zupan,Knavs,Petek,Bizjak,Knez");
            case MOROCCO, TUNISIA, ALGERIA -> common(
                "Mohammed,Youssef,Ahmed,Omar,Amine,Hamza,Mehdi,Karim,Anas,Rachid,Abderrahmane,Abdelaziz,Adil,Anouar,Ayoub,Badr,Driss,Ismail,Jamal,Khalil,Marouane,Mounir,Nabil,Reda,Toufik",
                "Fatima,Amina,Salma,Meryem,Imane,Nour,Sara,Hajar,Samira,Leila,Asmae,Chaimae,Hanane,Ilham,Kaoutar,Khadija,Loubna,Maha,Mouna,Nawal,Salima,Sanae,Selma,Souad,Zineb",
                "Alaoui,Bennani,El Amrani,Idrissi,Benali,Farah,Chraibi,Tazi,Saidi,El Fassi,Berrada,El Idrissi,Ben Jelloun,Chakir,El Fassi,El Mansouri,Filali,Gharbi,Lahlou,Lamrani,Mernissi,Naciri,Ouazzani,Serghini,Tazi,Abkari,El Glaoui");
            case EGYPT -> common(
                "Ahmed,Mohamed,Omar,Mostafa,Youssef,Khaled,Amr,Tarek,Hassan,Mahmoud,Ayman,Bassem,Essam,Fouad,Hany,Hossam,Ibrahim,Islam,Kareem,Mina,Sameh,Shady,Sherif,Wael,Ziad",
                "Mariam,Nour,Salma,Farida,Habiba,Amira,Menna,Doha,Reem,Dina,Abir,Amal,Basma,Dalia,Eman,Habiba,Heba,Inas,Marwa,Nadine,Nahla,Rania,Riham,Shereen,Yasmin,Samar",
                "Ahmed,Hassan,Hussein,Mostafa,Mahmoud,Abdelrahman,Saleh,Saad,El-Sayed,Farouk,Abdelaziz,Abdel Latif,Abdel Meguid,El Behery,El Masry,El Sherif,Farag,Gad,Habib,Helmy,Kamel,Labib,Mahfouz,Naguib,Shawky");
            case JORDAN -> common(
                "Omar,Ahmad,Yazan,Laith,Abdullah,Zaid,Ali,Hamza,Yousef,Tareq,Anas,Bashar,Diya,Fadi,Faris,Hashem,Jad,Khaled,Malek,Moath,Muath,Nasser,Raed,Samer,Tamer",
                "Lina,Leen,Reem,Dana,Hala,Farah,Maya,Salma,Rana,Noor,Abeer,Alia,Bayan,Dima,Duha,Enas,Hind,Jumana,Lamis,Layan,Mays,Rawan,Ruba,Sahar,Taghreed",
                "Al-Majali,Al-Khalidi,Al-Rashdan,Al-Tal,Al-Husseini,Abu-Rumman,Al-Zoubi,Al-Omari,Al-Khatib,Al-Nsour,Al-Abadi,Al-Ajlouni,Al-Batayneh,Al-Fayez,Al-Hadidi,Al-Hourani,Al-Khasawneh,Al-Lawzi,Al-Momani,Al-Qudah,Al-Sarayrah,Al-Sharif,Al-Tarawneh,Al-Zayoud,Rawashdeh");
            case LEBANON -> common(
                "Hadi,Karim,Charbel,Elie,Rami,Joseph,Anthony,Fadi,Nadim,Marwan,Abdallah,Charbel,Elie,Fouad,Georges,Joseph,Khalil,Maroun,Naji,Paul,Ralph,Roy,Salim,Walid,Wael,Ziad,Michel,Tony",
                "Maya,Nour,Lea,Carla,Zeina,Joelle,Michelle,Farah,Rita,Mirna,Aline,Carole,Claudine,Georgette,Jessy,Joelle,Karine,Lara,Leila,May,Mireille,Nadine,Nour,Reine,Rita,Rana,Samira,Reem",
                "Khoury,Haddad,Nassar,Saliba,Saad,Farah,Gemayel,Aridi,Daou,Harb,Abi Nader,Abou Jaoude,Akiki,Azar,Bazzi,Chahine,Daou,Farah,Frem,Ghosn,Haddad,Khazen,Khoury,Matar,Saade,Chamoun,Maalouf,Maalouf-Saade,Farhat");
            case KAZAKHSTAN -> common(
                "Ayan,Alikhan,Daniyar,Arman,Timur,Nursultan,Erbol,Azamat,Adil,Miras,Aibek,Almas,Arman,Askar,Daulet,Ernar,Islam,Kanat,Maksat,Nurlan,Rustem,Sanzhar,Serik,Timur,Zhandos,Amanzhol,Marat",
                "Aigerim,Dana,Aruzhan,Aliya,Kamila,Madina,Asel,Meruert,Karina,Tomiris,Aigerim,Akbota,Aknur,Assel,Azhar,Bibigul,Indira,Kamila,Karina,Laura,Madina,Nazym,Sabina,Togzhan,Zarina,Aisulu,Sholpan,Raushan,Gulzhan",
                "Nazarbayev,Tokayev,Suleimenov,Iskakov,Abdullin,Serik,Smagulov,Yesenov,Bekov,Akhmetov,Abilov,Akhmetzhanov,Baisakov,Beketov,Dosmagambetov,Isabekov,Kairatov,Kassymov,Muratov,Nurgaliyev,Orazbayev,Sarsenov,Suleimenov,Tulegenov,Zhakupov,Kenzhebayev");
            case KYRGYZSTAN -> common(
                "Azamat,Bekzat,Erkin,Mirlan,Nursultan,Adilet,Emir,Islam,Tilek,Kanat,Adilet,Asylbek,Azamat,Bakytbek,Chyngyz,Elaman,Ermek,Kanatbek,Kubanych,Mirbek,Nurbek,Ruslan,Samat,Tilek,Ulan,Bektur,Askarbek,Medet",
                "Aizada,Meerim,Asel,Begimai,Cholpon,Eliza,Janyl,Amina,Nuriza,Sezim,Ainura,Aisuluu,Asel,Begimai,Cholpon,Damira,Gulmira,Janyl,Kanykei,Meerim,Nurgul,Sezim,Symbat,Umut,Zhyldyz,Ainagul,Gulzat,Jamila,Bermet,Aisalkyn,Nazira",
                "Sadykov,Osmonov,Isakov,Abdiev,Toktogulov,Asanov,Ergeshov,Imankulov,Jusupov,Mamytov,Abdykadyrov,Alymkulov,Asanbekov,Bakirov,Cholponbaev,Duisheev,Erkinbaev,Ismailov,Kadyrov,Kulov,Mamytov,Muratbekov,Omurbekov,Sydykov,Toktogulov,Abdyldaev,Kulubayev");
            case UZBEKISTAN -> common(
                "Aziz,Bekzod,Diyor,Jamshid,Javohir,Miraziz,Oybek,Sanjar,Sardor,Timur,Abbos,Akmal,Alisher,Anvar,Azamat,Bobur,Doston,Farhod,Jasur,Mirjalol,Oybek,Shavkat,Ulugbek,Umid,Zafar,Azizbek",
                "Madina,Malika,Nilufar,Sevara,Shahnoza,Aziza,Zarina,Farangiz,Umida,Maftuna,Adiba,Aziza,Dilnoza,Farida,Gulbahor,Gulnora,Kamola,Malohat,Munisa,Nigora,Oydin,Robiya,Shahlo,Shirin,Zilola,Shahzoda",
                "Karimov,Ismoilov,Abdullayev,Mirzaev,Yusupov,Rahimov,Toshmatov,Aliyev,Ergashev,Usmonov,Abdullayev,Boboyev,Eshonqulov,Iskandarov,Jo‘rayev,Karimov,Mirzayev,Nazarov,Norboyev,Oripov,Qodirov,Rahmatov,Soliev,Tursunov,Xolmatov,Qurbonov,Niyazov");
            case MONGOLIA -> common(
                "Bat,Temuulen,Bilguun,Enkh,Altan,Anar,Baatar,Ganbold,Khulan,Munkh,Ankhbayar,Ankhbold,Bat-Erdene,Bilguun,Chingun,Davaajav,Enkhbat,Enkhbold,Ganbaatar,Ganbold,Gantulga,Khishigbayar,Munkh-Erdene,Temuujin,Tuvshin,Munkhbayar,Altanbold",
                "Nomin,Anu,Solongo,Enkhjin,Maral,Khulan,Oyuna,Sarantuya,Tsetseg,Enkhtuya,Altantsetseg,Anudari,Bolor,Enkhmaa,Erdenechimeg,Gantuya,Khongorzul,Munkhzaya,Narantsetseg,Odonchimeg,Oyungerel,Sarangerel,Tsetsegmaa,Uyanga,Zolzaya",
                "Batbayar,Erdene,Enkhbayar,Bold,Altangerel,Ganbold,Otgonbayar,Munkhbat,Batsaikhan,Nyam,Altangerel,Baatar,Batjargal,Boldbaatar,Chuluun,Dashdorj,Erdenebat,Ganbold,Khurelbaatar,Lkhagvasuren,Munkhbat,Nyamjav,Otgonbayar,Tsogtbaatar,Ulziibayar,Batsukh,Enkh-Amgalan,Jigjidsuren,Tsendsuren");
            case PORTUGAL -> common(
                "João,José,António,Francisco,Manuel,Pedro,Tiago,Diogo,Miguel,André,Bruno,Caio,Diogo,Francisco,Gonçalo,Henrique,João,Luís,Martim,Pedro,Rodrigo,Rui,Salvador,Tomás,Vasco,Afonso,David,Diogo-Filipe,Francisco-Miguel",
                "Maria,Ana,Inês,Beatriz,Leonor,Mariana,Matilde,Carolina,Sofia,Joana,Beatriz,Carolina,Constança,Francisca,Inês,Leonor,Mafalda,Matilde,Raquel,Sara,Teresa,Vitória,Íris,Mariana,Cláudia,Catarina,Filipa,Inês-Maria,Leonor-Maria,Madalena,Teresa,Marta",
                "Silva,Santos,Ferreira,Pereira,Oliveira,Costa,Rodrigues,Martins,Sousa,Fernandes,Abreu,Almeida,Barbosa,Cardoso,Carvalho,Correia,Esteves,Moreira,Nunes,Pinheiro,Reis,Ribeiro,Rocha,Teixeira,Vieira");
            case MACEDONIA -> common(
                "Aleksandar,Stefan,Marko,Filip,David,Nikola,Dimitar,Petar,Bojan,Goran,Bojan,Boris,Darko,Dejan,Filip,Gjorgji,Igor,Ilija,Jovan,Kiril,Martin,Stefan,Vladimir,Vlado,Zoran,Dragan,Blagoj,Goce",
                "Marija,Elena,Simona,Teodora,Kristina,Milena,Anastasija,Ivana,Jana,Biljana,Biljana,Danijela,Elena,Emilija,Gordana,Kristina,Lidija,Marija,Monika,Olivera,Renata,Slavica,Valentina,Vesna,Zorica,Marija-Kristina,Elena-Maria,Marina,Valerija",
                "Stojanovski,Trajkovski,Petrovski,Popov,Ilievski,Georgievski,Nikolovski,Mitrevski,Angelov,Naumov,Andov,Angelov,Bozinov,Georgiev,Iliev,Janevski,Kostov,Manov,Mitrevski,Nikolov,Petkov,Popovski,Ristovski,Stojanov,Trajanovski,Tasev,Velkov");
            case MONTENEGRO -> common(
                "Luka,Marko,Nikola,Petar,Stefan,Vuk,Andrija,Filip,Danilo,Miloš,Andrija,Balša,Blažo,Boris,Boško,Danilo,Ilija,Janko,Lazar,Matija,Mihailo,Novak,Petar,Ratko,Vasilije,Vojin,Radovan,Predrag",
                "Milica,Jelena,Marija,Anđela,Teodora,Anastasija,Sara,Petra,Isidora,Kristina,Anđelija,Božana,Danica,Dragana,Jovana,Ksenija,Lidija,Marina,Milica,Nataša,Olivera,Slavica,Teodora,Una,Vanja,Sanja,Milena",
                "Popović,Jovanović,Petrović,Vuković,Radović,Kovačević,Đukanović,Bošković,Marković,Martinović,Bošković,Drašković,Đurišić,Janković,Knežević,Lakić,Lalatović,Martinović,Medojević,Pejović,Radulović,Stanišić,Vujović,Vukčević,Živković,Radonjić,Vlahović");
            case DENMARK -> common(
                "William,Noah,Oscar,Carl,Lucas,Victor,Malthe,Oliver,Emil,Frederik,Andreas,Anton,Asger,Christian,Daniel,Frederik,Gustav,Jakob,Jonas,Kristian,Mads,Mikkel,Rasmus,Simon,Theodor,Søren",
                "Clara,Freja,Emma,Ida,Alma,Anna,Sofie,Laura,Agnes,Josefine,Amalie,Astrid,Caroline,Cecilie,Emilie,Frederikke,Ida,Julie,Katrine,Line,Mathilde,Michelle,Nanna,Signe,Trine,Liv",
                "Nielsen,Jensen,Hansen,Pedersen,Andersen,Christensen,Larsen,Sørensen,Rasmussen,Jørgensen,Christiansen,Frederiksen,Knudsen,Madsen,Mathiasen,Mortensen,Østergaard,Paulsen,Schmidt,Thomsen,Thygesen,Andersen,Christensen,Hjorth,Jeppesen,Bertelsen,Frandsen");
            case FINLAND -> common(
                "Mikko,Juha,Matias,Elias,Onni,Eero,Antti,Tapio,Tuomas,Ilmari,Antti,Arto,Eemil,Eetu,Heikki,Jari,Joona,Jukka,Markus,Matti,Mikael,Niko,Oskari,Petri,Sami,Ville",
                "Aino,Helmi,Aurora,Venla,Emma,Sofia,Anni,Ella,Emilia,Siiri,Annika,Elina,Emmi,Johanna,Katariina,Laura,Leena,Maija,Noora,Paula,Saara,Salla,Suvi,Tuuli,Veera",
                "Korhonen,Virtanen,Mäkinen,Nieminen,Mäkelä,Hämäläinen,Laine,Heikkinen,Koskinen,Järvinen,Aalto,Ahonen,Heinonen,Heikkilä,Huotari,Lehtinen,Lehtonen,Mattila,Mustonen,Salonen,Seppälä,Toivonen,Virtanen,Kinnunen,Rantanen,Rautiainen");
            case SWEDEN -> common(
                "Erik,Lars,Anders,Per,Johan,Karl,Oscar,William,Emil,Axel,Albin,Arvid,Axel,Bo,Daniel,Filip,Isak,Jens,Joakim,Ludvig,Mattias,Nils,Olof,Simon,Viktor,Fredrik",
                "Astrid,Elsa,Olivia,Alice,Maja,Linnea,Freja,Agnes,Ebba,Elin,Annika,Elin,Frida,Ida,Johanna,Josefin,Linnea,Linnéa,Malin,Matilda,Moa,Rebecka,Sara,Stina,Wilma,Karin,Lovisa",
                "Andersson,Johansson,Karlsson,Nilsson,Eriksson,Larsson,Olsson,Persson,Svensson,Gustafsson,Berg,Bergström,Engström,Fransson,Holm,Lind,Lindberg,Lund,Lundberg,Nyberg,Sandberg,Sjöberg,Ström,Wallin,Åberg");
            case NORWAY -> common(
                "Lars,Anders,Ole,Jonas,Erik,Magnus,Olav,Henrik,Emil,Sverre,Andreas,Bjørn,Eirik,Even,Geir,Henrik,Kristian,Martin,Morten,Odd,Rune,Sigurd,Stian,Tor,Trygve,Håkon",
                "Nora,Ingrid,Emma,Thea,Anna,Ida,Linnea,Frida,Marte,Sigrid,Anette,Inger,Karoline,Kari,Kristin,Marit,Silje,Siri,Solveig,Tone,Åse,Elisabeth,Hege,Monica,Turid",
                "Hansen,Johansen,Olsen,Larsen,Andersen,Nilsen,Pedersen,Kristiansen,Karlsen,Johnsen,Bakke,Berg,Brekke,Dahl,Ellingsen,Evjen,Halvorsen,Haugen,Iversen,Jakobsen,Lunde,Moen,Nilsen,Solberg,Strand,Bjerke");
            case IRELAND -> common(
                "Seán,Patrick,Conor,Cian,James,Daniel,Michael,Declan,Liam,Eoin,Aidan,Brendan,Colm,Dara,Fergal,Finbarr,Garrett,Killian,Malachy,Oisín,Padraig,Ronan,Shane,Tadhg,Ultan",
                "Aoife,Saoirse,Niamh,Siobhán,Caoimhe,Maeve,Orla,Clodagh,Grace,Emily,Aisling,Bríd,Deirdre,Eimear,Éabha,Fiona,Gráinne,Imogen,Keira,Maeve,Orlaith,Róisín,Ruth,Sinéad,Úna,Caitríona",
                "Murphy,Kelly,Byrne,Ryan,O’Brien,Walsh,O’Sullivan,Doyle,McCarthy,Gallagher,Brennan,Burke,Carroll,Clancy,Connolly,Donovan,Dunne,Farrell,Flanagan,Flynn,Hayes,Kavanagh,Lynch,McGrath,Power");
            case BRAZIL -> common(
                "João,Pedro,Lucas,Gabriel,Matheus,Rafael,Gustavo,Felipe,Bruno,Thiago,André,Caio,Danilo,Enzo,Henrique,Leonardo,Leandro,Marcelo,Murilo,Renato,Ricardo,Vinícius,Vitor,Wesley,Yuri",
                "Maria,Ana,Julia,Beatriz,Mariana,Isabela,Laura,Luiza,Camila,Manuela,Bruna,Débora,Eduarda,Flávia,Isadora,Jéssica,Larissa,Letícia,Lívia,Marcela,Patrícia,Priscila,Raquel,Thaís,Vanessa",
                "Silva,Santos,Oliveira,Souza,Rodrigues,Ferreira,Alves,Pereira,Lima,Gomes,Barbosa,Cardoso,Carvalho,Costa,Dias,Freitas,Martins,Mendes,Monteiro,Moreira,Nascimento,Nunes,Ribeiro,Rocha,Teixeira");
            case COLOMBIA -> common(
                "Santiago,Sebastián,Andrés,Juan,Carlos,David,Daniel,Nicolás,Samuel,Mateo,Camilo,Esteban,Felipe,Francisco,Gabriel,Juan Pablo,Leonardo,Manuel,Martín,Óscar,Simón,Tomás,Valentín,Vicente,Sebastián,Jorge Andrés",
                "Valentina,Isabella,Mariana,Sofía,Lucía,Camila,Daniela,Manuela,María,Paula,Adriana,Ángela,Carolina,Claudia,Isabel,Juliana,Laura,Luisa,Marcela,Paola,Silvia,Tatiana,Valeria,Verónica,Viviana",
                "Rodríguez,Gómez,García,López,Martínez,Hernández,González,Pérez,Sánchez,Ramírez,Castro,Cortés,Duque,Escobar,Marín,Mejía,Morales,Ortega,Osorio,Parra,Quintero,Restrepo,Rojas,Suárez,Valencia");
            case VENEZUELA -> common(
                "José,Luis,Carlos,Andrés,Miguel,Alejandro,Daniel,Diego,Samuel,Jesús,Andrés,Armando,César,Cristóbal,Edgar,Enrique,Francisco,Guillermo,Héctor,Jesús,José Miguel,Manuel,Marcos,Rafael,Tomás,José Antonio,Manuel Alejandro",
                "María,Valentina,Camila,Daniela,Andrea,Isabella,Sofía, Gabriela,Paola,Victoria,Andrea,Antonella,Daniela,Elisa,Estefanía,Fabiola,Gabriela,Isabel,Jimena,Luciana,María José,Patricia,Rebeca,Valeria,Yuliana,María Fernanda,María Gabriela,Carolina María",
                "González,Rodríguez,Pérez,García,Sánchez,Ramírez,Díaz,Álvarez,Castillo,Fernández,Acosta,Aguilar,Alvarado,Arismendi,Blanco,Castillo,Delgado,Escalona,Fernández,Guerrero,León,Mendoza,Navarro,Rodríguez,Vargas,Márquez,Sucre,Briceño");
            case ARGENTINA -> common(
                "Santiago,Tomás,Juan,Thiago,Benjamín,Matías,Nicolás,Facundo,Franco,Lucas,Agustín,Ángel,Bruno,Facundo,Federico,Gonzalo,Ignacio,Joaquín,Leandro,Lucas,Matías,Nicolás,Ramiro,Santino,Franco,Esteban,Francisco,Juan Cruz,Juan Martín,Mariano",
                "Martina,Valentina,Camila,Lucía,Sofía,Julieta,Emma,Pilar,Agustina,Milagros,Agustina,Alma,Antonella,Florencia,Josefina,Julieta,Malena,Milagros,Paula,Renata,Romina,Sol,Valentina,Violeta,Victoria,Bárbara,Camila,Clara,Luciana,Micaela",
                "González,Rodríguez,Gómez,Fernández,López,Díaz,Martínez,Pérez,Sánchez,Romero,Aguirre,Alonso,Benítez,Bravo,Cabrera,Domínguez,Ferreyra,Godoy,Herrera,Luna,Medina,Peralta,Quiroga,Suárez,Sosa");
            case MEXICO -> common(
                "José,Juan,Luis,Carlos,Miguel,Francisco,Antonio,Jorge,Pedro,Rafael,Diego,Alejandro,Andrés,Fernando,Roberto,Manuel,Raúl,Arturo,Enrique,Emiliano,Santiago,Daniel,Marco,Ignacio,Salvador",
                "María,Guadalupe,Juana,Ana,Carmen,Verónica,Patricia,Leticia,Claudia,Adriana,Daniela,Valeria,Regina,Ximena,Andrea,Lucía,Mariana,Renata, Fernanda,Paola,Teresa,Beatriz,Esmeralda,Jimena,Montserrat",
                "Hernández,García,Martínez,López,González,Pérez,Rodríguez,Sánchez,Ramírez,Cruz,Flores,Gómez,Morales,Vázquez,Reyes,Díaz,Torres,Gutiérrez,Chávez,Ruiz,Mendoza,Ortiz,Jiménez,Castillo,Álvarez");
            case CHILE -> common(
                "José,Juan,Luis,Carlos,Pedro,Manuel,Miguel,Francisco,Andrés,Diego,Matías,Tomás,Benjamín,Agustín,Ignacio,Alberto,Felipe,Claudio,Rodrigo,Patricio,Esteban,Nicolás,Jaime,René,Marcelo",
                "María,Carmen,Patricia,Claudia,Marcela,Carolina,Francisca,Daniela,Valentina,Camila,Josefa,Antonia,Isidora,Constanza,Paula,Andrea,Beatriz,Verónica,Teresa,Macarena,Soledad,Romina,Paz,Javiera,Fernanda",
                "González,Muñoz,Rojas,Díaz,Pérez,Soto,Contreras,Silva,Martínez,Sepúlveda,Morales,Rodríguez,López,Fuentes,Hernández,Torres,Araya,Espinoza,Valenzuela,Castillo,Tapia,Reyes,Gutiérrez,Castro,Álvarez");
            case PERU -> common(
                "José,Luis,Carlos,Juan,Miguel,Jesús,Pedro,Manuel,Julio,Alberto,Marco,Andrés,Diego,Daniel,Alejandro,Renato,Álvaro,Enrique,Francisco,Arturo,Raúl,César,Óscar,Roberto,Santiago",
                "María,Rosa,Carmen,Ana,Juana,Elizabeth,Patricia,Lucía,Andrea,Claudia,Fiorella,Daniela,Valeria,Milagros,Mariana,Carolina,Verónica,Isabel,Teresa,Silvia,Elena,Adriana,Jimena,Paola,Kiara",
                "Quispe,Flores,Sánchez,García,Rodríguez,Rojas,Huamán,López,Mamani,Vásquez,Chávez,Ramos,Díaz,Espinoza,Castillo,Torres,Arce,Aguilar,Medina,Valdez,Salazar,Reyes,Condori,Palomino,Ortiz");
            case BOLIVIA -> common(
                "Juan,José,Luis,Carlos,Mario,Pedro,Miguel,Andrés,Diego,Álvaro,Daniel,Marco,Rodrigo,Fernando,Óscar,René,Evo,Jaime,Roberto,Raúl,Alberto,Marcelo,Edgar,Victor,Esteban",
                "María,Ana,Juana,Rosa,Carmen,Elizabeth,Verónica,Patricia,Claudia,Daniela,Valeria,Lucía,Andrea,Carla,Paola,Teresa,Silvia,Adriana,Noemí,Jimena,Marisol,Soledad,Gabriela,Beatriz,Mariana",
                "Mamani,Quispe,Flores,Rojas,Choque,Vargas,Condori,Medina, Fernández, Gutiérrez,Castro,Rivera,Arce,Suárez,Rodríguez,Aguilar,Salazar,Ortiz,Tapia,Cornejo,Alarcón,Montes, Paredes,Calderón, Álvarez");
            case URUGUAY -> common(
                "Juan,José,Luis,Carlos,Diego,Martín,Santiago,Andrés,Pablo,Facundo,Agustín,Nicolás,Matías,Ignacio,Bruno,Marcelo,Daniel,Fernando,Roberto,Álvaro,Esteban,Gonzalo,Raúl,Pedro,Emiliano",
                "María,Ana,Valentina,Florencia,Lucía,Camila,Martina,Carolina,Victoria,Agustina,Sofía,Clara,Julieta,Paula,Luciana,Verónica,Andrea,Isabel,Daniela,Mariana,Silvia,Noelia,Romina,Mercedes,Inés",
                "Rodríguez,Martínez,García,Fernández,López,Pérez,Silva,Sosa,Olivera,Suárez,Romero,Alonso, Pereira,Acosta,Techera,Cabrera,Castro,Moreira,Correa,De León, Bentancur, Méndez, Núñez,Cardozo,Barrios");
            case PANAMA -> common(
                "José,Carlos,Luis,Juan,Manuel,Roberto,Miguel,Andrés,Daniel,David,Raúl,Alberto,Pedro,Francisco,Ángel,Tomás,Marcos,Julio,Enrique,Óscar,Ernesto,Jaime,Fernando,Arturo,Samuel",
                "María,Ana,Carmen,Juana,Rosa,Isabel,Daniela,Valeria,Andrea,Paola,Carolina,Lucía,Mariana,Claudia,Patricia,Teresa,Adriana,Beatriz,Noemí,Dayana,Mirna,Lorena,Esther,Sofía,Elena",
                "González,Rodríguez,Pérez,García,Martínez,López,Hernández,Sánchez,Castillo,De León,Quintero,Correa,Córdoba,Jiménez,Young,Smith,Brown,Ábrego,Tejada,Franco,De Gracia,Arrocha,Pinzón,Moreno,Villarreal");
            case GUATEMALA -> common(
                "José,Juan,Carlos,Luis,Mario,Pedro,Francisco,Manuel,Antonio,Miguel,Daniel,David,Roberto,Ángel,Óscar,Julio,Andrés,Diego,Esteban,Marco,Raúl,Edgar,René,Santiago,Adrián",
                "María,Ana,Carmen,Juana,Rosa,Claudia,Patricia,Luisa,Daniela,Andrea,Lucía,Valeria,Carolina,Teresa,Beatriz,Verónica,Silvia,Paola,Mariana,Gloria,Mirna,Elena,Isabel,Noemí,Esmeralda",
                "López,García,Morales,Ramírez,Ajanel,Choc,Caal,Pop,Tax,Quiej,Camey,Chávez,Castillo,Reyes,Méndez,Ortiz,Gramajo,Alvarado,Pérez,Martínez,Juárez,Salazar,Velásquez,Escobar,De León");
            case DOMINICAN_REPUBLIC -> common(
                "Juan,José,Luis,Carlos,Miguel,Pedro,Manuel,Francisco,Ángel, Rafael,Roberto,Andrés,David,Julio,Antonio,Daniel,Samuel,Enrique,Ernesto,Alberto,Marcos,Diego,Raúl,Tomás,Adrián",
                "María,Ana,Carmen,Juana,Rosa,Patricia,Elizabeth,Claudia,Daniela,Carolina,Valentina,Andrea,Lucía,Mariana,Paola,Josefina,Teresa,Isabel,Verónica,Laura,Milagros,Altagracia,Noemí,Adriana,Sofía",
                "Rodríguez,Pérez,García,Martínez,Hernández,Sánchez,Ramírez,Díaz,Reyes,Jiménez,Castillo,De la Cruz,Abreu,Almonte,Báez,Contreras,Espinal,Fernández,Guzmán,Medina,Mercedes,Morel,Paulino,Peña,Valdez");
            case HAITI -> common(
                "Jean,Joseph,Michel,Jacques,François,Patrick,Paul,André,Robert,Daniel,René,Jean-Baptiste,Emmanuel,Samuel,Marc,David,Frantz,Jean-Claude,Jean-Marc,Wilson,Maxime,Julien,Philippe,Luc,Antoine",
                "Marie,Marie-Claire,Anne,Josette,Jacqueline,Monique,Émilie,Carole,Patricia,Stephanie,Lucie,Geraldine,Magalie,Nadine,Sophie,Martine,Chantal,Claudette,Annie,Isabelle,Michelle,Carline,Judith,Manoucheka,Esther",
                "Jean,Joseph,Pierre,Charles,Michel,Paul,François,Jacques,Etienne,Alexandre,Auguste,Beauvoir,Baptiste,Cadet,Célestin,Dorsinville,Duval,Fortune,Jean-Louis,Lafleur,Mathieu,Noël,Petit-Frère,St-Fleur,Toussaint");
            case JAMAICA -> common(
                "Andre,Andrew,Anthony,Christopher,Dwayne,George,Howard,James,Jason,Jermaine,John,Kevin,Michael,Patrick,Peter,Ricardo,Robert,Stephen,Wayne,Desmond,Leon,Marcus,Orville,Shawn,Tyrone",
                "Althea,Andrea,Angela,Audrey,Carol,Cheryl,Deborah,Diana,Donna,Grace,Janet,Jennifer,Joyce,Karen,Marcia,Michelle,Monique,Patricia,Sharon,Sheila,Tanya,Veronica,Yvonne,Simone,Kerry-Ann",
                "Brown,Williams,Smith,Campbell,Johnson,Thompson,Clarke,Thomas,Robinson,Henry,Reid,Edwards,Walker,Francis,Hall,James,Grant,Allen,Young,Scott,Stewart,McKenzie,Gordon,Green,Whyte");
            case SURINAME -> common(
                "Ramesh,Harish,Armand,Desi,Bruce,Michael,Robert,John,Harold,Soerinder,Aniel,Chan,Marcel,Jeremy,Ruben,Raymond,Franklin,Radjkoemar,Patrick,Ashwin,André,Sharma,Maikel,Virendra,Devran",
                "Asha,Shalini,Preeta,Anita,Indira,Sita,Mariska,Patricia,Jennifer,Monique,Claudia,Rachel,Sharmila,Roshni,Melissa,Maureen,Cheryl,Chanella,Sandra,Malti,Reshma,Nadia,Suzanne,Leandra,Angelique",
                "Chandrikapersad,Somohardjo,Seenacherry,Brunswijk,Abrahams,Lim,Ameerali,Hoost,Adhin,Becker,Blokland,Deekman,Dewnarain,Findlay,Gonesh,Jhauw,Kanhai,Karto,Mungra,Noersalim,Pick,Samson,Soekhoe,Toelsie,Veldwijk");
            case PARAGUAY -> common(
                "Juan,José,Luis,Carlos,Andrés,Pedro,Miguel,Diego,Francisco,Manuel,Ángel,Antonio,Daniel,Alberto,Raúl,Óscar,Enrique,Marcelo,Santiago,Julio,Fernando,Roberto,Esteban,Ignacio,Bruno",
                "María,Ana,Carmen,Juana,Rosa,Patricia,Claudia,Daniela,Andrea,Lucía,Valeria,Carolina,Teresa,Beatriz,Verónica,Silvia,Paola,Mariana,Adriana,Noemí,Elena,Isabel,Milagros,Laura,Marisol",
                "González,Benitez,Martínez,López,García,Franco,Rojas,Acosta,Ortiz,Romero,Espínola,Valdez,Fernández,Cardozo,Medina,Almada,Barrios,Cáceres,Cabrera,Duarte,Florentín,Giménez,Lezcano,Morel,Ayala");
            case GUYANA -> common(
                "Aubrey,David,Donald,Frank,George,Joseph,Mark,Michael,Patrick,Peter,Robert,Shawn,Steven,Anthony,Andrew,Clive,Desmond,Errol,Guy,Harold,Leon,Marcus,Neil,Richard,Wayne",
                "Asha,Carol,Cheryl,Diane,Donna,Grace,Janet,Jennifer,Joan,Joyce,Karen,Marcia,Michelle,Monica,Patricia,Ramona,Sandra,Sharon,Sheila,Shirley,Simone,Stephanie,Tammy,Yvonne,Althea",
                "Persaud,Singh,Ali,Wilson,Williams,John,Edwards,Thomas,Grant,Charles,Daniels,James,Andrews,Frank,Henry,Jordan,Joseph,Khan,McKenzie,Mohamed,Roberts,Smith,Thompson,Watson,Deonarine");
            case CYPRUS -> common(
                "Andreas,Christos,George,Michael,Nikos,Kyriakos,Petros,Stavros,Costas,Panayiotis,Antonis,Demetris,Ioannis,Charalambos,Evangelos,Haralambos,Leonidas,Marinos,Marios,Neofytos,Spyros,Sotiris,Theodoros,Vasilis,Yiannis",
                "Maria,Anna,Eleni,Androulla,Christina,Georgia,Ioanna,Katerina,Kyriaki,Marina,Natalia,Panayiota,Stella,Theodora,Vasiliki,Alexandra,Anastasia,Chryso,Dimitra,Evangelia,Fotini,Konstantina,Louiza,Niki,Sophia",
                "Georgiou,Christodoulou,Ioannou,Constantinou,Michael,Demetriou,Andreou,Panayiotou,Petrou,Charalambous,Stylianou,Nicolaou,Kyriakou,Christou,Savva,Antoniou,Economou,Loizou,Mavrou,Neophytou,Onoufriou,Papadopoulos,Sotiriou,Theodorou,Vassiliou");
            case JAPAN -> common(
                "Akira,Daichi,Daisuke,Eiji,Haruki,Haruto,Hayato,Hiroshi,Isamu,Itsuki,Kaito,Kazuki,Kenji,Ken, Makoto,Masahiro,Naoki,Ren,Riku,Shin,Sho,Sota,Takashi,Taro,Yuki",
                "Aiko,Akari,Asuka,Ayaka,Chihiro,Emi,Haruka,Hina,Honoka,Kaori,Keiko,Koharu,Mai,Mei,Misaki, Nanami,Reina,Sakura,Shiori,Yui,Yuka,Yukiko,Yuna,Aya,Hitomi",
                "Sato,Suzuki,Takahashi,Tanaka,Watanabe,Ito,Yamamoto,Nakamura,Kobayashi,Kato,Yoshida,Yamada,Sasaki,Yamaguchi,Matsumoto,Inoue,Kimura,Hayashi,Shimizu,山田,斎藤,山崎,森,池田,橋本");
            case LATVIA -> common(
                "Jānis,Artūrs,Mārtiņš,Edgars,Roberts,Andris,Rihards,Kristaps,Kaspars,Emīls,Agris,Armands,Artūrs,Edvīns,Ģirts,Gatis,Intars,Kaspars,Kristaps,Mārtiņš,Normunds,Renārs,Rihards,Uģis,Valdis,Dainis,Emīls,Juris,Roberts,Toms,Rūdolfs,Edgars,Viesturs",
                "Anna,Laura,Anastasija,Kristīne,Elīna,Inese,Ilze,Lauma,Alise,Maija,Anita,Ance,Baiba,Dace,Elīna,Ilze,Inga,Liene,Madara,Maija,Sanita,Sarmīte,Sintija,Una,Zane,Agita,Antra,Ilona",
                "Bērziņš,Kalniņš,Ozoliņš,Liepiņš,Krūmiņš,Vanags,Jansons,Ozols,Galviņš,Ābols,Āboliņš,Auziņš,Balodis,Bērziņš,Celmiņš,Daugulis,Eglītis,Grīnbergs,Kalniņš,Kļaviņš,Krūmiņš,Ozoliņš,Priedītis,Vanags,Zariņš,Ziediņš,Mežs,Liepa,Kalējs,Stalšāns");
            case LITHUANIA -> common(
                "Matas,Jonas,Lukas,Nojus,Domas,Dominykas,Emilis,Augustas,Tomas,Arnas,Algirdas,Andrius,Arūnas,Artūras,Darius,Donatas,Eimantas,Gediminas,Gintaras,Justas,Karolis,Linas,Mindaugas,Paulius,Šarūnas",
                "Emilija,Austėja,Liepa,Amelija,Gabija,Patricija,Greta,Paulina,Monika,Karolina,Aistė,Agnė,Aušra,Daiva,Eglė,Greta,Ieva,Jolanta,Jurgita,Kristina,Lina,Monika,Rasa,Vaida,Živilė,Giedrė,Justina",
                "Kazlauskas,Jankauskas,Petrauskas,Stankevičius,Žukauskas,Butkus,Paulauskas,Urbonas,Navickas,Sakalauskas,Brazaitis,Butkus,Grigas,Jankauskas,Jonaitis,Juška,Kazlauskas,Kubilius,Mockus,Petrauskas,Stankevičius,Urbonas,Vaitkus,Valaitis,Žukauskas,Balčiūnas,Dapkus,Grinius,Jakštas,Mažeika,Šimkus,Vasiliauskas");
            case ESTONIA -> common(
                "Markus,Martin,Andreas,Kristjan,Rasmus,Robin,Oliver,Henrik,Erik,Siim,Aivar,Andrus,Argo,Erki,Indrek,Jaak,Jaan,Kaarel,Kristjan,Margus,Meelis,Peeter,Priit,Rainer,Taavi,Sander",
                "Laura,Liis,Anna,Maarja,Grete,Katrin,Kadri,Kristiina,Elisabeth,Johanna,Anneli,Anu,Ene,Grete,Heli,Kadri,Kairi,Külli,Liis,Maarja,Merle,Piret,Reet,Tiina,Ülle,Eliise,Kristi,Maris,Triin",
                "Tamm,Saar,Sepp,Mägi,Kask,Kukk,Rein,Lepik,Ilves,Kuusk,Allik,Ilves,Johanson,Järv,Kukk,Kärner,Kõiv,Laas,Lepp,Luik,Mägi,Oja,Pärn,Raud,Toom,Kask,Kuusk,Rebane,Saar,Leppik,Kübar");
            case ECUADOR, HONDURAS, NICARAGUA, COSTA_RICA, EL_SALVADOR, BELIZE -> common(
                "José,Juan,Carlos,Luis,Andrés,Pedro,Miguel,Diego,Francisco,Manuel,Antonio,Daniel,David,Roberto,Ángel,Óscar,Julio,Esteban,Marco,Raúl,Santiago,Adrián,Fernando,Emilio,Tomás,Arturo,Enrique,Samuel,Matías,Bruno",
                "María,Ana,Carmen,Juana,Rosa,Patricia,Claudia,Daniela,Andrea,Lucía,Valeria,Carolina,Teresa,Beatriz,Verónica,Silvia,Paola,Mariana,Adriana,Noemí,Elena,Isabel,Milagros,Laura,Marisol,Esmeralda,Jimena,Valentina,Camila,Sofía",
                "García,Rodríguez,López,Martínez,Hernández,González,Pérez,Sánchez,Ramírez,Cruz,Flores,Gómez,Morales,Vásquez,Reyes,Díaz,Torres,Gutiérrez,Chávez,Ruiz,Mendoza,Ortiz,Jiménez,Castillo,Álvarez,Romero,Navarro,Castro,Aguilar,Medina");
            case SOUTH_KOREA -> common(
                "Min-jun,Seo-jun,Do-yun,Ye-jun,Si-woo,Ha-jun,Ji-ho,Ju-won,Jun-seo,Hyun-woo,Min-ho,Ji-hoon,Seung-min,Ji-min,Tae-hyun,Dong-hyun,Sung-min,Joon-ho,Young-ho,Seung-hyun,Hyun-jun,Jun-ho,Seong-ho,Min-seok,Won-bin,Ji-won,Kyung-soo,Chan-woo,Seung-woo,Jae-hyun",
                "Seo-yeon,Ha-eun,Ji-woo,Min-seo,Seo-hyun,Ha-yoon,Ji-yoo,Yoon-seo,Chae-won,Ji-min,Su-bin,Ye-eun,Hye-jin,Seo-young,Min-ji,Da-eun,Eun-ji,So-yeon,Yeon-woo,Na-eun,Bo-ram,Ji-eun,Ga-eun,Ye-rin,Soo-ah,Hye-won,Mi-yeon,Sun-hee,Da-yeon,Seul-gi",
                "Kim,Lee,Park,Choi,Jung,Kang,Cho,Yoon,Jang,Lim,Han,Shin,Seo,Kwon,Hwang,Ahn,Song,Ryu,Hong,Jeon,Ko,Moon,Yang,Son,Bae,Paik,Heo,Oh,Min,Nam");
            case PHILIPPINES -> common(
                "Jose,Juan,Miguel,Angelo,Andres,Antonio,Francisco,Carlos,Manuel,Emmanuel,Joseph,Daniel,Mark,John,Christian,Noel,Rafael,Paolo,Lorenzo,Enrique,Gabriel,Marco,Adrian,Diego,Ernesto,Roberto,Renato,Arturo,Alberto,Isagani",
                "Maria,Angelica,Andrea,Christine,Patricia,Michelle,Anne,Grace,Maureen,Joy,Leah,Carla,Isabel,Danica,Trisha,Nicole,Shaina,Beatriz,Rowena,Gloria,Maricel,Teresa,Luisa,Janine,Clarissa,Elena,May,Corazon,Angela,Melanie",
                "Santos,Reyes,Cruz,Bautista,Garcia,Mendoza,Ramos,Flores,Gonzales,Castillo,Lopez,Perez,Aquino,Navarro,Delos Santos,Domingo,Aguilar,Manalo,Francisco,Diaz,Valdez,Salazar,Villanueva,Marquez,Romero,De Guzman,Macapagal,David,Lim,Chua");
            case PAPUA_NEW_GUINEA -> common(
                "Michael,Peter,John,David,Daniel,Joseph,Paul,James,Simon,Thomas,Andrew,Mark,Philip,Samuel,Patrick,Martin,Francis,Isaac,Robert,Steven,William,Henry,Jack,Matthew,Timothy,Jacob,Emmanuel,Solomon,Christopher,Noah",
                "Mary,Grace,Ruth,Anna,Elizabeth,Jane,Lucy,Joy,Patricia,Margaret,Linda,Janet,Florence,Rebecca,Christine,Agnes,Edna,Esther,Deborah,Emily,Susan,Carol,Angela,Pauline,Josephine,Ellen,Priscilla,Melanie,Veronica,Leah",
                "Kila,Namali,Maip,Marape,Somare,Temu,Polye,O'Neill,Dion,Abel,Agiru,Ambane,Aopi,Baing,Boas,Chan,Count,Dom,Duma,Gelu,Gore,Haiveta,Kaumi,Kila,Lagis,Laveau,Mataio,Nisira,Pato,Skate");
            case BARBADOS, DOMINICA, TRINIDAD_AND_TOBAGO -> common(
                "Aaron,Adrian,Andre,Anthony,Bradley,Brent,Carl,Christopher,David,Dwayne,Emmanuel,Eric,Gregory,James,Jason,Jerome,John,Joseph,Kevin,Marcus,Michael,Nathan,Patrick,Peter,Richard,Robert,Samuel,Sean,Stephen,Wayne",
                "Alicia,Althea,Andrea,Angela,Anika,Annette,Carla,Carol,Cheryl,Claudette,Dawn,Denise,Diana,Donna,Erica,Faith,Janet,Jennifer,Joyce,Karen,Keisha,Marcia,Michelle,Monique,Natasha,Patricia,Renee,Sandra,Sharon,Simone",
                "Williams,Joseph,Charles,Clarke,Thomas,Francis,King,Edwards,Thompson,Roberts,James,Campbell,Smith,Johnson,Holder,Griffith,Best,Browne,Marshall,Payne,Prescod,Sealy,Jordan,Gittens,Belgrave,Brathwaite,Deane,Haynes,McCarthy,Yearwood");
            case CRIMEA -> common(
                "Aqmescit,Ali,Asan,Aziz,Bekir,Devlet,Emir,Ismail,Mehmet,Refat,Seit,Selim,Server,Timur,Ümer,Volodymyr,Oleksandr,Andriy,Mykola,Serhiy",
                "Aishe,Alime,Asiye,Elmira,Emine,Esma,Jamile,Leyla,Medine,Nazife,Sevilya,Shukriye,Zarema,Anastasiia,Kateryna,Olena,Iryna,Lesia,Solomiia,Tetiana",
                "Ametov,Arifov,Bekirov,Chelebiyev,Emirov,Islyamov,Kazakov,Memetov,Muslimov,Seitveliyev,Temirov,Useinov,Ablyazov,Aliyev,Kadyrov,Khan,Shevchenko,Kovalenko,Melnyk,Petrenko");
            case GAGAUZIA -> common(
                "Anatol,Andrei,Artiom,Boris,Corneliu,Dumitru,Evgheni,Grigore,Ilia,Ivan,Maxim,Mihail,Nicolae,Petru,Victor",
                "Aliona,Anastasia,Elena,Galina,Irina,Lidia,Mariana,Maria,Natalia,Nina,Olga,Oxana,Rodica,Svetlana,Tatiana",
                "Topal,Marin,Dimoglo,Cara,Chiosa,Çebotar,Arnaut,Dermentli,Georgioglo,Ianioglo,Manol,Marcov,Petoglo,Russu,Taban");
            case VOJVODINA -> common(
                "Aleksandar,Andrej,Branislav,Danilo,Dejan,Djordje,Dušan,Filip,Goran,Ivan,Luka,Marko,Mihajlo,Nikola,Petar",
                "Aleksandra,Anđela,Dragana,Isidora,Jelena,Jovana,Katarina,Milica,Nataša,Nevena,Petra,Sanja,Teodora,Una,Vesna",
                "Jovanović,Petrović,Nikolić,Marković,Đorđević,Stojanović,Ilić,Stanković,Pavlović,Popović,Kovačević,Horvat,Kovač,Babić,Marić,Novak,Božić,Perić,Šarić,Mitrović");
            case BALTIC_STATES -> gendered(
                "Andris,Arnas,Edgars,Erik,Janis,Jānis,Karlis,Kaspars,Marek,Martins",
                "Aija,Elina,Inese,Laima,Liina,Līga,Māra,Maris,Reet,Zane",
                "Bērziņš,Kalniņš,Ozoliņš,Liepiņš,Jansons,Petersons,Tamm,Sepp,Kask,Kuus",
                "Bērziņa,Kalniņa,Ozoliņa,Liepiņa,Jansone,Petersona,Tamm,Sepp,Kask,Kuus");
            default -> throw new IllegalArgumentException("No regional name data for " + nation);
        };
    }
}
