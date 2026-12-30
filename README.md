# FORGE

**Forge your discipline. Track your progress. Build consistency.**

FORGE is an Android fitness, nutrition, and habit-tracking application
built with Kotlin and Jetpack Compose. It brings workout tracking,
nutrition logging, fasting plans, progress monitoring, and daily habit
streaks into one black-and-red interface.

> **Project status:** Both debug and signed release APK workflows are
> configured in GitHub Actions, and Firebase AI food scanning has been
> verified on a real device using a signed release APK. Local Room
> storage (schema v4) includes automatic, data-preserving migrations
> from earlier v1, v2, and v3 builds, plus full JSON backup export and
> restore.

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
-   **Backup & restore (JSON):** Export a full v2 `.json` backup (via
    **SAVE FILE** or **SHARE**) covering profile, workouts, strength
    sets, meals, water logs, fasting sessions, body measurements, diet
    plans, custom foods, custom modes, tasks, achievements, and
    reminders; import it back with **Import Backup (JSON)** (supports
    legacy v1 backups too, preserving unmentioned sections).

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

**Release APK (recommended for daily use & Firebase App Check):**

1.  Ensure the release signing secrets below are configured in GitHub.
2.  Open the repository's **Actions** tab and run **Build FORGE Release APK**
    (or push to `main`).
3.  Download the `FORGE-release-APK` artifact, extract the ZIP, and
    install the APK.

**Debug APK (for local testing):**

1.  Open the repository's **Actions** tab.
2.  Select a successful **Build FORGE APK** workflow run.
3.  Download the `FORGE-debug-APK` artifact, extract the ZIP, and
    install the APK. You may need to allow installation from your
    browser or file manager.

If you switch between a Debug APK and a Release APK (or an older CI
build signed with a different key), uninstall the previous app once
before installing the new APK.

### Build locally

Requirements: Android SDK with Android SDK Platform 37.0, Java 17,
Gradle 9.3.1, and `app/google-services.json` for Firebase features.

From the repository root, run:

``` bash
gradle :app:assembleDebug
```

The APK is generated at:

``` text
app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions APK builds

The repository includes two workflows under `.github/workflows/`:

-   **`build-apk.yml` (`Build FORGE APK`)**: Builds the debug APK on
    pushes to `main` and manual runs. It restores `debug.keystore` from
    `debug.keystore.base64` (so CI matches the local/AI Studio signing
    key and SHA-1) before falling back to `keytool`, then uploads
    `FORGE-debug-APK`.
-   **`build-release-apk.yml` (`Build FORGE Release APK`)**: Builds a
    signed release APK on pushes to `main` (skipped with a warning until
    secrets are set) and manual runs (fails with a clear list of missing
    secrets). It restores `app/google-services.json` from the optional
    `GOOGLE_SERVICES_JSON` secret when the file is missing, verifies
    both `com.aistudio.forgefit.kxrzvm` and a non-empty
    `recaptcha_site_key` in
    `app/src/main/res/values/firebase_applet_config.xml`, then runs
    `:app:assembleRelease` with `--no-configuration-cache`,
    `-Dorg.gradle.workers.max=2`, and
    `-x lintVitalRelease -x lintVitalReportRelease -x lintVitalAnalyzeRelease`
    to avoid Maven Central rate limits (`429`) and Gradle
    configuration-cache errors, and uploads `FORGE-release-APK`.

### Release signing setup (one time)

1.  Generate a release upload keystore (keep the alias as `upload`,
    matching `app/build.gradle.kts`, and never commit `*.jks` files—they
    are ignored by `.gitignore`):

    ``` bash
    keytool -genkeypair -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000 -storetype JKS
    ```

    *On an Android phone without a PC*, you can run this in **Termux**
    (F-Droid version) after `termux-setup-storage` and
    `pkg update && pkg install openjdk-17`.

2.  Read your release **SHA-1** and **SHA-256** fingerprints and add
    both in Firebase Console under your Android app:

    ``` bash
    keytool -list -v -keystore my-upload-key.jks -alias upload
    ```

3.  Convert the keystore to a single-line Base64 string:

    -   **Linux / macOS / Termux:** `base64 my-upload-key.jks | tr -d '\n'`
    -   **Windows (PowerShell):** `[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks"))`

4.  In GitHub, go to **Settings → Secrets and variables → Actions** and
    add:

    -   `RELEASE_KEYSTORE_BASE64` — the Base64 keystore text
    -   `STORE_PASSWORD` — your keystore password
    -   `KEY_PASSWORD` — your key password (same as store password if
        matched)
    -   `GOOGLE_SERVICES_JSON` *(recommended)* — full contents of
        `app/google-services.json` so CI automatically restores it even
        when platform GitHub Sync omits or deletes the file on push

The workflow decodes the keystore only for the duration of the build and
deletes it automatically afterward (`if: always()`). Artifacts are
retained for 14 days.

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

5.  Enable and configure **Firebase AI Logic** for the food-scanning
    feature.

6.  Add your **SHA-1** and **SHA-256** signing certificate fingerprints
    under **Project Settings → Your apps → `com.aistudio.forgefit.kxrzvm`**.

7.  Configure **Firebase App Check**:
    -   **Release builds** automatically use `RecaptchaAppCheckProviderFactory`
        with the `recaptcha_site_key` resource in
        `app/src/main/res/values/firebase_applet_config.xml` (works on
        sideloaded Release APKs with no manual debug token). Create the
        Android reCAPTCHA Enterprise key inside the **same** Google
        Cloud / Firebase project as `app/google-services.json`—mixing a
        `google-services.json` and `recaptcha_site_key` from different
        projects causes `"Firebase App Check token is invalid."`
    -   **Debug builds** on physical phones generate a random debug
        secret on launch. To fix `"Firebase App Check token is invalid"`
        on a debug APK, copy the UUID from
        `adb logcat -s DebugAppCheckProvider` and add it under
        **Build → App Check → Apps → `com.aistudio.forgefit.kxrzvm` → ⋮ → Manage debug tokens**.

When an App Check error occurs during a food scan, the error card
displays a brief non-sensitive `[AppCheck: ...]` diagnostic line to help
identify missing keys or token-fetch failures.

`app/google-services.json` is needed at build time and contains public
client identifiers (project ID, app ID, and Android client API key), not
private server secrets; keep your repository private if you prefer not
to expose it publicly. Do **not** commit `*.jks` release keystores,
service-account keys, private credentials, or App Check debug tokens.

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
│   │   │   ├── data/          # Local data, repositories, backup codec
│   │   │   ├── di/            # App dependency container
│   │   │   ├── domain/        # Models and calculations
│   │   │   ├── notifications/ # Reminders and notification helpers
│   │   │   ├── sensors/       # GPS, step calibration, skipping
│   │   │   └── ui/            # Compose screens, components, theme
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── .github/
│   └── workflows/
│       ├── build-apk.yml
│       └── build-release-apk.yml
├── build.gradle.kts
├── debug.keystore.base64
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
-   [ ] JSON backup export (save/share) and import restore all sections
    and preserve unmentioned data from legacy v1 backups.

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
