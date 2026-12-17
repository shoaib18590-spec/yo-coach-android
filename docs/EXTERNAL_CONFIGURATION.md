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

Cloud AI providers are configured by the app user with their own API credentials. The owner must not embed a shared API key in the APK. A consumer AI subscription is not an API key and does not authorise API usage. Provider quota, billing and retention terms must be visible before use. Keep the £0 service-cost requirement: no paid fallback or automatic billing.

Gemini Nano availability depends on the Android device, AICore and supported model availability. Do not promise it on every Android 9+ phone.

## Health Connect / Samsung Health

The app reads Health Connect step records only, filtered to Samsung Health's data origin. On the test Samsung phone:

1. Install/update Health Connect.
2. In Samsung Health, enable Health Connect sharing for Steps.
3. In Yo! Coach Profile, connect Health Connect and grant read access to Steps.
4. Complete the Google Play Console Health apps declaration and provide an accurate public privacy-policy URL.
5. Publish the in-app and public disclosures explaining the step data use.

No background-read, history, write, sleep, heart-rate or location permissions are requested.

## App artwork still requiring binary installation

The owner-supplied original artwork is the source of truth:

- PNG upload: `1000099002.png`, 1024 × 1024 RGBA, application icon.
- Portrait upload: `1000099003.jpg`, 864 × 1536, actual WebP-encoded image despite its .jpg filename, splash artwork.

The GitHub file-writing connection used for source changes accepts UTF-8 text but cannot transfer these binary uploads. They must be committed unchanged through a binary-capable Git upload path.

Required resource destinations once binary upload is available:

- Launcher artwork: density-specific `app/src/main/res/mipmap-*` launcher resources and adaptive icon foreground/background resources.
- Portrait artwork: `app/src/main/res/drawable-nodpi/yo_coach_splash.webp` after lossless WebP copy or format conversion that preserves the supplied appearance.

Do not replace either image with generated or placeholder artwork. The current repository launcher image is not confirmed to be the user's supplied PNG.

## Privacy policy and publication

Set the public HTTPS privacy-policy URL using the protected build environment variable `YOCOACH_PRIVACY_POLICY_URL`. The Profile screen exposes a policy button when this value is configured and keeps the button disabled while it is absent. Do not set this variable to a draft or private repository URL.


A draft controller privacy notice is in `docs/PRIVACY_POLICY.md`. Before publication, replace the controller name and contact placeholders, review lawful bases/retention/children's privacy sections, publish the notice at a stable public URL, and place that URL in the app and Play Console declarations.

The app targets API 36, has minimum API 28, and uses release minification with ProGuard rules. A manual-only `Build signed Yo! Coach release` workflow is prepared to create the APK and AAB after owner secrets are configured. The workflow has not been run.

## Owner actions before public release

1. Enable Google Authentication, complete the OAuth Web client and SHA-1 registration, then supply the protected Firebase/OAuth environment values.
2. Generate and securely retain the release keystore; supply signing values through protected secrets.
3. Upload the two exact image binaries into the specified Android resource locations.
4. Supply the controller name, monitored privacy contact and public privacy-policy URL.
5. Complete Health apps and Play Console declarations.
6. Review Google, Firebase and each AI provider's current terms and privacy disclosures.
