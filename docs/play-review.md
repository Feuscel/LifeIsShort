# Google Play review preparation

LifeIsShort is a digital wellbeing app. Users decide which feeds to block. The core feature needs Android accessibility access to recognize those feeds and navigate away. The app is not designed primarily for people with disabilities. Leave the accessibility tool flag unset.

## Before submitting

- Review [Google Play’s AccessibilityService policy](https://support.google.com/googleplay/android-developer/answer/10964491) and complete the Play Console declaration. Explain each deterministic rule and show how users can turn it off.
- Show a prominent disclosure and collect affirmative consent before opening Accessibility settings from **every** entry point. The current setup reminder and Android system prompt alone do not establish Play compliance. Make declining easy and test with TalkBack and large fonts.
- Publish a privacy policy with developer identity and contact information, data handling, retention and deletion. Link it in the app and listing. Check the Data safety form against the actual bundle and all dependencies. Account for Android backup of preferences.
- Record a demo with test accounts showing the disclosure, consent, system switch, each supported feed, unaffected screens and revocation. Keep private messages and account identifiers out of the recording.
- Use an Android App Bundle with a version code above previous uploads. Plan Play App Signing so existing GitHub users can update with a compatible signing certificate. Keep keys out of Git and test updates on an internal track before rollout.

## Draft disclosure for review

LifeIsShort uses Android accessibility access to detect the video feeds you choose to block. Android can give the service access to screen content and actions. LifeIsShort checks which app is active. For supported apps you enable, it checks visible controls, view IDs and TikTok navigation labels. It can go back, tap Instagram Home or open TikTok Inbox.

LifeIsShort processes this information on your device. It does not save or share screen content. Your blocking preferences are saved locally and may be included in Android backups. You can turn access off in Android Settings under Accessibility at any time.

Suggested actions are **Agree and open Accessibility** and **Not now**.

## Installation blocks

A Play Protect warning during installation is separate from Play Store review and Android restricted settings. Keep Play Protect enabled. Check [Google’s warning guidance](https://developers.google.com/android/play-protect/warning-dev-guidance). For an [appeal](https://support.google.com/googleplay/android-developer/contact/protectappeals), identify the exact affected signed APK and its SHA-256. Never send a private build or a signing key. Removing unused permissions cannot guarantee installation.
