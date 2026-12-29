# Installing LifeIsShort on Android

> **Play Protect blocked installation?** Tap **OK** and keep Play Protect enabled. Google can [block APKs downloaded from the web](https://developers.google.com/android/play-protect/warning-dev-guidance) because they use accessibility access. The setup guide below only applies after installation. Changing restricted settings cannot unblock an install. If you [report the block](https://github.com/Feuscel/LifeIsShort/issues), include the APK version, Android version and warning text. Leave out personal details and screenshots of your downloads.

1. On Android 7.0 or newer, download the signed APK from [Releases](https://github.com/Feuscel/LifeIsShort/releases/latest) and install it.
2. Open LifeIsShort. Tap **Open settings**.
3. Find LifeIsShort in the list of installed services, review Android’s permission notice and enable the service.
4. Return to LifeIsShort and choose your feeds. Turn off an app’s switch to pause blocking for that app.

While the service is off, LifeIsShort reminds you each time you open it. Tap **Not now** to adjust your choices without enabling blocking, or **Setup guide** for step-by-step help.

## If Android restricts the switch

Accessibility can read screen content and interact with apps. Only grant it to a copy you trust.

On some phones, the three-dot menu only appears after you open the warning in Accessibility. These steps worked on a Pixel running Android 17.

1. Go to **Settings → Accessibility → LifeIsShort** and try to turn it on.
2. If Android shows a warning about restricted settings, tap the link in the warning to read how to authorize access.
3. Go back to **Settings → Apps → LifeIsShort**. If App info was already open, leave it and open it again.
4. Look for the **three dots (⋮)** in the top-right corner. Open the menu, select **Allow restricted settings** and follow Android’s instructions.
5. Return to **Settings → Accessibility → LifeIsShort** and turn it on.

**Still no menu?** Android controls whether this option is available. See [Google’s restricted settings guide](https://support.google.com/android/answer/12623953). For a managed device, contact your administrator. Keep Play Protect enabled.

[Preview the reminder and setup guide](images/setup-1.3.0.png)

## Verify the download

Download the matching <code>.sha256</code> file into the same folder as the APK. For version 1.3.0, run the following command and check for <code>OK</code>.

```sh
sha256sum -c LifeIsShort-1.3.0.apk.sha256
```
