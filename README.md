# Revision Space

Smart study revision and progress tracking Android app built with Kotlin, Jetpack Compose, Room, and Firebase.

## Project Info

- **App Name:** Revision Space
- **Application ID:** `com.aistudio.revisionspace.iqizua`
- **Namespace:** `com.example`
- **SDK:** `minSdk 24` · `targetSdk 36` · `compileSdk 36`
- **Repository:** `jagdishpaliyaljat-dev/revision-space-`

## Structure

- `app/` — Android app module (Jetpack Compose UI, ViewModel, Room local DB, Firebase sync, backup/syllabus/services)
- `functions/` — Firebase Cloud Functions (Node.js 18)
- `firestore.rules` — Firestore security rules
- `gradle/` — Gradle version catalog & wrapper config
- `public_apk/` — Published APK archive
- `.github/workflows/build-apk.yml` — GitHub Actions CI for debug APK build & unit tests

## Storage & Auth Mode

Revision Space uses **Firebase Auth + Firestore** with local Room (`offline_database`) persistence:
- Launch opens `SignInRoute` (or skips directly if already signed in / continued as guest).
- After sign-in, the app checks Firestore `users/{uid}.role == "Admin"` (enforced server-side by `firestore.rules`).
- Admin accounts open `AdminDashboardRoute`; regular users open `DashboardRoute`.
- Logging out from any screen returns to `SignInRoute`.

## Environment Setup

1. Copy `.env.example` to `.env` (gitignored) and set `GEMINI_API_KEY` and Firebase values.
2. GitHub Actions requires the repository secret `DEBUG_KEYSTORE_B64` (base64-encoded `debug.keystore`) so CI builds keep a consistent signature for in-place updates without wiping app data.
3. For Firebase Cloud Functions, run commands from `functions/`:
   - `npm run serve` — Start Firebase Functions emulator
   - `npm run deploy` — Deploy functions

## CI/CD (GitHub Actions)

Workflow: [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml)

Triggers on push/PR to `main` and manual `workflow_dispatch`:
1. **Assemble debug APK** (`build`) — Builds `:app:assembleDebug` using `DEBUG_KEYSTORE_B64` and uploads `revision-space-debug-apk` artifact.
2. **Unit tests (backup format)** (`backup-tests`) — Runs:
   ```bash
   gradle :app:testDebugUnitTest \
     --tests "com.example.data.backup.*" \
     --tests "com.example.data.local.*" \
     --tests "com.example.data.syllabus.*" \
     --tests "com.example.services.*" \
     --stacktrace --no-daemon
   ```

## Local Notes

- Do **not** commit `.env`, `local.properties`, or `debug.keystore` (already in `.gitignore`).
- `appVersionCode` auto-increments on CI via `1000 + GITHUB_RUN_NUMBER`.
