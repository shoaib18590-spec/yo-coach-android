# Yo! Coach UI/UX Design and Implementation Specification

Status: approved visual direction; implementation specification for Trial 2.
Platform: native Android, Kotlin, Jetpack Compose, Material 3, Android 9+.
Scope: reference inventory screens 1–66 and 68–69, 71–78. Screen numbers 67 (Grocery List) and 70 (Challenges) are intentionally retired. The inventory contains 76 active screens.

## 1. Design principles

- Premium, restrained black-and-gold fitness identity. Do not copy Samsung Health's colour palette.
- Use imagery, icons, charts, progress rings and concise labels instead of explanatory paragraphs.
- Gold is the primary brand/action colour, not a colour for every element.
- White/off-white is for primary text; muted grey for supporting text; green for completed/positive states; amber for caution/incomplete; red for missed/error/destructive states.
- Accent colours distinguish feature families sparingly. They must never overpower the black/gold brand.
- Every screen must retain accessible labels, touch targets, contrast, scalable text and meaningful empty/loading/error states.
- Visual redesign must not alter domain rules, calculations, permissions, local-first storage, consent, safety gates or user-approved AI actions.

## 2. Responsive layout and dimensions

Use dp and Compose window constraints, never hard-coded physical pixels.
- Design reference viewport: 393 x 852 dp (portrait handset). Validate compact widths from 320 dp and larger phones/tablets using adaptive layouts.
- Safe content width: fill available width; horizontal page inset 16 dp on compact/standard phones, 24 dp on expanded layouts.
- Top app bar: 56 dp high, plus system status-bar insets. Use a compact title and at most two trailing actions.
- Bottom navigation: 64 dp plus navigation-bar insets; six destinations: Home, Train, Nutrition, Progress, Profile, Coach. Selected item uses a restrained destination accent with a gold indicator; do not make every icon brightly coloured.
- Standard vertical spacing scale: 4, 8, 12, 16, 20, 24, 32 dp. Default card gap 12 dp; section gap 24 dp.
- Card radius 16 dp; modal/sheet radius 24 dp top corners; button radius 12 dp; pill controls fully rounded.
- Card internal padding 16 dp; compact metric card 12 dp.
- Primary button minimum height 52 dp; secondary button 48 dp; icon button hit area at least 48 x 48 dp; all interactive targets at least 48 dp.
- Text fields minimum height 56 dp. Keep labels short; use supporting text only when needed.
- Use LazyColumn/LazyVerticalGrid for long or grid content. Avoid nested vertical scroll containers.
- On wider layouts, constrain reading content to 600 dp and use 2-column grids where appropriate; do not stretch phone-sized cards across a tablet.

## 3. Colour tokens

Create a single source of truth in the Compose theme. Initial token values:
- background = #080808
- surface = #121212
- surfaceElevated = #1B1B1B
- surfaceBorder = #34302A
- brandGold = #D8AD45
- brandGoldBright = #F2CF72
- brandGoldMuted = #8F7130
- textPrimary = #F5F2EA
- textSecondary = #B7B2A7
- textDisabled = #77736B
- success = #36C779
- warning = #E5A93D
- danger = #E05252
- info = #69A9D8

Use gold gradients only for prominent brand surfaces or primary actions, not as a background on every card. Keep most cards flat dark surfaces with a subtle 1 dp border. Never use a glowing border around every component. Status colours must always be paired with an icon or text, not colour alone.

## 4. Typography and visual hierarchy

Use the app's existing font unless a bundled, licensed font is already present. Material typography roles:
- Display/hero metric: 32–40 sp, semibold.
- Screen title: 24 sp, semibold.
- Section title: 18 sp, semibold.
- Card title: 16 sp, medium/semibold.
- Body: 14 sp, normal.
- Supporting label: 12 sp, medium.
- Numeric values use tabular figures where available.
Avoid all-caps paragraphs, long instructions and decorative microtext. Screen title and primary action must be obvious at a glance.

## 5. Reusable component geometry

- MetricTile: icon 20 dp, label 12 sp, value 22–28 sp, optional trend chip; minimum card height 104 dp.
- ProgressRing: 88–112 dp diameter on dashboard, 64–80 dp in compact cards; stroke 8–10 dp; centre value 20–24 sp.
- ProgressBar: 6–8 dp height, rounded ends; always include a textual value or accessible description.
- ExerciseCard: 16:9 or 4:3 illustration area depending on available source image, title, muscle/difficulty chips, one primary action. Never stretch/crop away the movement.
- MealCard: 4:3 food photo, 14–16 sp title, compact calories/macros, tap to view/edit. Label illustrative photos as illustrative where required by asset licence/source.
- ChartCard: title, concise range selector, chart with labelled axes or accessible summary; no decorative chart without meaningful values.
- ListRow: 56–72 dp minimum, 24 dp icon, concise title, optional one-line subtitle, trailing value/chevron.
- PrimaryActionButton: full width where it is the screen's main task; gold fill, dark text, 52 dp high.
- SecondaryActionButton: dark surface, gold outline or gold text, 48 dp high.
- DestructiveAction: red semantic styling and explicit confirmation for irreversible actions.
- Bottom sheets/dialogs: show one clear decision; destructive actions separated from safe actions.

## 6. Image and icon rules

- Prefer supplied, rights-cleared local assets and existing offline illustrations. Do not introduce unlicensed remote imagery.
- Use ContentScale.Crop for food photography only when the dish remains identifiable; use ContentScale.Fit for exercise demonstrations and body diagrams.
- Keep consistent image corner radius (12 dp) and avoid text overlays on busy photographs.
- Use a consistent icon family (Material Symbols already available in project, otherwise existing icon dependency). Do not mix emoji and unrelated icon styles in the UI.
- Provide content descriptions for informative images; mark decorative images as decorative.
- Preserve offline availability for existing bundled food and exercise assets.

## 7. Navigation and interaction rules

- Preserve six existing destinations: Home, Train, Nutrition, Progress, Profile, Coach.
- Navigation must retain state where sensible and use the existing navigation architecture.
- Back behaviour: dismiss modal/sheet first, then return to prior destination/state.
- All controls must have real state-backed behaviour; no decorative/inert buttons.
- Forms validate inline and preserve user input after recoverable errors.
- Loading states use compact skeletons or progress indicators; empty states use a relevant icon/illustration and one useful action; errors explain recovery and offer retry where safe.
- Respect system font scaling, TalkBack semantics, keyboard navigation and system insets.
- Do not request new permissions simply to support a visual element.

## 8. Screen-by-screen layout recipes

These are layout contracts, not permission to fabricate data. Existing domain models and repository state remain the source of truth.

### Core application (1–12)
1 Splash: full black canvas, centred approved Yo! Coach mark, short gold progress indicator; retain supplied splash artwork.
2 Welcome: logo/hero artwork in upper half, concise headline, 2–3 benefit rows, full-width gold Get Started button at bottom.
3 Goal Selection: vertical selectable cards with one icon, short label and selected gold border/check; Next fixed above bottom inset.
4 Home Dashboard: greeting/title; weekly 7-day checklist; two-column metric tiles; today's workout hero card; steps/calories summary; hydration and measurements shortcuts; six-tab bottom nav.
5 Home Stats: compact metric grid for protein/carbs/fats, water, weight and measurements; large values with small labels; tap-through rows.
6 Recovery Check-in: mood/readiness selection row, compact sleep/energy/soreness/stress inputs, one gold Save button; do not infer sleep from Samsung Health.
7 Train Overview: tabs/filters for Programmes, Today and History; active workout hero with exercise thumbnail and Start Workout.
8 Workout Exercise: exercise image occupies upper 35–40% of content; exercise name and target sets/reps; one-set-at-a-time set card with weight/reps inputs and completion state; Next Set action.
9 Rest Timer: large centred countdown ring, remaining time, pause/resume and +15/-15 second controls; accessible timer announcements.
10 Nutrition Overview: calorie ring, macro bars, meal cards and water total; compact Today/Week range control.
11 Food Diary: date selector, meal-group rows with food thumbnails and calorie totals, Add Food primary action.
12 Add Food: search field, recent/favourite/catalogue results, food image where available, portion editor and explicit save action.

### Progress, Profile and Coach (13–24)
13 Progress Overview: hero weight/goal card, progress ring, compact BMI/consistency metrics, trend preview.
14 Weight & Measurements: weight trend chart, range selector, latest measurement list and Add Measurement.
15 Strength Progress: exercise selector, personal-best cards and strength trend chart; values from recorded sessions only.
16 Training Analysis: consistency, weekly volume and muscle-group distribution chart; labels and totals readable.
17 Profile: avatar/profile summary, goal and preference list rows, Edit Profile.
18 Settings & Integrations: grouped settings cards for Health Connect/Samsung Health, account, notifications, appearance, privacy and AI controls.
19 Coach Overview: branded coach illustration, concise explanation and clear Chat, Suggested Topics, Plan and Settings actions.
20 Coach Chat: conversational message list, compact input composer, consent/context indicators; AI calls remain gated by existing consent and paid-use rules.
21 Suggested Topics: 2-column icon tiles for training, nutrition, progress, recovery, goals and hydration.
22 Programmes: active/available/completed tabs, programme cards with split, days and progress, Add Programme.
23 Workout History: chronological session cards with date, workout name, duration and completion; tap for set detail.
24 Nutrition Summary: Today/Week/Month switch, calorie and macro charts, hydration and meal count.

### Onboarding and Settings (25–36)
25 Personal Info: one field group per card; age, height, weight and required profile details; clear units and validation.
26 Goal Selection: same selection-card component as screen 3, with selected state retained.
27 Training Setup: Gym/Home choice cards; equipment choice only where relevant; concise weekly frequency selector.
28 Work Schedule: shift cards and rotating schedule controls; clear time labels and editable days.
29 Integrations: connection status cards, permission explanation and connect/disconnect controls; no false connected state.
30 Onboarding Complete: concise summary checklist, edit links and Start My Journey.
31 Exercise Details: large demonstration image, exercise name, muscle chips, instructions and safety notes; Add to Workout.
32 Measurements: body silhouette/diagram with labelled editable measurement fields; avoid clutter and ensure fields remain accessible.
33 Programme Details: programme hero image, split/day cards, exercise list and Start/Save action.
34 Recovery Preferences: compact recovery metric cards and preferences; no automatic training changes without approval.
35 Notifications: grouped notification toggles with concise descriptions and permission state.
36 App Settings: grouped preferences, storage/privacy, AI, appearance and about rows.

### Additional experiences (37–44)
37 Home Widgets: dashboard widget previews and concise widget toggles.
38 Workout Calendar: month grid with completed/planned/rest states, selected-day detail list and month navigation.
39 Achievements: badge grid with earned/locked states and clear progress; avoid pressure-oriented streak messaging.
40 My Targets: goal cards with current value, target and progress bar; edit target action.
41 Progress Photos: private photo timeline, date labels, add photo and privacy explanation; never imply cloud sync.
42 Workout Complete: celebratory but restrained completion icon, duration, exercise/set totals and volume; Done action.
43 Nutrition Insights: weekly averages, calorie/macros chart and concise observations; show estimates as estimates.
44 Weekly Plan: 7-day overview, planned workouts, recovery and nutrition focus; Review Plan.

### Pop-ups and quick actions (45–52)
45 Rest Timer Popup: compact modal with timer ring and pause/+15/-15 controls.
46 Record Set Popup: one set at a time, weight/reps inputs, validation and Save Set.
47 Add Meal Popup: food image, serving, calories/macros and Add to Diary.
48 Add Water Popup: amount presets and custom amount, Add.
49 Log Weight Popup: current value, unit, optional trend context and Save Weight.
50 Log Measurement Popup: measurement selector, value and unit, Save.
51 Confirm Delete Popup: item-specific warning, Cancel and red Delete; never delete on first tap.
52 Sync Complete Popup: clear success/failure state based on actual Health Connect result; explain last sync and retry.

### Utilities (53–60)
53 Permissions: grouped permission cards, purpose, current status and OS settings action where needed.
54 Data Backup: explain local-first storage and manual export; show last export only if known; no implied automatic cloud backup.
55 Export Data: format/scope selection, privacy warning and share/save result.
56 Reset Options: clearly distinguish resetting a setting from deleting records; confirmation required.
57 Help & Support: searchable help topics and support routes.
58 What's New: versioned release notes, concise feature cards.
59 Rate the App: optional rating prompt; no repeated coercive prompt.
60 Exit/Close Confirmation: only show when a meaningful unsaved action exists; otherwise use normal Android navigation.

### Extended experiences (61–78, with 67 and 70 retired)
61 Exercise Library: search, muscle filters, exercise thumbnail grid/list, detail navigation.
62 Workout Scheduling: calendar/schedule view, drag-free explicit reschedule actions, confirmation and conflict handling.
63 Coach Plan Approval: proposed changes shown as before/after cards, Approve and Reject/Keep Current; no silent plan mutation.
64 Personal Records: automatic records derived from saved workout history, category filters and date.
65 AI Data Sharing: category-level consent toggles, provider state, paid-use controls and a clear explanation of what leaves device.
66 Meal Planner: day/week planner, meal cards and one-tap load to editable diary; no grocery-list feature.
67 RETIRED: Grocery List. Do not implement.
68 Body Composition: only show body-fat/muscle-mass fields when user has entered them or a supported source provides them; no fabricated estimates.
69 Habit Tracker: user-defined habits, weekly completion and gentle trend view.
70 RETIRED: Challenges. Do not implement.
71 Rewards: earned milestones, levels and badges based on real activity; no manipulative scarcity.
72 Progress Photo Comparison: private side-by-side date comparison, fit-to-frame and explicit delete controls.
73 Export & Share: export choices for available records, privacy summary and Android share sheet.
74 Quick Log: unified shortcuts for workout, food, water, weight and measurement.
75 Tips & Guidance: short, contextual, evidence-aware cards with source/limitations where relevant; no medical diagnosis.
76 Workout Interruption: pause/resume/finish-later choices; preserve in-progress set data and timer state.
77 Progression Assistant: next-session suggestion based on actual performance and deterministic progression rules; accept/edit/decline.
78 Weekly Coach Review: weekly training, nutrition and consistency summary; AI-generated commentary only when consented, otherwise deterministic summary; no fabricated metrics.

## 9. Kotlin / Compose implementation contract

- Implement design tokens as typed Kotlin values in the existing theme package; do not scatter raw hex values across screens.
- Build reusable composables for AppScaffold, ScreenHeader, PrimaryButton, SecondaryButton, MetricTile, ProgressRing, ProgressBar, SectionHeader, ExerciseCard, MealCard, StatusChip, EmptyState, ErrorState and LoadingState.
- Keep screen composables presentational. ViewModels expose immutable UiState and accept events; repositories/domain use cases remain responsible for data and calculations.
- Use collectAsStateWithLifecycle for Flow/StateFlow UI state.
- Use rememberSaveable for ephemeral UI state only; persist actual user data through existing repositories/Room.
- Use Navigation Compose destinations already in the project; do not add a second navigation framework.
- Use Material 3 components with custom shapes/colours/typography. Use WindowInsets.safeDrawing and imePadding where appropriate.
- Use ActivityResult APIs or existing permission wrappers for Health Connect and photo selection. Never bypass current permission/consent logic.
- Use Coil only if already in the dependency graph; otherwise use the project's existing image loader. Do not add dependencies without a concrete need.
- Charts must use existing chart implementation/dependency or a small accessible Canvas implementation; chart data comes from domain state.
- Workout set logging, rest timer, meal logging, weight/measurement entry, photo privacy, AI sharing and approvals must call existing domain/repository actions, not duplicate business logic in composables.
- All actions must have loading, success and failure handling. Prevent duplicate submissions while a save is running.
- Add previews for light-independent dark theme states and representative compact/expanded widths.
- Do not remove tests or weaken CI. Do not claim a screen is implemented merely because a preview exists.

## 10. Acceptance criteria

A screen is visually complete only when:
1. It uses shared tokens/components and the correct layout recipe.
2. It renders on 320 dp and 393 dp widths without clipping or horizontal overflow.
3. System bars, gesture navigation, keyboard and font scaling are handled.
4. Loading, empty, error, success and disabled states are designed where applicable.
5. Every visible action works and reflects real state.
6. Existing data, permissions, safety, consent and offline behaviour are preserved.
7. TalkBack labels and minimum touch targets are present.
8. No placeholder, invented metric, fake sync state or unlicensed image is shipped.

## 11. Rollout sequence

1. Establish theme tokens, typography, shapes, spacing and reusable components.
2. Restyle AppScaffold and six-section navigation.
3. Restyle Home, Train and Nutrition using existing state and actions.
4. Restyle Progress, Profile and Coach.
5. Restyle onboarding, settings, dialogs and utilities.
6. Add/complete extended experiences only where underlying domain support exists.
7. Review all 76 inventory entries against implementation; mark each as designed, implemented, integrated and verified separately.
8. Run the existing verification pipeline on the exact final commit before any phone-test APK is declared ready.

This document is a design and engineering contract. It does not itself claim that the UI source code has already been rewritten or verified.


## 12. Product scope clarification: full application expansion

The 76 active screen entries in this document are the intended product scope, not a statement that 76 screens currently exist. The current app has a smaller screen set. This project therefore requires substantial feature development and application expansion, not just a visual refresh.

For every active screen, engineering must:
- Create a real navigation destination or a clearly defined modal/sheet route, with a stable route identifier and correct back-stack behaviour.
- Implement the screen UI and its loading, empty, error, disabled and success states.
- Connect all displayed values to real persisted or derived application state. Never use fake/demo metrics in production.
- Implement every visible interaction, including create, read, update, delete, approval, rejection, filtering, sorting, navigation and export actions where applicable.
- Add or extend domain models, validation rules, use cases, repositories and Room entities/DAOs/migrations where the feature needs new persisted data.
- Reuse existing capabilities where appropriate, without duplicating business rules or breaking current records.
- Add unit and UI/integration coverage appropriate to the feature, including migration and data-retention cases where storage changes.
- Update the screen register with separate statuses: specified, designed, coded, connected to real data, tested and accepted on device. A status in one column must not imply the others.

### Screen expansion delivery rule

Do not stop after the theme, dashboard or six existing navigation destinations have been restyled. The delivery target is the complete active screen inventory: all 76 active entries, with screens 67 and 70 excluded by the user's decision. Build missing destinations and their supporting functionality in dependency-aware phases. Existing six main navigation sections may contain nested destinations, detail screens, dialogs and sheets; they must all be reachable through sensible navigation without overcrowding the bottom bar.

Before implementing each phase, map each screen to its entry point, route, ViewModel/state owner, domain/repository dependencies, persisted data requirements, actions and acceptance checks. Preserve local-first operation, existing workout/nutrition/recovery history, Samsung Health step-only integration, AI consent and paid-use gates, and user approval for coaching changes. Never silently enable cloud sync, paid AI, new permissions or automatic plan changes.

A phase is not complete merely because its composable compiles or a preview renders. It is complete only when the screen is reachable, uses real state, its actions work, data survives the expected lifecycle, errors are handled and acceptance checks pass.
