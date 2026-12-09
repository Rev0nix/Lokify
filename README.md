<p align="center">
  <img src="android/app/src/main/res/drawable-nodpi/lokify_logo.png" alt="Lokify Logo" width="112" />
</p>

<h1 align="center">Lokify – Native Android &amp; Responsive Web Civic Issue Tracker</h1>

<p align="center">
  <strong>Report civic issues. Track real fixes.</strong><br/>
  Available as both a pure native <strong>Android</strong> application (<strong>Kotlin 2.1 + Jetpack Compose</strong>, <code>com.rev0nix.Lokify</code>) and a responsive <strong>React + Vite Website</strong> backed by the same live <strong>Supabase</strong> database and <code>issue-photos</code> storage engine.<br/>
  🌐 Live Web App: <a href="https://rev0nix.github.io/Lokify/">https://rev0nix.github.io/Lokify/</a>
</p>

---

## Screenshots (`docs/screenshots/`)

| Bengaluru Welcome Splash | Sign In | Community Feed | Satellite Spatial Map |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01_splash.png" alt="Lokify Bengaluru Welcome Splash Screen" width="95" /> | <img src="docs/screenshots/02_signin.png" alt="Lokify Sign In Screen" width="95" /> | <img src="docs/screenshots/03_feed.png" alt="Community Feed Screen" width="95" /> | <img src="docs/screenshots/04_map.png" alt="Full-Screen Satellite Map View" width="95" /> |

| Report an Issue | Lok AI Assistant | Settings & Profile (Light) | Dark Mode |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/05_report.png" alt="Report an Issue Sheet" width="95" /> | <img src="docs/screenshots/06_lok_ai.png" alt="Lok AI Assistant Screen" width="95" /> | <img src="docs/screenshots/07_profile.png" alt="Settings and Profile Light Mode" width="95" /> | <img src="docs/screenshots/08_dark_mode.png" alt="Settings and Profile Dark Mode" width="95" /> |

---

## Key Features

- **Black Dark Theme & Ocean Blue Welcome Splash:**
  - **Dark Mode (Default):** `#101010` main surfaces, `#202020` primary cards, `#292929` secondary surfaces, `#353535` elevated controls, `#00A878` accents, `#303030` dividers, and `#F5F5F5` / `#AAAAAA` text hierarchy, with Light Mode selectable inside **Profile → Appearance**.
  - **Welcome Splash & Typography:** Bundled `Inter` font family (`Regular`–`ExtraBold`), Ocean Blue launcher & adaptive icons, the `#031930` Ocean Blue Bengaluru Vidhana Soudha launch welcome screen (`WelcomeSplashScreen`), and a circular center `+` Report button.
- **Native Google Sign-In, Registration & Officer Mode (`AuthScreen`):**
  - Android **Credential Manager** (`GetGoogleIdOption` / `GetSignInWithGoogleOption`) integrated with **Firebase Authentication** (`GoogleAuthProvider`), launching the native device Google account chooser bottom sheet without browser redirects.
  - Supports **Username / Email & Password** validation, **Forgot Password?** recovery, inline **Create an account** registration (Supabase GoTrue `/auth/v1/` + salted SHA-256 local store), and restricted **Ward Officer** inspection/control mode (`officer@lokify.in` only).
- **Community Feed & Spatial Map (`FeedScreen` & `CivicMapView`):**
  - Search bar, live summary counters (`Total`, `Open`, `Active`, `Fixed`), category chips (`All` + `8` categories including `"Other"`), status filters, list/map toggle, upvoting, and Ward Officer CSV export.
  - Clean Feed report cards showing status badge, issue ID, category, relative timestamp, title, description, upvotes, share, and detail link (without priority or location clutter on cards).
  - Native **OSMDroid** full-screen interactive map supporting **Satellite** (Esri World Imagery), **Hybrid** (Satellite + street/place label overlay), **Standard OSM**, and **Terrain** layers with live GPS tracking and custom status markers.
- **Native Camera, GPS & Duplicate Detection (`ReportIssueSheet` & `CivicNativeBridge`):**
  - Capture photo proof via `FileProvider` camera or gallery picker with automatic downscaling and JPEG compression (`76%`, max `1200px`) uploaded to Supabase Storage (`issue-photos`).
  - Hardware `LocationManager` + `Geocoder` with BigDataCloud, Google Geocoding, and OpenStreetMap Nominatim fallbacks, Haversine **100m proximity duplicate detection**, priority scoring, and full `category_id` preservation (`1`–`8`, including `"Other"`).
- **Issue Lifecycle & Officer Controls (`IssueDetailSheet`):**
  - 4-stage timeline (`Reported` → `Acknowledged` → `In Progress` → `Resolved`), embedded mini-map, Google Maps deep link, upvotes, saved/followed issues, citizen resolution confirmation, and Ward Officer status updates with EmailJS citizen notifications.
- **Lok AI Assistant & Activity Alerts (`LokAiScreen` & `AlertsScreen`):**
  - Bilingual (English & Kannada) civic guidance assistant grounded in live neighborhood and user report counts, plus time-grouped status notifications (`Today`, `Yesterday`, `Earlier`).
- **In-App APK Updater (`NativeUpdaterService`):**
  - Compares installed semver against [`version.json`](version.json) and GitHub Releases, downloads `Lokify.apk` with progress tracking, and launches Android package installation via `FileProvider`.

---

## Tech Stack

| Layer | Mobile (Android) | Website (`web/`) |
| :--- | :--- | :--- |
| **Language & UI** | Kotlin `2.1.0`, Jetpack Compose (`compose-bom:2025.02.00`), Material 3, Coil `2.7.0`, Inter Font (`applicationId: com.rev0nix.Lokify`, `namespace: com.rev0nix.civictrack`) | React `19`, Vite `6`, Tailwind CSS `v4`, Lucide Icons, Inter Font |
| **Maps & Location** | OSMDroid `6.1.20` (Esri Satellite / Hybrid / Terrain / OSM), Android `LocationManager` & `Geocoder` | Leaflet `1.9.4` (Esri Satellite / Hybrid / Terrain / OSM), Browser Geolocation API + Nominatim/BigDataCloud |
| **Auth** | Android Credential Manager `1.5.0`, Google ID `1.1.1`, Firebase Auth (`firebase-bom:34.1.0`), Supabase GoTrue `/auth/v1/` | Supabase GoTrue Auth, Salted SHA-256 Registry & Google Account Modal |
| **Networking & Backend** | OkHttp `4.12.0`, Kotlin Coroutines `1.9.0`, Supabase REST (`issues`) & Storage (`issue-photos`), EmailJS | `@supabase/supabase-js`, `@emailjs/browser`, Real-Time Polling |
| **Build, Testing & CI/CD** | Gradle `8.13` (AGP `8.13.0`, `minSdk 24`, `targetSdk 35`, `compileSdk 36`), JUnit `4.13.2`, GitHub Release (`Lokify.apk`) | `npm ci && npm run build` → GitHub Pages (`https://rev0nix.github.io/Lokify/`) |

---

## Project Structure

```text
android/                                          # Native Android App (Kotlin + Jetpack Compose)
├── keystore.properties.example                   # Template for untracked local release signing config
├── build.gradle
└── app/
    ├── build.gradle                              # App ID com.rev0nix.Lokify, Firebase Auth & externalized signing
    ├── google-services.json                      # Firebase Android client config (lokify-af716)
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/rev0nix/civictrack/
        │   │   ├── MainActivity.kt               # Compose host, Credential Manager Google flow & app coordinator
        │   │   ├── CivicNativeBridge.kt          # Haversine distance, 100m duplicate & priority scoring
        │   │   ├── theme/Theme.kt                # #101010 Black Dark & Light palettes + Inter typography
        │   │   ├── model/Models.kt               # CivicUser, CivicIssue, categories, status styles & tag helpers
        │   │   ├── data/
        │   │   │   ├── SessionPrefs.kt           # SharedPreferences session, auth store, alerts & dark mode
        │   │   │   └── SupabaseRepository.kt     # Supabase REST, issue-photos upload, Auth & EmailJS client
        │   │   ├── services/
        │   │   │   ├── NativeGoogleAuthHelper.kt # Credential Manager + FirebaseAuth Google Sign-In
        │   │   │   ├── NativeLocationService.kt  # Hardware GPS & multi-provider reverse geocoder
        │   │   │   └── NativeUpdaterService.kt   # In-app APK updater & FileProvider installer
        │   │   └── ui/
        │   │       ├── components/CommonComponents.kt
        │   │       └── screens/                  # Splash, Auth, Feed, Map, Reports, Alerts, Lok AI, Profile & Sheets
        │   └── res/                              # Ocean Blue icons, Vidhana Soudha splash artwork & Inter fonts
        └── test/java/com/rev0nix/civictrack/
            └── CivicLogicUnitTest.kt
web/                                              # Responsive Website Edition (React + Vite + Tailwind + Leaflet)
├── package.json
├── vite.config.js                                # Reads root .env.local and outputs web/dist
├── index.html
├── public/                                       # Brand logo & Bengaluru welcome backdrop
└── src/
    ├── App.jsx                                   # Responsive web app shell, dark mode & Supabase sync
    ├── index.css                                 # Tailwind v4 dark variant & Leaflet styles
    ├── lib/                                      # civic.js, location.js, storage.js, supabase.js
    └── components/                               # WelcomeSplash, AuthScreen, CivicMap, FeedScreen, LokAiScreen, ProfileScreen & Modals
docs/                                             # Architecture, security, deployment guides & screenshots
scripts/
├── build.sh                                      # Runs unit tests & builds debug APK
└── generate_assets.py                            # Generates Ocean Blue launcher icons & logo assets
```

---

## Building & Running Locally

1. **Configure environment credentials:**
   Copy `.env.example` to `.env.local` (gitignored) and populate your keys:
   ```bash
   cp .env.example .env.local
   ```
   - `VITE_SUPABASE_URL` & `VITE_SUPABASE_ANON_KEY` (required for backend sync, `issue-photos` storage & auth)
   - `VITE_GOOGLE_MAPS_API_KEY` (optional reverse-geocoding fallback)
   - `GOOGLE_WEB_CLIENT_ID` (OAuth 2.0 Web Client ID for Credential Manager / Firebase Auth; also read from `google-services.json` `default_web_client_id`)

2. **Run the Website locally (Dev / Production Preview):**
   ```bash
   cd web
   npm ci
   npm run dev        # Development server (http://localhost:5173)
   npm run build      # Production static bundle in web/dist/
   npm run preview    # Preview built website
   ```

3. **Run unit tests and build the Android Debug APK (no release keystore required):**
   ```bash
   cd android
   ./gradlew testDebugUnitTest assembleDebug --no-daemon
   ```
   Output APK: `android/app/build/outputs/apk/debug/app-debug.apk` (or run `./scripts/build.sh`).

4. **Build a signed Android Release APK locally:**
   Copy [`android/keystore.properties.example`](android/keystore.properties.example) to `android/keystore.properties` (gitignored) or export `LOKIFY_KEYSTORE_PATH`, `LOKIFY_KEYSTORE_PASSWORD`, `LOKIFY_KEY_ALIAS`, and `LOKIFY_KEY_PASSWORD`, then run:
   ```bash
   cd android
   ./gradlew testDebugUnitTest assembleRelease --no-daemon
   ```
   *(Release builds fail fast if signing credentials are missing, and `.gitignore` excludes `*.keystore`, `*.jks`, and `keystore.properties`.)*

---

## Releases & CI/CD

Pushes to `main` trigger [`.github/workflows/deploy.yml`](.github/workflows/deploy.yml), which runs two jobs in parallel:
- **`build-and-release-apk`:** Validates signing secrets (`LOKIFY_KEYSTORE_BASE64`, `LOKIFY_KEYSTORE_PASSWORD`, `LOKIFY_KEY_ALIAS`, `LOKIFY_KEY_PASSWORD`), decodes the keystore into `$RUNNER_TEMP` with `chmod 600`, runs Kotlin unit tests and `assembleRelease`, deletes the temporary keystore (`if: always()`), and publishes the `Lokify.apk` GitHub Release synced with [`version.json`](version.json) (automatically skipping publication if the version tag or release already exists).
- **`build-and-deploy-web`:** Builds `web/` with Vite and deploys the static website to **GitHub Pages** (`https://rev0nix.github.io/Lokify/`).

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
