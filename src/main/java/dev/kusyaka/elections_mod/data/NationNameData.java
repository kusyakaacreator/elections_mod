package dev.kusyaka.elections_mod.data;

import java.util.List;

/** Regional name pools used by character creation and generated political leaders. */
final class NationNameData {
    private NationNameData() {}

    private record SetData(List<String> male, List<String> female,
                           List<String> maleSurnames, List<String> femaleSurnames) {}

    private static List<String> words(String csv) { return java.util.Arrays.stream(csv.split(",")).map(String::trim).filter(value -> !value.isEmpty()).toList(); }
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
            case SERBIA, CROATIA, BOSNIA_HERZEGOVINA -> common(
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
            case BALTIC_STATES -> gendered(
                "Andris,Arnas,Edgars,Erik,Janis,Jānis,Karlis,Kaspars,Marek,Martins",
                "Aija,Elina,Inese,Laima,Liina,Līga,Māra,Maris,Reet,Zane",
                "Bērziņš,Kalniņš,Ozoliņš,Liepiņš,Jansons,Petersons,Tamm,Sepp,Kask,Kuus",
                "Bērziņa,Kalniņa,Ozoliņa,Liepiņa,Jansone,Petersona,Tamm,Sepp,Kask,Kuus");
            default -> throw new IllegalArgumentException("No regional name data for " + nation);
        };
    }
}
