# Common Pitfalls and Engineering Lessons

**Purpose:** Preserve hard-won lessons so future maintainers do not repeat avoidable failures.

**Maintenance rule:** This is a living, append-only incident and lessons register. Do not erase historical entries. Update their status and add a dated resolution note instead.

## How to use this log

Each entry distinguishes:
- **Operator-reported:** described during operational support, but not independently reproduced against the current repository revision.
- **Source-observed:** confirmed by reading the tracked source code.
- **Verified:** reproduced with evidence and confirmed fixed by an appropriate regression test.

A report is not proof of a current defect. A UI check is not proof of backend security. Never invent a root cause to make an incident look resolved.

### Status meanings

- **Open:** A current problem is reproduced and needs a fix.
- **Investigating:** Evidence is incomplete or the root cause is unknown.
- **Fix reported; verification pending:** A fix was reported, but current regression evidence is unavailable.
- **Verified:** Reproduced before the fix and passed an appropriate regression test after the fix.
- **Monitoring:** Fixed or mitigated; retain the entry for future regression checks.

## Incident and lessons register

### YR-CP-001 — Pending records and delivery sync permission failure

- **Date reported:** December 2026.
- **Classification:** Operator-reported; not independently reproduced against the current main revision.
- **Affected areas:** Offline queue, delivery synchronization, Supabase authorization.
- **Reported symptom:** The app showed pending entries and a sync failure described as permission denied for the deliveries table; expected records were not appearing in the dashboard.
- **Root cause:** Unknown. The repository does not include the database RLS policies, SQL definitions for the synchronization RPC, or its grants.
- **Operational risk:** A user may assume an entry is safely stored centrally when it is still only in the device's pending queue.
- **Safe response:** Do not clear browser storage, delete the pending queue, reinstall as a troubleshooting shortcut, or overwrite local data. Preserve the device state and use the app's recovery export as a read-only snapshot where appropriate. Record the affected device, account role, approximate time, visible error and pending count without recording passwords or tokens.
- **Investigation checklist:** Verify the authenticated user's access response; inspect the deployed sync_offline_record RPC, its execute grants and table RLS policies; inspect the exact queue payload and server response; confirm whether the same client_record_id already exists before retrying.
- **Regression test:** In a non-production project, queue one delivery and one stock record offline, reconnect, sync, refresh from a second authorized device, and verify exactly one server record per client_record_id. Also verify that permission failures retain the pending item and show a useful error.
- **Status:** Investigating / current behavior unverified.
- **Evidence required to close:** Reproduction details, backend policy/RPC review, successful multi-device test and proof that no queued record was lost or duplicated.

### YR-CP-002 — Cross-user record editing and role boundaries

- **Date reported:** December 2026.
- **Classification:** Operator-reported; fix was discussed, but the current backend enforcement has not been independently verified.
- **Affected areas:** Record edit/delete controls, role checks, Supabase UPDATE and DELETE authorization.
- **Reported symptom:** A manager account was reported to be able to edit another user's entry.
- **Source observation:** The current frontend renders edit/delete controls according to a client-side admin-or-record-owner check (with guest restrictions). The server-side RLS policies and RPC implementations are not tracked in this repository.
- **Root cause:** Unknown. A frontend condition alone cannot establish whether the original report was caused by UI behavior, an API policy, stale role data or another path.
- **Required invariant:** A manager may view financial information when explicitly authorized, but must not edit or delete another user's records. Financial visibility must never imply record ownership or write authority.
- **Safe response:** Do not treat hiding the edit button as a fix. Test direct authenticated UPDATE and DELETE attempts against the backend using a manager who does not own the test record.
- **Regression test:** Manager A can read permitted financial data but cannot update or delete a record created by Employee B through either the UI or direct API. Confirm the database row remains unchanged.
- **Status:** Fix reported; backend verification pending.
- **Evidence required to close:** Role matrix, exact RLS policy review, denied direct API tests and passing cross-user regression tests.

### YR-CP-003 — Excel report and chart regression

- **Date reported:** December 2026.
- **Classification:** Operator-reported; later user confirmation indicated the downloaded Excel report looked correct.
- **Affected areas:** Client-side workbook generation, chart rendering, report worksheets and export filters.
- **Reported symptom:** An Excel report was reported to be incomplete or missing expected visualizations during a previous iteration.
- **Root cause:** Not established from the available repository history.
- **Resolution history:** A later user confirmation stated that the downloaded Excel file looked correct. This is useful operational feedback, but it is not a substitute for a repeatable automated workbook test.
- **Regression test:** Generate both the financial management workbook and the item-only workbook from a controlled fixture. Open the resulting XLSX files with an independent reader; verify worksheet names, row counts, formulas/totals, filters, charts and expected omissions of financial fields in the item-only export.
- **Status:** Monitoring; user-confirmed improvement, automated regression coverage still needed.
- **Evidence required to close future regressions:** Sample fixture, generated workbook, independent workbook inspection and reconciliation against source records.

### YR-CP-004 — Quantity, unit and report-total disagreement

- **Date reported:** Historical operational support.
- **Classification:** Operator-reported; exact current reproduction and root cause unavailable.
- **Affected areas:** Delivery entry, unit interpretation, aggregation and Excel/dashboard totals.
- **Reported symptom:** A quantity or line total shown in a summary did not agree with the value expected from the underlying entry.
- **Root cause:** Unknown. Possible areas to investigate include unit/pack interpretation, duplicate aggregation, stale cached data, numeric parsing and report grouping. These are investigation hypotheses, not findings.
- **Safe response:** Do not bulk-correct records or change historical values based solely on a dashboard discrepancy. Compare the exact source row, unit, quantity, stored unit price, stored total and report filter before proposing a correction.
- **Regression test:** Use fixture records with known quantities and units; verify the delivery register, dashboard totals, period summary and both workbook exports reconcile to the same source rows.
- **Status:** Investigating / historical report.
- **Evidence required to close:** Reproduction with a controlled fixture and a verified explanation of the calculation or data issue.

### YR-CP-005 — Pack-size and unit-description ambiguity

- **Classification:** Operational data-quality lesson; not a confirmed software defect.
- **Affected areas:** Item naming, stock/delivery aggregation and unit-price interpretation.
- **Pitfall:** Different pack sizes or measurement units can be combined as though they represented the same item quantity.
- **Prevention:** Keep pack-size or unit variants distinguishable in item descriptions/catalogue values. Do not assume that a piece, pack, box, metre or set is interchangeable. Preserve the original unit and quantity used on each record.
- **Regression test:** Verify that reports keep distinct unit/pack variants separate unless a documented, approved conversion rule exists.
- **Status:** Monitoring.

## Source-observed risks and verification gaps

These are current architecture observations, not claims that a production incident is occurring:

1. The app uses local browser storage for cached records and a pending queue. Queue clearing or storage resets can destroy the only local copy of unsynchronized work.
2. Role and financial-visibility conditions exist in frontend code. They must be backed by Supabase RLS and server-side RPC/Edge Function checks.
3. Delivery and stock records are accessed through the Supabase client; several privileged operations are implemented as RPCs or an Edge Function whose definitions are outside this repository.
4. The app has client-side Excel export paths. Unauthorized exports must not contain financial values merely because the UI hides the financial dashboard.
5. The repository currently has deployment syntax/build checks, but no tracked automated functional test suite was found during the repository review.
6. The service worker caches application assets. A service-worker cache version or cache strategy change needs an explicit stale-client and upgrade test.

## Adding a new entry

Before adding an incident:
1. Capture the symptom and the exact affected app/repository revision.
2. Separate observations from hypotheses.
3. Protect company data, credentials and personal information; do not paste them into this public repository.
4. Record a reproduction or clearly mark the report as unverified.
5. Link the relevant code path, commit or pull request.
6. Add a regression test or document why the test must remain manual.
7. Preserve the entry after resolution and update its status with evidence.

**Last reviewed:** 2026-12-28  
**Repository baseline reviewed:** main at 62ac5d2b4192cb54d9e035f98d4319d3ff719c0b
