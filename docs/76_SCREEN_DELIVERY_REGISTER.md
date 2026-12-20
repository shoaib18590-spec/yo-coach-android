> **LATEST RUN CHECK — Run 1258 / ID `50652108483`, commit `2ea692113d0cd736bb5e1788d41d69ef79dd9f76`: FAILED.** 250/253 unit tests passed; 3 existing `ProgressRingColorTest` assertions still expected the old HSV red/yellow/green values after the intentional switch to shared semantic status colours. Android lint, debug/instrumentation APK compilation and unsigned release APK/AAB compilation passed. Emulator instrumentation was **skipped by the workflow prerequisite condition because unit tests failed**, so this run provides no new emulator result. The release build itself succeeded. A focused test-only repair now updates the three expected values to the shared design tokens; it is committed in the next audit batch and has not yet been rerun. No workflow has been started after this repair.

---

# Current acceptance status — 20 December 2026

The latest full automated run passed on commit `d13bf2d7e72ffa75d101005e0d1cf0377ae9593d` (Run 1257 / ID `50645209188`): 253 unit tests and 75 selected emulator tests passed; lint had 0 errors; debug/test and unsigned release APK/AAB compilation plus final enforcement passed.

The 76 active entries remain **76 IMPLEMENTED, 0 VERIFIED, 0 PHONE TESTED**. “Implemented” is a source inventory status, not proof of visual, accessibility, end-to-end or physical-device acceptance. The 75 instrumentation tests exercise selected journeys and do not certify all 76 screens. The post-Run-1257 audit repair batch includes new youth-safety gates and visual token alignment; no CI run has been started after those edits, so they remain unverified pending one consolidated final run.

---

## Phase 8 cross-feature reconciliation (19 December 2026)

**Phase 8 status:** COMPLETE — source-level integration close-out only. See docs/PHASE8_FULL_INTEGRATION_PRODUCT_ACCEPTANCE.md.

- The 76 active screen rows in this register were reconciled against the latest working-branch source and the official Phase 8 integration requirements.
- Exact active-entry count: **76** (numbers 1–66, 68–69 and 71–78). All 76 are marked **IMPLEMENTED**; 0 are IN PROGRESS, 0 NOT STARTED, 0 VERIFIED and 0 PHONE TESTED.
- Retired entries #67 Grocery List and #70 Challenges remain retired and are not counted among the 76 active entries.
- Historical implementation notes below are retained as an audit trail. Where an older dated note records an intermediate status, the final screen register table and the current implementation summary below are authoritative.
- The implementation review covered the twelve official Phase 8 connections: Home/Training, Training/Progress, Nutrition/Coach, Hydration/Coach, Health Connect/Home, Profile/privacy, programme lifecycle/history, data deletion, six-tab navigation, visual consistency, app icon/splash and the complete 76-entry register.
- Two resource consistency corrections were made: the JPEG splash asset's filename extension was corrected from .webp to .jpg without changing its resource name or bytes, and the launcher monochrome vector accent was aligned from lime to the approved gold.
- The statuses above remain source implementation classifications only. No entry is promoted to VERIFIED or PHONE TESTED by Phase 8.

---

## Phase 3 Training and Programme Management source close-out (19 December 2026)

This is the latest phase status and supersedes the Phase 2 note below that described Phase 3 as the next phase.

- Phase 3 scope: programme lifecycle management; exercise library; workout start/pause/resume/finish/cancel; one-set-at-a-time logging; rest timer; workout history; strength analysis; deterministic progression proposals with explicit approval; and earned achievements.
- Source review found the scoped capabilities already present across the programme repositories/DAOs, TrainingScreen, workout repositories/DAOs, progression rules/proposal flow, exercise/history screens and navigation.
- The domain workout transition model had omitted the persisted PAUSED state. It now represents IN_PROGRESS → PAUSED/COMPLETED/CANCELLED and PAUSED → IN_PROGRESS/COMPLETED/CANCELLED, with COMPLETED and CANCELLED terminal. Source regression coverage was added.
- A dedicated handover is in [PHASE3_TRAINING_PROGRAMME_MANAGEMENT.md](PHASE3_TRAINING_PROGRAMME_MANAGEMENT.md).
- Phase 3 is **implemented in source, not verified**. No build, compilation, unit test, instrumentation test, lint, emulator session, APK/AAB generation or GitHub Actions workflow was started.
- Do not infer Phase 4 scope from the superseded historical phase labels. Retrieve the latest agreed roadmap before beginning the next phase.

---

## Phase 2 76-screen implementation close-out (19 December 2026)

This is the current source-backed status and supersedes earlier statements below that Phase 2 work is still pending. The implementation pass is closed on the active working branch; this is not a verification or release approval.

- Repository: `shoaib18590-spec/yo-coach-android`
- Branch: `work/device-trial-feedback-2026-12-18`
- Latest implementation snapshot before this documentation close-out: `b8e23e5e653067debdf2b152e9d7f31ca04ac0ae`
- The 76 active screen inventory has source implementations and navigation destinations. The delivery register records **76 IMPLEMENTED, 0 IN PROGRESS, 0 NOT STARTED, 0 VERIFIED and 0 PHONE TESTED**. “Implemented” means source/UI workflow is present; it does not mean tested or accepted.
- Phase 2 implementation work included dashboard/navigation refinements; exercise library/detail loading and approved offline media; Home Stats daily nutrition/hydration; 7/30/90-day Training Analysis; selectable measurement regions with a prefilled entry handoff; workout completion sharing; Coach Plan Approvals/Weekly Review shortcuts; and recovery stress check-in capture.
- Unsaved-edit protection now covers the Train programme builder, Progress weight/measurement and Body Composition forms, Profile and its Personal Info/Goal Selection/Training Setup/Work Schedule/My Targets editors, Nutrition food/quick-meal/hydration forms, Meal Planner and dedicated Log Weight/Log Measurement screens. Root-tab navigation is blocked while one of these editors reports an unresolved draft.
- Current Room source version is **18**, with a contiguous registered migration chain 1→2 through 17→18 and no destructive fallback. The version-18 schema export and missing historical schema exports remain assigned to the separately authorised KSP/schema-evidence stage.
- Intentional/release follow-ups remain visible: backup restore is disabled pending separate recovery verification and approval; the privacy policy still contains controller/contact placeholders; an abruptly terminated active workout may need a user-guided recovery decision; version-specific release notes and store-distributed build acceptance remain.
- **No build, compilation, unit test, instrumentation test, lint, emulator session, APK/AAB generation or GitHub Actions workflow was started.** The user’s instruction to defer verification until implementation is complete was respected. No screen is claimed VERIFIED or PHONE TESTED.
- Next phase: Phase 3, Training and Programme Management. Verification remains a later separately authorised phase.

---

## Phase 1 source stabilisation close-out (19 December 2026)

This is the latest source-backed status for branch `work/device-trial-feedback-2026-12-18`. It supersedes earlier Phase 1 schema counts and starting-commit notes below; older material is retained as historical context.

- Audited starting HEAD: `4bf46167bea9f5e5090cac9d08bb3698d425a871`.
- Current Room database source version after the Phase 2 recovery-check-in expansion: **18**. The explicit registered migration path is contiguous from 1→2 through 17→18 (17 transitions). No destructive fallback is registered. The version-18 schema export has not been generated; it remains assigned to the later authorised KSP/schema-evidence stage.
- Schema exports actually present in `app/schemas/com.yocoach.android.data.local.YoCoachDatabase/`: **7.json, 9.json, 10.json and 11.json**.
- Missing schema exports: **1, 2, 3, 4, 5, 6, 8, 12, 13, 14, 15, 16 and 17**. Repository history lookup for missing 8, 12 and 17 returned no commits containing those paths. No missing snapshot was reconstructed or fabricated.
- `app/build.gradle.kts` configures KSP Room schema output to `app/schemas` and exposes that directory to androidTest assets. Accurate generation requires the matching historical source/toolchain for historical versions, and the current version-17 export requires an authorised Gradle/KSP generation. Both remain outstanding for the later verification phase.
- Migration review: all transitions 1→2 through 16→17 and the registration array were inspected. The chain is complete and ordered. Migration 12→13 nulls legacy `sleepHours` values; the nullable legacy column remains for schema compatibility. Migration 16→17 adds nullable `pausedAtEpochMillis` and non-null `totalPausedDurationMillis` with default 0, preserving existing workout rows.
- Workout lifecycle source repair: finishing a session while paused now has an atomic DAO transition that closes and accumulates the final pause interval. Repository completion validates that the completion instant is not earlier than the pause boundary. Existing active-session completion remains guarded by status and timestamp conditions. A regression test was added to source but was not run.
- Workout pause/resume and duration changes remain uncompiled and untested. A paused session is still resumed through the Train flow before the normal on-screen finish action; the repository now also safely supports completion while paused.
- Navigation review: the six root tabs and nested destination declarations/callbacks were inspected. No unambiguous dead route or missing user entry point was established that justified changing navigation in this foundation pass. Broader Home/dashboard UX work remains Phase 2.
- Persistence review: programme creation and multi-row edits use Room transactions; personal-data database deletion is transactional; workout state changes use conditional SQL updates. Backup restore remains deliberately disabled in source. No broad persistence rewrite was justified.
- Verification status: **no builds, compilation, unit tests, instrumentation tests, lint, emulator sessions, APK/AAB generation or GitHub Actions workflows were started**. Screen register labels remain source-inventory statuses. No screen is verified by this mission or accepted on a physical device.
- The Android CI workflow excludes this exact working branch from push-triggered runs; the release workflow is manual-only. No workflow was dispatched.
- Foundation review covered the Room migration chain and DAO contracts, core entities, persistence repositories, reset/export/restore, AI consent and credential handling, age safeguards, Health Connect, navigation entry points and workflow triggers. This does not replace screen-by-screen acceptance in the register.
- Known follow-up: abrupt process termination or device restart can leave an `IN_PROGRESS` workout with ambiguous elapsed time. The current source handles explicit pause/resume and completion; a future recovery UX should ask the user to resolve interrupted sessions instead of guessing elapsed time.
- Source-stabilisation implementation is **closed**. Missing schema snapshots are assigned to the later authorised KSP/schema-evidence stage; none were fabricated. The 76-screen implementation can proceed, while builds, tests, lint, emulator acceptance and CI remain deferred until separately authorised.

---

 > **Historical Phase 1 note:** At the Phase 1 starting commit `31d402c898b3c7ec6eefa5fe856d3358f96b2c39`, the screen labels were only source-inventory classifications. The current status is recorded in the Phase 2 close-out above: all 76 active screens have source implementations, while verification and phone acceptance remain outstanding. Current Room source version is 18.

# Yo! Coach 76-screen delivery register

> **Current Phase 11 acceptance status (20 December 2026):** the 76 active entries remain implementation classifications only. The first deep audit tranche has corrected date rollover on Home Stats/Recovery Check-in/Workout Scheduling, paused-session status in Workout Scheduling and the weekly tracker hit target. Runs 1129/1130 are pending. No screen is yet promoted to VERIFIED or PHONE TESTED.

Audit date: 20 December 2026 (UTC)
Repository: `shoaib18590-spec/yo-coach-android`
Active branch: `work/phase-11-master-product-audit`
Current source snapshot: `8ccceb1ef2d5a1baea5af6bb87bf306f12357c1b`. The implementation history below is retained as an audit trail; current screen acceptance remains 76 IMPLEMENTED, 0 VERIFIED and 0 PHONE TESTED.
Specification: `docs/YO_COACH_UI_UX_DESIGN_SPEC.md`
Scope: 76 active entries numbered 1–66, 68–69, 71–78. #67 Grocery List and #70 Challenges are retired.

## Status definitions

- **NOT STARTED**: no adequate screen-level UI evidence.
- **IN PROGRESS**: partial UI, embedded flow, or supporting domain/data implementation exists, but the screen does not yet meet the complete specification.
- **IMPLEMENTED**: a real screen/destination and meaningful interactions/data are present. This does not mean the full acceptance criteria or CI verification have passed.
- **VERIFIED**: screen-level acceptance evidence on the exact commit, including relevant automated checks.
- **PHONE TESTED**: manually accepted by the owner on a physical Android device.

No screen is marked VERIFIED or PHONE TESTED in this audit.

## Repository and CI baseline

- The working branch includes the Suggested Topics expansion, Help & Support and Personal Records destinations. The latter derives best recorded load and rep performances from completed Room-backed workout history. Earlier CI baseline remains run #50411758137 on commit `60412996238fa1be521cf5cf77fc112e23faccf7`.
- Its parent is `ea11e2b81754a7be14cb8c5de2d97ef5c2a3edad`, which fixed Compose state/context access in feature screens.
- The working branch is separate from `yo-coach-master`; master currently points to `f6fa713e5ab1afa1c3538c316c8ba3956c3651fd`. No master changes were made.
- The branch includes the Suggested Topics batch and the Help & Support batch. Help & Support adds a searchable, category-filtered FAQ destination, expandable answers, a Home entry point and a dedicated navigation route. The latest Help & Support responsive-layout refinement is commit `3beb6984da6cba8e9a1f76bbb687b638f9933b15`.
- The approved UI/UX spec is 258 lines and defines 76 active screens. It also explicitly clarifies that the 76-screen inventory is intended product scope, not a claim that all screens already exist.
- The source tree contains existing Kotlin/Compose, Material 3, Room entities/DAOs/migrations, repositories, domain rules, Health Connect step integration, AI provider/consent controls, local photo and backup infrastructure, and extensive unit/instrumentation tests.
- `AppNavigation.kt` retains six root tabs and now includes nested destinations for Home Stats, Recovery Check-in, Workout Calendar, Workout History, Exercise Library, parameterised Exercise Details, Help & Support and Personal Records. The feature implementations live in `ui/features/FeatureScreens.kt`.
- Main screen entry points remain in `MainActivity.kt` for Home, Train, Nutrition, Progress, Profile and Coach. Existing onboarding, age eligibility and AI setup gates execute before app navigation.
- No database schema or migration changes are present in the latest navigation commit.

### Existing workflow run #50411758137

Run URL: https://github.com/shoaib18590-spec/yo-coach-android/actions/runs/50411758137
Commit: `60412996238fa1be521cf5cf77fc112e23faccf7` (baseline; no new run has been started)
Result: **FAILED**. No new run was started during this audit.

Verified run outcomes:
- Unit tests: passed.
- Android lint: passed.
- Debug app and instrumentation APK compilation: passed.
- Unsigned release APK and App Bundle compilation: passed.
- Emulator instrumentation: failed, causing the final verification gate to fail.
- Instrumentation executed 59 tests; 2 failed and 57 passed.

The two failures are:
1. `FeatureDestinationNavigationTest.homeShortcutsOpenStatsRecoveryCalendarHistoryAndLibrary`: at test line 27, Compose could not find the `Recovery` text node after the earlier Home Stats navigation sequence. The report surfaces a failed touch injection. This needs investigation as a navigation/test interaction failure; do not dismiss it as a harmless emulator issue without reproducing the sequence.
2. `FeatureDestinationNavigationTest.exerciseLibraryOpensPublishedExerciseDetails`: at test line 49, `How to perform it` was not displayed after opening Machine Chest Press. The implementation contains this section in ExerciseDetailsScreen, so inspect screen visibility/scrolling and test viewport behaviour before changing production content.

The workflow log also records intermittent ADB/emulator-console errors. These may contribute to the first failure, but do not explain away the second assertion failure. The diagnostic artifact is `yo-coach-android-verification-50411758137-1` (artifact ID `17278343226`).

## Screen register

The status describes screen-level implementation evidence, not merely the existence of a related database class or domain rule. Navigation means a distinct reachable destination where the specification calls for one; an embedded flow is explicitly identified.

| # | Screen | Status | UI / navigation / real-data evidence | Tests / outstanding work |
|---:|---|---|---|---|
| 1 | Splash | IMPLEMENTED | Startup splash uses bundled Yo! Coach artwork before app entry. | Splash artwork instrumentation passed in run; owner phone acceptance pending. |
| 2 | Welcome | IMPLEMENTED | Onboarding is the first-run entry flow and now transitions into a dedicated saved-setup summary before app entry. | Complete onboarding journey, back navigation and age/guardian gates still require verification; not phone tested. |
| 3 | Goal Selection | IMPLEMENTED | Onboarding goal selection persists through ProfilePreferences and is shown in the completion summary. | Retention and age-appropriate goal options still require verification; not phone tested. |
| 4 | Home Dashboard | IMPLEMENTED | Main Home screen reads Room-backed dashboard summaries, weekly sessions, preferences and Health Connect steps subject to age/privacy gates. A dedicated Start Training hero now opens Train; the weekly tracker and daily metric cards precede the extended two-column Explore Features grid, while the existing quick navigation test tags remain available. | Dashboard repository integration test passed on the earlier baseline; the latest layout change remains unverified until the authorised verification stage. |
| 5 | Home Stats | IMPLEMENTED | Dedicated route reads saved workout count, today's water volume, food-entry count and adult-only logged energy/macros, plus weight, measurement and strength history from Room-backed repositories. Youth mode hides personal body metrics and nutrition totals. Metric tiles now navigate to their relevant Train, Nutrition, Progress, Measurements and Strength destinations. | Earlier navigation sequence failure remains unverified; current source changes are deferred to the next authorised verification stage. |
| 6 | Recovery Check-in | IMPLEMENTED | Dedicated route with readiness, optional energy, soreness and stress (1–5) inputs, pain/discomfort and optional notes. Values persist locally through RecoveryCheckInRepository; the new optional stress field is migrated non-destructively and included in recent history. Sleep tracking remains disabled. | Persistence and migration regression coverage has been updated but not run; Home shortcut sequence and physical-device acceptance remain outstanding. |
| 7 | Train Overview | IMPLEMENTED | Existing TrainingScreen is the Train root destination. | Training persistence/UI tests exist; complete tab/overview acceptance. |
| 8 | Workout Exercise | IMPLEMENTED | Active Train flow uses the published exercise library, programme prescriptions, exercise detail guidance, saved set history and a one-set-at-a-time sequence. The next set unlocks only after the rest phase; completed sets can be edited. | Verify exercise swaps, programme day progression, under-18 restrictions and full workout lifecycle; not phone tested. |
| 9 | Rest Timer | IMPLEMENTED | Rest timer is a focused in-workout dialog with elapsed-time countdown, pause/resume, ±15-second adjustment and Skip Rest controls. The next set unlocks when the timer completes or the user skips it. | Verify process recreation, timer drift, pause/resume and lifecycle behaviour; not phone tested. |
| 10 | Nutrition Overview | IMPLEMENTED | NutritionScreen is the Nutrition root and uses saved diary totals, daily targets and weekly diary averages. A compact Today/Week selector switches the summary content while retaining the food logging workflow; youth mode remains meal-journal-only. | Added an unexecuted UI test for Today/Week switching. Earlier nutrition tests passed on the baseline; no new test run or phone acceptance is claimed. |
| 11 | Food Diary | IMPLEMENTED | Nutrition provides date-scoped Room-backed food history with manual, catalogue, barcode, photo/recipe and quick-add entries, validated Breakfast/Lunch/Dinner/Snack categories, edit and confirmed delete flows. | Verify diary date boundaries, portion editing, photo cleanup, database failure and age-safe presentation; not phone tested. |
| 12 | Add Food | IMPLEMENTED | Food entry supports manual nutrition values, food catalogue search, barcode scan, photo/recipe suggestions, meal-category selection and a quick-add meal popup through FoodLogRepository validation. | Verify barcode/catalogue/photo permissions, source attribution and invalid portion/nutrition handling; not phone tested. |
| 13 | Progress Overview | IMPLEMENTED | ProgressScreen is the Progress root and progress dashboard, combining saved weight/measurement history, target movement from the earliest saved weigh-in, completed workouts, strength trends, weekly training volume and muscle-group workload. Empty and insufficient-data states explain what records are needed; under-18 body metrics remain hidden. | Source implementation is complete; charts, date boundaries, accessibility and age gates remain for Phase 9/device acceptance. |
| 14 | Weight & Measurements | IMPLEMENTED | Progress shows complete Room-backed weight and circumference history, trends and unit-aware displays; the weight chart has 1M/3M/6M/All date filters with range-specific empty states. Weight and measurement records can be edited in place without changing their original IDs/dates/timestamps; deletion requires confirmation. | Added unexecuted Room regression coverage for edit/delete persistence. Verify range boundaries, unit conversion, confirmation/error states and under-18 restrictions in Phase 9/device acceptance. |
| 15 | Strength Progress | IMPLEMENTED | Dedicated exercise selector, logged best load/reps, session-by-session maximum-load chart and dated set summaries derive only from completed Room workout sets. | Verify trends, unit changes, empty states and chart accessibility; not phone tested. |
| 16 | Training Analysis | IMPLEMENTED | Dedicated rolling 7/30/90-day analysis shows completed sessions, set counts, logged weighted volume for adults, daily chart for 7/30 days, weekly buckets for 90 days and muscle-group set distribution. | Verify aggregation boundaries and chart accessibility; latest range selector remains unverified and not phone tested. |
| 17 | Profile | IMPLEMENTED | ProfileScreen is the Profile root with saved profile preferences. | Preference tests passed; verify full edit/settings grouping. |
| 18 | Settings & Integrations | IMPLEMENTED | Profile now links to dedicated Work Schedule, My Targets, Recovery Preferences, Notifications, AI Data Sharing, Permissions, App Settings, Backup, Export, Reset and Habit destinations. Existing Health Connect and AI provider setup remain in their owning flows. | Verify permission/connect/disconnect states, navigation and age gates; not phone tested. |
| 19 | Coach Overview | IMPLEMENTED | Coach root tab presents provider connections, local context-sharing controls, Suggested Topics and Coach Chat. Added direct Plan Approvals and Weekly Review actions so users can inspect proposed changes and saved progress from the Coach hub. | Verify connection, consent, provider fallback and new navigation states; not phone tested. |
| 20 | Coach Chat | IMPLEMENTED | Dedicated chat destination separates conversation from provider setup, supports topic prefill from Suggested Topics, retains local message history and links back to AI connections/sharing. | Verify provider unavailable, offline, consent revocation, send failure and process recreation; not phone tested. |
| 21 | Suggested Topics | IMPLEMENTED | Dedicated six-tile topic destination is reachable from Coach; selecting a topic opens Coach with an editable draft prompt. No prompt is sent automatically. | Added navigation instrumentation coverage; not run yet. Verify responsive layout, TalkBack and the complete coach journey in the next authorised verification run. |
| 22 | Programmes | IMPLEMENTED | Dedicated Room-backed Programme Management has Active, Available and Completed tabs, exercise/day counts, descriptions, explicit mark-complete confirmation, reactivation and Programme Details navigation. A prominent Create Programme action opens the existing Train programme builder. Completing archives without deleting programme or workout history and is blocked while its workout is active/paused. | Verify migration, state transitions, Train filtering and navigation; new create-programme handoff remains unverified and not phone tested. |
| 23 | Workout History | IMPLEMENTED | Dedicated route; observes saved sessions and exposes per-session exercise/set details. | Persistence tests passed; current feature navigation suite has a failing combined journey. |
| 24 | Nutrition Summary | IMPLEMENTED | Dedicated Today/Week/Month summary aggregates saved food entries, logged days, hydration and adult-only estimated macros/energy with a daily chart and estimated macro-energy share bars. Blank days are explicitly not treated as zero intake. | Verify date boundaries, age gates, estimates and chart accessibility; latest UI changes remain unverified and not phone tested. |
| 25 | Personal Info | IMPLEMENTED | Dedicated screen shows age eligibility as read-only, allows preferred-unit selection and adult height entry with cm/in conversion and validation. Age changes remain in the guarded age-eligibility flow. | Verify profile persistence and unit propagation; not phone tested. |
| 26 | Goal Selection (Onboarding) | IMPLEMENTED | Dedicated goal editor supports multiple age-appropriate goals and saves the canonical goals list plus legacy primary goal for existing Coach/programme consumers. | Verify legacy compatibility, age-specific options and onboarding consistency; not phone tested. |
| 27 | Training Setup | IMPLEMENTED | Dedicated editor saves training location and adult weekly session target; Home explicitly assumes no equipment and selects bodyweight-compatible library options. Under-18 mode omits weekly targets. | Verify programme/library consumption and Home/Gym transitions; not phone tested. |
| 28 | Work Schedule | IMPLEMENTED | Dedicated editor saves work situation, rotating pattern, next shift, shift start/end and preferred training availability locally; disabling work clears stale shift details. | Verify validation and Coach context consumption; not phone tested. |
| 29 | Integrations | IMPLEMENTED | Dedicated integrations destination groups Health Connect step-read access, AI provider connections and a direct link to category-level sharing consent; under-18 mode hides external integrations. | Verify provider discovery, credential removal, permission revocation and Health Connect refresh; not phone tested. |
| 30 | Onboarding Complete | IMPLEMENTED | First-run completion now presents a summary of saved goals, training location, optional weekly target and age-appropriate setup before opening the app. | Verify first-run, under-18 and reset-to-onboarding journeys; not phone tested. |
| 31 | Exercise Details | IMPLEMENTED | Dedicated parameterised route; loads/refreshes the published catalogue on entry, presents approved offline start/end demonstration media where available, overview, ordered technique steps, muscle/equipment/movement metadata, form tips and safety notes, with loading, retry and unavailable states. Add to Workout returns to Train with the exercise preselected and expanded; it does not invent a prescription or create a session. | A previous instrumentation run reported a visibility assertion for “How to perform it”. Source rendering and catalogue initialisation have been strengthened; rerun later to confirm the original failure is resolved. The new add-to-workout handoff is unverified. |
| 32 | Measurements | IMPLEMENTED | Dedicated Measurements destination now includes an accessible labelled body-placement illustration, selectable Chest/Waist/Hips/Arm/Thigh region cards, real saved circumference history by region, unit-aware entry and a prefilled Log Measurement handoff. | Visual placement and accessibility acceptance remain outstanding; new selection/handoff remains unverified and not phone tested. |
| 33 | Programme Details | IMPLEMENTED | Dedicated Room-backed destination groups prescriptions by day and shows sets/reps/rest/notes and adult-only starting loads. It has loading/empty states, return/manage actions and a Start this programme action that opens the selected first day in Train. Completed programmes cannot be started. | Verify start handoff, day selection, age gates and edit navigation; not phone tested. |
| 34 | Recovery Preferences | IMPLEMENTED | Dedicated locally saved controls for readiness prompts, pain/unusual-symptom cautions and recovery suggestions; explicitly does not change programmes automatically. | Verify that the preferences are consumed consistently by reminder and coaching flows; not phone tested. |
| 35 | Notifications | IMPLEMENTED | Dedicated grouped Workout, Nutrition and Recovery reminder controls with editable 24-hour times, Android 13+ notification permission request and local scheduler updates. | Verify scheduled delivery, disabled states and permission denial on physical devices; not phone tested. |
| 36 | App Settings | IMPLEMENTED | Dedicated settings destination provides Metric/Imperial display-unit selection, privacy/storage explanation, app version and Android app-settings shortcut. | Verify unit changes propagate across all screens and physical devices; not phone tested. |
| 37 | Home Widgets | IMPLEMENTED | Five locally saved in-app dashboard card preferences now directly control matching Home cards and refresh when settings change. Explicitly in-app cards, not Android launcher widgets. | UI coverage for disabling a card is authored but unexecuted; verify state retention and Home refresh. Not phone tested. |
| 38 | Workout Calendar | IMPLEMENTED | Dedicated calendar route reads selected-month sessions and the user's persisted planned dates. Each day distinguishes completed, active/paused, planned and unplanned/rest states; selecting a date shows its sessions or planning state and allows adding/removing a plan unless a completed or active session already protects that date. Monthly planned-day totals count saved plan dates directly. | Added an unexecuted UI test for plan/unplan interaction; calendar data/navigation and physical-device acceptance remain outstanding. |
| 39 | Achievements | IMPLEMENTED | Dedicated earned/locked milestone list derives only from the completed-workout count; paused, cancelled and unfinished sessions do not unlock achievements. | Verify milestone boundaries and UI accessibility; not phone tested. |
| 40 | My Targets | IMPLEMENTED | Dedicated editor saves optional weight, weekly workout, calorie and macro targets with unit conversion and range validation. Adult progress cards compare completed workouts with the weekly target and show weight movement from the earliest saved weigh-in toward the target when at least two records exist. Under-18 mode shows activity context only and hides weight/calorie targets. | Verify target propagation into Home, Coach context and unit changes; latest progress cards remain unverified and not phone tested. |
| 41 | Progress Photos | IMPLEMENTED | Dedicated private timeline supports Android photo picking, app-private storage, dated previews, explicit deletion confirmation and age gating. | Verify import lifecycle, rotation, backup/restore and private-file cleanup; not phone tested. |
| 42 | Workout Complete | IMPLEMENTED | Finishing a session opens a celebratory completion summary sourced from the completed Room session and saved exercises/sets: duration, exercise count, completed-set count and logged weighted volume. An explicit Share Summary action opens Android Sharesheet; it is disabled in under-18 mode. | Visual, lifecycle, accessibility and physical-device acceptance remain outstanding; new sharing handoff is unverified. |
| 43 | Nutrition Insights | IMPLEMENTED | Dedicated seven-day insights show actual food-log consistency, recorded-water days, most frequently logged meal category and adult-only estimated totals. Copy distinguishes missing logs from zero intake and avoids diagnosis/restriction advice. | Verify date boundaries, age gates and empty states; not phone tested. |
| 44 | Weekly Plan | IMPLEMENTED | Dedicated seven-day plan combines real workout sessions, local planned workout dates and editable per-day recovery/nutrition focus notes. Plans do not create workout records or change programmes. | Verify date rollover, persistence and Home/Train consistency; not phone tested. |
| 45 | Rest Timer Popup | IMPLEMENTED | Workout rest dialog now has live countdown, pause/resume, +15/-15 second adjustment and skip; deadline-based timing remains accurate when the app backgrounds. | Screen-level accessibility, lifecycle and physical-device acceptance remain outstanding; no verification is claimed. |
| 46 | Record Set Popup | IMPLEMENTED | Every unlocked next set now opens a focused Record Set dialog; completed-set editing uses the same dialog. Reps/load validation, under-18 supervision, save locking, Cancel and one-set-at-a-time progression are retained. | Verify dialog dismissal, duplicate-submit, rest timer handoff and accessibility; not phone tested. |
| 47 | Add Meal Popup | IMPLEMENTED | Nutrition includes a quick-add meal dialog with name, optional portion and optional estimated calories/macros; it writes through FoodLogRepository validation. Under-18 mode records meal name/portion without calorie or macro totals. | Verify quick-add, validation, duplicate prevention and youth-safe display; not phone tested. |
| 48 | Add Water Popup | IMPLEMENTED | Hydration entry opens a focused popup for volume and drink type, validates 1–5,000 ml, saves through the hydration DAO and preserves the daily water summary. | UI coverage updated for popup and delete confirmation; unexecuted and not phone tested. |
| 49 | Log Weight Popup | IMPLEMENTED | Dedicated unit-aware logging destination now opens a focused weight-entry dialog, validates input, writes to Room progress history and protects unsaved drafts with Save/Discard/Cancel on Android Back. | Verify validation, save result, unit changes and dialog dismissal; not phone tested. |
| 50 | Log Measurement Popup | IMPLEMENTED | Dedicated region- and unit-aware measurement destination now opens a focused entry dialog, writes to Room history and protects unsaved drafts with Save/Discard/Cancel on Android Back. | Verify region selection, validation, unit changes and dialog dismissal; not phone tested. |
| 51 | Confirm Delete Popup | IMPLEMENTED | Shared item-specific destructive confirmation is now used for planned meals, food diary entries, hydration entries and progress photos. Cancel preserves the record; delete actions run through their owning repositories/DAOs. | Verify destructive paths, duplicate taps and file cleanup; not phone tested. |
| 52 | Sync Complete Popup | IMPLEMENTED | Manual Health Connect refresh now displays a genuine read-success or read-failure result, last successful read label and retry action. Copy accurately states that the integration reads steps and writes no health records. | Verify granted, denied, unavailable, empty and exception states on device; not phone tested. |
| 53 | Permissions | IMPLEMENTED | Dedicated permissions destination explains Health Connect step-read scope, notification permission status and system photo/document picker access, with an Android app-permissions shortcut and under-18 Health Connect gate. | Verify live permission states and return-from-settings refresh; not phone tested. |
| 54 | Data Backup | IMPLEMENTED | Dedicated manual backup screen creates a transactionally consistent local archive of the database, supported private photos, profile preferences and category-level AI sharing choices. AI credentials are excluded; no automatic cloud backup is enabled. | Restore is intentionally disabled pending separate recovery verification/release approval and is disclosed in the UI. Verify archive creation, photo limits and export compatibility; not phone tested. |
| 55 | Export Data | IMPLEMENTED | Dedicated export destination screen explains archive scope, credentials exclusion and local-only user-selected destination, with asynchronous result/error feedback. | Verify document-provider compatibility and export contents; not phone tested. |
| 56 | Reset Options | IMPLEMENTED | Dedicated destructive reset screen explains scope, requires explicit confirmation, clears Room records including habits/meal plans and local settings, preserves bundled catalogues, and returns the app to onboarding after a complete reset. | Verify partial-cleanup error reporting, photo cleanup and reset-to-first-run lifecycle; not phone tested. |
| 57 | Help & Support | IMPLEMENTED | Dedicated searchable FAQ destination with category filters, expandable answers, empty-search recovery, navigation route and Home entry point. | Source implemented and committed; responsive filter row included. Not verified or phone tested. |
| 58 | What's New | IMPLEMENTED | Offline What's New destination shows the installed app version and source-maintained summaries of recent implemented features without claiming that unverified features are complete. | Version-specific release-note publishing and final content review remain release tasks; not phone tested. |
| 59 | Rate the App | IMPLEMENTED | Optional screen uses Google Play's in-app review flow with a direct Play Store listing/web fallback. It does not repeatedly prompt and does not claim that a review was submitted. | Verify behaviour from an installed Play-distributed build; not phone tested. |
| 60 | Exit/Close Confirmation | IMPLEMENTED | Reusable Save/Discard/Cancel dialog is wired to the Training programme builder, Meal Planner, dedicated Log Weight/Log Measurement screens, Progress inline weight/measurement forms, Body Composition, Profile edits, Personal Info, Goal Selection, Training Setup, Work Schedule and My Targets, the main Nutrition food-entry editor, quick-meal popup and hydration popup. Android Back during an active workout opens interruption choices; save actions lock while pending. Bottom-tab navigation is blocked while Train (including the programme builder), Progress (including log screens and Body Composition), Profile (including Personal Info, Goal Selection, Training Setup, Work Schedule and My Targets) or Nutrition (including Meal Planner) reports an unsaved draft, with a prompt to resolve it before switching. | Verify all dirty-state paths and bottom-tab guard on device; latest editor changes remain unverified and not phone tested. |
| 61 | Exercise Library | IMPLEMENTED | Dedicated route with published catalogue search, muscle/equipment filters, approved offline demonstration thumbnails, descriptive exercise cards and parameterised detail navigation. | Catalogue/media persistence tests passed in the earlier baseline; current UI changes remain unverified until the authorised verification stage. |
| 62 | Workout Scheduling | IMPLEMENTED | Dedicated Train-nested route reads real session dates and stores planned days through the existing local WeeklyWorkoutPlanPreferences. Users can add/remove plans across a 21-day window; completed/in-progress dates are identified and protected from conflicting plan changes; removal requires confirmation. | Responsive, lifecycle and physical-device acceptance remain outstanding. Scheduling is local-only and does not create sessions or modify programmes. |
| 63 | Coach Plan Approval | IMPLEMENTED | Dedicated approval queue displays exercise, current/proposed load and reason; Approve atomically updates the programme only if its current value is unchanged, while Reject leaves the programme untouched. Under-18 mode is blocked. | Verify conflict handling and approval/rejection lifecycle; not phone tested. |
| 64 | Personal Records | IMPLEMENTED | Dedicated Home shortcut and nested Train route. Reads completed-set strength history from the existing Room DAO; derives per-exercise top logged load and top reps, with All/Load/Reps filters and empty/under-18 states. | Source implemented and committed. Uses actual completed workout records and preferred weight units; not verified or phone tested. |
| 65 | AI Data Sharing | IMPLEMENTED | Dedicated consent screen exposes category-level Coach sharing and paid AI opt-in, supports turning all sharing off, and hides external sharing controls in under-18 mode. | Verify default-off, request-time revocation and provider gating; not phone tested. |
| 66 | Meal Planner | IMPLEMENTED | Day-specific meal planning now uses Room with a schema migration, supports meal slots/add/edit/remove/delete confirmation and Android-back draft protection. Existing SharedPreferences plans migrate into Room using idempotent bulk insertion so retries safely ignore duplicate IDs. Per-item Load to diary opens Nutrition with the planned name prefilled; no diary record is created until saved. No grocery list. | Verify legacy migration, prefill and diary save journey; UI coverage is authored but unexecuted. Not phone tested. |
| 68 | Body Composition | IMPLEMENTED | Dedicated age-gated screen accepts manually measured body-fat percentage and muscle-mass values with date/range validation. Values are explicitly user-measured, stored in resettable/exportable profile settings, and never estimated from weight/height/appearance. | Verify entry, backup and under-18 restrictions; not phone tested. |
| 69 | Habit Tracker | IMPLEMENTED | User-defined habits and dated completions are stored in Room; users can add, complete/uncomplete by date and archive habits. Includes migration, reset cleanup and no streak penalties. | Verify migration, date rollover and habit persistence; not phone tested. |
| 71 | Rewards | IMPLEMENTED | Dedicated nested Train destination and Home entry point. Shows earned/locked milestones from the existing completed-workout count and WorkoutAchievementRules; no streak penalties or scarcity mechanics. | Source implemented and committed. Uses real completed session count; not verified or phone tested. |
| 72 | Progress Photo Comparison | IMPLEMENTED | Progress Photos supports selecting up to two private timeline images and displaying them side by side with dates; deletion is confirmed and youth-gated. | Verify image scaling, rotation, lifecycle and accessibility; not phone tested. |
| 73 | Export & Share | IMPLEMENTED | Dedicated export-and-share flow creates the archive only after destination selection, then opens Android's share sheet with a read grant. Privacy copy states included data and excludes AI credentials. | Verify sharing with common document providers/apps and URI permission handling; not phone tested. |
| 74 | Quick Log | IMPLEMENTED | Quick Log now routes workout to Train, food and water directly to their respective Nutrition popups, and weight/measurement to focused Room-backed entry dialogs. No record is created until the user saves. | Verify each handoff, prefill and save result; not phone tested. |
| 75 | Tips & Guidance | IMPLEMENTED | Dedicated general-education library covers Training, Nutrition, Recovery, Hydration and Progress and links directly to NHS physical-activity guidance, the NHS Eatwell Guide and WHO physical-activity guidance. It is non-diagnostic and does not change programmes. | Verify external links, content review and accessibility; not phone tested. |
| 76 | Workout Interruption | IMPLEMENTED | Android Back and Pause & leave open an interruption confirmation. Save and leave persists a distinct PAUSED state; Train lists paused sessions with Resume, Cancel and preserved set history. On a new Android process, an unfinished IN_PROGRESS session is detected and the user is asked to Continue or Pause now, rather than silently assuming the off-screen duration is accurate. No cloud transfer. | Verify process-restart detection, pause/resume, timer handoff and cancel/finish transitions; not phone tested. |
| 77 | Progression Assistant | IMPLEMENTED | Dedicated assistant explains the deterministic progression rules and displays real pending exercise proposals with current/proposed loads and evidence reasons, linking to Train and the explicit Plan Approval queue. Suggestions are not auto-applied. | Verify evidence freshness, proposal conflicts, approval/rejection and youth safeguards; not phone tested. |
| 78 | Weekly Coach Review | IMPLEMENTED | Dedicated factual weekly review reads local training, nutrition, hydration, progress, recovery, work-schedule and routine summaries. It is deterministic by default and blocks adult metrics in under-18 mode. Adults can explicitly open an editable Coach message to discuss the review; the existing Coach-message permission and selected context categories still gate any AI request. | Verify summary freshness, empty states, consent separation and accessibility; new Coach handoff remains unverified and not phone tested. |

## Immediate implementation blockers and next work

1. Investigate the two failing instrumentation tests above. Do not weaken assertions or mark them passed. The first needs a reliable navigation sequence and root cause; the second needs a correct visible/scrollable details experience and a meaningful UI test.
2. Update the navigation delivery register after each batch. The previous register was stamped against an earlier commit and is superseded by this audit.
3. Continue in dependency-aware batches. Current six root destinations must remain, with nested routes added without overcrowding the bottom bar.
4. Preserve Room schema/migration history and existing repositories. Add persistence only where a feature genuinely requires it.
5. Keep all work on this branch. Never force-push, rewrite history, or modify `yo-coach-master`.
6. No new GitHub Actions run was started during the first implementation batch. The owner must authorise the next full verification run.
7. No physical phone test has been performed or claimed in this audit.

## Current screen status after Personal Records batch

- IMPLEMENTED: 20
- IN PROGRESS: 56
- NOT STARTED: 0
- VERIFIED: 0
- PHONE TESTED: 0

These counts cover the 76 active entries only. The IMPLEMENTED entries include Help & Support, Personal Records, Rewards and the completed Rest Timer Popup interaction. Status is source-level only; no new verification evidence is claimed.

### Rewards destination
- Added a dedicated Rewards screen backed by the existing completed-workout count and deterministic `WorkoutAchievementRules`.
- Displays earned and locked milestones, progress to the next milestone and an all-milestones state.
- Registered `rewards` as a nested Train destination and added a Home entry point.
- No new persistence, schema, dependencies, permissions, cloud storage or changes to achievement rules.
- No tests, builds, emulator sessions, GitHub Actions workflows or releases were started.

### Personal Records destination
- Added `PersonalRecordsScreen`, deriving each exercise's highest logged load and highest reps from completed workout strength history.
- Added All, Load and Reps filters, preferred-unit display, latest-record date, completed-session count, empty state and under-18 restriction.
- Registered `personal_records` in the existing Navigation Compose graph; nested route keeps Train selected.
- Added a Home entry point. No schema, migration, dependency, permission or cloud-storage changes.
- No tests, builds, emulator sessions, GitHub Actions workflows or releases were started.

## Implementation batches completed in this update

### Help & Support destination
- Added `ui/features/HelpAndSupportScreen.kt` with searchable help articles, category filters, expandable answers and a recoverable empty state.
- Registered `help_support` in the existing Navigation Compose graph; Profile remains the selected root tab while the nested destination is open.
- Added a Home shortcut so the destination is reachable without changing the six-tab bottom navigation.
- Made the category filter row horizontally scrollable so all categories remain reachable on compact phone widths.
- No Room schema, repository, permission, AI-consent or cloud-storage changes.
- No tests, builds, emulator sessions, GitHub Actions workflows or releases were started. This batch is coded but not verified or phone tested.


### Training foundation continuation (19 December 2026)
- Added a safe Pause & leave interruption confirmation to active workouts. It leaves the existing Room session in progress, clears the selected workout editor and exposes the existing Resume action; completed set data remains in the same session. The user is explicitly told that the session stays on-device.
- Expanded the rest timer popup with a live deadline-based countdown, pause/resume, +15/-15 second adjustment and skip-rest action. Timer ticking remains lifecycle-aware; adjustment and pause controls are local UI state and do not create duplicate workout records.
- Reordered Exercise Details so the actual catalogue instructions appear before secondary overview metadata, improving first-screen visibility for the movement guidance assertion.
- Screen 45 is marked IMPLEMENTED because the popup and meaningful timer interactions now exist. Screen 76 remains IN PROGRESS because the app does not yet persist a distinct paused state or provide the complete finish-later lifecycle.
- Commits: `cdf782f3ef61884b1f7c6b603c220be576c6abe3`, `ff6e9915c890f8d9a5925306f85f0a8e70da264e`, `c0323408d27cbfa5be54ef2950134bcd2dc062f3`.
- No tests, builds, emulator sessions, GitHub Actions workflows, APK/AAB generation or releases were started.


### Workout completion summary continuation (19 December 2026)
- Added a Workout Complete summary after a successful finish. It reads the actual completed session, saved exercise list and completed sets; displays elapsed duration, exercise count, completed set count and logged weighted volume.
- Body-load volume is not shown in under-18 mode. The summary does not fabricate values or add persistence; it uses existing Room-backed session and set records.
- Screen 42 is marked IMPLEMENTED at source level. Acceptance and verification remain outstanding.
- Commit: `f9b70de1caa47371d1499b5afc59f0bf4cf690f7`.
- No tests, builds, emulator sessions, GitHub Actions workflows, APK/AAB generation or releases were started.


### Workout scheduling continuation (19 December 2026)
- Added a dedicated Workout Scheduling destination reachable from the Train tab without changing the six root navigation tabs.
- The screen observes real workout sessions over the next 21 days, displays planned/rest/logged/in-progress states and persists planned dates through the existing local `WeeklyWorkoutPlanPreferences` store.
- Users can add a planned day or explicitly reschedule by removing an existing plan after confirmation. Days with completed or in-progress sessions are protected from conflicting changes.
- No Room schema change, new dependency, permission, AI call or cloud service was added. Screen 62 is marked IMPLEMENTED at source level; verification and device acceptance remain outstanding.
- Commits: `e2b1d421c87f646c805fd00667a904d0eac3be29`, `8b783f97457f68daaa428e121a21fd10ea4080f3`, `6cf7988c23e7ff1cb05dbdd38d1ada35ab9085d8`, `898b2fcc5f786b4c3f665a6a510758695b6cda9f`, `7a2acd5875e0022e0e8e89f635838e1097554b59`.
- No tests, builds, emulator sessions, GitHub Actions workflows, APK/AAB generation or releases were started.

### Record Set submission-safety refinement (19 December 2026)
- Prevented duplicate taps from launching overlapping Room-backed record/update operations for the same set.
- While saving, the reps and load inputs and youth supervision switch are disabled; the action displays “Saving set…” and is disabled until the operation succeeds or fails. Failure restores editing and shows the repository error; success continues the existing one-set-at-a-time flow.
- Screen 46 remains IN PROGRESS: the editor is still embedded in the active workout rather than a dedicated popup, and no verification is claimed.
- Commits: `8ff6f8b6c82e3d73bdbc77686a14757ff84c2dcb`, `8ff0473b1dd12c30ef11a1241a17d9f5e877bd90`.
- No tests, builds, emulator sessions, GitHub Actions workflows, APK/AAB generation or releases were started.

### Programme Details loading-state refinement (19 December 2026)
- Added explicit loading states while the programme record and saved exercise prescriptions are being read from Room, preventing a transient “Programme unavailable” message during initial collection.
- Kept the unavailable, empty-programme and empty-exercise states distinct. No fake data or alternate storage was introduced.
- Commit: `3cb907b3758396ced878f06bc5ba07208ef6c7b9`.
- No tests, builds, emulator sessions, GitHub Actions workflows, APK/AAB generation or releases were started.

### Programme Details destination (19 December 2026)
- Added a dedicated nested Train route for each saved programme, reachable from the programme card without changing the six root tabs.
- The destination reads the selected programme, saved prescriptions and published exercise names from existing Room-backed repositories. It groups exercises by programme day, displays prescription details and notes, hides starting loads for under-18 accounts, and handles a deleted/unavailable programme without fabricating content.
- Added UI-test source coverage to the existing programme-to-workout journey for opening the destination, checking saved prescription content and returning to Train. The test was not executed.
- Screen 33 remains IN PROGRESS because start/edit remain in the Train management flow and the dedicated destination still needs fuller loading/error and save/action acceptance. Screen 22 remains IN PROGRESS because its active/available/completed management views are outstanding.
- Commits: `65175f3d5e9f3caa3b4664c914722d08bb9884e0`, `e4a5794d5a9e127946efe29d0354642acfa5f810`, `9b0ca8630188e78baec778abc4ea8c042a3e51fb`, `b336c9ccd46f51edd57641595bb87e79b9304248`, `1f5106db282f207c94989edab0836b679b43640d`.
- No tests, builds, emulator sessions, GitHub Actions workflows, APK/AAB generation or releases were started.



### Quick Log navigation foundation (19 December 2026)
- Added a dedicated `quick_log` nested destination and a Home entry point without changing the six primary tabs.
- Added five explicit shortcuts for workout, food, water, weight and measurement. They route to the existing Train, Nutrition and Progress destinations and do not create records or bypass the existing save flows.
- Screen 74 remains IN PROGRESS: direct entry-form routing and complete save/error feedback remain outstanding. No fabricated records or new persistence were added.
- No builds, tests, emulator sessions, GitHub Actions workflows, APK/AAB generation or releases were started.

## Explicitly preserved constraints

Native Kotlin/Jetpack Compose/Material 3, minSdk 28 (Android 9), premium black/gold visual identity, restrained accent colours, supplied app artwork, existing onboarding/age gates, Room/local-first records, Health Connect step integration, AI provider architecture and consent gates, paid AI disabled by default, and explicit user approval for programme changes. No cloud sync, sleep tracking, new permissions or retired screens are to be introduced without an explicit product decision.


### Autonomous continuation (19 December 2026)
- Confirmed the live working branch HEAD before editing: `77d12b738831e6b67f2e1ee744541f3919550807`.
- Inspected both workflow definitions. The CI workflow previously included `work/**` in its push branch filters, which would automatically run tests, lint, builds and emulator instrumentation after a working-branch push.
- Changed the CI push filter to retain `work/**` for other working branches while explicitly excluding only `work/device-trial-feedback-2026-12-18`. All other push branch families remain; `workflow_dispatch` remains available for separately authorised verification. The release workflow remains manual-only. No workflow was dispatched or started.
- Added expandable Room-backed programme detail previews in TrainingScreen. Exercise prescriptions are grouped by saved programme day and show the stored sets, rep range, rest, notes and, for adults only, optional starting load. Under-18 mode never displays prescribed starting loads. No new data source, schema, migration, dependency or permission was added.
- Screen 22 and 33 remain IN PROGRESS because full dedicated programme-management/detail destinations and acceptance work remain outstanding.
- Commits: `ad706e848b4ae6b06310da073218c536ecdd640e` (initial CI push trigger safeguard); `abff713bc24d3923e0d6b1f5deb8c4705708ec15` (programme detail previews); `dd25a49c1c1c8bbb6095b1b3ef2ffbf920c7f782` (narrowed CI exclusion to this exact working branch).
- Source and delivery-register review only. No builds, tests, emulator sessions, GitHub Actions runs, APK/AAB generation or releases were started. No screen is newly marked VERIFIED or PHONE TESTED.

- Follow-up correction: the final CI branch filter explicitly excludes only this exact device-trial branch and retains the `work/**` trigger for other branches. Commit: `dd25a49c1c1c8bbb6095b1b3ef2ffbf920c7f782`.


### Nine-screen foundation batch (19 December 2026)
- Confirmed branch HEAD `0520a1cede5d32c19018b34df0eb6c6d4bd5d6ee` before editing and fetched the live source/specification.
- Added nested destinations and Home entry points for Home Widgets, What's New, Rate the App, Meal Planner, Body Composition and Tips & Guidance. Exactly six primary tabs remain.
- Added reusable Confirm Delete, Health Connect Sync Result and Unsaved Work Exit dialog components. Existing delete flows, Health Connect refresh and dirty-form back interception are not yet wired to them.
- Meal Planner supports day/slot add, edit, remove and Room-backed persistence, including migration from legacy preferences. It does not add grocery lists. “Load to today's diary” opens the editable Nutrition diary with the planned meal name prefilled; no diary record is created until the user saves it. An instrumentation regression test covers this handoff.
- Body Composition deliberately shows no fabricated values. The current measurement schema stores centimetre tape measurements and cannot safely represent body-fat percentage or muscle mass.
- Home Widgets are in-app dashboard card preferences only. Android launcher widgets are not implemented, and Home card visibility still needs to consume these preferences.
- What's New uses installed app version and offline source-maintained notes. Rate App opens the Play Store listing with a web fallback. Tips & Guidance is general and non-diagnostic; source links/review metadata remain outstanding.
- All nine screens moved from NOT STARTED to IN PROGRESS. None is marked IMPLEMENTED, VERIFIED or PHONE TESTED.
- Added unexecuted UI test source for new utility destination navigation, meal-plan entry creation/display and optional rating screen. Commit: `eff370ac520459cd7f42d1ae2ad2b5620f30f15f`. Added scroll-to-item behaviour for Home entry points in the new destination UI journeys; commit `58968803c90f07cf3f03474966ffe99a761a336f`.
- Commits: `b8d564075c5ef7a604ab145fecdd54e534392efb` (screen foundations); `7454b65930fdee9cf116cf3e5abb2342fe2ae143` (nested navigation); `b9b22956be865f046a6157f4b1bb04e48313fbfe` (Home entry points); `bdc93edef7bd64848e312ea87b889d854d0ee84e` (unsaved-work confirmation); `eff370ac520459cd7f42d1ae2ad2b5620f30f15f` (unexecuted UI test source); `58968803c90f07cf3f03474966ffe99a761a336f` (scroll-safe test navigation).
- No builds, tests, emulator sessions, GitHub Actions workflows, APK/AAB generation or releases were started.

### Current implementation status (19 December 2026)

- The active screen inventory contains 76 screens: **76 IMPLEMENTED, 0 IN PROGRESS, 0 NOT STARTED, 0 VERIFIED and 0 PHONE TESTED**.
- IMPLEMENTED means the screen's source, data flow and navigation are in place. It does not mean the code has compiled or passed runtime acceptance.
- The implementation now includes Room-backed meal plans and habits, completed-programme lifecycle, paused workout sessions, focused entry dialogs, dedicated Coach overview/chat, nutrition and training analysis, progress/achievement screens, backup/export/reset flows and the remaining utility destinations.
- Manual backup/export is available to eligible adult profiles. Archive restore remains deliberately disabled pending separate recovery verification and release approval. No automatic cloud backup is enabled.
- The working branch remains excluded from automatic push CI and retains manual `workflow_dispatch`. No Gradle build, unit test, instrumentation test, emulator session, GitHub Actions run, APK/AAB build or release has been started against the current HEAD.
- The earlier CI failure at commit `77d12b738831e6b67f2e1ee744541f3919550807` is historical and has not been re-run against the current implementation.


### Workout process-restart recovery refinement (19 December 2026)
- Added a process-start marker and a recovery decision for any persisted IN_PROGRESS workout that began before the current Android process.
- On return after process death, the user is explicitly told that Yo! Coach cannot know exactly how long the app was closed. They can continue with the duration caveat or pause the session immediately; existing completed sets remain untouched.
- The decision is remembered for the lifetime of the current process so ordinary recomposition or returning to Train does not repeatedly prompt.
- The existing saved rest timer remains derived from the completed set timestamp and prescribed rest duration; no additional timer state or schema was fabricated.
- No database migration, new permission, dependency, cloud service, build, test, emulator session or workflow run was added.


### Workout Calendar planning integration (19 December 2026)
- Connected the calendar to the existing local planned-workout date preferences as well as Room-backed workout sessions.
- Calendar cells distinguish completed sessions, active/paused sessions, planned workouts and unplanned rest days, with a textual legend so status is not colour-only.
- Selecting a date shows its saved sessions or its plan/rest state. Users can plan or unplan a day directly; dates with completed, active or paused sessions are protected from conflicting changes.
- No new persistence, schema, migration, permission, dependency or cloud service was added.
- No build, test, lint, emulator session or workflow run was started.


### Home Dashboard hierarchy refinement (19 December 2026)
- Added a prominent Start Training hero that opens the existing Train root destination without changing the six-tab navigation.
- Moved the extended two-column feature shortcut grid below the weekly tracker, daily metrics and coach summary so the Home screen prioritises today's activity rather than a long list of destinations.
- Preserved the existing quick-entry navigation shortcuts and their UI-test tags.
- No data, permission, navigation framework or persistence changes.
- No build, test, lint, emulator session or workflow run was started.


### Home Stats tap-through integration (19 December 2026)
- Connected the Home Stats metric tiles to their owning destinations: completed workouts to Train, water and food to Nutrition, energy to Nutrition Summary, weight to Progress, measurements to Measurements, and strength history to Strength Progress.
- Navigation uses the existing Navigation Compose graph and preserves the six root tabs.
- No new data or persistence was introduced. No verification run was started.


### Nutrition Summary range and macro visualisation (19 December 2026)
- Aligned the range control labels with the screen specification: Today, Week and Month (7-day and 30-day rolling windows).
- Added an estimated macro-energy split for protein, carbohydrate and fat using the standard 4/4/9 kcal-per-gram calculation, with percentage and kcal labels plus visible progress bars.
- Kept the visualisation adult-only alongside the existing age safeguards. No targets are inferred and no missing diary days are treated as zero intake.
- No data model or persistence changes; no verification run started.


### Exercise Details to Train handoff (19 December 2026)
- Added the specified Add to Workout action to the Exercise Details destination.
- The action returns to Train with the selected exercise filtered and its details expanded, ready for the user to add to an active session or programme using the existing prescription controls.
- No sets, reps, rest period, programme prescription or workout session are created automatically.
- Extended the existing navigation handoff with a saved-state exercise identifier; no new route framework or persistence was added.
- No build, test, lint, emulator session or workflow run was started.


### Recovery Check-in stress input (19 December 2026)
- Added optional user-reported stress level (1 low to 5 very high) to the Recovery Check-in screen and persisted record.
- Added Room migration 17→18. Existing recovery rows retain a null stress value; no historical values are invented. The legacy sleep column remains unused and no sleep tracking was added.
- Repository validation accepts only 1–5 or null. The UI disables repeat submissions and editing controls while a save is in progress, then reports success or a recoverable error.
- Recent recovery history and the Home recovery summary include the stress score when one was recorded. The local coach recovery trend can describe repeated high-stress reports as a self-reported context signal.
- Updated migration and persistence test source. No tests/builds/lint/emulator sessions or workflows were run. Version-18 schema snapshot generation remains deferred to the authorised KSP stage.


### My Targets progress view (19 December 2026)
- Added real weekly workout progress from completed Room-backed sessions against the saved weekly target.
- Added weight-target progress from the earliest saved weigh-in to the latest, only when at least two actual weigh-ins and a valid target exist. Progress is clamped and direction-aware; no starting value is invented.
- Under-18 mode continues to hide weight and calorie targets.
- No new persistence or schema changes; no verification run started.


### Progress weight trend range selector (19 December 2026)
- Added 1M, 3M, 6M and All filters to the weight trend using the actual local dates on saved weigh-ins.
- The chart and record count update with the selected range, with distinct empty and insufficient-data messages.
- No changes to weight records, units, targets or age safeguards. No verification run started.


### Progress Overview weight goal indicator (19 December 2026)
- Added an accessible circular progress ring and target summary to Progress when a valid adult weight target and at least two real weigh-ins exist.
- Progress is direction-aware and based on the earliest and latest saved records; it is clamped and never displays a fabricated starting point. When evidence is insufficient, the screen explains how to establish a baseline.
- Under-18 mode remains unchanged and does not display body-weight progress.
- No data model or persistence changes; no verification run started.


### Weekly Coach Review to consent-gated chat (19 December 2026)
- Added an explicit Discuss this review with Coach action when a local weekly review is available.
- It opens an editable Coach message; it does not send the review or invoke an AI provider automatically. The existing Coach-message permission, category-level context sharing and provider/paid-use gates remain authoritative at send time.
- Deterministic weekly review remains the default, with under-18 restrictions unchanged.
- No new data export, permission, persistence or AI provider path was added. No verification run started.


### Programmes create action (19 December 2026)
- Added a prominent Create Programme action to the Programmes destination.
- It opens the existing Train programme builder, reusing the current validation and Room-backed creation workflow rather than duplicating programme creation logic.
- No schema or persistence changes; no verification run started.


### Nutrition Overview Today/Week selector (19 December 2026)
- Added a compact Today/Week range control to the Nutrition overview.
- Today shows daily diary totals and user-defined targets; Week shows the seven-day summary. The add-food, quick-meal and hydration workflows remain available in either view.
- Under-18 mode continues to show meal-journal consistency without calorie or macro totals.
- No persistence changes; no verification run started.


### Profile and Nutrition unsaved-exit protection (19 December 2026)
- Profile now tracks unsaved edits across its fields. Android Back offers Save, Discard or Cancel; Save runs the existing validation and persistence flow, while Discard restores the last persisted values before returning Home.
- Nutrition now protects the main food-entry editor, including planned-meal prefill, edits, catalogue/barcode selections and photo-backed drafts. Save uses the existing FoodLogRepository path; Discard clears the draft and releases unreferenced photo files; Cancel returns to editing.
- Quick-meal and hydration popups now use the same Save/Discard/Cancel pattern. Saving uses the existing FoodLogRepository and hydration DAO paths; discarding resets the popup draft; Cancel reopens it for editing.
- Bottom-tab navigation interception remains on the source-review list.
- No new persistence or schema changes; no build, test, lint, emulator session or workflow run was started.


### Quick-meal and hydration popup draft protection (19 December 2026)
- Added explicit unsaved-draft handling to the quick-meal and hydration dialogs. Android Back or Cancel prompts before losing entered values.
- Save reuses the existing validated repository/DAO paths and retains the draft if validation or persistence fails. Discard resets the popup fields; Cancel returns to the popup.
- The main Nutrition BackHandler yields to nested popup confirmations and in-progress saves to avoid stacking competing exit dialogs.
- No new persistence or schema changes; no build, test, lint, emulator session or workflow run was started.


### Coach Overview plan and review shortcuts (19 December 2026)
- Added Plan Approvals and Weekly Review actions to the Coach overview alongside Suggested Topics and Coach Chat.
- Both actions navigate to their existing dedicated destinations; no approval or AI action is performed automatically.
- Provider connections and sharing controls remain on the Coach overview and continue to use existing consent gates.
- No new data or persistence; no verification run started.


### Training Analysis range selector (19 December 2026)
- Replaced the fixed 28-day window with 7-, 30- and 90-day rolling ranges.
- Session counts, completed sets, weighted volume and muscle-group workload follow the selected range. The chart uses daily bars for 7/30 days and weekly buckets for the 90-day view to keep the visual legible.
- Under-18 weighted-volume restrictions remain in place.
- No data model changes; no verification run started.


### Dirty-editor bottom-tab guard (19 December 2026)
- Profile, My Targets, Progress, Log Weight, Log Measurement, Nutrition and Meal Planner now report unsaved state to the root navigation host.
- The six-tab bar blocks a root-tab change while either editor reports a dirty draft and displays a clear prompt to save or discard in the current editor first.
- The guard covers the main food form, quick-meal and hydration popups, and Profile form edits. The existing local Save/Discard/Cancel dialogs remain responsible for resolving the draft.
- No persistence changes; no build, test, lint, emulator session or workflow run was started.


### Workout Complete celebration and share action (19 December 2026)
- Added a clear completion treatment and a Share Summary action to the workout completion dialog.
- Sharing is user-initiated through Android Sharesheet and contains only the session name, duration, exercise count, completed sets and (adult mode only) logged weighted volume and exercise set summaries.
- The action does not upload anything itself. Under-18 mode keeps sharing disabled.
- No new permissions or persistence; no verification run started.


### Measurements region selection handoff (19 December 2026)
- Made each supported measurement region selectable in the Measurements screen, with a visible selected state.
- Add Measurement now opens the existing entry screen with the selected body region prefilled, while retaining the option to change it before saving.
- Under-18 mode remains unavailable; no image-derived or inferred measurements are introduced.
- No schema or persistence changes; no verification run started.


### Progress inline entry unsaved-exit protection (19 December 2026)
- Progress now detects unsaved weight and measurement values/notes, offers Save/Discard/Cancel on Android Back and supports saving either or both drafts through the existing Room DAOs.
- Validation is completed before writes; on failure the draft is retained. Discard clears both forms and returns to Home.
- Progress reports dirty state to the navigation host, so bottom-tab changes are blocked until the draft is resolved.
- No schema changes; no build, test, lint, emulator session or workflow run was started.


### Nested editor bottom-tab state reporting (19 December 2026)
- The navigation guard now tracks each nested editor independently so a clean screen cannot clear a dirty editor's state during a route transition.
- Meal Planner reports into the Nutrition tab guard; My Targets reports into the Profile guard; Log Weight and Log Measurement report into the Progress guard.
- Root tab changes remain blocked until the active editor's own Save/Discard/Cancel flow resolves its draft.
- No schema changes; no verification run started.


### Body Composition unsaved-exit protection (19 December 2026)
- Body Composition now uses saveable form state and reports unsaved measured values to the Progress navigation guard.
- Android Back offers Save/Discard/Cancel. Save retains the existing validation and local ProfilePreferences persistence; Discard restores the last saved measurements and returns to Progress.
- Under-18 mode remains read-only/unavailable and does not trigger the dirty guard.
- No schema changes; no verification run started.


### Profile sub-editor dirty-state protection (19 December 2026)
- Personal Info, Goal Selection, Training Setup and Work Schedule now use saveable form state and the shared Save/Discard/Cancel exit guard.
- Each sub-editor reports its dirty state to the Profile tab guard. Save persists through the existing ProfilePreferences path; Discard reloads the persisted values and returns to Profile.
- Age eligibility and youth-safe restrictions remain unchanged.
- No schema changes; no verification run started.


### Training programme builder unsaved-exit protection (19 December 2026)
- Train now reports an unfinished programme create/edit draft to the navigation host. The bottom-tab bar blocks leaving Train while a programme draft is unresolved.
- Android Back opens Save/Discard/Cancel. Save reuses the existing programme repository create/update path; Discard clears the draft and returns Home; Cancel keeps editing.
- Editing an existing programme is treated as a draft until saved or cancelled. A new programme draft is detected from its name, selected exercises or changed goal.
- No schema changes; no verification run started.


### Target weight validation alignment (19 December 2026)
- My Targets now validates weight entry against the same supported metric/imperial limits as Profile: 20–500 kg or 44–1,102 lb.
- This prevents accepting a displayed target that would later be excluded from the saved kilogram-based progress calculation.
- No persistence or schema changes; no verification run started.


## Phase 11 acceptance reconciliation — Run 1238 (20 December 2026)

The latest verified baseline at this audit point is commit `c70c9b6ef63939512b41be4e09931334b84b06e8` on `work/phase-11-master-product-audit`, verified by successful GitHub Actions Run 1238 (ID `50641165964`). The run passed 252 unit tests, 75 emulator instrumentation tests, Android lint (0 errors, 47 warnings, 11 hints), debug/instrumentation compilation and unsigned release APK/AAB compilation.

**Screen status remains unchanged:** 76 active screens IMPLEMENTED, 0 VERIFIED, 0 PHONE TESTED. The automated suite covers selected persistence, navigation, feature and safety journeys; it does not establish independent screen-by-screen visual/functional acceptance for all 76 entries. No screen is promoted by this CI run alone. Galaxy S23 physical acceptance remains outstanding.

The register's earlier source snapshot identifiers and historical notes are retained as audit history. The exact Run 1238 SHA above is the current automated verification baseline, not a new product completion checkpoint.
