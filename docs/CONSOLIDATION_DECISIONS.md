> **Current status (18 Dec 2026):** The source of truth is `yo-coach-master` at baseline `3447b3d1b403152908128f4a71d1479c276e4a46`. Current candidate work is on `pre-ci-readiness`. ZIP export is adult-only and restore is disabled for every profile pending separate approval and full recovery verification. Historical branch names and implementation descriptions below are retained as history, not current state.

# Yo! Coach branch consolidation record

**Status:** In progress. This is an engineering decision log, not a release approval.

## Baseline and working branch

- Baseline: `major/yo-coach-master-2026-12-17`
- Baseline commit: `f70455707e04d51959e5aca6b70ffa88a142f46d`
- Working branch: `work/yo-coach-consolidation-2026-12-17`
- Working branch was created from the baseline. Other branches remain untouched.

A repository-wide inventory found 33 branches. Commit-ahead/behind counts were used only to locate divergent work; they are not treated as measures of feature completeness. Detailed source comparisons focused on the major branch, combined-validation retry, gold design branch, phase-2 integration, offline-data-safety, backup work and the AI consent/safety branches. Remaining branches were compared structurally and by commit/file changes, not all line-by-line.

## Decisions by source branch

### `work/combined-validation-retry`

**Selected improvements:** under-18 privacy guard, guardian-review acknowledgement, youth meal-journal mode, explicit confirmation for estimated meal entries, halal-aware catalogue filtering and relevant tests.

**Not copied wholesale:** this branch has a smaller/older integrated application and its backup restore path is disabled and does not preserve the major branch's progress-photo archive support. Its nutrition screen also removed the existing tap-photo-to-reveal-ingredients interaction; that interaction has been retained in the consolidated version.

### `work/autonomous-engineering-phase2-2026-12-17`

**Selected improvements:** privacy/safeguarding engineering requirements and clearing Credential Manager state on Google sign-out.

**Not copied wholesale:** its Firebase account repository is a different implementation from the major branch's Credential Manager/Firebase integration. The major implementation is retained and extended to use the generated Firebase app resources or protected build values.

The existing `app/google-services.json` in the baseline matches the Yo! Coach Android package and Firebase project. It currently contains no OAuth client entries, so Google Sign-In is not yet verified and still needs a Google OAuth Web client ID.

### `work/yo-coach-gold-category-colours-progress-ring`

The requested category colours and red-to-green progress ring are already present in the major baseline. No replacement was needed.

### `fix/phase5-coach-safety` and `fix/coach-consent-final-gate`

No wholesale replacement was selected. The major baseline has the more complete multi-provider routing and consent-gated flow, including a fresh consent check immediately before provider dispatch and response sanitisation.

### Backup and offline-data-safety branches

No wholesale backup replacement was selected. The major baseline supports both food and progress photographs, manifest and SHA-256 validation, Room migration validation, staged restore and rollback. The consolidated version adds a bounded ZIP entry count while retaining those capabilities.

### AI usage limiter

The retry branch's fixed daily request cap is not imported. It is a single-provider-oriented throttle and would impose a hard usage ceiling on the multi-provider design, including users supplying their own API credentials. Any future quota controls should be provider-aware and explicitly designed.

### Personal-data reset

The retry branch's `PersonalDataResetRepository` is not imported wholesale. The major baseline's `LocalDataWiper` clears the complete local database, preferences, private files and credential material, including progress photographs. The consolidated version also cancels scheduled reminders before wiping preferences.

### Health Connect

The major branch already has the integrated read-only Samsung Health step repository, permission flow and Samsung-origin filtering. The alternative repository was not substituted.

## Consolidation changes

The working branch adds or strengthens:

- Age eligibility and a parent/guardian review acknowledgement for 14–17-year-olds. This is a self-declared acknowledgement, not identity verification or proof of legal compliance.
- Youth-mode suppression of body metrics, calorie/macro targets, work schedule, notifications, Health Connect step display and adult account/backup controls. Backup export and restore now enforce adult eligibility inside their data-layer entry points, not just in the Profile UI.
- No AI provider is available to under-18 profiles. Coach messages are local notes only; all provider selections, credentials and sharing preferences are cleared. Automatic cloud fallback is unavailable.
- Firebase sign-in is adult-only at the sign-in service. When under-18 mode activates, any Firebase session is signed out and Credential Manager state is cleared.
- Youth meal-journal mode without calorie or macro totals.
- Explicit confirmation before saving meal-suggestion estimates.
- Conservative filtering of clearly named pork and alcoholic catalogue items. This does not certify any food as halal; sourcing and ingredients still need checking.
- Reliable photo interaction with a visible clickable placeholder while the photograph loads.
- Bounded backup ZIP entry enumeration, retaining progress-photo backup and restore.
- Credential Manager state clearing on Google sign-out.
- Adaptive Yo! launcher icon recovered from the design branch.
- A release-only external AI gate: release builds keep AI disabled unless the owner explicitly sets `YOCOACH_EXTERNAL_AI_ENABLED` after age-assurance, provider-terms, privacy, semantic response-safety, safeguarding and cost review. OpenAI is the only candidate adult release provider. Gemini Developer API, ML Kit GenAI/Gemini Nano, Groq and OpenRouter are blocked under the current 14+ consumer-app policy; no AI provider is available to under-18 profiles.
- A BuildConfig unit test and corrected Gradle string interpolation after discovering the original helper emitted literal `${escaped}` placeholders for Firebase/OAuth values.
- Direct repository tests for adult-only backup export/restore and UI tests for youth local-only AI controls.
- Automated tests for age eligibility, guardian acknowledgement, youth privacy, food-log confirmation, halal filtering, backup archive limits and release AI gating.

## Verification status

The first CI run on the working branch exposed a compile error: the imported nutrition screen expected a transient `mealEstimateConfirmed` field in `FoodLogDraft`, which the major baseline did not yet define. The field and corresponding validator rule/test have been added without a Room schema migration because the confirmation flag is transient and is not stored in the database entity.

The first post-consolidation run exposed a halal negation test failure and unsupported Compose matchers; the halal rule was corrected and the second run passed all unit tests and lint. That second run then exposed two remaining issues: the new UI tests used unsupported `assertExists` imports, and release lint's `lintVitalAnalyzeRelease` task lacked explicit dependencies on generated AI, exercise and meal-photo assets. The tests now use supported collection-count assertions, and the release lint task is being wired to the generated asset tasks. The emulator was skipped because instrumentation compilation failed. Detailed Gradle outcomes, not masked step conclusions, remain the source of truth.

## Release blockers and unverified work

- Google Sign-In still needs an OAuth Web client ID and a real-device sign-in test.
- Firebase account deletion and deletion of remote user-owned records require implementation and verification before public release.
- UK GDPR, Data Protection Act 2018, Children's Code, privacy notice and health-data declarations require appropriate review. This engineering log and the safeguarding checklist are not legal approval.
- Provider terms, retention, cross-border processing, semantic response-safety, age assurance and cost controls need review before release. External AI remains disabled by default. See `AI_PROVIDER_TERMS_REVIEW.md`.
- CI is being extended to compile unsigned release APK/AAB variants and the release workflow now includes APK and App Bundle signature verification. Neither a successful release build nor a signed artifact has yet been produced.
- Samsung Health permissions and step synchronisation, camera/photo lifecycle, backup/restore, notification behaviour and app persistence still need physical-device acceptance testing.
- The adaptive launcher icon is now present, but visual/accessibility review is still outstanding.
- No claim of Play Store readiness or legal compliance is made.
