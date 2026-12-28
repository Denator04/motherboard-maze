# Labirynt na płycie głównej

[English](README.en.md) | **Polski**

Gra zręcznościowa na Androida napisana w Javie w ramach laboratorium 6 z **programowania aplikacji okienkowych**. Ekran przedstawia płytę główną laptopa widzianą z góry. Wychylając telefon, gracz toczy kulkę (ładunek elektryczny) od złącza zasilania **12V** do procesora **CPU**, omijając zagrożenia i zbierając bonusy.

![Java](https://img.shields.io/badge/Java-17-orange)
![Android](https://img.shields.io/badge/Android-minSdk%2024-3DDC84)
![Gradle](https://img.shields.io/badge/Gradle-9.3.1-02303A)
![JUnit](https://img.shields.io/badge/JUnit-4.13-25A162)

---

## Spis treści

- [Zasady gry](#zasady-gry)
- [Funkcje](#funkcje)
- [Architektura](#architektura)
- [Struktura projektu](#struktura-projektu)
- [Format plansz](#format-plansz)
- [Fizyka i pętla gry](#fizyka-i-pętla-gry)
- [Obsługa czujnika](#obsługa-czujnika)
- [Testy](#testy)
- [Uruchomienie](#uruchomienie)

---

## Zasady gry

| Element | Działanie |
|---|---|
| Złącze **12V** | punkt startowy kulki |
| **CPU** | cel poziomu |
| Otwór w laminacie | zwarcie, utrata życia |
| Przegrzana strefa wokół **GPU** | silnie spowalnia kulkę |
| Kropla kawy | ślisko: słabe sterowanie i brak tarcia |
| Wirus | porusza się po planszy, kontakt odbiera życie |
| Kondensator | +10 punktów |
| Radiator | 8 sekund odporności na przegrzanie |
| Pasta termoprzewodząca | +1 życie (maksymalnie 5) |

- Gracz zaczyna z 3 życiami, a po utracie życia wraca na start z 1,5 s ochrony.
- Każdy poziom ma limit czasu. Co 15 sekund pojawia się nowy wirus, a strefa wokół GPU rośnie.
- Za ukończenie poziomu gracz otrzymuje 100 punktów oraz 5 punktów za każdą pozostałą sekundę i 20 za każde pozostałe życie.
- Dla każdego poziomu zapisywany jest najlepszy czas i najlepszy wynik.

**Poziomy**

| Plansza | Limit czasu | Wirusy na starcie |
|---|---:|---:|
| Płyta 2008 – Socket 775 | 90 s | 0 |
| Płyta 2015 – Socket 1151 | 80 s | 1 |
| Płyta 2024 – Socket AM5 | 75 s | 2 |

Kolejne płyty są coraz ciaśniejsze, mają mniej czasu i więcej przeciwników.

---

## Funkcje

- sterowanie wychyleniem telefonu (`TYPE_GRAVITY`, z akcelerometrem jako zapasem), kalibracja poziomu jednym przyciskiem,
- sterowanie zapasowe na emulatorze: strzałki klawiatury lub przytrzymanie palca na ekranie,
- własny widok `View` rysowany na `Canvas` z paskiem HUD (czas, życia, punkty, wirusy, czas do zmiany warunków, odporność),
- fizyka z bezwładnością, tłumieniem i odbiciami od ścian,
- plansze wczytywane z plików tekstowych w `assets/`,
- rekordy przechowywane w `SharedPreferences`,
- ekran wyboru płyty z rekordami, menu z zasadami gry i zerowaniem rekordów,
- automatyczna pauza po wyjściu z aplikacji, zachowanie stanu przy zmianie konfiguracji,
- ekran końca poziomu z wynikiem, oznaczeniem rekordu i przejściem do następnej płyty,
- lekka wibracja przy mocnym uderzeniu w ścianę.

---

## Architektura

Logika gry jest całkowicie oddzielona od Androida, dzięki czemu można ją testować na zwykłej JVM bez emulatora.

| Pakiet | Zawartość |
|---|---|
| `game` | czysta Java bez importów `android.*`: kształty, obiekty gry, kolizje, parser plansz, stan i pętla gry, stałe reguł, filtr czujnika, logika rekordów |
| `data` | adaptery Androida: odczyt plansz z `assets/` (`AssetLevelRepository`) i magazyn klucz–wartość na `SharedPreferences` (`PrefsKeyValueStore`) |
| `ui` | aktywności i widok: `MainActivity`, `GameActivity`, `GameView`, `BoardRenderer` |

Najważniejsze klasy:

- `GameWorld` – stan gry i jeden krok pętli `update(dt, tiltX, tiltY)`,
- `Collisions` – kolizje okrąg–prostokąt i okrąg–brzeg planszy z odbiciem,
- `LevelParser` – walidacja i wczytanie planszy, łączenie sąsiednich kratek ścian w większe prostokąty,
- `TiltFilter` – przeliczenie odczytu czujnika na wychylenie w układzie ekranu,
- `ScoreBook` i `KeyValueStore` – rekordy niezależne od sposobu przechowywania,
- `GameRules` – wszystkie stałe gry w jednym miejscu.

Projekt nie korzysta z bibliotek AndroidX, a jedyną zależnością testową jest JUnit 4.

---

## Struktura projektu

```
.
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── gradlew, gradlew.bat
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── assets/levels/          level1.txt, level2.txt, level3.txt
        │   ├── res/                    layouty, menu, napisy, motywy, ikona
        │   └── java/pl/okienkowe/lab6/
        │       ├── game/
        │       ├── data/
        │       └── ui/
        └── test/java/pl/okienkowe/lab6/game/
```

---

## Format plansz

Plik planszy składa się z nagłówka `klucz=wartość` oraz siatki 12 × 20 znaków:

```
name=Płyta 2008 – Socket 775
time=90
viruses=0
############
#S.........#
#..##..##..#
...
```

| Znak | Znaczenie |
|---|---|
| `#` | element na płycie (ściana) |
| `.` | wolne pole |
| `S` | start (złącze zasilania) |
| `C` | cel (procesor) |
| `G` | układ graficzny z przegrzaną strefą |
| `O` | otwór w laminacie |
| `K` | kropla kawy |
| `V` | miejsce pojawiania się wirusów |
| `c` / `R` / `P` | kondensator / radiator / pasta termoprzewodząca |

Parser sprawdza równą długość wierszy, znane znaki, dokładnie jeden start, istnienie celu i poprawność nagłówka. Błąd jest zgłaszany jako `LevelFormatException` z numerem wiersza. Nowy poziom dodaje się, umieszczając kolejny plik w `assets/levels/`.

---

## Fizyka i pętla gry

W każdej klatce `GameView` oblicza czas od poprzedniej klatki, wywołuje `GameWorld.update`, rysuje planszę przez `BoardRenderer` i zleca kolejną klatkę przez `postInvalidateOnAnimation()`.

- krok czasu jest ograniczony do 0,05 s, aby po pauzie kulka nie przeskakiwała,
- ruch jest dzielony na pod-kroki tak, by kulka w jednym kroku przesunęła się o co najwyżej pół promienia, co zapobiega przenikaniu przez cienkie ściany,
- w każdym pod-kroku: `v += a·Δt`, tłumienie, ograniczenie prędkości, `x += v·Δt`, rozwiązanie kolizji,
- kolizja okrąg–prostokąt wyznacza najbliższy punkt prostokąta, wypycha kulkę i odbija prędkość wzorem `v = v − (1 + e)(v·n)n` ze współczynnikiem odbicia `e = 0,45`,
- przegrzana strefa i kawa zmieniają przyspieszenie oraz tarcie podłoża.

---

## Obsługa czujnika

- `GameActivity` rejestruje czujnik w `onResume` i wyrejestrowuje go w `onPause`, więc czujnik nie działa w tle,
- `TiltFilter` uwzględnia obrót ekranu, stosuje filtr dolnoprzepustowy (α = 0,2) usuwający drgania ręki i martwą strefę, dzięki której leżący telefon nie porusza kulką,
- kalibracja zapamiętuje bieżące nachylenie jako położenie zerowe.

---

## Testy

62 testy jednostkowe JUnit 4 logiki gry, uruchamiane na zwykłej JVM bez emulatora:

| Klasa testowa | Zakres |
|---|---|
| `BallTest` | przyspieszanie, tłumienie, ograniczenie prędkości |
| `CollisionsTest` | kolizje z prostokątami i brzegiem planszy, odbicia |
| `GameWorldTest` | zasady gry: zagrożenia, bonusy, timery, wygrana i przegrana, punktacja |
| `LevelParserTest` | poprawne i błędne pliki plansz |
| `LevelAssetsTest` | prawdziwe plansze: osiągalność celu (BFS) i rosnąca trudność poziomów |
| `ScoreBookTest` | zapis i porównywanie rekordów |
| `TiltFilterTest` | przeliczanie osi, filtr, martwa strefa, kalibracja |

```bash
./gradlew testDebugUnitTest
```

Raport: `app/build/reports/tests/`.

---

## Uruchomienie

**Wymagania**: Android Studio z Android SDK 36, JDK 17.

1. W Android Studio wybierz **File → Open** i wskaż katalog projektu.
2. Studio pobierze Gradle i wtyczkę Androida, a w razie potrzeby zaproponuje instalację brakującego SDK.
3. Uruchom aplikację na telefonie (zalecane) lub emulatorze.

Z wiersza poleceń (wymaga `local.properties` z `sdk.dir`):

```bash
./gradlew assembleDebug     # APK w app/build/outputs/apk/debug/
./gradlew installDebug      # instalacja na podłączonym urządzeniu
```

**Sterowanie**

- **telefon**: trzymaj urządzenie prawie poziomo, ekranem do góry; przycisk **Kalibruj** ustawia bieżące nachylenie jako poziom,
- **emulator**: *Extended controls → Virtual sensors → Device Pose*, strzałki na klawiaturze lub przytrzymanie kursora na ekranie (kulka toczy się w stronę palca).
