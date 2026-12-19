# Yo! Coach Master Completion Checklist

**Working branch:** `work/device-trial-feedback-2026-12-18`  
**Protected master:** `yo-coach-master` (do not update before acceptance gates pass).  
**Verification policy:** The owner authorised autonomous implementation and a consolidated verification campaign in the Trial 2 mission on 2026-12-18. Run automated gates only after implementation and source/diff review are complete. Do not install on the owner's phone until all mandatory gates pass.

> **Roadmap version notice (19 December 2026):** This checklist contains an earlier phase numbering and must not be used to determine current phase scope. The confirmed ten-phase roadmap and its current phase status are tracked in `docs/MASTER_COMPLETION_ROADMAP_PROGRESS.md`; the current Phase 5 requirements and close-out are in `docs/PHASE5_PROGRESS_HABITS_ACHIEVEMENTS.md`. Do not interpret the legacy “Phase 5: Nutrition” or “Phase 6: Progress” headings below as the current roadmap.

Status key:
- [x] Implemented in code, not yet fully verified.
- [ ] Outstanding implementation, external configuration or verification.

## Phase 1: AI Coach integration

- [x] Integrate the provider-independent AI routing layer.
- [x] Add Gemini, OpenAI, Groq and OpenRouter provider adapters.
- [x] Encrypt provider credentials with Android Keystore-backed encryption.
- [x] Allow users to choose supported providers and enable automatic fallback.
- [x] Fall back when a selected provider reports quota, rate-limit or availability failures.
- [x] Recheck message and category consent immediately before provider requests.
- [x] Cap Coach messages at 4,000 characters before local persistence or provider requests.
- [x] Bound older local conversation history before sharing it with a provider, without rewriting the on-device original.
- [x] Show a user-facing AI accuracy and non-medical-care disclaimer.
- [x] Explain that early patterns need about a week of logs and a steadier picture develops over a month.
- [x] Detect whether Gemini Nano is available on the device.
- [x] Include home/gym training context in Coach context so home suggestions assume bodyweight only.
- [ ] Verify provider endpoints, quota fallback and consent-revocation edge cases in the final test run.
- [ ] Do not claim generic discovery of every AI app installed on Android. Third-party apps need explicit supported APIs or intents; the current design lists supported providers and checks on-device model availability.

## Phase 2: Onboarding and account setup

- [x] Add first-run welcome and profile setup.
- [x] Enforce the minimum eligible age of 14+; ages 14–17 receive youth safeguards, while adult-only BMI guidance and external AI API providers remain restricted to adults.
- [x] Collect height, goals and training preferences.
- [x] Ask whether the user trains at home or in a gym.
- [x] Set a weekly training target during onboarding.
- [x] Add an editable offline-catalogue programme generator for adult frequencies from 1–7 days per week, with gym/home equipment rules and conservative youth safeguards.
- [x] Add basic health screening.
- [x] Make nutrition setup optional.
- [x] Follow onboarding with AI provider setup.
- [x] Integrate Firebase Authentication and Google sign-in client flow; [ ] complete owner-side Google OAuth Web client ID, SHA-1 registration and protected environment configuration before live sign-in verification. No fake sign-in or placeholder credentials.
- [ ] Verify fresh-install, existing-install and age-boundary journeys (13 rejected; 14–17 safeguarded; 18+ adult features).

## Phase 3: Health Connect and Samsung Health

- [x] Integrate Health Connect client 1.1.0 and compile SDK 36.
- [x] Request read-only step access.
- [x] Filter step totals to Samsung Health data origin.
- [x] Do not collect sleep hours or read sleep data.
- [x] Refresh permission state when the app resumes.
- [x] Show step status on Home and Profile.
- [x] Add a Health Connect rationale and privacy-policy link.
- [ ] Verify permission grant, revoke, unavailable-provider and empty-data states.
- [ ] Verify Samsung Health is sharing steps with Health Connect on the Galaxy S23.
- [ ] Complete Play Console health-data declarations before release.

## Phase 4: Training and workout experience

- [x] Keep gym and home programmes independently selectable.
- [x] Default the programme location from onboarding.
- [x] Normalize legacy title-case `Home`/`Gym` values before applying equipment restrictions so home mode cannot accidentally expose gym-only exercises.
- [x] Filter home exercise choices to bodyweight-only movements.
- [x] Prevent starting a home programme that contains equipment-based exercises.
- [x] Pass home/no-equipment context to the AI Coach.
- [x] Show one incomplete set editor at a time.
- [x] Show completed-set summaries without reopening all set editors.
- [x] Show available exercise illustrations directly in the library cards, not only after expanding details.
- [x] Generate editable 1–7-day adult programmes from the published offline exercise catalogue.
- [x] Open a rest-timer dialog after each completed set.
- [x] Expand workout history beyond the initial recent list.
- [x] Add a Monday-to-Sunday dashboard checklist with green, orange and red statuses.
- [x] Add a weekly completion bar based on the user's target days.
- [ ] Verify interrupted sessions, rest-timer resume and programme edits.

## Phase 5: Nutrition and food tracking

- [x] Review existing food diary and manual-entry implementation.
- [x] Retain food catalogue and photo-based local classification.
- [x] Require explicit confirmation before saving meal estimates.
- [x] Keep hydration separate from food entries.
- [x] Retain edit/delete and persistence workflows.
- [x] Add EAN/UPC barcode scanning and exact-code Open Food Facts lookup, with strict per-100 g nutrition validation, editable values and package-label confirmation. Product data is community-sourced, not guaranteed verified.
- [ ] Verify meal estimates, photo import/deletion, hydration, barcode scanning/product lookup and database persistence in the final run.

## Phase 6: Progress and recovery

- [x] Retain weight and body-measurement tracking.
- [x] Add expandable full weight, measurement and strength histories.
- [x] Show training consistency by week, month and year.
- [x] Add optional progress photos stored in app-private storage.
- [x] Unlock and display workout milestone achievements only after the corresponding completed-session count is reached.
- [x] Include progress photos in the local backup format.
- [x] Retain recovery check-ins and shift-aware context.
- [x] Suppress repeat post-workout recovery prompts after a same-day completed check-in; persist the dismissal for the completed session.
- [ ] Verify photo lifecycle, charts, recovery check-ins and period summaries.

## Phase 7: Data safety and restore

- [x] Keep core data local-first.
- [x] Upgrade manual ZIP backup to version 2.
- [x] Include database, profile settings, food photos and progress photos.
- [x] Exclude AI provider credentials and secrets.
- [x] Validate ZIP entries, size limits and SHA-256 checksums.
- [x] Validate/migrate the staged Room database before replacing app data.
- [x] Remap stored photo paths for device-to-device restore.
- [x] Keep rollback copies until the restored database opens successfully.
- [ ] Add an explicit restore confirmation flow if restore is re-enabled; current UI and repository guard keep restore disabled for every profile.
- [ ] Verify export, restore, damaged archive rejection and rollback in the final run.
- [ ] Review whether encrypted backups should replace the current unencrypted ZIP format. The app warns users to store archives privately.

## Brand identity preservation lock (user-approved, do not redesign)

The following existing Yo! Coach identity is a release acceptance requirement. Feature integration, dependency upgrades, manifest/theme changes and resource cleanup must preserve it unless the user explicitly approves a change.

- Preserve the existing launcher icon byte-for-byte: `app/src/main/res/mipmap-xxhdpi/ic_launcher.png` (Git blob SHA-1 `b35c91ef770e99fd26fe90200355fbe8466e6c80`). Do not replace it with a generated or placeholder icon.
- Preserve the premium near-black background/surfaces and signature gold brand accent defined in `ui/theme/Theme.kt`.
- Keep category navigation accents distinct but restrained alongside the signature gold: Dashboard metallic gold `#E0B34F`; Training muted steel blue `#6299BD`; Coach muted violet `#9B82B8`; Nutrition muted green `#6DAA87`; Recovery muted red `#C77B78`; Profile muted teal `#6FA8AC`.
- Preserve the selected splash artwork byte-for-byte. The supplied portrait image `1797527762685.jpg` is WebP-encoded at 864 × 1536; it is bundled unchanged as `app/src/main/res/drawable-nodpi/yo_coach_splash.webp` and displayed on startup without cropping. The app uses a dark native launch theme on Android 9–11 and the matching launcher mark for the Android 12+ system splash.
- The adaptive launcher foreground now uses the same preserved bitmap as `mipmap-xxhdpi/ic_launcher.png`; the monochrome themed-icon layer remains a vector. Confirm launcher icon, startup splash, dark/gold palette and category accents on the installed build.

## Phase 8: Design and polish

- [x] Retain the premium dark theme and gold accent palette.
- [x] Add the Yo! Coach launcher icon and differentiated bottom-tab colours.
- [x] Improve one-set workout interaction and progress-photo presentation.
- [ ] Review every screen for consistent spacing, typography and component states.
- [x] Replace high-saturation navigation accents with a restrained category palette while preserving the premium black/gold identity.
- [ ] Review loading, empty, offline and error states.
- [ ] Review accessibility labels, touch targets and text scaling.
- [ ] Review performance, battery use and photo memory handling.
- [ ] Remove any remaining placeholder or misleading copy.

- [ ] Generate and commit the Room version 13 schema snapshot from the final build tooling; do not hand-author generated schema JSON. The historical version-12 snapshot is also missing and must not be fabricated.

## Phase 9: Full integration and verification

- [x] Keep integration work separate from the verified baseline.
- [x] Keep the integration candidate separate from protected `main`; note that pushes to `integration/**` trigger Android CI.
- [x] Add API 36 SDK installation to the workflow for the eventual run.
- [ ] Complete the feature-by-feature diff review on the Trial 2 branch and preserve all source changes.
- [ ] Run unit tests, lint, debug/release compilation and full emulator instrumentation on the final Trial 2 SHA.
- [ ] Fix failures and rerun affected checks.
- [ ] Complete one final regression run and inspect artifacts.
- [ ] Produce the integrated APK only after verification passes.

## Phase 10: Real-device testing and release

- [ ] Install the integrated build on the Samsung Galaxy S23 after Phase 9 passes.
- [ ] Test onboarding, AI connections, Health Connect, workouts, nutrition, progress photos and recovery. Keep restore disabled for all profiles; test its disabled UI and repository guard. Full restore round-trip testing is a prerequisite to any future re-enablement.
- [ ] Resolve real-device issues.
- [ ] Prepare the release APK and store-ready privacy declarations.

## External dependencies and known limitations

- Google sign-in requires owner-side OAuth Web client ID, SHA-1 registration and protected environment values; Firebase client integration/configuration and owner-scoped Firestore rules are present.
- Under-18 profiles (14–17) are restricted to an explicitly available supported on-device provider; external AI API providers are disabled. Generic discovery/access to arbitrary installed AI apps is not available.
- Gemini Nano support on the Galaxy S23 must be checked on the device rather than assumed. If AICore is unavailable, adult Coach use requires a connected provider and the user's own API key.
- Branded barcode lookups require internet access and a matching Open Food Facts community record. Missing or incomplete nutrition data is never guessed; users can enter package values manually.
- Health Connect permissions must be granted by the user, and Samsung Health must publish step records to Health Connect.
- The current ZIP backup is not encrypted; this is disclosed in the app.
- The privacy policy is a draft and must be reviewed and published before release.


## Companion acceptance documents

- docs/DEVICE_TEST_CHECKLIST.md: real-device acceptance sequence for the Samsung Galaxy S23.
- docs/FINAL_VERIFICATION_PLAN.md: automated verification gates and required artifacts. The owner has authorised the consolidated Trial 2 run after implementation is complete.
