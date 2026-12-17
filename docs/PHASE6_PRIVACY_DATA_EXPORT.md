# Phase 6: privacy and data-export hardening

Date: 17 December 2026

## Scope

This phase takes the next concrete privacy/security item from the app readiness register. It is a source-only review of the under-18 privacy guard, Profile data controls, local reminder scheduling and backup export boundaries. It does not settle the outstanding legal or product retention policy.

## Review findings

- The shared under-18 guard removes adult-only profile context and reminder preferences, clears routine-feedback preferences and AI sharing choices, clears the encrypted Gemini credential, and cancels scheduled and visible reminders.
- Historical weight, measurement, recovery and food records remain in the local Room database. Some are hidden from the under-18 interface, but they are not deleted.
- The current backup archive contains the local database as a whole. Therefore, an under-18 user could previously export historical records that the youth interface intentionally hides.
- The archive is unencrypted. The adult Profile disclosure identifies that it includes the database, diary and coach-note data, food photographs and profile settings, and advises private storage. AI credentials and secrets are excluded.
- Restore remains disabled for every profile pending rollback, interruption and cross-device recovery verification.

## Source change

- Disabled ZIP data-archive export for under-18 profiles.
- Added an explanation in Profile that the archive could disclose historical records hidden in youth mode.
- Adult export remains available with the existing unencrypted-archive warning.
- No historical records are deleted or modified by this change.

## Open decisions and release blockers

1. Decide whether historical adult-only records should be retained, deleted, separately consented to or exported through a filtered archive after a profile changes to under 18.
2. Define user-facing retention periods, deletion controls and what happens on age changes, app reset, uninstall and backup.
3. Complete UK child-privacy, safeguarding, parental involvement/consent and age-assurance review. The age is self-declared and this implementation is not legal compliance.
4. Decide whether a youth-safe export format should exist and what records it may contain.
5. Keep restore disabled until its full failure and recovery matrix is verified.

## Verification status

The change is source-only. No build, unit tests, lint, emulator, instrumentation, APK installation or GitHub Actions workflow was run. Existing Actions runs remain untouched. This is not a verification pass.
