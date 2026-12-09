# 06 — Features & UI/UX

## Theme & Design System

### Android (`theme/Theme.kt` & `WelcomeSplashScreen.kt`)

- **Welcome Splash:** Retains the `#031930` → `#052D52` → `#063E6E` Ocean Blue gradient with the Bengaluru Vidhana Soudha backdrop (`splash_bengaluru_bg`), halo glow, `"Report • Track • Improve"`, and `#031930` launch system bars.
- **Black Dark Mode (Default):**
  - Background: `#101010` (`bgMain`)
  - Primary card surface: `#202020` (`cardBg`)
  - Secondary card / container surface: `#292929` (`bgSecondary`)
  - Elevated surface: `#353535` (`elevatedSurface`)
  - Primary accent: `#00A878`, Success: `#16A765`, Danger/Error: `#D98E98`
  - Text hierarchy: `#F5F5F5` (primary), `#AAAAAA` (secondary), `#777777` (muted)
  - Borders & Dividers: `#303030`
- **Light Mode:** Preserved as a user-selectable option inside **Profile → Appearance** (`SessionPrefs.isDarkMode()`).

## Screen-by-Screen Feature Summary

1. **Auth (`AuthScreen`):**
   - Centered `#202020` card with **Continue with Google** (Credential Manager + Firebase Auth), email/username sign-in, inline account creation, password recovery, and Ward Officer mode (`officer@lokify.in`).
2. **Community Feed (`FeedScreen`):**
   - Summary tiles (`Total`, `Open`, `Active`, `Fixed`), search bar, category filter chips (`All` + `8` categories), status chips, List/Map view toggle, and Ward Officer CSV export.
   - Clean Feed report cards displaying status badge, issue ID (`LK-XXXX`), category name, relative time, title, description, upvotes, share, and detail link (priority badges and card location overlays are omitted from Feed cards).
3. **Interactive Spatial Map (`CivicMapView` / `CivicMap`):**
   - OSMDroid (Android) and Leaflet (Web) supporting **Satellite**, **Hybrid**, **Standard Map (OSM)**, and **Terrain** layers with live GPS location and status-colored pins.
4. **Report Submission (`ReportIssueSheet` / `ReportModal`):**
   - 8 categories (`Pothole`, `Streetlight`, `Garbage`, `Water & Sewage`, `Drainage`, `Road Damage`, `Public Safety`, `Other`), camera/gallery photo proof compressed to JPEG, interactive map pin selection, and `100m` proximity duplicate warning.
5. **Issue Detail (`IssueDetailSheet` / `IssueDetailModal`):**
   - Full photo, status & priority badges, 4-stage lifecycle timeline, embedded mini-map + Google Maps directions, upvotes, Follow/Save bookmarking, citizen resolution verification, and Ward Officer status management + EmailJS alerts.
6. **Lok AI (`LokAiScreen`) & Alerts (`AlertsScreen`):**
   - Bilingual (English / Kannada) civic assistant powered by live issue metrics, and locally persisted status-change alerts.
7. **Profile (`ProfileScreen`):**
   - User identity card with inline profile editing (name, email, locality), `REPORTS` / `RESOLVED` / `ACTIVE` counters, Light/Dark Appearance toggle, My Reports, Saved Issues modal, Notifications, Software Update check, Location Accuracy, Privacy & Security info, About Lokify, and Sign Out.
