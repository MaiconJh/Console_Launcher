# Motion and depth

Source: animation durations across `ui/`, `ui/components/AppIcon.kt`, `ui/components/Panels.kt`.

## Motion table

| Situation | Duration | Easing |
| --- | --- | --- |
| Focus navigation (card scale) | `140ms` | `tween` |
| Press / confirm feedback | `120–150ms` | `tween` |
| Overlay fade in/out | `160–180ms` | `tween` |
| Horizontal panel slide | `220–260ms` | `tween` |
| Backdrop crossfade | `420ms` | `tween` |
| Modal scale enter | `180ms`, `initialScale = 0.94f` | `tween` |
| Modal scale exit | `140ms`, `targetScale = 0.96f` | `tween` |
| Focus halo pulse | `1500ms` | `infiniteRepeatable` + `Reverse` |
| Halo sweep rotation | `5200ms` | `infiniteRepeatable` + `LinearEasing` |
| Battery ring pulse | `1100ms` | `infiniteRepeatable` + `Reverse` |
| Scroll-into-view when focus moves | `animateScrollToItem` | default |

## Motion rules

- **Exit faster than enter.** The eye registers arrival, not departure.
- **No navigation animation above 150ms.** Beyond that the controller feels laggy.
- **Infinite animation only on focus or status.** A pulsing halo on fifty cards destroys the frame rate.
- **No spring with bounce.** The console is precise, not elastic.
- **Never animate `Modifier.size`.** Animate `graphicsLayer { scale }` or `Modifier.scale`.
- Prefer `Crossfade` over manual alpha animation for content swaps — Compose handles the lifecycle.

## Canonical focus animation

```kotlin
val scale by animateFloatAsState(
    targetValue = if (focused) 1.0f else 0.9f,
    animationSpec = tween(durationMillis = 140),
    label = "shelfCardScale"
)

val halo = rememberInfiniteTransition(label = "shelfHalo")
val haloAlpha by halo.animateFloat(
    initialValue = 0.35f,
    targetValue = 0.95f,
    animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
    label = "shelfHaloAlpha"
)
val haloRotation by halo.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing)),
    label = "shelfHaloRotation"
)
```

The halo uses a `sweepGradient` with two transparent stops so the rotation reads as a light sweep rather than a spinning ring.

## Depth without shadow

The project **does not use** `Modifier.shadow` or elevation. Depth comes from three devices only.

### 1. Glass

```kotlin
Modifier
    .clip(RoundedCornerShape(26.dp))
    .background(palette.surface.copy(alpha = 0.93f))
    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(26.dp))
```

### 2. Scrim

`Color.Black.copy(alpha = 0.62f)` for side overlays, `0.66f` for modals. Applied with `consoleScrim` so it closes on tap without a full-screen ripple.

### 3. Glow

Radial or sweep gradient in `primary`/`glow`, never a drop shadow:

```kotlin
Brush.radialGradient(
    colors = listOf(glow.copy(alpha = 0.42f), Color.Transparent),
    center = Offset.Unspecified,
    radius = 1600f
)
```

**If you reach for a shadow, the real problem is a missing scrim or insufficient surface contrast.**

## Backdrop layering

The home backdrop stacks four layers in order:

1. Real banner, or the icon scaled up (`ContentScale.Crop`).
2. Radial glow in the palette-sampled accent (`0.42f` with real accent, `0.18f` fallback).
3. Vertical gradient: `Black 0.42f` → `background 0.76f` → `background 0.98f`.
4. Horizontal gradient: `background 0.94f` → transparent → `background 0.62f`.

This guarantees legible text on the left and a readable carousel at the bottom, regardless of how bright the app's artwork is.

## Performance constraints (60/120 FPS)

1. **`remember` every allocation.** `val image = remember(app.icon) { app.icon.asImageBitmap() }`.
2. **Stable keys in lists.** `itemsIndexed(apps, key = { _, item -> item.packageName })`.
3. **Never do I/O in composition.** `PackageManager`, `Palette`, `DataStore` reads go in `LaunchedEffect` + `Dispatchers.IO`/`Default`.
4. **Animate only the focused item.** One halo, not fifty.
5. **No `Modifier.shadow`** — it forces a render-node layer per item.
