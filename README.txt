ExcuseLab

Offline Android app that makes up excuses. Pick a situation, a tone and how
absurd it should be, press generate. Good ones go to favorites, the rest
stay in history. No internet needed, the texts come from local templates.

Team: Tileuzhan Sairanbek, Alpamys Naukan, Nurdaulet Berdikul

Stack: Kotlin, Jetpack Compose, Room, DataStore, Navigation Compose.
MVVM, screens observe a StateFlow from their ViewModel.

Run: open the folder in Android Studio, sync Gradle, run the app (min SDK 26).
Tests: ./gradlew testDebugUnitTest
