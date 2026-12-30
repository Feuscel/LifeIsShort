# Troubleshooting LifeIsShort

## Play Protect blocked installation

Tap **OK** and keep Play Protect enabled. Google can [block downloaded APKs](https://developers.google.com/android/play-protect/warning-dev-guidance) that request accessibility access. The restricted settings steps below only work after installation.

If you [report the block](https://github.com/Feuscel/LifeIsShort/issues), include the APK version, download source, Android version and warning text. Leave out personal details and screenshots of your downloads.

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

## Blocking is on but a video still plays

1. Open LifeIsShort. If you see a screen access notice, review it. Blocking stays paused until you agree.
2. Check **Settings → Accessibility → LifeIsShort**. If the service is off, follow the [setup instructions](installation.md).
3. Check both the app switch and the specific feed in LifeIsShort. For example, blocking the Instagram Reels tab can still leave clips in direct messages available.
4. Leave the video and open the same feed again. Thumbnails can still appear. Check whether the full video keeps playing.

## TikTok opens a different tab

[Version 1.3.0](https://github.com/Feuscel/LifeIsShort/releases/tag/v1.3.0) sends blocked feeds to **Inbox** and leaves videos in chats available. Builds with the TikTok **Profile** redirect have a separate switch for videos shared in messages. Turn it off to keep watching shared videos in chats.

## Still stuck?

[Report a problem](https://github.com/Feuscel/LifeIsShort/issues/new/choose) with your Android and LifeIsShort versions, the other app’s version and language, the switches you enabled, and what happened. Describe the steps without sharing messages, usernames or screen recordings of private conversations.
