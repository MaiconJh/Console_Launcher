# Build and release

## Prerequisites

| Tool | Version | Notes |
| --- | --- | --- |
| JDK | 17 | `JAVA_HOME` must point to it |
| Android SDK | platform 35 | `ANDROID_HOME` |
| Build tools | 35.0.0 | ships with the platform |
| Gradle | 8.9 | provided by `build.sh` lookup |

`local.properties` must contain:

```properties
sdk.dir=/home/user/android-sdk
```

It is gitignored — every fresh clone recreates it.

## build.sh

```bash
#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

export ANDROID_HOME="${ANDROID_HOME:-/home/user/android-sdk}"
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-$ANDROID_HOME}"
export JAVA_HOME="${JAVA_HOME:-$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")}"

GRADLE_BIN="${GRADLE_BIN:-gradle}"
if [ ! -x "$GRADLE_BIN" ] && [ -x /home/user/tools/gradle-8.9/bin/gradle ]; then
  GRADLE_BIN=/home/user/tools/gradle-8.9/bin/gradle
fi

# keystore generated on first run
if [ ! -f keystore/console-launcher.jks ]; then
  keytool -genkeypair -v -keystore keystore/console-launcher.jks \
    -keyalg RSA -keysize 2048 -validity 10950 \
    -alias console -storepass consolelauncher -keypass consolelauncher \
    -dname "CN=Console Launcher, OU=Console, O=Console, L=Console, ST=Console, C=BR"
fi

"$GRADLE_BIN" --no-daemon :app:testReleaseUnitTest :app:assembleRelease

APK="app/build/outputs/apk/release/app-release.apk"
echo "APK: $(realpath "$APK")"
ls -lh "$APK"
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify "$APK" && echo "Assinatura: OK"
```

## Signing

`app/build.gradle.kts` declares a `console` signing config pointing at `keystore/console-launcher.jks`.

The keystore **is committed**, deliberately: this is a personal launcher, not a Play Store release, and reproducible builds matter more than key secrecy. Credentials: store/key password `consolelauncher`, alias `console`.

If this ever ships publicly, generate a private keystore, add it to `.gitignore`, and inject credentials from environment variables.

## Verifying the artifact

```bash
BT=$ANDROID_HOME/build-tools/35.0.0
$BT/aapt2 dump badging app/build/outputs/apk/release/app-release.apk | head -20
$BT/apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```

Confirm in `badging`: `package: name='com.consolelauncher'`, `targetSdkVersion:'35'`, `application-label:'Console Launcher'`, landscape feature implied.

Confirm in the manifest dump:

```bash
$BT/aapt2 dump xmltree app/build/outputs/apk/release/app-release.apk --file AndroidManifest.xml \
  | grep -E "category|screenOrientation"
```

Expect `android.intent.category.HOME`, `DEFAULT`, `LAUNCHER` and `screenOrientation=6` (`sensorLandscape`).

## Install

```bash
adb install -r console-launcher/app/build/outputs/apk/release/app-release.apk
```

Set as default home: Settings → Apps → Default apps → Home app → **Console Launcher**. On some OEM builds the chooser appears when pressing Home.

## Clean build

```bash
cd console-launcher
rm -rf build app/build .gradle .kotlin
./build.sh
```

## Known build errors

| Error | Cause | Fix |
| --- | --- | --- |
| `Unresolved reference 'fillMaxSize'` | missing layout import after a refactor | add `androidx.compose.foundation.layout.fillMaxSize` |
| `Unresolved reference 'graphicsLayer'` | missing draw import | add `androidx.compose.ui.graphics.graphicsLayer` |
| `Argument type mismatch: Double vs Float` | literal `0.30` passed to a `Float` parameter | write `0.30f` |
| `SDK location not found` | `local.properties` missing | create it with `sdk.dir=…` |
| `Unsupported class file major version` | JDK newer than the AGP supports | use JDK 17 |
| Build hangs with no error | corrupted Gradle cache | clean build (above) |
| `Duplicate JVM target` | Kotlin/Java mismatch | both must be 17 |

## Version bumping

In `app/build.gradle.kts`:

```kotlin
defaultConfig {
    versionCode = 2        // +1 every release
    versionName = "1.1.0"  // semantic
}
```

`versionCode` must strictly increase or `adb install -r` refuses the update.
