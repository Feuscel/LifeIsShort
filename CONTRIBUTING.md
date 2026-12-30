# Contributing to LifeIsShort

Thanks for considering a contribution. Issues and pull requests should be written in English so they can be reviewed consistently.

## Pick a first contribution

- **Test a feed.** Follow [one test case](docs/testing.md) and report what happened. Include the app version and enabled switches.
- **Improve setup.** Tell us which step was confusing and what you expected to see.
- **Add a feed.** Start with a feature request describing how to enter the viewer, where Back should land and which nearby screens should stay open.

## Before you start

- Search existing issues and pull requests to avoid duplicating work.
- Every pull request must be based on a GitHub issue. Open one before starting work, or use an existing issue that covers the change. This also applies to small documentation changes.
- Link the issue from the pull request; use `Closes #123` when the pull request resolves it, or `Refs #123` when it does not.
- Keep changes focused, explain the user impact, and avoid including unrelated formatting or generated files.
- Do not include personal data, private messages, screenshots containing private content, signing keys, or local configuration files in an issue or pull request.

## Development setup

Use Android Studio or a local JDK 25 installation with Android SDK Platform 37. The repository includes the Gradle wrapper, so use `./gradlew` rather than installing Gradle separately.
On Windows, use `gradlew.bat` in place of `./gradlew`.

Fork the project, clone your fork and create a branch using the issue number. Run the same checks as CI from the repository root.

```sh
./gradlew testDebugUnitTest lintDebug
./gradlew assembleDebug assembleDebugAndroidTest
./gradlew connectedDebugAndroidTest  # requires a device or emulator
```

Instrumented tests require a connected Android device or emulator. Changes to accessibility behavior should be tested against the relevant app flows when possible; include the Android and target app versions used in the pull request description, without sharing private screen contents.

## Where to make changes

New to the code? [Follow one Reel from a switch to an Android action](docs/code-guide.md)
and run the matching test without a phone.

| Change | Starting point |
| --- | --- |
| App switches and descriptions | `MainActivity.kt`, `activity_main.xml`, `strings.xml` |
| Saved choices and migration | `ScrollBlockerSettings.kt` |
| Package routing and accessibility actions | `ScrollBlockerService.kt` |
| Navigation decisions | `InstagramNavigation.kt`, `YouTubeShorts.kt`, `TikTokNavigation.kt`, `ScrollBlockingPolicy.kt` |
| Regression tests | `app/src/test` for logic, `app/src/androidTest` for device behavior |

For a new feed, keep detection specific to its app. Use visible structure and IDs, avoid user text, and test that ordinary content stays open. Check repeated events and app switches before requesting review.

## Commit subjects and pull requests

Start every non-merge commit subject and PR title with exactly one category, one space and a short action in English.

- `[FEATURE]` for new user-facing functionality.
- `[BUGFIX]` for a bug fix.
- `[DOCS]` for documentation-only changes.
- `[CHORE]` for maintenance and other non-feature changes.

Example commit with its issue reference in the body

```text
[BUGFIX] Show the installed version in Privacy

Refs #54
```

Keep issue numbers out of subjects and PR titles. For a squash merge, use the validated PR title with a single trailing PR number, for example `[BUGFIX] Show the installed version in Privacy (#55)`. Check the final text because GitHub may suggest the original commit subject. This also applies when merging older PRs.

Run `python3 scripts/check-subjects.py --range origin/main HEAD` before pushing. Use your actual base branch for stacked work. To opt in to local checks, run `git config --local core.hooksPath .githooks` if you do not already use other hooks. CI checks the title and every new non-merge commit, then checks the published subjects on main. Existing history is unchanged.

Include:

- A concise description of the problem and the change.
- A reference to the issue created before the pull request (`Closes #123` or `Refs #123`).
- The checks you ran and their results.
- Screenshots for visible UI changes, with private or identifying content removed.

Keep commits understandable and update documentation when behavior, permissions, setup, or known limitations change. By submitting a contribution, you agree that it may be distributed under the project's MIT License.

## Project guides

- [Installation help for the published app](docs/installation.md)
- [Device tests for the development branch](docs/testing.md) and [setup preview](docs/images/setup-guide.png)
- [Building, signing and verifying releases](docs/releasing.md)
- [Distribution and Play review](docs/distribution.md)

Dependabot groups weekly updates for Gradle and GitHub Actions. Its generated
PRs use [the maintenance issue](https://github.com/Feuscel/LifeIsShort/issues/63)
when the body has no issue reference. Review the upstream changes and all checks
before merging. Keep full commit hashes on actions and version comments alongside them.

Before opening a PR, run `python3 scripts/check-docs.py` and
`python3 scripts/check-security.py` from the repository root with Python 3.9+.
These check local guide links, image paths, README formatting, Android consent
backup exclusions, exported components and workflow action pins. Verify external
links and compare screenshots with the published app manually.

Run `python3 scripts/test_android_security.py` to test the accessibility and
permission checks. To include components added by libraries, run
`./gradlew assembleDebug :app:processReleaseManifestForPackage` followed by
`python3 scripts/android_security.py`. This checks both Gradle manifests
without signing a release. Review any new exported component, permission or
accessibility capability against the privacy policy before changing the checks.

## English and French strings

Add each translatable Android string to both `values` (English) and `values-fr`.
Files can have different names. Keep shared constants in `values` only with
`translatable="false"`. Use numbered placeholders such as `%1$s` and `%2$d`.
You can reorder them in French. Use `%%` in formatted strings or
`formatted="false"` for literal percent signs.

Run `python3 scripts/check_translations.py` from the repository root.
It checks string keys, blank values and the numbered string and integer
placeholders used by LIS. Run `python3 scripts/test_translations.py` when
changing the checker. Review translation quality and screen layout manually.

## Changing the privacy policy

When screen access, storage or navigation changes, review both offline policies
in `app/src/main/res/raw/privacy.txt` and `raw-fr/privacy.txt` and the public
`privacy/index.html` on the `gh-pages` branch. Keep older release guidance
accurate while a newer build is in testing.

Run `python3 scripts/test_privacy.py` offline. To check a proposed website
change, run `python3 scripts/check_privacy.py /path/to/privacy/index.html`
from the app repository. The website workflow checks the live page weekly,
on relevant changes and on manual runs. Coordinate edits across branches
and rerun it after Pages deploys.

The check compares English headings and paragraphs starting at Screen access,
allowing the reviewed TikTok and consent differences in `WEB_WORDING`.
It also checks the app URL and contact details. Review French wording and
the accuracy of all claims against the actual app behavior yourself.
