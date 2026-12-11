# Palette — four themes, eight tokens

Source: `app/src/main/java/com/consolelauncher/ui/theme/Theme.kt`.

Themes are selected at runtime and persisted in `DataStore` under the `theme` key. Switching a theme restyles the entire UI because every component reads `LocalConsolePalette.current`.

## Token contract

```kotlin
data class ConsolePalette(
    val primary: Color,
    val primarySoft: Color,
    val glow: Color,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val onSurface: Color,
    val muted: Color
)
```

| Token | Role | Never use for |
| --- | --- | --- |
| `primary` | action fill, active track, checkbox fill | long text (contrast) |
| `primarySoft` | emphasis text, focus border, active icon | large fills (washes out) |
| `glow` | halo, gradient, radiance | any text |
| `background` | absolute screen fill | panels |
| `surface` | panels, overlays | text |
| `surfaceElevated` | chips, icon containers, inactive tracks | large panels |
| `onSurface` | primary text | secondary metadata |
| `muted` | secondary text, inactive icons | primary actions |

## PS5 Blue (default)

| Token | Hex |
| --- | --- |
| primary | `#2E7BF6` |
| primarySoft | `#7FB2FF` |
| glow | `#4C9BFF` |
| background | `#070B14` |
| surface | `#101827` |
| surfaceElevated | `#17233A` |
| onSurface | `#F2F6FF` |
| muted | `#9AA9C2` |

## Xbox Green

| Token | Hex |
| --- | --- |
| primary | `#1EA81E` |
| primarySoft | `#8BE07A` |
| glow | `#52C93F` |
| background | `#050C06` |
| surface | `#0F1A10` |
| surfaceElevated | `#17281A` |
| onSurface | `#F1FAF0` |
| muted | `#9DB29E` |

## Steam Deck Dark

| Token | Hex |
| --- | --- |
| primary | `#1A9FFF` |
| primarySoft | `#9BD8FF` |
| glow | `#66C0F4` |
| background | `#0B1219` |
| surface | `#16202D` |
| surfaceElevated | `#1D2B3C` |
| onSurface | `#EAF4FF` |
| muted | `#93A8BE` |

## OLED Pure Black

True `#000000` background so OLED panels emit nothing in black regions.

| Token | Hex |
| --- | --- |
| primary | `#EDEDED` |
| primarySoft | `#FFFFFF` |
| glow | `#BFBFBF` |
| background | `#000000` |
| surface | `#070707` |
| surfaceElevated | `#121212` |
| onSurface | `#FFFFFF` |
| muted | `#9C9C9C` |

## Canonical alphas

These are the only alpha values in production. Do not invent others.

| Purpose | Alpha | Composition |
| --- | --- | --- |
| Side overlay scrim | `0.62f` | `Color.Black.copy(alpha = 0.62f)` |
| Modal scrim | `0.66f` | `Color.Black.copy(alpha = 0.66f)` |
| Glass surface | `0.93f` | `palette.surface.copy(alpha = 0.93f)` |
| Glass border | `0.08f` | `Color.White.copy(alpha = 0.08f)` |
| Panel divider | `0.07f` | `Color.White.copy(alpha = 0.07f)` |
| Status chip background | `0.28f` | `Color.Black.copy(alpha = 0.28f)` |
| Selected row tint | `0.18f` | `palette.primary.copy(alpha = 0.18f)` |
| Disabled icon | `0.45f` | `muted.copy(alpha = 0.45f)` |
| Soft secondary text | `0.85f` | `muted.copy(alpha = 0.85f)` |
| Button overlay on fill | `0.10f` | `Color.White.copy(alpha = 0.10f)` |

## Dynamic accent from the app icon

The home backdrop does **not** use a theme token for its accent. It samples the real icon with AndroidX Palette:

```kotlin
val accent = ColorExtractor.accentFrom(app.icon)   // null when no usable swatch
val glow = accent ?: palette.primary                // safe fallback
```

`ColorExtractor` returns `null` rather than guessing. When null, fall back to `palette.primary` and lower the halo alpha to `0.18f` (seen: `palette.primary` at `0.18f` vs `0.42f` when a real accent exists).

## Adding a theme

1. Add an `enum` entry in `LauncherTheme` with a `storageKey` and display name.
2. Add a `ConsolePalette` branch in `paletteFor`.
3. Verify all eight tokens exist and that `onSurface`/`muted` clear 4.5:1 against `background`.
4. Confirm the OLED variant truly uses `#000000`, not near-black.

Persistence picks the entry up automatically through `LauncherTheme.fromKey`.
