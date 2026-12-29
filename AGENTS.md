# Repository instructions for coding agents

## Project map and checks

- This is a single-module Android app (`:app`), package `dev.feuscel.lifeisshort`. `MainActivity` owns the settings UI; `ScrollBlockerService` routes supported app events and applies blocking; `ScrollBlockerSettings` and `ScrollBlockingPolicy` hold preferences/migration and pure blocking rules.
- Use the Gradle wrapper (`./gradlew`); builds require JDK 25 and Android SDK Platform 37 (minimum Android API 24). The wrapper pins Gradle 9.8.0.
- CI-equivalent local verification: `./gradlew testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest`. For one JVM test, use `./gradlew :app:testDebugUnitTest --tests 'dev.feuscel.lifeisshort.ScrollBlockingPolicyTest'`.
- `connectedDebugAndroidTest` requires a connected device or emulator. For AccessibilityService changes, test relevant target app flows on-device when available and include Android and target app versions in the PR.

## Issue and pull request workflow

- Before editing project files, search GitHub issues for the work; use an existing issue or create one first. Keep the change focused and include the issue number in the branch name where practical.
- Use the same single category prefix for every non-merge commit as for PR titles. Put issue references in the body. Run `python3 scripts/check-subjects.py --range BASE HEAD` with the actual base ref. For authorized squash merges, explicitly set the subject to the validated PR title plus one trailing `(#PR_NUMBER)`. Check the resulting subject.
- PR titles must start with exactly one of `[FEATURE]`, `[BUGFIX]`, `[DOCS]`, or `[CHORE]`. The PR body must reference the earlier issue as `Closes #123` or `Refs #123`; run relevant checks and review the diff before opening it.
- For GitHub issue/PR bodies and comments, use actual line breaks, never visible literal `\\n` escapes. Prefer a temporary body file or safely quoted multiline shell string; verify the posted body with `gh issue view` or `gh pr view` and correct formatting if needed.
- Follow `CONTRIBUTING.md`, `.github/PULL_REQUEST_TEMPLATE.md`, and the workflows in `.github/workflows/` for details.

## Accessibility and release constraints

- For every build shared with a tester, follow [the handoff checklist](docs/releasing.md#before-sharing-any-build). Generate the APK and test HTML together and verify the version name, code, channel and checksums.

- The service identifies supported screens from visible UI structure/resource IDs; do not inspect or log message text. Do not claim its use prevents Android or Play Protect warnings about restricted settings.
- Publish releases only through `.github/workflows/release.yml` using a new `vMAJOR.MINOR.PATCH` tag. Do not manually create a release or bypass signing, signature, or checksum verification. Confirm the workflow succeeded and both release assets are present before reporting publication; report missing secrets or permissions as blockers.
- For every release, follow the [release checklist](.opencode/skills/github-contribution-workflow/SKILL.md#release-checklist) to verify Android version metadata and update release documentation.
