# Lokify – Native Android Civic Issue Reporting & Municipal Tracking

<p align="center">
  <img src="android/app/src/main/res/drawable-nodpi/hero_cover.png" alt="Lokify Smart City Cover" width="720" />
</p>

**Lokify** is a pure native **Android** application built with **Kotlin 2.1** and **Jetpack Compose (Material 3)**. It connects citizens directly with local municipal authorities to report, map, upvote, follow, and resolve neighborhood issues—including potholes, non-functional streetlights, garbage overflows, water & sewage leaks, drainage blocks, road damage, and public safety hazards.

---

## Key Features

- **Violet & Lavender Civic UI (Light & Dark Modes):** Crisp `#F8F9FC` light surfaces & `#10131D` dark mode cards, `#5146D8` / `#8B82FF` violet accents, bundled `Inter` typography, and persisted theme switching inside Profile Settings.
- **Native Google Sign-In & Role Auth:**
  - **Google One-Tap & Account Chooser Bottom Sheet:** Discovers Google accounts on the Android device (`GoogleSignIn` + `AccountManager`) with one-tap login, real profile avatars, and "Use another account" support.
  - **Citizen Email & Ward Officer Login:** Direct citizen email authentication and municipal Ward Officer access for status management and CSV export.
- **Community Feed & Spatial Map (`FeedScreen` & `CivicMapView`):**
  - Search, category pills, status filters (`All`, `Open`, `In Progress`, `Resolved`), and live neighborhood summary counters.
  - Native **OSMDroid** interactive map defaulting to **Satellite** imagery (Esri World Imagery + street/place labels) with **Hybrid**, **Standard OSM**, and **Terrain** layer switching.
- **Native Camera, GPS & Duplicate Detection (`ReportIssueSheet`):**
  - Capture photo proof with the Android camera (`FileProvider`) or pick from gallery with automatic JPEG downscaling.
  - High-accuracy native `LocationManager` + `Geocoder` (with BigDataCloud / Google / Nominatim fallbacks) and 100m proximity duplicate detection (`CivicNativeBridge`).
- **Issue Lifecycle & Officer Controls (`IssueDetailSheet`):**
  - Visual progress timeline (`Reported` → `Acknowledged` → `In Progress` → `Resolved`), embedded map preview, Google Maps deep link, community upvotes, citizen resolution verification, and Ward Officer status updates with EmailJS notifications.
- **Lok AI Assistant & Activity Alerts (`LokAiScreen` & `AlertsScreen`):**
  - Built-in bilingual (English & Kannada) civic guidance assistant and grouped activity notifications (`Today`, `Yesterday`, `Earlier`).
- **In-App APK Updater (`NativeUpdaterService`):**
  - Checks `version.json` / GitHub Releases, streams `Lokify.apk` in-app with live progress, and launches the Android `PackageInstaller` via `FileProvider`.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & UI** | Kotlin 2.1, Jetpack Compose (Material 3), Coil |
| **Maps & Location** | OSMDroid (`Esri Satellite / Hybrid / Terrain / OSM`), Android `LocationManager` & `Geocoder` |
| **Auth** | Google Play Services Auth (`GoogleSignIn`) & Android `AccountManager` |
| **Networking & Backend** | OkHttp 4, Kotlin Coroutines, Supabase REST & Storage API, EmailJS |
| **Build & CI/CD** | Gradle 8.13 (AGP 8.13), JUnit 4, GitHub Actions APK Release |

---

## Project Structure

```text
android/
├── app/
│   ├── build.gradle
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/rev0nix/civictrack/
│       │   │   ├── MainActivity.kt               # Compose entry point, permissions & app coordinator
│       │   │   ├── CivicNativeBridge.kt          # Haversine distance, 100m duplicate & priority scoring
│       │   │   ├── theme/Theme.kt                # Modern Light Civic Material 3 theme
│       │   │   ├── model/Models.kt               # Domain models, categories, status styles & formatters
│       │   │   ├── data/
│       │   │   │   ├── SessionPrefs.kt           # SharedPreferences session, accounts & alerts store
│       │   │   │   └── SupabaseRepository.kt     # Supabase REST, Storage photo upload & EmailJS client
│       │   │   ├── services/
│       │   │   │   ├── NativeGoogleAuthHelper.kt # Device Google account discovery & chooser intent
│       │   │   │   ├── NativeLocationService.kt  # Hardware GPS & multi-provider reverse geocoder
│       │   │   │   └── NativeUpdaterService.kt   # In-app APK updater & FileProvider installer
│       │   │   └── ui/
│       │   │       ├── components/CommonComponents.kt
│       │   │       └── screens/                  # Splash, Auth, Feed, Map, Reports, Alerts, Lok AI, Profile & Sheets
│       │   └── res/                              # Launcher icons, splashes & hero_cover.png
│       └── test/java/com/rev0nix/civictrack/
│           └── CivicLogicUnitTest.kt
scripts/
├── build.sh                                      # Runs unit tests & builds signed debug APK
└── generate_assets.py                            # Regenerates Android launcher icons & splashes
```

---

## Building & Running Locally

1. **Configure environment credentials:**
   Copy `.env.example` to `.env.local` (or `android/local.properties`) and set your keys:
   ```bash
   cp .env.example .env.local
   ```
   - `VITE_SUPABASE_URL` & `VITE_SUPABASE_ANON_KEY` (required for backend sync & photo storage)
   - `VITE_GOOGLE_MAPS_API_KEY` (optional reverse-geocoding fallback)
   - `GOOGLE_WEB_CLIENT_ID` (optional OAuth 2.0 Web Client ID for Google Play Services ID tokens)

2. **Run unit tests and build the Debug APK:**
   ```bash
   ./scripts/build.sh
   ```
   Output APK: `android/app/build/outputs/apk/debug/app-debug.apk`

3. **Build the signed Release APK:**
   ```bash
   cd android
   ./gradlew testDebugUnitTest assembleRelease --no-daemon
   ```

---

## Releases & CI/CD

Pushes to `main` or version tags (`v*`) trigger [`.github/workflows/deploy.yml`](.github/workflows/deploy.yml), which runs Kotlin unit tests, compiles the signed release APK (`Lokify.apk`), and publishes a GitHub Release automatically.

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
