# State modelling

Source: `ui/LauncherViewModel.kt`, `data/AppSettings.kt`, `data/SettingsRepository.kt`.

## Two state stores, one rule

| Store | Lifetime | Contains |
| --- | --- | --- |
| `LauncherUiState` | process | loading, apps, filter, focus, overlay visibility |
| `AppSettings` | persisted | favorites, shelf, hidden, recents, theme, sound |

A field belongs to exactly one. If you find yourself mirroring a value in both, one of them is wrong.

## Classification test

Ask: **"If the process is killed right now, should this survive?"**

- Yes → `AppSettings` + `SettingsRepository` + DataStore key.
- No → `LauncherUiState` + setter on `LauncherViewModel`.

| Field | Store | Why |
| --- | --- | --- |
| selected tab | ephemeral | reopening on "Jogos" is fine |
| search text | ephemeral | transient |
| focused package | ephemeral | focus is positional |
| overlay open | ephemeral | UI, not data |
| favorites | durable | user intent |
| shelf additions | durable | user intent |
| hidden apps | durable | user intent |
| recents | durable | history |
| theme | durable | preference |
| sound toggle | durable | preference |

## Adding durable state

Four coordinated edits, no more:

```kotlin
// 1. AppSettings
data class AppSettings(
    // ...
    val meuCampo: Boolean = false
)

// 2. DataStore key
private object Keys {
    val MEU_CAMPO = booleanPreferencesKey("meu_campo")
}

// 3. Read in the flow
val settings = store.data.catch { emit(emptyPreferences()) }.map { prefs ->
    AppSettings(
        // ...
        meuCampo = prefs[Keys.MEU_CAMPO] ?: false   // always a default
    )
}

// 4. Write
suspend fun setMeuCampo(value: Boolean) {
    store.edit { it[Keys.MEU_CAMPO] = value }
}
```

Then expose it through `LauncherViewModel`. The UI reads `state.settings.meuCampo` — it never touches `DataStore`.

**Always default on read.** A missing key must never crash or produce null.

## Adding ephemeral state

Two edits:

```kotlin
data class LauncherUiState(
    // ...
    val meuPainelVisible: Boolean = false
)

fun setMeuPainelVisible(visible: Boolean) {
    _state.value = _state.value.copy(meuPainelVisible = visible)
}
```

Use `copy` — never mutate in place. `StateFlow` emits on reference change; mutating a field of the same object emits nothing.

## The derived-state rule

Do not store what can be computed. The shelf is derived, never persisted:

```kotlin
fun shelfOf(state: LauncherUiState, filter: HomeFilter = state.filter): List<AppInfo> {
    val visible = state.apps.filterNot { it.packageName in state.settings.hidden }
    val shelf = visible.filter { it.isGame || it.packageName in state.settings.shelfAdded }
    return when (filter) {
        HomeFilter.GAMES -> shelf
        HomeFilter.FAVORITES -> shelf.filter { it.packageName in state.settings.favorites }
        HomeFilter.ALL -> visible
    }
}
```

Operation order matters and must not be rearranged: remove hidden → include games or manually added → apply tab filter.

Never reimplement this in a composable. Call `LauncherViewModel.shelfOf(state)`.

## Sound engine uses a separate entry point

Audio through this project's standard engine is invoked via `SoundEngine.play(cue)`. Any future audio engine must expose the same cue entry point so screens never instantiate players. Keep the cue enum stable:

```kotlin
enum class Cue { NAVIGATE, CONFIRM, BACK, OVERLAY_OPEN, OVERLAY_CLOSE }
```

Screens call `sound.play(SoundEngine.Cue.CONFIRM)`. No scheduling, decoding, or resource loading in a composable.

## Repository boundaries

| Layer | May know about | Must never know about |
| --- | --- | --- |
| composable | state data class, lambdas | `DataStore`, `PackageManager`, `AudioManager` |
| `LauncherViewModel` | repositories, `StateFlow` | Compose, `Context` UI concerns |
| `SettingsRepository` | `DataStore` | Compose, ViewModel |
| `AppRepository` | `PackageManager` | Compose, ViewModel |

A repository returning a Compose type (`Color`, `State`) is a layering violation.

## Race conditions to watch

| Race | Guard |
| --- | --- |
| `refreshApps` finishing after the user focused a card | keep `focusedPackage` if it still exists in the new list |
| settings emit arriving during app load | re-derive focus after both settle |
| launching an app while a filter change is in flight | resolve the package from `state.apps`, not from the focused list |

Pattern used in production:

```kotlin
val stillFocused = visible.any { it.packageName == current.focusedPackage }
_state.value = if (stillFocused) next
                 else next.copy(focusedPackage = visible.firstOrNull()?.packageName ?: installed.firstOrNull()?.packageName)
```
