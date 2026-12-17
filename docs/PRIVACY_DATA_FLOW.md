# Yo! Coach data-flow and privacy review

**Status: engineering inventory, not a published privacy policy or legal compliance certification.**

This document records the current implementation so the release review can be based on actual data flows rather than assumptions.

## Local device storage

The app is local-first. Its Room database and app-private files currently hold:

- Profile and onboarding preferences.
- Workout programmes, prescriptions, sessions, sets and progression proposals.
- Food diary entries, nutrition estimates and private food photographs.
- Hydration entries.
- Progress measurements, weigh-ins and recovery check-ins.
- Coach conversation notes.
- Reminder preferences and local reminder schedules.

Profile, consent and provider preferences are held in app-private SharedPreferences. The Gemini API key is encrypted with AES-GCM using a key held in Android Keystore. The key and its Keystore entry are cleared on youth privacy enforcement and full data reset.

The manifest currently sets `android:allowBackup="false"`. There is no active cloud account sync or cloud backup implementation in this branch.

## Health Connect

The app requests the Health Connect `READ_STEPS` permission only. It reads step records and filters them to Samsung Health's data origin. It does not request sleep data or write health records. Real-device verification of Samsung Health sync and permission revocation is still outstanding.

## Food photographs and recognition

Food photographs are stored in app-private storage. The current food recognition model runs locally in the app. The Coach context builder explicitly excludes food notes, photographs, pain notes and free-form profile imagery. The Gemini adapter currently accepts text prompts only.

## AI provider data flow

The AI release gate remains disabled. No outbound AI request should be made by this build.

If the release gate is enabled after review:
- The user supplies their own Gemini API key, stored encrypted on the device.
- The user must be an eligible adult profile.
- The user must explicitly enable the separate Coach Messages sharing permission before a message can be sent.
- Other context categories are independently opt-in and are filtered by an allow-list immediately before request construction.
- The request is sent directly from the app to Google's Gemini Interactions API with `store=false`.
- The app enforces a local maximum of 10 requests per local day and a five-second minimum interval. This is not a provider billing guarantee.
- The app does not currently provide a second AI provider. Automatic fallback can only occur between explicitly integrated adapters; Android cannot grant universal access to arbitrary installed AI apps.

Google's current API terms, retention, regional processing, account/billing implications and the suitability of direct-from-device API-key use must be reviewed before enabling this path. A client-side API key can be extracted from a compromised or reverse-engineered device even when encrypted at rest.

## Users aged 14 to 17

The app's minimum age is 14. Users aged 14–17 must acknowledge that a parent or guardian has reviewed and agrees to their use. This is a self-attested acknowledgement, not identity verification or independently verified parental consent.

Under-18 safeguards currently:
- Disable Coach sharing and clear the Gemini key, provider selection and AI usage history.
- Keep outbound AI unavailable.
- Disable reminders and Samsung Health step sync.
- Hide adult body metrics and calorie/macro targets.
- Exclude adult work context and adult targets from the Coach context builder.
- Require qualified-adult approval before entering a resistance load in a workout set.

A formal age-assurance, guardian-consent and safeguarding policy is still required before public release.

## Manual backup and deletion

Adult users can create a user-directed archive in a location they choose. It includes the app database, profile settings, Coach sharing settings and food photographs. It excludes API credentials and AI provider secrets. The archive is not encrypted by the app and must be treated as sensitive. The restore gate remains disabled pending rollback and migration verification.

The full data reset attempts to clear Room records, private photographs, profile preferences, Coach sharing, AI credentials, AI provider selection, AI usage history and scheduled reminders. Exported backup files are outside the app's control and must be deleted separately by the user.

## Release decisions still required

Before enabling AI or publishing:
1. Identify the data controller/operator and provide a real privacy contact.
2. Set and document retention periods for local records, exported archives and any provider-side processing.
3. Obtain a reviewed privacy notice and lawful-basis/consent design for each optional data category.
4. Review Google's current Gemini terms, data handling, regional processing and API-key exposure risks.
5. Complete age assurance, guardian involvement and safeguarding review for 14–17-year-old users.
6. Complete Google Play Data safety declarations and any required policy disclosures.
7. Supply the Google OAuth web client ID and project configuration if Google sign-in is to be included. Sign-in is not implemented in this branch.
8. Decide whether a second AI provider is required for the first release. If so, select it explicitly and provide its API credentials and terms for review.

Do not describe the app as legally compliant or enable the AI release gate solely because this inventory exists.
