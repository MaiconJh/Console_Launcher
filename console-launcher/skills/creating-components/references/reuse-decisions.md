# Reuse decisions — worked examples

The 80% rule is easy to state and hard to apply. These are real decisions, with the reasoning that led to each.

---

## Case 1 — "I need a settings row with an icon"

**Naive move:** write `SettingsRow(icon, label, onClick)`.

**Apply the rule:** `ActionRow` already accepts `leading: @Composable (() -> Unit)?`.

```kotlin
ActionRow(
    label = "Wi-Fi",
    value = "Abrir",
    onClick = { actions.openWifi() },
    leading = { Icon(Icons.Rounded.Wifi, null, tint = palette.muted, modifier = Modifier.size(18.dp)) }
)
```

**Verdict:** reuse. 100% coverage, zero new code.

---

## Case 2 — "I need a card that shows an app with its name below"

**Naive move:** write `LibraryCard`.

**Apply the rule:** `ShelfCard` renders icon + halo, but the name lives in the caller (the carousel column). Different sizes are already supported via `cardSize`.

Carousel: `cardSize = 132` (default). Library grid: icon only, `AppIcon(size = 58)`.

**Verdict:** reuse `AppIcon` for the grid (the grid needs no card chrome — a `132dp` card in a 108dp grid cell would overflow). No new component. The distinction is real: a card has focus chrome, a grid icon is a tile.

---

## Case 3 — "I need a slider with a label and a value"

**Naive move:** write `VolumeSlider`.

**Apply the rule:** `SliderRow(label, valueLabel, fraction, onValueChange)` is exactly that, and it is already used for media volume, brightness, and any future track.

**Verdict:** reuse. If a second visual treatment is ever needed (e.g. vertical), parameterize — do not fork.

---

## Case 4 — "I need a small badge that says JOGO"

**Naive move:** write `GameBadge`.

**Apply the rule:** it is one `Text`:

```kotlin
Text("JOGO", color = palette.primarySoft, style = ConsoleType.micro.copy(fontSize = 9.sp))
```

**Verdict:** inline. A component with one `Text` is not a component — it is indirection. Extract only on the third usage.

**The rule of three:** duplicate is acceptable twice. On the third occurrence, extract.

---

## Case 5 — "I need a toggle row for music"

**Naive move:** write `SwitchRow`.

**Apply the rule:** there is no existing switch row. The audio section needs: icon + title + subtitle + `Switch`, with `SwitchDefaults.colors` bound to the palette.

**Verdict:** new component **is** justified — but only if it will be reused. If the music toggle is the only switch in the app, inline it using `ActionRow` as the visual base and a trailing `Switch`. Prefer inline until a second caller appears.

---

## Case 6 — "I need an empty state with a button"

**Naive move:** hand-roll a `Column` with text and a `Box` button.

**Apply the rule:** `EmptyShelf(title, message, actionLabel, onAction)` exists precisely for this.

**Verdict:** reuse. Hand-rolling it produces a second, slightly different empty state — the exact inconsistency this standard exists to prevent.

---

## Case 7 — "The panel header needs a different layout"

**Naive move:** fork `PanelHeader` into `CompactPanelHeader`.

**Apply the rule:** ask what actually differs. If it is only the subtitle presence, `subtitle` is already nullable.

If the change is genuinely different (e.g. a header with two trailing actions), **add a parameter to the existing component** with a default that preserves every current call site:

```kotlin
@Composable
fun PanelHeader(
    title: String,
    subtitle: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null   // new, defaulted
)
```

**Verdict:** parameterize. Every existing caller keeps working untouched.

---

## Decision tree

```
Is there an existing component?
├─ No ──────────────────────────► Write a new one (justify in commit)
└─ Yes
   └─ Does it cover ≥80% of the need?
      ├─ Yes
      │  └─ Can a new defaulted parameter close the gap
      │     without touching existing call sites?
      │     ├─ Yes ──────────────► Add the parameter
      │     └─ No ───────────────► Reuse as-is + compose around it
      └─ No
         └─ Is the difference structural (chrome vs tile, card vs row)?
            ├─ Yes ──────────────► New component + cross-link in the inventory
            └─ No ───────────────► Reconsider the design first
```

## Warning signs you are about to over-abstract

- The component takes more than ~6 parameters.
- You are passing three booleans that form a state machine.
- The component is used once and has no foreseeable second caller.
- You are building a "generic" component whose name contains `Base`, `Common`, or `Generic`.

In each of those cases, inline it. Inline code is cheaper to delete than an abstraction.
