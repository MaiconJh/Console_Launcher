---
name: design-review
description: Audits a Console Launcher UI change against the project's visual standard and its three invariants (zero mocks, zero literal design values, focus always visible). Use when reviewing a diff, validating a screenshot or build before release, or checking your own work before committing. Runs an automated script over the source tree and pairs it with the manual controller and touch checks that cannot be verified statically.
license: MIT
---

# Design review

Seven blocks, run in order. **Stop at the first failing block** — there is no point reviewing spacing on a component that already violated an invariant.

Produce a verdict per block: **APROVADO** / **REPROVADO** / **RESSALVA**.

## Automated pass first

```bash
python3 skills/design-review/scripts/audit_ui.py
```

Exit code `0` = clean, `1` = violations found. Run it from the repository root (`console-launcher/`). It checks invariants 1 and 2, banned modifiers, unremembered allocations, and missing list keys. Details: `references/audit-checks.md`.

The script cannot check controller behaviour, visual focus, or animation feel. Blocks 5–7 below are manual.

## Block 1 — Invariants (automatic rejection)

### 1.1 Zero mocks

Every visible datum must trace to a real API.

| Datum | Required source |
| --- | --- |
| App list | `PackageManager` |
| Icon / banner | `getApplicationIcon` / `getApplicationBanner` |
| Category | `ApplicationInfo.category` |
| Battery | `BatteryManager` |
| Volume | `AudioManager` |
| Brightness | `WindowManager` / `Settings.System` |
| Wi-Fi | `ConnectivityManager` + `NetworkCapabilities` |
| Bluetooth | `BluetoothAdapter.isEnabled` |
| Clock | system clock |
| Last access | `DataStore` (written by `onLaunched`) |
| Favorites / shelf / hidden / theme / sound | `DataStore` |

**Fail if:** any list is hardcoded, any percentage is a constant, any "recommended" content exists, any icon is a generic placeholder when the real one is unavailable.

### 1.2 Zero literal design values

- No `Color(0xFF…)` outside `ui/theme/Theme.kt`.
- No named `Color.X` without `.copy(alpha = …)` (borders/scrims only).
- No inline `fontSize` outside `Theme.kt`.
- No arbitrary `dp` for spacing or radius outside the documented scale.
- No literal animation duration outside the motion table.

### 1.3 Focus always visible

For every interactive element in the diff: is there a visual focus change (border, halo, scale, or fill)? A ripple alone fails.

## Block 2 — Tokens

- [ ] No raw `Modifier.clickable` (only `ConsoleModifiers.kt` may use it)
- [ ] No `Modifier.shadow`
- [ ] Sound via `sound.play(Cue)`, never a player instantiated in a screen
- [ ] No emoji in UI strings
- [ ] Radius matches the scale for the element's area

## Block 3 — Layout

- [ ] Home side margin `40.dp`
- [ ] Panel padding `20.dp`
- [ ] Side panel hugs the edge with `20–26.dp` margin, does not center
- [ ] Hero column ≤ `0.62f` width
- [ ] Guide rail `216.dp`, System panel `392.dp`
- [ ] Space between sections exceeds space within a section

## Block 4 — Motion

- [ ] Focus ≤ `150ms` (`140ms` standard)
- [ ] Overlay fade `160–180ms`
- [ ] Panel slide `220–260ms`
- [ ] Backdrop crossfade `420ms`
- [ ] Exit faster than enter
- [ ] No spring bounce
- [ ] Infinite animation only on focus/status, never decorative

## Block 5 — States (manual)

- [ ] Loading state exists
- [ ] Empty state exists and offers a real action
- [ ] Populated state renders real data
- [ ] No shimmer, skeleton, or decorative spinner

## Block 6 — Controller and touch (manual, requires a device)

| Action | Expected |
| --- | --- |
| D-Pad left/right in carousel | focus moves, card scales, backdrop crossfades |
| `A` on focused card | launches the real app |
| `X` on focused card | opens the context overlay |
| `L1` | opens Guide |
| `R1` | opens System |
| `B` with overlay open | closes the overlay, stays in launcher |
| `B` with no overlay | exits to system |
| Tap everything above | identical behaviour |
| First frame | focus already on first card, no touch needed |

## Block 7 — Performance

- [ ] Bitmaps wrapped in `remember`
- [ ] Lists have stable `key`
- [ ] No I/O in composition
- [ ] Halo animates only on the focused item
- [ ] Carousel scrolls at target frame rate

---

## Report template

```markdown
## Design review — <file or feature>

**Veredito:** APROVADO / REPROVADO / RESSALVA

### Bloco 1 — Invariantes
- 1.1 Zero mocks: OK
- 1.2 Zero literal: OK
- 1.3 Foco visível: OK

### Bloco 2 — Tokens
### Bloco 3 — Layout
### Bloco 4 — Motion
### Bloco 5 — Estados
### Bloco 6 — Gamepad/toque   (não testável estaticamente)
### Bloco 7 — Performance

### Ações necessárias
1. arquivo:linha — problema — correção
```

## Acceptable caveats

Only these, and they must be recorded:

- Feature declared incomplete by the author (e.g. "áudio pendente").
- Device-only verification impossible in this environment — mark as **não validado**, never as passing.
- `Color.White.copy(alpha = …)` for borders and scrims, which the standard permits.

## Unacceptable caveats

- "Vou ajustar o foco depois."
- "Ficou provisório" with no tracked issue.
- A hex literal justified aesthetically.
- Mock data "just to show the layout".
- Claiming a device test that was not performed.

## Reference

- Full standard: `../applying-visual-standard/SKILL.md`
- Which violations the script catches: `references/audit-checks.md`
