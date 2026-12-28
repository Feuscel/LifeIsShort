# Instagram verification plan

Target Instagram 460.0.0.45.74 first. Record the Android version, device model,
Instagram version, LifeIsShort commit, switch settings and observed navigation.
Keep messages, account names and screenshots with personal details out of reports.

## Expected behavior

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

## Regression checks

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
structure before changing detection. Avoid matching localized labels or text.

Keep Instagram navigation state isolated. For the next app, define its sources
and expected exits first, route events by package, and give it independent
settings, screen detection and navigation tests. Repeat the Instagram checks
after routing changes.
