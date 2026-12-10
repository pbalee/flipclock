# Flip óra (FlipClock)

Retro hangulatú, lapozós („flip”) óra Androidra. Arra készült, hogy egy állandóan töltőn lévő régi telefon asztali óraként folyamatosan mutassa az időt és a dátumot.

## Funkciók

- **Lapozós számok** valódi 3D-s átfordulással, alattuk magyar dátummal (pl. *2026. december 10., csütörtök*).
- **Betűtípusok:** keskeny, modern, vékony, közepes, talpas, írógép, kézírás, vagy **saját TTF/OTF fájl**. A számok lehetnek félkövérek is.
- **Színek:** választható a kártyák és a számok színe.
- **Hátterek:**
  - egyszínű,
  - színátmenetes (két választható szín),
  - fénykép a galériából, állítható sötétítéssel,
  - animált: csillagos ég, hóesés, sarki fény, buborékok, tavaszi virágszirmok, eső, szentjánosbogarak, naplemente, hullócsillagok, őszi levelek, téli fények – vagy **Hónap szerint**, ami magától a hónaphoz illő jelenetet és színeket választja (kb. 30 fps-sel fut, hogy kímélje a telefont).
- **Tájolás:** automatikus, álló, fekvő, illetve mindkettő fordítva is. Álló helyzetben az órák és a percek egymás alatt jelennek meg, így nagyobbak a számok.
- **Óránkénti csippanás**, mint a régi digitális karórákon: egyszeres vagy dupla, és megadható, hány órától hány óráig szóljon.
- **Szilveszteri tűzijáték:** január 1-jén éjfélkor magától indul, egy percig tart, és a beállításokban ki is próbálható.
- **Beégés elleni védelem:** az óra percenként pár képpontot elmozdul (AMOLED kijelzőkhöz).
- **Éjszakai halványítás** a megadott időszakban.
- **Képernyőkímélő mód:** az óra az Android beépített képernyőkímélőjeként is működik, így töltés közben magától elindul.
- **Kezdőképernyős widget:** két nagy számkártya. A bal kártyán a dátum és a **névnap**, a jobbon a hét napja és (ha bekapcsolod) az **időjárás** látszik. A kártya, a számok és a feliratok színe, valamint a kártyák fedettsége külön állítható; az időjárás-ikon alul középen a két kártyára rálóg. koppintásra pedig megnyílik a teljes óra. Az időt a rendszer frissíti, így a widget gyakorlatilag nem fogyaszt.
- **Időjárás és névnap a teljes képernyőn (kikapcsolható):** a kártyák alatt HTC-stílusú sáv jelenik meg, benne a település, a magyar nyelvű időjárás-leírás, a névnap, egy rajzolt időjárás-ikon, a dátum, a hőmérséklet és a napi max/min.
- **Időjárás (opcionális):** az ingyenes [Open-Meteo](https://open-meteo.com) szolgáltatásból, regisztráció és kulcs nélkül, félóránként frissül. Csak a megadott település kell hozzá, helymeghatározási engedély nem.
- A képernyő nem kapcsol ki, a rendszersávok el vannak rejtve. Egy koppintásra előjön a ⚙ gomb, amellyel a beállítások nyithatók meg.

## Telepítés

1. Töltsd le a legfrissebb APK-t a telefonon, böngészőből:
   **https://github.com/pbalee/flipclock/raw/main/apk/flipclock.apk**
   (Minden `main`-re küldött változás után a GitHub Actions újrafordítja, és frissíti az `apk/` mappában.)
2. A telefonon engedélyezd az ismeretlen forrásból származó alkalmazások telepítését annak az appnak, amellyel megnyitod az APK-t (pl. a böngészőnek vagy a fájlkezelőnek).
3. Telepítsd az APK-t, és indítsd el a **Flip óra** alkalmazást.

Legalább **Android 7.0** (API 24) kell hozzá.

### Widgetként

Nyomd hosszan a kezdőképernyő egy üres részét, válaszd a **Widgetek** menüt, és húzd ki a **Flip óra** widgetet. A méretét a sarkainál fogva állíthatod.

### Képernyőkímélőként

A *Beállítások → Kijelző → Képernyőkímélő* menüben válaszd a **Flip óra** elemet, és állítsd be, hogy **töltés közben** induljon. Az alkalmazás beállításai között is van erre egy gomb. (A menü neve gyártónként eltérhet.)

## Fordítás saját gépen

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Ehhez JDK 17 és Android SDK (API 35) kell, vagy egyszerűen nyisd meg a projektet Android Studióban.

## Felépítés

```
app/src/main/java/hu/pbalee/flipclock/
├── MainActivity.kt         – teljes képernyős óra, ébren tartott kijelző
├── SettingsActivity.kt     – beállítások, fénykép- és betűtípus-választás
├── ClockDreamService.kt    – Android képernyőkímélő (DreamService)
├── widget/FlipClockWidget.kt – kezdőképernyős widget
├── weather/Weather.kt      – Open-Meteo lekérés, ütemezés
├── data/
│   ├── ClockSettings.kt    – beállítások, felsorolások
│   ├── NameDays.kt         – magyar névnapok
│   └── SettingsRepository.kt
└── ui/
    ├── ClockScreen.kt      – óra elrendezés, dátum, csippanás, tűzijáték-indítás
    ├── FlipCard.kt         – lapozós kártya animáció
    ├── Backgrounds.kt      – egyszínű / átmenet / fénykép / animált hátterek
    ├── Fireworks.kt        – részecskés tűzijáték
    ├── Fonts.kt, Chime.kt
    └── SettingsScreen.kt   – Compose beállítóképernyő
```

Technológia: Kotlin, Jetpack Compose, Material 3, WorkManager. Internetet csak a bekapcsolt időjárás használ.

## Ötletek a folytatáshoz

- Több beépített betűtípus (pl. LCD/7 szegmenses, retro)
- Lapozási hang (kattanás) minden percváltáskor
- Ébresztő funkció
- Lapozó animáció a widgeten is
- Automatikus fényerő a napszak szerint

## Megjegyzés az akkumulátorról

A leromlott akkumulátor folyamatos töltés mellett megduzzadhat. Időnként érdemes ránézni a telefonra, és ha a készülék tudja, bekapcsolni a töltés korlátozását (pl. 80%-on).
