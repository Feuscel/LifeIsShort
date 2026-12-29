<div align="center">
  <img src="logo.svg" width="100" alt="LifeIsShort — black hourglass with an ivory upward arrow on red">
  <h1>LifeIsShort</h1>
  <p><strong>Open the app for a reason. Leave when you’re done.</strong></p>
  <p>
    <a href="https://github.com/Feuscel/LifeIsShort/releases/latest">Download APK</a> ·
    <a href="https://lis.feuscel.dev/">Website</a> ·
    <a href="#get-started">Setup</a> ·
    <a href="TESTING.md">Test a feed</a> ·
    <a href="CONTRIBUTING.md">Contribute</a>
  </p>
  <img src="https://github.com/Feuscel/LifeIsShort/actions/workflows/verify.yml/badge.svg?branch=main" alt="Android verification">
</div>

LifeIsShort helps you stop doomscrolling on Android by blocking the endless vertical video feeds you choose. Keep chatting with friends, checking subscriptions and watching regular videos.

## Choose what to block

| Feed | Controls | Release |
| --- | --- | --- |
| Instagram Reels | Choose Home, the Reels tab and Direct Messages separately | [v1.3.0](https://github.com/Feuscel/LifeIsShort/releases/tag/v1.3.0) |
| YouTube Shorts | One independent switch, off by default | [v1.3.0](https://github.com/Feuscel/LifeIsShort/releases/tag/v1.3.0) · [help test](TESTING.md#youtube-shorts) |
| TikTok | Redirect For You, Following or Friends to Profile | Profile and DM controls unreleased · Inbox in [v1.3.0](https://github.com/Feuscel/LifeIsShort/releases/tag/v1.3.0) · [help test](TESTING.md#tiktok) |

**Want to keep shared clips?** Block Home and the Reels tab, then leave Direct Messages off. Select all three to block every detected Reel, including those opened from an unknown source.

**Want to keep TikTok messages?** Turn on **TikTok feeds**. Only **For You** is selected initially. Choose **Following** and **Friends** separately. LIS taps Profile when it recognizes a selected feed. **Block all four** also enables DM video blocking. **Unblock all four** clears all four switches.

**Block videos opened in DMs** has its own switch and starts off. When enabled, LIS goes back once when it detects a video opened from a TikTok conversation. You can use this rule alone. Detection depends on TikTok exposing a recognizable chat and video viewer.

LifeIsShort acts when a supported viewer opens. Thumbnails can still appear. App updates sometimes change screen identifiers and break detection. [Report a missed feed or unexpected redirect](https://github.com/Feuscel/LifeIsShort/issues/new?template=bug_report.yml).

<details>
<summary>Preview the settings screen in light and dark mode</summary>

![Light and dark settings showing accessibility status, Reels sources, Shorts and TikTok controls](docs/settings.png)

</details>

## Get started

> **Play Protect blocked installation?** Tap **OK** and keep Play Protect enabled. Google can [block APKs downloaded from the web](https://developers.google.com/android/play-protect/warning-dev-guidance) because they use accessibility access. The setup guide below only applies after installation. Changing restricted settings cannot unblock an install. If you [report the block](https://github.com/Feuscel/LifeIsShort/issues), include the APK version, Android version and warning text. Leave out personal details and screenshots of your downloads.

1. On Android 7.0 or newer, download the signed APK from [Releases](https://github.com/Feuscel/LifeIsShort/releases/latest) and install it.
2. Open LifeIsShort. In v1.3.0, tap **Open settings**. In the review build, read the disclosure and tap **Agree and open settings**. You can read the policy first without agreeing.
3. Find LifeIsShort in the list of installed services, review Android’s permission notice and enable the service.
4. Return to LifeIsShort and choose your feeds. Turn off an app’s switch to pause blocking for that app.

While the service is off, LifeIsShort reminds you each time you open it. Tap **Not now** to adjust your choices without enabling blocking, or **Setup guide** for step-by-step help.

**Check your version** in Android’s **Settings → Apps → LifeIsShort**. Scroll to the bottom of App info. A signed GitHub release tagged `v1.3.0` shows `1.3.0` in Android. Local builds default to `1.0` unless you set `APP_VERSION_NAME`.

### If Android restricts the switch

Accessibility can read screen content and interact with apps. Only grant it to a copy you trust.

1. Try enabling **LifeIsShort** in Accessibility. If Android shows a restricted setting warning, dismiss it.
2. On Android 13 or later, open **Setup guide → Open App info** or go to **Settings → Apps → LifeIsShort**. If available, tap **More (⋮) → Allow restricted settings** and follow Android’s instructions.
3. Return to Accessibility and enable LifeIsShort. The app checks the service again when you return.

**No three-dot menu?** Reopen App info after trying the switch. Android controls whether the option appears. If access remains blocked, check the exact warning and consult [Google’s restricted settings guide](https://support.google.com/android/answer/12623953). For a managed device, contact your administrator. Keep Play Protect enabled.

[Preview the reminder and setup guide](docs/setup-guide.png)

<details>
<summary>Verify the download</summary>

Download the matching <code>.sha256</code> file into the same folder as the APK. For version 1.3.0, run the following command and check for <code>OK</code>.

```sh
sha256sum -c LifeIsShort-1.3.0.apk.sha256
```

</details>

## What can the service see?

[Privacy policy](https://lis.feuscel.dev/privacy/) · [Play review checklist](docs/play-review.md)

**Upgrading from v1.3.0 to the development build?** Open LIS once and read the disclosure. Choose **Agree and start blocking** if Android access is already on, or **Agree and open settings** to enable it. Until you agree, blocking stays paused. **Not now** lets you configure feeds without granting consent. You can stop processing under **Privacy policy → Withdraw consent**. Turn off the service in Android settings to revoke system access.

Android grants accessibility services broad access to the active window. LifeIsShort checks visible screen structure and view IDs in supported apps you enable. For TikTok, it also compares navigation labels near the screen edges against known tab names. It can go back, tap Instagram Home or open TikTok Profile.

- Settings are saved locally and may be included in Android backups. The app requests no Internet permission and includes no analytics.
- TikTok tab labels are compared locally and never stored or logged. Debug builds may log structural view IDs locally.
- Disable the service in Android settings at any time to revoke access.

## Help improve LifeIsShort

| If you can… | Start here |
| --- | --- |
| Spare five minutes | [Test a feed](TESTING.md) and report the app version, switch settings and steps. Keep private content out of reports. |
| Suggest another app | [Request support](https://github.com/Feuscel/LifeIsShort/issues/new?template=feature_request.yml) and describe what should stay accessible. |
| Write Kotlin | [Find an issue](https://github.com/Feuscel/LifeIsShort/issues) or open one before coding. Follow the [contribution guide](CONTRIBUTING.md). |

### Build locally

Install JDK 25 and Android SDK Platform 37. Use `gradlew.bat` on Windows.

```sh
git clone https://github.com/Feuscel/LifeIsShort.git
cd LifeIsShort
./gradlew testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
./gradlew installDebug  # with an Android device connected
```

[MIT license](LICENSE) · [Code of conduct](CODE_OF_CONDUCT.md) · [Security](SECURITY.md) · [Release guide](RELEASING.md)
