# Skills

Agent Skills for Console Launcher, following the Anthropic Agent Skills format: a `SKILL.md` with YAML frontmatter (`name`, `description`), progressive disclosure through `references/`, executable helpers in `scripts/`, and copy-paste scaffolds in `assets/`.

## Format contract

Every skill obeys the same rules:

1. **`SKILL.md` is the entry point.** Frontmatter carries `name` (kebab-case, matching the directory) and `description` (what it does *and* when to use it, so an agent can decide from the description alone).
2. **`SKILL.md` stays short.** It holds the workflow and the non-negotiables. Detail moves to `references/`.
3. **`references/` holds one file per topic.** Loaded on demand — an agent styling a color reads `palette.md`, not the whole standard.
4. **`scripts/` holds executable checks.** Deterministic verification instead of prose the agent must interpret.
5. **`assets/` holds files meant to be copied**, not read.

Progressive disclosure is the point: the description decides *whether*, `SKILL.md` decides *how*, `references/` answers *details*.

## Index

| Skill | Description (trigger) | Resources |
| --- | --- | --- |
| [`applying-visual-standard`](applying-visual-standard/SKILL.md) | Style, restyle, or review any Compose UI — colors, type, spacing, radii, motion, glass treatment, focus | 6 references |
| [`creating-screens`](creating-screens/SKILL.md) | Build a new screen, side panel, modal, or internal section — surface classification, overlay skeleton, three states, focus | 2 references + 1 asset |
| [`creating-components`](creating-components/SKILL.md) | Create or modify a component in `ui/components` — 80% reuse rule, canonical signature, tokens, 60/120 FPS rules | 2 references + 1 asset |
| [`design-review`](design-review/SKILL.md) | Audit a UI change before merge — 7 blocks, automated script plus manual controller checks | 1 reference + 1 script |
| [`project-maintenance`](project-maintenance/SKILL.md) | Build, test, commit, release, keep docs in sync, report what was verified | 3 references |

## Tree

```
skills/
├── README.md
├── applying-visual-standard/
│   ├── SKILL.md
│   └── references/
│       ├── palette.md
│       ├── typography-and-layout.md
│       ├── motion-and-depth.md
│       ├── components.md
│       ├── interaction.md
│       └── anti-patterns.md
├── creating-screens/
│   ├── SKILL.md
│   ├── references/
│   │   ├── focus-patterns.md
│   │   └── state-modelling.md
│   └── assets/
│       └── OverlayTemplate.kt
├── creating-components/
│   ├── SKILL.md
│   ├── references/
│   │   ├── performance.md
│   │   └── reuse-decisions.md
│   └── assets/
│       └── ComponentTemplate.kt
├── design-review/
│   ├── SKILL.md
│   ├── references/
│   │   └── audit-checks.md
│   └── scripts/
│       └── audit_ui.py
└── project-maintenance/
    ├── SKILL.md
    └── references/
        ├── build-and-release.md
        ├── testing.md
        └── documentation-upkeep.md
```

## Which skill for which task

```
Styling something?          → applying-visual-standard
Building a new surface?     → creating-screens
Building a reusable piece?  → creating-components
Reviewing before merge?     → design-review
Building / releasing?       → project-maintenance
```

The skills compose: `creating-screens` and `creating-components` both defer to `applying-visual-standard` for token values, and both end by invoking `design-review` on the result.

## Precedence

1. `docs/UI-VISUAL-STANDARD.md` wins over personal preference.
2. Production code wins over a stale document — but then fix the document in the same commit.
3. If a skill conflicts with the standard, the standard wins and the skill is corrected.

## The three invariants

Every skill enforces the same three. A change violating one is wrong regardless of how good it looks.

1. **Zero mocks** — every visible datum traces to `PackageManager`, `BatteryManager`, `AudioManager`, `ConnectivityManager`, `BluetoothAdapter`, the system clock, or `DataStore`.
2. **Zero literal design values** — color, type, space, radius and duration come from tokens.
3. **Focus always visible** — every interactive element works with gamepad *and* touch, with an unmistakable focus state.

## Running the audit

```bash
cd console-launcher
python3 skills/design-review/scripts/audit_ui.py
```

Exit `0` = clean, `1` = violations. Required before any release.

## Adding a skill

1. Create `skills/<kebab-name>/SKILL.md`.
2. Frontmatter: `name` (must equal the directory name) and a `description` that states both the capability and the trigger.
3. Keep `SKILL.md` under ~150 lines; push detail into `references/<topic>.md`.
4. Add executable checks to `scripts/`; add copyable files to `assets/`.
5. Register it in the index and tree above.
6. Commit with area `skills:`.

## Reference documents

| Document | Content |
| --- | --- |
| [`../docs/UI-VISUAL-STANDARD.md`](../docs/UI-VISUAL-STANDARD.md) | Authoritative visual specification (narrative form) |
| [`../docs/ARCHITECTURE.md`](../docs/ARCHITECTURE.md) | Layers, contracts, data flow, decisions |
| [`../README.md`](../README.md) | Overview, permissions, install |
