# 05 — Database & Security Architecture

## 1. Supabase Integration (Observed Client Usage)

Both Android (`SupabaseRepository.kt`) and Web (`web/src/lib/supabase.js`) communicate with Supabase using `VITE_SUPABASE_URL` and `VITE_SUPABASE_ANON_KEY`:

- **REST Endpoint:** `/rest/v1/issues`
  - Client operations: `GET` (`select=*&order=created_at.desc`), `POST` (`Prefer: return=minimal`), `PATCH` (`upvotes`, `status` by `id=eq.<id>`), `DELETE` (`id=eq.<id>`).
  - Payload fields sent on `createIssue`: `title`, `user_email`, `description`, `photo_url`, `location` (`POINT(longitude latitude)`), `category_id`, `status`, `device_id`, `upvotes`, `priority`.
  - **Category `5`–`8` Foreign-Key Fallback:** Clients attempt inserting the selected `category_id` (`1`–`8`) directly. If PostgREST returns `issues_category_id_fkey` (`23503`), clients fall back to `mapToDbCategoryId(categoryId)` (`1`–`4`) and append `[cat:<id>]` to `description`, which `extractCategoryAndCleanDescription` strips on read so categories like `"Other"` (`8`) render accurately.
- **Storage Bucket:** `issue-photos`
  - Public object upload path pattern: `lokify_<timestamp>.jpg` (compressed JPEG, max `1200px`, `76%` quality).

*(Note: Postgres DDL and RLS policies are managed in the Supabase project dashboard outside this repository.)*

---

## 2. Authentication & Authorization Model

- **Android Native Google Sign-In:** Uses Android Credential Manager (`GetGoogleIdOption` / `GetSignInWithGoogleOption`) to obtain a Google ID token and authenticates with Firebase Auth (`GoogleAuthProvider.getCredential(idToken, null)`). Firebase project `lokify-af716` client identifiers live in `android/app/google-services.json` (`package_name: com.rev0nix.Lokify`, `client_type: 1` Android + `client_type: 3` Web client).
- **Email/Password & Local Accounts:** Both platforms check salted SHA-256 local storage (`SessionPrefs` / `storage.js`) and Supabase GoTrue (`/auth/v1/`).
- **Ward Officer Admin Restriction:** Client-side role checks (`CivicUser.isAdmin` on Android; `isOfficer` on Web) enforce that only `officer@lokify.in` can obtain `role = "admin"`. Any other email/username—including Google Sign-In accounts or legacy `admin@lokify.in` / `.gov` patterns—is restricted to `"citizen"`.

### Recommended Server-Side Ward Officer Migration Plan

Because the current Ward Officer password check runs in client code (`AuthScreen.kt` and `AuthScreen.jsx`), the password can be inspected by reverse-engineering the APK or JS bundle. Until backend provisioning is completed, the existing flow remains operational so municipal workflows do not break. Recommended migration steps:

1. **Provision Officer Account in Supabase Auth:** Create `officer@lokify.in` via Supabase Auth Admin API / Dashboard with a strong, newly rotated password.
2. **Assign Server-Side Role Metadata / Role Table:** Store `{ "role": "admin" }` in `auth.users.raw_app_meta_data` (uneditable by clients) or a `public.user_roles` table writable only by `service_role`.
3. **Enforce Supabase Row-Level Security (RLS):**
   - Allow authenticated citizens to `INSERT` issues and `UPDATE` non-privileged fields per app rules.
   - Restrict `status` updates and `DELETE` on `public.issues` to JWTs carrying `app_metadata.role = 'admin'` (or matching `user_roles`).
4. **Update Clients:** Authenticate `officer@lokify.in` strictly via `SupabaseRepository.signInWithEmailPassword` / `supabase.auth.signInWithPassword`, pass the user's Supabase JWT `access_token` in `Authorization: Bearer <token>` headers (instead of the anon key) on admin `PATCH`/`DELETE` requests, and remove the static client-side password check.

---

## 3. Android Release Signing Security

### Secure Gradle Configuration (`android/app/build.gradle`)

- Hard-coded signing passwords have been removed from `android/app/build.gradle`.
- `buildTypes.debug` uses the standard Android debug keystore so `./gradlew testDebugUnitTest` and `./gradlew assembleDebug` run without release credentials.
- `signingConfigs.release` resolves credentials exclusively from environment variables or an untracked `android/keystore.properties` file:
  - `LOKIFY_KEYSTORE_PATH` / `storeFile`
  - `LOKIFY_KEYSTORE_PASSWORD` / `storePassword`
  - `LOKIFY_KEYSTORE_ALIAS` / `keyAlias`
  - `LOKIFY_KEY_PASSWORD` / `keyPassword`
- Release builds (`assembleRelease`, `bundleRelease`) fail fast via `GradleException` if any credential or the keystore file is missing.
- Template provided at [`android/keystore.properties.example`](../android/keystore.properties.example).

### Git Protection (`.gitignore`)

`.gitignore` excludes `*.keystore`, `*.jks`, `android/keystore.properties`, `keystore.properties`, `android/local.properties`, `local.properties`, `.env`, `.env.local`, and `*.local`.

### CI/CD Signing via GitHub Actions (`.github/workflows/deploy.yml`)

The `build-and-release-apk` job requires four encrypted GitHub Actions secrets:

- `LOKIFY_KEYSTORE_BASE64` — Base64-encoded release keystore
- `LOKIFY_KEYSTORE_PASSWORD` — Keystore store password
- `LOKIFY_KEYSTORE_ALIAS` — Key alias inside the keystore
- `LOKIFY_KEY_PASSWORD` — Key password

The workflow fails safely if any secret is missing, decodes the keystore to `$RUNNER_TEMP/lokify-release.keystore` with `chmod 600`, runs `./gradlew testDebugUnitTest assembleRelease`, and removes the temporary keystore with `if: always()`.

---

## 4. Signing Key Compatibility, Historical Exposure & Rotation Plan

### Existing Key Continuity

- All published releases since `v1.3.3` (commit `3f7c2bb`) and the current `v2.1.8` release APK are signed with `android/app/lokify.keystore`:
  - **DN:** `CN=Lokify, OU=CivicTech, O=Lokify, L=Bangalore, ST=Karnataka, C=IN`
  - **SHA-1:** `b66572d904716bc17e8b7a057eb8696695a0c3a7`
  - **SHA-256:** `9c3c6041868fda8c1628d1bf1edd4bf22d635cbce198c9fa3f3c40c8ecddb892`
- Because Lokify distributes direct APKs (`Lokify.apk`) outside Google Play App Signing, Android requires future updates for existing installations to use the **same** signing certificate; replacing the certificate causes `"App not installed"` / signature-mismatch errors unless users uninstall first.

### Git History Exposure

- `android/app/lokify.keystore` was committed in `3f7c2bb` (`v1.3.3`) and remains present in Git history from `3f7c2bb` through `7162c4d` (untracked from subsequent commits via `git rm --cached`).
- Hard-coded keystore passwords existed in `android/app/build.gradle` from `3f7c2bb` until the local remediation.
- Historical commit `421db7e` contains a Google Maps API key string in its commit message (removed from source in `7479618`).
- **Important:** Removing a secret from `HEAD` does **not** remove it from public Git history. Any previously committed key or password must be treated as compromised.

### Coordinated Migration & Optional Key Rotation Plan (Requires Owner Approval)

1. **Back up the existing keystore offline** (password manager / encrypted vault) and encode it (`base64 -w 0 android/app/lokify.keystore`) into GitHub Actions secret `LOKIFY_KEYSTORE_BASE64`, alongside `LOKIFY_KEYSTORE_PASSWORD`, `LOKIFY_KEYSTORE_ALIAS`, and `LOKIFY_KEY_PASSWORD`.
2. **Create `android/keystore.properties` locally** (gitignored) pointing to an external path outside the repository.
3. **Untrack the keystore from future commits** (once Step 1 & 2 are verified):
   `git rm --cached android/app/lokify.keystore` and move the local file out of the working tree.
4. **Optional Key Rotation (for maximum security):**
   - *Option A (Play App Signing):* Enroll in Google Play Console App Signing, upload the current key as the app signing key (or migrate via Play upload key reset), and generate a brand-new upload key.
   - *Option B (Direct APK Distribution):* Generate a new release keystore (`keytool -genkeypair ...`), register its SHA-1 and SHA-256 in Firebase Console (`lokify-af716`), re-download `google-services.json`, and inform existing users that a clean reinstall is required for the rotated signing lineage.
5. **Optional Git History Rewrite (Coordinated Only):**
   - Use `git filter-repo` to purge `android/app/lokify.keystore`, historic `build.gradle` passwords, and amend/rewrite commit `421db7e` message.
   - Note: Rewriting history invalidates all existing clones/forks and requires force-pushing (`--force-with-lease`) and re-cloning by all collaborators.

---

## 5. Google Maps API Key Remediation

- Commit `421db7e` exposed a Google Maps API key in its commit message.
- **Required manual steps in Google Cloud Console:**
  1. Open **APIs & Services → Credentials** in Google Cloud Console.
  2. Delete or rotate the historically exposed Google Maps API key.
  3. Create a replacement key restricted by **API** (Geocoding API / Maps SDK as needed) and **Application** (Android package `com.rev0nix.Lokify` + SHA-1/SHA-256, or HTTP referrers for web).
  4. Store the new key only in gitignored `.env.local` (`VITE_GOOGLE_MAPS_API_KEY`) and GitHub Actions secret `VITE_GOOGLE_MAPS_API_KEY`.
