# CLAUDE.md — Revision Space

Guidance for AI coding agents working in this repository.

## Build & Verification Rule

This user works from a mobile/resource-constrained device. **Do not run full Gradle installs/builds on the phone.** Make minimal, surgical edits locally, push to GitHub, and verify builds and unit tests on **GitHub Actions** (`gh run watch`).

## Architecture Overview

- **Module:** `:app` (`app/build.gradle.kts`)
- **Application ID:** `com.aistudio.revisionspace.iqizua` (`namespace = "com.example"`)
- **UI:** Jetpack Compose + Material 3, type-safe `@Serializable` routes in `app/src/main/java/com/example/ui/Navigation.kt`
- **Drawer:** `app/src/main/java/com/example/ui/components/AppDrawer.kt` — always import new routes from `com.example.ui.*`
- **Local DB:** Room (`EntitiesAndDaos.kt`) via KSP2. Note that `SubjectDao.getSubjects(...)` returns `SubjectEntity` (do **not** call `.toEntity()` on an entity instance).
- **Storage & Auth:** **Local-only mode** — app launches directly from `SplashRoute` to `DashboardRoute` with no login screen or logout buttons. All study data is stored locally in Room (`offline_database`) under `"offline_user"`, and Firestore network sync is disabled in `MyApplication.kt`.
- **Secrets:** Managed via Secrets Gradle Plugin reading `.env` (fallback `.env.example`).

## CI Workflow

- `.github/workflows/build-apk.yml`
  - Requires `DEBUG_KEYSTORE_B64` secret (must remain set; never replace with a random keystore).
  - Runs two jobs in parallel: `Assemble debug APK` and `Unit tests (backup format)`.
  - Uses JDK 21 and `gradle/actions/setup-gradle@v4`.

## Conventions

- Keep the repo root clean — do **not** commit one-off patch scripts (`*.py`, `*.sh`, `*.patch`, `*.txt`, `*.kt` snippets, decompiled dumps, or jars) to root.
- Preserve `.env.example`, `firestore.rules`, `functions/`, `gradle/`, `public_apk/`, and `.github/`.
- Never commit `.env`, `local.properties`, `debug.keystore`, or API keys.
