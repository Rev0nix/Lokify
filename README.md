<p align="center">
  <img src="android/app/src/main/res/drawable-nodpi/lokify_logo.png" alt="Lokify Logo" width="112" />
</p>

<h1 align="center">Lokify – Native Android &amp; Responsive Web Civic Issue Tracker</h1>

<p align="center">
  <strong>Report civic issues. Track real fixes.</strong><br/>
  Pure native <strong>Android</strong> application (<strong>Kotlin 2.1 + Jetpack Compose</strong>) and responsive <strong>React + Vite Website</strong> sharing a live <strong>Supabase</strong> civic issue database and <code>issue-photos</code> storage bucket.<br/>
  🌐 Live Web App: <a href="https://rev0nix.github.io/Lokify/">https://rev0nix.github.io/Lokify/</a>
</p>

---

## Documentation Index

Detailed engineering, architecture, and security guides live in [`docs/`](docs/README.md):

- [Documentation Hub](docs/README.md)
- [01 — Project Overview](docs/01-project-overview.md)
- [02 — System Architecture](docs/02-system-architecture.md)
- [03 — Android Application](docs/03-android-app.md)
- [04 — Web Application](docs/04-web-app.md)
- [05 — Database & Security Architecture](docs/05-database-and-security.md)
- [06 — Features & UI/UX](docs/06-features-and-ui-ux.md)
- [07 — Testing & Deployment](docs/07-testing-and-deployment.md)
- [08 — Project Presentation Summary](docs/08-presentation.md)

---

## Key Architecture & Features

- **Android Identity & Authentication:**
  - Native **Google Sign-In** via **Android Credential Manager** (`androidx.credentials`, `com.google.android.libraries.identity.googleid`) integrated with **Firebase Authentication** (`com.google.firebase:firebase-auth`, `google-services.json`, `applicationId = "com.rev0nix.Lokify"`).
  - Supports **Email/Password** registration, login, and password reset (Supabase GoTrue `/auth/v1/` + local salted SHA-256 `SessionPrefs`), plus Ward Officer mode (`officer@lokify.in`).
- **Civic Issues & Storage (Supabase):**
  - Both Android ([`SupabaseRepository.kt`](android/app/src/main/java/com/rev0nix/civictrack/data/SupabaseRepository.kt)) and Web ([`supabase.js`](web/src/lib/supabase.js)) share the same Supabase REST (`issues` table) and Storage (`issue-photos` bucket) backend.
  - Preserves all 8 civic categories (`1`–`8`, including `"Other"`) via direct insert and foreign-key fallback encoding when a database constraint limits `categories` rows.
- **UI & Theme System:**
  - **Android:** Restored `#031930` Ocean Blue Bengaluru Vidhana Soudha welcome splash (`WelcomeSplashScreen`), followed by a `#101010` Black Dark Mode palette (`#202020` cards, `#292929` secondary surfaces, `#353535` elevated controls, `#00A878` accent, `#303030` dividers) with Light/Dark selection preserved on the Profile screen (`ProfileScreen`).
  - **Feed & Maps:** Clean Feed cards showing status badge, issue ID, category, relative timestamp, title, description, upvotes, and share/detail actions; native **OSMDroid** (Android) and **Leaflet** (Web) maps with Satellite, Hybrid, Standard OSM, and Terrain layers.
- **Native Hardware Utilities (`CivicNativeBridge` & `NativeLocationService`):**
  - Camera/gallery photo capture with JPEG compression (`1200px` max dimension, `76%` quality), GPS/Network location with multi-provider reverse geocoding, Haversine `100m` duplicate check, and in-app APK updater (`NativeUpdaterService`).

---

## Tech Stack

| Layer | Android (`android/`) | Web (`web/`) |
| :--- | :--- | :--- |
| **Language & UI** | Kotlin `2.1.0`, Jetpack Compose (`compose-bom:2025.02.00`), Material 3, Coil `2.7.0`, Inter Font | React `19`, Vite `6`, Tailwind CSS `v4`, Lucide Icons, Inter Font |
| **App Identity** | `applicationId = "com.rev0nix.Lokify"`, `namespace = "com.rev0nix.civictrack"` | Static SPA deployed to GitHub Pages |
| **Authentication** | Android Credential Manager `1.5.0` + Google ID `1.1.1` + Firebase Auth BoM `34.1.0`; Supabase `/auth/v1/` | Supabase GoTrue Auth, salted SHA-256 local registry & Google account picker modal |
| **Database & Storage** | Supabase PostgREST (`issues`) & Storage (`issue-photos`), OkHttp `4.12.0`, EmailJS | `@supabase/supabase-js`, `@emailjs/browser` |
| **Maps & Location** | OSMDroid `6.1.20`, Android `LocationManager` & `Geocoder` | Leaflet `1.9.4`, Browser Geolocation API |
| **Build & CI/CD** | Gradle `8.13`, AGP `8.13.0`, `minSdk 24`, `targetSdk 35`, `compileSdk 36`, JUnit `4.13.2` | `npm ci && npm run build` via GitHub Actions |

---

## Screenshots (`docs/screenshots/`)

| Bengaluru Welcome Splash | Sign In | Community Feed | Satellite Spatial Map |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01_splash.png" alt="Lokify Bengaluru Welcome Splash Screen" width="95" /> | <img src="docs/screenshots/02_signin.png" alt="Lokify Sign In Screen" width="95" /> | <img src="docs/screenshots/03_feed.png" alt="Community Feed Screen" width="95" /> | <img src="docs/screenshots/04_map.png" alt="Full-Screen Satellite Map View" width="95" /> |

| Report an Issue | Lok AI Assistant | Profile (Light) | Profile (Dark) |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/05_report.png" alt="Report an Issue Sheet" width="95" /> | <img src="docs/screenshots/06_lok_ai.png" alt="Lok AI Assistant Screen" width="95" /> | <img src="docs/screenshots/07_profile.png" alt="Settings and Profile Light Mode" width="95" /> | <img src="docs/screenshots/08_dark_mode.png" alt="Settings and Profile Dark Mode" width="95" /> |

*(Note: Screenshots in `docs/screenshots/` were captured during `v2.1.5` and predate the `v2.1.6`–`v2.1.8` `#101010` dark palette and Feed card updates.)*

---

## Local Setup & Security

1. **Environment variables (never commit `.env.local`):**
   ```bash
   cp .env.example .env.local
   ```
   Populate `VITE_SUPABASE_URL`, `VITE_SUPABASE_ANON_KEY`, optional `VITE_GOOGLE_MAPS_API_KEY`, and `GOOGLE_WEB_CLIENT_ID`.
2. **Firebase Android config:** Place your Firebase project's `google-services.json` (for `com.rev0nix.Lokify`) at `android/app/google-services.json`.
3. **Debug build & unit tests (no release keystore required):**
   ```bash
   cd android
   ./gradlew testDebugUnitTest assembleDebug --no-daemon
   ```
   Debug builds use Android's standard debug keystore automatically.
4. **Release signing (env vars or untracked `android/keystore.properties`):**
   ```bash
   cp android/keystore.properties.example android/keystore.properties
   ```
   Alternatively export `LOKIFY_KEYSTORE_PATH`, `LOKIFY_KEYSTORE_PASSWORD`, `LOKIFY_KEY_ALIAS`, and `LOKIFY_KEY_PASSWORD`, then run `./gradlew assembleRelease --no-daemon`. Release builds fail fast if signing credentials are missing.
   See [05 — Database & Security Architecture](docs/05-database-and-security.md) for key-preservation, rotation, and CI secret guidance.
5. **Web development & production build:**
   ```bash
   cd web
   npm ci
   npm run dev
   npm run build
   ```

---

## License

Licensed under the **MIT License** — see [LICENSE](LICENSE).
