# AI provider integration status

## Current implementation

- The app has a provider-independent `CoachAiProvider` interface, a local conversation service and a Gemini adapter. The conversation service's release gate currently prevents all provider requests.
- The Android Keystore AES/GCM key-store implementation is prepared, but the current Coach screen does not expose key entry. Any existing stored key and sharing preferences are cleared when Coach opens. The encrypted key is excluded from ZIP backups.
- The Gemini adapter is prepared to use the Gemini Interactions API in stateless mode (`store: false`). If later enabled after review, it must send a transcript only after an adult user explicitly presses Send and enables Coach messages sharing. It includes only the context categories individually enabled by the user.
- The primary model is `gemini-4-hydrogen`; on quota or transient provider failures the adapter chain tries `gemini-3.8-flash`. The app sends a fresh stateless request containing the locally stored visible-text transcript, rather than using server-side interaction IDs. This is model-level failover within Gemini, not failover to a separate AI company.
- The Coach screen clears any existing coach-sharing preferences and Gemini key for every profile. Under-18 mode also keeps coach notes local and displays the youth-safety notice. No provider request is enabled for any account in the current build.
- AI credentials are not exported in the local backup.

## Important limitations

- No API key is configured, no live provider call has been made, and no usage or cost has been incurred by this implementation work. The release gate is deliberately false pending review, and the app manifest has no INTERNET permission.
- No message or summary is sent to Google in the current build. If the release gate is enabled in a future reviewed release, Google would receive the message and any explicitly selected summaries. Data handling would be governed by Google's current API terms and account settings. `store: false` avoids creating server-side conversation state through the Interactions API; it is not a promise that Google retains no operational or abuse-monitoring data.
- Gemini API quotas and pricing depend on Google's current terms, model and account. The app cannot guarantee a permanent free tier or prevent charges associated with the user's own key. Users must review current pricing and quota limits before enabling the provider.
- Android does not provide a universal interface that lets one app discover arbitrary installed AI apps and use their models as interchangeable providers. A third-party app must expose a documented API or explicit integration. Future adapters can be added for supported providers, but silently invoking another installed AI app is not a safe or general fallback mechanism.
- Automatic fallback currently switches between two Gemini model endpoints only. A true multi-company provider pool requires additional provider adapters, their own credentials, user selection, and privacy/terms review.
- This is source implementation only. No build, unit tests, lint, emulator, instrumentation or live Gemini request has been run on the continuation branch.

## Official API references

- Gemini API key creation and REST Interactions API quickstart: https://aistudio.google.com/docs/get-started
- Current Gemini model catalogue: https://aistudio.google.com/docs
- Interactions API stateless mode and `store: false` retention behaviour: https://docs.cloud.google.com/gemini/platform/models/capabilities/interactions/developer-guide
