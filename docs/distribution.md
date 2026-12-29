# Distribution rehearsal

Neither channel is live. Keep Play Protect enabled. Stop if it blocks installation and record the warning and installer. Store acceptance and successful installation on a particular phone are separate checks.

## Signing and versions

The existing GitHub app signing certificate has SHA-256 fingerprint
`163bf9e2d1c0a0e3ded33ea47e6782f99374fdcc3073d4b615cfb8470107b614`.
Keep the package `dev.feuscel.lifeisshort`. For the first Play release, choose a Google-generated app signing key and a dedicated local upload key. Keep the existing GitHub signer for GitHub releases. Different app signing certificates prevent in-place updates between channels. Switching channels requires a clean install, which can remove saved settings. Never commit a keystore or put one in an issue.

| Build | Code | Purpose |
| --- | ---: | --- |
| 1.3.0 | 7 | Last public GitHub APK |
| 1.4.0-rc.1 | 8 | Private review only. Never upload this bundle. |
| 1.4.0-internal.2 | 8 | First Play test candidate. Supersedes internal.1, which was never uploaded. Use only if Play has never used 8. |
| 1.4.0 | 9 if release run 8 | Stable candidate after testing and approval |

GitHub release codes now equal the release workflow run number plus one. Before any new test upload, check every track and reserve a higher stable code if necessary. F-Droid reads the actual GitHub APK code through the recipe generator. Keep a single version code per stable release across stores. An installed code-8 review build cannot demonstrate a 7-to-8 upgrade.

## F-Droid

Use [reproducible builds](https://f-droid.org/en/docs/Reproducible_Builds/) with the public signed GitHub APK as the reference. The recipe pins the signer and declares NonFreeDep because LIS needs a supported proprietary app to block feeds. Ask maintainers to review that classification. Distribution links the developer alias, public repository, commit history and signing certificate. Audit them before submission if privacy matters.

1. Wait for an approved stable release containing the APK metadata fix. The historical 1.3.0 build reproduces locally but its signed APK contains a dependency metadata block flagged by F-Droid. Do not submit it or the private RC.
2. Install JDK 25, SDK 37 and the wrapper's Gradle version. Put Android build tools, fdroidserver and apksigcopier on PATH. Use a fresh full Git clone. A linked worktree can change Android's embedded revision information.
3. From the matching stable tag, download the APK and checksum from GitHub Releases. Follow [release verification](releasing.md). Generate the recipe in a clean [fdroiddata](https://gitlab.com/fdroid/fdroiddata) checkout. Replace the example version with the actual public tag.

```bash
tag=v1.4.0
apk="LifeIsShort-${tag#v}.apk"
sha256sum -c "$apk.sha256"
fdroid scanner -e "$apk"
bash scripts/fdroid-metadata.sh "$tag" "$apk" > ../fdroiddata/metadata/dev.feuscel.lifeisshort.yml
cd ../fdroiddata
fdroid lint -f dev.feuscel.lifeisshort
fdroid build --test dev.feuscel.lifeisshort
```

4. Verify with `apksigcopier compare --unsigned SIGNED_GITHUB.apk UNSIGNED_REBUILD.apk`. Resolve differences before asking for inclusion. A local match does not establish a match on F-Droid infrastructure. Confirm build server toolchain availability. Check both Fastlane locales, icon and screenshots, then follow the [submission process](https://f-droid.org/en/docs/Submitting_to_F-Droid/). The template uses manual updates. For later versions append a build entry and update the current version fields without deleting prior entries.

## Google Play internal test

1. In [Play Console](https://play.google.com/console/), select **Create app**, English (United States), **LifeIsShort**, **App**, **Free**. Review the declarations and [public profile fields](https://support.google.com/googleplay/android-developer/answer/13628312). A personal account can expose your legal name even with an alias. Confirm there is no prior upload for the package. Check any remaining phone and device verification prompts.
2. In **Testing → Internal testing**, start a draft release. Review [Play App Signing](https://developer.android.com/studio/publish/app-signing) and choose a Google-generated app signing key. Keep the app signing and upload certificate fingerprints separately. The upload key signs the AAB and Google signs delivered APKs.
3. Build from the reviewed commit with all RELEASE_* signing variables unset. Point BUNDLETOOL_JAR at the official [bundletool](https://github.com/google/bundletool/releases) JAR.

```bash
export APP_VERSION_NAME=1.4.0-internal.2 APP_VERSION_CODE=8
./gradlew bundleRelease
bash scripts/check-internal-bundle.sh app/build/outputs/bundle/release/app-release.aab
```

4. On a trusted computer, use the [local upload signing instructions](play-signing.md). Sign only the verified input. Keep the unsigned file, the old review-only bundle and the GitHub signing key out of Play Console.
5. Upload only the signed AAB to the internal draft. Check package, code, version and upload certificate. Review the [declaration draft](play-declarations.md) and complete the forms Play requests. Add test accounts privately. Review before rollout and share the [opt-in link](https://support.google.com/googleplay/android-developer/answer/9845334) only with authorized testers.
6. On a clean device or separate profile, install from Play and check the delivered APK certificate against the Play app signing certificate. Test future upgrades from an earlier Play build. Follow the [device checks](testing.md). Keep private messages and tester addresses out of issues.
7. For a [new personal developer account](https://support.google.com/googleplay/android-developer/answer/14151465), run a closed test with at least 12 testers continuously opted in for at least 14 days. Collect real feedback and apply for production access afterward. Internal testing alone does not count. Testers moving from internal to closed testing should leave the internal test before joining the closed one.
