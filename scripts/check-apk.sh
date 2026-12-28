#!/usr/bin/env bash
# Run from the repository root with the Android SDK installed.
set -euo pipefail
apk=${1:?Pass an APK path}
aapt=$(find "${ANDROID_HOME:?}/build-tools" -type f -name aapt | sort -V | tail -1)
permissions=$("$aapt" dump permissions "$apk")
manifest=$("$aapt" dump xmltree "$apk" AndroidManifest.xml)
metadata=$("$aapt" dump badging "$apk")
package=${metadata%%$'\n'*}
echo "$package"
[[ "$package" == "package: name='dev.feuscel.lifeisshort' "* ]]
if [[ -n "${APP_VERSION_NAME:-}" ]]; then
    [[ "$package" == *" versionName='$APP_VERSION_NAME' "* ]] || { echo "Unexpected version name"; exit 1; }
    [[ "$package" == *" versionCode='${APP_VERSION_CODE:?}' "* ]] || { echo "Unexpected version code"; exit 1; }
fi
if grep '^uses-permission' <<< "$permissions" | grep -Fvx "uses-permission: name='dev.feuscel.lifeisshort.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION'"; then
    echo "Unexpected permission. Review the privacy policy and Play declarations."
    exit 1
fi
grep -q 'android.permission.BIND_ACCESSIBILITY_SERVICE' <<< "$manifest"
# Release builds can shorten resource paths. Resolve the name through the APK table.
resources=$("$aapt" dump --values resources "$apk")
check_policy() {
    local config=$1 directory=$2 policy
    policy=$(awk -v target="$config:" '
        $1 == "config" { current = $2 }
        current == target && /:raw\/privacy: t=/ { getline; split($0, fields, "\""); print fields[2] }
    ' <<< "$resources")
    [[ "$policy" == res/* ]] || { echo "Missing privacy policy for $config"; exit 1; }
    unzip -p "$apk" "$policy" | cmp - "app/src/main/res/$directory/privacy.txt"
}
check_policy '(default)' raw
check_policy fr raw-fr
