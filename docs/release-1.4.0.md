# LifeIsShort 1.4.0 (unreleased)

**Upgrading from 1.3.0?** Open LIS once after the update. Your feed choices stay saved. Blocking pauses until you review screen access and agree.

- If Accessibility is already on, tap **Agree and start blocking**.
- Otherwise, tap **Agree and open settings** and turn on LifeIsShort.
- Choose **Not now** to adjust your feeds with blocking paused.

## What changes

- **TikTok** takes you to Profile instead of Inbox when you open a blocked feed. Choose For You, Following and Friends separately.
- **Shared TikTok videos** have their own switch, off by default. Turn it on to return to the conversation when a shared video opens. Messages stay available. **Block all four** includes this switch.
- **Privacy policy** shows your installed version and works offline. Tap **Withdraw consent** to stop processing. To revoke system access, turn off LifeIsShort in Android Accessibility.
- **French** is available throughout LIS, including setup, consent and the privacy policy.
- **Permissions** no longer include notification or foreground service requests.

If Android restricts the Accessibility switch after installation, follow the in-app setup guide. If Play Protect blocks installation, keep protection enabled. The setup guide cannot unblock an installation.

## Maintainer checks before publication

The [version plan](distribution.md) reserves code 8 for internal testing. The private 1.4.0-rc.1 (8) review bundle predates the final TikTok changes. Keep it out of Play and GitHub Releases. The last public APK was 1.3.0 (7).

- [ ] Verify the registered upload certificate and highest code across Play tracks. Test a clean install and upgrade with a compatible signer. Record any Play Protect block.
- [ ] Verify refusal, withdrawal, French large text, TalkBack and backup restore on Pixel 10 Pro XL with Android 17.
- [ ] Repeat the [device tests](testing.md) on the final candidate with Instagram 460.0.0.45.74, TikTok 48.3.15 and YouTube. Record the YouTube version and compare battery use with the service off and on.
- [ ] Compare both store listings with current device captures and record the [review demo](play-declarations.md).
- [ ] Confirm main CI and release approval before tagging. Release run 8 would produce code 9. If the run number changes, update the English and French changelog filenames to match the actual code.
- [ ] Follow the [release checklist](../.opencode/skills/github-contribution-workflow/SKILL.md#release-checklist) to verify published files, checksum, signing certificate and version. Include the user-facing notes above in the release description.
- [ ] Once published, update the README, installation guide, screenshots, website and hosted policy to describe Profile and consent as released features. Keep the 1.3.0 guidance available for existing users.
