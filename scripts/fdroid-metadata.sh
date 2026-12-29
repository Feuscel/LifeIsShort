#!/usr/bin/env bash
# Print an fdroiddata recipe for a public, signed GitHub release.
set -euo pipefail
tag=${1:?Usage: bash scripts/fdroid-metadata.sh vX.Y.Z path/to/signed.apk}
apk=${2:?Missing release APK}
[[ "$tag" =~ ^v[0-9]+\.[0-9]+\.[0-9]+$ ]] || { echo "Expected a stable tag" >&2; exit 1; }
commit=$(git rev-parse --verify "refs/tags/$tag^{commit}")
template=distribution/fdroid/dev.feuscel.lifeisshort.yml.in
cert=$(awk '/^AllowedAPKSigningKeys:/ {print $2}' "$template")
signers=$(apksigner verify --print-certs "$apk")
actual=$(awk '/certificate SHA-256 digest:/ {print $NF}' <<< "$signers")
[[ -n "$cert" && "$actual" == "$cert" ]] || { echo "Unexpected signer" >&2; exit 1; }
info=$(aapt dump badging "$apk")
line=${info%%$'\n'*}
code=$(sed -n "s/^package: name='dev[.]feuscel[.]lifeisshort' versionCode='\\([0-9]*\\)' .*/\\1/p" <<< "$line")
[[ "$code" =~ ^[1-9][0-9]*$ && "$line" == *" versionName='${tag#v}' "* ]] ||
    { echo "Unexpected package, version or code" >&2; exit 1; }
revision=$(unzip -p "$apk" META-INF/version-control-info.textproto |
    awk -F '"' '/^[[:space:]]*revision:/ {print $2}')
[[ "$revision" == "$commit" ]] || { echo "APK revision does not match $tag" >&2; exit 1; }
sed -e "s/@VERSION@/${tag#v}/g" -e "s/@CODE@/$code/g" -e "s/@COMMIT@/$commit/g" "$template"
