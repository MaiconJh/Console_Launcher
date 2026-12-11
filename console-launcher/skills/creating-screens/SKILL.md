---
name: creating-screens
description: Builds a new screen, side panel, modal, or internal section in Console Launcher's Compose UI. Use when adding a surface to the launcher — classifies it into one of four surface types, provides the canonical overlay skeleton with scrim and slide choreography, enforces the three mandatory list states, and wires gamepad focus plus sound cues. Includes a copy-paste overlay template asset.
license: MIT
---

# Creating screens

The launcher has exactly **four surface types**. Identify yours before writing code — each has a different contract, and a fifth type does not exist.

## Surface classification

| Type | Example | State key | Animation | Scrim |
| --- | --- | --- | --- | --- |
| **Root screen** | `HomeScreen` | — | — | — |
| **Side overlay** | `GuideOverlay`, `SystemOverlay` | `guideVisible`, `systemVisible` | slide + fade | `0.62f` |
| **Modal** | `ContextOverlay` | `contextPackage` | scale `0.94→1.0` + fade | `0.66f` |
| **Internal section** | Recents, Library, Shelf | local `remember` | — | — |

If your surface fits none of these, it is almost certainly an **internal section** of an existing overlay. Prefer that over inventing a new panel.

## Non-negotiables

1. **State comes from the ViewModel.** Real data never lives in `remember`. `remember` is legal only for pure UI state: selected tab, search text, local clock.
2. **Scrim uses `consoleScrim`**, never `consoleClickable` — a full-screen ripple looks broken.
3. **Exit is faster than enter.** Slide `260/220`, fade `180/160`.
4. **The panel hugs the edge** with a `20–26dp` margin. It never centers itself.
5. **Every panel opens with `PanelHeader` + `PanelDivider`.**
6. **All three list states exist**: loading, empty, populated.
7. **Every interactive item uses `consoleClickable*`** and draws its own focus.
8. **Closing plays `Cue.OVERLAY_CLOSE`.**

## Canonical skeleton

Copy `assets/OverlayTemplate.kt` and rename. The structure is:

```kotlin
Box(Modifier.fillMaxSize()) {
    AnimatedVisibility(visible, enter = fadeIn(tween(180)), exit = fadeOut(tween(180))) {
        Box(
            Modifier.fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .consoleScrim(onClick = onClose)
        )
    }
    AnimatedVisibility(
        visible,
        enter = slideInHorizontally(tween(260)) { -it } + fadeIn(tween(200)),
        exit  = slideOutHorizontally(tween(220)) { -it } + fadeOut(tween(160))
    ) {
        Row(Modifier.fillMaxHeight().fillMaxWidth(0.72f).padding(start = 26.dp, top = 20.dp, bottom = 20.dp)) {
            // navigation rail (216.dp) + GlassSurface content
        }
    }
}
```

Negative lambda (`{ -it }`) slides from the left; positive (`{ it }`) slides from the right. The System panel uses the positive form.

## The three states

```kotlin
when {
    state.loading -> EmptyPanelMessage(
        "Lendo aplicativos instalados",
        "Consultando o PackageManager do dispositivo."
    )
    items.isEmpty() -> EmptyPanelMessage(
        "Nenhum item aqui",
        "Honest reason why this list is empty."
    )
    else -> LazyColumn { /* real content */ }
}
```

Banned: shimmer, skeleton, decorative spinner, an eternal "Carregando...". `PackageManager` answers in milliseconds — if it hangs, that is a bug, not a state.

## Adding state

| Kind | Where | How |
| --- | --- | --- |
| **Durable** (survives reboot) | `AppSettings` | add field + `SettingsRepository` method + DataStore key |
| **Ephemeral** (this session) | `LauncherUiState` | add field + setter on `LauncherViewModel` |

Never both. Never `remember` for durable state — it dies with the process.

## Focus and keys

- Initial focus on the first interactive item, after the first frame: see `references/focus-patterns.md`.
- Global keys (`L1`, `R1`, `B`) are already handled in `MainActivity.dispatchKeyEvent`. Do not duplicate them.
- A surface-specific key goes in `onKeyEvent` on the focused component.

## Sound cues

| Interaction | Cue |
| --- | --- |
| Move focus / switch tab | `NAVIGATE` |
| Confirm / press button | `CONFIRM` |
| Back / close modal | `BACK` |
| Open side panel | `OVERLAY_OPEN` |
| Close side panel | `OVERLAY_CLOSE` |

## Where the detail lives

| Need | File |
| --- | --- |
| Copy-paste overlay file | `assets/OverlayTemplate.kt` |
| Focus requester, scroll-into-view, key handling | `references/focus-patterns.md` |
| State modelling rules | `references/state-modelling.md` |
| Surface specs, geometry, scrim values | `../applying-visual-standard/references/typography-and-layout.md` |

## Checklist

- [ ] Surface type identified
- [ ] Hugs the edge with `20–26dp` margin, does not center
- [ ] Scrim `0.62f` (side) or `0.66f` (modal) via `consoleScrim`
- [ ] `PanelHeader` + `PanelDivider` at the top
- [ ] Three states covered
- [ ] Every item has visible focus + `consoleClickable*`
- [ ] Correct sound cues
- [ ] Zero literal hex / `sp` / arbitrary `dp`
- [ ] Works with controller **and** touch
- [ ] `./build.sh` passes
