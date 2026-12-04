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
            case MOROCCO -> common(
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
            case BALTIC_STATES -> gendered(
                "Andris,Arnas,Edgars,Erik,Janis,Jānis,Karlis,Kaspars,Marek,Martins",
                "Aija,Elina,Inese,Laima,Liina,Līga,Māra,Maris,Reet,Zane",
                "Bērziņš,Kalniņš,Ozoliņš,Liepiņš,Jansons,Petersons,Tamm,Sepp,Kask,Kuus",
                "Bērziņa,Kalniņa,Ozoliņa,Liepiņa,Jansone,Petersona,Tamm,Sepp,Kask,Kuus");
            default -> throw new IllegalArgumentException("No regional name data for " + nation);
        };
    }
}
