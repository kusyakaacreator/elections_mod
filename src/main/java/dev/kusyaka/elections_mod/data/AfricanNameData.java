package dev.kusyaka.elections_mod.data;

import java.util.Arrays;
import java.util.List;

/** Country-specific African name pools used for characters and generated politicians. */
public final class AfricanNameData {
    private AfricanNameData() {}

    private record Pool(List<String> male, List<String> female, List<String> surnames) {}
    private static List<String> words(String csv) {
        return Arrays.stream(csv.split(",")).map(String::trim).filter(s -> !s.isEmpty()).distinct().toList();
    }
    private static Pool pool(String male, String female, String surnames) {
        return new Pool(words(male), words(female), words(surnames));
    }

    private static Pool forNation(PoliticalData.Nation nation) {
        return switch (nation) {
            case BOTSWANA -> pool(
                "Kabelo,Thabo,Kagiso,Tshepo,Phenyo,Onkabetse,Boitumelo,Goitseone,Keabetswe,Neo,Tumelo,Lesego,Oratile,Katlego,Omphile",
                "Boitumelo,Lesego,Kealeboga,Onalenna,Amantle,Bonolo,Thato,Tshegofatso,Goitsemodimo,Keitumetse,Oratile,Rebaone,Kitso,Phenyo,Neo",
                "Molefe,Kgosi,Moagi,Modise,Sechele,Motsamai,Masilo,Phiri,Seakgosing,Ditshupo,Ramogapi,Moremi,Setlhare,Matlapeng,Gaobuse,Marumo,Thapelo,Kgabo,Segokgo,Monnakgotla,Letsholathebe,Keorapetse,Masuku,Rasebotsa,Mokgosi,Seleka,Thipe,Mathe,Ngwenya,Maphane");
            case SOUTH_AFRICA -> pool(
                "Thabo,Sipho,Themba,Muzi,Bongani,Ayanda,Lungelo,Siyabonga,Khaya,Mandla,Sizwe,Andile,Lethabo,Tshepo,Neo",
                "Nomsa,Thandiwe,Busisiwe,Zanele,Naledi,Lerato,Ayanda,Nokuthula,Thandeka,Nosipho,Precious,Refilwe,Keitumetse,Boitumelo,Amogelang",
                "Dlamini,Nkosi,Mthembu,Ndlovu,Khumalo,Zulu,Mokoena,Molefe,Naidoo,Van der Merwe,Van Wyk,Botha,Jacobs,Shabalala,Ngcobo,Pillay,Adams,Smith,Khoza,Mahlangu,Modise,Mabena,Coetzee,De Klerk,Mbatha,Mathebula,Mabaso,Masuku,Maseko,Masina,Mahlangu");
            case TANZANIA -> pool(
                "Juma,Baraka,Neema,Omari,Hamisi,Abdul,Salum,Daudi,Faraji,Emmanuel,John,Joseph,Ally,Musa,Rashid",
                "Asha,Neema,Rehema,Zawadi,Upendo,Saada,Halima,Mariam,Hadija,Farida,Grace,Joyce,Janeth,Agnes,Anna",
                "Mwakalinga,Mashauri,Msuya,Mwinyi,Mwakibete,Mwakipesile,Mollel,Kimaro,Shayo,Mushi,Ndunguru,Mbise,Mhando,Msangi,Mashauri,Mashauri,Swai,Mollel,Ndosi,Chacha,Mrema,Kweka,Ngowi,Magesa,Maganga,Makori,Mkude,Mfinanga,Masanja,Mwakipesile,Nyerere,Mkapa,Malisa,Kapinga");
            case NIGERIA -> pool(
                "Chukwuemeka,Obinna,Chinedu,Emeka,Olumide,Adebayo,Ayodele,Babatunde,Tunde,Chibueze,Ikenna,Olusegun,Abubakar,Musa,Chukwudi",
                "Adaeze,Chioma,Amaka,Chinwe,Oluchi,Yetunde,Temitope,Ayomide,Funmilayo,Ifeoma,Chiamaka,Zainab,Aisha,Hadiza,Halima",
                "Okafor,Okonkwo,Eze,Adesina,Adeyemi,Balogun,Okoye,Nwosu,Chukwu,Abubakar,Bello,Garba,Usman,Ibrahim,Lawal,Abiola,Akinyemi,Ogundipe,Onyeka,Obi,Anyanwu,Onwudiwe,Okeke,Adekunle,Salami,Danladi,Sani,Abdullahi,Olaniyan,Ismaila");
            case ETHIOPIA -> pool(
                "Abebe,Amare,Berhanu,Dawit,Getachew,Haile,Kebede,Kirubel,Mekonnen,Natnael,Solomon,Tadesse,Tesfaye,Yonas,Yoel",
                "Alem,Aster,Bethlehem,Hana,Hirut,Liya,Marta,Meron,Rahel,Selam,Senait,Sifan,Tigist,Tsion,Yewubdar",
                "Bekele,Tesfaye,Haile,Worku,Assefa,Getachew,Mekonnen,Abebe,Tadesse,Demissie,Negash,Adane,Gebre,Solomon,Eshetu,Endale,Chala,Abate,Desalegn,Tefera,Zenebe,Melaku,Abdisa, Kebede,Shiferaw,Legesse,Tamiru, Alemu,Girma, Alemayehu");
            case GUINEA -> pool(
                "Alpha,Boubacar,Amadou,Ibrahima,Mamadou,Mohamed,Sekou,Sory,Abdoulaye,Lamine,Mory,Karamo,Fodé,Thierno,Aboubacar",
                "Aissatou,Fatoumata,Mariam,Kadiatou,Hadja,Tenin,Hawa,Aminata,Adama,Mabinty,Fanta,Saran,Nene,Yama,Maïmouna",
                "Diallo,Camara,Bah,Barry,Sow,Keita,Conde,Traore,Kaba,Toure,Sylla,Cisse,Koita,Bangoura,Balde,Soumah,Fofana,Sangare,Diakite,Kourouma,Souare,Yansane,Tounkara,Sidibe,Kanté,Bayo,Magassouba,Kouyaté,Condé,Barry,Bah,Mara");
            case ZAMBIA -> pool(
                "Chanda,Bwalya,Mutale,Chibwe,Musonda,Tembo,Kabwe,Mwamba,Chileshe,Kaluba,Patrick,Joseph,Andrew,John,Given",
                "Chipo,Thandiwe,Mutinta,Chola,Mwaka,Mapalo,Thandi,Precious,Naomi,Agness,Grace,Chisomo,Loveness,Maureen,Esther",
                "Banda,Phiri,Mwansa,Tembo,Chanda,Mulenga,Zulu,Ngoma,Chibwe,Musonda,Kabwe,Mwamba,Chileshe,Kalaba,Lungu,Mwewa,Kapambwe,Siame,Simukonda,Mutale,Chisanga,Chipimo,Chomba,Chilufya,Chisenga,Kapasa,Sakala,Mbewe,Chileshe,Nyirenda,Mwanza,Chibesa");
            case BENIN -> pool(
                "Cossi,Tokpa,Adjovi,Komlan,Armand,Pascal,Didier,Severin,Alain,Emmanuel,Jean,Romaric,Blaise,Chabi,Isidore",
                "Afi,Akossiwa,Adjovi,Ayaba,Alimatou,Clarisse,Grace,Judith,Martine,Odette,Prudence,Solange,Esther,Chantal,Elodie",
                "Adjovi,Agossou,Akakpo,Ahouandjinou,Akindes,Akoha,Alapini,Assogba,Ayivi,Badagbon,Boko,Chabi,Dahou,Deguenon,Dotou,Gandonou,Gnonlonfoun,Hounkpe,Idohou,Johnson,Kiki,Kpodar,Migan,Ogou,Quenum,Soglo,Tchibozo,Tossou,Yehouenou,Zinsou");
            case NIGER -> pool(
                "Abdou,Amadou,Boubacar,Issa,Mahamadou,Moussa,Oumarou,Salifou,Harouna,Illiassou,Adamou,Ali,Garba,Hassane,Ibrahim",
                "Aïchatou,Aminata,Fatima,Hadiza,Hawa,Kadidiatou,Maïmouna,Mariam,Rabi,Safi,Souley,Tinni,Amina,Nafissa,Zara",
                "Issa,Abdou,Garba,Maiga,Amadou,Danladi,Idi,Moussa,Oumarou,Salifou,Harouna,Illiassou,Adamou,Hassane,Boubacar,Mahamadou,Seydou,Abdoulahi,Chétima,Maïga,Alzouma,Chaibou,Tandja,Malam,Lawali,Abarchi,Manzo,Daouda,Kalla,Mainassara");
            case CHAD -> pool(
                "Mahamat,Moussa,Abakar,Idriss,Saleh,Adoum,Haroun,Ahmat,Abdoulaye,Oumar,Mahadi,Ali,Ismail,Hassan,Brahim",
                "Amina,Fatime,Hawa,Mariam,Hadja,Adama,Zara,Aïcha,Halima,Tenenge,Achta,Mahamat,Clémence,Delphine,Grace",
                "Mahamat,Abakar,Idriss,Saleh,Adoum,Haroun,Ahmat,Oumar,Abdoulaye,Kebzabo,Djimet,Ngarmbatina,Ngarlejy,Nimrod,Youssouf,Abdallah,Alladoum,Hissein,Bichara,Mbang,Beassemda,Kassire,Djibrine,Mahamat,Abdelkerim,Abakar,Allahou,Haroun,Ali,Saleh,Djouma,Abbo,Daoud,Ngatane");
            case GAMBIA -> pool(
                "Lamin,Modou,Ebrima,Baboucarr,Pa,Essa,Alieu,Ousman,Sainey,Musa,Bakary,Amadou,Abdoulie,Mustapha,Karamo",
                "Fatou,Isatou,Aminata,Jainaba,Amie,Binta,Nyima,Adama,Haddy,Kaddy,Matty,Maimuna,Sainabou,Ndey,Sukuta",
                "Jallow,Jammeh,Manneh,Jobarteh,Bojang,Sanneh,Colley,Jarju,Cham,Drammeh,Turay,Ceesay,Hydara,Janneh,Sanyang,Sonko,Ndow,Baldeh,Conteh,Jawara,Barrow,Secka,Correa,Dibba,Faal,Kinteh,Krubally,Loweh,Sowe,Essa,Sillah,Bah");
            case NAMIBIA -> pool(
                "Tangeni,Tuhafeni,Ndapewa,Ndjamba,Kapena,Nghidinwa,Shikongo,Shapua,Immanuel,Johannes,Andreas,Paulus,Simon,David,Erastus",
                "Ndapewa,Selma,Monika,Ndahafa,Nangula,Alina,Helvi,Saara,Tuli,Magdalena,Anna,Julia,Leena,Ndahambelela,Selma,Ndeshi",
                "Nghidinwa,Shikongo,Amutenya,Shilongo,Haingura,Nuuyoma,Shapua,Katjavivi,Kauluma,Hangula,Nandjebo,Uushona,Amadhila,Geingob,Nakale,Angula,Hidipo,Matheus,Haoseb,Kaapama,Hamutumwa,Katjavivi,Shivute,!Garoeb,Kaura,Shilunga,Ndjavera,Shaningwa,Kapenda,Mupupa,Amakali");
            default -> null;
        };
    }

    public static boolean supports(PoliticalData.Nation nation) { return forNation(nation) != null; }

    public static List<String> names(PoliticalData.Nation nation, PoliticalData.Gender gender) {
        Pool p = forNation(nation);
        if (p == null) return List.of();
        return gender == PoliticalData.Gender.MALE ? p.male() : p.female();
    }

    public static List<String> surnames(PoliticalData.Nation nation) {
        Pool p = forNation(nation);
        return p == null ? List.of() : p.surnames();
    }
}
