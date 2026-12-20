package com.yocoach.android.domain.coach

enum class AiProviderId(
    val id: String,
    val displayName: String,
    val description: String,
    val credentialHelp: String,
    val keyCreationUrl: String,
    val endpoint: String,
    val model: String,
    val protocol: AiProviderProtocol,
    val billingNote: String,
    val requiresPaidApproval: Boolean = true
) {
    GEMINI(
        "gemini", "Google Gemini API", "Google's Gemini models through the Gemini Developer API.",
        "Create an API key in Google AI Studio. A Google AI app subscription does not automatically include API usage.",
        "https://aistudio.google.com/app/apikey",
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent",
        "gemini-3.5-flash-lite", AiProviderProtocol.GEMINI,
        "Free-tier quotas may be available. Published paid standard rates: $0.30 per 1M input tokens and $2.50 per 1M output tokens. Google AI app subscriptions and API billing are separate; confirm current rates and free-tier eligibility before use."
    ),
    GROQ(
        "groq", "Groq API", "Fast hosted open models, including GPT-OSS.",
        "Create an API key in the Groq developer console.",
        "https://console.groq.com/keys",
        "https://api.groq.com/openai/v1/chat/completions",
        "openai/gpt-oss-120b", AiProviderProtocol.OPENAI_COMPATIBLE,
        "Published developer rates: $0.33 per 1M input tokens and $0.71 per 1M output tokens. Free developer-plan quotas are limited; explicit paid-use approval is required in Yo! Coach. Check current limits and rates before use."
    ),
    OPENROUTER(
        "openrouter", "OpenRouter", "One connection to a range of models, including free model routing.",
        "Create an API key in OpenRouter. The openrouter/free model selects an available free model.",
        "https://openrouter.ai/keys",
        "https://openrouter.ai/api/v1/chat/completions",
        "openrouter/free", AiProviderProtocol.OPENAI_COMPATIBLE,
        "The openrouter/free router selects only free-variant models and charges $0 for model tokens, subject to strict free usage limits. This configuration does not opt into paid model routing.",
        false
    ),
    OPENAI(
        "openai", "OpenAI API", "Direct access to GPT-6 Luna through the OpenAI developer API.",
        "Create an API key in the OpenAI developer platform. ChatGPT Plus/Pro subscriptions do not include API credits.",
        "https://platform.openai.com/api-keys",
        "https://api.openai.com/v1/chat/completions",
        "gpt-6-luna", AiProviderProtocol.OPENAI_COMPATIBLE,
        "OpenAI API usage is billed separately from ChatGPT subscriptions. GPT-6 Luna standard rates are $0.10 per 1M input tokens and $0.50 per 1M output tokens. Yo! Coach restricts this candidate provider to adult profiles and keeps it disabled in release unless the owner enables the protected gate after age-assurance, privacy, semantic response-safety and safeguarding review. Confirm current rates and account limits before use."
    );

    companion object {
        fun fromId(id: String): AiProviderId? = entries.firstOrNull { it.id == id }
    }
}

enum class AiProviderProtocol { OPENAI_COMPATIBLE, GEMINI }
