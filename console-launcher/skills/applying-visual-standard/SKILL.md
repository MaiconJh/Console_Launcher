---
name: applying-visual-standard
description: Applies this project's console-grade visual language when styling, restyling, or reviewing any Compose UI in Console Launcher. Use when choosing colors, type, spacing, corner radii, motion timings, or glass/elevation treatment, or when a screen must match the existing PS5/Xbox/SteamOS/Nintendo-inspired look. Covers the four theme palettes, typography scale, layout geometry, motion tables, canonical components, focus treatment, and a list of visual anti-patterns that must be rejected.
license: MIT
---

# Applying the visual standard

The launcher is a **console shell**, not a mobile app. It is landscape-locked, edge-to-edge, and driven by a gamepad. Every visual decision exists to serve three things: the content owns the screen, focus is never ambiguous, and navigation feels instant.

This skill is the single source of truth. If production code disagrees with it, the code is wrong — or you update both in the same commit.

## The six rules

1. **Immersion first.** The backdrop is the content. Never use a flat fill where a real app is focused.
2. **Speed is felt.** No navigation animation exceeds 150ms. A focused card reacts in 140ms.
3. **Legibility over image.** Text on imagery requires a scrim or gradient. Never raw text on a photo.
4. **Focus is always visible.** If an element is clickable, it renders a focus state — border, halo, scale, or fill.
5. **Depth without shadow.** Use glass (surface at 0.93 alpha + 1dp white border at 0.08), scrim, and glow. `Modifier.shadow` is banned.
6. **Zero invented data.** No placeholder apps, fake covers, or hardcoded status values. Ever.

## Quick start

Read the palette from the theme, never hardcode:

```kotlin
val palette = LocalConsolePalette.current

Text("Meu app", style = ConsoleType.heroTitle, color = palette.onSurface)
Text("METADADOS", style = ConsoleType.micro, color = palette.muted)
```

Any interactive row:

```kotlin
Row(
    Modifier
        .clip(RoundedCornerShape(13.dp))
        .consoleClickable(onClick = ::acao)
        .padding(horizontal = 12.dp, vertical = 11.dp)
) { /* ... */ }
```

Panel container:

```kotlin
GlassSurface(Modifier.width(392.dp)) {
    Column(Modifier.padding(20.dp)) {
        PanelHeader(title = "Acesso Rápido", subtitle = "Sistema", onBack = onClose)
        Spacer(Modifier.height(16.dp))
        PanelDivider()
        PanelSectionLabel("Som")
    }
}
```

## Token contract

Eight semantic slots. Components consume only these — never raw hex.

| Token | Role |
| --- | --- |
| `primary` | fills — solid button, active slider track, selected checkbox |
| `primarySoft` | writes and outlines — highlighted text, focus border, active icon |
| `glow` | radiates — card halo, gradient. Never as text (fails contrast) |
| `background` | absolute screen fill |
| `surface` | panels and overlays |
| `surfaceElevated` | chips, icon containers, slider track |
| `onSurface` | primary text |
| `muted` | secondary text, inactive icons |

Full hex values for all four themes: `references/palette.md`.

## Where the detail lives

Load only what the task needs.

| Need | File |
| --- | --- |
| Hex per theme, canonical alphas | `references/palette.md` |
| Type scale, spacing, fixed geometry, corner radii | `references/typography-and-layout.md` |
| Motion durations, depth/glass, focus animation | `references/motion-and-depth.md` |
| Canonical components and when to use each | `references/components.md` |
| Gamepad key map, focus rules, sound cues | `references/interaction.md` |
| Patterns that must be rejected in review | `references/anti-patterns.md` |

## Decision table — the four visual levers

| Question | Answer |
| --- | --- |
| Which color? | Semantic token. `primary` fills, `primarySoft` writes, `glow` radiates. |
| Which text size? | One of six `ConsoleType` styles. No other `fontSize` is legal. |
| How much space? | From the scale: 2·3·4·6·8·9·10·11·12·13·14·16·18·20·22·26·30·40dp |
| Which radius? | Grows with area. 13dp row, 16dp button, 20dp icon, 26dp panel, 30dp halo. |

## Workflow when styling anything

1. Identify the surface type — root screen, side overlay, modal, or internal section.
2. Reuse a canonical component before writing a new one.
3. Pull every value from a token. If you typed a hex, a `sp`, or an arbitrary `dp`, stop.
4. Declare the focus state in the same pass as the layout — retrofitting focus always produces wrong focus.
5. Verify the three states: loading, empty, populated.
6. Run `../design-review` against your own diff.

## When this skill changes

Adding a token requires a one-sentence justification in the commit body: why no existing token serves. If you cannot justify it in one sentence, the token is unnecessary. Documentation and code change in the same commit, always.
