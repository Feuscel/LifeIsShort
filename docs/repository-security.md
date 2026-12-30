# GitHub security setup

Only an administrator can apply these settings. Files in .github/rules describe
the intended rules and do not activate them on their own.

1. Open [Rulesets](https://github.com/Feuscel/LifeIsShort/settings/rules).
   Inspect existing rules before adding any. Use **New ruleset → Import a ruleset**
   for [main](../.github/rules/main.json) and [release tags](../.github/rules/releases.json).
   Confirm both are active. Main requires a current PR, resolved conversations and
   the three always-on GitHub Actions checks. A solo maintainer can merge after CI.
   Existing version tags cannot be moved or deleted.
2. Restrict creation of version tags to trusted release maintainers in a separate
   tag ruleset for `v*`. Use a creation restriction and grant bypass only to
   the release maintainer role. Keep update and deletion rules separate.
3. In [Advanced Security](https://github.com/Feuscel/LifeIsShort/settings/security_analysis),
   enable private vulnerability reporting, the dependency graph, Dependabot alerts,
   security updates, secret scanning and push protection. Verify the private report
   button on the Security tab. CodeQL uses the checked-in advanced workflow.
4. Review Actions permissions, users with write access and signing secret access.
   Repository secrets are available to trusted workflows on other branches.
   Keep the **release** environment restricted to tags matching `v*` with a
   required maintainer reviewer and administrator bypass disabled. A solo
   maintainer needs self-review enabled. Verify these settings before tagging.
   The environment gates the signing job. It cannot isolate repository secrets.
   Leave the originals intact until a separate migration has a verified backup
   and a recovery plan.
   Never print secrets, put them in issues or replace the existing release key.
5. On the next normal PR, verify that required checks appear and block merging
   until green. Check the ruleset insights for tags without pushing a test tag.

Review access after each maintainer change. Use [the release checklist](releasing.md)
for legitimate releases only.

## Checking Gradle security updates

After an Android Gradle Plugin upgrade, check both tool classpaths.

```sh
./gradlew :buildEnvironment
./gradlew :app:dependencies --configuration androidLintTool
```

Android Lint resolves its own copies of some libraries. When Gradle prints an arrow, the version
on the right is the one it selected. For example, the current build selects
HttpClient 4.5.14 even though one tool requests 4.5.6.

The root and app build scripts set minimum versions for indirect dependencies that
Dependabot could not update directly. Keep the Bouncy Castle modules aligned.
Remove a constraint when the plugin resolves a patched version without it.
Compare `./gradlew :app:dependencies --configuration releaseRuntimeClasspath`
before and after changes. Updating the Kotlin plugin can also change the
standard library packaged in the app. Check the dependency graph and alerts
after the next successful submission on main.
