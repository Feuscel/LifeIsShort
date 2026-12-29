# Distribution rehearsal

Neither channel is live. Keep Play Protect enabled. Stop if it blocks installation and record the warning and installer. Store acceptance and successful installation on a particular phone are separate checks.

## Signing and versions

The existing GitHub app signing certificate has SHA-256 fingerprint
`163bf9e2d1c0a0e3ded33ea47e6782f99374fdcc3073d4b615cfb8470107b614`.
Keep the package `dev.feuscel.lifeisshort` and that app signing identity across stores for in-place upgrades. Never commit or attach a keystore.

| Build | Code | Purpose |
| --- | ---: | --- |
| 1.3.0 | 7 | Last public GitHub APK |
| 1.4.0-rc.1 | 8 | Private review only. Never upload this bundle. |
| 1.4.0-internal.1 | 8 | Separate unsigned input for the first internal track, only if Play has never used 8 |
| 1.4.0 | 9 if release run 8 | Stable candidate after testing and approval |

GitHub release codes now equal the release workflow run number plus one. Before any new test upload, check every track and reserve a higher stable code if necessary. F-Droid reads the actual GitHub APK code through the recipe generator. Keep a single version code per stable release across stores. An installed code-8 review build cannot demonstrate a 7-to-8 upgrade.

## F-Droid

Check the [inclusion policy](https://f-droid.org/en/docs/Inclusion_Policy/) and [new app checklist](https://gitlab.com/fdroid/fdroiddata/-/blob/master/.gitlab/merge_request_templates/Default.md) before opening a public request. F-Droid normally expects six months of active public development. The first public-source commit is dated October 4, 2026. Reassess on or after April 4, 2027 if development has remained public and active. Earlier consideration requires evidence for an exception, such as existing users. Download counts alone cannot distinguish users from build verification.

Use **Feuscel** as the author and the project contact email. Keep descriptions, images and release notes in the repository’s Fastlane folders. Check the listing against the actual release and add the changelog for its final code. Search existing F-Droid issues and packaging requests before filing. Explain manual updates because stable codes come from the GitHub release workflow.

Use [reproducible builds](https://f-droid.org/en/docs/Reproducible_Builds/) with the public signed GitHub APK as the reference. The recipe pins the signer and declares NonFreeDep because LIS needs a supported proprietary app to block feeds. Ask maintainers to review that classification. Distribution links the developer alias, public repository, commit history and signing certificate. Audit them before submission if privacy matters.

1. Wait for an approved stable release containing the APK metadata fix. The historical 1.3.0 build reproduces locally but its signed APK contains a dependency metadata block flagged by F-Droid. Do not submit it or the private RC.
2. Install JDK 25, SDK 37 and the wrapper's Gradle version. Put Android build tools, Gradle, unzip, fdroidserver and apksigcopier on PATH. The helper checks the release signer, package, version and embedded Git revision against the tag. Use a fresh full Git clone. A linked worktree can change Android's embedded revision information.
3. From the matching stable tag, download the APK and checksum from GitHub Releases. Follow [release verification](../RELEASING.md). Generate the recipe in a clean [fdroiddata](https://gitlab.com/fdroid/fdroiddata) checkout. Replace the example version with the actual public tag.

```bash
tag=v1.4.0
apk="LifeIsShort-${tag#v}.apk"
sha256sum -c "$apk.sha256"
fdroid scanner -e "$apk"
bash scripts/fdroid-metadata.sh "$tag" "$apk" > ../fdroiddata/metadata/dev.feuscel.lifeisshort.yml
cd ../fdroiddata
fdroid lint -f dev.feuscel.lifeisshort
fdroid build --test --scan-binary --stop dev.feuscel.lifeisshort
```

4. Verify with `apksigcopier compare --unsigned SIGNED_GITHUB.apk UNSIGNED_REBUILD.apk`. Resolve differences before asking for inclusion. A local match does not establish a match on F-Droid infrastructure. Confirm build server toolchain availability. Check both Fastlane locales, icon and screenshots, then follow the [submission process](https://f-droid.org/en/docs/Submitting_to_F-Droid/). The template uses manual updates. For later versions append a build entry and update the current version fields without deleting prior entries.

## Google Play internal test

1. Finish identity and phone verification. Review [public profile fields](https://support.google.com/googleplay/android-developer/answer/13628312) before distribution. A personal account can expose your legal name even with an alias. Confirm ownership of the package and check prior version codes in App Bundle Explorer.
2. Review [Play App Signing](https://developer.android.com/studio/publish/app-signing) before enrollment. To support existing installations, use the existing app signing key via Google's approved enrollment process. Confirm the app signing certificate above. Register a separate upload key and verify its fingerprint independently. Stop on mismatch. The upload key signs the AAB and Google signs delivered APKs.
3. Build from the reviewed commit with all RELEASE_* signing variables unset. Point BUNDLETOOL_JAR at the official [bundletool](https://github.com/google/bundletool/releases) JAR.

```bash
export APP_VERSION_NAME=1.4.0-internal.1 APP_VERSION_CODE=8
./gradlew bundleRelease
bash scripts/check-internal-bundle.sh app/build/outputs/bundle/release/app-release.aab
```

4. After authorization, sign a copy using the registered upload key in a secure environment. Verify with `jarsigner -verify FILE.aab` and compare `keytool -printcert -jarfile FILE.aab` with the upload certificate. Keep the unsigned file and the review-only bundle out of Play Console.
5. In **Testing → Internal testing**, create a private tester list, add the Google account used on the Pixel, and prepare a draft release. Use the [declaration draft](play-declarations.md) and review all required forms. Check the [internal track instructions](https://support.google.com/googleplay/android-developer/answer/9845334). Share the opt-in link privately only after approval to roll out internally. Internal testing alone does not satisfy any mandatory closed testing requirement.
6. Verify the Play-delivered APK signer and upgrade from the official v1.3.0 installation. Use a separate device or profile for clean install. Follow [device checks](../TESTING.md) and record actual feed behavior, withdrawal and battery results. Never include private messages or tester emails in issues.
