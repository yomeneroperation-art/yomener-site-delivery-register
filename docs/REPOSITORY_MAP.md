# Repository Map

**Repository:** yomeneroperation-art/yomener-site-delivery-register  
**Default branch:** main  
**Baseline inspected:** 2026-12-28, commit 62ac5d2b4192cb54d9e035f98d4319d3ff719c0b  
**Application shape:** Single-file HTML/JavaScript PWA with a companion Android WebView wrapper.

## 1. Top-level structure

```text
.
├── .github/
│   └── workflows/
│       ├── android-build.yml
│       └── pages.yml
├── android-apk/
│   ├── app/
│   │   ├── build.gradle
│   │   └── src/main/
│   │       ├── AndroidManifest.xml
│   │       ├── java/com/yomener/register/MainActivity.java
│   │       └── res/
│   │           ├── drawable/ic_yomener_launcher.xml
│   │           └── values/
│   │               ├── strings.xml
│   │               └── styles.xml
│   ├── build.gradle
│   ├── gradle.properties
│   └── settings.gradle
├── docs/
│   ├── COMMON_PITFALLS.md
│   ├── REPOSITORY_MAP.md
│   └── VERIFICATION_POLICY.md
├── AGENTS.md
├── README.md
├── index.html
├── manifest.webmanifest
├── service-worker.js
├── supabase-config.js
├── IMG_0389.png
└── Official logo of yomener energy audit and engineering .JPG
```

The docs directory and AGENTS.md are introduced by this documentation change. The tree above otherwise reflects the tracked repository snapshot inspected.

## 2. Runtime architecture

```mermaid
flowchart TD
    U[User on browser / installed PWA] --> H[index.html]
    A[Android WebView wrapper] --> H
    H --> SW[service-worker.js]
    H --> LS[Browser localStorage cache and pending queue]
    H --> SB[Supabase client]
    SB --> AUTH[Supabase Auth]
    SB --> T1[deliveries table]
    SB --> T2[stock_records table]
    SB --> RPC[RPC functions]
    SB --> RT[Realtime subscriptions]
    SB --> EDGE[admin-invite Edge Function]
    H --> XLS[Client-side ExcelJS exports]
    SW --> CACHE[Cached app shell and CDN assets]
    PAGES[GitHub Pages workflow] --> H
    APK[Android build workflow] --> A
```

This diagram describes connections visible from the tracked frontend and workflow source. It does not describe or prove the implementation of Supabase server policies or functions.

## 3. Application entry point — index.html

- Contains the application markup, styles and main JavaScript in a single HTML file.
- Uses a DOM-driven, single-page approach; no React/Vue/Angular app or frontend bundler was found in the tracked tree.
- Loads the Supabase JavaScript client and external workbook libraries from CDN.
- Initializes app state and cached records, renders screens, and registers the service worker.
- The main app areas visible in source include sign-in, deliveries, stock, operations summary/intelligence, team administration, record history and local recovery export.

### Major functions and responsibilities found in source

| Function / area | Responsibility |
|---|---|
| Login form submit handler | Authenticates with Supabase password auth |
| loadAccess() | Retrieves current access data through get_my_access |
| applyAccessUI() | Applies frontend role and financial-visibility presentation rules |
| canSeeFinance() | Frontend check for financial visibility |
| loadRecords() | Reads delivery and stock records |
| refresh() | Refreshes data and rendered state |
| cache() | Persists local cached record state |
| sync() | Sends queued offline records to the synchronization RPC |
| add() | Creates local/client-identified records and queues them for sync |
| render() / records() | Renders application navigation, views and record lists |
| summary() | Builds operations summary/dashboard data |
| openRecordEditor() / saveRecordEdit() | Opens and saves record edits |
| deleteRecord() | Handles record deletion flow |
| showRecordHistory() / showRecentHistory() | Requests and displays history |
| loadAdminMembers() | Loads the administration team list |
| renderQuantityPie() / svgBars() / svgRank() | Draws dashboard charts with inline SVG |
| ymReport and export handlers | Generate client-side Excel workbooks |
| inspectRecoveryData() | Inspects locally cached and queued data for recovery export |

These names and descriptions are based on source inspection and may change as the application evolves.

## 4. Data flow and backend dependencies

### Supabase resources referenced by the frontend

| Resource | Use visible in source |
|---|---|
| deliveries | Reads delivery rows; updates/deletes rows by client_record_id |
| stock_records | Reads stock rows; updates/deletes rows by client_record_id |
| get_my_access | Loads current user's access/role information |
| sync_offline_record | Submits queued offline-capable records |
| get_financial_delivery_values | Retrieves financial delivery values separately from the ordinary delivery selection |
| get_record_history | Retrieves record history |
| admin_list_team_members | Loads administration team members |
| admin-invite | Invokes the team invitation Edge Function |
| Realtime | Subscribes to public-schema changes on deliveries and stock_records, then refreshes app data |

The normal delivery selection uses a defined delivery column list and does not include unit_price_etb; financial values are loaded through a separate RPC. Stock records are read using a wildcard selection in the inspected source.

### Backend components not present in this repository

The tracked tree does not contain:
- Supabase SQL migrations or schema definitions.
- RLS policy definitions.
- SQL source for the RPC functions listed above.
- The admin-invite Edge Function implementation.
- A versioned backend permission test suite.

Those components must be inspected in the Supabase project or another authoritative backend source before anyone can claim server-side access control is verified.

## 5. Authentication, roles and financial visibility

- The frontend uses Supabase email/password authentication.
- Access information is retrieved after sign-in through get_my_access.
- The UI refers to roles including admin and guest; the approved company role model also includes manager and employee.
- Frontend edit/delete controls are rendered using client-side role and record-creator checks.
- The financial UI and report buttons consult a frontend financial-visibility flag.
- The admin UI includes team account role, active-state and financial-visibility controls.

**Security caution:** None of these frontend observations proves that an unauthorized user is unable to call the database/API directly. RLS, RPC grants and Edge Function authorization must be tested independently. Managers may have financial read access when authorized but must not edit or delete another user's records.

## 6. Local cache and synchronization

The inspected frontend uses browser localStorage keys:
- ym_d — cached deliveries.
- ym_s — cached stock records.
- ym_queue — pending record operations.
- A separate key is used for item/site suggestion data.

New entries receive client-side record identifiers and are cached/queued before or while synchronization is attempted. The queue is sent through sync_offline_record. Failed items are intended to remain pending. Synced record edits/deletes require connectivity in the inspected implementation.

The app exposes a local recovery-data inspection/export flow. Treat the recovery export as a preservation aid, not as proof that server backup or full restore is implemented.

**High-risk rule:** Do not clear, rename, migrate or overwrite these storage keys without a compatibility plan and explicit tests. Pending queue data may be the only copy of unsynchronized work on a device.

## 7. PWA and service worker

### manifest.webmanifest
Provides the web app manifest used by the browser/PWA installation flow.

### service-worker.js
- Defines a versioned cache (the inspected source used version yomener-register-v24).
- Pre-caches the app shell and selected local assets.
- Attempts to cache selected CDN dependencies.
- Deletes older named caches during activation.
- Handles GET fetches for the app origin and the configured CDN origin using the cache/fetch logic in the file.

When changing the service worker:
- Review the complete install, activate and fetch handlers.
- Bump the cache version deliberately.
- Confirm old clients can upgrade safely.
- Test online first load, offline shell, reconnect, and stale cached script behavior.
- Never treat asset caching as proof that authentication, data reads or writes work offline.

## 8. Supabase client configuration

### supabase-config.js
Contains the Supabase project URL and a publishable client key used by the browser. These values are intentionally client-side identifiers, not service-role credentials.

Never add a service-role key, database password, private API key or other server secret to this public repository. A publishable key is safe to expose only when the backend's RLS and function authorization are correctly configured.

## 9. Excel and dashboard reporting

- Dashboard visualizations are drawn with inline SVG in index.html; no dedicated charting library was found.
- Excel workbooks are built client-side using ExcelJS.
- The code also loads JSZip from a CDN; review actual usage before changing/removing it.
- The full financial workbook includes executive and detailed reporting worksheets, period summaries, chart worksheets and a very-hidden chart-data worksheet.
- The item-only workbook has item/stock worksheets and is intended to omit financial values.
- An Android JavaScript bridge downloads generated files through the Android DownloadManager.

Every workbook path is security-sensitive. Verify hidden worksheets, formulas, chart data, cached values and exports—not only the visible cells and buttons.

## 10. Android wrapper

### MainActivity.java
- Hosts the same GitHub Pages application in an Android WebView.
- Enables JavaScript and DOM storage for the web app.
- Restricts in-app navigation to the configured app host and routes other schemes/hosts through external handling.
- Adds a JavaScript bridge used for file downloads and saves exports through Android download/storage APIs.

### Gradle files and AndroidManifest.xml
Define the Android project, app build configuration, package metadata and required app components.

### android-build.yml
- Runs for changes under android-apk/ and for manual workflow dispatch.
- Sets up Java 17, Android SDK platform/build tools and Gradle.
- Builds the debug APK.
- Uploads the APK as a GitHub Actions artifact with a 30-day retention setting.

The workflow does not show a production signing/release publishing process. Treat this output as a debug/test artifact, not a Play Store-ready production APK.

## 11. GitHub deployment workflows

### pages.yml
- Runs on pushes to main and manual workflow dispatch.
- Extracts inline scripts from index.html and validates their JavaScript syntax.
- Configures GitHub Pages, uploads the repository content and deploys the Pages site.
- Uses GitHub Actions permissions needed for Pages deployment.

The syntax check is not a browser, permission, data-integrity or end-to-end test.

### android-build.yml
Builds the Android debug APK as described above. It is a separate workflow from the Pages deployment.

## 12. Risk-ranked files and components

| Component | Risk | Why |
|---|---|---|
| index.html | Critical | Contains authentication, role presentation, data writes, sync, edits/deletes, exports and dashboard calculations |
| Supabase RLS/RPC/Edge Functions (external) | Critical | Actual authorization and privileged backend operations; source is not tracked here |
| supabase-config.js | High | Client connects to the production Supabase project; never replace casually or add secrets |
| service-worker.js | High | Cache changes can leave devices running stale or incompatible app assets |
| Excel export functions in index.html | High | Can expose restricted financial values or produce incorrect management reports |
| MainActivity.java | High | Controls Android WebView trust boundary and download bridge |
| pages.yml / android-build.yml | High | Control hosted deployment and distributable APK build |
| manifest.webmanifest | Medium | Affects installation identity and PWA behavior |
| README.md and docs | Medium | Must accurately describe the implementation and operational rules |

## 13. Safe change procedure

1. Read AGENTS.md, the Common Pitfalls Log and Verification Policy.
2. Record the base commit and create a dedicated branch.
3. Trace the full path of the affected feature, including backend dependencies.
4. Identify security, data, offline, export and deployment impacts.
5. Make the smallest coherent change.
6. Run relevant automated and manual tests in a non-production environment.
7. Review the complete diff and confirm production data/configuration were not changed unintentionally.
8. Update this map if architecture, file ownership or data flow changes.
9. Update the Common Pitfalls Log for newly confirmed incidents or durable lessons.
10. Open a pull request with test evidence and unresolved risks.

## 14. Confirmed repository gaps at baseline

- No package.json or tracked frontend build manifest was found.
- No dedicated automated unit, integration, browser E2E or Excel workbook test suite was found in the tracked tree.
- Supabase backend policy/function/migration source is not present in this repository.
- The README's prior wording said the project was not an Android APK, while the repository contains an Android WebView wrapper and debug APK workflow. The wording is corrected in this documentation change.
- Branch protection was reported disabled for main during the review; administrators must configure this in GitHub settings if required.

**Last reviewed:** 2026-12-28  
**Baseline:** main at 62ac5d2b4192cb54d9e035f98d4319d3ff719c0b
