package com.tervixa.wavemuzix.data

/**
 * Multi-provider AI catalog for lyrics translation and smart music assistance
 * (aligned with SimpMusic v2.7.0 multi-provider AI support).
 */
data class AiProviderSpec(
    val id: String,
    val displayName: String,
    val baseUrl: String,
    val defaultModel: String,
    val models: List<String>,
)

object AiProviderCatalog {
    val providers: List<AiProviderSpec> = listOf(
        AiProviderSpec(
            id = "gemini",
            displayName = "Google Gemini",
            baseUrl = "https://generativelanguage.googleapis.com/v1beta",
            defaultModel = "gemini-2.5-flash",
            models = listOf("gemini-2.5-flash", "gemini-2.5-pro", "gemini-2.0-flash"),
        ),
        AiProviderSpec(
            id = "openrouter",
            displayName = "OpenRouter",
            baseUrl = "https://openrouter.ai/api/v1",
            defaultModel = "google/gemini-2.5-flash",
            models = listOf(
                "google/gemini-2.5-flash",
                "anthropic/claude-sonnet-4",
                "openai/gpt-4o-mini",
                "deepseek/deepseek-chat-v3",
                "meta-llama/llama-3.3-70b-instruct",
            ),
        ),
        AiProviderSpec(
            id = "groq",
            displayName = "Groq",
            baseUrl = "https://api.groq.com/openai/v1",
            defaultModel = "llama-3.3-70b-versatile",
            models = listOf("llama-3.3-70b-versatile", "llama-3.1-8b-instant", "qwen-qwq-32b"),
        ),
        AiProviderSpec(
            id = "deepseek",
            displayName = "DeepSeek",
            baseUrl = "https://api.deepseek.com/v1",
            defaultModel = "deepseek-chat",
            models = listOf("deepseek-chat", "deepseek-reasoner"),
        ),
        AiProviderSpec(
            id = "mistral",
            displayName = "Mistral AI",
            baseUrl = "https://api.mistral.ai/v1",
            defaultModel = "mistral-small-latest",
            models = listOf("mistral-small-latest", "mistral-large-latest", "ministral-8b-latest"),
        ),
        AiProviderSpec(
            id = "xai",
            displayName = "xAI",
            baseUrl = "https://api.x.ai/v1",
            defaultModel = "grok-3-mini",
            models = listOf("grok-3-mini", "grok-3"),
        ),
        AiProviderSpec(
            id = "together",
            displayName = "Together AI",
            baseUrl = "https://api.together.xyz/v1",
            defaultModel = "meta-llama/Llama-3.3-70B-Instruct-Turbo",
            models = listOf(
                "meta-llama/Llama-3.3-70B-Instruct-Turbo",
                "Qwen/Qwen2.5-72B-Instruct-Turbo",
            ),
        ),
        AiProviderSpec(
            id = "fireworks",
            displayName = "Fireworks AI",
            baseUrl = "https://api.fireworks.ai/inference/v1",
            defaultModel = "accounts/fireworks/models/llama-v3p3-70b-instruct",
            models = listOf(
                "accounts/fireworks/models/llama-v3p3-70b-instruct",
                "accounts/fireworks/models/deepseek-v3",
            ),
        ),
        AiProviderSpec(
            id = "cerebras",
            displayName = "Cerebras",
            baseUrl = "https://api.cerebras.ai/v1",
            defaultModel = "llama-3.3-70b",
            models = listOf("llama-3.3-70b", "llama3.1-8b"),
        ),
        AiProviderSpec(
            id = "anthropic",
            displayName = "Anthropic",
            baseUrl = "https://api.anthropic.com/v1",
            defaultModel = "claude-3-5-haiku-latest",
            models = listOf("claude-3-5-haiku-latest", "claude-sonnet-4-20250514"),
        ),
    )

    fun findById(id: String): AiProviderSpec =
        providers.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: providers.first()
}
