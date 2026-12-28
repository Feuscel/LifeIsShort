# LifeIsShort 1.4.0 release notes • draft

**Upgrading from 1.3.0?** Open LIS once. Read the screen access disclosure and choose **Agree and start blocking** if Android access is already on. If it is off, choose **Agree and open settings** and enable LifeIsShort. Until you agree, blocking stays paused. Your feed choices are preserved.

- Read the privacy policy offline before deciding. Withdraw consent at any time from **Privacy policy**.
- Follow the setup guide if Android restricts accessibility access. The guide cannot remove a Play Protect block.
- Use LIS in French, including the guide, privacy policy and consent screen.
- LIS skips window queries when you deselect every Instagram or TikTok feed.

## Maintainer checks before publication

The review AAB uses 1.4.0-rc.1 (8). It is for review only. The last public APK was 1.3.0 (7). Keep the review bundle out of Play and GitHub Releases. Confirm the registered upload certificate and coordinate increasing version codes across channels before uploading a separate build.

- [ ] Verify upgrade, refusal, withdrawal, French large text and TalkBack on Pixel 10 Pro XL with Android 17.
- [ ] Follow [device tests](../TESTING.md) with Instagram 460.0.0.45.74, TikTok 48.3.15 and YouTube. Record the YouTube version and compare battery use with the service off and on.
- [ ] Verify the hosted policy over HTTPS. Compare both store listings with device captures and record the [review demo](play-declarations.md).
- [ ] Review the final diff from v1.3.0, merge approved changes and confirm main CI. Check the release workflow’s next version code and obtain release approval before tagging.
- [ ] Follow the [release checklist](../.opencode/skills/github-contribution-workflow/SKILL.md#release-checklist) to verify published files, checksum, signing certificate, version and documentation.
