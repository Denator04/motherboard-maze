# Motherboard Maze

**English** | [Polski](README.md)

An Android arcade game written in Java for lab 6 of the **desktop application programming** course. The screen shows a laptop motherboard seen from above. By tilting the phone, the player rolls a ball (an electric charge) from the **12V** power connector to the **CPU**, avoiding hazards and collecting bonuses.

![Java](https://img.shields.io/badge/Java-17-orange)
![Android](https://img.shields.io/badge/Android-minSdk%2024-3DDC84)
![Gradle](https://img.shields.io/badge/Gradle-9.3.1-02303A)
![JUnit](https://img.shields.io/badge/JUnit-4.13-25A162)

---

## Table of contents

- [Game rules](#game-rules)
- [Features](#features)
- [Architecture](#architecture)
- [Project structure](#project-structure)
- [Level format](#level-format)
- [Physics and game loop](#physics-and-game-loop)
- [Sensor handling](#sensor-handling)
- [Tests](#tests)
- [Running the app](#running-the-app)

---

## Game rules

| Element | Effect |
|---|---|
| **12V** connector | ball starting point |
| **CPU** | level goal |
| Hole in the laminate | short circuit, lose a life |
| Overheated zone around the **GPU** | strongly slows the ball |
| Coffee spill | slippery: weak control and no friction |
| Virus | moves around the board, contact costs a life |
| Capacitor | +10 points |
| Heatsink | 8 seconds of overheating immunity |
| Thermal paste | +1 life (up to 5) |

- The player starts with 3 lives and returns to the start with 1.5 s of protection after losing one.
- Each level has a time limit. Every 15 seconds a new virus appears and the GPU zone grows.
- Finishing a level gives 100 points, plus 5 points per remaining second and 20 per remaining life.
- The best time and best score are saved for each level.

**Levels**

| Board | Time limit | Starting viruses |
|---|---:|---:|
| Płyta 2008 – Socket 775 | 90 s | 0 |
| Płyta 2015 – Socket 1151 | 80 s | 1 |
| Płyta 2024 – Socket AM5 | 75 s | 2 |

Each board is tighter, with less time and more enemies.

The user interface and level names are in Polish.

---

## Features

- tilt control (`TYPE_GRAVITY`, falling back to the accelerometer), one-tap level calibration,
- fallback control on the emulator: keyboard arrows or holding a finger on the screen,
- custom `View` drawn on a `Canvas` with a HUD bar (time, lives, score, viruses, time to next change, immunity),
- physics with inertia, damping and wall bounces,
- levels loaded from text files in `assets/`,
- high scores stored in `SharedPreferences`,
- board selection screen with records, menu with game rules and record reset,
- automatic pause when leaving the app, state preserved across configuration changes,
- end-of-level screen with score, record marker and a jump to the next board,
- light vibration on hard wall hits.

---

## Architecture

The game logic is fully separated from Android, so it can be tested on a plain JVM without an emulator.

| Package | Contents |
|---|---|
| `game` | plain Java with no `android.*` imports: shapes, game objects, collisions, level parser, game state and loop, rule constants, sensor filter, record logic |
| `data` | Android adapters: reading levels from `assets/` (`AssetLevelRepository`) and a key–value store on `SharedPreferences` (`PrefsKeyValueStore`) |
| `ui` | activities and view: `MainActivity`, `GameActivity`, `GameView`, `BoardRenderer` |

Key classes:

- `GameWorld` – game state and a single loop step `update(dt, tiltX, tiltY)`,
- `Collisions` – circle–rectangle and circle–board-edge collisions with bounce,
- `LevelParser` – level validation and loading, merging adjacent wall cells into larger rectangles,
- `TiltFilter` – converts sensor readings into tilt in screen coordinates,
- `ScoreBook` and `KeyValueStore` – records independent of the storage mechanism,
- `GameRules` – all game constants in one place.

The project uses no AndroidX libraries; the only test dependency is JUnit 4.

---

## Project structure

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
        │   ├── res/                    layouts, menu, strings, themes, icon
        │   └── java/pl/okienkowe/lab6/
        │       ├── game/
        │       ├── data/
        │       └── ui/
        └── test/java/pl/okienkowe/lab6/game/
```

---

## Level format

A level file consists of a `key=value` header and a 12 × 20 character grid:

```
name=Płyta 2008 – Socket 775
time=90
viruses=0
############
#S.........#
#..##..##..#
...
```

| Character | Meaning |
|---|---|
| `#` | board component (wall) |
| `.` | free cell |
| `S` | start (power connector) |
| `C` | goal (processor) |
| `G` | graphics chip with an overheated zone |
| `O` | hole in the laminate |
| `K` | coffee spill |
| `V` | virus spawn point |
| `c` / `R` / `P` | capacitor / heatsink / thermal paste |

The parser checks equal row lengths, known characters, exactly one start, the presence of a goal and a valid header. Errors are reported as `LevelFormatException` with the line number. A new level is added by placing another file in `assets/levels/`.

---

## Physics and game loop

On every frame `GameView` computes the time since the previous frame, calls `GameWorld.update`, draws the board with `BoardRenderer` and requests the next frame with `postInvalidateOnAnimation()`.

- the time step is capped at 0.05 s so the ball does not jump after a pause,
- movement is split into sub-steps so that the ball moves at most half its radius per step, preventing tunneling through thin walls,
- in each sub-step: `v += a·Δt`, damping, speed limit, `x += v·Δt`, collision resolution,
- circle–rectangle collision finds the closest point of the rectangle, pushes the ball out and reflects the velocity with `v = v − (1 + e)(v·n)n` using a restitution of `e = 0.45`,
- the overheated zone and coffee spill change acceleration and surface friction.

---

## Sensor handling

- `GameActivity` registers the sensor in `onResume` and unregisters it in `onPause`, so the sensor never runs in the background,
- `TiltFilter` accounts for screen rotation, applies a low-pass filter (α = 0.2) to remove hand jitter and a dead zone so a phone lying flat does not move the ball,
- calibration stores the current tilt as the zero position.

---

## Tests

62 JUnit 4 unit tests of the game logic, running on a plain JVM without an emulator:

| Test class | Scope |
|---|---|
| `BallTest` | acceleration, damping, speed limit |
| `CollisionsTest` | collisions with rectangles and board edges, bounces |
| `GameWorldTest` | game rules: hazards, bonuses, timers, win and loss, scoring |
| `LevelParserTest` | valid and invalid level files |
| `LevelAssetsTest` | real levels: goal reachability (BFS) and increasing difficulty |
| `ScoreBookTest` | saving and comparing records |
| `TiltFilterTest` | axis mapping, filter, dead zone, calibration |

```bash
./gradlew testDebugUnitTest
```

Report: `app/build/reports/tests/`.

---

## Running the app

**Requirements**: Android Studio with Android SDK 36, JDK 17.

1. In Android Studio choose **File → Open** and select the project directory.
2. Studio downloads Gradle and the Android plugin and offers to install any missing SDK packages.
3. Run the app on a phone (recommended) or an emulator.

From the command line (requires `local.properties` with `sdk.dir`):

```bash
./gradlew assembleDebug     # APK in app/build/outputs/apk/debug/
./gradlew installDebug      # install on a connected device
```

**Controls**

- **phone**: hold the device almost flat, screen up; the **Kalibruj** (Calibrate) button sets the current tilt as level,
- **emulator**: *Extended controls → Virtual sensors → Device Pose*, keyboard arrows, or holding the cursor on the screen (the ball rolls toward the finger).
