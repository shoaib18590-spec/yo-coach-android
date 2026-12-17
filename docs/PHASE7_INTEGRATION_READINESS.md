# Phase 7: app-wide integration and release readiness

Date: 17 December 2026

## Objective

Review how the completed feature areas behave together across first launch, returning launch, age-mode changes, offline use, process recreation, Android lifecycle events and failure paths. This is source integration work, not permission to start builds, tests, emulator sessions, APK installation or GitHub Actions. Existing Actions runs remain untouched.

## Integration checklist

### 1. Application startup and local catalogue readiness
- [ ] Trace the complete first-launch path from age gate through onboarding into the first database-backed screen.
- [x] Trace catalogue seeding invocation: exercise catalogue and media seed when Training is first composed; food catalogue seeds when Nutrition is first composed. Both are repeatable upserts/refreshes rather than one global startup seed.
- [x] Exercise catalogue preparation now runs on Dispatchers.IO, propagates cancellation, reports failures and exposes a retry action. Food catalogue seeding already runs on Dispatchers.IO and reports a manual-entry fallback on failure.
- [ ] Verify concurrent/repeated seeding and partial-write recovery under runtime conditions; no runtime verification has been run.
- [ ] Confirm a failed/partial seed cannot leave the user with a silently empty or misleading library.
- [ ] Confirm seeding does not overwrite user-edited or historical records.
- [ ] Confirm the Room v11 schema export is generated and committed during the later controlled verification pass; the missing schema file must not be fabricated.

### 2. Navigation and state lifecycle
- [x] Add a SaveableStateHolder around the six destination screens so Compose saveable state is retained when switching tabs.
- [ ] Audit which unsaved drafts use plain remember rather than rememberSaveable, and verify process recreation and return-from-background behavior. The holder does not automatically persist non-saveable state or database transactions.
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

- Catalogue loading is lazy by feature: exercise catalogue and illustration metadata seed on Training composition; food reference data seeds on Nutrition composition. This avoids loading both large catalogues before the user opens those features. Exercise loading now has explicit retry/error UI and runs on IO; food loading already had IO dispatch and a manual-entry fallback. Seed idempotency and partial-write recovery still need runtime verification.
- The six-destination switch now uses `rememberSaveableStateHolder` to preserve saveable screen state while moving between tabs. This is not a substitute for persisting critical drafts or verifying process-death behavior; non-saveable `remember` state is not guaranteed to survive tab removal.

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
