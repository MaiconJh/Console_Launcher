#!/usr/bin/env bash
# Build do APK assinado do Console Launcher.
# Requisitos: JDK 17 e Android SDK com platform 35.
set -euo pipefail

cd "$(dirname "$0")"

export ANDROID_HOME="${ANDROID_HOME:-/home/user/android-sdk}"
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-$ANDROID_HOME}"
export JAVA_HOME="${JAVA_HOME:-$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")}"

GRADLE_BIN="${GRADLE_BIN:-gradle}"
if [ ! -x "$GRADLE_BIN" ] && [ -x /home/user/tools/gradle-8.9/bin/gradle ]; then
  GRADLE_BIN=/home/user/tools/gradle-8.9/bin/gradle
fi

if [ ! -f keystore/console-launcher.jks ]; then
  echo ">> Gerando keystore de release"
  keytool -genkeypair -v \
    -keystore keystore/console-launcher.jks \
    -keyalg RSA -keysize 2048 -validity 10950 \
    -alias console -storepass consolelauncher -keypass consolelauncher \
    -dname "CN=Console Launcher, OU=Console, O=Console, L=Console, ST=Console, C=BR"
fi

"$GRADLE_BIN" --no-daemon :app:testReleaseUnitTest :app:assembleRelease

APK="app/build/outputs/apk/release/app-release.apk"
echo
echo "APK: $(realpath "$APK")"
ls -lh "$APK"
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify "$APK" && echo "Assinatura: OK"
