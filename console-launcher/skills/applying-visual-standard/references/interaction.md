# Interaction — gamepad, touch, focus and sound

Source: `ui/ConsoleModifiers.kt`, `MainActivity.dispatchKeyEvent`, `audio/SoundEngine.kt`.

The launcher must be fully operable with a controller. Touch is a first-class alternative, never a fallback.

## The three interaction modifiers

```kotlin
Modifier.consoleClickable(onClick = ...)                        // standard item
Modifier.consoleClickableWithSecondary(onClick, onSecondary)     // + X button / long press
Modifier.consoleScrim(onClick = ...)                            // overlay backdrop, no ripple
```

**Never use raw `Modifier.clickable` on an interactive console item.** Compose does not translate `KEYCODE_BUTTON_A`, so the item silently stops responding to a controller.

### What `consoleClickable` does

1. Tracks focus via `onFocusChanged` and reports it through `onFocused`.
2. Intercepts `KEYCODE_BUTTON_A` / `KEYCODE_BUTTON_1` on `KeyDown` and fires `onClick`.
3. Delegates touch to `clickable` with `LocalIndication`.
4. D-Pad and Enter are handled natively by `clickable` — no extra code.

### What `consoleClickableWithSecondary` adds

`KEYCODE_BUTTON_X` / `KEYCODE_BUTTON_2` fire `onSecondary`, as does a long press. Used for the shelf cards, where `A` opens and `X` shows options.

### `consoleScrim`

`clickable` with `indication = null`. A ripple across a full-screen scrim looks broken. Use it for every overlay backdrop.

## Global key map

Handled in `MainActivity.dispatchKeyEvent`, **before** Compose, so keys work even when nothing has focus.

| Key | Constants | Action |
| --- | --- | --- |
| Confirm | `BUTTON_A`, `BUTTON_1` | handled per component |
| Options | `BUTTON_X`, `BUTTON_2` | handled per component |
| Guide | `BUTTON_L1`, `BUTTON_L2` | closes System if open, then toggles Guide |
| System | `BUTTON_R1`, `BUTTON_R2` | closes Guide if open, then toggles System |
| Back | `BUTTON_B`, `BUTTON_SELECT`, `BACK` | closes context → closes overlays → exits launcher |

Ordering matters: one overlay at a time. `L1` while System is open closes System and opens Guide rather than stacking.

If a new screen needs its own key, handle it with `onKeyEvent` on the focused component — do not grow `dispatchKeyEvent` without a global reason.

## Focus rules

### 1. Focus is always drawn

Every interactive element renders focus as at least one of: border, halo, scale change, fill change. A ripple alone is not a focus state.

```kotlin
Row(
    modifier = modifier
        .clip(RoundedCornerShape(13.dp))
        .background(if (focused) palette.primary.copy(alpha = 0.18f) else Color.Transparent)
        .then(
            if (focused) Modifier.border(1.dp, palette.primarySoft, RoundedCornerShape(13.dp))
            else Modifier
        )
        .consoleClickable(onClick = onClick)
)
```

### 2. Initial focus is requested after the first frame

```kotlin
LaunchedEffect(apps.firstOrNull()?.packageName) {
    withFrameNanos { }
    runCatching { initialFocus.requestFocus() }
}
```

`withFrameNanos` waits for layout so `FocusRequester` has a node to target. Without it, the request fails silently and the controller does nothing until the user touches the screen.

### 3. Focus drives the backdrop

`onFocused` reports the focused package to the ViewModel; the backdrop crossfades to it. Focus and content are never out of sync.

### 4. Failing focus must not crash

Always wrap `requestFocus` in `runCatching`. A missing node is a layout timing issue, not a fatal error.

## Sound cues

`SoundEngine` exposes five cues. Every audible action uses one of them — never instantiate `AudioTrack` or `MediaPlayer` inside a screen.

| Interaction | Cue |
| --- | --- |
| Move focus / switch tab | `NAVIGATE` |
| Confirm / press button | `CONFIRM` |
| Back / close modal | `BACK` |
| Open side panel | `OVERLAY_OPEN` |
| Close side panel | `OVERLAY_CLOSE` |

```kotlin
sound.play(SoundEngine.Cue.CONFIRM)
```

`SoundEngine` respects `RINGER_MODE_SILENT` and the persisted `soundEnabled` toggle. Never bypass both.

## Touch parity checklist

For each new interactive element, verify all four:

- [ ] Controller `A` activates it
- [ ] Controller D-Pad reaches it
- [ ] Touch tap activates it
- [ ] Focus is visible when reached

## Common failures

| Symptom | Cause | Fix |
| --- | --- | --- |
| `A` does nothing on a new row | used `clickable` instead of `consoleClickable` | swap the modifier |
| Controller dead until first touch | missing `withFrameNanos` before `requestFocus` | add the frame wait |
| Ripple floods the screen | `consoleClickable` on a scrim | use `consoleScrim` |
| Two overlays stack | toggles not mutually exclusive | close the other panel first |
| Focus invisible on dark backdrop | only color change, no border | add a `primarySoft` border or halo |
