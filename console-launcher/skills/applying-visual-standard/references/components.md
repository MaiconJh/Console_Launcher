# Canonical components

Source: `ui/components/AppIcon.kt`, `ui/components/Chrome.kt`, `ui/components/Panels.kt`.

**Rule of 80%:** if an existing component covers 80% of your need, parametrize it. Two near-identical components are worse than one with a flag. Justify any new component in the commit body.

## Inventory

| File | Components |
| --- | --- |
| `AppIcon.kt` | `AppIcon`, `AppBackdrop`, `ShelfCard` |
| `Chrome.kt` | `TopBar`, `CommandBar` (private: `FilterTab`, `StatusIcon`, `BatteryIndicator`, `CommandChip`) |
| `Panels.kt` | `PanelHeader`, `GlassSurface`, `ActionRow`, `SliderRow`, `PanelDivider`, `PanelSectionLabel`, `EmptyShelf` |

## Component categories

| Category | Contract | Example |
| --- | --- | --- |
| Primitive | no state, no business logic, pixels + tokens only | `PanelDivider`, `AppIcon` |
| Composite | combines primitives, receives callbacks, no ViewModel | `ActionRow`, `SliderRow` |
| Chrome | fixed screen structure | `TopBar`, `CommandBar` |
| Domain | knows `AppInfo` / `SystemStatus` | `ShelfCard`, `AppBackdrop` |

**Absolute rule:** no component in `ui/components/` may reference `LauncherViewModel`. Components receive data and lambdas. This keeps them pure and reusable.

```kotlin
// correct
@Composable
fun ActionRow(label: String, value: String?, onClick: () -> Unit)

// wrong — couples the component to the state layer
@Composable
fun ActionRow(viewModel: LauncherViewModel)
```

## Canonical signature

```kotlin
@Composable
fun MeuComponente(
    dadoObrigatorio: String,        // 1. required data
    modifier: Modifier = Modifier,  // 2. modifier, always with default, always applied to root
    estadoVisual: Boolean = false,  // 3. visual flags with defaults
    onAcao: () -> Unit              // 4. callbacks last
) { }
```

Never reorder. Never omit `modifier`.

---

## GlassSurface

Floating panel container. Radius `26.dp`, glass fill, hairline border.

```kotlin
@Composable
fun GlassSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val palette = LocalConsolePalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(palette.surface.copy(alpha = 0.93f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(26.dp))
    ) { content() }
}
```

Use for: side panels, modal shells. Not for list items.

## PanelHeader

```kotlin
PanelHeader(title: String, subtitle: String?, onBack: () -> Unit)
```

`34.dp` circular back button, `sectionTitle` title, `micro` subtitle. Every panel starts with this.

## ActionRow

```kotlin
ActionRow(
    label: String,
    value: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: @Composable (() -> Unit)? = null
)
```

`13.dp` radius, `consoleClickable`, `body` label, `micro` value on the right, optional `18.dp` leading icon.

## SliderRow

```kotlin
SliderRow(
    label: String,
    valueLabel: String,
    fraction: Float,
    onValueChange: (Float) -> Unit
)
```

Label + `primarySoft` value, then a Material 3 `Slider` with `thumbColor = primarySoft`, `activeTrackColor = primary`, `inactiveTrackColor = surfaceElevated`.

## PanelSectionLabel / PanelDivider

```kotlin
PanelSectionLabel("Som")   // uppercase, micro, tracking 1.6sp, muted
PanelDivider()             // 1.dp white at 0.07 alpha
```

Group every block of settings with a section label. Separate blocks with a divider.

## EmptyShelf

```kotlin
EmptyShelf(
    title: String,
    message: String,
    actionLabel: String,
    onAction: () -> Unit
)
```

The only legal "empty state" component. It always offers a real action (usually opening the library). Never an illustration.

## AppIcon

```kotlin
AppIcon(app: AppInfo, size: Int, modifier: Modifier = Modifier, focused: Boolean = false, corner: Int = 20)
```

Renders the **real** `Bitmap` from `PackageManager`. Focus adds a `2.dp primarySoft` border. Sizes in use: 38 (rail), 42 (recents row), 58 (library grid), 62 (context header), 132 (shelf card).

## ShelfCard

```kotlin
ShelfCard(app: AppInfo, focused: Boolean, modifier: Modifier = Modifier, cardSize: Int = 132)
```

`AppIcon` + animated sweep halo when focused. Scale `1.0` focused / `0.9` otherwise at `140ms`.

## AppBackdrop

```kotlin
AppBackdrop(app: AppInfo, modifier: Modifier = Modifier)
```

Full-bleed real banner (or scaled icon) + accent radial glow sampled from the icon + two gradient overlays. Handles its own `LaunchedEffect` for `ColorExtractor`.

## TopBar

```kotlin
TopBar(
    filter: HomeFilter,
    system: SystemStatus,
    clock: String,
    onProfileClick: () -> Unit,
    onFilterSelected: (HomeFilter) -> Unit,
    onStatusClick: () -> Unit,
    onSettingsClick: () -> Unit
)
```

Profile circle → tabs → status cluster (Wi-Fi, Bluetooth, battery ring with real percent, clock) → settings gear. All status values are real.

## CommandBar

```kotlin
CommandBar(onPlay, onOptions, onLibrary, onGuide, onSystem)
```

Chips `[A] Jogar` · `[X] Opções` · `[Y] Biblioteca` · `[L1] Guia` · `[R1] Sistema`. Every chip is clickable — the legend is also a control surface, not decoration.

---

## Private helpers worth extracting

These exist as private composables inside `Chrome.kt`. If a second caller appears, promote them rather than duplicating:

| Helper | Purpose |
| --- | --- |
| `FilterTab` | icon + label tab with selected surface |
| `StatusIcon` | 19dp status icon with active/inactive tint |
| `BatteryIndicator` | 20dp canvas ring + charging icon + percent |
| `CommandChip` | 22dp key circle + label |

## Component checklist

- [ ] Does not duplicate an existing component
- [ ] `modifier` is second parameter and applied at root
- [ ] Zero hex / `sp` / arbitrary `dp` / literal duration
- [ ] Visible focus state when interactive
- [ ] Uses `consoleClickable*`, never raw `clickable`
- [ ] Bitmaps and list items use `remember` / `key`
- [ ] No I/O in composition
- [ ] No ViewModel reference
- [ ] No `shadow`, no spring bounce
