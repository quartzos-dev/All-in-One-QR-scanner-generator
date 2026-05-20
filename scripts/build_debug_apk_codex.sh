#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SDK_ROOT="${ANDROID_SDK_ROOT:-/workspace/android-sdk}"
JAVA_HOME_DEFAULT="/root/.local/share/mise/installs/java/17.0.2"
JAVA_HOME="${JAVA_HOME:-$JAVA_HOME_DEFAULT}"

export ANDROID_SDK_ROOT="$SDK_ROOT"
export ANDROID_HOME="$SDK_ROOT"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$SDK_ROOT/cmdline-tools/latest/bin:$SDK_ROOT/platform-tools:$PATH"

mkdir -p "$SDK_ROOT"

if [[ ! -x "$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager" ]]; then
  TMP_DIR="$(mktemp -d)"
  trap 'rm -rf "$TMP_DIR"' EXIT

  curl -fsSL "https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip" -o "$TMP_DIR/cmdline-tools.zip"
  mkdir -p "$SDK_ROOT/cmdline-tools"
  unzip -q "$TMP_DIR/cmdline-tools.zip" -d "$TMP_DIR"
  rm -rf "$SDK_ROOT/cmdline-tools/latest"
  mv "$TMP_DIR/cmdline-tools" "$SDK_ROOT/cmdline-tools/latest"
fi

(while true; do printf "y\n"; done) | sdkmanager --licenses >/dev/null || true
sdkmanager \
  "platform-tools" \
  "platforms;android-34" \
  "build-tools;34.0.0"

cat > "$ROOT_DIR/local.properties" <<LOCALPROPS
sdk.dir=$SDK_ROOT
LOCALPROPS

cd "$ROOT_DIR"
gradle --stop >/dev/null 2>&1 || true
gradle --no-daemon -Dorg.gradle.java.home="$JAVA_HOME" :app:assembleDebug

echo "APK built at: $ROOT_DIR/app/build/outputs/apk/debug/app-debug.apk"
