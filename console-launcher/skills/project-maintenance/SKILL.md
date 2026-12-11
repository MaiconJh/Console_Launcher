---
name: project-maintenance
description: Builds, tests, commits, releases, and keeps documentation in sync for the Console Launcher Android project. Use when running a build or signing an APK, adding or fixing unit tests, writing a commit message, cutting a release, updating the visual standard or architecture docs, or reporting what was and was not verified. Covers the Gradle build script, test conventions, commit format, the doc-update matrix, and the honest validation state of this environment.
license: MIT
---

# Project maintenance

## Build

```bash
cd console-launcher
./build.sh
```

The script resolves `ANDROID_HOME` / `JAVA_HOME`, generates the release keystore if missing, runs `testReleaseUnitTest` + `assembleRelease`, then verifies the signature with `apksigner`.

Output: `app/build/outputs/apk/release/app-release.apk`

Prerequisites and troubleshooting: `references/build-and-release.md`.

## Tests

```bash
cd console-launcher
gradle :app:testReleaseUnitTest      # build.sh already runs this
```

Results land in `app/build/test-results/testReleaseUnitTest/`.

**Rule:** pure logic and serialization get JVM tests. Anything depending on `PackageManager`, `AudioManager`, or `BatteryManager` is verified on a device — and must be declared as **não validado** when no device is available. Never claim a device test that did not happen.

Current coverage: `RecentsCodecTest`, 5 cases (empty decode, round-trip, corrupted entries, dedupe, cap).

Test conventions: `references/testing.md`.

## Commit format

```
<area>: <what changed>

- detail
- detail
```

Areas: `ui`, `audio`, `data`, `system`, `docs`, `skills`, `build`.

One commit per intent. Do not mix a UI refactor with a new audio feature.

## The doc-update matrix

This is the most important rule here. Documentation and code change in the **same commit**.

| You changed | Update |
| --- | --- |
| theme color token | `docs/UI-VISUAL-STANDARD.md` §2 + `skills/applying-visual-standard/references/palette.md` |
| type scale | standard §3 + `references/typography-and-layout.md` |
| spacing / fixed geometry | standard §4 + `references/typography-and-layout.md` |
| corner radius | standard §5 + `references/typography-and-layout.md` |
| animation duration | standard §7 + `references/motion-and-depth.md` |
| component in `ui/components/` | standard §8 + component inventory in `skills/creating-components/SKILL.md` |
| key map | standard §9 + `references/interaction.md` |
| new layer / repository / service | `docs/ARCHITECTURE.md` |
| new permission | `README.md` + `docs/ARCHITECTURE.md` |
| new sound cue | `docs/ARCHITECTURE.md` §9 + `references/interaction.md` |
| new skill | `skills/README.md` |

Stale documentation is worse than absent documentation — it actively misleads. If you cannot update the doc in the same commit, do not make the change.

### Adding a token

Justify it in one sentence in the commit body: why no existing token serves. If you cannot, the token is unnecessary.

## Release checklist

- [ ] `./build.sh` green (build + tests + signature)
- [ ] `python3 skills/design-review/scripts/audit_ui.py` returns `RESULT: PASS`
- [ ] `versionCode` bumped in `app/build.gradle.kts`
- [ ] `versionName` updated
- [ ] `README.md` reflects reality
- [ ] Docs match code
- [ ] Nothing described as working that was only compiled

## Honest validation state

This environment has **no `/dev/kvm`**, so Android cannot be emulated.

| Verification | Possible here |
| --- | --- |
| Compile | ✅ `./build.sh` |
| Final manifest (`aapt2 dump badging`) | ✅ |
| Signature (`apksigner verify`) | ✅ |
| JVM unit tests | ✅ |
| Static audit of mocks/literals | ✅ |
| List real installed apps | ❌ needs device |
| Launch a game | ❌ needs device |
| Volume / brightness sliders | ❌ needs device |
| Gamepad navigation | ❌ needs device |

**Never describe compiled code as "working".** Say: "compiles and is signed; runtime not validated on device."

## Git

Remote is `origin` → `github.com/MaiconJh/Console_Launcher`.

```bash
cd /home/user/webapp
git add -A
git commit -m "docs: ..."
git push origin master
```

Never force-push. Never rewrite published history.

## Repository layout

```
webapp/
└── console-launcher/
    ├── README.md
    ├── build.sh
    ├── docs/
    │   ├── UI-VISUAL-STANDARD.md
    │   └── ARCHITECTURE.md
    ├── skills/
    │   ├── README.md
    │   ├── applying-visual-standard/   SKILL.md + references/
    │   ├── creating-screens/           SKILL.md + references/ + assets/
    │   ├── creating-components/        SKILL.md + references/ + assets/
    │   ├── design-review/              SKILL.md + references/ + scripts/
    │   └── project-maintenance/        SKILL.md + references/
    ├── keystore/
    └── app/src/{main,test}/java/com/consolelauncher/
```

## Where the detail lives

| Need | File |
| --- | --- |
| Gradle setup, signing, build errors | `references/build-and-release.md` |
| Test conventions and what to test | `references/testing.md` |
| Documentation upkeep workflow | `references/documentation-upkeep.md` |
