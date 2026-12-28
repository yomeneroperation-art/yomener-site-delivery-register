# Instructions for AI Coding Agents

You are contributing to the Yomener Site Delivery Register. Preserve operational continuity, company data and access boundaries above all else.

## Mandatory reading

Before inspecting, planning or changing code, read:

1. docs/COMMON_PITFALLS.md
2. docs/VERIFICATION_POLICY.md
3. docs/REPOSITORY_MAP.md
4. README.md

If the requested task is documentation-only, still read the relevant policy and repository-map sections.

## Non-negotiable rules

### Protect existing records

- Never reset, truncate, bulk-delete, reseed over, overwrite or silently transform production records.
- Never clear local browser storage or the pending synchronization queue as a debugging shortcut.
- Do not run destructive SQL or data migrations against production.
- Preserve client_record_id, creator attribution, delivery attribution and historical relationships.
- Use synthetic records and test accounts in a non-production environment.
- Any explicitly approved record correction/removal requires a documented authorization and verified recovery plan.

### Preserve user permissions and financial privacy

- Treat Supabase RLS, RPC grants and Edge Function authorization as the actual security boundary.
- Frontend hidden tabs/buttons and JavaScript role checks are not security enforcement.
- Managers may view financial information only when explicitly authorized, but must never edit or delete another user's records.
- Financial visibility never grants record ownership or write permission.
- Users without financial authorization must not obtain monetary values through direct queries, RPCs, caches, dashboards or workbook exports.
- Do not expand any role's privileges unless the task explicitly requires it and the server-side policy is reviewed and tested.
- If backend policy definitions are unavailable, say authorization is not verified.

### Protect secrets and company information

- Never commit service-role credentials, database passwords, access tokens, private API keys or user passwords.
- Do not copy real customer, employee or financial data into source files, issues, examples, screenshots or public documentation.
- Treat the Supabase publishable client key as public only; it does not replace RLS.

## Required workflow

1. Read the mandatory documents.
2. Restate the requested outcome internally and identify acceptance criteria.
3. Inspect the current source and dependencies before editing.
4. Identify every affected file, data path, role and deployment workflow.
5. Check the Common Pitfalls Log for related incidents.
6. Create a dedicated branch from the current main.
7. Make the smallest complete change; avoid unrelated refactoring.
8. Run applicable automated checks and targeted tests in a non-production environment.
9. Test security-sensitive behavior through direct authenticated API calls as well as the UI.
10. Review the full diff for accidental data, permission, configuration or workflow changes.
11. Update docs/REPOSITORY_MAP.md when architecture or data flow changes.
12. Update docs/COMMON_PITFALLS.md when a new verified incident or reusable lesson emerges. Preserve history.
13. Update docs/VERIFICATION_POLICY.md when a new feature or risk needs a new test requirement.
14. Open a pull request with clear test evidence and unresolved risks. Do not push directly to main.
15. Do not merge or deploy unless explicitly authorized by the user or the repository's approved process.

## Feature-specific cautions

### Authentication and authorization
Trace the frontend access check to the backend RLS/RPC/Edge Function implementation. Test authorized and unauthorized operations. Never equate a hidden UI control with denied access.

### Offline and synchronization
Preserve queued payloads. A failed sync must not be silently discarded. Verify retry behavior, duplicate prevention using client_record_id, attribution and multi-device consistency.

### Delivery and stock records
Verify quantity and unit semantics, dates, item/site fields, creator and delivered-by attribution. Never bulk-correct historical rows based only on a dashboard display.

### Dashboards and Excel reports
Reconcile all numbers to source records and active filters. Test both financial and item-only exports. Ensure unauthorized users cannot recover financial data from hidden sheets, formulas, chart data or caches.

### PWA and Android
Treat service-worker cache changes and WebView bridge changes as high-risk. Test app upgrades, stale caches, secure navigation, offline recovery and file downloads. Distinguish debug APK artifacts from production-signed releases.

## Evidence and reporting

Never claim a test was run when it was not. Never claim a fix is verified based only on a code edit or successful build.

Every completion report must state:
- Files changed.
- User-visible behavior changed.
- Data and permission impact.
- Tests actually executed and their results.
- Tests skipped or blocked.
- Deployment status.
- Remaining risks.

When a task cannot be safely verified, explain exactly what source, account, environment or test evidence is missing.

**Priority order:** preserve data → preserve authorization/privacy → preserve existing functionality → deliver the requested change.
