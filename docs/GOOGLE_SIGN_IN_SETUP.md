# Google sign-in integration prerequisites

Google sign-in is not implemented in this branch. It is intentionally not represented by a fake or local-only sign-in button.

The app remains local-first. Adding Google identity must not silently enable Firebase database sync, cloud photo storage or cloud backup.

## Required project configuration

Before implementation can be completed, the project owner must create or select a Google Cloud / Firebase project and provide:

1. The Android application ID: `com.yocoach.android`.
2. The SHA-1 and SHA-256 signing certificate fingerprints for the debug build and the final release signing key.
3. A Google OAuth Android client for the package and signing fingerprints.
4. A Google OAuth Web client ID for the Credential Manager ID-token request.
5. If Firebase Authentication is selected as the identity verifier, the matching Firebase Android configuration file and the project's enabled Google provider.

Do not commit private service-account credentials or API secrets. The public OAuth client ID and the Firebase Android configuration are app configuration, but should still be managed deliberately.

## Implementation boundary

When configuration is supplied:
- Use Android Credential Manager and the supported Google ID credential flow.
- Validate the returned ID token with the selected trusted identity backend; do not trust an unverified client-side token as proof of identity.
- Keep sign-in optional. Local workouts, nutrition, Health Connect and progress must continue to work when the user skips sign-in or is offline.
- Do not add Firestore, cloud backup, photo upload or cross-device sync unless separately specified and approved.
- Add sign-in, cancellation, offline, expired-token, account-switch and sign-out tests before exposing the option in the app.

## Current blocker

No OAuth client ID, Firebase project configuration or trusted token-verification backend is present in this repository. Implementing a working sign-in flow without those owner-controlled project settings would either be non-functional or insecure.
