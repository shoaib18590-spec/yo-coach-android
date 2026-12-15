# Phase 6 – app assembly and end-to-end experience

Status: preparation only. Do not treat this branch as the Phase 6 implementation or merge it into main.

## Entry gate

Begin implementation when:
- Phase 1–4 unit tests, lint, debug build and Android instrumentation tests pass.
- Phase 5 unit tests, lint, debug build and provider/security tests pass.
- Critical integration defects are fixed or explicitly documented with an agreed test workaround.
- Database migrations are verified from every supported prior schema version.

## Product outcome

Deliver a coherent, installable Yo! Coach Android app with first-run onboarding, profile/goals/preferences, optional supported health and AI connections, a useful dashboard, training, nutrition, progress, recovery, coach and settings experiences. Keep the app local-first and usable without an AI provider.

## Workstreams

1. **App shell and navigation**
   - Single clear app entry point and predictable top-level navigation.
   - Dashboard summaries driven by repositories, not demo constants.
   - Consistent loading, empty, error, permission-denied and offline states.
2. **First-run onboarding**
   - Collect only essential profile and goal information.
   - Explain optional integrations and request Android permissions in context.
   - AI connection is optional; show provider, privacy, model, cost and fallback details before enabling.
   - Never imply a consumer AI subscription automatically grants API access.
3. **Training**
   - Multiple active programmes and independent same-day sessions.
   - Resume in-progress sessions; preserve source programme and exact prescription identity.
   - Completion updates daily activity and progression evidence exactly once.
   - AI training changes remain proposals until explicit user approval.
4. **Nutrition and hydration**
   - Diary add/edit/delete, photo optional, explicit confirmation of estimates.
   - Daily totals and targets calculated deterministically from persisted entries.
   - Water totals exclude non-water drinks.
5. **Recovery, habits and schedule**
   - Freshness-aware check-ins and recurring routine recognition with user correction.
   - Shift work and temporary fatigue remain contextual signals, not automatic evidence of declining fitness.
6. **Progress**
   - Weight and measurement history, workout progression and nutrition trends.
   - Unit preferences applied consistently.
7. **AI coach and integrations**
   - Context is opt-in by category and filtered before every provider request.
   - No free-text food notes, pain notes, photos or profile imagery in coach context by default.
   - No API keys in source control, logs or APK resources.
   - Fallback only for eligible temporary/quota failures; never silently bypass consent, authentication or cost approval.
8. **Release quality**
   - Accessibility, responsive layouts, input validation, safe state restoration and clear destructive-action confirmation.
   - Privacy review for backup, export, analytics and crash reporting.

## Isolated trial-data strategy

Use a developer-only demo build variant or isolated test database. Seed fictional profile data, multiple programmes, separate same-day sessions, set history, food and hydration entries, recovery check-ins, AI conversation examples and progress history. Trial data must never be written into the normal user database or included in AI context outside the demo environment.

Provide deterministic reset/reseed controls available only in the developer build. Test scenarios must be repeatable and must not require manual cleanup of a real user's data.

## End-to-end acceptance scenarios

- Completing a workout updates the correct programme history, activity totals and progression evidence once.
- Completing two workouts from different active programmes on one day preserves both sessions and both programme links.
- Editing or deleting a food entry recalculates nutrition totals and weekly summaries.
- Adding non-water drinks does not inflate water totals.
- Weight and measurement entries update progress history using the selected units.
- Stale recovery records are excluded from current readiness.
- Shift schedule and fatigue context are reflected in coaching without automatic programme changes.
- Revoking coach-sharing consent blocks the next provider request.
- Provider quota/temporary errors may use an approved fallback; auth errors and paid-provider approval gates do not.
- App remains useful offline and with no AI provider connected.
- Process death/backgrounding does not lose an in-progress workout or partially completed onboarding.

## User test and clean release sequence

1. Build and test with isolated trial data.
2. Run automated end-to-end scenarios and inspect failures.
3. Provide an installable test build for the user to test on their Android phone.
4. Fix reported issues and repeat verification.
5. Obtain explicit user confirmation that the test build behaves correctly.
6. Produce a separate clean first-launch release configuration with demo seeding disabled. Do not wipe or mutate the user's real data to remove trial records.
7. Verify fresh install, upgrade path, permissions, no demo history, and no accidental API spend.

## Definition of done

The complete app builds, automated checks pass, critical flows are verified on emulator and user device, privacy/cost gates behave as designed, trial data is isolated, and a clean first-launch build is available for the user's final test.
