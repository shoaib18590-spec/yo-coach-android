# Yo! Coach release readiness

This file is the working gate for the next full validation run.

**Rule:** do not trigger another CI/test run until every code-fix item below is implemented and reviewed. The baseline run `50087795513` has completed and failed only in emulator instrumentation; do not treat its result as validation of later commits.

## Corrections implemented on the validation branch

- Backup manifests now derive `restoreSupported` from the actual restore release gate.
- The saved physique goal informs workout coaching when the primary training goal is general or unset. A specific training goal takes priority.
- Youth profiles are reset to a youth-appropriate goal; adult body targets and work context are excluded from youth coach context.
- AI provider calls fail closed unless adult eligibility and a local usage allowance are explicitly confirmed. Youth resistance loads require an explicit qualified-adult approval in both UI and repository validation.
- Adult Coach settings now support encrypted Gemini key setup, explicit sharing categories and a connected conversation service behind the closed release gate. A local 10-request daily cap and five-second minimum gap are enforced.
- Gemini quota, temporary network and server failures are classified separately from permanent authentication/configuration failures.
- Programme edits now persist the configured prescription values.
- Navigation and hydration instrumentation tests use scroll-aware assertions and event-driven Room observation.
- Added dashboard read-model, full personal-data reset, Samsung Health source/date-window, backup-restore-gate and Coach safety coverage.
- Added a full programme-to-workout-history UI journey test with sequential set and rest-timer assertions.
- Added an adaptive Yo! launcher icon and declared the required network permission for the Gemini adapter.

The baseline `50087795513` completed unit tests, lint and debug/test APK compilation successfully, then ran all 42 instrumentation tests with two failures: the navigation test matched a long off-screen notification paragraph, and hydration deletion was still waiting after a 10-second timeout. The emulator also intermittently reported ADB offline during boot, but eventually ran the full suite. Navigation now targets a stable tagged section; hydration deletion now uses an event-driven Room flow wait with a longer timeout.

These later changes and added tests are **not yet test-verified**.

## Remaining implementation and release blockers

- A privacy data-flow inventory is now recorded in `docs/PRIVACY_DATA_FLOW.md`. It is an engineering record, not a published privacy policy or legal certification.

### AI Coach
- The Coach screen now has adult-only Gemini key setup, encrypted local key storage, category-by-category sharing controls and a connected conversation service. The outbound AI release switch remains disabled.
- Adult Coach settings now include an explicit selection switch backed by a provider registry that only returns integrated adapters. Gemini is currently the only integrated provider; automatic cross-provider fallback is not yet available until at least one more provider adapter is implemented and configured.
- A local cap of 10 requests per local day and a five-second minimum gap is enforced immediately before provider requests and cleared on youth transition/full reset. It is an app-side safety limit, not a billing guarantee.
- Complete provider terms, UK data-protection, safeguarding and user cost disclosures before enabling outbound requests. Add further provider adapters before claiming multi-provider fallback is available to users.
- Android has no universal API for discovering arbitrary installed AI apps and granting them model access. Support must be limited to explicitly integrated provider adapters; do not claim that all installed AI apps can be discovered or called.

### Youth safeguards
- Minimum age remains 14.
- Ages 14–17 now require a parent/guardian review acknowledgement at onboarding and when changing the saved age. The acknowledgement is stored and rechecked at app entry, but remains self-attested, not identity-verified or independently verified consent. Confirm the product's age assurance and safeguarding policy before release.
- Verify the full adult-to-youth transition across preferences, reminders, coach context, credentials, dashboard and workout history.

### Workout experience
- Added a full UI journey test covering programme creation, session start, sequential set completion, rest timer, finish and saved history. It is not yet run.
- Existing Room/repository persistence coverage remains complementary to the UI journey.

### Health Connect
- Unit coverage now checks Samsung Health-only source filtering and local-day boundaries across UK daylight-saving time.
- Still verify permission grant, revocation, unavailable Health Connect, empty data and Samsung Health sync on a real supported device.

### Backup and recovery
- Export remains available for eligible adults and excludes credentials.
- Restore remains disabled. Do not enable it until corruption, interruption, rollback, archive integrity and device-migration scenarios are verified.

### Identity and sign-in
- The branch had no supplied Yo! PNG asset. A scalable adaptive vector icon is in place as a temporary launcher identity; replace it if the original artwork is supplied and create store artwork separately.
- Google sign-in is not implemented. The exact project prerequisites and safe local-first integration boundary are documented in `docs/GOOGLE_SIGN_IN_SETUP.md`; owner-controlled OAuth and token-verification configuration is required.

### Build reproducibility
- Food, exercise and model assets are downloaded at build time from pinned upstream revisions and hash-checked. CI now caches the generated asset directories, and each Gradle task rechecks pinned hashes before reuse. A clean build with an empty cache still depends on upstream availability; vendoring remains a future option.

## Validation gate

Only after the remaining implementation items are closed:
1. Review the complete diff and generated resources.
2. Run unit tests, lint and APK compilation.
3. Run the complete emulator suite once.
4. Review every failure and artifact, then fix any newly discovered defect before another run.
