# Phase 6 — AI Coach and Intelligence

**Status:** COMPLETE — implementation/source close-out only  
**Repository:** `shoaib18590-spec/yo-coach-android`  
**Branch:** `work/device-trial-feedback-2026-12-18`  
**Starting HEAD:** `182c3c6731cb5ee2a8468202632aef750f2d29d4`  
**Phase 6 implementation commits:** see the commit register below  
**Verification:** NOT PERFORMED. Verification remains reserved for Phase 9.

## Scope authority and roadmap reconciliation

The branch checkpoint and revised checklist identify Phase 6 as **AI Coach and intelligence**, but the repository tree at the starting HEAD contains no standalone `MASTER_COMPLETION_ROADMAP.md` or Phase 6 requirement document. The detailed 14-item scope below was recovered from the previously confirmed Master Completion Roadmap discussion and reconciled against the actual source tree and the supporting `docs/phase5-ai-coaching-architecture.md` design record.

This close-out does not invent additional phase scope. The missing standalone roadmap artifact is recorded as a documentation limitation and should be reconciled if a canonical full-roadmap file is restored to the repository.

**Acceptance criteria carried forward:** the Coach can communicate through a supported configured provider; it uses only information explicitly permitted by the user; and it never changes a programme or other user setting without a separate explicit approval.

## Requirement-by-requirement implementation register

| # | Original roadmap requirement | Existing implementation and evidence | Gap found / changes made | Persistence and integration | Status |
|---:|---|---|---|---|---|
| 1 | Gemini-first, provider-independent AI architecture | `AiProviderCatalog.kt`, `CoachAiProvider.kt`, `MultiProviderCoachAiProvider.kt`, `OnDeviceGeminiNanoCoachAiProvider.kt`; Gemini is first in the provider catalog and providers implement a shared boundary. | OpenAI catalog model identifier contradicted the supporting architecture document. Corrected `gpt-6-luna` to the documented `gpt-4.1-mini` and aligned catalog description and billing wording. | Provider IDs and model metadata are source-defined; selected provider order is stored locally. | COMPLETE |
| 2 | Provider connection management | `AiConnectionsPanel.kt`, `AiConnectionSetupScreen.kt`, `CoachScreen.kt`. Supports supported API connections, connect/disconnect, saved-key status, provider priority and on-device Gemini Nano availability/download. | No universal discovery of arbitrary installed AI applications is claimed. The UI explains the supported-API boundary. | Connection choices are stored in local SharedPreferences; supported cloud requests go directly to fixed HTTPS provider endpoints. | COMPLETE |
| 3 | Secure API credential storage | `AiCredentialStore.kt`. User-supplied keys are encrypted with AES-GCM using an Android Keystore key; no shared provider key is embedded. | No source gap identified. Keys are only considered verified after a real request succeeds. | Encrypted credential blobs are stored locally; key material remains in Android Keystore. Credentials are excluded from backup/reset export. | COMPLETE |
| 4 | User-controlled provider selection | `AiConnectionPreferences.kt`, `AiConnectionsPanel.kt`, `AgeEligibility.kt`, `Under18PrivacyGuard.kt`. Users select supported providers and reorder priorities; Gemini Nano is offered only when AICore reports support. | No arbitrary app/model access is exposed. This matches Android's supported integration boundary. | Selected provider IDs, priority order and fallback preference are persisted locally. | COMPLETE |
| 5 | Persistent conversation history | `CoachMessageEntity.kt`, `CoachMessageDao.kt`, `CoachConversationRepository.kt`, `CoachScreen.kt`. User and assistant messages are stored in Room, recent history is bounded for prompts, and the user can clear the conversation. | No gap requiring a schema change identified. | Room table `coach_messages`; message history remains local unless the user separately enables Coach-message sharing. | COMPLETE |
| 6 | Local user-context gathering | `CoachLocalContextRepository.kt`, `CoachContextSummaryFormatter.kt`, `CoachContextPolicy.kt`. Builds bounded factual summaries for goals, progress, training, nutrition, hydration, recovery, work schedule and emerging routines. Excludes free-form notes and photos. | Weekly review title previously overstated nutrition/hydration coverage: those summaries contained today's totals only. Added actual trailing-seven-day food/macronutrient totals, logged-day counts and water totals. | Source facts are read from Room and local profile preferences; summary snapshots are assembled on demand and are not separately uploaded or persisted. | COMPLETE |
| 7 | Granular data-sharing permissions | `CoachSharingPreferences.kt`, `CoachContextPolicy.kt`, `CoachConversationService.kt`, `CoachPromptBuilder.kt`, `Under18PrivacyGuard.kt`. Coach-message permission is separate from each context category; consent is re-read before a provider request; under-18 mode clears external credentials and sharing choices. | No additional gap identified in the reviewed send path. | Consent choices are stored locally. Only explicitly permitted categories enter the bounded prompt. | COMPLETE |
| 8 | Controlled provider fallback | `AiProviderRoutingPolicy.kt`, `MultiProviderCoachAiProvider.kt`, `ConsentGatedCoachAiProvider.kt`. Fallback is limited to selected/available providers and quota, context-limit or temporary-availability failures. Authentication, permission, capability and invalid-request failures are surfaced. | No gap identified. The first provider is not silently bypassed when fallback is off. | Provider order and fallback preference are persisted locally; each external attempt rechecks consent and paid-use approval. | COMPLETE |
| 9 | AI coaching recommendations | `CoachPromptBuilder.kt`, `CoachConversationService.kt`, `CoachResponseRules.kt`, `CoachScreen.kt`, `WorkoutCoachingEngine.kt`. Coach provides conversational fitness, nutrition, hydration, recovery and habit guidance with explicit uncertainty and safety boundaries. | Provider adapters currently return validated conversational text; typed `CoachSuggestedAction` payloads are not yet populated by the HTTP adapters. Structured programme-load suggestions continue through the deterministic proposal workflow rather than model-executed actions. | Conversation replies are persisted locally. Model output is validated before display/storage. | COMPLETE — conversational recommendations; structured AI actions remain a documented limitation |
| 10 | Explicit approval before programme changes | `TrainingAdjustmentProposalEntity.kt`, `TrainingAdjustmentProposalDao.kt`, `TrainingAdjustmentProposalRepository.kt`, `CoachPlanApprovalScreen` in `CompletionScreens.kt`, `LoadAdjustmentApprovalCard.kt`. Acceptance atomically checks the current prescription and updates the programme only after user approval. | No gap identified. AI prompt rules prohibit claiming or applying changes. | Pending proposals and decisions are stored in Room; acceptance is transactional and rejects stale prescriptions. | COMPLETE |
| 11 | Progressive overload assistance | `WorkoutCoachingEngine.kt`, `TrainingDecisionRules.kt`, `TrainingAdjustmentProposalRules.kt`, `TrainingAdjustmentProposalRepository.kt`, `ProgressionAssistantScreen` in `CompletionScreens.kt`. Uses logged set performance and recovery/pain guardrails to create proposals, not automatic load changes. | No gap identified in the inspected progression path. | Evidence comes from local workout history and recovery records; proposals are stored in Room and require approval. | COMPLETE |
| 12 | Weekly coaching reviews | `WeeklyCoachReviewScreen` in `CompletionScreens.kt`, `CoachLocalContextRepository.kt`, `CoachContextSummaryFormatter.kt`, `CoachScreen.kt`. Builds a local factual review and offers an editable handoff to Coach; nothing is sent automatically. | Added true trailing-seven-day nutrition and hydration totals and a regression-test source case. | Review is assembled from local Room records and profile preferences. Optional discussion follows the normal consent-gated Coach send path. | COMPLETE |
| 13 | AI failure handling | `HttpCoachAiProvider.kt`, `OnDeviceGeminiNanoCoachAiProvider.kt`, `MultiProviderCoachAiProvider.kt`, `CoachConversationService.kt`, `CoachScreen.kt`. Handles authentication, quota, context, temporary availability, unsupported capability, invalid output, missing provider and cancellation. | No gap identified in the inspected request/result path. Provider/model changes remain subject to future provider compatibility review. | User message is saved locally first; failed/invalid replies are not persisted as assistant messages. User receives a status explanation. | COMPLETE |
| 14 | Paid AI consent controls | `AiConnectionPreferences.kt`, `PaidAiRoutingPolicy.kt`, `PaidAiServicesCard.kt`, `AiConnectionsPanel.kt`, `MultiProviderCoachAiProvider.kt`. Paid-service master switch defaults off; each paid provider requires separate billing approval; OpenRouter is pinned to its free-only route. | No gap identified. Pricing/free quotas can change and are not guaranteed by the app. | Master and per-provider approvals are stored locally and enforced immediately before provider use. | COMPLETE |

## Implementation changes made in this phase

1. **Accurate seven-day coaching context**
   - Added seven-day calorie, protein, carbohydrate and fat totals plus the number of logged food days to `CoachContextFacts`.
   - Added seven-day water volume and logged hydration-day count.
   - Reused the already-loaded 28-day local observations and filtered them to the trailing seven local dates; routine recognition continues to use its 28-day window.
   - Updated the context formatter so weekly reviews and consent-approved Coach prompts can distinguish today's intake from the trailing-seven-day totals.
   - Added unit-test source covering weekly summary fields and the case where the current day has no food log but earlier days in the week do. The tests were not executed.

2. **OpenAI provider catalog correction**
   - Corrected the catalog's unsupported/mismatched `gpt-6-luna` identifier to the previously documented `gpt-4.1-mini` model ID.
   - Aligned the provider description and removed unsubstantiated fixed pricing from the catalog wording.
   - Updated the existing catalog regression-test source. The test was not executed.

## Files changed in Phase 6

- `app/src/main/java/com/yocoach/android/domain/coach/CoachContextSummaryFormatter.kt`
- `app/src/main/java/com/yocoach/android/data/repository/CoachLocalContextRepository.kt`
- `app/src/main/java/com/yocoach/android/domain/coach/AiProviderCatalog.kt`
- `app/src/test/java/com/yocoach/android/domain/coach/CoachContextSummaryFormatterTest.kt`
- `app/src/test/java/com/yocoach/android/domain/coach/AiProviderCatalogTest.kt`

The supporting AI implementation files listed in the register were inspected and retained. No Room schema change was required for these corrections.

## Existing functionality retained

- Native Kotlin and Jetpack Compose application and the six primary navigation tabs.
- Gemini-first provider abstraction, on-device Gemini Nano integration and supported user-key provider adapters.
- Local Room conversation history and local-first records.
- Android Keystore credential protection.
- User-controlled provider selection, priority and fallback.
- Per-category consent, separate Coach-message permission, age safeguards and paid-use approvals.
- User-approved programme/progression proposal workflow.
- Existing workout, nutrition, hydration, progress, recovery, notifications, Health Connect and Samsung Health boundaries.
- Existing near-black/gold visual identity, launcher icon and splash artwork.
- No automatic cloud backup, no sleep tracking and no automatic programme changes.

## External configuration and operational requirements

- Users must supply their own developer API credentials for supported cloud providers; consumer AI app subscriptions do not grant third-party API access.
- Gemini Nano is available only on supported devices where Android AICore reports the required model/system-prompt capability. The user must request a model download when offered.
- Cloud AI is intentionally disabled in release builds unless the release configuration explicitly enables `EXTERNAL_AI_ENABLED` after provider privacy, safeguarding and cost review.
- Provider terms, data retention, subprocessors, billing, model availability and current pricing must be reviewed before enabling real user traffic. Free quotas and model IDs may change.
- The app does not discover or control every AI application installed on Android.
- No centrally managed provider credential or paid backend is introduced.
- UK data-protection/privacy review and public privacy-policy publication remain owner-side release dependencies.

## Known limitations

- The HTTP provider adapters currently return conversational text. They do not translate arbitrary model output into executable actions or structured proposal records. Programme-load changes are handled by deterministic local rules and a separate explicit approval workflow.
- Weekly review is factual and local by default. AI commentary requires the user to choose the discussion handoff, send a message and have the required sharing permissions enabled.
- API compatibility, current provider model availability, billing and real-device AICore support have not been verified in this phase.
- The standalone detailed master roadmap artifact was not present in the repository tree at the starting HEAD. This register uses the previously confirmed 14-item Phase 6 scope and the supporting AI architecture document; reconcile it if the canonical full roadmap is restored.

## Commit register

| Commit | Change |
|---|---|
| `a7db503f466f8dfaea059181fcc32c25fd1607e1` | `feat(coach): include seven-day nutrition and hydration context` |
| `9d5f8ff859895c170a618ae36b057da0e4844646` | `fix(coach): build accurate seven-day review summaries` |
| `37d78c98e83dbe977f462967bf8a6f965434a969` | `test(coach): cover weekly context summaries` |
| `f62f03a1c518a6f45985292b4e5af25149c919a0` | `fix(coach): align OpenAI model with documented provider setup` |
| `9b60227110e409bfde3a1ce4556627aaf0fa1e9f` | `test(coach): align OpenAI catalog expectation with documented model` |
| `ce1da9149a055e119d06ac9dd8bbfdb9ecec9c96` | `fix(coach): retain weekly nutrition summary on unlogged days` |
| `acb47039710a62d83493dd323238511197ed4918` | `test(coach): cover weekly-only nutrition summaries` |

## Verification statement

**No verification runs were started during Phase 6.** No Gradle build, Kotlin compilation, unit test, instrumentation test, lint, emulator session, APK/AAB generation, APK installation, GitHub Actions workflow or CI run was started. Test source was inspected/updated only. Phase 9 remains the designated verification phase; Phase 10 remains device acceptance and release.

---

**Phase 6 implementation/source close-out: COMPLETE. Phases 1–6: 60% implementation progress. Phases 7–10: NOT STARTED.**
