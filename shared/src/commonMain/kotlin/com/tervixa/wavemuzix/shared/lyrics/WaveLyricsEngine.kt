package com.tervixa.wavemuzix.shared.lyrics

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable

@Serializable
enum class LyricsSourceProvider(val displayName: String, val supportsWordByWord: Boolean) {
    WAVEMUZIX_LYRICS("WaveMuzix Lyrics", true),
    LRCLIB("LRCLIB", false),
    BETTER_LYRICS("BetterLyrics", true),
    KUGOU("KuGou", true),
    NETEASE("NetEase", true),
    LRC_RED("lrc.red", true),
    SPOTIFY("Spotify Lyrics", true),
    YOUTUBE_TRANSCRIPT("YouTube Transcript", false)
}

@Serializable
enum class ExtendedAiProvider(
    val displayName: String,
    val requiresApiKey: Boolean,
    val defaultModel: String,
    val models: List<String>
) {
    KILO("Kilo (Free, No Key)", false, "kilo-auto/free", listOf("kilo-auto/free")),
    GEMINI("Google Gemini", true, "gemini-2.5-flash", listOf("gemini-2.5-flash", "gemini-2.5-pro")),
    OPENAI("OpenAI", true, "gpt-4o-mini", listOf("gpt-4o-mini", "gpt-4o")),
    OPENROUTER("OpenRouter", true, "google/gemini-2.5-flash", listOf("google/gemini-2.5-flash", "anthropic/claude-3.7-sonnet", "deepseek/deepseek-chat")),
    GROQ("Groq", true, "llama-3.3-70b-versatile", listOf("llama-3.3-70b-versatile", "mixtral-8x7b-32768")),
    DEEPSEEK("DeepSeek", true, "deepseek-chat", listOf("deepseek-chat", "deepseek-reasoner")),
    MISTRAL("Mistral AI", true, "mistral-small-latest", listOf("mistral-small-latest", "mistral-large-latest")),
    XAI("xAI", true, "grok-3-mini", listOf("grok-3-mini", "grok-3")),
    TOGETHER("Together AI", true, "meta-llama/Llama-3.3-70B-Instruct-Turbo", listOf("meta-llama/Llama-3.3-70B-Instruct-Turbo")),
    FIREWORKS("Fireworks AI", true, "accounts/fireworks/models/llama-v3p3-70b-instruct", listOf("accounts/fireworks/models/llama-v3p3-70b-instruct")),
    CEREBRAS("Cerebras", true, "llama-3.3-70b", listOf("llama-3.3-70b")),
    ANTHROPIC("Anthropic", true, "claude-3-5-haiku-latest", listOf("claude-3-5-haiku-latest", "claude-3-7-sonnet-latest"))
}

@Serializable
data class LyricsEngineState(
    val providerOrder: List<LyricsSourceProvider> = LyricsSourceProvider.entries,
    val preferWordByWord: Boolean = true,
    val animatedLyricsBackground: Boolean = true,
    val bassPulseLyricsBackground: Boolean = false,
    val deletedLyricsSongIds: Set<String> = emptySet(),
    val selectedProviderOverrides: Map<String, LyricsSourceProvider> = emptyMap(),
    val activeAiProvider: ExtendedAiProvider = ExtendedAiProvider.KILO,
    val activeAiModel: String = ExtendedAiProvider.KILO.defaultModel
)

/**
 * Multi-script transliterator covering Greek, Cyrillic, Georgian, and Indic scripts
 * (Bengali, Gujarati, Tamil, Telugu, Kannada, Malayalam) in pure Kotlin.
 */
object MultiScriptRomanizer {
    private val charMap: Map<Char, String> = mapOf(
        // Greek
        'α' to "a", 'β' to "v", 'γ' to "g", 'δ' to "d", 'ε' to "e", 'ζ' to "z", 'η' to "i", 'θ' to "th",
        'ι' to "i", 'κ' to "k", 'λ' to "l", 'μ' to "m", 'ν' to "n", 'ξ' to "x", 'ο' to "o", 'π' to "p",
        'ρ' to "r", 'σ' to "s", 'ς' to "s", 'τ' to "t", 'υ' to "y", 'φ' to "f", 'χ' to "ch", 'ψ' to "ps", 'ω' to "o",
        // Cyrillic
        'а' to "a", 'б' to "b", 'в' to "v", 'г' to "g", 'д' to "d", 'е' to "e", 'ё' to "yo", 'ж' to "zh",
        'з' to "z", 'и' to "i", 'й' to "y", 'к' to "k", 'л' to "l", 'м' to "m", 'н' to "n", 'о' to "o",
        'п' to "p", 'р' to "r", 'с' to "s", 'т' to "t", 'у' to "u", 'ф' to "f", 'х' to "kh", 'ц' to "ts",
        'ч' to "ch", 'ш' to "sh", 'щ' to "shch", 'ы' to "y", 'э' to "e", 'ю' to "yu", 'я' to "ya",
        // Georgian
        'ა' to "a", 'ბ' to "b", 'გ' to "g", 'დ' to "d", 'ე' to "e", 'ვ' to "v", 'ზ' to "z", 'თ' to "t",
        'ი' to "i", 'კ' to "k", 'ლ' to "l", 'მ' to "m", 'ნ' to "n", 'ო' to "o", 'პ' to "p", 'რ' to "r",
        'ს' to "s", 'ტ' to "t", 'უ' to "u", 'ფ' to "p", 'ქ' to "k", 'ღ' to "gh", 'ყ' to "q", 'შ' to "sh",
        'ჩ' to "ch", 'ც' to "ts", 'ძ' to "dz", 'წ' to "ts", 'ჭ' to "ch", 'ხ' to "kh", 'ჯ' to "j", 'ჰ' to "h",
        // Malayalam core vowels & consonants
        'അ' to "a", 'ആ' to "aa", 'ഇ' to "i", 'ഈ' to "ee", 'ഉ' to "u", 'ഊ' to "oo", 'എ' to "e", 'ഏ' to "ae", 'ഒ' to "o", 'ഓ' to "oo",
        'ക' to "ka", 'ഗ' to "ga", 'ച' to "cha", 'ജ' to "ja", 'ട' to "ta", 'ഡ' to "da", 'ത' to "tha", 'ദ' to "dha",
        'ന' to "na", 'പ' to "pa", 'ബ' to "ba", 'മ' to "ma", 'യ' to "ya", 'ര' to "ra", 'ല' to "la", 'വ' to "va", 'സ' to "sa", 'ഹ' to "ha",
        // Tamil core
        'அ' to "a", 'ஆ' to "aa", 'இ' to "i", 'ஈ' to "ee", 'உ' to "u", 'எ' to "e", 'ஒ' to "o",
        'க' to "ka", 'ச' to "sa", 'ட' to "ta", 'த' to "tha", 'ந' to "na", 'ப' to "pa", 'ம' to "ma", 'ய' to "ya", 'ர' to "ra", 'ல' to "la", 'வ' to "va",
        // Devanagari / Hindi
        'अ' to "a", 'आ' to "aa", 'इ' to "i", 'ई' to "ee", 'उ' to "u", 'ए' to "e", 'ओ' to "o",
        'क' to "ka", 'ख' to "kha", 'ग' to "ga", 'च' to "cha", 'ज' to "ja", 'त' to "ta", 'द' to "da",
        'न' to "na", 'प' to "pa", 'ब' to "ba", 'म' to "ma", 'य' to "ya", 'र' to "ra", 'ल' to "la", 'व' to "va", 'स' to "sa", 'ह' to "ha",
        // Bengali, Gujarati, Telugu, Kannada common vowels/consonants
        'অ' to "o", 'আ' to "a", 'ক' to "ka", 'ম' to "ma", 'ন' to "na", 'র' to "ra", 'স' to "sa",
        'અ' to "a", 'ક' to "ka", 'મ' to "ma", 'ન' to "na", 'ર' to "ra", 'સ' to "sa",
        'అ' to "a", 'క' to "ka", 'మ' to "ma", 'న' to "na", 'ర' to "ra", 'స' to "sa",
        'ಅ' to "a", 'ಕ' to "ka", 'ಮ' to "ma", 'ನ' to "na", 'ರ' to "ra", 'ಸ' to "sa"
    )

    fun romanize(text: String): String {
        if (text.isBlank()) return text
        val sb = StringBuilder(text.length)
        for (ch in text) {
            val mapped = charMap[ch.lowercaseChar()]
            if (mapped != null) sb.append(mapped) else sb.append(ch)
        }
        return sb.toString()
    }
}

class WaveLyricsController {
    private val _state = MutableStateFlow(LyricsEngineState())
    val state: StateFlow<LyricsEngineState> = _state.asStateFlow()

    fun moveProviderUp(provider: LyricsSourceProvider) {
        _state.update { s ->
            val list = s.providerOrder.toMutableList()
            val idx = list.indexOf(provider)
            if (idx > 0) {
                list.removeAt(idx)
                list.add(idx - 1, provider)
            }
            s.copy(providerOrder = list)
        }
    }

    fun moveProviderDown(provider: LyricsSourceProvider) {
        _state.update { s ->
            val list = s.providerOrder.toMutableList()
            val idx = list.indexOf(provider)
            if (idx in 0 until list.lastIndex) {
                list.removeAt(idx)
                list.add(idx + 1, provider)
            }
            s.copy(providerOrder = list)
        }
    }

    fun setProviderOrder(order: List<LyricsSourceProvider>) {
        _state.update { it.copy(providerOrder = order.distinct()) }
    }

    fun setPreferWordByWord(enabled: Boolean) {
        _state.update { it.copy(preferWordByWord = enabled) }
    }

    fun deleteLyricsForSong(videoId: String) {
        _state.update { it.copy(deletedLyricsSongIds = it.deletedLyricsSongIds + videoId) }
    }

    fun pickProviderForSong(videoId: String, provider: LyricsSourceProvider) {
        _state.update {
            it.copy(
                deletedLyricsSongIds = it.deletedLyricsSongIds - videoId,
                selectedProviderOverrides = it.selectedProviderOverrides + (videoId to provider)
            )
        }
    }

    fun selectAiProvider(provider: ExtendedAiProvider, model: String = provider.defaultModel) {
        _state.update { it.copy(activeAiProvider = provider, activeAiModel = model) }
    }
}
