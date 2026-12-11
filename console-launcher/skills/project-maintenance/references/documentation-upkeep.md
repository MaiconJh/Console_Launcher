# Documentation upkeep

Four layers of documentation exist. Each answers a different question, and each has a different drift risk.

| Layer | Answers | Drift risk | Updated by |
| --- | --- | --- | --- |
| `README.md` | What is this, how do I run it? | low | release |
| `docs/UI-VISUAL-STANDARD.md` | How must it *look*? | **high** | every visual change |
| `docs/ARCHITECTURE.md` | How is it *built*? | medium | every structural change |
| `skills/*/SKILL.md` + `references/` | How must I *do* this task? | high | every workflow change |

## Why the standard is duplicated

The visual standard exists in two places on purpose:

- **`docs/UI-VISUAL-STANDARD.md`** — one linear document, good for reading top to bottom, good for humans onboarding.
- **`skills/applying-visual-standard/references/*.md`** — split by topic, so an agent loads only `palette.md` when choosing colors and only `motion-and-depth.md` when tuning animation.

**When a token changes, update both.** The skill references are the operational copy; the standard is the narrative copy. Divergence between them is a defect.

## The update workflow

1. Make the code change.
2. Ask "does this change any documented value?" If no, commit.
3. If yes, edit **every** affected location from the matrix in `SKILL.md`.
4. Run `git diff --stat` — a token change should touch code **and** docs in the same commit.
5. Run the audit script; a documentation-only change must not break it.

## Commit message for doc changes

```
docs: <what>

- which file
- why it diverged or what new decision it records
```

If the change *introduces* a token or a rule, the body must justify it in one sentence.

## Anti-drift checks

```bash
# Are the palettes still identical between doc and skill reference?
grep -o "#[0-9A-F]\{6\}" docs/UI-VISUAL-STANDARD.md | sort -u > /tmp/doc.txt
grep -o "#[0-9A-F]\{6\}" skills/applying-visual-standard/references/palette.md | sort -u > /tmp/skill.txt
diff /tmp/doc.txt /tmp/skill.txt && echo "palettes in sync"

# Do documented durations still match the code?
grep -rho "tween([0-9]*)" app/src/main/java | sort -u
```

Run these before a release. A mismatch means someone changed one copy and forgot the other.

## What not to document

- Values that change per device (screen size, density).
- Speculative plans in present tense. Use "planned (not implemented)" explicitly — as `docs/ARCHITECTURE.md` does for the professional audio system.
- Generated output (`build/`, APK).
- Anything already enforced by the audit script; link to the script instead of restating the rules.

## Honesty requirement

Documentation must never claim a capability the code does not have. If a feature is specified but unimplemented, mark it **não implementado** and say so in the same paragraph that describes it. A reader who trusts a false doc wastes more time than a reader who finds no doc at all.
