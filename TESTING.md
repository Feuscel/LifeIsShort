# Test vertical video blocking

Run the [development checks](CONTRIBUTING.md#development-setup) first.
Use a test account and record the app version, Android version and device model.

## Android 17 device tests

Run `./gradlew connectedDebugAndroidTest` on a disposable device or emulator. These tests change local consent and feed preferences during execution. They cover consent refusal and withdrawal, reminder dismissal across screen recreation and app reopening, and settings migration.

In GitHub Actions, choose **Android 17 device tests → Run workflow** to use a clean API 37 emulator. The workflow also runs on pull requests that touch Android code, build settings or the workflow itself. Open the **android17-results** artifact within seven days to inspect the Gradle XML and HTML reports. If the device fails to boot, check the job log instead.

The emulator has no social accounts. Use a physical phone for the feed, upgrade and power checks below.

## Settings and accessibility

- Test light and dark themes. At the largest font size, scroll through every row and check that labels wrap without overlapping switches.
- Use TalkBack to navigate by heading to **Feeds to block**. Each switch should have one focus stop, a clear blocking action and the correct on or off state.
- Tap the label and the switch separately. Each tap should change the setting once.
- Turn **Instagram Reels** off and on. Source selections should survive. Check both bulk actions and confirm that **YouTube Shorts** stays unchanged.
- Dismiss the reminder with accessibility off. Verify the warning and settings shortcut appear above both feeds.

## Screen access consent

1. On a clean install, enable LIS directly in Android settings before opening the app. No selected feed should redirect. Repeat after upgrading a signed v1.3.0 install with accessibility on.
2. Decline the reminder. Open the service panel action and decline again. In the setup guide, tap **Open Accessibility** and cancel. Check that Android settings did not open and no feed redirects.
3. Accept with Android access already enabled. Check that blocking starts and the guide closes. Verify consent persists across process restarts.
4. Open **Privacy policy** offline. Withdraw consent. With the Android switch still on, check that access is paused after a restart. Confirm your switches are unchanged. Restore preferences to a second test device and check consent is absent.
5. Tap **Read online** in the policy dialog. Verify the browser opens https://lis.feuscel.dev/privacy/ and consent is unchanged. With no browser, confirm LIS shows an error and the offline policy can still be opened.

## Accessibility reminder

1. Disable the LifeIsShort service. Open the app and confirm a single **Blocking is off** dialog appears, even if another accessibility service is active.
   Check that the popup stays sharp over blurred settings on Android 12+ with hardware acceleration, or over a darkened screen on older devices. Dismiss it and verify the settings immediately return to normal.
2. Tap **Not now**, change a switch and rotate the phone. The dialog should stay dismissed. Press Home and reopen LifeIsShort. The reminder should return.
3. Tap **Agree and open settings**, leave the service off and return. Confirm the reminder appears again. Repeat and enable the service. The status should show **Accessibility service is on** and the reminder should stay hidden on subsequent opens.
4. Disable the service again and reopen LifeIsShort. Verify that Back dismisses the reminder without closing the app.

## Setup guide

1. With the service off, open **Setup guide** from the reminder. Close it and open it again from the service panel. Confirm there is only one guide.
2. On Android 13 or newer, verify **Open App info** targets LifeIsShort. Confirm the missing-menu advice is visible by scrolling even if Android omits the menu. On older versions, verify the restricted-settings section is hidden.
3. Use **Open Accessibility**, review the disclosure, agree and return without enabling the service. The guide should still be open. Repeat after enabling it. Both the guide and the setup shortcut should disappear.
4. Check light and dark themes, rotation, TalkBack and large fonts. Scroll to every action and verify the exit button remains reachable.
5. On a Pixel running Android 17, record any system warning verbatim without sharing personal information. Never disable Play Protect for testing.

## TikTok

Target TikTok 48.3.15. Record the app language, Android version and tab placement.
Use the regular TikTok app. Lite and browser versions are outside this test.

1. With **TikTok feeds** off, check that all tabs open normally. Enable it and confirm only **For You** is selected initially.
2. Open For You. Expect TikTok Profile (**Profil** in French). Confirm Following and Friends stay open.
3. Enable each feed individually, then test all combinations. Friends may appear on the upper strip or bottom bar. Each selected feed should open Profile.
4. With **Block videos opened in DMs** off, verify that Inbox, conversations, shared videos, Profile and search remain accessible. Switch apps mid-redirect. No other app should receive a tap.
5. Check both bulk actions. Disable and re-enable TikTok blocking and restart LIS. Confirm choices persist without changing Reels or Shorts settings.
6. If a feed stays open, report its tab labels, placement and language without screenshots of private content.

### TikTok direct messages

1. Check that the DM switch starts off above the bulk button. With only three feeds selected, tap **Block all four** and verify all four switches turn on. Tap **Unblock all four** and verify they all turn off. Enable the rule with all three feeds off. Restart LIS to verify persistence.
2. Open a shared video from a conversation. Expect one Back action to the same conversation, including after reading for a minute. Repeat with all feeds on. The DM rule should never open Profile.
3. Try typing, opening a profile, a photo, and a regular feed video. Check for unwanted Back actions. Switch apps while a video opens. Disable the rule and confirm shared clips remain open.
4. Record the TikTok version and which steps failed. Keep messages, names and media private.

The DM rule looks for a chat activity or a conversation list with a bottom editor, then a short transition to a video viewer. A reply field can remain visible. Player, playback control, detail activity and action buttons provide viewer evidence. When TikTok hides the player, LIS can also recognize a chat transition into a viewer with a top navigation pair, a vertical action column and a reply field beside quick reactions. It rechecks at 300 and 950 ms after a candidate tap. Try opening the keyboard, typing, opening a profile, and switching apps during loading. None should send Back. Different layouts may be missed or misidentified.

For debug builds only, leave LIS, open a chat, tap a shared video and return directly to LIS. Report the **DM test** code below the bulk button. It shows the last eight distinct scans in order, without recording screen content. Q = delayed check, H = header, F = reply and reactions, D = right-side column, G = pager, 1–3 = detected button rows. N = navigation, S = scan, E = editor, L = list, C = chat layout, T = tap, A = activity, V = player, P = playback control, R = action buttons, B = Back requested, X = scan limit. The code clears when you leave LIS again.

### Feed detection

Detection requires visible Home and clickable Profile controls and an unambiguous selection. If no bottom tab is marked selected, Inbox must also be recognizable. Upper feeds also require For You and Following labels. Missing or unfamiliar navigation can prevent blocking. English, French, Spanish, Portuguese, German and Italian labels are included for testing.

## YouTube Shorts

1. On a fresh install or upgrade, confirm **YouTube Shorts** is off.
   Opening a Short should work normally.
2. Enable the switch with the accessibility service active. Open a Short from
   the Shorts tab, Home, search, a channel and a shared link. Expect one Back
   action per detected viewer. A direct link may return to the previous app.
3. Play a regular video, enter full screen, browse subscriptions and scroll
   past a Shorts shelf. All should stay open.
4. Switch apps during a redirect. Verify the destination stays open. Return
   to YouTube and open a second Short to check that blocking resumes.
5. Turn off YouTube blocking. Confirm the change survives a restart and
   leaves all other switches unchanged. Repeat with both apps enabled.

## Instagram Reels

Target Instagram 460.0.0.45.74 first. Record the Android version, device model,
Instagram version, LifeIsShort commit, switch settings and observed navigation.
Keep messages, account names and screenshots with personal details out of reports.

### Expected behavior

Enable the accessibility service and Instagram blocking. Run the first three
rows for each of the eight combinations of Home, Reels tab and DM settings.

| Action | Selected | Unselected |
| --- | --- | --- |
| Open a Reel from Home | Return to feed once | Viewer stays open |
| Tap or swipe into the Reels tab | Return to Home | Stay on tab |
| Open a Reel in a conversation | Return to that conversation once | Viewer stays open |

With all three selected, also open a Reel from Explore, a profile and an
external link. Every detected viewer should close. With partial blocking,
viewers with no recognized source should stay open.

### Regression checks

1. Open a second blocked Reel immediately after returning. Confirm both close
   and Back never takes you out of the conversation or feed.
2. Switch from the blocked tab to a profile or conversation during redirection.
   Wait two seconds and scroll. Confirm no delayed jump to Home.
3. Switch apps while opening a Reel. Check that the other app stays in place.
4. Browse photos, ordinary videos, Stories, comments and message threads.
   None should trigger a redirect.
5. Pause blocking and reopen each source. Repeat with all sources turned off.
   Re-enable DM only and verify that the previous source is forgotten.
6. Restart the phone and verify service status and saved switches.

## Before supporting another app

Run the Gradle checks in CONTRIBUTING.md and the device matrix above. If a
viewer is missed, compare the debug build's ScrollBlockerService structural
diagnostics with the expected context. Add a regression test for the observed
structure before changing detection. Prefer stable identifiers. Where navigation labels are needed, restrict matches to navigation controls and test localized variants.

Keep each app’s navigation state isolated. For the next app, define its sources
and expected exits first, route events by package, and give it independent
settings, screen detection and navigation tests. Repeat all existing checks
after routing changes.

## Installation and permission checks

- Record the Android version, build version and source of installation. If Play Protect blocks the install, stop and record the warning text. Keep Play Protect enabled. Test restricted settings separately after a successful install.
- Use Android SDK Build Tools to run `aapt dump permissions FILE.apk` on the candidate. Confirm it requests no Internet, SMS, notification or foreground service permissions. The app-specific AndroidX receiver permission is expected.
- Run `aapt dump xmltree FILE.apk AndroidManifest.xml`. Confirm ScrollBlockerService still requires `android.permission.BIND_ACCESSIBILITY_SERVICE` and has no foreground service type.
- Enable the service in Android settings. Leave LIS, test each supported feed, then reopen LIS and confirm the service is still active. Repeat after a reboot and after disabling and re-enabling the service. Check that LIS never requests notification access.

See the [Google Play review checklist](docs/play-review.md) before preparing a store submission.

## English and French onboarding

- Repeat the new install and upgrade flows with Android set to English and French. Verify the guide, app controls, TalkBack descriptions, summaries and offline policy use the selected language. Check 180% text on a narrow phone.
- Tap **Privacy policy** in the reminder before granting access. Close the policy. The disclosure must still be visible and consent must stay off. Check the same path from the guide.
- When the system switch is already on, verify the disclosure offers to start blocking immediately and omits the redundant setup shortcut.

## Performance checks on a physical device

Use the same phone, brightness, network and supported app versions for each run. Compare the candidate and previous release with identical switches. Allow the device to cool between runs. Record Android Studio System Trace results for the LIS process and use Power Profiler where supported. Do not collect screen contents.

1. Repeat three five-minute sessions per build with LIS disabled, enabled on an unrelated app, and enabled on each target app. Include a run with Instagram and TikTok enabled but no sources selected.
2. Compare median process CPU time, wakeups and available device power readings. Verify the no-source case skips the active window query. Track the number of redirects, missed feeds and repeated actions separately.
3. Switch from another app back to a DM or ordinary video. Confirm origin tracking resets. Verify selected feeds still redirect without loops, including after withdrawing consent and granting it again.

The code audit found redundant window requests when no sources were selected and release builds collecting Instagram debug IDs before discarding them. The candidate skips both. The 500 ms notification timeout and navigation rules are unchanged. Physical power measurements remain pending.
