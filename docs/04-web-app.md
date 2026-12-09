# 04 — Web Application

## Overview

The Web edition lives in `web/` and provides a browser-accessible companion to the native Android app, sharing the same Supabase civic issue database (`issues`) and photo storage bucket (`issue-photos`).

## Tech Stack (`web/package.json`)

- **Framework:** React `19.0.0`, Vite `6.2.0` (`envDir: '..'` in `web/vite.config.js` reads root `.env.local`)
- **Styling:** Tailwind CSS `v4.0.9` (`@tailwindcss/vite`), `lucide-react` `0.475.0`
- **Maps:** Leaflet `1.9.4`
- **Backend & Email:** `@supabase/supabase-js` `2.49.1`, `@emailjs/browser` `4.4.1`

## Source Structure (`web/src/`)

- `App.jsx` — Top-level state, 15-second Supabase issue refresh polling, dark mode toggle (`html.dark`), geolocation, CSV export, modals, and toast notifications.
- `index.css` — Tailwind v4 configuration, Leaflet marker resets, and responsive splash backdrop styles.
- `lib/supabase.js` — `createClient` setup, `fetchIssues`, `uploadIssuePhoto` (compressed JPEG to `issue-photos`), `createIssue` (with `issues_category_id_fkey` fallback encoding), `upvoteIssue`, `updateIssueStatus`, `deleteIssue`, `sendResolutionEmail`, and Supabase email/password helpers.
- `lib/civic.js` — `CIVIC_CATEGORIES` (`1`–`8`), `MAP_LAYERS`, Haversine distance & `100m` duplicate check, category fallback tag encoding/decoding, priority analysis, and ID formatting.
- `lib/location.js` — Browser Geolocation API + BigDataCloud and OpenStreetMap Nominatim reverse geocoding.
- `lib/storage.js` — `localStorage` persistence (`lokify_web_*`) for session, salted SHA-256 local accounts, dark mode, upvoted/followed IDs, map layer, and alerts.
- `components/` — `WelcomeSplash.jsx`, `AuthScreen.jsx`, `CommonUI.jsx`, `FeedScreen.jsx`, `CivicMap.jsx`, `MyReportsScreen.jsx`, `LokAiScreen.jsx`, `AlertsScreen.jsx`, `ProfileScreen.jsx`, `ReportModal.jsx`, `IssueDetailModal.jsx`.

## Local Commands

```bash
cd web
npm ci
npm run dev      # Local development server
npm run build    # Production bundle in web/dist/
npm run preview  # Preview production bundle
```

## Notes on Web Auth Parity

Currently, `web/src/components/AuthScreen.jsx` supports local salted SHA-256 accounts, Supabase GoTrue email/password auth, a citizen guest preview button, and a cached browser Google account modal (`GoogleAccountModal`) rather than live Google Identity Services / Firebase Web OAuth. Admin status (`isOfficer`) is restricted to `officer@lokify.in`.
