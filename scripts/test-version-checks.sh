#!/usr/bin/env bash
set -euo pipefail
apk=${1:?Pass a CI debug APK}
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
reject() {
    if "$@" >"$tmp/log" 2>&1; then
        echo "Unexpected success: $*" >&2
        exit 1
    fi
}
python3 scripts/test-kit.py "$apk" "$tmp"
stem="LifeIsShort-$APP_VERSION_NAME-$APP_VERSION_CODE-debug"
(
    cd "$tmp/$stem"
    sha256sum -c "$stem.sha256"
    grep -Fq "LifeIsShort $APP_VERSION_NAME ($APP_VERSION_CODE)" "$stem.html"
    grep -Fq "$stem.apk" "$stem.html"
)
reject env -u APP_VERSION_NAME bash scripts/check-apk.sh "$apk"
reject env APP_VERSION_NAME=0.0.0-wrong.1 bash scripts/check-apk.sh "$apk"
reject env APP_VERSION_CODE=2 bash scripts/check-apk.sh "$apk"
reject env APP_VERSION_NAME=1.2.3 bash scripts/check-version.sh debug
export APP_VERSION_NAME=1.4.0-internal.1 APP_VERSION_CODE=8
bash scripts/check-version.sh internal
export GITHUB_REF_NAME=v1.4.0 APP_VERSION_NAME=1.4.0
reject bash scripts/check-version.sh release
export APP_VERSION_CODE=9
(
    cd "$tmp"
    git init -q
    git -c user.name=Test -c user.email=test@example.invalid commit --allow-empty -qm fixture
    git tag v1.3.9
    git tag "$GITHUB_REF_NAME"
    bash "$OLDPWD/scripts/check-version.sh" release
    git tag v1.10.0
    reject bash "$OLDPWD/scripts/check-version.sh" release
)
reject env GITHUB_REF_NAME=v1.4.1 bash scripts/check-version.sh release
reject env APP_VERSION_CODE=2100000001 bash scripts/check-version.sh release
reject bash scripts/check-version.sh internal
