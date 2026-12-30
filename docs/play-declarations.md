# LifeIsShort • Google Play declaration draft

Prepared for Feuscel, package `dev.feuscel.lifeisshort`. These answers describe the 1.4 review candidate. Check the final signed build, store listing and account details before submitting.

## Store and app access

- Developer display name — Feuscel. Public support — contact@feuscel.dev.
- App name — LifeIsShort. Suggested category — Productivity.
- Website — https://lis.feuscel.dev/ and privacy policy — https://lis.feuscel.dev/privacy/. Verify a valid public certificate and both pages before submission.
- App access — No LIS login, subscription or purchase. All controls are available without an account. Testing feed behavior requires installing the relevant third-party app and using its own account where required. Provide review instructions and test access if Google requests it. Never use personal accounts in recordings.
- Ads — No ads or advertising SDK. No in-app purchases.
- Account deletion — LIS does not create user accounts. Clear local storage or uninstall to remove local preferences. Android backups are managed separately.

## AccessibilityService declaration

**Is this an accessibility tool?** No. The primary purpose is digital wellbeing.

**Why is this API necessary?** Users choose particular short-video feeds to avoid while continuing to use messaging and other features in the same apps. App usage timers cannot distinguish these screens. Android accessibility events let LIS identify changes in the active app. After consent, LIS checks the view structure and identifiers for supported apps the user enables. It also compares TikTok navigation labels near the screen edges.

**What actions are automated?** The user selects each rule. On a matching Instagram Reels viewer, LIS returns to Home or goes back. On a YouTube Shorts viewer, LIS goes back. On selected TikTok feeds, LIS taps Profile. A separate opt-in TikTok rule sends Back once when a video opens from a conversation. It checks layout and activity transitions without reading message text. These are fixed rules. LIS does not make purchases, send messages, change system settings or decide new tasks.

**What can the user control?** Read the disclosure, decline, configure switches, or agree and enable the service in Android settings. Withdraw consent under Privacy policy to pause processing. Turn off the system service to revoke Android access.

## Data safety worksheet

| Item | Proposed response and evidence |
| --- | --- |
| Data collected or shared by LIS | No off-device collection or sharing identified. No Internet permission, analytics or ads. Confirm the final dependencies and any changes before filing. |
| Screen data and app activity | Processed in memory on device. No screen recordings or persistent screen data. The service does not log screen identifiers. |
| Preferences | Private local storage. Android can back up feed settings or transfer them between devices. The consent file is excluded. |
| External links | The user can open the web policy or Android Help in a browser. Review the external sites separately. |
| Encryption in transit | No app-operated data transmission identified. Answer only if applicable to the final form. |

Complete the audience, trader status, legal identity, contact verification and IARC questionnaire in Play Console. Select the actual intended ages and answer about the app’s own content. Do not copy a third-party app’s rating.

## Reviewer demo script

Record on a clean device using test content. Show the full disclosure, scrolling slowly if necessary. Include both refusal and acceptance and the Android permission prompt. Use captions or narration to explain any automatic navigation.

1. Launch LIS. Read the disclosure, open the offline policy, dismiss it and choose **Not now**. Show that selecting a feed alone cannot enable blocking.
2. Select Instagram Home and Reels, leave Direct Messages off, enable YouTube and choose TikTok For You. Show how to reopen the disclosure after declining, then agree. Show the Android Accessibility switch and its system warning.
3. Return to LIS. Show the active status, a blocked Reel, a regular YouTube video followed by a Short, and a TikTok redirect to a test profile. Show one allowed feed. Enable the separate TikTok DM rule and show a shared video returning to a test conversation.
4. Withdraw consent. Confirm a previously blocked feed stays open. Disable LIS in Android Accessibility.

Upload a reviewer-accessible video and provide its URL in the declaration. Check [AccessibilityService requirements](https://support.google.com/googleplay/android-developer/answer/10964491) and [Data safety guidance](https://support.google.com/googleplay/android-developer/answer/10787469) when filing.
