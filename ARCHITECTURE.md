# Architecture

ExcuseLab uses MVVM in one Android app module. Presentation is intentionally small: standard Material components, system typography, no custom press or screen-transition effects.

## Flow of data

1. A Compose screen collects its ViewModel's StateFlow with `collectAsStateWithLifecycle()`.
2. User interactions call ViewModel methods.
3. ViewModels call repository interfaces or the pure Kotlin excuse generator.
4. Room and DataStore implementations persist records and preferences.
5. Updated flows cause Compose to render the new state.

Dependencies are created in `AppContainer` and supplied through `AppViewModelProvider`. No dependency injection framework is needed for this app.

## Screen responsibilities

| Screen | ViewModel responsibility |
|---|---|
| Home | Observe latest excuse, favorite count and last generation settings |
| Category | Hold tone and absurdity selection; build a generator route |
| Generator | Generate, increase absurdity, store results, toggle favorite and report save errors |
| Favorites | Observe favorites, remove and restore a removed record |
| History | Group records by date, toggle favorite and clear history |
| Excuse detail | Observe a record by its navigation ID |
| Settings | Change theme and clear records/preferences |

Generator and category state that must survive recreation uses `SavedStateHandle`. A restored generator loads its existing record instead of generating again. A newly generated result is shown while Room saves it; the favorite action is enabled only after persistence. Save failures are exposed in the UI state, and coroutine cancellation is rethrown.

## Persistence

Room stores excuses with `is_favorite` and `in_history` flags. Clearing history hides records from history and deletes only records that are not favorites. Removing a favorite can be undone using the original record ID. DataStore stores theme, last tone and last absurdity.

## Navigation

`Destinations.kt` defines string routes. `ExcuseLabNavHost.kt` declares category, tone, absurdity and excuse ID arguments with `NavType`. ViewModels read them from `SavedStateHandle`. Back uses `popBackStack()` and empty-list actions return to the existing home destination.

## Tests

JVM tests cover the generator, repository behavior and ViewModels using test dispatchers and an in-memory DAO. They do not substitute for a real Room/device check. Instrumented Compose tests exercise category/tone arguments, back navigation and opening settings/history; the app database should be cleared before running them on a dedicated test emulator.
