# Yo! Coach external configuration and release handover

This document lists owner-controlled configuration that cannot safely be invented or committed.

## Google Sign-In / Firebase

The app uses Firebase Authentication and Android Credential Manager. The Firebase Android client configuration file `app/google-services.json` is now included for package `com.yocoach.android`. It contains public client configuration only, not a service-account credential or OAuth client secret. The app's manual Firebase initialisation still reads the Firebase API key, app ID, project ID and OAuth Web client ID from protected build environment variables.

The Firebase Android app is already registered for package `com.yocoach.android` in project `yo-coach-19a53`. Enable Google in Firebase Authentication. Create/configure the OAuth Web application client and use its client ID as the server client ID. The committed client configuration currently contains no OAuth client entry, so the Web client ID must be supplied separately.

Supply these environment variables to local Gradle builds and protected CI environments:

| Environment variable | Firebase value |
|---|---|
| `YOCOACH_FIREBASE_API_KEY` | Firebase Android app API key |
| `YOCOACH_FIREBASE_APP_ID` | Firebase Android app ID |
| `YOCOACH_FIREBASE_PROJECT_ID` | Firebase project ID |
| `YOCOACH_GOOGLE_WEB_CLIENT_ID` | OAuth 2.0 Web client ID |

Register the debug signing certificate SHA-1 and the release/upload certificate SHA-1 in Firebase. The owner must generate and retain the release keystore securely. Do not commit OAuth client secrets, service-account keys or signing material.

## Release signing

The app reads these environment variables:

- `YOCOACH_UPLOAD_STORE_FILE`
- `YOCOACH_UPLOAD_STORE_PASSWORD`
- `YOCOACH_UPLOAD_KEY_ALIAS`
- `YOCOACH_UPLOAD_KEY_PASSWORD`

The manual-only GitHub Actions release workflow expects the keystore as the protected `YOCOACH_UPLOAD_KEYSTORE_BASE64` secret and the four signing values above as protected secrets. It decodes the keystore into the temporary runner workspace and uploads only the signed APK/AAB artifacts. Never store the keystore in the repository. The workflow is `workflow_dispatch` only and has not been run.

## AI provider configuration

Cloud AI providers are configured by the app user with their own API credentials. The owner must not embed a shared API key in the APK. A consumer AI subscription is not an API key and does not authorise API usage. The release build disables cloud AI by default. The manual release workflow accepts the owner-controlled `YOCOACH_EXTERNAL_AI_ENABLED=true` variable only after age-assurance, privacy, semantic response-safety, safeguarding and cost review. OpenAI is the only provider retained on the candidate release allowlist, for adult profiles only; it is not enabled by default and requires a user-owned API key. API usage is billed separately from a ChatGPT subscription. Under-18 profiles have no AI provider, no AI-sharing controls and local Coach notes only.

Gemini Developer API and ML Kit GenAI/Gemini Nano are blocked from release under the current 14+ consumer-app policy. Groq is blocked because its services agreement says its AI services are not for consumer use. OpenRouter is blocked while the app uses a dynamic model route and model-specific terms have not been reviewed. Unknown future providers fail closed. There is currently no approved free cloud-AI provider for release. See `docs/AI_PROVIDER_TERMS_REVIEW.md` for the provider-by-provider assessment.

Do not promise Gemini Nano on every Android 9+ phone. The current Google supported-device list does not include the Samsung Galaxy S23, and Gemini Nano is not approved in release builds under the current age policy.

## Health Connect / Samsung Health

The app reads Health Connect step records only, filtered to Samsung Health's data origin. On the test Samsung phone:

1. Install/update Health Connect.
2. In Samsung Health, enable Health Connect sharing for Steps.
3. In Yo! Coach Profile, connect Health Connect and grant read access to Steps.
4. Complete the Google Play Console Health apps declaration and provide an accurate public privacy-policy URL.
5. Publish the in-app and public disclosures explaining the step data use.

No background-read, history, write, sleep, heart-rate or location permissions are requested.

## App artwork status

The approved launcher bitmap is present at `app/src/main/res/mipmap-xxhdpi/ic_launcher.png` (Git blob SHA `1084c2bef19ffe188cb14f3f68a6393925baf847`); adaptive icon and foreground XML are unchanged from the Phase 9 checkpoint and Phase 10 baseline. The adaptive icon now uses a byte-for-byte copy of that bitmap as its foreground, with the existing vector retained for Android's monochrome themed-icon layer.

The supplied portrait splash artwork is present at repository root as `1797527762685.jpg`. The current app resource is `app/src/main/res/drawable-nodpi/yo_coach_splash.jpg`. Its binary content is unchanged from the Phase 9 checkpoint and Phase 10 baseline. Physical-device crop/appearance acceptance remains outstanding. The separate square artwork `1797527760871.png` remains unused; do not silently substitute it for the approved launcher bitmap.

The Android 9–11 launch window uses the dark Yo! Coach theme before the Compose splash appears. Android 12+ uses the same dark background and launcher mark for the platform splash, followed by the portrait artwork. Physical-device visual acceptance remains outstanding.

## Privacy policy and publication

Set the public HTTPS privacy-policy URL using the protected build environment variable `YOCOACH_PRIVACY_POLICY_URL`. The Profile screen exposes a policy button when this value is configured and keeps the button disabled while it is absent. Do not set this variable to a draft or private repository URL.


A draft controller privacy notice is in `docs/PRIVACY_POLICY.md`. Before publication, replace the controller name and contact placeholders, review lawful bases/retention/children's privacy sections, publish the notice at a stable public URL, and place that URL in the app and Play Console declarations.

The app targets API 36, has minimum API 28, and uses release minification with ProGuard rules. A manual-only `Build signed Yo! Coach release` workflow is prepared to create the APK and AAB after owner secrets are configured. The workflow has not been run.

## Owner actions before public release

1. Enable Google Authentication, complete the OAuth Web client and SHA-1 registration, then supply the protected Firebase/OAuth environment values.
2. Generate and securely retain the release keystore; supply signing values through protected secrets.
3. Review the installed launcher/adaptive icon and portrait startup artwork on Android 9 and Android 12+ devices.
4. Supply the controller name, monitored privacy contact and public privacy-policy URL.
5. Complete Health apps and Play Console declarations.
6. Review Google, Firebase and each AI provider's current terms and privacy disclosures; keep external AI disabled until the age-assurance, privacy and semantic response-safety gates are complete.
7. Complete UK child privacy and age-appropriate design review for the 14–17 age band; the current guardian-review acknowledgement is self-attestation, not identity-verified parental consent.
