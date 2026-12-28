# Yomener Site Delivery Register
Mobile-first installable web app for delivery registration, stock records, and weekly/monthly/quarterly summaries.

## Deploy
GitHub Actions workflow in .github/workflows/pages.yml deploys this repository to GitHub Pages on pushes to main. Enable **Settings → Pages → Build and deployment → GitHub Actions** if needed. Expected URL: https://yomeneroperation-art.github.io/yomener-site-delivery-register/

## Backend
Supabase project configuration is in supabase-config.js. The browser config contains client-side identifiers, not server-role credentials. Never add a service-role or secret key to this public repository.

## Required before company use
1. Disable public sign-ups in Supabase Auth; create named accounts for intended colleagues.
2. Enable Realtime for deliveries and stock_records if live updates do not appear.
3. Test signed-out access, cross-user updates/deletes, two-device sync, offline entry and reconnect sync.
4. Open the hosted app online once before using offline mode. New entries are stored locally while pending; offline edits/deletes and stock-consumption/transfer-ledger features are not included in the first version.

5. The core application is a Progressive Web App (PWA). This repository also contains an Android WebView wrapper under android-apk/. The current Android workflow builds a debug APK for testing and uploads it as a GitHub Actions artifact; it is not a production-signed or Play Store release. iOS users can open the HTTPS app and choose Add to Home Screen.

## Engineering documentation
Read these documents before changing application behavior:

- [Living Common Pitfalls Log](docs/COMMON_PITFALLS.md) — reported incidents, known pitfalls, root-cause evidence and regression lessons.
- [Verification Policy](docs/VERIFICATION_POLICY.md) — mandatory data-preservation, security, synchronization, reporting and release checks.
- [Repository Map](docs/REPOSITORY_MAP.md) — current application structure, data flow, dependencies and high-risk files.
- [AI coding-agent instructions](AGENTS.md) — mandatory workflow and safety rules for future coding agents.

The repository documentation describes the tracked frontend and workflows. Supabase RLS policies, SQL functions/RPC definitions, Edge Function source and database migrations must be verified in their authoritative backend location; they are not included in this repository.
