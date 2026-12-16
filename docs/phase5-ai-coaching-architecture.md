# Phase 5: AI coaching architecture

## Current implementation status

The app already has local conversation persistence, explicit per-category sharing preferences, a local context snapshot, a provider boundary and model-response validation. Phase 5 adds the safety-first prompt envelope and wires it into the conversation service.

No shared/default model-provider credential is configured. Users can select the supported on-device model or add their own developer API credentials. A saved key is not described as verified until a real request succeeds.

## First-run AI connection setup

The first app launch includes an AI connection setup step. It explains how provider connections will work, lets the user enable or disable automatic fallback, and allows the user to continue without connecting an AI service. The preference is stored locally and can be changed from the Coach screen.

The intended finished experience is a user-controlled multi-provider connection manager:
- Discover only integrations that Yo! Coach can actually invoke through documented, supported interfaces.
- Let the user explicitly authorise each provider and select multiple providers.
- Let the user set a preferred order. Never infer permission from an app merely being installed.
- Prefer on-device inference when the user selects it and a compatible generative model is genuinely available.
- Fall back only among providers the user selected. Quota/rate-limit, context-window and temporary availability failures may trigger fallback when enabled. When fallback is disabled, only the first-priority provider may be used; the router must never skip an unavailable primary and silently send to a cloud provider.
- Authentication failures, revoked permissions, unsupported capabilities and invalid requests must be surfaced, not silently bypassed.
- Never cause paid usage or charges without explicit user approval.
- Keep provider selection separate from consent to share personal coaching categories.

Android does not currently expose one universal, Health Connect-style permission that grants an app access to every installed AI assistant or the subscription quota of those assistants. Installed app detection alone is not a valid connection. Gemini, ChatGPT, Copilot and other assistants can only be offered when a provider-supported API, Android app-function contract or other authorised integration is available and verified.

The first-run screen now checks whether Gemini Nano is available through Android AICore, offers an explicit model download when supported, and lets the user add it to their provider priority list. It also offers the supported developer API connections. It does not pretend to discover or connect unsupported consumer assistant apps.

## Required request path

1. The user writes a message. The message is saved locally first.
2. The app reads sharing consent again for this send. Coach-message permission is mandatory. Summary categories remain independent opt-ins.
3. The local context repository builds factual, bounded summaries from app records. Free-text recovery/pain notes, food notes, photos and unrelated profile data are excluded.
4. The context policy filters every summary field against the selected categories.
5. The prompt builder adds the Yo! Coach safety and instruction-boundary rules, includes only approved summaries, and bounds conversation history.
6. A configured direct provider adapter receives the request over HTTPS using the user's own credential, encrypted at rest with Android Keystore. No shared provider secret is embedded in the APK. If a centrally managed provider is added later, it must use a secure authenticated backend.
7. The app validates the response before displaying or persisting it. Invalid output is rejected.
8. Suggested changes remain proposals. No workout, nutrition, hydration, goal, reminder or profile data is changed without a separate explicit user approval in the app.

## Security and privacy requirements

- Never ship shared model-provider credentials, backend secrets or privileged tokens in the Android package. User-supplied API keys may be stored encrypted with Android Keystore and are sent only to their fixed provider endpoint.
- Use HTTPS only. Reject clear-text HTTP endpoints and invalid TLS certificates.
- Do not introduce a centrally managed backend or shared API key without a separate security review, scoped authentication and explicit cost approval.
- Re-check user consent for every send. Revoking coach-message permission blocks the next provider request.
- Send only the categories explicitly enabled by the user. The conversation permission is separate from summary permissions.
- Do not send photos, raw diary notes, private recovery notes, or unnecessary identifiers as coaching context.
- Bound request size, history length, response size and suggestion count. Apply client timeouts and provider request limits; add backend rate limits if a backend is introduced.
- Do not log message bodies, personal summaries, credentials or complete provider payloads.
- Provide a clear way to disable sharing and clear locally stored conversation history.
- Document provider retention, deletion, subprocessors and UK data-protection responsibilities before enabling real user traffic.

## Coaching behaviour requirements

- Treat shift work, night shifts, sleep disruption and fatigue as context when interpreting training performance.
- Do not diagnose illness or injury. Do not treat app check-ins as medical assessments.
- Low energy, high soreness, pain reports or very short sleep should block load-progression encouragement and prompt a cautious check-in, not a diagnosis.
- Distinguish one-off events from repeated patterns. Label inferred routines as emerging until the user confirms them, and respect dismissals.
- Ask only a focused question when a missing fact materially changes the recommendation.
- Never claim to have changed a programme or setting. All changes require user approval.

## Cost and provider decision

The project target remains £0 ongoing service cost. No paid model API, hosting service or subscription may be silently introduced. Direct user-key provider adapters now implement `CoachAiProvider`. The project target remains £0 ongoing service cost for the app owner. Gemini Nano runs locally with device-specific AICore quotas; individual users may independently authorise API usage under their own provider billing settings. The app must continue to work locally when no provider is configured.

## Verification gates

Before a provider can be enabled, tests must cover:
- No provider call without coach-message consent.
- No summary field shared without its own category permission.
- Consent revocation between messages.
- Prompt-injection attempts in conversation/context data do not override system rules.
- Invalid, oversized and malformed model responses are rejected.
- Provider failures, timeouts and cancellation do not corrupt local conversation history.
- Suggestions cannot execute actions and require explicit app-side approval.
- No credentials or personal payloads are written to logs.


## Implemented user-key provider connections

The Android client now includes an on-device model and a multi-provider API connection manager:
- On-device Gemini Nano through ML Kit GenAI Prompt API and Android AICore, when supported by the phone.
- Google Gemini Developer API (Gemini 3.5 Flash-Lite).
- Groq Chat Completions (GPT-OSS 120B).
- OpenRouter using the free-only `openrouter/free` route.
- OpenAI Chat Completions (gpt-4.1-mini), gated behind an explicit per-provider billing acknowledgement.

These are developer API integrations using keys the user supplies. They are not connections to the consumer Gemini or ChatGPT apps, and a consumer AI subscription does not automatically grant third-party access or API credits. The app must never imply otherwise.

On-device Gemini Nano requests use the Android AICore model locally; the app checks device availability and downloads the model only after the user requests it. On-device inference is subject to per-app AICore quotas and the device's relatively small context window. The adapter counts tokens and trims older turns before inference.

User-supplied keys are encrypted at rest with AES-GCM using an Android Keystore key. The key is decrypted only when a request is made and sent in the provider's HTTPS authentication header. The app has no shared provider secret and no key is embedded in the APK. A rooted or otherwise compromised device can still expose a key while the app is using it; this limitation must be disclosed. Android backup is disabled for the app.

Requests go directly from the device to the fixed provider endpoint. No custom endpoint or clear-text HTTP is accepted. The response body is read with a fixed size limit, API keys and request bodies are not logged, and provider error responses are converted to safe user-facing messages. A future centrally managed provider integration may use a secure backend, but it must not replace user-key consent or silently introduce a paid service.

The on-device provider is selected without an API key and is available only when AICore reports the model as ready. Users may combine it with any selected cloud providers. Provider selection and order are stored locally. The multi-provider router uses only providers that the user has selected, supplied a key for (where required), and explicitly authorised for potentially billable API usage where applicable. With fallback disabled, the first-priority provider is the only provider that may receive the request. OpenRouter is pinned to its free-model route. Automatic fallback is limited to quota/rate-limit, context-window and temporary-unavailability failures. It must not bypass authentication errors, revoked consent, unsupported capabilities or malformed requests.

The Coach screen now sends messages through the provider router. The message is persisted locally first. The provider receives nothing unless Coach messages consent is enabled. The local context repository builds a snapshot, and the existing category allow-list and safety prompt filter it before sending. If no provider is configured or consent is missing, the message remains local and the app explains why no AI reply was returned.

## Provider and billing caveats

- Free tiers, model IDs, context limits and quotas change and may vary by account, country or provider policy. The app must not promise unlimited free requests.
- The OpenRouter route is fixed to `openrouter/free`; it must not silently select a paid model.
- Gemini and Groq API usage is separate from their consumer app experiences and may be billable depending on the user's provider account and billing configuration. The UI requires explicit approval before enabling these providers.
- OpenAI API use is separately billed from ChatGPT plans and requires explicit approval.
- A user who connects several providers and enables fallback has authorised use of each connected provider, subject to the separate billing acknowledgement. No provider is added automatically.
- A provider connection is labelled as a saved key until the first real request succeeds. Saving a key alone is not proof that it is valid.
- The app cannot universally enumerate installed AI apps and request a Health Connect-style permission to borrow their model access. The supported on-device Gemini Nano model is integrated through ML Kit/AICore; other assistants can only be offered through documented provider APIs or authorised Android integrations.

## Phase 5 verification additions

Unit coverage includes provider priority ordering, filtering out unselected/unavailable providers, quota fallback, disabling fallback, and refusing to switch providers after authentication failures. End-to-end provider calls require real user-owned credentials and must be manually verified without committing or logging those credentials.
