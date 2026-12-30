#!/usr/bin/env bash
# Run from the repository root in a fresh checkout after bundleRelease.
set -euo pipefail
bundle=app/build/outputs/bundle/release/app-release.aab
bash scripts/check-internal-bundle.sh "$bundle" >&2
revision=$(unzip -p "$bundle" base/root/META-INF/version-control-info.textproto |
    awk -F '"' '/^[[:space:]]*revision:/ {print $2}')
head_sha=$(git rev-parse --verify HEAD)
if [[ "$revision" != "$head_sha" || "$revision" != "${GITHUB_SHA:-$head_sha}" ]]; then
    echo "Bundle revision differs from checkout or run. Rebuild in a fresh clone." >&2
    exit 1
fi

# Fail on an existing directory so an earlier bundle cannot be uploaded too.
mkdir -p build
mkdir build/play-unsigned
name="LifeIsShort-$APP_VERSION_NAME-$APP_VERSION_CODE-UNSIGNED.aab"
cp "$bundle" "build/play-unsigned/$name"
cd build/play-unsigned
sha256sum "$name" > "$name.sha256"
sha256sum --check "$name.sha256" >&2
printf '### Unsigned internal bundle\n\nSource commit: `%s`\n\n    ' "$revision"
cat "$name.sha256"
