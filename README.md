# Bloom for Android

A period tracker with daily check-ins and short lessons for young teens.

[Backend](https://github.com/Bloooommmm/Bloom-Backend) · [API reference](https://bloom-be.yanzz.dev/api/docs) · [Builds](https://github.com/Bloooommmm/Bloom-Frontend/actions)

## Run locally

1. Install Android SDK 36 and JDK 21. Use an Android 8.1+ device with Google Play services.
2. Register the debug signing certificate for `id.ac.binus.bloomapp` in the Bloom Firebase project. Run `./gradlew signingReport` to see its SHA-1.
3. Download the Android configuration into `app/google-services.json`. Keep credentials and signing files outside Git.
4. Run `./gradlew testDebugUnitTest assembleDebug` and install the debug APK or run the app in Android Studio.

The Kotlin namespace remains `id.ac.binus.bloommts`. The installed app ID is `id.ac.binus.bloomapp`.

## How data moves

Google sign-in establishes a Firebase session. Bloom sends the Firebase ID token to the HTTPS API. The API resolves the user before loading periods and daily logs from PostgreSQL. Personalization is stored separately from the Google display name. Sign-out clears the local session without deleting records. Learn uses published articles with a bundled fallback.

| Screen | API under `/api` | Stored data |
| --- | --- | --- |
| Personalization and Me | GET, PATCH `users/me` | `MsUser` holds the nickname, period history answer, optional initial start date and usual duration. Firebase supplies the identity. |
| Today and Calendar | GET, POST `tracking/periods`, PATCH, DELETE `tracking/periods/{id}` | `TrPeriod` holds start and optional end dates. Use the original ID even when changing the start date. |
| Calendar and Today check-in | GET, PUT `tracking/daily-logs`, DELETE `tracking/daily-logs/{date}` | `daily_logs` holds flow, moods, symptoms and note per user and date. Deleting a period keeps daily logs. |
| Learn | GET `lessons` | `MsLesson` supplies category, title, description, content and optional HTTPS reference and banner image. Only editors can change lessons. |

The initial start date is a profile answer. Bloom does not infer a recorded period or an end date from that answer. Cycle averages, predictions and calendar highlighting use the recorded periods. Article searches and filters run on the device.

## Automation

The Android end-to-end workflow runs a Compose journey on API 35 with an isolated Firebase Auth emulator, the Express API and PostgreSQL. It checks onboarding, session restoration, profile changes, Calendar records and Learn metadata. It uses a temporary email account and skips the Google account chooser. The production build never uses the test server.

Pushes and pull requests run tests and build the app. Fork checks use a nonfunctional Firebase fixture. Push artifacts use a dedicated CI debug certificate. To publish a release, increment the version code, set the semantic version in `app/build.gradle.kts` and tag the matching commit with `vMAJOR.MINOR.PATCH`. The release job verifies the signing fingerprint against the configured certificate and Firebase Android client.

The Android workflow uses repository secrets for the Firebase config, CI debug key, release key, passwords, alias and certificate fingerprint. Keep the release signing key stable across future versions.
