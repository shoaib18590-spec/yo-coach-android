# Yo! Coach privacy and safeguarding engineering requirements

Status: engineering checklist, not a legal approval or published privacy policy.

Yo! Coach may process body measurements, weight, fitness activity, injury/pain check-ins, nutrition logs, photographs and information from Health Connect. These can include sensitive or special-category personal data. Release must not proceed on the assumption that ordinary app-consent wording is sufficient.

## Product rules

- Minimum user age: 14.
- Users aged 14–17 remain local-only in the current design.
- No AI provider is available to users under 18 in the current release. Coach messages remain local notes; provider credentials and AI-sharing preferences are cleared. Firebase account features remain unavailable to under-18 profiles.
- Do not collect or track sleep data. Legacy sleep-hour values are cleared by the Room 11→12 migration.
- Core tracking must work offline.
- Cloud synchronisation is not implemented and must remain disabled by default.
- A Firebase sign-in must not silently enable upload of local fitness or nutrition records.
- AI output is advisory, must not diagnose medical conditions, and must not autonomously change a user's programme without approval.

## Data inventory to maintain

For each data category, document purpose, source, storage location, retention, access, export, deletion and whether it leaves the device.

| Data category | Current intended handling | Release control |
|---|---|---|
| Account email/display name | Firebase Authentication for eligible adult users | Explain account use and provide account deletion |
| Profile and goals | Local Room/SharedPreferences | Cloud upload requires separate opt-in |
| Workout programmes and sessions | Local Room | Cloud upload requires separate opt-in |
| Weight and measurements | Local Room | Treat as sensitive; no external AI sharing by default |
| Nutrition and hydration logs | Local Room | Cloud upload requires separate opt-in |
| Pain/recovery check-ins | Local Room | Minimise collection; no sleep fields |
| Health Connect steps | Read only after permission | Explain source, permission revocation and local storage |
| Food photographs | Private app storage | Do not upload automatically; support deletion |
| AI provider API keys | Encrypted local storage | Never export, sync or log |
| AI conversation history | Local storage; under-18 Coach messages are notes only | Adult external-provider transmission remains disabled by default and requires explicit per-category consent |
| Weekly planned workout dates | Local preferences | Include in local backup export |

## Cloud and Firebase safeguards

Before enabling Firestore sync:

1. Explain exactly which data categories will be uploaded and why.
2. Keep sync off by default.
3. Require a separate, revocable opt-in.
4. Use user-owned document paths and owner-scoped security rules.
5. Test unauthenticated access and cross-user read/write denial.
6. Define conflict resolution, retry and offline behaviour.
7. Provide a way to disable sync and delete remote copies.
8. Implement account deletion and deletion of all user-owned records.
9. Do not upload API keys, signing credentials or unnecessary free-text notes.
10. Confirm the Firebase Spark plan limits and avoid paid upgrades without explicit approval.

## AI safeguards

- External AI providers must be opt-in.
- Re-check consent immediately before sending context.
- Do not send sensitive data categories unless separately enabled.
- Do not provide any AI provider or AI-sharing controls to users aged 14–17 in the current release.
- In release builds, use an explicit provider allowlist; Gemini Developer API, ML Kit GenAI/Gemini Nano, Groq and OpenRouter are blocked under the current 14+ consumer-app policy. OpenAI is only a candidate adult-only provider and remains disabled by default pending age-assurance, privacy, semantic response-safety, safeguarding and cost review.
- The current response validator checks structure and size only. Prompt instructions and a visible non-medical disclaimer do not constitute semantic response-safety moderation; keep external AI disabled until a suitable safety control and review are complete.
- See `AI_PROVIDER_TERMS_REVIEW.md` for the provider-by-provider engineering assessment.
- Do not scan installed apps or claim an AI provider is available without a supported integration.
- Keep deterministic calculations and safety constraints in application code.
- Do not send API keys to Firestore or backup archives.
- Explain provider limitations, retention and any applicable costs.

## Local storage and backup

- Exclude app data from Android cloud/device backup unless a later explicit design says otherwise.
- Keep local ZIP export user-initiated.
- Implement restore with archive size limits, path traversal protection, hash verification, database integrity checks and rollback.
- Never include private API keys or signing credentials in backup archives.
- Ensure the sleep-data cleanup migration runs before any future backup/sync path.

## Account lifecycle

- Provide sign-out.
- Provide account deletion with recent-authentication handling. **Source implementation:** eligible adults can delete the Yo! Coach Firebase Authentication account after fresh Google reauthentication of the same account.
- Delete remote user-owned records before or as part of account deletion. **Current boundary:** the app has no Firestore personal-record repository or automatic user-data sync, so no personal-record documents are currently written by the app. If cloud data storage is introduced later, account deletion must first delete all owner-scoped records and subcollections.
- Explain that local data remains on the device or is deleted according to the user's explicit choice. **Source implementation:** deleting the Firebase sign-in account leaves local records intact; the separate local-data deletion action removes local records and private media.
- Define retention and deletion behaviour for logs, photos and AI history. Local records remain until the user deletes them or clears/uninstalls app data; exported ZIP archives remain outside app control and must be deleted separately. External AI provider retention is governed by the selected provider's terms.

## UK release review

Before public release, obtain appropriate review of:

- UK GDPR and Data Protection Act 2018 obligations.
- Lawful basis and any special-category condition for health-related data.
- Children's Code / age-appropriate design implications.
- Privacy notice and just-in-time permission explanations.
- Data minimisation, retention, access, export and deletion.
- Health Connect and Google Play health-data declarations.
- AI provider terms and cross-border data processing.
- Incident response and support contact details.

This document is an engineering checklist only. It does not establish legal compliance. Do not claim the app is legally compliant until the relevant review and required implementation are complete.


## Age-gate implementation clarification (18 December 2026)

- Under 14: block onboarding.
- Ages 14–17: require a recorded parent/guardian review acknowledgement before onboarding continues. The current checkbox is self-attestation; it does not verify the adult's identity or prove independent parental consent.
- Ages 18 and over: adult feature eligibility, subject to normal permissions and consent.
- When an existing adult profile is changed to an age from 14–17 in Profile, require a fresh parent/guardian review acknowledgement before saving the age transition. The acknowledgement remains self-attestation only and must not be represented as identity-verified parental consent. The under-18 privacy guard also clears an existing Firebase Authentication session.
- Maintain youth safeguards for 14–17 profiles, including restrictions on adult body/nutrition metrics, all AI providers, AI data sharing, Google sign-in and manual backups.
- Exercise Library and programme-building warnings recommend parent/guardian and qualified-coach review, but there is not yet a professionally reviewed youth-specific exercise allowlist. Complete a qualified youth-exercise safety review before public release.
- Product availability from age 14 is the confirmed requirement. Do not change the minimum to 18 without a new explicit product decision.
- Before public release, obtain a UK-specific review of whether this acknowledgement and the wider 14–17 experience satisfy applicable child privacy, age-appropriate design and consent obligations. Do not describe the checkbox alone as legal compliance or verified parental consent.
