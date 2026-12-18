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
        "Free API quotas may be available. Google AI app subscriptions and API billing are separate."
    ),
    GROQ(
        "groq", "Groq API", "Fast hosted open models, including GPT-OSS.",
        "Create an API key in the Groq developer console.",
        "https://console.groq.com/keys",
        "https://api.groq.com/openai/v1/chat/completions",
        "openai/gpt-oss-120b", AiProviderProtocol.OPENAI_COMPATIBLE,
        "The selected GPT-OSS model is billed per token. Check Groq current pricing and limits before connecting; explicit paid-use approval is required in Yo! Coach."
    ),
    OPENROUTER(
        "openrouter", "OpenRouter", "One connection to a range of models, including free model routing.",
        "Create an API key in OpenRouter. The openrouter/free model selects an available free model.",
        "https://openrouter.ai/keys",
        "https://openrouter.ai/api/v1/chat/completions",
        "openrouter/free", AiProviderProtocol.OPENAI_COMPATIBLE,
        "Free models have usage limits. Paid models are not used by this configuration.",
        false
    ),
    OPENAI(
        "openai", "OpenAI API", "Direct access to GPT-6 Luna through the OpenAI developer API.",
        "Create an API key in the OpenAI developer platform. ChatGPT Plus/Pro subscriptions do not include API credits.",
        "https://platform.openai.com/api-keys",
        "https://api.openai.com/v1/chat/completions",
        "gpt-6-luna", AiProviderProtocol.OPENAI_COMPATIBLE,
        "GPT-6 Luna API usage is billed separately from ChatGPT subscriptions. Check current per-token pricing and approve paid use before connecting."
    );

    companion object {
        fun fromId(id: String): AiProviderId? = entries.firstOrNull { it.id == id }
    }
}

enum class AiProviderProtocol { OPENAI_COMPATIBLE, GEMINI }
