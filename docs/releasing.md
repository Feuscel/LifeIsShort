# Publishing a signed Android release

Release APKs are signed with the project's release key. Keep the original release keystore backed up securely. The workflow uses these repository Actions secrets under **Settings → Secrets and variables → Actions**:

- `RELEASE_KEYSTORE_BASE64`: the keystore file encoded as base64.
- `RELEASE_STORE_PASSWORD`: the keystore password.
- `RELEASE_KEY_ALIAS`: the key alias.
- `RELEASE_KEY_PASSWORD`: the key password.

Do not replace an existing release key. Losing it prevents users from
installing updates over existing APKs. Never put signing files or credentials
in a commit, issue, pull request or build log.

Tags must use the `vMAJOR.MINOR.PATCH` format (for example, `v1.0.0`). The release workflow uses its GitHub Actions run number plus one. Code 8 is reserved for internal testing, so release run 8 produces code 9. Before another internal upload, check all Play tracks and the next GitHub code. See [distribution checks](distribution.md).

Merge the reviewed PR and wait for Android verification on main. Push a fresh
version tag on that exact commit to trigger [the release workflow](../.github/workflows/release.yml).
Review the deployment request as described under [Release permissions](#release-permissions).
Confirm its signature and checksum steps pass and both the APK and checksum
appear on GitHub Releases. Never upload an unsigned build or reuse a tag.

## Before sharing any build

- [ ] Choose a fresh version name and supply both Gradle variables. Plain local builds use `0.0.0-local.1 (1)`. CI builds use the run ID and attempt. Neither is a public version. For Play use the [internal bundle check](distribution.md#google-play-internal-test) and check the highest uploaded code across tracks.
- [ ] For a device test, use a unique suffix such as `-dm.3`. Keep the code compatible with the intended installation. Generate the APK, HTML and checksums together in a fresh directory. Example for a private debug test only:

```bash
export APP_VERSION_NAME=1.4.0-dm.3 APP_VERSION_CODE=8
./gradlew testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
python3 scripts/test-kit.py app/build/outputs/apk/debug/app-debug.apk build/test-kits
```

- [ ] Run `sha256sum -c *.sha256` inside the generated folder. Check the installed version, HTML title, report, both policy languages and any additional test instructions against that exact APK. Never reuse a previous checklist for a different build.
- [ ] For a stable release, use the tag workflow above. It checks the newest stable tag, version, APK filename, embedded source revision, policies, signature and checksum. Compare the release notes, README, website and store changelogs against the shipped features. Label differences between public and test builds explicitly.

## Release permissions

Check [repository protections](repository-security.md) first. The workflow
checks the tag, version and main commit, then runs tests and lint. In Actions,
open the run and review the tag and commit before approving the **release**
deployment. Approval authorizes signing and automatic GitHub publication.
Reject unexpected requests. Keep main stable through the second checkout.
The signing job rechecks main and the latest stable tag after approval.

Only the assembly step in this workflow receives signing credentials.
Repository secrets remain available to other trusted workflows until migrated.
A separate publish job downloads the verified APK and checksum, rechecks
the checksum and uses write access without checking out project code.
If the temporary artifact expires after one day, rerun all jobs for the
same workflow run after confirming that main still matches and the release
was not already published. Never move an existing tag.

## Prepare a Google Play internal bundle

Use **Actions → [Prepare unsigned Play bundle](../.github/workflows/play-bundle.yml) → Run workflow** on
`main` after reviewing the commit and its CI results. This workflow does
not sign, publish or contact Play Console.

1. Choose a fresh version such as `1.4.0-internal.3`. Enter a positive
   Android code higher than every code already uploaded across Play tracks.
   Coordinate the next stable release code before using the reserved range.
   The workflow cannot check which codes Play has used.
2. Check the commit in the run summary. Download the artifact within seven
   days and extract it. It contains the unsigned AAB and a SHA-256 file.
3. On a trusted computer, compare the AAB digest against the run summary
   using `sha256sum` or PowerShell `Get-FileHash`. Stop on any mismatch.
   Sign a separate copy locally with the Play upload key. Only that signed
   copy goes into an internal test draft.

PRs changing the workflow or validation scripts exercise the build with
test metadata and skip artifact upload. For local checks use a fresh clone
so Android embeds the source revision. After the [internal build](distribution.md#google-play-internal-test),
run `bash scripts/package-play-bundle.sh` with the same environment variables.
The script requires a new `build/play-unsigned` directory for each build.
