#!/usr/bin/env bash
set -euo pipefail

ANDROID_SDK_DIR="/opt/android-sdk"
CMDLINE_TOOLS_URL="https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"

echo "==> Installing Android SDK into ${ANDROID_SDK_DIR}..."
sudo mkdir -p "${ANDROID_SDK_DIR}/cmdline-tools"
sudo chown -R "$(whoami)" "${ANDROID_SDK_DIR}"

if [ ! -x "${ANDROID_SDK_DIR}/cmdline-tools/latest/bin/sdkmanager" ]; then
  TMP_ZIP="/tmp/android-cmdline-tools.zip"
  curl -fsSL "${CMDLINE_TOOLS_URL}" -o "${TMP_ZIP}"
  unzip -q "${TMP_ZIP}" -d "${ANDROID_SDK_DIR}/cmdline-tools"
  mv "${ANDROID_SDK_DIR}/cmdline-tools/cmdline-tools" "${ANDROID_SDK_DIR}/cmdline-tools/latest"
  rm -f "${TMP_ZIP}"
fi

export ANDROID_HOME="${ANDROID_SDK_DIR}"
export ANDROID_SDK_ROOT="${ANDROID_SDK_DIR}"
export PATH="${PATH}:${ANDROID_SDK_DIR}/cmdline-tools/latest/bin:${ANDROID_SDK_DIR}/platform-tools"

echo "==> Accepting Android SDK licenses and installing platform 35 + build-tools 35.0.0..."
yes | sdkmanager --licenses >/dev/null || true
sdkmanager \
  "platform-tools" \
  "platforms;android-35" \
  "build-tools;35.0.0"

echo "sdk.dir=${ANDROID_SDK_DIR}" > local.properties

chmod +x ./gradlew || true

echo "==> Environment verification:"
java -version
sdkmanager --list_installed
echo "==> Android Codespaces environment ready! Run './gradlew assembleDebug' to build."
