#!/usr/bin/env bash
set -euo pipefail

root=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
tools_dir=${QUICKLAUNCH_TOOLS_DIR:-"$root/../quicklaunch-tools"}
mkdir -p "$tools_dir"
tools_dir=$(cd "$tools_dir" && pwd)
export JAVA_HOME="$tools_dir/zulu21.44.17-ca-jdk21.0.8-linux_x64"
export ANDROID_HOME="$tools_dir/android-sdk"
export GRADLE_USER_HOME="$tools_dir/gradle"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"

if [[ ${HTTPS_PROXY:-} =~ ^http://([a-zA-Z0-9.-]+):([0-9]+)/?$ ]]; then
  proxy_host=${BASH_REMATCH[1]}
  proxy_port=${BASH_REMATCH[2]}
  export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:-} -Dhttps.proxyHost=$proxy_host -Dhttps.proxyPort=$proxy_port -Dhttp.proxyHost=$proxy_host -Dhttp.proxyPort=$proxy_port"
  if [[ -r /etc/ssl/certs/java/cacerts ]]; then
    export JAVA_TOOL_OPTIONS="$JAVA_TOOL_OPTIONS -Djavax.net.ssl.trustStore=/etc/ssl/certs/java/cacerts"
  fi
fi

tmp=$(mktemp -d "$tools_dir/.setup.XXXXXXXX")
trap 'rm -rf "$tmp"' EXIT
if [[ ! -x "$JAVA_HOME/bin/javac" ]]; then
  curl -fLsS --retry 3 https://cdn.azul.com/zulu/bin/zulu21.44.17-ca-jdk21.0.8-linux_x64.tar.gz -o "$tmp/jdk.tar.gz"
  tar -xzf "$tmp/jdk.tar.gz" -C "$tools_dir"
fi
sdkmanager="$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager"
if [[ ! -x "$sdkmanager" ]]; then
  curl -fLsS --retry 3 https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -o "$tmp/android.zip"
  unzip -q "$tmp/android.zip" -d "$tmp"
  mkdir -p "$ANDROID_HOME/cmdline-tools"
  mv "$tmp/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"
fi
"$sdkmanager" --sdk_root="$ANDROID_HOME" --licenses
"$sdkmanager" --sdk_root="$ANDROID_HOME" 'platforms;android-36' 'build-tools;35.0.0' 'platform-tools'
cd "$root"
dist_url=$(sed -n 's/^distributionUrl=//p' gradle/wrapper/gradle-wrapper.properties | tr -d '\\')
dist_name=${dist_url##*/}
dist_hash=$(python3 - "$dist_url" <<'PYTHON'
import hashlib
import sys

value = int.from_bytes(hashlib.md5(sys.argv[1].encode()).digest(), "big")
digits = ""
while value:
    value, digit = divmod(value, 36)
    digits = "0123456789abcdefghijklmnopqrstuvwxyz"[digit] + digits
print(digits or "0")
PYTHON
)
dist_dir="$GRADLE_USER_HOME/wrapper/dists/${dist_name%.zip}/$dist_hash"
if [[ ! -f "$dist_dir/$dist_name.ok" ]]; then
  curl -fLsS --retry 3 "$dist_url" -o "$tmp/$dist_name"
  checksum=$(curl -fLsS --retry 3 "$dist_url.sha256")
  printf '%s  %s\n' "$checksum" "$tmp/$dist_name" | sha256sum -c
  mkdir -p "$dist_dir"
  mv "$tmp/$dist_name" "$dist_dir/"
fi
if (($#)); then
  ./gradlew "$@"
else
  ./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease --no-daemon
fi
