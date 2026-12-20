# Yo! Coach — AI Provider Terms and Release Eligibility Review

**Reviewed:** 20 December 2026  
**Repository branch:** `work/phase-11-master-product-audit`  
**Audience policy:** 14+ consumer fitness and wellness application  
**Status:** Engineering risk assessment only; not legal advice or a substitute for provider/legal review.

## Executive decision

The current 14+ consumer-app audience is incompatible with the published Google GenAI age restrictions. The Gemini Developer API also carries a consumer-use restriction. The previous design that allowed under-18 profiles to use on-device Gemini Nano is therefore not suitable for this app.

The release policy has been changed to fail closed:

- No AI provider is available to under-18 profiles. Their Coach messages are local notes only; provider selections, credentials and AI-sharing preferences are cleared.
- Gemini Developer API and ML Kit GenAI/Gemini Nano are not approved for consumer release.
- Groq is not approved for consumer release.
- OpenRouter is not approved for consumer release while the app uses a dynamic model route and model-specific terms have not been reviewed.
- OpenAI is the only provider retained on the candidate release allowlist, for adult profiles only. It remains disabled by default and requires owner-controlled enablement after age-assurance, privacy, semantic response-safety, safeguarding and cost review.
- Unknown future providers are blocked from release by an explicit allowlist.

This means the app currently has **no AI provider enabled in a release build by default**. A future adult-only OpenAI connection would require a user-owned API key and is billed separately from a ChatGPT subscription. No shared paid key is introduced.

## Provider assessment

### Google Gemini Developer API

Google's Gemini API Additional Terms state that the services are for professional or business use, not consumer use; API clients must not be directed to or likely accessed by people under 18; and only Paid Services may be used when making API clients available to users in the UK. The terms also prohibit clinical practice or medical advice use.

Yo! Coach is a 14+ consumer app, so paying for the API does not resolve the consumer-use or under-18 restrictions. This provider is blocked from release. Do not describe the free tier as an acceptable production option for this app.

Official terms: https://ai.google.dev/gemini-api/terms

### Google ML Kit GenAI / Gemini Nano

The separate ML Kit GenAI terms require users to be 18 or older and prohibit use as part of an application directed to, or likely to be accessed by, under-18s. They also prohibit clinical-practice or medical-advice use.

Because Yo! Coach is currently a 14+ app, Gemini Nano is not approved for release, even though inference is on-device. The app now disables this provider in release builds and does not offer it to under-18 profiles.

The current official Prompt API supported-device list does not include the Samsung Galaxy S23. Changing the app to 18+ would not make Gemini Nano available on that phone.

Terms: https://developers.google.com/ml-kit/terms  
Supported devices: https://developers.google.com/ml-kit/genai/prompt/android

### Groq

Groq's Services Agreement states that its Cloud Services and AI Model Services are not for consumer use and sets an 18+ account-user requirement. Yo! Coach is a consumer application, so Groq is blocked from release.

Terms: https://groq.com/terms-of-service/

### OpenRouter

OpenRouter requires account holders to be 18+ and makes customers responsible for the terms of the selected model/provider. The app's `openrouter/free` route is dynamic and may select different models/providers over time. It is not suitable for a release allowlist without a fixed model, a reviewed provider and model terms, and confirmed adult-only access.

OpenRouter is blocked from release pending that review.

Terms: https://openrouter.ai/terms

### OpenAI API

OpenAI is retained as the only candidate external provider for a future owner-approved adult-only release. It is not enabled by default. Under-18 profiles cannot connect to it or send prompts to it.

Before enabling it, the owner must complete:
- current OpenAI API terms and model-policy review;
- reliable age assurance for adult-only AI access;
- privacy, data minimisation, retention and user-consent review;
- semantic response-safety controls and red-team testing, not just prompt instructions or JSON/schema validation;
- billing, rate-limit and user-owned API-key handling review.

The current Coach response validator checks structure and size only. It is **not** semantic safety moderation. The system prompt includes safety instructions and a visible non-medical disclaimer, but those are not a release-grade substitute for output-safety controls.

Terms: https://openai.com/policies/services-agreement/  
Usage policies: https://openai.com/policies/usage-policies/

## Model maintenance

The OpenAI provider model was changed from `gpt-4.1-mini` to `gpt-6-luna` ahead of the published 14 January 2027 retirement date for `gpt-4.1-mini`. The request uses the Chat Completions-compatible path and `reasoning_effort: none`.

No live API request has been made because no owner API credential was supplied and release cloud AI remains disabled. A successful compile is not evidence of a successful live provider call.

Deprecations: https://developers.openai.com/api/docs/deprecations  
Model reference: https://developers.openai.com/api/docs/models/gpt-6-luna

## Implemented fail-closed controls

- `CoachAiReleasePolicy` uses an explicit release allowlist containing only `openai`; unknown providers fail closed.
- `AgeEligibility.allowedProviderIds` returns no providers for under-18 profiles.
- `Under18PrivacyGuard` clears all provider selections, credentials and AI-sharing preferences for under-18 profiles.
- AI connection setup and provider cards are hidden or unavailable for under-18 profiles.
- Gemini Nano is not shown or routed in release builds.
- The dedicated AI data-sharing screen does not expose sharing switches in under-18 mode.
- Coach messages remain local notes for under-18 profiles; no AI response is requested.
- OpenAI remains disabled by default through the release build flag.

These code changes require a complete passing CI run on the final commit and later Galaxy S23/device acceptance. The provider terms and safeguarding assessment must be rechecked before release because provider terms can change.

## Product decision still required

The existing 14+ audience has been preserved. Under that policy, under-18 users have no AI responses until a compliant, age-appropriate provider is selected and reviewed.

A possible future route is a locally hosted open-weight model with a licence that permits this use, robust youth-safety controls, and acceptable on-device performance. That is not implemented. It would require a separate model/licence/security review, device-performance testing, download-size decision and safety evaluation.

Do not re-enable Google GenAI, Groq or OpenRouter in release builds by changing a flag. Any provider-policy change requires a fresh terms review and an explicit product decision.
