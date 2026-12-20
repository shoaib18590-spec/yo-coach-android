# Yo! Coach 2.0 Security and Privacy Review

**Review date:** 2026-12-20  
**Candidate branch:** `work/phase-11-master-product-audit`  
**Status:** Expanded source-level review; not a release approval.

## Positive controls identified

- **Local-first records:** Room database, profile preferences and private food/progress photographs remain on the device. Firebase sign-in does not automatically upload these records. No cloud backup or personal-record sync is enabled.
- **AI credential storage:** User-supplied API keys are encrypted with AES-GCM using an Android Keystore key. Credentials are excluded from backup archives.
- **AI data minimisation:** Sharing categories default off. Coach messages require a separate explicit permission from summary categories. Prompt construction reapplies the allow-list.
- **Per-request permission gate:** The conversation service re-reads consent before sending. Each external provider wrapper also rechecks consent, age eligibility and paid-use approval immediately before its request, including each fallback attempt. Permission-revoked failures do not trigger another provider.
- **Age-based AI safeguards:** Onboarding accepts age 14+. No AI provider is available to profiles aged 14–17. The under-18 guard clears all AI provider selections, credentials and sharing preferences; Coach messages remain local notes. Adult BMI references remain 18+ only.
- **Firebase boundaries:** Google Sign-In is optional authentication. Firestore rules permit access only beneath the authenticated user's own `/users/{uid}` document tree and deny all other paths. No user-record Firestore repository or automatic upload is currently enabled.
- **Health Connect:** Read-only step permission is requested. The repository filters step records to Samsung Health's origin. No sleep, heart-rate, location or write permission is requested.
- **Health Connect rationale link:** Removed a stale link to an obsolete draft branch. The system rationale now uses the same HTTPS privacy-policy URL configured for the in-app Profile card; when no URL is configured, it displays a clear unpublished-notice message rather than opening a broken link.
- **Sleep-data minimisation:** Current recovery UI and Coach facts use readiness, energy, soreness and pain only. The legacy nullable `sleepHours` Room column remains for migration compatibility; migration 12→13 clears existing values.
- **Backup export:** Adult-only manual ZIP export includes selected local records and photos, excludes AI credentials and Keystore material, and is not encrypted. Restore is disabled for all profiles pending separate approval and full recovery verification.
- **Deletion:** The Profile deletion workflow removes local records, app-private photographs, preferences and locally stored AI credentials/Keystore material. Exported ZIP files remain outside app control.
- **Firebase account lifecycle:** Eligible adults can sign out or delete their Yo! Coach Firebase Authentication account. Deletion requests a fresh Google credential, verifies that it matches the currently signed-in email, reauthenticates the Firebase user, and only then calls Firebase Auth account deletion. This deletes the Yo! Coach sign-in account, not the person's Google Account. No Firestore personal-record sync/repository is currently enabled, and local records are retained unless the user separately chooses local-data deletion.
- **Youth account boundary:** The under-18 privacy guard clears any active Firebase Authentication session as well as all AI provider selections, credentials and sharing preferences. A profile age transition into the 14–17 band now requires a fresh recorded parent/guardian review acknowledgement before the profile can be saved. This is still self-attestation, not verified parental identity or legal consent.
- **Barcode lookup:** The scanner uses Google Play services Code Scanner. A scanned EAN/UPC value is sent to the public Open Food Facts product API only when the adult user initiates lookup. The API response must match the exact barcode and contain plausible per-100 g energy and macro values; incomplete or mismatched records are rejected. Product data is community-sourced and explicitly not represented as verified package-label data or halal certification. No diary, profile or health data is sent to Open Food Facts.

## Configuration and disclosure risks

1. The committed `app/google-services.json` is Firebase client configuration, not a service-account secret. Restrict the public API key in Google Cloud to the required Android package/signing certificates and required APIs.
2. The OAuth Web client ID and debug/release SHA-1 fingerprints are not fully configured in source. Google Sign-In cannot be called verified until the owner completes Firebase Console configuration and supplies protected environment variables.
3. Firebase App Check is not currently evidenced. Before enabling any Firestore user-data feature, assess App Check, authentication enforcement, rules tests and data minimisation.
4. The public privacy notice is still a draft with controller/contact placeholders. It must be completed, reviewed and published before release.
5. The ZIP backup is not encrypted. This is disclosed in the UI/docs, but a future encrypted archive format would materially improve protection for exported health/nutrition data.
6. UK child privacy and age-appropriate design review is outstanding for ages 14–17. Technical restriction of all AI providers is not a substitute for legal/privacy review or a final decision about parental involvement, age assurance and transparency.
7. Provider terms review found that Gemini Developer API, ML Kit GenAI/Gemini Nano, Groq and OpenRouter are not approved for release under the current 14+ consumer-app policy. OpenAI is only a candidate adult-only provider and remains disabled by default. See `AI_PROVIDER_TERMS_REVIEW.md`.
8. The Coach prompt contains safety instructions and a visible non-medical disclaimer, but `CoachResponseRules` validates structure and size only. There is no semantic output-safety moderation. External AI must remain disabled until this is addressed and reviewed.
9. The youth exercise catalogue shows parent/guardian and qualified-coach warnings, but there is no professionally reviewed youth-specific exercise allowlist. Complete qualified youth-exercise review before public release.
10. Adult AI provider prompts are sent directly from the device only if an owner-approved release gate is enabled and the adult user has enabled message permission. Provider retention, regional processing, training use, terms and billing must be reviewed before production use.
11. Release signing keys, OAuth configuration and any user-supplied provider keys must never be committed or written to CI logs.

## Verification still required

- Automated tests for Keystore encryption/decryption, corrupt credential handling and key revocation.
- Age-assurance and guardian-consent review for 14–17 profiles.
- Semantic AI output-safety controls and adversarial testing before any adult AI release.
- Qualified review of youth exercise selection and supervision safeguards.
- Runtime consent-revocation test during provider fallback.
- Firebase Authentication sign-in/cancel/sign-out test with configured OAuth credentials.
- Firestore rules emulator tests before any cloud data feature is enabled.
- Health Connect grant/deny/revoke and Samsung-origin filtering on a real device.
- Backup valid round-trip, corrupted archive rejection, rollback and photo reconciliation.
- Manifest/permission audit and log-redaction review.
