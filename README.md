# WattWise — ICT602

A native Android application for estimating monthly electricity bills using the tariff in the ICT602 individual assignment. Built in Java with Android Views and an offline SQLite database. No app account or network permission is required.

**Student:** ALIF AMSYAR BIN SAHRUL NIZAM  
**Student ID:** 2024691004  
**Course:** ICT602 — MOBILE TECHNOLOGY AND DEVELOPMENT  
**GitHub:** https://github.com/amsyarlky

## Open and run

1. Extract this project into a short path, such as `C:\Projects\WattWise`.
2. In Android Studio, choose **Open** and select the folder containing `settings.gradle`.
3. Use Android Studio's embedded JDK (17 or 21). Install Android SDK Platform 35 and Build Tools 35.0.0 if prompted. Let Gradle sync finish; the first sync requires internet.
4. Choose an emulator or USB-connected Android device running Android 6.0 or later, then click **Run**.
5. Open **About & help → Choose my photo** and select your real student photo. The included silhouette is a temporary avatar, not the student's photograph.
6. After publishing the project, open **Update website link** and enter the actual app repository URL. Until then the app links to the supplied GitHub profile.

The project pins Android Gradle Plugin 8.10.1 and Gradle 8.11.1. These versions match the installed Android Studio generation and [Android's documented compatibility table](https://developer.android.com/build/releases/agp-8-10-0-release-notes).

## Features and rubric mapping

| Area | Implementation |
| --- | --- |
| Input/output | Month spinner; whole-number kWh input, 1–1000; 0–5% rebate SeekBar; total charges and final cost on the calculator screen |
| Offline database | SQLite stores month, usage, rebate, unrounded total charges and rounded final cost |
| List view | Actual Android `ListView`, ordered by month; each row shows month and final cost only |
| Detail/edit/delete | Separate detail Activity shows all five required fields; edit recalculates; delete requires confirmation |
| Layout | Custom WattWise name, lightning-bolt launcher icon, teal/lime palette and light theme |
| About | Supplied student information, selectable real photo, copyright, clickable HTTPS website and detailed instructions |
| Good design | Numeric keyboard, range validation, same-page results, breakdown, empty state, duplicate-month handling and save notices |

## Calculation decisions

| Block | Rate |
| --- | --- |
| First 200 kWh | RM0.218/kWh |
| Next 100 kWh, 201–300 | RM0.334/kWh |
| Next 300 kWh, 301–600 | RM0.516/kWh |
| Remaining units, 601–1000 | RM0.546/kWh |

`Final cost = total charges × (1 − rebate / 100)`.

The brief contains mistakes: `150 × 0.218` is **RM32.700**, not RM32. At 5% rebate the correct 150 kWh final cost is **RM31.07**, rather than the sample's RM30.40, which starts from its incorrect RM32. The final block is described as “next 300” but its explicit 601–1000 range spans 400 units. This implementation follows the stated rates and the explicit range, with a 1000 kWh maximum. The brief's 115 kWh example correctly displays RM25.07; its exact value is RM25.070.

Calculations use integer thousandths of an RM (mills) and `BigDecimal`. The exact total is retained, rebate is applied to that exact amount, and the final cost is rounded **HALF_UP** to two decimal places. The database stores `total_mills` and `final_cents`; the UI shows an unrounded total in the breakdown as well as two-decimal currency outputs. This avoids floating-point errors and premature rounding.

| kWh | Rebate | Exact total (RM) | Displayed final (RM) |
| --- | --- | --- | --- |
| 1 | 0% | 0.218 | 0.22 |
| 115 | 0% | 25.070 | 25.07 |
| 150 | 5% | 32.700 | 31.07 |
| 250 | 0% | 60.300 | 60.30 |
| 467 | 5% | 163.172 | 155.01 |
| 551 | 5% | 206.516 | 196.19 |
| 1000 | 5% | 450.200 | 427.69 |

There is one record per month because the assignment supplies a month but no year. Saving a second estimate for a month offers to replace its existing record. Editing into a different occupied month is blocked to prevent data loss. Calculating previews the result; **Save this bill** commits it. Changing an input hides the old result until recalculation.

## Source map

- `MainActivity.java`: calculator, validation, rebate control, results, saving and editing.
- `HistoryActivity.java`: monthly ListView and empty state.
- `DetailActivity.java`: saved bill details, edit navigation and confirmed deletion.
- `AboutActivity.java`: student details, photo selection, clickable website and help.
- `BillCalculator.java`: deterministic tariff and rounding logic, independent of Android.
- `BillDatabase.java`: SQLite schema, parameterized queries, CRUD and unique-month constraint.
- `BaseActivity.java`, `Ui.java`: shared navigation, insets, typography and layout helpers.
- `app/src/test/`: JVM tariff, rounding, validation and all-input monotonicity tests.
- `app/src/androidTest/`: device SQLite persistence/CRUD and calculator UI smoke checks.

## Build and check

On Windows, from the project directory:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest
```

The debug APK is in `app/build/outputs/apk/debug/`. Unit-test and lint reports are under `app/build/reports/`. To run the included device checks, install both debug APKs on a disposable test device, then run:

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w com.amsyarlky.wattwise.test/com.amsyarlky.wattwise.SmokeInstrumentation
```

## Release signing

In Android Studio select **Build → Generate Signed App Bundle or APK → APK**, then create or select your release keystore, select **release**, and finish the wizard. Keep the keystore and its passwords private; they are needed to update the same installed app.

For command-line signing, create a local, ignored `keystore.properties` file:

```properties
storeFile=C:/private/wattwise-release.jks
storePassword=YOUR_OWN_PASSWORD
keyAlias=wattwise
keyPassword=YOUR_OWN_PASSWORD
```

Then run `gradlew.bat assembleRelease`. Without this file, the release build is intentionally unsigned. Never upload this properties file or the keystore to GitHub. See [Android's signing documentation](https://developer.android.com/studio/publish/app-signing).

## Submission

Follow `SUBMISSION_GUIDE.md` for the demonstration script and final submission checklist. The assignment's submission items are the real app GitHub URL and the real YouTube demonstration URL. Source files alone do not replace those links.

## References

- The supplied ICT602 individual assignment brief provides the tariff, app requirements and submission requirements. The app implements that assignment tariff rather than presenting it as a current utility-company tariff.
- [Android SQLite APIs](https://developer.android.com/training/data-storage/sqlite).
- [Android ListView reference](https://developer.android.com/reference/android/widget/ListView).
- [Android persistent document access](https://developer.android.com/training/data-storage/shared/documents-files).

Copyright © 2026 ALIF AMSYAR BIN SAHRUL NIZAM. All rights reserved.
