# 08 — Project Presentation Summary

## Problem Statement

Urban residents often lack a unified, transparent channel to report neighborhood civic problems (potholes, broken streetlights, sanitation, drainage) with verifiable location/photo evidence and track municipal fixes from submission to resolution.

## Solution: Lokify

**Lokify** (*"Report civic issues. Track real fixes."*) delivers a synchronized mobile-first and browser-accessible civic issue tracking platform:

- **Native Android Client (`com.rev0nix.Lokify`):** Kotlin + Jetpack Compose + Material 3 with `#101010` black dark mode, Ocean Blue Vidhana Soudha splash screen, Android Credential Manager + Firebase Auth Google Sign-In, OSMDroid multi-layer maps, native hardware GPS, compressed photo capture, and an in-app GitHub Release updater.
- **Responsive Web Client (`web/`):** React 19 + Vite 6 + Tailwind v4 + Leaflet SPA deployed to GitHub Pages.
- **Shared Cloud Backend (Supabase):** Real-time issue feed (`issues` table) and photo storage (`issue-photos` bucket), complemented by Haversine `100m` duplicate prevention and EmailJS citizen resolution notifications.

## Engineering & Security Highlights

- **Modern Identity Integration:** Migrated Android Google Sign-In from deprecated `GoogleSignInClient` to Android Credential Manager + Firebase Auth (`GoogleAuthProvider`).
- **Role Hardening:** Restricted Ward Officer admin privileges exclusively to `officer@lokify.in` across both Android and Web models/auth flows, with a documented server-side Supabase Auth + RLS migration path.
- **Release Signing Hygiene:** Removed hard-coded Gradle keystore passwords, decoupled debug builds from release signing, introduced `android/keystore.properties.example`, hardened `.gitignore`, and secured CI/CD release signing via temporary runner-only keystore decoding from GitHub Actions secrets.
