# Installing LifeIsShort on Android

> **Play Protect blocked installation?** Tap **OK** and keep Play Protect enabled. Google can [block APKs downloaded from the web](https://developers.google.com/android/play-protect/warning-dev-guidance) because they use accessibility access. The setup guide below only applies after installation. Changing restricted settings cannot unblock an install. If you [report the block](https://github.com/Feuscel/LifeIsShort/issues), include the APK version, Android version and warning text. Leave out personal details and screenshots of your downloads.

1. On Android 7.0 or newer, download the signed APK from [Releases](https://github.com/Feuscel/LifeIsShort/releases/latest) and install it.
2. Open LifeIsShort. Tap **Open settings**.
3. Find LifeIsShort in the list of installed services, review Android’s permission notice and enable the service.
4. Return to LifeIsShort and choose your feeds. Turn off an app’s switch to pause blocking for that app.

While the service is off, LifeIsShort reminds you each time you open it. Tap **Not now** to adjust your choices without enabling blocking, or **Setup guide** for step-by-step help.

## If Android restricts the switch

Accessibility can read screen content and interact with apps. Only grant it to a copy you trust.

1. Try enabling **LifeIsShort** in Accessibility. If Android shows a restricted setting warning, dismiss it.
2. On Android 13 or later, open **Setup guide → Open App info** or go to **Settings → Apps → LifeIsShort**. If available, tap **More (⋮) → Allow restricted settings** and follow Android’s instructions.
3. Return to Accessibility and enable LifeIsShort. The app checks the service again when you return.

**No three-dot menu?** Reopen App info after trying the switch. Android controls whether the option appears. If access remains blocked, check the exact warning and consult [Google’s restricted settings guide](https://support.google.com/android/answer/12623953). For a managed device, contact your administrator. Keep Play Protect enabled.

[Preview the reminder and setup guide](images/setup-1.3.0.png)

## Verify the download

Download the matching <code>.sha256</code> file into the same folder as the APK. For version 1.3.0, run the following command and check for <code>OK</code>.

```sh
sha256sum -c LifeIsShort-1.3.0.apk.sha256
```
