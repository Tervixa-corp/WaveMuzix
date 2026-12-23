package com.tervixa.wavemuzix.utils

import android.icu.text.Transliterator
import android.os.Build
import com.tervixa.wavemuzix.data.NetworkClientProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONArray
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

/**
 * On-device phonetic romanization (`SettingsManager.lyricsRomanization`) and
 * lightweight cached lyric line translation (`SettingsManager.translationLanguage`).
 */
object LyricsEnhancer {
    @Volatile
    private var anyToLatin: Any? = null

    private val translationCache = android.util.LruCache<String, String>(400)
    private val langAllowlistRegex = Regex("^[a-z]{2,3}(-[a-z0-9]{2,4})?$")

    fun containsNonLatinScript(text: String): Boolean {
        return text.any { ch ->
            val code = ch.code
            code > 0x024F && Character.isLetter(ch)
        }
    }

    fun romanize(line: String): String? {
        if (line.isBlank() || !containsNonLatinScript(line)) return null
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val translit = (anyToLatin as? Transliterator)
                    ?: Transliterator.getInstance("Any-Latin; Latin-ASCII").also { anyToLatin = it }
                val out = translit.transliterate(line).trim()
                if (out.isNotBlank() && !out.equals(line.trim(), ignoreCase = true)) out else null
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun translateLine(line: String, targetLang: String): String? = withContext(Dispatchers.IO) {
        val clean = line.trim()
        val rawLang = targetLang.trim().lowercase()
        val lang = if (langAllowlistRegex.matches(rawLang)) rawLang else "en"
        if (clean.isEmpty()) return@withContext null
        val cacheKey = "$lang|$clean"
        translationCache.get(cacheKey)?.let { return@withContext it }

        try {
            val url = okhttp3.HttpUrl.Builder()
                .scheme("https")
                .host("translate.googleapis.com")
                .addPathSegments("translate_a/single")
                .addQueryParameter("client", "gtx")
                .addQueryParameter("sl", "auto")
                .addQueryParameter("tl", lang)
                .addQueryParameter("dt", "t")
                .addQueryParameter("q", clean)
                .build()
            val req = Request.Builder().url(url).get().build()
            NetworkClientProvider.getClient(connectTimeoutSec = 5L, readTimeoutSec = 5L)
                .newCall(req)
                .execute()
                .use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val body = resp.body?.string()?.take(65536).orEmpty()
                    val root = JSONArray(body)
                    val segments = root.optJSONArray(0) ?: return@use null
                    val sb = StringBuilder()
                    for (i in 0 until segments.length()) {
                        val seg = segments.optJSONArray(i)?.optString(0).orEmpty()
                        sb.append(seg)
                    }
                    val translated = sb.toString().trim()
                    if (translated.isNotBlank() && !translated.equals(clean, ignoreCase = true)) {
                        translationCache.put(cacheKey, translated)
                        return@withContext translated
                    }
                    null
                }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }
}
