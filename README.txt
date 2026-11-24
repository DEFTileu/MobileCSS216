ExcuseLab

Offline Android app that makes up excuses. Pick a situation, a tone and how
absurd it should be, press generate. Good ones go to favorites, the rest
stay in history. Excuses come from local templates and work offline, the
only network call is the current temperature from open-meteo.com.

Team: Tileuzhan Sairanbek, Alpamys Naukan, Nurdaulet Berdikul

Stack: Kotlin, Jetpack Compose, Room, DataStore, Navigation Compose.
MVVM, screens observe a StateFlow from their ViewModel.

Run: open the folder in Android Studio, sync Gradle, run the app (min SDK 26).
Tests: ./gradlew testDebugUnitTest
