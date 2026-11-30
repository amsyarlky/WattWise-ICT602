# WattWise

<p align="center">
  <img src="screenshots/calculator.png" width="270" alt="WattWise calculator screen"/>
  &nbsp;&nbsp;
  <img src="screenshots/about.png" width="270" alt="WattWise about screen"/>
</p>

WattWise is a simple Android app I built for the ICT602 individual assignment. You pick a month, type in how many electricity units you used (1 to 1000 kWh), and set a rebate from 0% to 5%. It works out the total charges for that month and the final cost after the rebate, and you can save bills on your phone to look at later. Everything runs offline on the device - no account, no internet needed.

**Student:** ALIF AMSYAR BIN SAHRUL NIZAM
**Student ID:** 2024691004
**Course:** ICT602 - MOBILE TECHNOLOGY AND DEVELOPMENT

1. Extract this project into a short path, such as `C:\Projects\WattWise`.
2. In Android Studio, choose **Open** and select the folder containing `settings.gradle`.
3. Use Android Studio's embedded JDK (17 or 21). Install Android SDK Platform 35 and Build Tools 35.0.0 if prompted. Let Gradle sync finish; the first sync requires internet.
4. Choose an emulator or USB-connected Android device running Android 6.0 or later, then click **Run**.

- Month picker (January to December), kWh input and a rebate slider on one screen
- Shows the total charges and final cost straight away, plus a breakdown of how it worked that out
- Saves each bill in a local SQLite database on the phone
- The saved bills screen lists only the month and final cost, the way the assignment asks
- Tap a saved bill to see everything, edit it or delete it (delete asks first)
- Rejects invalid input like 0, 1001, decimals or letters
- About page with my details, the app website link and instructions on using it

## How to open it

1. Clone or download this project.
2. Open Android Studio, then File > Open and pick this folder (the one with `settings.gradle`).
3. Let Gradle sync finish (first time needs internet), then press Run with an emulator or your phone.

The app targets Android 6.0 (API 23) and up.

## How the cost is worked out

The app uses the tariff from the assignment brief:

| Units | Rate |
| --- | --- |
| First 200 kWh | RM0.218 per kWh |
| Next 100 kWh (201-300) | RM0.334 per kWh |
| Next 300 kWh (301-600) | RM0.516 per kWh |
| Remaining up to 1000 kWh (601-1000) | RM0.546 per kWh |

For example, 467 kWh is 200 x RM0.218 + 100 x RM0.334 + 167 x RM0.516 = RM163.172, and with a 5% rebate the final cost is RM155.01.

One thing to note: the example in the brief says 150 kWh costs RM32, but by the rates given it should be 150 x RM0.218 = RM32.70 (RM31.07 after a 5% rebate). The app follows the rates in the tariff table, so that is what it shows.

The app keeps the total exact while calculating and only rounds the final cost to 2 decimal places, so the amounts stay correct.

Money calculations are based on integer-thousandths of a ringgit (mills) and `BigDecimal` so that there is precise calculation of the amounts and the rebate is applied to that. The final price is then rounded to two decimal places using `HALF_UP` rounding. Both `total_mills` and `final_cents` are stored as integers within the database. The UI displays the total before rounding, as well as the 2 decimal place monetary values.

## Building

Open the project in Android Studio and press Run. To make the installable APK: Build > Generate Signed App Bundle or APK, and follow the wizard with your own keystore. Never commit your keystore or its passwords to GitHub.

Copyright (c) 2026 ALIF AMSYAR BIN SAHRUL NIZAM. All rights reserved.
