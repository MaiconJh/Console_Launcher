# What the audit script checks

`scripts/audit_ui.py` scans every `.kt` file under `app/src/main/java` and reports findings by rule. It complements the manual blocks in `SKILL.md` — it can prove the absence of mocks and literals, but it cannot judge whether focus *looks* right or whether a slide feels fast enough.

## Usage

```bash
cd console-launcher
python3 skills/design-review/scripts/audit_ui.py
```

| Flag | Effect |
| --- | --- |
| `--root PATH` | audit a different project root |
| `--quiet` | print only the summary line |

Exit codes: `0` clean, `1` violations, `2` wrong path.

## Rules

### `mock` — invariant 1

| Pattern | Why it fails |
| --- | --- |
| `TODO`, `FIXME`, `XXX`, `HACK` | incomplete code shipped |
| `placeholder`, `mock`, `lorem ipsum` | fabricated content |
| `"GTA"`, `"FIFA"`, `"Fortnite"`, `"Minecraft"`, `"Call of Duty"`, `"Zelda"`, `"Mario Kart"`, `"Cyberpunk"` | hardcoded game names — the app list must come from `PackageManager` |

False positives are rare. If a legitimate string trips `mock`, rename the identifier rather than suppressing the check.

### `literal` — invariant 2

| Pattern | Exception |
| --- | --- |
| `Color(0x…)` | allowed only in `ui/theme/Theme.kt` |
| `Color.Red` / `Blue` / `Gray` / … | allowed only with `.copy(alpha = …)` on the same line |
| `fontSize = <number>` | allowed only in `ui/theme/Theme.kt` |
| `.shadow(` | never allowed |

### `interaction` — invariant 3

| Pattern | Exception |
| --- | --- |
| `.clickable(` | allowed only in `ui/ConsoleModifiers.kt` |

A raw `clickable` does not translate `KEYCODE_BUTTON_A`, so the element silently stops responding to a controller.

### `perf`

| Pattern | Meaning |
| --- | --- |
| `asImageBitmap()` without `remember` | allocates a wrapper on every recomposition |
| `items(` / `itemsIndexed(` without `key =` in the same 3-line window | unstable recycling, focus lands on the wrong card |
| `packageManager` / `getApplicationInfo` / `DataStore` / `.generate()` outside a repository, `SystemController`, `SoundEngine`, `MainActivity`, or a `LaunchedEffect` | I/O on the composition thread |

The I/O check is a heuristic: it matches an API name on a line that is not itself a `LaunchedEffect`. A call inside a `LaunchedEffect` block on a later line will pass, which is the common correct shape.

### `content`

Emoji inside a line that also contains a `"`. Icons must be `Icons.Rounded.*`.

## What it cannot check

Run these manually (blocks 5–7 of the review):

- Whether focus is *visible* (it only knows focus is not raw `clickable`).
- Whether animations feel right, or their duration against the motion table.
- Whether all three list states exist.
- Whether the controller actually works on hardware.
- Whether a packaged icon is the real one from `PackageManager`.

## Adding a rule

1. Add the regex constant at the top.
2. Add the check inside the matching `check_*` method.
3. Add it to the table above.
4. Run the script against the current tree — a new rule must pass on `main` before it can gate a PR.
