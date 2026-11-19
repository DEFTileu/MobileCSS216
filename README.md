# ExcuseLab

An offline Android app that generates funny excuses. Choose a situation, tone and absurdity level, then generate a result. Save useful results to favorites or return to them in history.

## Team

- Tileuzhan Sairanbek — [DEFTileu](https://github.com/DEFTileu)
- Alpamys Naukan — [Alpam-tech](https://github.com/Alpam-tech)
- Nurdaulet Berdikul — [nurberdikul](https://github.com/nurberdikul)

Git history records the actual authors of changes; this list describes team membership, not individual contribution counts.

## Features

- Eight situations, four tones and five absurdity levels.
- Generate again or increase absurdity with **Make it worse**.
- Copy and share text using Android's clipboard and share sheet.
- Persistent favorites and history, including undo when removing favorites.
- Light, dark and system theme.
- Confirmation before deleting history or all saved data.
- A visible error and retry option if the generator cannot save a result.

## Screenshots

<p>
  <img src="docs/screenshots/home.png" width="180" alt="Situation list">
  <img src="docs/screenshots/category.png" width="180" alt="Tone and absurdity settings">
  <img src="docs/screenshots/generator.png" width="180" alt="Generated excuse">
  <img src="docs/screenshots/generator_dark.png" width="180" alt="Generated excuse in dark mode">
</p>

## Verification

Verified on 19 November 2026: debug APK and instrumented test APK build, 44 JVM tests and two Compose navigation tests on an Android 15 emulator pass. Lint passes with two tool-version update notices. Screenshots above were captured from that emulator.

## Implementation

Kotlin and Jetpack Compose with standard Material 3 controls and system typography. The interface uses a blue primary color, small category color accents and simple scrolling layouts.

```text
Compose screen → ViewModel → Repository → Room / DataStore
                    ↓
              StateFlow<UiState>
```

- `feature/`: seven screens and their ViewModels.
- `domain/`: models, repository interfaces and a pure Kotlin template generator.
- `data/`: Room database and DataStore preferences.
- `core/`: theme, shared UI, navigation and Android copy/share helpers.
- `di/`: a small manual dependency container and ViewModel factory.

The generator uses local templates, not a network or AI service. Existing Navigation Compose, lifecycle, Room, DataStore and coroutine dependencies support the features that use them. The simpler UI adds no new libraries.

## Navigation

Home opens category settings, generator, favorites, history and settings. A history or favorite item opens its detail screen.

Arguments are declared with `NavType` and read using `SavedStateHandle`:

- `category/{categoryId}`
- `generator/{categoryId}/{tone}/{absurdity}`
- `excuse/{excuseId}`

The top app bar and Android Back return to the previous screen. Tone and absurdity choices survive recreation through `SavedStateHandle`.

## Build

Open the root folder in Android Studio. Install Android SDK 37 and let Gradle sync. Minimum supported Android version is API 26.

For a terminal build, set `JAVA_HOME` to Android Studio's bundled JDK and `ANDROID_HOME` to the installed SDK, then run:

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

Device navigation tests require an emulator or connected device:

```sh
./gradlew connectedDebugAndroidTest
```

## Defense walkthrough

1. Choose a situation, select a tone and adjust absurdity.
2. Generate an excuse, use Again and Make it worse.
3. Save to favorites, copy and share it.
4. Open history, then a detail screen; demonstrate Back.
5. Clear history and show that favorites remain.
6. Restart the app to demonstrate persistence and switch the theme.
7. Explain one screen's ViewModel, its StateFlow and repository calls.

The Week 12 assignment also requires each student to make at least ten meaningful commits and understand their own changes. That is a separate requirement from implementing the app.
