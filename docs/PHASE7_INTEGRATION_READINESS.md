# Phase 7: app-wide integration and release readiness

Date: 17 December 2026

## Objective

Review how the completed feature areas behave together across first launch, returning launch, age-mode changes, offline use, process recreation, Android lifecycle events and failure paths. This is source integration work, not permission to start builds, tests, emulator sessions, APK installation or GitHub Actions. Existing Actions runs remain untouched.

## Integration checklist

### 1. Application startup and local catalogue readiness
- [ ] Trace the complete first-launch path from age gate through onboarding into the first database-backed screen.
- [ ] Confirm the food catalogue, exercise catalogue and exercise-media metadata are seeded exactly once or refreshed idempotently, with failures visible and retryable.
- [ ] Confirm a failed/partial seed cannot leave the user with a silently empty or misleading library.
- [ ] Confirm seeding does not overwrite user-edited or historical records.
- [ ] Confirm the Room v11 schema export is generated and committed during the later controlled verification pass; the missing schema file must not be fabricated.

### 2. Navigation and state lifecycle
- [ ] Verify tab switching preserves in-progress workout, food-entry and profile edits where expected.
- [ ] Verify process recreation and returning from background restore only safe state, never duplicate saves or rest timers.
- [ ] Verify screen subscriptions are lifecycle-aware and avoid unnecessary adult-only data queries in youth mode.
- [ ] Verify profile age changes immediately recompute all screen restrictions, not only after app restart.

### 3. Training end-to-end
- [ ] Trace programme creation/editing, gym/home equipment rules, day selection, session start, one-set-at-a-time logging, rest timer, finish/cancel, history and progress summaries.
- [ ] Confirm multiple programmes and multiple sessions on one date remain independent.
- [ ] Confirm completed-set counts, weekly tracker, achievements and charts agree on the same session status rules.
- [ ] Confirm exercise media missing/unavailable cases retain clear written instructions and never crash the library.

### 4. Nutrition end-to-end
- [ ] Trace catalogue search, manual entry, meal suggestion, recipe confirmation, photo import/classification, editing/deletion, hydration and summaries.
- [ ] Confirm photo files are removed only when no longer referenced, and that failed writes do not orphan sensitive files indefinitely.
- [ ] Confirm youth journal mode never exposes calories/macros through detail, history, dashboard, search, charts, backup or Coach context.
- [ ] Confirm halal-friendly wording never implies certification.

### 5. Recovery, Coach and AI boundaries
- [ ] Confirm youth mode avoids reading adult-only recovery, nutrition, hydration, routine and work-schedule context.
- [ ] Confirm readiness and progression rules remain deterministic and user-approved.
- [ ] Confirm AI release gate is enforced at every network-capable boundary, including direct provider-adapter calls.
- [ ] Confirm no runtime internet permission or personal-data network transfer is introduced while AI is disabled.
- [ ] Confirm credential clear/recovery behavior if Android Keystore material becomes unavailable.

### 6. Notifications and Health Connect
- [ ] Verify reminder settings, Android 13+ permission grant/deny/revoke, app-level notification disable, reboot, clock/time-zone change and under-18 transition.
- [ ] Verify notification alarms are not left running silently after permission loss.
- [ ] Verify Samsung Health-origin step filtering, permission revocation and provider unavailability, and that youth mode does not request Health Connect access.

### 7. Backup, restore and privacy
- [ ] Confirm export includes only documented adult data, excludes credentials and refuses youth/missing/ineligible age profiles.
- [ ] Confirm export temporary files are cleaned after success and failure.
- [ ] Keep restore disabled until the full rollback, interruption, low-storage, process-death and cross-device matrix passes.
- [ ] Resolve the retained-history policy for self-declared age transitions before release.
- [ ] Implement and verify a complete delete-all workflow before claiming user-controlled deletion; it must cover Room personal records, food photos, preferences, credentials, alarms/notifications and app-owned temporary files while preserving or reseeding bundled catalogues.

### 8. Accessibility, performance and compatibility
- [ ] Complete TalkBack semantics, large-font reflow, touch-target, contrast, keyboard/switch access and RTL review.
- [ ] Check image decode and database work stay off the main thread where appropriate.
- [ ] Review Android 9 through current Android behavior, including notification permission differences and Health Connect availability.
- [ ] Check app behavior under low storage, denied permissions, missing providers and interrupted file operations.

## Initial source-review observations

- Main navigation is a compact six-destination state switch in `MainActivity`; feature screens are composed directly rather than through a navigation back stack. The integration review must check state retention and process recreation against that architecture.
- The saved under-18 privacy guard runs before the main Compose UI is created, and the entry age gate and Profile save path also invoke it. Profile age is still self-declared and editable; this does not establish age assurance.
- The Home dashboard independently subscribes to all workout sessions for weekly status while the dashboard repository receives an adult-metrics inclusion flag. Verify that this remains appropriate and that no hidden adult-only values leak through derived summaries.
- The notification permission callback reschedules reminders after a grant. The scheduler checks app-level notification availability and cancels alarms when notifications are unavailable.
- Room contains both user data and seeded catalogue tables. A destructive full-table reset would remove built-in catalogues; photo files and preferences are separate stores.
- Restore is explicitly disabled. Adult ZIP exports remain unencrypted; youth exports are blocked in both UI and data layer.
- AI network use remains disabled and must stay disabled through this phase.

## Release blockers carried forward

1. UK child-privacy, safeguarding, parental involvement/consent, age assurance and age-appropriate exercise/nutrition review for ages 14–17.
2. Historical adult-only data retention and visibility when a self-declared age changes from under 18 to adult.
3. Complete delete-all-data workflow and verified deletion coverage.
4. Full backup restore verification before enabling restore.
5. Full accessibility audit and final Android-version/device coverage.
6. Consolidated automated verification and real-device acceptance, deliberately deferred until source integration gaps are closed.

## Verification status

This checklist records source-review work only. No build, unit tests, lint, emulator, instrumentation, APK installation or GitHub Actions workflow was run. Existing Actions runs remain untouched. Items are not marked complete merely because their individual feature screens or unit-test sources exist.
