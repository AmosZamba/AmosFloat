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
- [x] Independent GitHub CI on branch: 52076270745 (success), PR #1 merged to main (813b7f3).
- [x] Signed on NUC7 using the existing release certificate; APK v2/v3 signature, cert SHA-256 and zip alignment verified.
- [x] Published APK and checksum as GitHub prerelease v0.9.14; downloaded both again and verified SHA-256 and production certificate.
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

### Local signed artifact
- Path on NUC7: `/home/nucadmin/amosfloat-public.F5vfhj/.build-v0914/release/AmosFloat-v0.9.14.apk` (not committed).
- SHA-256: `b1c71cce11b8eb6c48c9c21497e13b376c098fbeaffb63081d6ca2984c744307`
- Certificate SHA-256: `03a01886af5d2e037f55707a71567b5249570190727929bb1cdb2767e946a619`
- No installation or removal was performed on the Lenovo tablet.
