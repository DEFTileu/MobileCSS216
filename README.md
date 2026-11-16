# 🧪 ExcuseLab

> *Every problem deserves a ridiculous excuse.*

ExcuseLab is a native Android app that generates funny, creative and increasingly absurd excuses for everyday situations: being late for class, missing homework, forgetting a birthday, and more. It runs **completely offline**. There's no backend, no account and no AI service. Every excuse is assembled on the device from hand-written templates.

<p>
  <img src="docs/screenshots/home.png" width="180" alt="Home screen">
  <img src="docs/screenshots/category.png" width="180" alt="Category configuration">
  <img src="docs/screenshots/generator.png" width="180" alt="Generated excuse">
  <img src="docs/screenshots/make_it_worse.png" width="180" alt="Make It Worse at maximum absurdity">
</p>
<p>
  <img src="docs/screenshots/favorites.png" width="180" alt="Favorites">
  <img src="docs/screenshots/history.png" width="180" alt="History">
  <img src="docs/screenshots/settings.png" width="180" alt="Settings">
  <img src="docs/screenshots/generator_dark.png" width="180" alt="Generator in dark theme">
</p>

## Features

- **8 situations**: late for class, missing homework, late for work, forgot a birthday, missed a meeting, didn't reply, task not done, and a general emergency excuse.
- **4 tones**: Professional, Casual, Dramatic, Completely ridiculous. Each tone wraps the excuse in its own voice; "Completely ridiculous" also adds absurd side notes.
- **5 absurdity levels**, from *Almost believable* to *Absolute nonsense*. Each level has its own hand-written excuses per situation.
- **Make It Worse**: raises absurdity by one level and regenerates. Past level 5 it keeps escalating by adding extra twists ("Three helicopters were involved at some point.").
- **No immediate repeats**: "Again" never returns the excuse you are looking at when another one exists.
- **Surprise me**: random situation using your last tone and absurdity.
- **Copy** to clipboard and **share** through the Android Sharesheet.
- **Favorites** and **history** stored in Room. Both survive restarts; clearing history keeps favorites, and removing a favorite can be undone from the snackbar.
- **History** grouped by day, with a detail screen for every excuse.
- **Settings**: Light / Dark / System theme (stored in DataStore), clear all data with confirmation, and About with the app version.
- Animated results (bouncy slide-in, shake on Make It Worse, rubber-stamp absurdity label), screen transitions, press feedback on buttons, edge-to-edge layout, dark mode, and TalkBack labels.

## Screens

| Screen | What it does | Route |
|---|---|---|
| Home | Branding, "Surprise me" hero, latest excuse preview, situation grid, links to favorites/history/settings | `home` |
| Category | Situation description, tone selector, absurdity slider, Generate button | `category/{categoryId}` |
| Generator | Animated excuse card, Again, Make It Worse, Save, Copy, Share | `generator/{categoryId}/{tone}/{absurdity}` |
| Favorites | Saved excuses with copy/share/remove and an empty state | `favorites` |
| History | Day-grouped history, favorite toggle, clear with confirmation, empty state | `history` |
| Excuse detail | Full excuse, metadata, actions, "New excuse for this" | `excuse/{excuseId}` |
| Settings | Theme, clear data, about/version | `settings` |

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.4 |
| UI | Jetpack Compose, Material Design 3 (Compose BOM 2026.09.00) |
| Architecture | MVVM: AndroidX ViewModel + `StateFlow` |
| Async | Kotlin Coroutines / Flow |
| Navigation | Navigation Compose 2.10 with typed route arguments |
| Persistence | Room 2.8 (excuses), DataStore Preferences 1.3 (settings) |
| Build | Gradle 9.6 (Kotlin DSL, version catalog), AGP 9.4.1, KSP |
| Tests | JUnit 4, kotlinx-coroutines-test, Compose UI test |
| SDK | minSdk 26, target/compileSdk 37 |

## Architecture

The app follows MVVM with a small domain layer. See [ARCHITECTURE.md](ARCHITECTURE.md) for details.

```
Compose screen ──events──▶ ViewModel ──▶ Repository ──▶ Room / DataStore
      ▲                       │
      └──── StateFlow<UiState>┘        ExcuseGenerator (pure Kotlin, no Android)
```

- **Composables** only render state and forward user actions.
- **ViewModels** own screen state (`StateFlow`), call repositories and the generator, and keep restorable state in `SavedStateHandle`.
- **Repositories** (interfaces in `domain/repository`, implementations in `data/repository`) hide Room and DataStore.
- **ExcuseGenerator** is plain Kotlin with an injectable `Random`, so it is fully unit-testable.
- **AppContainer** provides dependencies manually. The app is small enough that Hilt would add more code than it removes.

## Project structure

```
app/src/main/java/com/excuselab/app/
├── MainActivity.kt              # Edge-to-edge host, applies theme preference
├── ExcuseLabApplication.kt      # Creates AppContainer
├── di/                          # AppContainer, ViewModel factory
├── core/
│   ├── designsystem/            # Colors, typography, shapes, ExcuseLabTheme
│   ├── components/              # Reusable composables (buttons, cards, meter, dialogs…)
│   ├── navigation/              # Routes and NavHost
│   └── util/                    # Copy / share / relative time
├── domain/
│   ├── model/                   # Category, Tone, Absurdity, ExcuseRecord…
│   ├── generator/               # ExcuseGenerator, TemplateCatalog, DefaultTemplates
│   └── repository/              # Repository interfaces
├── data/
│   ├── local/                   # Room entity, DAO, database
│   └── repository/              # Room + DataStore implementations
└── feature/
    ├── home/  category/  generator/
    ├── favorites/  history/  settings/
app/src/test/                    # JVM unit tests (generator, repository, ViewModels)
app/src/androidTest/             # Compose UI navigation tests (emulator/device)
```

## Setup

1. Install **Android Studio** (2026.x or newer). Its bundled JDK (JBR 25) is enough.
2. Make sure the SDK has **Android API 37** platform and build-tools installed (SDK Manager).
3. Clone the repository and open the root folder in Android Studio. Gradle sync creates `local.properties` with your `sdk.dir`.

From the command line, point Gradle at a JDK 17+ (Android Studio's works):

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
```

## Build and run

```bash
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. To install on a running emulator or connected device:

```bash
./gradlew installDebug
```

Or press **Run ▶** in Android Studio.

## Testing

```bash
./gradlew testDebugUnitTest
```

43 JVM unit tests covering:

- **Generator**: category selection, tone frames, absurdity levels, no consecutive duplicates (including a deliberately stuck random source), Make It Worse, escalation past level 5, fallbacks, clamping, catalog extension, seeded determinism.
- **Repository**: history ordering, favorites, clearing history keeps favorites, orphan cleanup, clear all, undo of a removed favorite.
- **ViewModels**: generator state, instant display before the database write, restoration after process death, category argument and remembered settings, favorites, history grouping/clearing, home, settings.

Instrumented navigation tests (needs a running emulator or device):

```bash
./gradlew connectedDebugAndroidTest
```

Static analysis:

```bash
./gradlew lintDebug
```

## Demo walkthrough

1. Open the app and point out the home screen: branding, "Surprise me", and the situation grid.
2. Tap **Late for class**, choose **Dramatic**, set absurdity to **2**, and tap **Generate Excuse**.
3. Tap **Again** a few times: a new excuse every time, never the same one twice in a row.
4. Tap **Make it worse** repeatedly. The card shakes, the meter fills, and past level 5 the stamp reads "Beyond nonsense ×N".
5. Tap **Save**, **Copy** (snackbar confirms), and **Share** (Android Sharesheet).
6. Go back to Home: the **latest excuse** card and the favorites badge update.
7. Open **Favorites** and **History**, then open an excuse detail.
8. Force-close the app and reopen it: favorites and history are still there.
9. **Settings** → switch to **Dark** theme; try **Clear history** (History screen) and **Clear all saved data** (both ask for confirmation).

## Team

> Fill in the real group members before submitting.

| Name | Role / contribution |
|---|---|
| _Member 1 — TBD_ | |
| _Member 2 — TBD_ | |
| _Member 3 — TBD_ | |

## Known limitations

- Excuses are English only, and the UI strings are mostly in Kotlin rather than `strings.xml`, so localization would need a pass first.
- Template content is fixed at build time; there is no in-app template editor or import.
- The instrumented UI tests run against the real app database, so they share data with the debug app on the same device.
- Layout is tuned for phones; tablets use the same single-column screens (the home grid does adapt its column count).
