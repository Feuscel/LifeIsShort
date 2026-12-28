# LifeIsShort • Google Play readiness audit

**Status — pre-submission.** This review covers the development branch after v1.3.0. The published v1.3.0 APK lacks the new consent check and privacy screen. Neither a successful build nor Play review guarantees that Play Protect will allow a web download.

## Repository findings

| Area | Finding | Verification |
| --- | --- | --- |
| Permissions | The service requires Android system binding. No foreground service, notification, Internet or SMS permissions remain. | Run `bash scripts/check-apk.sh FILE.apk` on a candidate with ANDROID_HOME set. |
| Screen access | The service receives window events across apps to reset navigation. It checks consent before processing events and inspects a window only for a supported, enabled app. | Test direct Android activation, upgrade and refusal in [TESTING.md](../TESTING.md). |
| Local data | Preferences may be backed up. Consent is separate and excluded from backup and transfer. Debug diagnostics may log structural IDs. | Check the [bundled privacy policy](../app/src/main/res/raw/privacy.txt) and compare the release manifest with the Data safety form. |
| Distribution | GitHub builds signed APKs. A local bundle without release credentials is unsigned. The tag workflow uses its run number as version code. | Before using two channels, coordinate version codes across GitHub and Play. Check the installed signer and upgrade path on an internal track. |

## Store listing draft

**LifeIsShort**

Block selected Reels, Shorts and TikTok feeds while keeping other features.

LifeIsShort uses Android’s AccessibilityService API to detect selected feeds and navigate away automatically. Choose Instagram entry points, YouTube Shorts or individual TikTok feeds. LifeIsShort checks visible controls and navigation labels locally. It does not record or share screen content. You can withdraw consent in the app or disable the service in Android Settings.

## Accessibility declaration and demo

LifeIsShort is a digital wellbeing app. Its primary purpose is reducing unwanted scrolling. Leave the accessibility tool flag unset. A usage timer can identify an app but cannot distinguish a feed from an inbox. Each rule is user-selected and deterministic. Reels can trigger Home or Back, Shorts trigger Back, and selected TikTok feeds trigger Inbox. Review the [AccessibilityService policy](https://support.google.com/googleplay/android-developer/answer/10964491) and declare the API in Play Console.

Record a continuous demo with test accounts. Start with **Not now**, show that feeds remain accessible, select rules, reopen the disclosure and agree. Show the Android permission switch, each rule, a regular video, an empty inbox, withdrawal and disabled blocking. Keep real messages and identifying information out of the recording.

## Outstanding owner checks

- Confirm **Feuscel** matches the listing and **contact@feuscel.dev** receives privacy requests. Complete Google identity verification separately. Publish the exact bundled policy on a public, stable, non-editable web page and enter the URL in Play Console.
- Review [Data safety](https://support.google.com/googleplay/android-developer/answer/10787469) for the final bundle and dependencies. Current release code has no account, ads, analytics or app-operated server. On-device processing alone does not establish off-device collection. Recheck backups and any SDK changes before answering.
- Complete target audience, ads, content rating, app access and testing requirements. Provide current phone screenshots, store icon and feature graphic. Verify TalkBack, large text, upgrade and revocation on a physical device.
- Follow [Play App Signing](https://developer.android.com/studio/publish/app-signing) guidance before enrollment. Plan for the same app signing certificate as existing GitHub installations and a separate upload key. Keep secrets outside Git. Build a signed bundle with the intended version using `./gradlew bundleRelease`. Verify the Play-delivered APK certificate against the GitHub release before rollout.

## Installation blocks

A Play Protect warning during installation is separate from Play Store review and Android restricted settings. Keep Play Protect enabled. Check [Google’s warning guidance](https://developers.google.com/android/play-protect/warning-dev-guidance). For an [appeal](https://support.google.com/googleplay/android-developer/contact/protectappeals), identify the exact affected signed APK and its SHA-256. Never send a private build or a signing key. Removing unused permissions cannot guarantee installation.
