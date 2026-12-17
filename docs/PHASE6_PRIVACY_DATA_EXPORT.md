# Phase 6: privacy and data-export hardening

Date: 17 December 2026

Status: source implementation prepared for consolidated verification. This is not a build or verification report.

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

## Additional defence-in-depth changes

- The adult-only export restriction is now enforced inside `BackupExport.export`, not just by disabling the Profile button. The repository rejects under-18, missing-age and otherwise ineligible profiles before creating a database snapshot, and checks again immediately before opening the user-selected destination.
- Added Android instrumentation tests for direct repository calls with an under-18 profile and with no saved age. They are source coverage only and have not been run.
- Reminder scheduling now checks Android's app-level notification availability. If notifications are disabled or permission has been revoked, reminder alarms are cancelled rather than continuing a silent daily alarm loop. When permission is granted through the Profile flow, the existing callback schedules enabled reminders again.
- Existing alarms are also stopped at delivery if notification access is no longer available. This still needs runtime coverage for Android 9–12, Android 13+, app-level notification settings, permission revocation, reboot and time-zone changes.

## Remaining privacy decisions

- Changing a saved under-18 profile to an adult age can make previously retained adult-only history visible again. The age is self-declared and is not verified. Do not treat this as a verified age transition; the product must decide whether to preserve, purge or separately protect historical adult records and how an adult transition is assured.
- No in-app delete-all-data control currently exists. Android uninstall/app-storage clearing removes app-private records, but a user-facing deletion workflow should explicitly account for Room data, food photographs, preferences, reminders, encrypted-key material and temporary backup files.
- No records were deleted as part of this phase.

## Deletion workflow engineering review

A user-facing delete-all-data action is not safe to implement as a blind Room `clearAllTables()` call:

- Room contains both personal records and the bundled exercise/food catalogues. Clearing every table would also remove the catalogue data required for the app to function until both seeders have completed successfully.
- Food photographs are stored separately under app-private files and must be removed only as part of the same confirmed deletion operation. Clearing Room alone would leave those photographs behind.
- Profile preferences, Coach sharing preferences, the Gemini credential store, scheduled alarms and visible reminder notifications are held outside Room and need explicit clearing/cancellation.
- The database provider is process-wide and has a coordinated close/reopen path used by backup/restore. A deletion flow must use that lock and must not reopen a partially cleared database as though deletion succeeded.
- Temporary archive files and app cache also need an explicit inventory. User-selected export destinations are outside app control and cannot be erased by an in-app reset.

Therefore, a complete delete-all workflow remains deferred until a transactional reset design is implemented and instrumented: preserve or deterministically reseed bundled catalogues, delete user-owned rows and photo files, clear all app-owned preferences and credentials, cancel alarms/notifications, and report partial failure honestly. No destructive reset control has been exposed. This is safer than presenting a deletion button that leaves residual personal data or a broken empty catalogue.
