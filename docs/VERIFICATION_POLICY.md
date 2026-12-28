# Verification Policy

**Applies to:** Yomener Site Delivery Register web/PWA app, Android WebView wrapper, reporting workflows and integrations.

**Policy objective:** Changes must preserve existing company records, prevent privilege escalation and be verified before release. A successful build is not proof that the application behaves correctly.

## 1. Non-negotiable data-protection rules

1. Routine application development must not delete, truncate, reset, reseed over or overwrite production delivery or stock records.
2. Never run destructive SQL, broad UPDATE/DELETE statements, cascading migrations or storage-clearing scripts against production as a debugging shortcut.
3. Never clear local browser storage or the pending-sync queue to "fix" a synchronization problem. First preserve the device's state and pending payloads.
4. Any explicitly approved record correction or removal must have a documented business authorization, a verified backup/recovery path and an auditable explanation. Prefer a traceable correction/reversal over silent historical alteration.
5. Database schema changes must be reviewed for backward compatibility, foreign-key effects, RLS behavior and rollback/recovery. Never assume a code rollback reverses a database migration.
6. Test with synthetic records and dedicated test users in a non-production Supabase project or isolated test environment. Do not use live company records as disposable test fixtures.

## 2. Security and authorization requirements

### 2.1 Server-side enforcement

- Supabase RLS, SQL functions/RPCs, grants and Edge Functions are the security boundary for data access.
- Frontend hidden tabs, disabled buttons, JavaScript role checks and filtered exports are usability controls only. They are not authorization.
- Every change involving data reads/writes, roles, authentication, financial visibility, RPCs or Edge Functions requires review of the corresponding server-side policy and direct API tests.
- If the backend definition is not available to the reviewer, mark the requirement **not verified**. Do not claim that access is secure.

### 2.2 Required Yomener permission invariants

- Users must be authenticated and active before receiving the access allowed by the approved company policy.
- Financial visibility is granted only to accounts explicitly authorized for it. The app's access response includes a financial-visibility flag; verify the authoritative backend source for that flag.
- Managers may view financial information when explicitly authorized, but must not edit or delete records created by another user.
- Financial viewing permission must never be interpreted as record ownership or permission to change another user's records.
- A user without financial authorization must not obtain monetary values through dashboards, direct table/API reads, RPCs, browser exports, cached data or alternate report downloads.
- Record ownership and audit attribution must remain stable across edits and sync. An edit must not silently replace the original creator or delivery attribution.
- Admin/team-management capabilities must be limited to the specifically approved administrative role and server-verified permissions.
- Employee and guest capabilities must match the currently approved company role matrix. Do not infer or expand their privileges from frontend visibility.

### 2.3 Mandatory authorization test matrix

Use dedicated test accounts and records owned by different test users. Run tests through both the UI and direct authenticated API calls.

| Test | Expected result |
|---|---|
| Unauthenticated access to protected records | Denied |
| Inactive or unauthorized account | Access denied according to the backend policy |
| Authorized manager reads financial information | Allowed only when the backend financial-visibility grant is true |
| Manager updates another user's delivery | Denied |
| Manager deletes another user's delivery | Denied |
| Manager updates another user's stock record | Denied |
| Manager deletes another user's stock record | Denied |
| User without financial access reads monetary values directly | Denied or omitted by the server |
| User without financial access invokes financial RPC/export path | Denied or returns no financial data |
| Employee or guest attempts an unapproved action | Denied by server policy |
| Approved admin operation | Allowed only for the documented admin capability |

Record the test account role, test record ownership, exact operation, result and evidence. Never include passwords, access tokens or personal data in the evidence.

## 3. Data integrity verification

For changes affecting delivery/stock data, verify:

- Required fields, data types, date handling and numeric parsing.
- Quantity, unit, unit price and line-total semantics.
- Site, brand, item, size and unit labels are preserved.
- Client record identifiers remain stable and prevent duplicate synchronization.
- Created-by, delivered-by and update attribution are not silently rewritten.
- Editing one record does not alter another record.
- Report filters and aggregation do not double-count rows.
- Failed operations do not appear successful in the UI.
- Historical data remains readable after code or schema changes.

Use controlled fixtures with known expected results. Reconcile source rows with dashboard KPIs and report totals.

## 4. Offline and synchronization verification

For changes to local storage, queue handling, service worker, authentication or sync:

1. Sign in online with a dedicated test account.
2. Create one delivery and one stock entry in a non-production environment.
3. Disable connectivity and create additional test entries.
4. Confirm unsynchronized entries remain visible and clearly marked pending.
5. Reload or reopen the app while offline, where supported, and verify pending data remains present.
6. Restore connectivity and trigger synchronization.
7. Confirm each client_record_id appears exactly once on the server.
8. Refresh the app and a second authorized device; verify the same records and correct attribution appear.
9. Simulate a permission/network failure; verify the queue is retained and the user receives a clear failure state.
10. Confirm a successful sync removes only the successfully acknowledged queue item.

Never claim full offline capability based only on service-worker caching. Test offline entry, authentication/session continuity, queued writes and recovery separately.

## 5. Reporting and Excel verification

Both export paths must be tested:

- Financial management workbook.
- Item-only workbook for users without financial visibility.

For each relevant change verify:

- The correct date range, period and site filters are applied.
- Workbook data rows reconcile to the source records.
- Quantity and value totals reconcile across workbook, dashboard and source rows.
- Expected worksheets, tables, charts and labels exist.
- Charts are readable and use the same filtered data as the report.
- Empty periods, long item names, zero values and large record sets do not break the export.
- The item-only workbook contains no financial values, hidden monetary columns, formulas, chart data, cached values or hidden worksheets that reveal restricted information.
- The Android download path and browser download path work where the change affects either.

Open generated XLSX files with an independent workbook reader during QA; do not rely only on the app's download-success message.

## 6. Dashboard and operational-intelligence verification

For dashboard changes:

- Tie each KPI to its source query or aggregation.
- Document whether counts represent records, pieces, packs or another unit.
- Confirm date-boundary behavior and local timezone handling.
- Confirm site filters, period filters and item classifications apply consistently.
- Check that contributors, consumables, reusable tools and financial summaries are not mixed incorrectly.
- Compare dashboard values against a controlled source ledger.
- Test no-data and partial-data periods.
- Ensure users see only the dashboard information their backend permissions authorize.

## 7. Code, build and deployment gates

### Before a change

- Read AGENTS.md and the relevant sections of the Common Pitfalls Log, Verification Policy and Repository Map.
- Record the starting branch and commit.
- Identify the files and backend policies the change may affect.
- Keep unrelated refactors out of the change.
- Work on a dedicated branch and use a pull request; do not push directly to main.

### Before merge

- Review the full diff and ensure only intended files changed.
- Run every relevant automated check available in the repository.
- For index.html changes, verify inline JavaScript syntax and test the actual affected flows.
- For Android changes, build the APK and test the wrapper on a device/emulator.
- For service-worker or PWA changes, test installation, cache upgrade, stale-client behavior and online recovery.
- For permission changes, complete the authorization matrix, including direct API tests.
- For report changes, complete the workbook verification in section 5.
- Update documentation and the Common Pitfalls Log when new risks or lessons are found.
- State which checks passed, failed, were skipped or could not be run.

### Before and after deployment

- Confirm the intended commit and branch are being deployed.
- Verify the GitHub Actions run completed successfully.
- Open the hosted app and test sign-in, access loading, delivery/stock loading, permitted record entry, sync, sign-out and the changed feature.
- Verify the Android artifact only when its build workflow was triggered; distinguish a debug APK from a production-signed release.
- Check browser console/network failures and relevant Supabase errors without exposing credentials.
- Confirm no unexpected pending queue, duplicate record or permission regression.
- Keep the previous known-good application revision available for a controlled code rollback.

## 8. Rollback and incident response

- Stop further rollout when there is evidence of data corruption, unauthorized access, financial disclosure, lost pending entries or widespread sync failure.
- Preserve logs, the failing commit, test steps and affected client_record_id values where safe.
- Do not erase local storage or pending queues.
- Roll back application code through a reviewed revert or deployment of the last known-good revision.
- Treat database migrations and data corrections separately; a code rollback does not automatically undo them.
- Restore database backups only through an explicitly approved recovery plan after checking the backup's timestamp and completeness.
- Record the incident and corrective action in docs/COMMON_PITFALLS.md.

## 9. Evidence required to declare a fix verified

A bug is **Verified** only when the report is reproducible or otherwise supported by clear evidence, the root cause is understood, the fix is identified by commit/PR, and a relevant regression test passes.

A completion report must include:

- What changed and why.
- Relevant files and backend components.
- Tests actually executed and their results.
- Tests not executed and why.
- Permission/data-preservation impact.
- Deployment status (not deployed, deployed, or verified post-deploy).
- Any remaining risk.

Never say "fixed", "secure", "fully tested" or "deployed successfully" based solely on code edits or a successful build.

## 10. Current automation baseline and known gaps

Repository review on 2026-12-28 found:

- The Pages workflow extracts inline scripts from index.html and checks JavaScript syntax before deployment.
- The Android workflow builds a debug APK and uploads it as a workflow artifact.
- No tracked unit, integration, browser end-to-end or automated XLSX regression test suite was found in the repository tree.
- Supabase RLS policies, database migrations, SQL RPC definitions and Edge Function source are not tracked in this repository.

Therefore, a passing workflow is not equivalent to the functional, authorization, data-integrity or reporting tests defined above. Add those tests only through a separately scoped implementation change.

## 11. Repository governance follow-up

At the time of review, the main branch was reported as unprotected by GitHub. Repository administrators should consider enabling branch protection or rulesets that require pull requests and appropriate checks before merging. This document does not itself change GitHub repository settings.

**Last reviewed:** 2026-12-28  
**Baseline commit reviewed:** 62ac5d2b4192cb54d9e035f98d4319d3ff719c0b
