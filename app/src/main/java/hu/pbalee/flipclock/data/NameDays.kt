package hu.pbalee.flipclock.data

import java.time.LocalDate

/**
 * Magyar névnapok (a naptár főbb nevei). Szökőévben a hagyomány szerint
 * február 24. szökőnap, és a február 24–28-i névnapok egy nappal később vannak.
 */
object NameDays {

    fun forDate(date: LocalDate): String {
        var month = date.monthValue
        var day = date.dayOfMonth
        if (date.isLeapYear && month == 2 && day >= 24) {
            if (day == 24) return "Szökőnap"
            day -= 1
        }
        return MONTHS[month - 1].getOrElse(day - 1) { "" }
    }

    private val MONTHS: List<List<String>> = listOf(
        // Január
        listOf(
            "Fruzsina", "Ábel", "Genovéva, Benjámin", "Titusz, Leona", "Simon", "Boldizsár",
            "Attila, Ramóna", "Gyöngyvér", "Marcell", "Melánia", "Ágota", "Ernő", "Veronika",
            "Bódog", "Lóránt, Loránd", "Gusztáv", "Antal, Antónia", "Piroska", "Sára, Márió",
            "Fábián, Sebestyén", "Ágnes", "Vince, Artúr", "Zelma, Rajmund", "Timót", "Pál",
            "Vanda, Paula", "Angelika", "Károly, Karola", "Adél", "Martina, Gerda", "Marcella",
        ),
        // Február
        listOf(
            "Ignác", "Karolina, Aida", "Balázs", "Ráhel, Csenge", "Ágota, Ingrid", "Dorottya, Dóra",
            "Tódor, Rómeó", "Aranka", "Abigél, Alex", "Elvira", "Bertold, Marietta", "Lívia, Lídia",
            "Ella, Linda", "Bálint, Valentin", "Kolos, Georgina", "Julianna, Lilla", "Donát",
            "Bernadett", "Zsuzsanna", "Aladár, Álmos", "Eleonóra", "Gerzson", "Alfréd", "Mátyás",
            "Géza", "Edina", "Ákos, Bátor", "Elemér",
        ),
        // Március
        listOf(
            "Albin", "Lujza", "Kornélia", "Kázmér", "Adorján, Adrián", "Leonóra, Inez", "Tamás",
            "Zoltán", "Franciska, Fanni", "Ildikó", "Szilárd", "Gergely", "Krisztián, Ajtony",
            "Matild", "Kristóf", "Henrietta", "Gertrúd, Patrik", "Sándor, Ede", "József, Bánk",
            "Klaudia", "Benedek", "Beáta, Izolda", "Emőke", "Gábor, Karina", "Irén, Írisz",
            "Emánuel", "Hajnalka", "Gedeon, Johanna", "Auguszta", "Zalán", "Árpád",
        ),
        // Április
        listOf(
            "Hugó", "Áron", "Buda, Richárd", "Izidor", "Vince", "Vilmos, Bíborka", "Herman",
            "Dénes", "Erhard", "Zsolt", "Leó, Szaniszló", "Gyula", "Ida", "Tibor",
            "Anasztázia, Tas", "Csongor", "Rudolf", "Andrea, Ilma", "Emma", "Tivadar", "Konrád",
            "Csilla, Noémi", "Béla", "György", "Márk", "Ervin", "Zita", "Valéria", "Péter",
            "Katalin, Kitti",
        ),
        // Május
        listOf(
            "Fülöp, Jakab", "Zsigmond", "Tímea, Irma", "Mónika, Flórián", "Györgyi",
            "Ivett, Frida", "Gizella", "Mihály", "Gergely", "Ármin, Pálma", "Ferenc", "Pongrác",
            "Szervác, Imola", "Bonifác", "Zsófia, Szonja", "Mózes, Botond", "Paszkál",
            "Erik, Alexandra", "Ivó, Milán", "Bernát, Felícia", "Konstantin", "Júlia, Rita",
            "Dezső", "Eszter, Eliza", "Orbán", "Fülöp, Evelin", "Hella", "Emil, Csanád",
            "Magdolna", "Janka, Zsanett", "Angéla, Petronella",
        ),
        // Június
        listOf(
            "Tünde", "Kármen, Anita", "Klotild", "Bulcsú", "Fatime", "Norbert, Cintia", "Róbert",
            "Medárd", "Félix", "Margit, Gréta", "Barnabás", "Villő", "Antal, Anett", "Vazul",
            "Jolán, Vid", "Jusztin", "Laura, Alida", "Arnold, Levente", "Gyárfás", "Rafael",
            "Alajos, Leila", "Paulina", "Zoltán", "Iván, János", "Vilmos", "János, Pál", "László",
            "Levente, Irén", "Péter, Pál", "Pál",
        ),
        // Július
        listOf(
            "Tihamér, Annamária", "Ottó", "Kornél, Soma", "Ulrik", "Emese, Sarolta", "Csaba",
            "Apollónia", "Ellák", "Lukrécia", "Amália", "Nóra, Lili", "Izabella, Dalma", "Jenő",
            "Örs, Stella", "Henrik, Roland", "Valter", "Endre, Elek", "Frigyes", "Emília", "Illés",
            "Dániel, Daniella", "Magdolna", "Lenke", "Kinga, Kincső", "Kristóf, Jakab",
            "Anna, Anikó", "Olga, Liliána", "Szabolcs", "Márta, Flóra", "Judit, Xénia", "Oszkár",
        ),
        // Augusztus
        listOf(
            "Boglárka", "Lehel", "Hermina", "Domonkos, Dominika", "Krisztina", "Berta, Bettina",
            "Ibolya", "László", "Emőd", "Lőrinc", "Zsuzsanna, Tiborc", "Klára", "Ipoly", "Marcell",
            "Mária", "Ábrahám", "Jácint", "Ilona", "Huba", "István", "Sámuel, Hajna",
            "Menyhért, Mirjam", "Bence", "Bertalan", "Lajos, Patrícia", "Izsó", "Gáspár",
            "Ágoston", "Beatrix, Erna", "Rózsa", "Erika, Bella",
        ),
        // Szeptember
        listOf(
            "Egyed, Egon", "Rebeka, Dorina", "Hilda", "Rozália", "Viktor, Lőrinc", "Zakariás",
            "Regina", "Mária, Adrienn", "Ádám", "Nikolett, Hunor", "Teodóra", "Mária", "Kornél",
            "Szeréna, Roxána", "Enikő, Melitta", "Edit", "Zsófia", "Diána", "Vilhelmina",
            "Friderika", "Máté, Mirella", "Móric", "Tekla", "Gellért, Mercédesz",
            "Eufrozina, Kende", "Jusztina", "Adalbert", "Vencel", "Mihály", "Jeromos",
        ),
        // Október
        listOf(
            "Malvin", "Petra", "Helga", "Ferenc", "Aurél", "Brúnó, Renáta", "Amália", "Koppány",
            "Dénes", "Gedeon", "Brigitta", "Miksa", "Kálmán, Ede", "Helén", "Teréz", "Gál",
            "Hedvig", "Lukács", "Nándor", "Vendel", "Orsolya", "Előd", "Gyöngyi", "Salamon",
            "Blanka, Bianka", "Dömötör", "Szabina", "Simon, Szimonetta", "Nárcisz", "Alfonz",
            "Farkas",
        ),
        // November
        listOf(
            "Marianna", "Achilles", "Győző", "Károly", "Imre", "Lénárd", "Rezső", "Zsombor",
            "Tivadar", "Réka", "Márton", "Jónás, Renátó", "Szilvia", "Aliz", "Albert, Lipót",
            "Ödön", "Hortenzia, Gergő", "Jenő", "Erzsébet", "Jolán", "Olivér", "Cecília",
            "Kelemen, Klementina", "Emma", "Katalin", "Virág", "Virgil", "Stefánia", "Taksony",
            "András, Andor",
        ),
        // December
        listOf(
            "Elza", "Melinda, Vivien", "Ferenc, Olívia", "Borbála, Barbara", "Vilma", "Miklós",
            "Ambrus", "Mária", "Natália", "Judit", "Árpád", "Gabriella", "Luca, Otília",
            "Szilárda", "Valér", "Etelka, Aletta", "Lázár, Olimpia", "Auguszta", "Viola",
            "Teofil", "Tamás", "Zénó", "Viktória", "Ádám, Éva", "Eugénia", "István", "János",
            "Kamilla", "Tamás, Tamara", "Dávid", "Szilveszter",
        ),
    )
}
