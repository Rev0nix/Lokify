# 02 — System Architecture

## High-Level Architecture

```text
+-----------------------------------+      +-----------------------------------+
|      Android Client (Kotlin)      |      |       Web Client (React/Vite)     |
|  appId: com.rev0nix.Lokify        |      |  https://rev0nix.github.io/Lokify |
|  namespace: com.rev0nix.civictrack|      +-----------------+-----------------+
+--------+-----------------+--------+                        |
         |                 |                                 |
         | Google Sign-In  | Civic Issues / Photos / Auth    |
         v                 v                                 v
+-----------------+  +-----------------------------------------------+
| Credential Mgr  |  |               Supabase Backend                |
| + Firebase Auth |  |  - PostgREST: /rest/v1/issues                 |
+-----------------+  |  - Storage:   /storage/v1/object/issue-photos |
                     |  - Auth:      /auth/v1/ (email/password)      |
                     +-----------------------------------------------+
```

## Platform Separation of Responsibilities

| Concern | Android Implementation | Web Implementation |
| :--- | :--- | :--- |
| **Google Sign-In** | Android Credential Manager (`GetGoogleIdOption` / `GetSignInWithGoogleOption`) + `FirebaseAuth` (`GoogleAuthProvider`) | Cached account modal / email flow (`web/src/components/AuthScreen.jsx`) |
| **Email/Password Auth** | Local salted SHA-256 (`SessionPrefs`) + Supabase GoTrue (`/auth/v1/token`, `/auth/v1/signup`, `/auth/v1/recover`) | Local salted SHA-256 (`web/src/lib/storage.js`) + `@supabase/supabase-js` auth |
| **Civic Issues API** | OkHttp `4.12.0` calls in `SupabaseRepository.kt` to `/rest/v1/issues` | `@supabase/supabase-js` queries on `issues` in `web/src/lib/supabase.js` |
| **Photo Storage** | Compressed JPEG upload (`max 1200px`, `76%`) to Supabase bucket `issue-photos` | Canvas JPEG compression (`max 1200px`, `76%`) to Supabase bucket `issue-photos` |
| **Maps & Geocoding** | OSMDroid `6.1.20` + `LocationManager` / `Geocoder` / BigDataCloud / Google Geocoding / Nominatim | Leaflet `1.9.4` + Browser Geolocation + BigDataCloud / Nominatim |
| **Notifications** | Local `ActivityAlert` storage in `SharedPreferences` + EmailJS REST call on resolution | Local `localStorage` alerts + `@emailjs/browser` on resolution |

## Repository Layout

- `android/` — Native Kotlin + Jetpack Compose project (Groovy Gradle `8.13`, AGP `8.13.0`)
- `web/` — React `19` + Vite `6` SPA
- `scripts/` — Local build automation (`build.sh`) and asset generator (`generate_assets.py`)
- `docs/` — Engineering documentation and reference screenshots
- `.github/workflows/deploy.yml` — Automated Android Release APK and GitHub Pages deployment
