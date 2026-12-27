# AmosFloat development roadmap

## Completed
- Public GPL-3.0 repository, independent of the private remote-control project.
- AmosFloat 0.9.13 (versionCode 22), public prerelease with dedicated release certificate.
- Android CI successful: run 51921877249, commit 58b661d.
- 12 unit tests passed; APK v2/v3 signatures and downloaded release checksum verified.
- Encrypted signing-key backup and practical recovery verified. Keep private operational details outside this public repository.
- Czech and English Fastlane metadata.

## In progress: 0.9.14 (versionCode 23)
- [x] Move user-facing Java strings into default English and Czech Android resources (46 resource keys including app name).
- [x] Resource-level review of dialogs, notifications, accessibility labels and automatic Android language selection; device-based UX check remains pending.
- [x] No intended behavioral or visual changes; hardware verification remains pending.
- [x] NUC7 manual AAPT2/Java 21/D8/zipalign build, plus 12/12 JUnit tests.
- [ ] Independent GitHub CI on branch.
- [ ] Sign using existing release certificate, verify APK and checksum; do not publish without CI review.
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

### 0.9.14 development verification (2026-12-27)
- Package `cz.haamos.floating`, versionCode `23`, versionName `0.9.14`, minSdk 26 and targetSdk 36 confirmed from local unsigned APK.
- `values/strings.xml` and `values-cs/strings.xml` have 46 corresponding resource names; placeholders verified.
- No remaining Czech user-facing strings in checked Java files, and no new internet permission.
- Java compiled successfully against Android API 36; JUnit 12 tests passed; AAPT2 resources, D8 and zipalign succeeded.
- This confirms a local build, **not** yet a signed/publicly released build or a runtime test on Lenovo.
