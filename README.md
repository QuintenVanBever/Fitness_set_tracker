# Gym Tracker

Personal Android app for tracking weekly sets per muscle group. Offline-first, no
backend, no accounts. Pick an exercise, tap a rep-range bucket (6-8, 9-12, 13-15,
15+), and the muscle's weekly progress bar updates. No weight tracking by design —
the goal is volume per muscle, not load.

Built per the included [`gym-tracker-spec.md`](gym-tracker-spec.md).

## Stack

- Kotlin 2.0.21 + Jetpack Compose (Compose BOM 2024.10.01) + Material 3
- Room 2.6.1 (SQLite) via KSP
- Compose Navigation 2.8.4, single-activity MVVM
- kotlinx.serialization for JSON export/import
- Min SDK 26 / Target SDK 35
- No `INTERNET` permission — entirely on-device (NFR-1)

## Project layout

```
app/src/main/java/com/gymtracker/
  data/        Room entities, DAOs, repositories, seed data, export/import
  domain/      Muscle, Location, RepBucket enums + ISO WeekKey helper
  ui/          Compose screens + ViewModels (home, logset, history, library, …)
  util/        ServiceLocator (manual DI)
  GymTrackerApp.kt, MainActivity.kt
app/src/test/  JVM unit tests (WeekKey, Aggregations, Export round-trip)
```

## Build

You need a JDK 17+ installed (`java -version` to check). Everything else (Gradle,
Android SDK components) is fetched on first build via the Gradle wrapper and the
Android Gradle Plugin.

### From the command line

```bash
# Debug APK → app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleDebug

# Run unit tests
./gradlew test

# Release (unsigned) APK → app/build/outputs/apk/release/app-release-unsigned.apk
./gradlew assembleRelease
```

On Windows use `gradlew.bat` instead of `./gradlew`.

The first build will download the Gradle distribution and the Android SDK
platform/build-tools. Set `ANDROID_HOME` to your SDK install (or place a
`local.properties` file at the repo root with `sdk.dir=/path/to/Android/sdk`).
If you don't have an SDK, the easiest path is to install [Android Studio][as] —
it provisions everything and you can then close it and use the command line.

[as]: https://developer.android.com/studio

### From Android Studio

1. Open the project root folder. Studio will sync Gradle and offer to install
   any missing SDK components.
2. **Run > Run 'app'** with a connected device or emulator selected.

## Install on a phone

### Option A — `adb install` (USB or Wi-Fi debugging)

1. Enable Developer Options on the phone: Settings → About phone → tap "Build
   number" 7 times.
2. Settings → Developer options → enable **USB debugging** (and **Wireless
   debugging** if you want over-Wi-Fi).
3. Connect via USB (or pair via Wi-Fi debugging) and accept the RSA prompt.
4. Build and push:

   ```bash
   ./gradlew installDebug
   ```

   That builds, installs, and replaces the existing app in one step. Equivalent
   to:

   ```bash
   ./gradlew assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

5. Launch from the phone's app drawer.

### Option B — Sideload the APK (no `adb` required)

1. Build the debug APK: `./gradlew assembleDebug`.
2. Copy `app/build/outputs/apk/debug/app-debug.apk` to the phone (Drive, email
   to yourself, USB transfer, etc.).
3. On the phone, open the APK from your file manager. Android will ask you to
   allow "Install unknown apps" for whichever app you opened it from — grant
   that permission, then install.

### Option C — Signed release for daily use

The release variant from `assembleRelease` is unsigned by default. To get a
signed APK that updates cleanly across versions, generate a keystore once:

```bash
keytool -genkeypair -v -keystore release.keystore \
  -alias gymtracker -keyalg RSA -keysize 2048 -validity 10000
```

Then add a `signingConfigs` block in `app/build.gradle.kts` pointing at it (and
add `release.keystore` plus its password file to `.gitignore`). For a single-user
personal app this is optional — the debug APK is fine.

## Data, backups, export

- All data lives in the app's private storage (Room database
  `gym_tracker.db`). Android's auto-backup is enabled, so a Google account
  backup will round-trip the app's data on a new phone.
- Settings → **Export JSON** writes a full bundle (exercises, targets,
  templates, sets) to `filesDir/exports/` and opens the share sheet.
- **Export CSV** writes one row per set (`date,time_utc,exercise_id,
  exercise_name,rep_bucket,iso_week,muscles`).
- **Import JSON** reads a bundle and replaces local state (upserts exercises /
  targets / templates and replaces all set logs).

## Notes & known caveats

- **Exercise seed strategy**: on first launch the seed exercises and
  research-default targets are inserted with `INSERT OR IGNORE`, so editing
  one of them (e.g. renaming "Push-up") won't be overwritten on next launch.
- **Mapping snapshot is frozen**: each set log stores the muscle list as it was
  at log time (NFR-6). Editing an exercise's muscle mapping later does not
  retroactively change historical weekly counts.
- **Week boundaries are ISO 8601** (Monday start, format `2026-W17`). 53-week
  years are handled.
- This v1 has not been polished for the Play Store (no signed release config,
  no app icon design beyond the Android-Studio-default adaptive launcher).
  It's a sideload-only personal app.
