#!/usr/bin/env bash
set -euo pipefail

apk=$1
aapt="${ANDROID_HOME:?}/build-tools/35.0.0/aapt"
temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT

"$aapt" dump permissions "$apk" | tee "$temp/permissions"
"$aapt" dump xmltree "$apk" AndroidManifest.xml > "$temp/manifest"
if grep -Ei 'BIND_ACCESSIBILITY_SERVICE|android\.accessibilityservice|KeyboardShortcutService|ShortcutDisclosureActivity|android:debuggable.*0xffffffff' "$temp/manifest"; then
  exit 1
fi
diff -u <(printf '%s\n' \
  android.permission.ACCESS_NETWORK_STATE \
  android.permission.INTERNET \
  android.permission.PACKAGE_USAGE_STATS \
  android.permission.RECEIVE_BOOT_COMPLETED \
  android.permission.SYSTEM_ALERT_WINDOW \
  com.android.alarm.permission.SET_ALARM \
  com.saeed.quicklaunch.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION) \
  <(sed -n "s/^uses-permission: name='\([^']*\)'.*/\1/p" "$temp/permissions" | LC_ALL=C sort)
"$aapt" dump badging "$apk" > "$temp/badging"
grep -F "package: name='com.saeed.quicklaunch' versionCode='14' versionName='1.2.0'" "$temp/badging"
grep -Fx "sdkVersion:'26'" "$temp/badging"
grep -Fx "targetSdkVersion:'36'" "$temp/badging"
