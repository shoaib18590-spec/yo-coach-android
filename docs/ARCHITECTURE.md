# Yo! Coach architecture notes

## Initial application layers

- **UI:** Jetpack Compose screens and UI state.
- **Domain:** coaching rules and use cases, independent of Android UI.
- **Data:** repositories and data sources.
- **Local persistence:** Room database, to be introduced with the first real data feature.
- **Background work:** WorkManager for durable deferred tasks.
- **Integrations:** Health Connect and a replaceable AI gateway, each behind interfaces.

## Product areas

1. Home and daily overview
2. Training and multiple independent programmes
3. Nutrition, food diary and hydration
4. Progress, assessments and reports
5. Profile, preferences, permissions and privacy

## Non-negotiable data rules

- A workout belongs to its originating programme and session history.
- Multiple sessions on one day must remain separate and all contribute to daily totals.
- Food can be logged at any time; meal categories are inferred and remain correctable.
- User targets are not silently changed by AI.
- Declared allergies and strict dietary restrictions are hard recommendation constraints.
- Offline logging and history must remain usable.
- Firebase Authentication is optional account sign-in only; authentication does not imply cloud data sync. Firestore rules are owner-scoped, but no personal-record sync or cloud backup is enabled.
- Health Connect access is permission-based and must be explained to the user.

## AI boundary

The Android client does not embed a shared provider secret. Users may enter their own provider API keys, which are encrypted with Android Keystore and excluded from backups. Requests go directly from the device to the selected provider over HTTPS. The provider boundary is replaceable, routing follows the user's saved order, paid use requires explicit approval, and category-level sharing consent is rechecked before every external provider attempt, including fallback. Profiles under 18 have no AI provider; Coach messages remain local notes and provider credentials/sharing preferences are cleared. Release routing uses an explicit allowlist with OpenAI as the only candidate adult provider, disabled by default. Gemini Developer API, ML Kit GenAI/Gemini Nano, Groq and OpenRouter are blocked under the current 14+ consumer-app policy. See `AI_PROVIDER_TERMS_REVIEW.md`. The Coach response validator is structural only; semantic output-safety moderation is still a release blocker.

No provider is approved for sensitive production data until its current terms, UK data-processing arrangements, retention behaviour, model licence and operational limits have been verified. No billing account is to be enabled.

## Quality gates

- Unit-test deterministic calculations and domain rules.
- Test database migrations and backup/restore.
- Test multiple programmes and multiple workouts on one day.
- Test allergy and dietary hard constraints.
- Test AI outputs against a fixed evaluation set before enabling features.
- Test Android 9 and newer supported devices.
