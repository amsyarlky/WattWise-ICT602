# Finish and submit WattWise

## Personalize the installed app

Your supplied name, student ID, course code and course name are included. Open **About & help**, select your actual student photo, and update the website link to the app's real GitHub repository after publishing. The initial silhouette does not satisfy the student's picture requirement by itself.

The photo picker saves the photo choice on that device. A fresh install starts with the silhouette. If your lecturer must see your actual picture immediately after installing a fresh APK, replace `app/src/main/res/drawable/student_photo.xml` with your own `student_photo.jpg` (remove the XML file so there is only one resource with that name), change the default `photoHint` text in `AboutActivity.java` to `Student photo`, and rebuild the signed APK. Do not substitute a generated portrait for a real student photo.

## Publish the source

1. Sign into your own GitHub account in Android Studio under **Settings → Version Control → GitHub**.
2. Open the prepared project. Choose **VCS → Share Project on GitHub**, or **Git → GitHub → Share Project on GitHub**, depending on your Android Studio version.
3. Use a repository name such as `WattWise-ICT602`. Include the app source, resources, Gradle files, wrapper, tests, README and this guide. Exclude all build folders, `.gradle`, `local.properties`, signing keys and `keystore.properties`; the supplied `.gitignore` covers them.
4. Confirm the uploaded repository actually contains the source files and is accessible to your lecturer.
5. Copy its exact URL. Update the About-page website link on your demonstration device. For the same default link on every fresh install, update the `website` string in `app/src/main/res/values/strings.xml` to this real repository URL, then rebuild and sign.

## Demonstration plan: approximately 4–5 minutes

Record the application in light mode. WattWise uses an explicit light theme; keep the device and any browser shown in the recording in light mode too. Add your own spoken explanation and show your own work clearly.

| Time | Show on screen | Suggested explanation |
| --- | --- | --- |
| 0:00–0:25 | Calculator, logo and navigation | “I am Alif Amsyar bin Sahrul Nizam, student ID 2024691004. WattWise is my ICT602 monthly electricity-bill estimator.” |
| 0:25–1:20 | Select March, enter 467 kWh, choose 5% and calculate | “The first 200 units cost RM43.600, the next 100 cost RM33.400, and the remaining 167 cost RM86.172. The exact total is RM163.172. A 5% rebate gives RM155.01 after final rounding.” |
| 1:20–1:45 | Save this bill, then Saved bills | “All inputs and both outputs are stored in SQLite on the device. This ListView displays only the month and final cost.” |
| 1:45–2:15 | Open March details | “The separate detail page shows the month, usage, total, rebate and final cost, plus the tariff breakdown.” |
| 2:15–2:50 | Edit March to 551 kWh at 5%, recalculate and save | “Editing recalculates the bill. The exact total is now RM206.516 and the final cost is RM196.19.” |
| 2:50–3:15 | Return to calculator, enter 1001 and then blank usage | “The app rejects invalid usage and gives a helpful error. Usage must be a whole number from 1 to 1000.” |
| 3:15–3:40 | Close and reopen app, revisit Saved bills | “The saved record remains after reopening because storage is local and persistent. Calculations and saved bills also work without internet.” |
| 3:40–4:00 | Delete the sample bill after confirming | “Deletion requires confirmation to avoid accidental removal.” |
| 4:00–4:45 | About & help, real photo, student details, instructions and website | “The About page includes my student information, copyright, detailed instructions and a clickable link to the application's GitHub repository.” Open the actual app repository link. |

Optional extra checks: save January as well as March to demonstrate calendar ordering; save a second March calculation to show the replace confirmation; press Cancel to demonstrate preserving the original. Do not show signing passwords in the video.

## Manual acceptance checks

- Blank month: helpful prompt, no calculation saved.
- Blank usage, 0, 1001, negative or decimal input: rejected. The numeric keyboard reduces invalid entry; validation still protects pasted text.
- 1 kWh, 0%: final RM0.22; 1000 kWh, 5%: final RM427.69.
- 200, 300 and 600 kWh: exact totals RM43.600, RM77.000 and RM231.800.
- 467 kWh, 5%: total display RM163.17; exact total RM163.172; final RM155.01.
- Change an input after calculating: old results are hidden until recalculation.
- Save January and December: ListView orders January first, with only month and final cost in each row.
- Save an occupied month: replacement needs confirmation. Editing into another occupied month is blocked.
- Open details; edit usage and rebate; save; verify the updated amount on both detail and list pages.
- Close/reopen and use airplane mode: database records remain and calculations work.
- Delete: Cancel retains the record; Delete removes it and updates the list.
- Rotate with an entered or calculated bill: inputs and current preview remain consistent.
- Inspect at a small screen size and large system font: scroll to all fields, results and action buttons.
- Choose your real photo, reopen About and verify it remains visible.
- Tap the website link and verify it opens the actual app repository.
- Install the final signed release APK and repeat the main flow.

## Upload the video and submit

Upload your narrated demonstration to your individual YouTube channel. Confirm that your lecturer can open its viewing URL; choose visibility according to your lecturer's instructions. Submit the **actual GitHub application repository URL** and **actual YouTube demonstration URL** through the course submission channel.

The brief says **Week 10** but does not supply a calendar date. Confirm the exact deadline in your course portal.

## Understanding the sample discrepancy

If asked about the 150 kWh example, explain the arithmetic: `150 × RM0.218 = RM32.70`; at 5% rebate, `RM32.70 × 0.95 = RM31.065`, rounded HALF_UP to **RM31.07**. The brief's RM32 and RM30.40 samples are inconsistent with its stated tariff. The application and its tests use the tariff rates.
