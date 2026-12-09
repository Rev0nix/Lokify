# 03 — Android Application

## Package Identity & Gradle Setup

- **Application ID:** `com.rev0nix.Lokify` (`android/app/build.gradle`)
- **Kotlin Namespace:** `com.rev0nix.civictrack` (preserved because all Kotlin source files, `R`, `BuildConfig`, and `.MainActivity` live under `com.rev0nix.civictrack`)
- **SDK Targets (`android/variables.gradle`):** `minSdkVersion = 24`, `targetSdkVersion = 35`, `compileSdkVersion = 36`
- **Build System:** Groovy Gradle (`8.13`), AGP `8.13.0`, Kotlin `2.1.0`, Jetpack Compose BOM `2025.02.00`
- **Firebase & Credential Manager Dependencies (`android/app/build.gradle`):**
  - `com.google.gms:google-services:4.4.4` plugin
  - `com.google.firebase:firebase-bom:34.1.0` + `com.google.firebase:firebase-auth` (Firebase Analytics intentionally omitted)
  - `androidx.credentials:credentials:1.5.0`
  - `androidx.credentials:credentials-play-services-auth:1.5.0`
  - `com.google.android.libraries.identity.googleid:googleid:1.1.1`

## Source Modules (`android/app/src/main/java/com/rev0nix/civictrack/`)

| File / Package | Responsibility |
| :--- | :--- |
| `MainActivity.kt` | `ComponentActivity` host, edge-to-edge system bar styling (`#031930` on splash, `#101010` dark mode), permission launchers, Credential Manager Google Sign-In orchestration, tab navigation, dialogs, and snackbars. |
| `CivicNativeBridge.kt` | Haversine distance calculation (`calculateDistanceMeters`), `100m` duplicate check (`isDuplicateLocation`), and priority scoring (`calculatePriorityScore`). |
| `theme/Theme.kt` | `LokifyPalette`, `DarkLokifyPalette` (`#101010` base), `LightLokifyPalette`, `InterFontFamily`, and Material 3 `LokifyTheme`. |
| `model/Models.kt` | `CivicUser` (`isAdmin` restricted to `officer@lokify.in`), `CivicIssue`, `ActivityAlert`, `MapLayerType`, `CIVIC_CATEGORIES` (`1`–`8`), status styles, and category fallback tag helpers. |
| `data/SessionPrefs.kt` | `SharedPreferences` persistence for user session, local salted SHA-256 accounts, device ID, alerts, upvoted/followed issue IDs, map layer, and `dark_mode` (defaults to `true`). |
| `data/SupabaseRepository.kt` | OkHttp client for Supabase `/rest/v1/issues`, `/storage/v1/object/issue-photos`, `/auth/v1/*`, and EmailJS resolution notifications. |
| `services/NativeGoogleAuthHelper.kt` | Credential Manager (`GetGoogleIdOption` + `GetSignInWithGoogleOption` fallback) and `FirebaseAuth` (`GoogleAuthProvider.getCredential`) integration, `signOut`, and `deleteCurrentFirebaseAccount`. |
| `services/NativeLocationService.kt` | GPS & Network `LocationManager` fixes with Android `Geocoder`, BigDataCloud, Google Geocoding API, and OSM Nominatim reverse-geocoding fallbacks. |
| `services/NativeUpdaterService.kt` | Fetches `version.json` / GitHub Releases API, downloads `Lokify.apk`, and launches `FileProvider` APK install intent. |
| `ui/components/CommonComponents.kt` | `LokifyLogo`, `GoogleGLogo`, `StatusBadge`, `PriorityBadge`, `MobileTopHeader`, and `LokifyBottomNav`. |
| `ui/screens/` | `WelcomeSplashScreen`, `AuthScreen`, `FeedScreen`, `CivicMapView`, `MyReportsScreen`, `LokAiScreen`, `AlertsScreen`, `ProfileScreen`, `ReportIssueSheet`, `IssueDetailSheet`, `InAppUpdateDialog`. |

## Native Google Sign-In Flow

1. User taps **Continue with Google** on `AuthScreen`.
2. `MainActivity.launchGoogleSignIn()` invokes `NativeGoogleAuthHelper.signInWithGoogle(context)`.
3. `resolveWebClientId(context)` checks `BuildConfig.GOOGLE_WEB_CLIENT_ID` and falls back to `R.string.default_web_client_id` generated from `android/app/google-services.json`.
4. `CredentialManager` launches `GetGoogleIdOption` (`setFilterByAuthorizedAccounts(false)`) and falls back to `GetSignInWithGoogleOption` on `NoCredentialException`.
5. On selection, the Google ID token is exchanged with `Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))`.
6. Cancellation, `NoCredentialException` (with an **Add Account** snackbar action), and network/Firebase errors surface user-friendly snackbars and inline banners.
