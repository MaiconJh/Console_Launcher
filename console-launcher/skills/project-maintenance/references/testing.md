# Testing

## What gets a test

| Kind | Tested | Why |
| --- | --- | --- |
| Pure serialization (`RecentsCodec`) | ✅ JVM | no Android dependency, high regression risk |
| Derived logic (`shelfOf`) | ✅ JVM | the shelf rule is the core product behaviour |
| Formatting (`Formatters`) | ✅ JVM | edge cases around epochs and "há X min" |
| Repositories hitting `PackageManager` | ⚠️ device | needs a real package set |
| `SystemController` | ⚠️ device | needs real `AudioManager` / `BatteryManager` |
| Compose UI | ⚠️ device | needs `createComposeRule` on hardware or emulator |
| Sound engine | ⚠️ device | audio output is not assertable headlessly |

**Rule:** if pure logic can be extracted so it *can* be tested, extract it. `RecentsCodec` exists precisely because serialization was buried in `SettingsRepository` and was therefore untestable.

## Running

```bash
cd console-launcher
gradle :app:testReleaseUnitTest
```

Human-readable result:

```bash
grep -o 'tests="[0-9]*" skipped="[0-9]*" failures="[0-9]*" errors="[0-9]*"' \
  app/build/test-results/testReleaseUnitTest/*.xml
```

Expected on `main`: `tests="5" skipped="0" failures="0" errors="0"`.

`./build.sh` runs the suite, so a red test blocks the APK.

## Writing a test

Location mirrors the source package:

```
app/src/test/java/com/consolelauncher/data/RecentsCodecTest.kt
```

Shape:

```kotlin
class RecentsCodecTest {

    @Test
    fun `decode de string vazia retorna lista vazia`() {
        assertTrue(RecentsCodec.decode("").isEmpty())
    }

    @Test
    fun `push respeita o limite maximo de itens`() {
        val full = (1..RecentsCodec.MAX_RECENTS).map { RecentEntry("pkg$it", it.toLong()) }
        val updated = RecentsCodec.push(full, "novo", 999L)
        assertEquals(RecentsCodec.MAX_RECENTS, updated.size)
    }
}
```

Notes:

- Backtick method names are allowed on JVM unit tests (not on instrumented ones).
- `internal` declarations in `main` are visible to `test` because they share a module.
- Do not add `Robolectric` unless something genuinely needs a `Context`; the suite runs in milliseconds today and should stay that way.

## Dependencies

```kotlin
testImplementation("junit:junit:4.13.2")
testImplementation("org.json:json:20240303")
```

Keep the test classpath minimal. Every added dependency slows the build for the whole team.

## What a test must not do

- Depend on the device package set, locale, or clock — tests would be flaky.
- Assert on animation timing — that is a design review concern.
- Mock the SUT. If the code needs a mock of itself, the seam is wrong.

## Regression policy

When a bug is found in pure logic, add the failing case **before** the fix, then make it pass. Current suite already encodes: empty input, round-trip fidelity, corrupted entries, dedupe-on-push, capacity cap.
