# Phases 1–4 combined integration verification

## Purpose

Verify the complete Phase 1–4 application as one integrated Android build before Phase 5 begins. This branch is a test and repair checkpoint, not a release branch.

## Included feature areas

1. **Phase 1 – local-first foundations:** Room persistence, profile preferences, nutrition and hydration records, progress measurements, dashboard summaries and navigation.
2. **Phase 2 – training and progress:** multiple active programmes, independent same-day workout sessions, programme editing, set history, exercise catalogue/media, progression rules and shift-aware profile context.
3. **Phase 3 – nutrition workflow:** food catalogue and diary, manual entry/edit/delete, meal estimates and explicit confirmation, optional photographs, hydration logging, date/portion validation and nutrition summaries.
4. **Phase 4 – recovery and habits:** recovery check-ins, freshness filtering, readiness and progression safeguards, shift-aware coaching context, routine recognition and user correction controls.

## Verification sequence

- Run unit tests, lint, debug APK build and Android test APK compilation.
- Run emulator instrumentation tests for database migrations, local persistence, food/photo flows, preferences, navigation and training/recovery flows.
- Review failures in dependency order and fix root causes on this integration branch.
- Repeat the full pipeline after each coherent batch of fixes.
- Do not merge to main or begin Phase 5 until the combined build and critical cross-feature flows are verified.

## Initial issue found

The Phase 4 CI run reached the Android test compilation stage but failed in `NutritionWorkflowUiTest.kt`: `performTextClearance()` returns no chainable interaction, so chaining `performTextInput()` after it caused a Kotlin receiver type error. The test was corrected by making text clearing and text input separate calls on the node.

## Cross-feature checks to explicitly review

- Multiple active programmes remain independent.
- Multiple sessions on one date remain separately stored and counted.
- Session sets and progression evidence stay linked to their originating programme exercise.
- Nutrition diary edits preserve timestamps and provenance; photo references remain valid.
- Water totals include water only, while other drinks remain separately recorded.
- Profile unit preferences are applied consistently to displayed values and workout loads.
- Shift and recovery context influence coaching safely without treating temporary fatigue as poor effort.
- Recovery summaries exclude stale records and private free-text notes.
- Coach sharing permissions remain opt-in and separate from local conversation-note storage.
