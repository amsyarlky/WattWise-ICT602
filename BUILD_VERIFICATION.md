# Build verification

Verified on **17 November 2026 (Asia/Singapore)** using Android Studio and its embedded JDK.

## Results

| Check | Result |
| --- | --- |
| Debug APK | Built successfully |
| Signed release APK | Built successfully |
| Release signature | Verified using APK Signature Schemes v1 and v2; one RSA 3072-bit signer |
| JVM calculation tests | 5 passed; 0 failed, skipped or errored |
| Android lint | 0 errors; 9 warnings |
| Device integration test | 1 passed; 0 failed, skipped or errored |
| Device | Medium Phone emulator, Android 7.0 / API 24 |
| App launch | Installed and opened successfully in the emulator |

The JVM tests cover every tariff boundary, the assignment examples with corrected arithmetic, rebate rounding, invalid input, and monotonic totals/rebate reductions across all 1000 allowed usage values.

The device integration test uses a separate test database. It verifies storing all inputs and outputs, January-to-December ordering, rejecting duplicate months, editing and recalculating a record, persistence after closing and reopening SQLite, and deletion. It also opens the real calculator UI, checks 467 kWh at 5% gives a total display of RM163.17 and a final display of RM155.01, and verifies 1001 kWh produces an input error.

The remaining lint warnings concern the intentionally pinned build/target versions, newer backup-configuration guidance, and translation of English text. There are no remaining lint errors. The app is an English-language assignment project targeting API 35 and supporting API 23 onward; API 24 was tested on a running device. Other API levels have not been tested on a device.

## Scope limits and remaining submission steps

- The actual student photograph was not supplied. The app currently includes a temporary silhouette and a working system photo-picker flow. Add the real photograph before recording; embed it as described in the submission guide for visibility on fresh installations.
- Photo selection, external website browsing, screen rotation and large-font layouts were not included in the automated device check.
- The supplied GitHub profile is the default About-page website. Replace it with the actual application repository URL after publication.
- No GitHub repository has been published and no YouTube video has been uploaded. The included demonstration script explains the app and its expected results.
- The signed APK is signed with the new project-specific release key. Its private backup and passwords are supplied separately and excluded from the source archive.

## Signing certificate

Certificate SHA-256 fingerprint:

`f433511ef7b38458837bd38f6972aea924455d013ef9b20ac2b38a0374f0f19f`

The source archive includes shareable Android Studio run configurations: **Verify WattWise** for builds, calculation tests and lint, and **Device checks** for the Android integration test. Device checks require a running emulator or connected Android device.
