# Phase 7: app-wide integration and release readiness

Date: 17 December 2026

## Objective

Review how the completed feature areas behave together across first launch, returning launch, age-mode changes, offline use, process recreation, Android lifecycle events and failure paths. This is source integration work, not permission to start builds, tests, emulator sessions, APK installation or GitHub Actions. Existing Actions runs remain untouched.

## Integration checklist

### 1. Application startup and local catalogue readiness
- [x] Source trace complete: MainActivity checks saved age and applies youth privacy safeguards before composing the app; otherwise the 14+ age gate is shown. First-run onboarding persists preferences and completion only after the safety acknowledgement. The selected Home screen then lazily opens Room; Training and Nutrition seed their respective catalogues when first entered.
- [x] Trace catalogue seeding invocation: exercise catalogue and media seed when Training is first composed; food catalogue seeds when Nutrition is first composed. Both are repeatable upserts/refreshes rather than one global startup seed.
- [x] Exercise catalogue preparation now runs on Dispatchers.IO, propagates cancellation, reports failures and exposes a retry action. Food catalogue seeding already runs on Dispatchers.IO and reports a manual-entry fallback on failure.
- [x] Exercise media assets and all exercise-to-media links are now published in one Room transaction. A missing exercise link throws and rolls back the inserted media set. Added instrumentation coverage for idempotent seeding and transaction rollback; not run.
- [x] Food catalogue refresh and exercise catalogue upsert use Room transactions. These are bundled reference catalogues; no user-edit operation exists for their catalogue rows. User programmes, workout history and diary entries are stored in separate tables and are not targeted by catalogue refresh.
- [x] A failed media publication cannot expose a partial set of approved assets or broken new links. The text exercise catalogue remains available if media preparation fails, and Training presents a retry action.
- [ ] Verify concurrent/repeated seeding and partial-write recovery under runtime conditions; no runtime verification has been run.
- [ ] Confirm the Room v11 schema export is generated and committed during the later controlled verification pass; the missing schema file must not be fabricated.

### 2. Navigation and state lifecycle
- [x] Add a SaveableStateHolder around the six destination screens so Compose saveable state is retained when switching tabs.
- [x] Source audit and targeted hardening: workout set reps/weight and proposed progression load, Progress weight/measurement entry drafts, and Nutrition text-entry/search/portion drafts now use rememberSaveable. This preserves supported draft values across tab switches and eligible activity recreation; complex bitmap/URI/entity selections and transient errors are deliberately not serialized.
- [x] Profile scalar settings, age, notification preferences, and backup progress/status drafts now use rememberSaveable; the restore document URI is intentionally not serialized across recreation because the platform document grant may not survive.
- [x] Extend saveable state to Training programme name/goal/location, exercise search/filter, programme editing ID, selected session ID/history expansion; Nutrition meal confirmation/edit IDs/suggestion expansion. Coach message draft was already saveable.
- [x] Home and Training date refresh loops now run inside lifecycle repeatOnLifecycle(STARTED), so their minute polling pauses in background and restarts on foreground.
- [ ] Complex programme-editor exercise/entity selections and mutable maps/lists remain transient and need a deliberate state-restoration design; do not serialize Room entities or active timers blindly.
- [ ] Verify process recreation, tab switching, background/foreground and duplicate-save/timer behavior on device.
- [x] Workout-duration and rest-timer tickers now run only while the lifecycle is STARTED; both derive elapsed/remaining time from persisted epoch timestamps so background time is accounted for on resume.
- [ ] Verify process recreation and returning from background restore only safe state, never duplicate saves or rest timers.
- [x] Home weekly tracker and dashboard daily counts now observe only minimal local-date/status projections instead of loading full workout-session entities and their names/notes/timestamps.
- [x] Source audit hardened youth data reads: Home uses count-only food totals and minimal workout statuses; Nutrition avoids all-time food/hydration history and hides previous-food reuse; Progress uses an aggregate workout count and disables adult metrics streams; Coach omits youth recovery/nutrition/hydration/routine/work context.
- [x] Source lifecycle audit: dashboard, Training, Nutrition, Progress and Coach Room/StateFlow collectors now use collectAsStateWithLifecycle; Home and Training polling remain inside repeatOnLifecycle(STARTED), while Nutrition/Progress date refresh and Health Connect refresh on resume. This prevents off-screen/background collection from continuing unnecessarily.
- [ ] Runtime-verify lifecycle stop/start, process recreation, returning from background and no duplicate saves/timers on device.
- [x] Saving a Profile age change now notifies the app root; destination state is keyed by the saved age so feature screens are recreated immediately under the new eligibility mode.
- [ ] Verify adult-to-youth and youth-to-adult transitions on device, including retained historical data policy. The latter remains a release blocker and no data is silently deleted.

### 3. Training end-to-end
- [x] Source trace confirms session start creates a unique session row, adds its exercise prescriptions with active-session checks, and cancels a partially created session if an exercise cannot be added. Finish requires a completed set; finish/cancel use conditional atomic status updates.
- [x] Set recording checks that the owning session is still IN_PROGRESS inside a Room transaction, validates the set identity and timestamp, and prevents edits after finish/cancel.
- [ ] Runtime-check programme creation/editing, home/gym rules, day selection, one-set UI, timer, finish/cancel, history and progress summaries together.
- [ ] Confirm multiple programmes and multiple sessions on one date remain independent.
- [ ] Confirm completed-set counts, weekly tracker, achievements and charts agree on the same session status rules.
- [ ] Confirm exercise media missing/unavailable cases retain clear written instructions and never crash the library.

### 4. Nutrition end-to-end
- [x] Source trace confirms food entry add/update share the same validator; updates fail explicitly if the original row disappeared. Photo replacement deletes the old private file only after a successful row update and only when no diary row references it.
- [x] Photo deletion checks remaining references; orphan cleanup uses a grace period and private-directory checks. Photo import/save cleanup handles decode/write failures.
- [ ] Runtime-check catalogue search, manual entry, meal suggestion, recipe confirmation, photo import/classification, editing/deletion, hydration and summaries together, including process interruption during photo/row operations.
- [ ] Confirm photo files are removed only when no longer referenced, and that failed writes do not orphan sensitive files indefinitely.
- [x] Youth Nutrition screen now avoids observing all-time food and hydration histories. The reusable previous-food picker is hidden in youth mode because it could prefill retained adult calorie/macro values into editable fields.
- [ ] Complete the remaining youth journal review across detail, dashboard, search, charts, backup and Coach context; retained-history policy remains a release blocker.
- [x] Nutrition UI and README state that halal-friendly suggestions/reference filters are not halal certification and users must verify meat and packaged ingredients.

### 5. Recovery, Coach and AI boundaries
- [x] Source audit confirms youth Coach context excludes nutrition, hydration, recovery, routine and work-schedule reads; training consistency and active programme context remain available. Youth Training/Nutrition/Progress/Home queries were reviewed and hardened in this phase.
- [x] Recovery readiness and progression are deterministic domain rules; proposals require explicit approval and the repository requires the recovery-concern input.
- [x] CoachConversationService checks the global AI release gate before consent/context/provider work, and GeminiCoachAiProvider independently checks the same gate before network access. A direct-adapter refusal test exists.
- [x] Manifest has no INTERNET permission and Coach remains local-notes-only while AI is disabled. No API key is configured; provider code is unreachable through the current UI.
- [x] Keystore key decryption failure clears the encrypted preference and alias rather than returning a corrupted credential. The clear operation checks preference commit success. Device/Keystore invalidation behavior still needs runtime coverage.

### 6. Notifications and Health Connect
- [ ] Verify reminder settings, Android 13+ permission grant/deny/revoke, app-level notification disable, reboot, clock/time-zone change and under-18 transition.
- [x] Reminder receiver now cancels all alarm chains only when app-level notifications are unavailable; disabling one reminder cancels only that reminder and preserves other enabled schedules.
- [ ] Verify notification alarms are not left running silently after permission loss, reboot and time/time-zone changes on device.
- [ ] Verify Samsung Health-origin step filtering, permission revocation and provider unavailability, and that youth mode does not request Health Connect access.

### 7. Backup, restore and privacy
- [x] Source audit confirms export rejects under-18, missing-age and ineligible profiles in the repository, excludes the separate encrypted credential store, and includes the full local database for eligible adults. The UI warns that this archive is unencrypted and may contain historical diary/Coach data.
- [ ] Runtime-verify export temporary-file cleanup after success, cancellation and failure.
- [ ] Keep restore disabled until the full rollback, interruption, low-storage, process-death and cross-device matrix passes.
- [x] Source policy: when an under-18 profile is edited to age 18+, the Profile screen first keeps adult-only fields masked, then requires an explicit acknowledgement that retained adult-only history may become visible. No history is deleted. The saved age changes only after the user acknowledges and presses Save again.
- [ ] Verify both age-transition directions on device and decide whether a stronger age-assurance process is required before enabling adult features. Self-declared age remains a release blocker.
- [x] Source implementation covers Room personal records in one transaction, private food photos, profile/onboarding preferences, Coach-sharing preferences, encrypted Gemini credential and Keystore alias, scheduled alarms/visible reminder notifications, and app-owned backup/restore temporary files. Bundled catalogues and media metadata are preserved.
- [x] Reset cleanup now reports inaccessible temporary-file roots instead of silently treating them as empty; cleanup operations are retryable after the database transaction has succeeded.
- [x] Reset now propagates coroutine cancellation instead of swallowing it as an ordinary database failure; Profile prevents backup, restore and reset operations from overlapping.
- [ ] Complete the full preference/file inventory and verify reset success, partial failure, retry, relaunch and catalogue preservation on device.

### 8. Accessibility, performance and compatibility
- [x] Source accessibility improvement: custom Canvas charts now expose spoken summaries including record counts, first/latest values and trend direction; the volume chart announces its total. This supplements rather than replaces the visible chart labels and text summaries.
- [ ] Complete TalkBack semantics, large-font reflow, touch-target, contrast, keyboard/switch access and RTL review.
- [x] Source audit confirms food-photo preview/import work and exercise/food catalogue seeding use Dispatchers.IO; Room operations use suspend/Flow APIs. Runtime profiling is still required to catch regressions.
- [x] Project configuration targets Android 9/API 28 minimum and declares compile/target SDK versions; notification permission is requested only on Android 13+ and Health Connect access is permission-gated. Device/provider behavior remains for runtime verification.
- [ ] Check app behavior under low storage, denied permissions, missing providers and interrupted file operations.

## Initial source-review observations

- Catalogue loading is lazy by feature: exercise catalogue and illustration metadata seed on Training composition; food reference data seeds on Nutrition composition. This avoids loading both large catalogues before the user opens those features. Exercise loading now has explicit retry/error UI and runs on IO; food loading already had IO dispatch and a manual-entry fallback. Seed idempotency and partial-write recovery still need runtime verification.
- Home and Training date refresh loops now use `repeatOnLifecycle(STARTED)` so minute polling is suspended while backgrounded and resumes when visible. Nutrition and Progress already refresh their local date on `ON_RESUME`; Samsung Health steps also refresh on resume.
- The six-destination switch now uses `rememberSaveableStateHolder` to preserve saveable screen state while moving between tabs. Workout set reps/weight and proposed load, Progress weight/measurement drafts, Nutrition text-entry/search/portion drafts, and Profile scalar settings/age/notification preferences were moved to `rememberSaveable`. Complex bitmap/URI/entity selections, programme-editor selection collections and transient errors are not serialized; the restore document URI is intentionally transient. The provider key includes saved age; Profile saves notify the app root, which recreates feature screens immediately under the new age eligibility mode. Remaining Profile draft audit and process-death behavior remain unverified.
- Home weekly tracker and the daily dashboard read model subscribe to minimal DAO projections containing only local date and status. They no longer load full workout-session entities and their names, notes and timestamps just to count daily or weekly statuses. Progress uses a SQL aggregate for completed workout count rather than loading all session rows. Youth Home also uses a count-only food-log query; it does not fetch retained calorie/macro values to display a journal-entry count.
- Food catalogue refresh and exercise catalogue upsert are transaction-wrapped reference-data operations. The app exposes no edit controls for those reference rows; personal programmes, workout sessions and diary records are stored separately. Runtime concurrency and interruption checks remain outstanding.
- Exercise media seeding now uses a single transaction for media inserts and exercise links. Missing exercise IDs abort and roll back the operation. A new instrumentation test covers successful repeat seeding and rollback on a missing exercise; it has not been run.
- Youth Nutrition now avoids all-time food and hydration history subscriptions used for routine recognition and previous-food reuse. The previous-food picker is adult-only because it exposes historical macro values for editing; youth mode remains a meal journal.
- Workout set writes and session finish/cancel are guarded by Room transactions/conditional state updates. A partially-created programme session is cancelled if adding a prescribed exercise fails. Food photo updates/deletes use reference counts before deleting files; orphan cleanup is delayed to avoid deleting a just-written photo before its diary row is committed.

- Main navigation is a compact six-destination state switch in `MainActivity`; feature screens are composed directly rather than through a navigation back stack. The integration review must check state retention and process recreation against that architecture.
- The saved under-18 privacy guard runs before the main Compose UI is created, and the entry age gate and Profile save path also invoke it. Profile age is still self-declared and editable; this does not establish age assurance.
- Home now subscribes only to a minimal current-week date/status projection. The daily dashboard repository also uses minimal workout status rows and switches youth food data to a count-only query; adult personal-metric streams are omitted in youth mode.
- The notification permission callback reschedules reminders after a grant. The scheduler checks app-level notification availability and cancels alarms when notifications are unavailable. A receiver edge case was corrected: an individually disabled reminder no longer cancels other enabled reminder schedules; global notification denial still cancels all.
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

This checklist records source-review work only. No build, unit tests, lint, emulator, instrumentation, APK installation or GitHub Actions workflow was run. Existing Actions runs remain untouched. Items requiring runtime/device evidence remain unchecked even where source paths and test coverage have been reviewed. The delete-all workflow, historical-age-transition policy and child-privacy/safeguarding decisions remain explicit pre-release blockers.
