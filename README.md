# Flip óra (FlipClock)

Retro hangulatú, lapozós („flip”) óra Androidra. Arra készült, hogy egy állandóan töltőn lévő régi telefon asztali óraként folyamatosan mutassa az időt, a dátumot, a névnapot és – ha kéred – az időjárást. Kezdőképernyős widgetként is használható.

Jelenlegi változat: **0.6.2**

## Letöltés

A legfrissebb APK közvetlenül a telefonról, böngészőből tölthető le:

**https://github.com/pbalee/flipclock/raw/main/apk/flipclock.apk**

Minden változtatás után a GitHub Actions újrafordítja az alkalmazást, és frissíti az `apk/` mappát, így ez a link mindig a legújabb változatra mutat. Ha a régi fölé telepíted, a beállítások megmaradnak.

## Funkciók

### Teljes képernyős óra

- **Lapozós számkártyák** valódi 3D-s átfordulással. Fekvő helyzetben a számok egymás mellett, álló helyzetben egymás alatt vannak, így nagyobbak.
- **Másodpercek** (kisebb kártyán), **12/24 órás** mód, a **dátum** magyarul.
- **Betűtípusok:** keskeny, modern, vékony, közepes, talpas, írógép, kézírás, vagy **saját TTF/OTF fájl**. A számok lehetnek félkövérek is.
- **Színek:** állítható a kártyák színe és **fedettsége** (áttetsző kártyák), a számok színe, valamint a feliratok (dátum, névnap, település, időjárás) színe. A kész színek mellett a **+** gombbal bármilyen egyéni szín is választható.
- **Információs sáv a kártyák alatt** (HTC-stílusban, kikapcsolható részekkel):
  - a település, az időjárás magyarul (pl. *Borult*, *Havazás*), egy rajzolt időjárás-ikon,
  - az aktuális hőmérséklet és a napi max/min,
  - a dátum és a **névnap** (pl. *Csütörtök, december 10. · Névnap: Judit*).
  - A betűméret a rendelkezésre álló helyhez igazodik, így a szöveg nem lóg ki.
- **Tájolás:** automatikus, álló, fekvő, és mindkettő fordítva is.
- A képernyő nem kapcsol ki, a rendszersávok el vannak rejtve. Egy koppintásra előjön a ⚙ gomb, amellyel a beállítások nyithatók meg.

### Hátterek

- **Egyszínű** vagy **színátmenetes** (két választható szín).
- **Fénykép** a galériából, állítható sötétítéssel.
- **Videó:** rövid, ismétlődő MP4 a telefonról. Hang nélkül, végtelenítve, a képernyőhöz igazítva, állítható sötétítéssel fut.
- **Animált** (kb. 30 fps-sel fut, hogy kímélje a telefont):
  - csillagos ég, hóesés, sarki fény, buborékok,
  - tavaszi virágszirmok, eső, nyári éj szentjánosbogarakkal, naplemente, hullócsillagok, őszi levelek, téli fények,
  - **Hónap szerint (automatikus)**: magától a hónaphoz illő jelenetet és színeket választja.

| Hónap | Jelenet |
|---|---|
| január | hóesés, hideg kék |
| február | hóesés, lilás |
| március | tavaszi eső |
| április, május | virágszirmok |
| június | szentjánosbogarak |
| július | naplemente |
| augusztus | hullócsillagok (Perseidák) |
| szeptember | sárguló levelek |
| október | vörös-narancs levelek |
| november | szürke őszi eső |
| december | téli fények hóval |

### Hangjelzés és ünnepek

- **Óránkénti csippanás**, mint a régi digitális karórákon: egyszeres vagy dupla, és megadható, hány órától hány óráig szóljon.
- **Szilveszteri tűzijáték:** január 1-jén éjfélkor magától indul, egy percig tart, „Boldog új évet!” felirattal. A beállításokban ki is próbálható.

### Kijelzőkímélés

- **Beégés elleni védelem:** az óra percenként pár képpontot elmozdul (AMOLED kijelzőkhöz).
- **Éjszakai halványítás** a megadott időszakban, állítható mértékkel.
- **Képernyőkímélő mód:** az óra az Android beépített képernyőkímélőjeként is működik, így töltés közben magától elindul.

### Kezdőképernyős widget

- Két nagy, lekerekített számkártya.
  - **Bal kártya:** felül a dátum (*26. 12. 10.*), alul a **névnap**.
  - **Jobb kártya:** felül a hét napja, alul a **hőmérséklet**.
  - **Időjárás-ikon** alul középen, mindkét kártyára rálógva.
- A kártyák háttere lehet **szín** vagy **fénykép**. A fénykép a két kártyán át folytatólagosan jelenik meg.
- Külön állítható a **kártya színe**, a **számok színe**, a **feliratok színe** és a **kártyák fedettsége** (félig átlátszó is lehet).
- Koppintás: a **bal kártyára** a teljes képernyős óra nyílik meg, a **jobb kártyára** a telefon **ébresztői** (a rendszer Óra alkalmazása).
- Az időt maga a rendszer frissíti, így a widget gyakorlatilag nem fogyaszt. A névnap éjfél után frissül.
- A widgeten a számok nem lapozódnak, csak átváltanak, mert az Android widgetek nem tudnak animálni.

### Időjárás (opcionális)

- Az ingyenes [Open-Meteo](https://open-meteo.com) szolgáltatásból jön, regisztráció és API-kulcs nélkül.
- Csak a település nevét kell megadni, helymeghatározási engedély nem kell.
- Félóránként frissül. A három óránál régebbi adat nem jelenik meg.
- Egy főkapcsolóval lehet bekapcsolni, utána külön választható, hogy a teljes képernyőn, a widgeten vagy mindkettőn látszódjon.

### Névnapok

- A magyar névnaptár főbb nevei, a szökőévi hagyomány szerint (szökőévben február 24. szökőnap, a február 24–28-i névnapok egy nappal később vannak).
- Külön kapcsolható a teljes képernyőn és a widgeten.
- Ha valahol hibás nevet látsz, jelezd egy issue-ban.

## Telepítés

1. Töltsd le az APK-t a fenti linkről.
2. Engedélyezd az ismeretlen forrásból származó alkalmazások telepítését annak az appnak, amellyel megnyitod az APK-t (pl. a böngészőnek vagy a fájlkezelőnek).
3. Telepítsd, és indítsd el a **Flip óra** alkalmazást.

Legalább **Android 7.0** (API 24) kell hozzá.

### Widgetként

Nyomd hosszan a kezdőképernyő egy üres részét, válaszd a **Widgetek** menüt, és húzd ki a **Flip óra** widgetet. A méretét a sarkainál fogva állíthatod.

### Képernyőkímélőként

A *Beállítások → Kijelző → Képernyőkímélő* menüben válaszd a **Flip óra** elemet, és állítsd be, hogy **töltés közben** induljon. Az alkalmazás beállításai között is van erre egy gomb. (A menü neve gyártónként eltérhet.)

## Beállítások áttekintése

| Rész | Mit lehet állítani |
|---|---|
| Óra | betűtípus, félkövér, 24 órás mód, másodpercek, dátum, kártyaszín és -fedettség, számszín, feliratszín |
| Háttér | egyszínű / színátmenet / fénykép / videó / animált, színek, sötétítés, animáció |
| Kijelző | tájolás, beégés elleni védelem, éjszakai halványítás |
| Óránkénti csippanás | be/ki, dupla csippanás, időszak, kipróbálás |
| Szilveszter | tűzijáték be/ki, kipróbálás |
| Widget színei | kártyák háttere (szín vagy fénykép), számok és feliratok színe, fedettség |
| Névnap | teljes képernyőn, widgeten |
| Időjárás | lekérés be/ki, település, teljes képernyőn, widgeten |
| Képernyőkímélő | a rendszer képernyőkímélő-beállításainak megnyitása |

A beállítások képernyő tetején élő előnézet mutatja a változtatásokat.

## Fordítás saját gépen

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Ehhez JDK 17 és Android SDK (API 35) kell, vagy egyszerűen nyisd meg a projektet Android Studióban.

## Felépítés

```
app/src/main/java/hu/pbalee/flipclock/
├── MainActivity.kt            – teljes képernyős óra, ébren tartott kijelző
├── SettingsActivity.kt        – beállítások, fénykép- és betűtípus-választás
├── ClockDreamService.kt       – Android képernyőkímélő (DreamService)
├── data/
│   ├── ClockSettings.kt       – beállítások, felsorolások, színpaletta
│   ├── SettingsRepository.kt  – beállítások tárolása
│   └── NameDays.kt            – magyar névnapok
├── weather/
│   └── Weather.kt             – Open-Meteo lekérés, tárolás, félórás ütemezés
├── widget/
│   └── FlipClockWidget.kt     – kezdőképernyős widget, éjféli frissítés
└── ui/
    ├── ClockScreen.kt         – óra elrendezés, csippanás, tűzijáték-indítás
    ├── FlipCard.kt            – lapozós kártya animáció
    ├── InfoPanel.kt           – időjárás/névnap sáv, rajzolt időjárás-ikonok
    ├── Backgrounds.kt         – egyszínű / átmenet / fénykép / alap animált hátterek
    ├── SeasonalBackgrounds.kt – évszakos jelenetek, „Hónap szerint” mód
    ├── Fireworks.kt           – részecskés tűzijáték
    ├── Fonts.kt, Chime.kt     – betűtípusok, csippanás
    └── SettingsScreen.kt      – beállítóképernyő
```

Technológia: Kotlin, Jetpack Compose, Material 3, WorkManager, Media3 (videó). Internetet csak a bekapcsolt időjárás használ.

## Változások

- **0.6.2:** Lapozáskor nem látszik át az előző szám (áttetsző kártyáknál sem).
- **0.6.1:** Áttetsző kártyák és külön feliratszín a teljes képernyős órán.
- **0.6.0:** Videós háttér (ismétlődő MP4) a teljes képernyőn, fényképes widgetkártyák, egyéni színválasztó minden színhez.
- **0.5.1:** A widget jobb kártyájára koppintva a telefon ébresztői nyílnak meg.
- **0.5.0:** Külön állítható widgetszínek és fedettség, időjárás-ikon a widget alján, a kilógó szövegek javítása, évszakos animált hátterek és „Hónap szerint” mód.
- **0.4.0:** Időjárás- és névnapsáv a teljes képernyős órán, napi max/min hőmérséklet.
- **0.3.0:** Új widgetkinézet, névnap és opcionális időjárás a widgeten.
- **0.2.0:** Kezdőképernyős widget.
- **0.1.0:** Első változat: lapozós óra, hátterek, csippanás, tűzijáték, képernyőkímélő.

## Ötletek a folytatáshoz

- Lapozó animáció a widgeten is
- Több beépített betűtípus (pl. LCD/7 szegmenses, retro)
- Lapozási hang (kattanás) percváltáskor
- Ébresztő funkció
- Automatikus fényerő a napszak szerint

## Megjegyzés az akkumulátorról

A leromlott akkumulátor folyamatos töltés mellett megduzzadhat. Időnként érdemes ránézni a telefonra, és ha a készülék tudja, bekapcsolni a töltés korlátozását (pl. 80%-on).

## Licenc

MIT, lásd a [LICENSE](LICENSE) fájlt.
