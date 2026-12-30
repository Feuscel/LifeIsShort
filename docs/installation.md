# Installing LifeIsShort on Android

> **Play Protect blocked installation?** Keep it enabled and [check the installation warning](troubleshooting.md#play-protect-blocked-installation).

1. On Android 7.0 or newer, download the signed APK from [Releases](https://github.com/Feuscel/LifeIsShort/releases/latest) and install it.
2. Open LifeIsShort. Tap **Open settings**.
3. Find LifeIsShort in the list of installed services, review Android’s permission notice and enable the service.
4. Return to LifeIsShort and choose your feeds. Turn off an app’s switch to pause blocking for that app.

While the service is off, LifeIsShort reminds you each time you open it. Tap **Not now** to adjust your choices without enabling blocking, or **Setup guide** for step-by-step help.

## If Android restricts the switch

Follow the [restricted settings steps](troubleshooting.md#if-android-restricts-the-switch) after installation. For other problems, see [Troubleshooting](troubleshooting.md).

## Verify the download

Download the matching <code>.sha256</code> file into the same folder as the APK. For version 1.3.0, run the following command and check for <code>OK</code>.

```sh
sha256sum -c LifeIsShort-1.3.0.apk.sha256
```
