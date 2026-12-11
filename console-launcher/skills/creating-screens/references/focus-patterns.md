# Focus patterns

Source: `ui/HomeScreen.kt`, `ui/ConsoleModifiers.kt`, `MainActivity.dispatchKeyEvent`.

## Initial focus — the frame-wait rule

```kotlin
val initialFocus = remember { FocusRequester() }

LaunchedEffect(apps.firstOrNull()?.packageName) {
    withFrameNanos { }                       // wait for layout
    runCatching { initialFocus.requestFocus() }
}
```

Attach it to the first item:

```kotlin
modifier = Modifier
    .then(if (index == 0) Modifier.focusRequester(initialFocus) else Modifier)
    .consoleClickableWithSecondary(...)
```

**Without `withFrameNanos`, `requestFocus()` fails silently.** Layout has not run yet, so `FocusRequester` has no node to target. The symptom is a controller that does nothing until the user touches the screen — and it is subtle enough to ship.

Always wrap in `runCatching`. A missing node is a timing issue, not a fatal error.

## Scroll into view when focus moves

A `LazyRow` does not auto-scroll when focus moves to an off-screen item. Compute the visible window and scroll only when the target is outside it:

```kotlin
val focusedIndex = apps.indexOfFirst { it.packageName == focusedPackage }

LaunchedEffect(focusedIndex) {
    if (focusedIndex >= 0) {
        val visibleStart = listState.firstVisibleItemIndex
        val visibleEnd = visibleStart + 4          // 5 cards visible at once
        if (focusedIndex < visibleStart || focusedIndex > visibleEnd) {
            listState.animateScrollToItem(focusedIndex)
        }
    }
}
```

Do not call `animateScrollToItem` on every focus change — it fights the user when the target is already visible.

## Reporting focus to the ViewModel

```kotlin
modifier = Modifier.consoleClickableWithSecondary(
    onFocused = { isFocused -> if (isFocused) onFocus(app.packageName) },
    onClick = { /* ... */ },
    onSecondary = { onSecondary(app.packageName) }
)
```

`onFocused` fires only on the gaining item (`isFocused == true`), so a simple assignment is enough. Focus drives the backdrop crossfade — never keep a separate "focused" variable in the screen.

## Two-stage confirm

In a carousel, `A` on an unfocused card should move focus first, not launch. This prevents accidental launches while navigating fast:

```kotlin
onClick = {
    if (app.packageName != focusedPackage) onFocus(app.packageName) else onConfirm()
}
```

## Global keys

Handled in `MainActivity.dispatchKeyEvent`, before Compose, so they work when nothing is focused:

```kotlin
override fun dispatchKeyEvent(event: KeyEvent): Boolean {
    val down = event.action == KeyEvent.ACTION_DOWN
    when (event.keyCode) {
        KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_BUTTON_L2 -> {
            if (down) {
                if (viewModel.state.value.systemVisible) viewModel.setSystemVisible(false)
                viewModel.setGuideVisible(!viewModel.state.value.guideVisible)
            }
            return true
        }
        // R1/R2, B/SELECT/BACK analogous
    }
    return super.dispatchKeyEvent(event)
}
```

Three rules:
1. **Mutual exclusion.** `L1` closes System before opening Guide.
2. **Return `true` on handled**, including on `ACTION_UP`, to swallow the pair cleanly.
3. **Let `BACK` fall through** when no overlay is open, so the system can handle launcher exit.

## Surface-specific keys

If a new surface needs a key that is not global, handle it on the focused component:

```kotlin
Modifier.onKeyEvent { keyEvent ->
    if (keyEvent.type != KeyEventType.KeyDown) return@onKeyEvent false
    when (keyEvent.nativeKeyEvent.keyCode) {
        KeyEvent.KEYCODE_BUTTON_Y -> { onToggleFilter(); true }
        else -> false
    }
}
```

Do not extend `dispatchKeyEvent` unless the key must work with no focus at all.

## Debugging a dead controller

| Symptom | Likely cause |
| --- | --- |
| Nothing responds at all | no `requestFocus()` call, or missing `withFrameNanos` |
| `A` works, D-Pad does not | focus landed on a non-focusable node |
| `A` works on touch but not controller | raw `clickable` instead of `consoleClickable` |
| Focus jumps to the wrong card | `key` collision in `itemsIndexed` |
| Focus lost after overlay closes | nothing re-requests focus on close |

For the last case, re-request focus when the overlay closes:

```kotlin
LaunchedEffect(state.guideVisible, state.systemVisible) {
    if (!state.guideVisible && !state.systemVisible) {
        withFrameNanos { }
        runCatching { initialFocus.requestFocus() }
    }
}
```
