# AmosFloat development roadmap

## Completed
- Public GPL-3.0 repository, independent of the private remote-control project.
- AmosFloat 0.9.13 (versionCode 22), public prerelease with dedicated release certificate.
- Android CI successful: run 51921877249, commit 58b661d.
- 12 unit tests passed; APK v2/v3 signatures and downloaded release checksum verified.
- Encrypted signing-key backup and practical recovery verified. Keep private operational details outside this public repository.
- Czech and English Fastlane metadata.

## Next: 0.9.14 (versionCode 23)
- [ ] Move user-facing Java strings into default English and Czech Android resources.
- [ ] Review dialogs, notifications, accessibility labels and system-language selection.
- [ ] Preserve existing behavior and design.
- [ ] Run unit tests, local build and independent GitHub CI.
- [ ] Sign with existing release certificate; verify APK and checksum.
- [ ] Test release installation and settings migration before replacing legacy test builds.

## Distribution
- [ ] Actual Czech and English screenshots and store graphics.
- [ ] Complete README, user guide and privacy documentation.
- [ ] Review dependencies and reproducibility.
- [ ] Evaluate and submit to IzzyOnDroid and F-Droid according to their requirements.
- [ ] Consider Google Play later.
- [ ] Arrange independent encrypted signing-key recovery copy and separately protected recovery credentials.

## Release rules
Never publish signing keys or passwords. Do not replace the signing identity. Earlier test-signed installations cannot be updated directly by the release-signed APK; uninstalling may erase settings. Obtain approval before removing a user's existing installation. Record test evidence and update this roadmap after each milestone.
