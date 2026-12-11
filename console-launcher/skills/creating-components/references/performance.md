# Performance — holding 60/120 FPS

Source: `ui/HomeScreen.kt`, `ui/components/AppIcon.kt`, `ui/ColorExtractor.kt`.

The carousel must stay smooth while a backdrop crossfades and a halo pulses. These rules are not optional optimizations — they are what makes the target frame rate achievable.

## 1. Bitmap allocation

`Bitmap.asImageBitmap()` allocates. In a composable body it runs on every recomposition.

```kotlin
// correct
val image = remember(app.icon) { app.icon.asImageBitmap() }
Image(bitmap = image, ...)

// wrong — new wrapper on every recomposition
Image(bitmap = app.icon.asImageBitmap(), ...)
```

`AppInfo` already holds a `Bitmap`, so the underlying pixels are shared. Only the wrapper churns — but that is enough to cause measurable jank at 120 FPS.

## 2. Stable list keys

```kotlin
itemsIndexed(apps, key = { _, item -> item.packageName }) { index, app -> ... }
```

Without `key`, Compose recycles by index. When the filter changes and the list reorders, focus attaches to the wrong card and images reload. `packageName` is stable and unique.

## 3. No I/O in composition

| Work | Where it belongs |
| --- | --- |
| `PackageManager` query | `viewModelScope` + `Dispatchers.IO` |
| `Palette` extraction | `LaunchedEffect` + `Dispatchers.Default` |
| `DataStore` read | Flow in the repository |
| `ConnectedManager` / `BatteryManager` read | `SystemController`, event-driven |

Composition runs on the main thread and can run many times per second. A single `PackageManager` call per recomposition freezes the UI.

`ColorExtractor` is already dispatcher-safe:

```kotlin
suspend fun accentFrom(bitmap: Bitmap): Color? = withContext(Dispatchers.Default) { ... }
```

Called correctly:

```kotlin
var accent by remember(app.packageName) { mutableStateOf<Color?>(null) }
LaunchedEffect(app.packageName) { accent = ColorExtractor.accentFrom(app.icon) }
```

Keying the `remember` by `packageName` clears the previous color immediately when focus moves, so the backdrop never shows the old accent over the new app.

## 4. Animation cost

| Animation | Cost | Rule |
| --- | --- | --- |
| `animateFloatAsState` on `scale` | cheap, GPU layer | fine on many items |
| Sweep gradient halo | moderate | **focused item only** |
| `infiniteRepeatable` | continuous recomposition | only on focus/status |
| `Crossfade` on full-screen backdrop | one at a time | never nest |
| Animated `Modifier.size` | relayout each frame | banned |

Never give every card a pulsing halo "for consistency". One focused card, one halo.

## 5. Layout cost

- Prefer `Modifier.graphicsLayer { scaleX/scaleY }` or `Modifier.scale` over changing size.
- A `.border()` on a focused item is fine; a `.shadow()` is not — it forces a render node.
- Avoid `Modifier.background()` with a gradient on every list item; reserve gradients for chrome and the focused item.

## 6. List strategy

| List | Container | Why |
| --- | --- | --- |
| Carousel (horizontal, ~5 visible) | `LazyRow` | only visible items compose |
| Library grid | `LazyVerticalGrid(Adaptive(108.dp))` | adaptive columns |
| Recents (≤5) | `LazyColumn` | fine |
| Shelf manager (all apps) | `LazyColumn` | may be hundreds of rows |

Never use `Column` + `forEach` for a list that can exceed one screen.

## 7. Measuring

There is no profiler in this environment. Treat these as the checks available:

```bash
# 1. No I/O inside composables
grep -rn "packageManager\|DataStore\|\.generate()" app/src/main/java --include=*.kt | grep -v "Repository\|LaunchedEffect"

# 2. Every asImageBitmap is remembered
grep -rn "asImageBitmap()" app/src/main/java --include=*.kt

# 3. Every list has a key
grep -rn "items(\|itemsIndexed(" app/src/main/java --include=*.kt

# 4. No shadow
grep -rn "\.shadow(" app/src/main/java
```

On a device, use `adb shell dumpsys gfxinfo <package>` (frame timings) and Layout Inspector for recomposition counts.

## 8. Recomposition hygiene

- Read `LocalConsolePalette.current` once per composable, at the top.
- Pass primitives (`String`, `Boolean`, `Float`) down rather than whole state objects when only one field is needed.
- Hoist lambdas out of list item bodies when they capture nothing item-specific... but do not over-engineer: a lambda capturing `app.packageName` is fine.
- Avoid `state.value` reads inside composition — collect once with `collectAsStateWithLifecycle()`.

```kotlin
// correct — single collection at the screen boundary
val state by viewModel.state.collectAsStateWithLifecycle()

// wrong — recomposition storm, and unsafe across lifecycle
val state = viewModel.state.value
```

## 9. Budget summary

| Metric | Target |
| --- | --- |
| Carousel scroll | 60 FPS minimum, 120 FPS on capable panels |
| Focus transition | ≤ 150ms perceived |
| Backdrop crossfade | 420ms, no dropped frames |
| Cold start to first frame | under 1s (icons load from `PackageManager`) |
| Simultaneous halo animations | 1 |

## 10. When it still stutters

Check in this order:

1. A `remember` is missing on a bitmap or a derived list.
2. A list lost its `key`.
3. An I/O call slipped into composition.
4. A halo or pulse is running on more than one item.
5. A `.shadow()` was added.
6. `AppRepository.loadInstalledApps()` is being called from `onResume` too often — it is `suspend` and off-main, but re-querying on every resume of a large device is still measurable work.
