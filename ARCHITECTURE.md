# ExcuseLab architecture

ExcuseLab uses MVVM with a thin domain layer. Each layer has one job and depends only on the layer below it.

```
┌────────────── UI (feature/*, core/components) ──────────────┐
│  Composables: render UiState, send events, no business logic│
└───────────────▲────────────────────────────┬────────────────┘
       StateFlow│                            │ method calls
┌───────────────┴──── ViewModels (feature/*) ▼────────────────┐
│  Hold screen state, call generator + repositories,          │
│  keep restorable state in SavedStateHandle                  │
└───────────────┬──────────────────────────┬──────────────────┘
                ▼                          ▼
   ExcuseGenerator (domain)        Repository interfaces (domain)
   pure Kotlin, injectable Random         │
                                          ▼
                         Implementations (data/repository)
                         Room (excuses) · DataStore (settings)
```

## UI layer

- Each screen lives in `feature/<name>/` as a `XxxScreen` composable plus its `XxxViewModel`.
- Screens collect `viewModel.uiState` with `collectAsStateWithLifecycle()` and pass lambdas down. They never touch Room, DataStore or the generator directly.
- Shared building blocks live in `core/components`: `PrimaryActionButton`, `TonalActionButton`, `CategoryCard`, `CategoryBadge`, `AbsurdityMeter`, `ExcuseListItem`, `EmptyState`, `ConfirmDialog`, `ExcuseLabTopBar` and the `pressScale` modifier.
- Theming is in `core/designsystem`: a Material 3 color scheme for light and dark, bold typography, rounded shapes, and per-category accent colors exposed through `ExcuseLabTheme.accent(index)`.
- Platform side effects (clipboard, Sharesheet) are in `core/util/ExcuseActions` and are triggered from the UI, because they need an Android `Context`.

## ViewModel layer

| ViewModel | State | Responsibilities |
|---|---|---|
| `HomeViewModel` | `HomeUiState` | Latest excuse, favorite count, remembered tone/absurdity, random "Surprise me" category |
| `CategoryViewModel` | `CategoryUiState` | Reads `categoryId`, loads remembered settings, saves the selection, builds the generator route |
| `GeneratorViewModel` | `GeneratorUiState` | Generates, regenerates, Make It Worse, favorite toggle; saves every excuse to history |
| `FavoritesViewModel` | `FavoritesUiState` | Favorites list, remove |
| `HistoryViewModel` | `HistoryUiState` | Day-grouped history, favorite toggle, clear history |
| `ExcuseDetailViewModel` | `ExcuseDetailUiState` | Loads one excuse by `excuseId`, favorite toggle |
| `SettingsViewModel` | `ThemeMode` | Theme preference, clear all data |

Every ViewModel exposes a single `StateFlow`. `GeneratorViewModel` keeps the current excuse id, the current absurdity and the escalation count in `SavedStateHandle`. After process death the same excuse comes back instead of a new one being generated (this is covered by a unit test). ViewModels are built by `di/AppViewModelProvider`, which pulls dependencies from `AppContainer`.

## Domain layer

- `domain/model`: `Category` and the `Categories` registry, `Tone`, `Absurdity`, `ExcuseRecord`, `GeneratedExcuse`, `ExcuseRequest`, `ThemeMode`.
- `domain/generator`:
  - `TemplateCatalog` stores **cores** (what happened, per situation and absurdity level) and **tone frames** (patterns such as `"Brace yourself. {core} I have not been the same since."`), plus garnishes for the ridiculous tone and escalations for Make It Worse past the maximum. Catalogs combine with `+`, so new content never requires engine changes.
  - `ExcuseGenerator` picks a core for the requested situation and level (falling back to the nearest level, then to the emergency situation), wraps it in a frame for the tone, and re-rolls, or scans deterministically, to avoid repeating the previous text. `makeItWorse` raises the level, and once at level 5 appends an escalation.
  - `DefaultTemplates` holds the built-in content: 8 situations × 5 levels × 2 cores, 4 frames per tone.
- `domain/repository`: `ExcuseRepository` and `PreferencesRepository` interfaces.

## Persistence

- **Room** (`data/local`): a single `excuses` table with `is_favorite` and `in_history` flags.
  - Generating inserts a row with `in_history = 1`.
  - Saving or removing a favorite flips `is_favorite`.
  - Clearing history sets `in_history = 0` for all rows. Any row that is neither in history nor a favorite is deleted (in a `@Transaction`), so favorites outlive a history clear.
  - Clearing all data deletes every row.
- **DataStore Preferences** (`DataStorePreferencesRepository`): theme mode and the last tone/absurdity used. Read errors fall back to defaults.
- Backups and device transfer are disabled (`backup_rules.xml`, `data_extraction_rules.xml`) to match the "stays on your phone" promise.

## Navigation

- String routes are declared in `core/navigation/Destinations.kt`, and the graph is in `ExcuseLabNavHost.kt`.
- Arguments: `category/{categoryId}`, `generator/{categoryId}/{tone}/{absurdity}`, `excuse/{excuseId}` (typed as `String`, `Int` and `Long`). ViewModels read them through `SavedStateHandle`.
- Back navigation uses `popBackStack()`, guarded against double taps while a screen is leaving. "Make an excuse" from an empty favorites/history state pops back to `home` instead of stacking a new one.
- Horizontal slide-and-fade transitions are configured once on the `NavHost`.

## Extending the app

- **New situation**: add a `Category` to `Categories.all` and a `situation("id") { level(1, …) … }` block to `DefaultTemplates`.
- **New tone**: add an enum entry to `Tone` and its `ToneFrame`s. The generator test `everyToneHasFrames` will fail if you forget the frames.
- **New screen**: add a route in `Destinations`, a `composable` in the NavHost, and an initializer in `AppViewModelProvider`.
