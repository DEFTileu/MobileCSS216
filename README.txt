ExcuseLab

ExcuseLab is an Android app that generates funny excuses for awkward
situations: being late for class, missing homework, forgetting a birthday
and more. Pick a situation, choose the tone and how absurd the excuse
should sound, then press Generate. Good results go to Favorites, every
result stays in History, and the text can be copied or shared.

The excuses are generated locally from templates, so the app works
offline. The only network request is the current temperature in Astana
from open-meteo.com, shown on the home screen.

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
- Current weather in Astana from the Open-Meteo REST API, with loading,
  success, empty, error and retry states.
- Light, dark and system theme, saved in DataStore.
- Confirmation before clearing history or all saved data.
- All saved excuses and preferences survive an app restart.

Tech stack
----------
Kotlin, Jetpack Compose and Material 3, MVVM with StateFlow,
Navigation Compose, Room, DataStore, Retrofit + kotlinx.serialization,
Kotlin Coroutines, KSP, JUnit and Compose UI tests.

Architecture
------------
Compose screen -> ViewModel -> Repository -> Room / DataStore / Retrofit
                                    |
                              StateFlow<UiState>

- feature/   seven screens and their ViewModels
- domain/    models, repository interfaces, pure Kotlin excuse generator
- data/      Room database, DataStore preferences, Open-Meteo repository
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

Week 13 defense
---------------
8. REST API
Open the home screen and find "Weather in Astana". OpenMeteoApi declares
the Retrofit endpoint, kotlinx.serialization converts the JSON into Kotlin
data classes, and OpenMeteoWeatherRepository returns the temperature to
HomeViewModel. The ViewModel exposes Loading, Ready, Empty and Error
through StateFlow. Turn the network off and relaunch the app to show the
error, then reconnect and tap Retry. The API returns weather data without
image URLs, so Coil is not required.

9. Local persistence
Generate an excuse and open History to show the new Room record. Mark it
as a favorite to show the update, then choose Dark in Settings. Close and
reopen the app and check that the favorite and the theme are still there.
Clear History to show that favorite records remain, then remove the
favorite to delete the record. ExcuseDao runs the Room queries and
DataStore saves the theme and the last generation settings separately.
