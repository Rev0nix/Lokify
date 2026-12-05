<p align="center">
  <img src="android/app/src/main/res/drawable-nodpi/lokify_logo.png" alt="Lokify Ocean Blue Logo" width="112" />
</p>

<h1 align="center">Lokify – Native Android & Responsive Web Civic Issue Tracker</h1>

<p align="center">
  <strong>Report • Track • Improve</strong><br/>
  Available as both a pure native <strong>Android</strong> application (<strong>Kotlin 2.1 + Jetpack Compose</strong>) and a responsive <strong>React + Vite Website</strong> backed by the same live <strong>Supabase</strong> database and spatial reporting engine.<br/>
  🌐 Live Web App: <a href="https://rev0nix.github.io/civic-tracker/">https://rev0nix.github.io/civic-tracker/</a>
</p>

---

## Screenshots (`v2.1.5`)

| Bengaluru Welcome Splash | Ocean Blue Sign In | Community Feed | Satellite Spatial Map |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01_splash.png" alt="Lokify Bengaluru Welcome Splash Screen" width="95" /> | <img src="docs/screenshots/02_signin.png" alt="Lokify Ocean Blue Sign In Screen" width="95" /> | <img src="docs/screenshots/03_feed.png" alt="Community Feed Screen" width="95" /> | <img src="docs/screenshots/04_map.png" alt="Full-Screen Satellite Map View" width="95" /> |

| Report an Issue | Lok AI Assistant | Settings & Profile (Light) | Deep Navy Dark Mode |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/05_report.png" alt="Report an Issue Sheet" width="95" /> | <img src="docs/screenshots/06_lok_ai.png" alt="Lok AI Assistant Screen" width="95" /> | <img src="docs/screenshots/07_profile.png" alt="Settings and Profile Light Mode" width="95" /> | <img src="docs/screenshots/08_dark_mode.png" alt="Settings and Profile Dark Mode" width="95" /> |

---

## Key Features

- **Ocean Blue Design System (Light & Dark Modes):**
  - **Light Mode:** Clean `#F6F9FC` surfaces, white cards (`#FFFFFF`), Ocean Blue (`#0077B6` / `#0EA5E9`) primary actions, and semantic status badges.
  - **Dark Mode:** Deep Oceanic Navy backgrounds (`#0B1324`) and cards (`#152038`), toggleable and persisted inside **Profile → Appearance**.
  - **Consistent Typography & Branding:** Bundled `Inter` font family (`Regular`–`ExtraBold`), Ocean Blue launcher & adaptive icons, a Bengaluru Vidhana Soudha launch welcome screen (`WelcomeSplashScreen`), and a circular center `+` Report button.
- **Minimal Sign-In, Registration & Google OAuth (`AuthScreen`):**
  - Clean centered card layout with **Username & Password** validation, **Forgot Password?** recovery, inline **Create an account** registration (backed by Supabase GoTrue Auth + salted SHA-256 local store), and **Sign in with Google** (`GoogleSignIn` + Android `AccountManager` chooser bottom sheet).
  - Supports both Citizen login and municipal **Ward Officer** inspection/control mode.
- **Community Feed & Spatial Map (`FeedScreen` & `CivicMapView`):**
  - Search bar, live summary counters (`Total`, `Open`, `Active`, `Fixed`), category chips, status filters, list/map toggle, upvoting, and Ward Officer CSV export.
  - Native **OSMDroid** full-screen interactive map supporting **Satellite** (Esri World Imagery), **Hybrid** (Satellite + street/place label overlay), **Standard OSM**, and **Terrain** layers with live GPS tracking and custom status markers.
- **Native Camera, GPS & Duplicate Detection (`ReportIssueSheet` & `CivicNativeBridge`):**
  - Capture photo proof via `FileProvider` camera or gallery picker with automatic downscaling and JPEG compression (`76%`, max `1200px`).
  - Hardware `LocationManager` + `Geocoder` with BigDataCloud, Google Geocoding, and OpenStreetMap Nominatim fallbacks, plus Haversine **100m proximity duplicate detection** and priority scoring.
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
| **Language & UI** | Kotlin `2.1.0`, Jetpack Compose (`compose-bom:2025.02.00`), Material 3, Coil `2.7.0`, Inter Font | React `19`, Vite `6`, Tailwind CSS `v4`, Lucide Icons, Inter Font |
| **Maps & Location** | OSMDroid `6.1.20` (Esri Satellite / Hybrid / Terrain / OSM), Android `LocationManager` & `Geocoder` | Leaflet `1.9.4` (Esri Satellite / Hybrid / Terrain / OSM), Browser Geolocation API + Nominatim/BigDataCloud |
| **Auth** | Google Play Services Auth `21.3.0`, Android `AccountManager`, Supabase GoTrue Auth (`/auth/v1/`) | Supabase GoTrue Auth, Salted SHA-256 Registry & Multi-Account Google Chooser |
| **Networking & Backend** | OkHttp `4.12.0`, Kotlin Coroutines `1.9.0`, Supabase REST & Storage API, EmailJS | `@supabase/supabase-js`, `@emailjs/browser`, Real-Time Polling |
| **Build, Testing & CI/CD** | Gradle `8.13` (AGP `8.13.0`, `minSdk 24`, `targetSdk 35`), JUnit `4.13.2`, GitHub Release (`Lokify.apk`) | `npm run build` -> GitHub Pages (`https://rev0nix.github.io/civic-tracker/`) |

---

## Project Structure

```text
android/                                          # Untouched Native Android App (Kotlin + Compose)
├── app/
│   ├── build.gradle
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/rev0nix/civictrack/
│       │   │   ├── MainActivity.kt               # Compose entry point, permissions & app coordinator
│       │   │   ├── CivicNativeBridge.kt          # Haversine distance, 100m duplicate & priority scoring
│       │   │   ├── theme/Theme.kt                # Ocean Blue Light & Deep Navy Dark palette + Inter typography
│       │   │   ├── model/Models.kt               # Domain models, categories, status styles & formatters
│       │   │   ├── data/
│       │   │   │   ├── SessionPrefs.kt           # SharedPreferences session, auth store, alerts & dark mode
│       │   │   │   └── SupabaseRepository.kt     # Supabase REST, Storage photo upload, Auth & EmailJS client
│       │   │   ├── services/
│       │   │   │   ├── NativeGoogleAuthHelper.kt # Device Google account discovery & chooser intent
│       │   │   │   ├── NativeLocationService.kt  # Hardware GPS & multi-provider reverse geocoder
│       │   │   │   └── NativeUpdaterService.kt   # In-app APK updater & FileProvider installer
│       │   │   └── ui/
│       │   │       ├── components/CommonComponents.kt
│       │   │       └── screens/                  # Splash, Auth, Feed, Map, Reports, Alerts, Lok AI, Profile & Sheets
│       │   └── res/                              # Ocean Blue adaptive/legacy icons, splash artwork & Inter fonts
│       └── test/java/com/rev0nix/civictrack/
│           └── CivicLogicUnitTest.kt
web/                                              # Responsive Website Edition (React + Vite + Tailwind + Leaflet)
├── package.json
├── vite.config.js                                # Reads root .env.local and outputs web/dist
├── index.html
├── public/                                       # Brand logo & Bengaluru welcome backdrop
└── src/
    ├── App.jsx                                   # Responsive web app shell, dark mode & Supabase sync
    ├── index.css                                 # Tailwind v4 + Ocean Blue dark variant & Leaflet styles
    ├── lib/                                      # civic.js, location.js, storage.js, supabase.js
    └── components/                               # WelcomeSplash, AuthScreen, CivicMap, FeedScreen, LokAiScreen, ProfileScreen & Modals
docs/
└── screenshots/                                  # Verified v2.1.5 app screenshots
scripts/
├── build.sh                                      # Runs unit tests & builds signed debug APK
└── generate_assets.py                            # Generates Ocean Blue launcher icons & logo assets
```

---

## Building & Running Locally

1. **Configure environment credentials:**
   Copy `.env.example` to `.env.local` (or `android/local.properties`) and populate your keys:
   ```bash
   cp .env.example .env.local
   ```
   - `VITE_SUPABASE_URL` & `VITE_SUPABASE_ANON_KEY` (required for backend sync, storage & auth)
   - `VITE_GOOGLE_MAPS_API_KEY` (optional reverse-geocoding fallback)
   - `GOOGLE_WEB_CLIENT_ID` (optional OAuth 2.0 Web Client ID for Google Play Services ID tokens)

2. **Run the Website locally (Dev / Production Preview):**
   ```bash
   cd web
   npm install
   npm run dev        # Development server (http://localhost:5173)
   npm run build      # Production static bundle in web/dist/
   npm run preview    # Preview built website
   ```

3. **Run unit tests and build the Android Debug APK:**
   ```bash
   ./scripts/build.sh
   ```
   Output APK: `android/app/build/outputs/apk/debug/app-debug.apk`

4. **Build the signed Android Release APK:**
   ```bash
   cd android
   ./gradlew testDebugUnitTest assembleRelease --no-daemon
   ```

---

## Releases & CI/CD

Pushes to `main` trigger [`.github/workflows/deploy.yml`](.github/workflows/deploy.yml), which runs two jobs in parallel:
- **`build-and-release-apk`:** Runs Kotlin unit tests, compiles the signed release APK (`Lokify.apk`), and publishes the GitHub Release synced with [`version.json`](version.json).
- **`build-and-deploy-web`:** Builds `web/` with Vite and deploys the static website to **GitHub Pages** (`https://rev0nix.github.io/civic-tracker/`).

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
