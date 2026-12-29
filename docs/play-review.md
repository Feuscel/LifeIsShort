# LifeIsShort • Google Play readiness audit

[Draft Play Console answers and recording script](play-declarations.md)
**Status — pre-submission.** This review covers the development branch after v1.3.0. The published v1.3.0 APK lacks the new consent check and privacy screen. Neither a successful build nor Play review guarantees that Play Protect will allow a web download.

## Repository findings

| Area | Finding | Verification |
| --- | --- | --- |
| Permissions | The service requires Android system binding. No foreground service, notification, Internet or SMS permissions remain. | Run `bash scripts/check-apk.sh FILE.apk` on a candidate with ANDROID_HOME set. |
| Screen access | The service receives window events across apps to reset navigation. It checks consent before processing events and inspects a window only for a supported, enabled app. | Test direct Android activation, upgrade and refusal in [device tests](testing.md). |
| Local data | Preferences may be backed up. Consent is separate and excluded from backup and transfer. The service does not log navigation or view IDs. | Check the [bundled privacy policy](../app/src/main/res/raw/privacy.txt) and compare the release manifest with the Data safety form. |
| Distribution | GitHub builds signed APKs. A local bundle without release credentials is unsigned. The tag workflow uses its run number plus one as the stable version code. | Before using two channels, coordinate version codes across GitHub and Play. Check the installed signer and upgrade path on an internal track. |

See [F-Droid and internal Play preparation](distribution.md) for signing and version checks.

## Store listing assets

[English listing and graphics](../fastlane/metadata/android/en-US/) · [French listing and graphics](../fastlane/metadata/android/fr-FR/) · [Hosted privacy policy](https://lis.feuscel.dev/privacy/) · [Launch checklist](https://github.com/Feuscel/LifeIsShort/issues/42)

Each locale’s four 1080 × 1920 phone images show feed settings, TikTok controls, consent and withdrawal. They use Android 14 Robolectric renders of LIS for the 1.4.0 candidate, with simulated service state and dialog dimming. Compare them with the signed candidate before upload. The 512 × 512 icon and 1024 × 500 feature graphic use the repository logo.

GitHub Pages serves the landing page from `index.html` and the policy from `privacy/index.html` on the `gh-pages` branch. Keep internal links relative so both the project URL and a custom domain work. When the bundled policy changes, update the page and verify each paragraph against the app after deployment. Use the hosted URL in Play Console.

## Accessibility declaration and demo

LifeIsShort is a digital wellbeing app. Its primary purpose is reducing unwanted scrolling. Leave the accessibility tool flag unset. A usage timer can identify an app but cannot distinguish a feed from an inbox. Each rule is user-selected and deterministic. Reels can trigger Home or Back, Shorts trigger Back, and selected TikTok feeds trigger Profile. Show the separate DM option returning a shared TikTok video to a test conversation with Back. Review the [AccessibilityService policy](https://support.google.com/googleplay/android-developer/answer/10964491) and declare the API in Play Console.

Record a continuous demo with test accounts. Start with **Not now**, show that feeds remain accessible, select rules, reopen the disclosure and agree. Show the Android permission switch, each rule, a regular video, a test profile, withdrawal and disabled blocking. Keep real messages and identifying information out of the recording.

## Outstanding owner checks

- Confirm **Feuscel** matches the listing and **contact@feuscel.dev** receives privacy requests. Complete Google identity verification separately. Enter the hosted policy URL in Play Console.
- Review [Data safety](https://support.google.com/googleplay/android-developer/answer/10787469) for the final bundle and dependencies. Current release code has no account, ads, analytics or app-operated server. On-device processing alone does not establish off-device collection. Recheck backups and any SDK changes before answering.
- Complete target audience, ads, content rating, app access and testing requirements. Review and upload the listing assets. Verify TalkBack, large text, upgrade and revocation on a physical device.
- Follow [Play App Signing](https://developer.android.com/studio/publish/app-signing) guidance before enrollment. Plan for the same app signing certificate as existing GitHub installations and a separate upload key. Keep secrets outside Git. Build a signed bundle with the intended version using `./gradlew bundleRelease`. Verify the Play-delivered APK certificate against the GitHub release before rollout.

## Installation blocks

A Play Protect warning during installation is separate from Play Store review and Android restricted settings. Keep Play Protect enabled. Check [Google’s warning guidance](https://developers.google.com/android/play-protect/warning-dev-guidance). For an [appeal](https://support.google.com/googleplay/android-developer/contact/protectappeals), identify the exact affected signed APK and its SHA-256. Never send a private build or a signing key. Removing unused permissions cannot guarantee installation.

## Privacy review of the development build

- The launcher activity is public. Android binds the exported accessibility service through the system-only binding permission. Check the merged APK for added permissions from libraries.
- The service receives events across apps to reset navigation. It checks consent, supported packages and enabled rules before inspecting the active window. Delayed TikTok checks repeat these checks and discard stale windows.
- TikTok matches visible navigation labels near screen edges. Instagram and YouTube detection use structural identifiers. Neither release nor debug service code logs the identifiers.
- Feed choices may transfer. Consent lives in separate preferences excluded by both legacy backup rules and Android 12+ cloud and device transfer rules. Withdrawing consent stops processing. Revoking the Android permission is a separate step.
- Runtime dependencies are AndroidX and Material. Review direct and transitive updates, including merged permissions, before accepting dependency PRs. Source inspection alone does not establish that dependencies are vulnerability-free.
