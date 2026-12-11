# Anti-patterns — reject on sight

Each row is a defect that must be fixed before merge, regardless of how good it looks.

## Visual

| ❌ Wrong | ✅ Right | Why |
| --- | --- | --- |
| `Color(0xFF2E7BF6)` in a component | `LocalConsolePalette.current.primary` | hex outside `Theme.kt` breaks theming |
| `Color.Blue`, `Color.Gray`, `Color.DarkGray` | semantic token | named colors ignore all four themes |
| `fontSize = 19.sp` inline | `ConsoleType.sectionTitle` | 19sp is a one-off; the scale is 11/14/14/15/17/42 |
| `Modifier.shadow(8.dp)` | glass + scrim + glow | shadow fights the flat console aesthetic |
| `RoundedCornerShape(999.dp)` on a panel | `26.dp` | radius must scale with area |
| Text directly on a photo | scrim + gradient first | legibility collapses on bright artwork |
| Emoji as an icon | `Icons.Rounded.*` | emoji render inconsistently across OEMs |
| Centering the hero vertically | `Spacer(Modifier.weight(1f))` above content | the title must sit on the carousel |
| Animating navigation at 300ms | `140ms` | controller feels laggy past 150ms |
| `spring(dampingRatio = 0.3f)` | `tween` | bounce reads as imprecision |
| Halo animating on every card | halo only when `focused` | kills the frame rate |
| Grey generic icon as fallback | omit the app from the list | a fake icon is a lie about the device |

## Interaction

| ❌ Wrong | ✅ Right | Why |
| --- | --- | --- |
| `Modifier.clickable { }` | `Modifier.consoleClickable` | `A` button stops working |
| `consoleClickable` on a scrim | `consoleScrim` | full-screen ripple looks broken |
| `requestFocus()` with no frame wait | `withFrameNanos { }` first | focus silently fails, controller dead |
| Focus shown only by ripple | border / halo / scale / fill | ripple is transient, focus is a state |
| Two overlays open at once | close the other first | stacked scrims multiply darkness |
| Sound played from a screen | `sound.play(Cue)` | bypasses the silent-mode and toggle checks |

## Data and state

| ❌ Wrong | ✅ Right | Why |
| --- | --- | --- |
| Hardcoded app list | `PackageManager` query | violates the zero-mocks invariant |
| `batteryPercent = 87` | `BatteryManager` | fake system state misleads the user |
| `var apps by remember { mutableStateOf(...) }` for real data | ViewModel + repository | duplicate source of truth |
| Business logic in a composable | ViewModel / repository | untestable, unreusable |
| `LaunchedEffect` that blocks on I/O without a dispatcher | `Dispatchers.IO` / `Default` | main-thread jank |
| Persisting UI state in `AppSettings` | `LauncherUiState` | ephemeral state does not belong in storage |
| Persisting durable state in `remember` | `AppSettings` + DataStore | lost on process death |

## States

| ❌ Wrong | ✅ Right | Why |
| --- | --- | --- |
| Shimmer / skeleton loader | plain "Lendo aplicativos instalados" | `PackageManager` answers in milliseconds |
| Spinner over a list that is already empty | explicit empty state | a spinner over nothing is a lie |
| Empty state with no action | `EmptyShelf` with a real button | dead end |
| "Carregando..." that never resolves | fix the bug | a permanent loading state is a defect |

## Content

| ❌ Wrong | ✅ Right |
| --- | --- |
| "Que tal adicionar algo novo?" | "Nenhum jogo na estante" |
| "Wow!" / "Incrível!" | "Concluído" |
| `73%` with no context | `73%` on the battery row, or `3 / 15` for volume |
| Marketing copy in system UI | system voice, declarative |

## Review disposition

- **Visual or interaction defect** → blocking. Fix before merge.
- **Data or state defect** → blocking. It is an invariant violation.
- **Copy defect** → fix in the same commit; not worth a separate round.
- **Genuinely deferred work** → allowed only if stated explicitly in the PR/commit ("áudio pendente"), never presented as done.
