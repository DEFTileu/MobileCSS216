ExcuseLab

ExcuseLab is an Android app that generates funny excuses for awkward
situations: being late for class, missing homework, forgetting a birthday
and more. Pick a situation, choose the tone and how absurd the excuse
should sound, then press Generate. Good results go to Favorites, every
result stays in History, and the text can be copied or shared.

Repository: https://github.com/DEFTileu/MobileCSS216

Team
----
- Tileuzhan Sairanbek (DEFTileu)
- Alpamys Naukan (Alpam-tech)
- Nurdaulet Berdikul (nurberdikul)

Features
--------
- Eight situations and four tones: Professional, Casual, Dramatic and
  Completely ridiculous.
- Five absurdity levels, from "Almost believable" to "Absolute nonsense".
- Generate again and "Make it worse" to escalate the absurdity.
- Favorites and History, with undo when a favorite is removed.
- Copy an excuse to the clipboard or share it with the system share sheet.
- Light, dark and system theme.
- Confirmation before clearing history or all saved data.

Tech stack
----------
Kotlin, Jetpack Compose and Material 3, MVVM with StateFlow,
Navigation Compose, Kotlin Coroutines, JUnit and Compose UI tests.

Architecture
------------
Compose screen -> ViewModel -> Repository -> in-memory store
                                    |
                              StateFlow<UiState>

- feature/   seven screens and their ViewModels
- domain/    models, repository interfaces, pure Kotlin excuse generator
- data/      in-memory excuse and preferences repositories
- core/      theme, shared UI components, navigation, copy/share helpers
- di/        manual dependency container and ViewModel factory

Screens and navigation
----------------------
Home opens Category settings, Generator, Favorites, History and Settings.
History and Favorites items open the excuse detail screen. Arguments are
passed as path segments and read through SavedStateHandle:
category/{categoryId}, generator/{categoryId}/{tone}/{absurdity} and
excuse/{excuseId}.

Build and run
-------------
Open the project in Android Studio, sync Gradle and run the app on an
emulator or device (min SDK 26). From the command line:

  ./gradlew assembleDebug
  ./gradlew testDebugUnitTest
