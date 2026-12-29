#!/usr/bin/env bash
set -euo pipefail
script="$PWD/scripts/check-subjects.py"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
cd "$tmp"
git init -q
git config user.name Tester
git config user.email test@example.invalid
commit() { git commit -q --allow-empty -m "$1"; }
reject() {
    if python3 "$script" "$@" 2>error; then
        echo "Unexpected acceptance: $*" >&2
        exit 1
    fi
    grep -q 'expected' error
}
commit 'Old history'
commit '[DOCS] Explain local builds'
commit '[BUGFIX] Fix the privacy label'
python3 "$script" --range HEAD~2 HEAD --title='[FEATURE] Add video settings'
for title in 'Update stuff' '[DOCS] [CHORE] Update' '[FIX] Fix' '[BUGFIX]  Extra space' '[DOCS] ' '[CHORE] Update (#4)'; do
    reject --range HEAD HEAD --title="$title"
done
printf '[CHORE] Check release assets\n\nRefs #42\n' >message
python3 "$script" --message message
commit 'Missing category'
commit '[CHORE] Check all commits'
reject --range HEAD~2 HEAD
commit '[CHORE] Check release assets (#58)'
python3 "$script" --merged --range HEAD^ HEAD
commit '[CHORE] Check release assets (#57) (#58)'
reject --merged --range HEAD^ HEAD
