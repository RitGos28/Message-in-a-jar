# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

"Message in a Jar" — a single-module Android app (Jetpack Compose, Kotlin). Package: `com.ritwikg.messageinajar`. minSdk 26, target/compileSdk 36.

Three jar types (`JarType`): **PERSONAL** (one jar per calendar year, one note per day + optional mood; sealed until Dec 21, readable Dec 21–31, notes expire Jan 1), **SHARED** and **OCEAN** (planned; need the backend — see `TODO.md`). The app is deliberately simple. The UI is being redesigned from the owner's sketches: keep in-app copy to a few words, no explanatory helper text.

## Commands

```bash
./gradlew assembleDebug          # build debug APK
./gradlew installDebug           # build + install on connected device/emulator
./gradlew test                   # run unit tests (JVM)
./gradlew connectedAndroidTest   # run instrumented tests (needs device/emulator)
./gradlew bundleRelease          # build release .aab
./gradlew lint                   # Android lint
```

Gradle needs JDK 17+ (AGP 8.13) and an Android SDK, found via `sdk.dir` in `local.properties` (gitignored) or `ANDROID_HOME`.

Run a single unit test class:
```bash
./gradlew test --tests "com.ritwikg.messageinajar.time.JarCalendarTest"
```

## Architecture

Under `app/src/main/java/com/ritwikg/messageinajar/`:

- **`MessageInAJarApp`** (the `Application`, set in the manifest) owns `AppContainer` (database, `JarRepository`, `SettingsRepository`) — the only dependency wiring; ViewModels pull from `(application as MessageInAJarApp).container`. On start it creates notification channels, runs `LegacyMigration`, purges expired jars, then collects settings and calls `Scheduler.apply` on every change.
- **`time/JarCalendar`** — all date rules (opens Dec 21, locks/expires Jan 1). Pure functions, unit-tested; change dates here only.
- **`data/`** — Room (`jar.db`): `Jar` and `Entry` (unique per jar+day, cascade-deleted with the jar). `LocalDate` is stored as ISO text so expiry is a string comparison in SQL. `JarRepository.purgeExpired` deletes whole jars whose `locksOn <= today` — expiry is deletion, by design.
- **Legacy v1.9 data** lived as a JSON list under `jar_messages` in the Preferences DataStore file named `settings`. Only `data/LegacyStore.kt` may open that file (two DataStores on one file in one process crash). App settings use a separate DataStore, `app_settings`.
- **`notify/`** — WorkManager only (no AlarmManager / exact alarms). Unique works `daily_reminder` and `jar_unlock` are one-time requests that re-enqueue themselves with `APPEND_OR_REPLACE` at the end of `doWork` (a plain REPLACE/KEEP from inside the running worker would cancel or drop the next run). `Scheduler.apply` is idempotent: it stores the last-applied reminder minute in SharedPreferences `scheduler`. Every post goes through `Notifications.canPost`.
- **`ui/`** — state-based navigation in `AppRoot` (no navigation-compose), one shared `SnackbarHostState` across screens; feedback is Snackbar only, never Toast. Notification permission is requested only when the user turns on a reminder toggle. While a jar is sealed, note contents never reach the UI state — only counts.

## Release & signing

- `build.gradle.kts` has no `signingConfig`: release bundles are signed through Android Studio's *Generate Signed Bundle* wizard. The keystore lives outside the repo (`*.jks` / `*.keystore` are gitignored); never commit it or its passwords.
- Play requires `versionCode` to increase on every upload. Bump `versionCode` and `versionName` together in `app/build.gradle.kts`.
- `app/release/app-release.aab` is a committed build artifact and may be stale; don't treat it as matching the source.

## Gotchas

- All dependencies go through `gradle/libs.versions.toml`. Room uses KSP; the KSP version must match the Kotlin version (`2.0.21-1.0.28` ↔ Kotlin `2.0.21`) — bump them together.
- The manifest references `@mipmap/messageinajar` as the app icon; the PNG currently only exists in `mipmap-hdpi` (plus stray copies in `res/drawable` and directly under `res/` — the latter is not a valid resource location). Icons are being redesigned.
- Room schema is version 1 with `exportSchema = false`; any entity change after release needs a migration.
