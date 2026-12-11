# Typography, layout and geometry

Source: `ui/theme/Theme.kt` (`ConsoleType`), `ui/components/`, `ui/*Overlay.kt`.

## Type scale

One family: `FontFamily.SansSerif`. Hierarchy comes from weight and tracking, never from decoration.

| Style | Weight | Size | Line height | Tracking | Use |
| --- | --- | --- | --- | --- | --- |
| `heroTitle` | Bold | 42sp | 46sp | −0.8sp | focused app name |
| `heroSubtitle` | Medium | 14sp | — | 1.2sp | category, uppercase |
| `sectionTitle` | SemiBold | 17sp | — | 0.2sp | panel title, clock |
| `button` | SemiBold | 15sp | — | 0.4sp | buttons, tabs |
| `body` | Normal | 14sp | — | 0 | running text, action rows |
| `micro` | Medium | 11sp | — | 0.9sp | package, metadata, captions |
| `panelHeading` | Bold | 20sp | — | −0.2sp | app name in the context modal header |
| `metric` | Bold | 26sp | — | −0.5sp | numeric highlight (battery percent) |
| `badge` | SemiBold | 9sp | — | 1.2sp | short state tag (`JOGO`, `ATIVO`) |

### Typography rules

- Section labels: `micro` with `letterSpacing = 1.6sp`, uppercase, color `muted`.
- `heroTitle` caps at **2 lines** with `TextOverflow.Ellipsis`. A long package name must never push the layout.
- Negative tracking appears **only** in `heroTitle`. At 11sp, tight tracking destroys legibility.
- No `FontWeight.Black`, no italics. The console does not shout.
- Every `Text` that can receive arbitrary user content sets `maxLines` + `overflow = TextOverflow.Ellipsis`.

## Spacing scale

Observed values in production:

`2 · 3 · 4 · 6 · 8 · 9 · 10 · 11 · 12 · 13 · 14 · 16 · 17 · 18 · 19 · 20 · 22 · 26 · 30 · 40`

| Role | Value |
| --- | --- |
| Home / carousel side margin | `40.dp` |
| Top bar padding | `horizontal = 40.dp, vertical = 18.dp` |
| Command bar padding | `start/end = 40.dp, top = 10.dp, bottom = 16.dp` |
| Panel inner padding | `20.dp` |
| Carousel card gap | `18.dp` |
| Action list gap | `4.dp` – `6.dp` |
| Divider height | `1.dp` |
| Overlay edge margin | `20.dp` – `26.dp` |

**Density rule:** space between sections must exceed space inside a section. If two elements look "almost touching", the gap is wrong — double it.

## Fixed geometry

| Element | Dimension |
| --- | --- |
| Carousel column | `136.dp` |
| Shelf card (icon) | `132.dp` |
| Focus halo | card + `20.dp` |
| Guide navigation rail | `216.dp` |
| Guide useful width | `fillMaxWidth(0.72f)` |
| System panel width | `392.dp` fixed |
| Hero column | `fillMaxWidth(0.62f)` |
| Empty state block | `fillMaxWidth(0.55f)` |
| Avatar / circular button | `40.dp` |
| Icon inside status chip | `17–19.dp` |
| Circular icon button | `34–40.dp` |

## Screen composition

Landscape locked, edge-to-edge, system bars hidden. The Home is a four-band column:

```
TopBar                    (fixed height, vertical = 18.dp)
Hero                      (Modifier.weight(1f))
AppCarousel               (fixed card height + vertical = 8.dp)
CommandBar row            (top = 10.dp, bottom = 16.dp)
```

**The hero always takes the free space and aligns its content to the bottom.** Never vertically center the hero — the title must sit on the carousel, not float mid-screen.

```kotlin
Column(Modifier.fillMaxWidth(0.62f).padding(bottom = 18.dp)) {
    Spacer(Modifier.weight(1f))   // pushes content down
    // category, title, metadata, action buttons
}
```

## Corner radii

| Radius | Where |
| --- | --- |
| `3.dp` | battery progress bar |
| `8.dp` | shelf checkbox |
| `12–13.dp` | command chip, action row, list item |
| `14.dp` | grid item, library card |
| `16.dp` | pill button (primary and secondary) |
| `20.dp` | app icon, status chip |
| `22–24.dp` | shelf card, guide rail |
| `26.dp` | glass surface (floating panel) |
| `30.dp` | focus halo |

**Radius grows with area.** A small icon never carries a panel radius; a panel never carries a chip radius. `CircleShape` is reserved for avatars, command keys, and circular icon buttons.

## Adding a spacing or size value

If none of the values above fit, reconsider the design before adding a number. If a new value is genuinely required, add it here in the same commit and justify it in the commit body.
