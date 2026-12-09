# 01 — Project Overview

## What Is Lokify?

**Lokify** (*"Report civic issues. Track real fixes."*) is a dual-platform civic grievance reporting and spatial tracking system built for neighborhoods such as Bengaluru:

- **Native Android App (`android/`):** Written in Kotlin `2.1.0` with Jetpack Compose and Material 3 (`applicationId = "com.rev0nix.Lokify"`, Kotlin `namespace = "com.rev0nix.civictrack"`).
- **Responsive Web App (`web/`):** Written in React `19` + Vite `6` + Tailwind CSS `v4` + Leaflet `1.9.4`, deployed to GitHub Pages (`https://rev0nix.github.io/Lokify/`).

## Core Goals

- Enable citizens to capture geo-tagged civic issues (potholes, streetlights, garbage, water & sewage, drainage, road damage, public safety, or other) with compressed photo evidence.
- Prevent duplicate submissions within `100m` using Haversine proximity checks (`CivicNativeBridge` / `civic.js`).
- Provide real-time community visibility via a searchable Feed and multi-layer interactive Maps (Satellite, Hybrid, Standard OSM, Terrain).
- Track resolution progress (`Submitted` → `Acknowledged` → `In Progress` → `Resolved` / `Reopened`) with community upvotes, saved/followed reports, and local activity alerts.
- Support municipal Ward Officer inspection controls (`officer@lokify.in`) including status updates, report deletion, CSV export, and citizen email notifications via EmailJS.

## Current Release Metadata (`version.json`)

- **Version:** `2.1.11` (`versionCode: 20111`)
- **APK Artifact:** `Lokify.apk` (published via GitHub Releases)
