# Yo! Coach 76-screen delivery register

Audit date: 18 December 2026  
Repository: `shoaib18590-spec/yo-coach-android`  
Audited branch: `work/device-trial-feedback-2026-12-18`  
Audited commit: `4cd4ee02b5c26900d48056fb3dc6eafbf5e03506`  
Authoritative scope: `docs/YO_COACH_UI_UX_DESIGN_SPEC.md`  
Active inventory: 76 screens (numbered 1–66, 68–69, 71–78). Screens 67 Grocery List and 70 Challenges are retired and excluded.

## Status rules

- **Specified:** present in the approved UI/UX specification.
- **Designed:** layout and interaction contract reviewed against the specification.
- **Implemented:** actual screen UI exists, not merely a domain rule or storage class.
- **Connected:** stable navigation, real state, repositories and required actions are wired.
- **Tested:** relevant automated checks ran and passed against the exact commit.
- **Device accepted:** physical-device journey passed at required compact/standard sizes and accessibility settings.

This register is conservative. A repository, domain rule, composable fragment or data-entry form does not make a full screen complete. No screen is marked connected, tested or device accepted by this source audit alone.

## Audit summary

| Measure | Count |
|---|---:|
| Active screens specified | 76 |
| Screens with partial UI and/or supporting implementation evidence | 62 |
| Screens with no sufficient screen-level implementation evidence | 14 |
| Fully implemented, connected and verified | 0 |
| Awaiting screen-level integration verification | 76 |
| Awaiting physical-device acceptance | 76 |

“Partial” means evidence exists somewhere in the current application for part of the journey. It does not mean the screen meets acceptance criteria.

## Screen-by-screen register

| # | Screen | UI evidence | Audit evidence | Navigation | Real state/data | Automated tests | Device acceptance |
|---:|---|---|---|---|---|---|---|
| 1 | Splash | Partial | Startup splash is present and uses bundled artwork. | Not verified | Not verified | Not verified | Not accepted |
| 2 | Welcome | Partial | Onboarding flow exists; no independent route. | Not verified | Not verified | Not verified | Not accepted |
| 3 | Goal Selection | Partial | Goal choices exist within onboarding. | Not verified | Not verified | Not verified | Not accepted |
| 4 | Home Dashboard | Partial | Dashboard reads Room-backed summaries and Health Connect steps. | Not verified | Not verified | Not verified | Not accepted |
| 5 | Home Stats | Missing | No dedicated stats destination found. | Not implemented | Not verified | Not verified | Not accepted |
| 6 | Recovery Check-in | Partial | Recovery card and persistence/repository logic exist. | Not verified | Not verified | Not verified | Not accepted |
| 7 | Train Overview | Partial | Training screen contains programme/workout/history areas. | Not verified | Not verified | Not verified | Not accepted |
| 8 | Workout Exercise | Partial | Active workout and set editor exist inside TrainingScreen. | Not verified | Not verified | Not verified | Not accepted |
| 9 | Rest Timer | Partial | Rest timer dialog exists; independent route absent. | Not verified | Not verified | Not verified | Not accepted |
| 10 | Nutrition Overview | Partial | NutritionScreen exists and reads persisted diary totals. | Not verified | Not verified | Not verified | Not accepted |
| 11 | Food Diary | Partial | Diary/logging functionality exists inside NutritionScreen. | Not verified | Not verified | Not verified | Not accepted |
| 12 | Add Food | Partial | Food search, barcode/photo and logging flows exist. | Not verified | Not verified | Not verified | Not accepted |
| 13 | Progress Overview | Partial | ProgressScreen exists with persisted progress summaries. | Not verified | Not verified | Not verified | Not accepted |
| 14 | Weight & Measurements | Partial | Weight and measurement charts/logging exist. | Not verified | Not verified | Not verified | Not accepted |
| 15 | Strength Progress | Partial | Strength trends derive from saved workout history. | Not verified | Not verified | Not verified | Not accepted |
| 16 | Training Analysis | Partial | Volume/consistency visualisations exist in ProgressScreen. | Not verified | Not verified | Not verified | Not accepted |
| 17 | Profile | Partial | ProfileScreen exists with editable preferences. | Not verified | Not verified | Not verified | Not accepted |
| 18 | Settings & Integrations | Partial | Profile settings and Health Connect/AI controls exist. | Not verified | Not verified | Not verified | Not accepted |
| 19 | Coach Overview | Partial | CoachScreen exists; nested destinations not separated. | Not verified | Not verified | Not verified | Not accepted |
| 20 | Coach Chat | Partial | Local conversation UI/persistence exist; full route acceptance unverified. | Not verified | Not verified | Not verified | Not accepted |
| 21 | Suggested Topics | Missing | No dedicated topic-grid destination found. | Not implemented | Not verified | Not verified | Not accepted |
| 22 | Programmes | Partial | Programme listing and programme operations exist in TrainingScreen. | Not verified | Not verified | Not verified | Not accepted |
| 23 | Workout History | Partial | Workout history and detail UI exist in TrainingScreen. | Not verified | Not verified | Not verified | Not accepted |
| 24 | Nutrition Summary | Partial | Nutrition totals and summary views exist. | Not verified | Not verified | Not verified | Not accepted |
| 25 | Personal Info | Partial | Personal details collected through onboarding/profile forms. | Not verified | Not verified | Not verified | Not accepted |
| 26 | Goal Selection (Onboarding) | Partial | Goal selection is part of existing onboarding. | Not verified | Not verified | Not verified | Not accepted |
| 27 | Training Setup | Partial | Home/gym and training preferences collected in onboarding/profile. | Not verified | Not verified | Not verified | Not accepted |
| 28 | Work Schedule | Partial | Shift/work-context preferences and rules exist; dedicated screen absent. | Not verified | Not verified | Not verified | Not accepted |
| 29 | Integrations | Partial | AI and Health Connect integration controls exist. | Not verified | Not verified | Not verified | Not accepted |
| 30 | Onboarding Complete | Partial | Onboarding completion state exists; distinct completion destination unconfirmed. | Not verified | Not verified | Not verified | Not accepted |
| 31 | Exercise Details | Partial | Exercise catalogue/media and workout cards exist; standalone journey incomplete. | Not verified | Not verified | Not verified | Not accepted |
| 32 | Measurements | Partial | Measurement persistence/entry exist; body diagram absent. | Not verified | Not verified | Not verified | Not accepted |
| 33 | Programme Details | Partial | Programme detail/start flow exists within TrainingScreen. | Not verified | Not verified | Not verified | Not accepted |
| 34 | Recovery Preferences | Partial | Recovery check-in/readiness rules exist; preference screen incomplete. | Not verified | Not verified | Not verified | Not accepted |
| 35 | Notifications | Partial | Reminder preferences and scheduling exist within profile settings. | Not verified | Not verified | Not verified | Not accepted |
| 36 | App Settings | Partial | Settings grouped within ProfileScreen; no separate route. | Not verified | Not verified | Not verified | Not accepted |
| 37 | Home Widgets | Missing | No widget configuration destination found. | Not implemented | Not verified | Not verified | Not accepted |
| 38 | Workout Calendar | Missing | No dedicated workout calendar destination found. | Not implemented | Not verified | Not verified | Not accepted |
| 39 | Achievements | Partial | Achievement rules exist in domain; earned/locked UI not found. | Not verified | Not verified | Not verified | Not accepted |
| 40 | My Targets | Partial | Targets stored/used in dashboard/profile; dedicated screen absent. | Not verified | Not verified | Not verified | Not accepted |
| 41 | Progress Photos | Partial | Private photo storage/persistence exist; timeline UI not found. | Not verified | Not verified | Not verified | Not accepted |
| 42 | Workout Complete | Partial | Workout completion operations exist; standalone summary route unconfirmed. | Not verified | Not verified | Not verified | Not accepted |
| 43 | Nutrition Insights | Partial | Nutrition calculations/weekly summaries exist; dedicated insights absent. | Not verified | Not verified | Not verified | Not accepted |
| 44 | Weekly Plan | Partial | Weekly planned dates/dashboard checklist exist; full weekly plan absent. | Not verified | Not verified | Not verified | Not accepted |
| 45 | Rest Timer Popup | Partial | Rest timer dialog exists within workout flow. | Not verified | Not verified | Not verified | Not accepted |
| 46 | Record Set Popup | Partial | Set editor exists within workout flow. | Not verified | Not verified | Not verified | Not accepted |
| 47 | Add Meal Popup | Partial | Meal/food entry form exists within NutritionScreen. | Not verified | Not verified | Not verified | Not accepted |
| 48 | Add Water Popup | Partial | Hydration logging/persistence exist; popup acceptance unverified. | Not verified | Not verified | Not verified | Not accepted |
| 49 | Log Weight Popup | Partial | Weight logging exists within ProgressScreen. | Not verified | Not verified | Not verified | Not accepted |
| 50 | Log Measurement Popup | Partial | Measurement logging exists within ProgressScreen. | Not verified | Not verified | Not verified | Not accepted |
| 51 | Confirm Delete Popup | Missing | No screen-specific destructive confirmation flow verified. | Not implemented | Not verified | Not verified | Not accepted |
| 52 | Sync Complete Popup | Missing | No dedicated sync-result popup verified. | Not implemented | Not verified | Not verified | Not accepted |
| 53 | Permissions | Partial | Health Connect permission rationale and controls exist. | Not verified | Not verified | Not verified | Not accepted |
| 54 | Data Backup | Partial | Local export/backup infrastructure exists; screen incomplete. | Not verified | Not verified | Not verified | Not accepted |
| 55 | Export Data | Partial | Export functionality exists in data layer; full destination flow unverified. | Not verified | Not verified | Not verified | Not accepted |
| 56 | Reset Options | Partial | Reset repository/controls exist; complete reset screen unverified. | Not verified | Not verified | Not verified | Not accepted |
| 57 | Help & Support | Missing | No dedicated help/support destination found. | Not implemented | Not verified | Not verified | Not accepted |
| 58 | What's New | Missing | No release-notes destination found. | Not implemented | Not verified | Not verified | Not accepted |
| 59 | Rate the App | Missing | No rating destination or prompt found. | Not implemented | Not verified | Not verified | Not accepted |
| 60 | Exit/Close Confirmation | Missing | No unsaved-work exit confirmation flow verified. | Not implemented | Not verified | Not verified | Not accepted |
| 61 | Exercise Library | Partial | Exercise catalogue/search data exist; complete library destination unconfirmed. | Not verified | Not verified | Not verified | Not accepted |
| 62 | Workout Scheduling | Partial | Weekly planned dates exist; calendar/reschedule/conflict flow absent. | Not verified | Not verified | Not verified | Not accepted |
| 63 | Coach Plan Approval | Partial | Load-adjustment approval component and proposal persistence exist. | Not verified | Not verified | Not verified | Not accepted |
| 64 | Personal Records | Partial | Workout history supports performance data; dedicated PR destination absent. | Not verified | Not verified | Not verified | Not accepted |
| 65 | AI Data Sharing | Partial | Category-level sharing preferences/paid-AI controls exist; destination incomplete. | Not verified | Not verified | Not verified | Not accepted |
| 66 | Meal Planner | Missing | No meal-planning destination found. | Not implemented | Not verified | Not verified | Not accepted |
| 68 | Body Composition | Missing | No dedicated body-composition screen found. | Not implemented | Not verified | Not verified | Not accepted |
| 69 | Habit Tracker | Partial | Routine-pattern recognition exists; user-facing habit tracking not found. | Not verified | Not verified | Not verified | Not accepted |
| 71 | Rewards | Partial | Achievement/milestone rules exist; rewards UI not found. | Not verified | Not verified | Not verified | Not accepted |
| 72 | Progress Photo Comparison | Partial | Photo storage exists but comparison UI not found. | Not verified | Not verified | Not verified | Not accepted |
| 73 | Export & Share | Partial | Export infrastructure exists; complete share destination unverified. | Not verified | Not verified | Not verified | Not accepted |
| 74 | Quick Log | Missing | No unified quick-log destination found. | Not implemented | Not verified | Not verified | Not accepted |
| 75 | Tips & Guidance | Missing | No dedicated contextual tips/guidance destination found. | Not implemented | Not verified | Not verified | Not accepted |
| 76 | Workout Interruption | Partial | In-progress workout persistence exists; interruption/resume journey unconfirmed. | Not verified | Not verified | Not verified | Not accepted |
| 77 | Progression Assistant | Partial | Progression rules/engine exist; dedicated assistant UI incomplete. | Not verified | Not verified | Not verified | Not accepted |
| 78 | Weekly Coach Review | Partial | Coach context/summaries exist; weekly review UI not found. | Not verified | Not verified | Not verified | Not accepted |

## Repository and architecture findings

### Confirmed source structure

- 291 tracked files were returned by the recursive Git tree for the audited commit.
- Main UI source is concentrated in `MainActivity.kt`, `TrainingScreen.kt`, `NutritionScreen.kt`, `ProgressScreen.kt`, `ProfileScreen.kt`, and `CoachScreen.kt`, with supporting cards and onboarding components.
- Existing layers include Room entities/DAOs, repositories, domain rules, Health Connect, AI provider routing and consent, backup/export, notification scheduling and test sources.
- Room schema snapshots are present for versions 7, 9, 10 and 11. Database/migration implementation must be reviewed before schema changes.
- The supplied launcher icon is present at `app/src/main/res/mipmap-xxhdpi/ic_launcher.png`; splash artwork is referenced by the startup flow.
- Android configuration uses Kotlin/Compose, Material 3, minSdk 28 (Android 9), compile/target SDK 36 and JDK 17.

### Critical navigation gap

The current `MainActivity.kt` selects one of six root composables with integer state and a `when` expression. Current dependency declarations include lifecycle Compose and Material 3 but do not include Navigation Compose. The approved design specification calls for nested destinations and specifically says to use Navigation Compose already in the project. That assumption is not true in this audited branch. Add Navigation Compose only after confirming a compatible version and migration approach; preserve the six root destinations and current onboarding/age/AI gates.

### Preservation and safety constraints

- Keep all changes on `work/device-trial-feedback-2026-12-18`; do not update `yo-coach-master`.
- Do not replace existing repositories, domain rules, database entities or migrations wholesale.
- Preserve local-first logging, existing records, step-only Health Connect integration, category-level AI consent, paid AI OFF by default, and explicit user approval for plan changes.
- No cloud backup/synchronisation or new permission may be silently enabled.
- Preserve launcher and splash artwork.
- Retired screens 67 and 70 must not be reintroduced.

## Next implementation sequence

1. Introduce route definitions and nested Navigation Compose architecture while retaining the six main sections and all startup gates.
2. Standardise theme tokens and reusable screen components from the existing theme/scaffold.
3. Convert existing six root experiences to route-backed destinations without breaking Room/repository connections.
4. Add missing destinations in dependency-aware groups, mapping each to state owner, repository/domain contract and real user journey before UI coding.
5. Add only persistence/migrations required by real new data features; preserve existing records and schema history.
6. Add automated coverage for navigation, state, validation, persistence and destructive actions.
7. Complete 320 dp/393 dp layout, TalkBack, keyboard/insets and physical-device acceptance.
8. Update this register only with evidence from the exact commit. Never infer a pass from source presence.

## Audit limitations

This was a source-tree and source-file audit through the connected GitHub repository. No local Gradle build, test, emulator session, physical-device run or APK inspection was performed as part of this register creation. Compilation status and runtime behaviour remain unverified. This document is an audit artifact, not a claim of completion or release readiness.
