# Phase 5: AI coaching architecture

## Current implementation status

The app already has local conversation persistence, explicit per-category sharing preferences, a local context snapshot, a provider boundary and model-response validation. Phase 5 adds the safety-first prompt envelope and wires it into the conversation service.

A live model provider is intentionally not configured yet. The Android app must not contain a provider API key, and a provider must not be described as connected until a real end-to-end request has been verified.

## First-run AI connection setup

The first app launch includes an AI connection setup step. It explains how provider connections will work, lets the user enable or disable automatic fallback, and allows the user to continue without connecting an AI service. The preference is stored locally and can be changed from the Coach screen.

The intended finished experience is a user-controlled multi-provider connection manager:
- Discover only integrations that Yo! Coach can actually invoke through documented, supported interfaces.
- Let the user explicitly authorise each provider and select multiple providers.
- Let the user set a preferred order. Never infer permission from an app merely being installed.
- Prefer on-device inference where a compatible generative model and supported API are genuinely available.
- Fall back only among providers the user selected. Quota/rate-limit and temporary availability failures may trigger fallback when enabled.
- Authentication failures, revoked permissions, unsupported capabilities and invalid requests must be surfaced, not silently bypassed.
- Never cause paid usage or charges without explicit user approval.
- Keep provider selection separate from consent to share personal coaching categories.

Android does not currently expose one universal, Health Connect-style permission that grants an app access to every installed AI assistant or the subscription quota of those assistants. Installed app detection alone is not a valid connection. Gemini, ChatGPT, Copilot and other assistants can only be offered when a provider-supported API, Android app-function contract or other authorised integration is available and verified.

The current first-run screen is therefore honest about the integration status: no external AI provider is connected in this build. It saves the user's automatic-fallback preference, but does not pretend to discover or connect unsupported assistants. The provider routing policy is implemented and unit-tested as groundwork; live discovery, authorisation and provider adapters remain future implementation work.

## Required request path

1. The user writes a message. The message is saved locally first.
2. The app reads sharing consent again for this send. Coach-message permission is mandatory. Summary categories remain independent opt-ins.
3. The local context repository builds factual, bounded summaries from app records. Free-text recovery/pain notes, food notes, photos and unrelated profile data are excluded.
4. The context policy filters every summary field against the selected categories.
5. The prompt builder adds the Yo! Coach safety and instruction-boundary rules, includes only approved summaries, and bounds conversation history.
6. A configured provider receives the request through a secure HTTPS backend. The backend owns provider credentials and must never expose them to the APK.
7. The app validates the response before displaying or persisting it. Invalid output is rejected.
8. Suggested changes remain proposals. No workout, nutrition, hydration, goal, reminder or profile data is changed without a separate explicit user approval in the app.

## Security and privacy requirements

- Never ship model-provider credentials, backend secrets or privileged tokens in the Android package.
- Use HTTPS only. Reject clear-text HTTP endpoints and invalid TLS certificates.
- Use short-lived, scoped user authentication for the backend. Do not treat a hard-coded app secret as authentication.
- Re-check user consent for every send. Revoking coach-message permission blocks the next provider request.
- Send only the categories explicitly enabled by the user. The conversation permission is separate from summary permissions.
- Do not send photos, raw diary notes, private recovery notes, or unnecessary identifiers as coaching context.
- Bound request size, history length, response size and suggestion count. Apply backend rate limits and timeouts.
- Do not log message bodies, personal summaries, credentials or complete provider payloads.
- Provide a clear way to disable sharing and clear locally stored conversation history.
- Define backend retention, deletion, subprocessors and UK data-protection responsibilities before enabling real user traffic.

## Coaching behaviour requirements

- Treat shift work, night shifts, sleep disruption and fatigue as context when interpreting training performance.
- Do not diagnose illness or injury. Do not treat app check-ins as medical assessments.
- Low energy, high soreness, pain reports or very short sleep should block load-progression encouragement and prompt a cautious check-in, not a diagnosis.
- Distinguish one-off events from repeated patterns. Label inferred routines as emerging until the user confirms them, and respect dismissals.
- Ask only a focused question when a missing fact materially changes the recommendation.
- Never claim to have changed a programme or setting. All changes require user approval.

## Cost and provider decision

The project target remains £0 ongoing service cost. No paid model API, hosting service or subscription may be silently introduced. The provider implementation remains behind `CoachAiProvider` until a viable zero-cost option is verified or the user explicitly approves a revised cost. The app must continue to work locally when no provider is configured.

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
