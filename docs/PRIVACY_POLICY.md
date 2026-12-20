# Yo! Coach Privacy Notice

**Status:** Draft for owner review and publication. The bracketed controller contact must be completed before public release.

**Last updated:** 19 December 2026

## Who operates Yo! Coach

Yo! Coach is operated by **[APP OWNER / DATA CONTROLLER NAME]**. For privacy requests or questions, contact **[APP OWNER PRIVACY EMAIL ADDRESS]**. This contact must be replaced with a monitored address before publication.

## Information processed

Yo! Coach is designed to keep core fitness records on your Android device. Depending on the features you choose, the app may process profile details, workout programmes and logs, nutrition entries, food photographs, hydration, body-weight and measurement history, progress photographs, recovery check-ins, coach conversations, sharing preferences and Health Connect step totals.

## Local storage and backup

Core records are stored in the app's private local database and private app storage. The app does not automatically upload these records to a Yo! Coach cloud account.

A user-initiated ZIP backup is available only for a completed adult profile (18 or over). It can include the local database, referenced food and progress photographs, selected profile preferences (including planned workout dates) and explicit coach-sharing preferences. AI provider credentials and Android Keystore secrets are excluded. The ZIP archive is not encrypted by the app; store it privately and do not share it casually. Import/restore is currently disabled for every profile. Do not rely on an exported archive as a usable restore until a later release explicitly re-enables and verifies that feature.

Android automatic cloud backup and device-transfer backup are disabled for app-private records.

## Health Connect and Samsung Health

If you connect Health Connect, Yo! Coach requests read access to step records only. It filters the displayed total to records attributed to Samsung Health. Yo! Coach does not write health records and does not request sleep, heart-rate, location or exercise-route data.

Samsung Health must be configured separately to share steps with Health Connect. Health Connect permissions can be revoked at any time in Android settings. If permission is revoked, Yo! Coach cannot read step totals until access is granted again.

Health Connect data is used to show your step total in Yo! Coach. The app does not send step records to an AI provider unless you separately choose a feature and consent that specifically shares relevant context.

## AI providers

AI coaching is disabled by default in the current release configuration. No external AI provider is available in a normal release build unless the app owner deliberately supplies the release enablement configuration after the required reviews. OpenAI is only a candidate for a future adult-only configuration; it is not currently an enabled release service. Gemini Developer API, Gemini Nano/ML Kit GenAI, Groq and OpenRouter are blocked from the current release policy. Profiles aged 14–17 have no AI provider, including on-device Gemini Nano; their Coach messages remain local notes. Provider API keys, where configured for a separately approved adult test/build, are stored locally using Android Keystore-backed encryption and are not included in backup archives.

If a future owner-approved adult-only build enables an external provider, the adult user must connect the provider and explicitly enable the relevant context-sharing categories. Permission is rechecked before each provider request, including fallback. The provider receives the prompt and only the information included in that request. The provider's own privacy policy, retention rules, regional processing and terms apply. This conditional future capability must not be interpreted as currently enabled in the release build.

The app's on-device food-dish classifier runs locally. It is a dish-label suggestion only and must not be treated as ingredient, allergen or nutrition detection.

## Barcode product lookup

If you choose to scan a packaged product or enter its barcode manually, Google Play services Code Scanner performs the scan through Google Play services, so Yo! Coach does not request Android camera permission. Barcode image processing is performed on-device and Google states that it does not store the scan result or image. When auto-zoom is enabled, Google may collect limited scanner-session diagnostics such as a generated session ID, zoom changes and predicted barcode bounding-box coordinates. When you request a product lookup, the barcode number is sent over HTTPS to the public Open Food Facts API to retrieve a matching product record and its per-100 g nutrition values. The app does not send your name, diary, profile, photographs or Health Connect data to Open Food Facts for this lookup.

Open Food Facts records are community-sourced and may be incomplete or inaccurate. Yo! Coach checks that the returned barcode matches the requested barcode and rejects missing or implausible nutrition values, but this does not independently verify the package label. Review and correct every value against the packaging before saving. Barcode data is not halal certification. If no suitable product record is available, you can enter the package values manually.

## Google Sign-In

Google Sign-In is optional. If configured and used, Firebase Authentication processes the account identity needed to authenticate the app. Google and Firebase privacy terms apply. Google account sign-in does not itself enable cloud backup or upload workout, nutrition or health history.

An eligible adult who has signed in can sign out or request deletion of the Yo! Coach Firebase Authentication account from the Profile screen. Account deletion requires a fresh Google reauthentication of the same account. It deletes the Yo! Coach Firebase sign-in account; it does not delete the person's Google Account. The current app does not synchronise personal fitness records to Firestore. Deleting the sign-in account therefore does not delete local workouts, nutrition, progress, photographs or Coach history. Those local records can be removed separately using Profile → Delete all local data.

## Permissions

Yo! Coach requests permissions only for features you choose, including step reading through Health Connect and notifications for reminders. You can manage or revoke permissions through Android settings. Core manual workout and nutrition logging is designed to remain usable without Health Connect.

## Sharing and sale

Yo! Coach does not sell personal information. It does not operate its own advertising profile or analytics service in the current local-first design. Information is shared with an AI provider only when you connect that provider, enable the relevant sharing categories and send a coach request. If you explicitly use barcode product lookup, the scanned barcode is sent to Open Food Facts to retrieve a product record; no profile or diary data is sent with that lookup. Authentication information is processed by Firebase/Google when Google Sign-In is used.

## Retention and deletion

Local records remain on the device until you use Profile → Delete all local data, clear app storage or uninstall the app. The in-app deletion action removes the local database, private photographs, app preferences and locally stored AI credentials/Keystore key, then returns the app to first-run onboarding. Exported ZIP backups remain wherever you choose to save them and must be deleted separately. AI provider records may be retained under the provider's own terms.

You can request help with privacy matters using the controller contact above. The owner must publish a verified contact and complete the controller review before release.

## Children and young people

The current product requirement sets a minimum onboarding age of 14. Before release, the operator must complete an appropriate UK child privacy and age-appropriate design review, including how optional AI features, health-related information, transparency and parental involvement should work for users aged 14–17.

## Security

The app uses Android private app storage for local records and Android Keystore-backed encryption for AI provider credentials. No software can guarantee absolute security. Protect your device with an appropriate screen lock and keep exported backups private.

## Changes

This notice must be updated when data processing, providers, permissions, account features or retention practices change. The owner must publish the effective version and make it available inside the app.

## UK data protection rights

The controller must confirm the applicable lawful bases, retention periods, data-subject request process, complaint route to the Information Commissioner's Office, and any required Data Protection Impact Assessment before release. This draft is not a substitute for that controller review.


### Age eligibility and parent/guardian acknowledgement

Yo! Coach is available from age 14. People under 14 cannot continue through onboarding. For users aged 14–17, onboarding asks the user to confirm that a parent or guardian has reviewed Yo! Coach and agrees to its use. This is a recorded acknowledgement, not identity verification and not proof that a parent or guardian has independently provided or verified consent. Under-18 profiles have additional safeguards: adult body and nutrition targets are restricted, and external AI provider APIs are disabled; only supported on-device AI may be available. Users aged 18 or over can access adult features subject to the app's permissions and settings.
