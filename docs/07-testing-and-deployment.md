# 07 — Testing & Deployment

## Local Verification Commands

### Android Unit Tests & Debug APK

Debug builds use Android's standard debug keystore and do **not** require release signing credentials:

```bash
cd android
./gradlew testDebugUnitTest --no-daemon
./gradlew assembleDebug --no-daemon
```

- Unit tests live in `android/app/src/test/java/com/rev0nix/civictrack/CivicLogicUnitTest.kt` (`7` JUnit 4 tests covering `formatIssueId`, `mapToDbCategoryId`, `encodeCategoryFallbackDescription`/`extractCategoryAndCleanDescription`, `analyzePriority`, `NativeUpdaterService.isNewerVersion`, `CivicNativeBridge`, and `CivicUser.isAdmin`).
- Debug APK output: `android/app/build/outputs/apk/debug/app-debug.apk`.

### Local Signed Release APK

1. Configure signing either via `android/keystore.properties` (copied from `android/keystore.properties.example`) or environment variables:
   - `LOKIFY_KEYSTORE_PATH`
   - `LOKIFY_KEYSTORE_PASSWORD`
   - `LOKIFY_KEYSTORE_ALIAS`
   - `LOKIFY_KEY_PASSWORD`
2. Build:
   ```bash
   cd android
   ./gradlew testDebugUnitTest assembleRelease --no-daemon
   ```
   Output: `android/app/build/outputs/apk/release/app-release.apk`.

### Web Production Build

```bash
cd web
npm ci
npm run build
```

Output bundle: `web/dist/`.

---

## CI/CD Pipeline (`.github/workflows/deploy.yml`)

Triggered on pushes to `main` (or manual `workflow_dispatch`):

1. **`build-and-release-apk`:**
   - Reads `version` from `version.json`.
   - **Release Guard (`Check Existing Release & Tag`):** Checks whether the target Git tag (`v<version>`) and GitHub Release already exist (aborting safely on unexpected API errors).
     - If either already exists (such as `v2.1.8`), GitHub Release publication is skipped so published releases and tags are never overwritten or moved.
     - If neither exists, GitHub Release publication proceeds normally after an intentional version bump.
   - Validates `LOKIFY_KEYSTORE_BASE64`, `LOKIFY_KEYSTORE_PASSWORD`, `LOKIFY_KEY_ALIAS`, and `LOKIFY_KEY_PASSWORD` secrets, failing fast if any is missing.
   - Decodes the keystore to `$RUNNER_TEMP/lokify-release.keystore` (`chmod 600`), runs `./gradlew testDebugUnitTest assembleRelease`, renames `app-release.apk` to `Lokify.apk`, deletes the temporary keystore (`if: always()`), and (when enabled by the release guard) publishes the GitHub Release tagged `v<version>`. Android unit tests and signed release APK build verification still run even when release publication is skipped.
2. **`build-and-deploy-web`:**
   - Runs independently on pushes to `main` (or `workflow_dispatch`): installs dependencies (`npm ci`), builds `web/dist/` using `VITE_SUPABASE_URL`, `VITE_SUPABASE_ANON_KEY`, and `VITE_GOOGLE_MAPS_API_KEY` secrets, and publishes `web/dist/` to the `gh-pages` branch.

### Required GitHub Actions Secrets

- **Supabase & Maps / Web Client:** `VITE_SUPABASE_URL`, `VITE_SUPABASE_ANON_KEY`, `VITE_GOOGLE_MAPS_API_KEY`, `VITE_GOOGLE_WEB_CLIENT_ID`
- **Android Release Signing:** `LOKIFY_KEYSTORE_BASE64`, `LOKIFY_KEYSTORE_PASSWORD`, `LOKIFY_KEYSTORE_ALIAS`, `LOKIFY_KEY_PASSWORD`
