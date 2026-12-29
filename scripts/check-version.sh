#!/usr/bin/env bash
# Validate expected inputs before comparing the packaged manifest.
set -euo pipefail
name=${APP_VERSION_NAME:?Set APP_VERSION_NAME}
code=${APP_VERSION_CODE:?Set APP_VERSION_CODE}
stable='(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)'
[[ "$code" =~ ^[1-9][0-9]{0,9}$ && "$code" -le 2100000000 ]] ||
    { echo "Invalid Android version code: $code" >&2; exit 1; }
case "${1:?Expected debug, internal or release}" in
    debug) pattern="^${stable}-[a-z][a-z0-9-]*([.][0-9]+)+$" ;;
    internal) pattern="^${stable}-internal[.][1-9][0-9]*$" ;;
    release)
        pattern="^${stable}$"
        [[ "${GITHUB_REF_NAME:?}" == "v$name" && "$code" -gt 8 ]] ||
            { echo "Tag mismatch or reserved release code" >&2; exit 1; }
        ;;
    *) echo "Unknown build channel" >&2; exit 1 ;;
esac
[[ "$name" =~ $pattern ]] || { echo "Invalid $1 version: $name" >&2; exit 1; }

if [[ "$1" == release ]]; then
    # Release checkouts include the tag being built. Compare stable tags numerically.
    latest=$(git tag --list 'v*' | grep -E "^v${stable}$" | sort -V | tail -1)
    [[ "$latest" == "$GITHUB_REF_NAME" ]] ||
        { echo "Expected latest stable tag $latest" >&2; exit 1; }
fi
