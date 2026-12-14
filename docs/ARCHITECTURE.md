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
- Health Connect access is permission-based and must be explained to the user.

## AI boundary

The Android client must never contain a provider secret. AI requests go through a server-side gateway with authentication, rate limits, data minimisation, schema validation and safety checks. Provider selection remains replaceable.

No provider is approved for sensitive production data until its current terms, UK data-processing arrangements, retention behaviour, model licence and operational limits have been verified. No billing account is to be enabled.

## Quality gates

- Unit-test deterministic calculations and domain rules.
- Test database migrations and backup/restore.
- Test multiple programmes and multiple workouts on one day.
- Test allergy and dietary hard constraints.
- Test AI outputs against a fixed evaluation set before enabling features.
- Test Android 9 and newer supported devices.
