---
name: github-contribution-workflow
description: GitHub issues, gh CLI, pull requests, PR titles, Closes/Refs references, and signed releases for this repository; use before repository edits and when creating, reviewing, or publishing GitHub work.
---

# GitHub contribution workflow

- Before editing repository files, search existing GitHub issues for the work. Use a relevant open issue or create one first; closed issues are history, not active work items. Include the issue number in the branch name where practical.
- Use `gh issue list --state all --search "keywords"` to look for existing work. Follow the issue templates and keep issue/PR content in English.
- When using `gh` to create or edit an issue or PR, pass real newlines using a safely quoted multiline body or a temporary body file. Never use literal `\n` escapes as line breaks, and verify the posted body with `gh issue view NUMBER` or `gh pr view NUMBER`.
- Use the same single category prefix for every non-merge commit as for PR titles. Put issue references in the body. Run `python3 scripts/check-subjects.py --range BASE HEAD` with the actual base ref. For authorized squash merges, explicitly set the subject to the validated PR title plus one trailing `(#PR_NUMBER)`. Check the resulting subject.
- PR titles must start with exactly one of `[FEATURE]`, `[BUGFIX]`, `[DOCS]`, or `[CHORE]`. Reference the earlier issue using `Closes #123` or `Refs #123`; `.github/workflows/pr-policy.yml` checks the category and that the issue predates the PR.
- Before opening a PR, run checks relevant to the change, review the final diff, and complete `.github/PULL_REQUEST_TEMPLATE.md`.
- Publish only through `.github/workflows/release.yml` with a new `vMAJOR.MINOR.PATCH` tag. Do not manually create releases or bypass signing, signature, or checksum verification. Confirm the workflow succeeded and both APK and checksum assets are present before reporting publication; report missing secrets or permissions as blockers.

## Every build shared for testing

Follow [the build handoff checklist](../../../docs/releasing.md#before-sharing-any-build). Use a fresh version name and explicit code, generate the debug APK and HTML together with `scripts/test-kit.py`, and verify their checksums. Always state the version, code, channel and any physical testing still needed. Keep custom test instructions consistent with the packaged policies and enabled features.

## Release checklist

1. Compare the latest published tag with the intended commit on main. Confirm CI passed for that commit. Check that the release workflow passes the tag without its leading `v` as `APP_VERSION_NAME` and an increasing `APP_VERSION_CODE` to Gradle. Local debug builds can have different defaults.
2. Review changes since the last release. Update README feature availability, setup steps, screenshots, release links and checksum examples as needed. Check docs/testing.md and contribution instructions for affected flows. Keep unreleased features clearly labeled until publication. Include documentation changes in the release preparation PR or open a follow-up PR for an already published release.
3. After the tag workflow succeeds, download the published APK and checksum. Run `sha256sum -c FILE.apk.sha256`, `apksigner verify --print-certs FILE.apk` and `aapt dump badging FILE.apk` using the actual filenames. Compare the package and signer with the previous signed release. Confirm the version code increased and the version name matches the tag without `v`.
4. Check the release notes, download links and documentation against the published assets. Report the verified version name and code, any mismatches and outstanding documentation PRs. If verification fails, flag the release and investigate before recommending installation.
