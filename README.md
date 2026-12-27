# FORGE

**Forge your discipline. Track your progress. Build consistency.**

FORGE is an Android fitness, nutrition, and habit-tracking application
built with Kotlin and Jetpack Compose. It brings workout tracking,
nutrition logging, fasting plans, progress monitoring, and daily habit
streaks into one black-and-red interface.

> **Project status:** The Android debug APK has successfully built
> through GitHub Actions. Individual features---especially
> Firebase-powered food scanning and device-dependent tracking---still
> need testing on real devices.

## Features

### Training modes

-   **Running and walking:** GPS-based workout tracking, route and pace
    information, and run/walk telemetry.
-   **Step calibration:** Calibrate stride length before relying on
    step-derived distance.
-   **Cycling and hiking:** GPS workout modes with activity-specific
    metrics.
-   **Skipping rope:** Motion-sensor-based jump counting, sets, and rest
    timing.
-   **Strength training:** Exercise library, sets, weights, and rest
    periods.
-   **Calisthenics:** Bodyweight training, including movements such as
    push-ups, pull-ups, and planks.
-   **Custom workouts:** Create and use custom training modes.
-   **Challenges:** Dedicated workout challenge section.

### Diet and nutrition

-   Daily food diary and meal logging.
-   Nutrition tracking for calories and macronutrients, including
    protein, carbohydrates, fat, and fibre.
-   Food database and custom food entries.
-   Diet plans with configurable nutrition targets.
-   Fasting schedules, including a 16:8 option and custom fasting/eating
    durations.
-   Water intake tracking.
-   Energy balance view.

### AI food scanner

-   Capture a meal photo or select an image from the gallery.
-   Request an AI-generated estimate of food items, portions, calories,
    and macros.
-   Review the estimate before logging the meal.
-   Manual barcode lookup interface.

**Estimates are approximate.** A photo cannot reliably determine exact
portion weights, cooking oils, hidden ingredients, or recipe details.
Review and correct the results before adding them to your diary.

The food-scanning feature uses Firebase AI Logic and requires a
correctly configured Firebase project and enabled AI service.

### Habits, streaks, and progress

-   Daily streak tracking.
-   Configurable rules for what qualifies as a completed day.
-   Option to protect scheduled rest days.
-   Achievements and progress indicators.
-   Workout and nutrition history.
-   Editable profile and training preferences.

## Tech stack

  Area               Technology
  ------------------ -------------------------------
  Platform           Android
  Language           Kotlin
  UI                 Jetpack Compose
  UI components      Material 3
  Local database     Room
  Preferences        Jetpack DataStore
  Background work    WorkManager
  Camera             CameraX
  Location           Google Play services Location
  AI food analysis   Firebase AI Logic
  App integrity      Firebase App Check
  Build automation   GitHub Actions
  Build system       Gradle

## App identity

  Setting                   Value
  ------------------------- --------------------------------
  App name                  FORGE
  Application ID            `com.aistudio.forgefit.kxrzvm`
  Android namespace         `com.example`
  Minimum Android version   Android 7.0 (API 24)
  Compile SDK               Android 37.0
  Target SDK                Android 37
  Version                   1.0 (versionCode 1)
  Design                    Black and red

## Getting started

### Install the APK

1.  Open the repository's **Actions** tab.
2.  Select a successful **Build FORGE APK** workflow run.
3.  Download the `FORGE-debug-APK` artifact.
4.  Extract the ZIP archive.
5.  Install the APK on an Android device. You may need to allow
    installation from your browser or file manager.

The debug APK is intended for testing. A production release should use a
securely managed release-signing key and a release build.

### Build locally

Requirements: - Android SDK with Android SDK Platform 37.0. - Java 17. -
Gradle 9.3.1. - Firebase configuration if you intend to test
Firebase-dependent features.

From the repository root, run:

``` bash
gradle :app:assembleDebug
```

The APK is normally generated at:

``` text
app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions APK build

The repository includes a workflow at:

``` text
.github/workflows/build-apk.yml
```

It builds the debug APK when code is pushed to the `main` branch and can
also be started manually from the **Actions** tab.

The workflow: 1. Checks out the repository. 2. Sets up Java. 3. Installs
Android SDK components. 4. Sets up Gradle. 5. Creates or restores the
debug keystore used by the debug signing configuration. 6. Builds the
debug APK. 7. Uploads the APK as a workflow artifact.

Artifacts are retained for a limited period. Download the APK from the
relevant workflow run.

## Firebase configuration

Firebase-dependent functionality requires a Firebase project configured
for this Android application.

1.  Create or select a project in the [Firebase
    Console](https://console.firebase.google.com/).

2.  Register an Android app using the exact application ID:

    ``` text
    com.aistudio.forgefit.kxrzvm
    ```

3.  Download the generated `google-services.json`.

4.  Place it at:

    ``` text
    app/google-services.json
    ```

5.  Enable and configure Firebase AI Logic for the food-scanning
    feature.

6.  Configure Firebase App Check for the appropriate development and
    production environments.

Do not commit private credentials, service-account keys, production
secrets, or debug tokens. Review Firebase security rules, API
restrictions, quotas, and App Check enforcement before public release.

## Android permissions

Depending on the feature being used, FORGE may request:

-   **Location:** GPS workout tracking.
-   **Activity recognition:** Motion and step-related tracking.
-   **Camera:** Taking food photos.
-   **Notifications:** Workout and habit reminders.
-   **Internet/network state:** Firebase AI and network-dependent
    functionality.
-   **Vibration:** Haptic feedback.

Grant permissions only when using the associated feature. GPS accuracy
and sensor availability vary by device and environment.

## Repository structure

``` text
FORGE/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/
│   │   │   ├── data/          # Local data and repositories
│   │   │   ├── di/            # App dependency container
│   │   │   ├── domain/        # Models and calculations
│   │   │   ├── notifications/ # Reminders and notification helpers
│   │   │   ├── sensors/       # GPS, step calibration, skipping
│   │   │   └── ui/            # Compose screens, components, theme
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── .github/
│   └── workflows/
│       └── build-apk.yml
├── build.gradle.kts
└── settings.gradle.kts
```

## Testing checklist

Before treating a feature as production-ready, test it on supported
physical devices.

-   [ ] App launches and navigates without crashing.
-   [ ] Profile and preferences persist after restarting.
-   [ ] Meals and nutrition totals save correctly.
-   [ ] Fasting timers start, stop, and survive app restarts.
-   [ ] Camera capture and gallery selection work.
-   [ ] Firebase AI food scanning returns and displays an estimate.
-   [ ] Barcode lookup returns useful results.
-   [ ] Step calibration saves and is used by distance calculations.
-   [ ] GPS tracking records a route and workout metrics.
-   [ ] Running, walking, cycling, and hiking modes behave as expected.
-   [ ] Skipping counter handles sensor availability and false counts.
-   [ ] Habit checkboxes, streaks, and achievements persist.
-   [ ] Notifications behave correctly with Android permission and
    battery restrictions.

## Limitations and accuracy

-   Food-photo nutrition values are estimates, not laboratory
    measurements.
-   GPS distance, speed, and elevation can be affected by signal
    quality, buildings, device hardware, and background execution
    limits.
-   Step-derived distance depends on calibration and walking/running
    mechanics.
-   Sensor-based skipping counts may vary across phone models and
    carrying positions.
-   Calorie expenditure estimates are approximations and should not be
    treated as exact measurements.
-   Firebase-powered features require network access and valid project
    configuration.

## Contributing

Contributions, bug reports, and feature suggestions are welcome.

1.  Fork the repository.
2.  Create a branch for your change.
3.  Make and test your changes.
4.  Open a pull request with a clear description and test notes.

Please do not include API keys, Firebase service-account credentials,
signing keys, or personal data in commits or issue reports.

## License

No license has been specified yet. Unless a license is added to this
repository, standard copyright applies and reuse or redistribution is
not automatically granted.

------------------------------------------------------------------------

**FORGE --- Discipline is built, one day at a time.**
