---
name: creating-components
description: Creates or modifies Compose components in Console Launcher's ui/components directory. Use when a UI element needs to be reused, parameterized, or extracted — enforces the 80 percent reuse rule, the canonical parameter order, token-only styling, focus ownership, and the performance rules needed to hold 60/120 FPS while scrolling the app carousel. Includes a component template asset and a review checklist.
license: MIT
---

# Creating components

## The 80% rule

Before writing anything, answer honestly:

> **Does an existing component already cover 80% of what I need?**

If yes, **parameterize the existing one**. A single component with `focused: Boolean = false` beats two near-identical components forever. If no, justify the new component in the commit body.

## Inventory — do not duplicate

| File | Components |
| --- | --- |
| `AppIcon.kt` | `AppIcon`, `AppBackdrop`, `ShelfCard` |
| `Chrome.kt` | `TopBar`, `CommandBar` |
| `Panels.kt` | `PanelHeader`, `GlassSurface`, `ActionRow`, `SliderRow`, `PanelDivider`, `PanelSectionLabel`, `EmptyShelf` |

Full contracts for each: `../applying-visual-standard/references/components.md`.

## Four categories

| Category | Contract | Example |
| --- | --- | --- |
| Primitive | no state, no business logic | `PanelDivider`, `AppIcon` |
| Composite | combines primitives, receives callbacks | `ActionRow`, `SliderRow` |
| Chrome | fixed screen structure | `TopBar`, `CommandBar` |
| Domain | knows `AppInfo` / `SystemStatus` | `ShelfCard`, `AppBackdrop` |

## Absolute rule: no ViewModel

No component in `ui/components/` may reference `LauncherViewModel`. Components receive data and lambdas.

```kotlin
// correct
@Composable fun ActionRow(label: String, value: String?, onClick: () -> Unit)

// wrong — couples presentation to state
@Composable fun ActionRow(viewModel: LauncherViewModel)
```

This keeps components pure, previewable, and reusable across screens.

## Canonical signature

```kotlin
@Composable
fun MeuComponente(
    dadoObrigatorio: String,        // 1. required data
    modifier: Modifier = Modifier,  // 2. always second, always applied at root
    estadoVisual: Boolean = false,  // 3. visual flags with defaults
    onAcao: () -> Unit              // 4. callbacks last
) { }
```

Never reorder. Never omit `modifier`. Apply it to the root node: `Box(modifier = modifier...)`.

Boolean flags are named as **state**, not action: `focused`, not `setFocused`.

## Token-only styling

```kotlin
val palette = LocalConsolePalette.current
```

| Concern | Source |
| --- | --- |
| Color | `palette.primary / primarySoft / glow / surface / surfaceElevated / onSurface / muted` |
| Text | `ConsoleType.heroTitle / heroSubtitle / sectionTitle / button / body / micro` |
| Radius | `../applying-visual-standard/references/typography-and-layout.md` |
| Duration | `../applying-visual-standard/references/motion-and-depth.md` |
| Alpha | `../applying-visual-standard/references/palette.md` |

Banned: `Color(0xFF...)` outside `ui/theme/Theme.kt`; inline `fontSize`; arbitrary `dp` for spacing or radius.

## Focus is owned by the component

If the component is interactive, it renders its own focus.

```kotlin
Row(
    modifier = modifier
        .clip(RoundedCornerShape(13.dp))
        .background(if (focused) palette.primary.copy(alpha = 0.18f) else Color.Transparent)
        .then(if (focused) Modifier.border(1.dp, palette.primarySoft, RoundedCornerShape(13.dp)) else Modifier)
        .consoleClickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 11.dp)
)
```

When focus is managed internally (as `ShelfCard` does), expose `onFocused: (Boolean) -> Unit` so the caller can sync the ViewModel.

## Performance rules (60/120 FPS)

1. **`remember` every allocation.** `remember(app.icon) { app.icon.asImageBitmap() }`.
2. **Stable `key` in lists.** `itemsIndexed(apps, key = { _, item -> item.packageName })`.
3. **No I/O in composition.** `PackageManager`, `Palette`, `DataStore` → `LaunchedEffect` + `Dispatchers.IO/Default`.
4. **Infinite animation only on the focused item.** One halo, not fifty.
5. **No `Modifier.shadow`.** Forces a render-node layer per item.
6. **Never animate `Modifier.size`.** Animate `graphicsLayer { scale }`.

## Where the detail lives

| Need | File |
| --- | --- |
| Ready-to-adapt component file | `assets/ComponentTemplate.kt` |
| Performance deep dive | `references/performance.md` |
| Reuse decision worked examples | `references/reuse-decisions.md` |

## Checklist

- [ ] Does not duplicate an existing component (80% rule)
- [ ] `modifier` second parameter, applied at root
- [ ] Zero hex / inline `sp` / arbitrary `dp` / literal duration
- [ ] Visible focus state when interactive
- [ ] `consoleClickable*`, never raw `clickable`
- [ ] Bitmaps and list items use `remember` / `key`
- [ ] No I/O in composition
- [ ] No ViewModel reference
- [ ] No `shadow`, no spring bounce
- [ ] `./build.sh` passes
