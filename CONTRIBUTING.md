# Contributing to LifeIsShort

Thanks for considering a contribution. Issues and pull requests should be written in English so they can be reviewed consistently.

## Pick a first contribution

- **Test a feed.** Follow [one test case](TESTING.md) and report what happened. Include the app version and enabled switches.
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

| Change | Starting point |
| --- | --- |
| App switches and descriptions | `MainActivity.kt`, `activity_main.xml`, `strings.xml` |
| Saved choices and migration | `ScrollBlockerSettings.kt` |
| Package routing and accessibility actions | `ScrollBlockerService.kt` |
| Navigation decisions | `InstagramNavigation.kt`, `YouTubeShorts.kt`, `TikTokNavigation.kt`, `ScrollBlockingPolicy.kt` |
| Regression tests | `app/src/test` for logic, `app/src/androidTest` for device behavior |

For a new feed, keep detection specific to its app. Use visible structure and IDs, avoid user text, and test that ordinary content stays open. Check repeated events and app switches before requesting review.

## Pull requests

Start every pull request title with one of these category tags:

- `[FEATURE]` for new user-facing functionality.
- `[BUGFIX]` for a bug fix.
- `[DOCS]` for documentation-only changes.
- `[CHORE]` for maintenance and other non-feature changes.

For example: `[DOCS] Require an issue and category tag for every PR`.

Include:

- A concise description of the problem and the change.
- A reference to the issue created before the pull request (`Closes #123` or `Refs #123`).
- The checks you ran and their results.
- Screenshots for visible UI changes, with private or identifying content removed.

Keep commits understandable and update documentation when behavior, permissions, setup, or known limitations change. By submitting a contribution, you agree that it may be distributed under the project's MIT License.
