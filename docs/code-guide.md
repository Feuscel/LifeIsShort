# How LifeIsShort decides when to go back

Start with a question you can answer without a phone. If someone blocks
Instagram Reels from Home but keeps clips from friends, what should happen
when LIS cannot tell where a Reel came from?

**Leave it open.** With only some sources blocked, guessing could interrupt
a conversation. When all three are selected, LIS closes every confirmed
Reel, including one with an unknown origin.

## Run the decision test

Follow [development setup](../CONTRIBUTING.md#development-setup). From the
repository root, run this single test class. On Windows use `gradlew.bat`.

```sh
./gradlew :app:testDebugUnitTest --tests 'dev.feuscel.lifeisshort.ScrollBlockingPolicyTest'
```

Open [ScrollBlockingPolicyTest](../app/src/test/java/dev/feuscel/lifeisshort/ScrollBlockingPolicyTest.kt) beside [the policy](../app/src/main/java/dev/feuscel/lifeisshort/ScrollBlockingPolicy.kt).
Look for `blocksViewerOnlyWhenItsKnownOriginIsSelected`. Its configuration
blocks Home and messages. Read the assertions, then predict what changes
if you remove `directMessages` from the set. The assertion for messages
should fail. Undo the experiment and rerun the test before committing.

## Follow one Reel from Home

1. **Save a choice.** [MainActivity](../app/src/main/java/dev/feuscel/lifeisshort/MainActivity.kt) writes the switch state through
   [ScrollBlockerSettings](../app/src/main/java/dev/feuscel/lifeisshort/ScrollBlockerSettings.kt). Turning the app switch off pauses
   blocking and keeps individual choices. A saved preference cannot grant
   [screen consent](../app/src/main/java/dev/feuscel/lifeisshort/ScreenConsent.kt) or turn on Android accessibility.
2. **Check access.** Android calls `onAccessibilityEvent` in
   [ScrollBlockerService](../app/src/main/java/dev/feuscel/lifeisshort/ScrollBlockerService.kt). Events can arrive from other apps.
   Before inspecting a window, LIS checks consent, the package and enabled
   settings. A package change can clear an earlier navigation decision.
3. **Identify the screen.** `inspectInstagramWindow` looks for visible
   controls and IDs. [InstagramNavigation](../app/src/main/java/dev/feuscel/lifeisshort/InstagramNavigation.kt) remembers Home as
   the origin. A viewer can show a different tab underneath it, so the
   current tab alone cannot tell us where the user started.
4. **Decide.** `BlockingConfiguration.blocksViewer` applies the choices.
   For a blocked Home Reel, `decide` requests `BACK`. Repeated observations
   of the same viewer must not send another Back. The selected Reels tab
   has a separate path that tries Home first.
5. **Act.** The service checks that the active window and package still
   match before sending Back. A stale event must never navigate another app.

For the repeated-event case, read
`dmOriginSurvivesContentChangesAndBackIsSentOncePerViewer` in
[InstagramNavigationTest](../app/src/test/java/dev/feuscel/lifeisshort/InstagramNavigationTest.kt). It supplies timestamps directly,
so the test needs no sleeps.

## Pick the right place for a fix

| Symptom | Start here | Protect this behavior |
| --- | --- | --- |
| A normal YouTube shelf closes | [YouTubeShorts](../app/src/main/java/dev/feuscel/lifeisshort/YouTubeShorts.kt) | Only full viewer controls count. Repeated events should dismiss a viewer once. |
| TikTok sends an allowed feed to Profile | [TikTokWindow](../app/src/main/java/dev/feuscel/lifeisshort/TikTokWindow.kt) and [TikTokNavigation](../app/src/main/java/dev/feuscel/lifeisshort/TikTokNavigation.kt) | Distinguish selected tabs from visible labels. Leave messages and profiles available. |
| A shared TikTok video keeps playing | [TikTokDmWindow](../app/src/main/java/dev/feuscel/lifeisshort/TikTokDmWindow.kt), [TikTokDmLayout](../app/src/main/java/dev/feuscel/lifeisshort/TikTokDmLayout.kt) and [TikTokDm](../app/src/main/java/dev/feuscel/lifeisshort/TikTokDm.kt) | Use control types, geometry and the transition from chat. Never inspect message text. |
| A setup reminder comes back on rotation | [AccessibilityReminder](../app/src/main/java/dev/feuscel/lifeisshort/AccessibilityReminder.kt) | Dismissal lasts for this visit. A new visit can show the reminder again. |
| An upgrade changes someone’s switches | [ScrollBlockerSettings](../app/src/main/java/dev/feuscel/lifeisshort/ScrollBlockerSettings.kt) | Keep stored keys stable and test migrations before changing defaults. |

## Before submitting a fix

- Reproduce the smallest sequence in a [JVM test](../app/src/test/java/dev/feuscel/lifeisshort). Include a nearby
  screen that should stay open, repeated events and an app switch.
- Keep Android nodes inside the callback that owns them. For delayed work,
  request a fresh window and recheck consent, settings and focus. Never log
  screen content or attach real conversations to an issue.
- For UI changes, run the [device tests](../app/src/androidTest/java/dev/feuscel/lifeisshort) and follow the
  [manual test guide](testing.md). A passing policy test cannot confirm
  which controls a new Instagram or TikTok version exposes.
- Follow the [contribution workflow](../CONTRIBUTING.md#before-you-start).
  Mention any device checks you could not run.
