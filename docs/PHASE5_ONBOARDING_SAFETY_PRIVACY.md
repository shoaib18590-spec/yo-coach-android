# Phase 5: onboarding, safety and privacy hardening

Date: 17 December 2026

Status: source implementation prepared for consolidated verification. This is not a build or verification report.

## Scope

This source checkpoint takes the next concrete items from the release-preparation register: onboarding completion, safety acknowledgement, age-aware boundaries and privacy/release disclosures. It does not activate AI, enable backup restore, change the minimum age, or perform final verification.

## Completed source review and correction

- Reviewed the first-run onboarding flow and its age-aware guidance.
- Found that the adult-only “Skip for now” action wrote `onboarding_completed=true` and exited directly, bypassing the safety guidance acknowledgement that is mandatory on the normal path.
- Replaced that bypass with “Skip preferences”. It moves directly to the safety-guidance page while leaving optional preferences at their safe defaults.
- The final setup action remains disabled until the user acknowledges the safety guidance.
- Added an adult UI instrumentation test covering the skip-preferences path and its mandatory acknowledgement. Existing youth coverage continues to assert that under-18 users cannot skip setup and must acknowledge guidance.

## Accessibility source-review correction

- Added screen-reader descriptions to each weekly workout day tile. The accessible label now announces the full weekday and its meaning (completed, in progress, missed, upcoming, due today or rest), rather than relying on the abbreviated day and colour/symbol alone.
- The visual traffic-light legend remains visible, so the status is communicated through text as well as colour.
- This is a focused accessibility improvement, not a completed accessibility audit. Touch-target sizing, large-font reflow, contrast measurements, other screen semantics, keyboard/switch access and RTL still need review.

## Notification permission disclosure

- Profile now explains that reminders are optional and that Android 13+ requests notification permission when an enabled reminder is saved.
- The disclosure tells users that permission may be denied or revoked in system settings and that core training and food logging continue to work.
- Added a navigation instrumentation assertion for the disclosure. The test has not been run.

## Safeguards and limitations

- The acknowledgement is a user confirmation, not a medical screening, verified identity, guardian consent or safeguarding assessment.
- Users should seek appropriate professional advice where an injury, health condition, pain or existing clinical advice may affect exercise.
- The 14+ age gate remains self-declared. UK child-privacy, safeguarding, parental involvement/consent, age assurance, retention/deletion and age-appropriate exercise/nutrition review remain release blockers.
- No health or nutrition information is sent to an AI provider. AI remains disabled and no runtime internet permission is present.
- Backup export remains unencrypted and restore remains disabled pending dedicated recovery verification.

## Deferred work

- Full screen-by-screen accessibility review: semantics, touch targets, font scaling, contrast, content descriptions and RTL.
- Complete privacy/data-retention decision, including historical adult records when a profile is changed to under 18.
- End-to-end profile, notification permission and onboarding navigation review.
- Backup export/restore integration and failure-mode verification.
- AI provider terms, adult-only consent, data-processing and cost review. No provider may be enabled before these gates are satisfied.
- Final clean build, unit tests, lint, migration/instrumentation tests, emulator and physical-device verification remain a separate user-authorised phase.

## Verification status

Source and test files were updated. The weekly tracker accessibility change is also source-only and has not been checked with TalkBack or a screen reader. Notification permission disclosure and its navigation assertion were added but not runtime-verified. The added instrumentation test has **not** been run. No build, unit tests, lint, emulator, instrumentation, APK installation or GitHub Actions workflow was run. Existing Actions runs remain untouched. This is not a verification pass.
