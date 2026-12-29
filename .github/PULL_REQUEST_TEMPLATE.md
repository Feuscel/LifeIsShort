<!-- Prefix every commit subject and the PR title with [FEATURE], [BUGFIX], [DOCS], or [CHORE]. -->

## Related issue (required)

Reference the issue opened before this PR. Add `Closes #123` if this PR resolves it, or `Refs #123` otherwise.

## Summary

Describe the change and the problem it solves.

## Testing

- [ ] `./gradlew lintDebug`
- [ ] `./gradlew assembleDebug assembleDebugAndroidTest`
- [ ] `./gradlew connectedDebugAndroidTest` (when a device or emulator is available)

## Checklist

- [ ] Commit subjects use a single category and keep issue references in the body.
- [ ] I updated relevant documentation.
- [ ] I linked the issue this PR addresses.
- [ ] I removed private or identifying information from screenshots and logs.
- [ ] I did not include generated build output, local configuration, or signing credentials.
