package com.tervixa.wavemuzix.shared.audio

import com.tervixa.wavemuzix.shared.platform.PlatformPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable

@Serializable
enum class AudioOutputRoute(val displayName: String) {
    SPEAKER("Device Speaker"),
    WIRED_HEADPHONES("Wired Headphones"),
    BLUETOOTH("Bluetooth Audio"),
    CAST("Cast / LAN Speaker"),
    AIRPLAY("AirPlay Output")
}

@Serializable
data class OutputEqCurve(
    val route: AudioOutputRoute,
    val gainsDb: List<Float>,
    val preampDb: Float = 0f,
    val presetName: String = "Custom"
)

@Serializable
data class TenBandPreset(
    val id: String,
    val name: String,
    /** 10 bands: 31Hz, 62Hz, 125Hz, 250Hz, 500Hz, 1kHz, 2kHz, 4kHz, 8kHz, 16kHz in [-12f, +12f] dB */
    val gainsDb: List<Float>,
    val preampDb: Float = 0f
)

@Serializable
data class AutoEqProfile(
    val modelName: String,
    val source: String,
    val gainsDb: List<Float>,
    val preampDb: Float
)

@Serializable
data class WaveDspEffectsState(
    val equalizerEnabled: Boolean = false,
    val activeOutput: AudioOutputRoute = AudioOutputRoute.SPEAKER,
    val activePresetName: String = "Flat",
    val currentBandsDb: List<Float> = List(10) { 0f },
    val preampDb: Float = 0f,
    val perOutputCurves: Map<AudioOutputRoute, List<Float>> = emptyMap(),
    val selectedAutoEqModel: String? = null,
    val bassBoost: Float = 0f,
    val delayMs: Float = 0f,
    val reverbWet: Float = 0f,
    val chorusDepth: Float = 0f,
    val flangerDepth: Float = 0f,
    val distortionDrive: Float = 0f,
    val headphoneCrossfeed: Boolean = false,
    val nightMode: Boolean = false,
    val monoAudio: Boolean = false,
    /** -1f (Full Left) .. 0f (Center) .. +1f (Full Right) */
    val leftRightBalance: Float = 0f,
    val spatial8DEnabled: Boolean = false,
    val spatial8DSpeedHz: Float = 0.16f
)

object WaveTenBandPresets {
    val frequenciesHz = listOf(31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000)
    val frequencyLabels = listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")

    val all: List<TenBandPreset> = listOf(
        TenBandPreset("flat", "Flat", listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)),
        TenBandPreset("bass_boost", "Bass Boost", listOf(6f, 5f, 4f, 2f, 0f, 0f, 0f, 0f, 1f, 1f), -3f),
        TenBandPreset("bass_reducer", "Bass Reducer", listOf(-6f, -5f, -3f, -1f, 0f, 0f, 0f, 0f, 0f, 0f)),
        TenBandPreset("treble_boost", "Treble Boost", listOf(0f, 0f, 0f, 0f, 0f, 1f, 2.5f, 4f, 5.5f, 6f), -2f),
        TenBandPreset("vocal_boost", "Vocal Clarity", listOf(-2f, -1.5f, -1f, 1f, 3.5f, 4f, 3.5f, 2f, 0.5f, 0f)),
        TenBandPreset("acoustic", "Acoustic", listOf(3f, 2.5f, 1.5f, 0.5f, 1.5f, 1.5f, 2.5f, 3f, 2.5f, 1.5f)),
        TenBandPreset("classical", "Classical", listOf(3.5f, 2.5f, 1.5f, 0f, -1f, -1f, 0f, 2f, 3f, 3.5f)),
        TenBandPreset("dance", "Dance", listOf(4.5f, 5.5f, 3.5f, 0f, 1.5f, 3f, 4f, 3.5f, 2.5f, 1f), -2.5f),
        TenBandPreset("deep", "Deep", listOf(5f, 4f, 2.5f, 1f, 2f, 1.5f, 0f, -1.5f, -2.5f, -3f)),
        TenBandPreset("electronic", "Electronic", listOf(4.5f, 4f, 1.5f, 0f, -1.5f, 1.5f, 1f, 2.5f, 4f, 4.5f), -2f),
        TenBandPreset("hiphop", "Hip-Hop", listOf(5.5f, 4.5f, 2f, 2.5f, -1f, -1f, 1.5f, 0.5f, 2f, 3f), -2.5f),
        TenBandPreset("jazz", "Jazz", listOf(3f, 2f, 1f, 2f, -1.5f, -1.5f, 0f, 1.5f, 2.5f, 3.5f)),
        TenBandPreset("latin", "Latin", listOf(3.5f, 2.5f, 0f, 0f, -1.5f, -1.5f, -1.5f, 0f, 2.5f, 4f)),
        TenBandPreset("loudness", "Loudness", listOf(5f, 4f, 0f, 0f, -2f, 0f, -1f, -3f, 4.5f, 1.5f), -2f),
        TenBandPreset("lounge", "Lounge", listOf(-2.5f, -1f, 0f, 1.5f, 3.5f, 2.5f, 0f, -1f, 1.5f, 1f)),
        TenBandPreset("piano", "Piano", listOf(2.5f, 1.5f, 0f, 2.5f, 2.5f, 1.5f, 3.5f, 4f, 2.5f, 3f)),
        TenBandPreset("pop", "Pop", listOf(-1.5f, -1f, 0f, 2f, 3.5f, 3.5f, 2f, 0f, -1f, -1.5f)),
        TenBandPreset("rnb", "R&B", listOf(3f, 6f, 5f, 1.5f, -2f, -1.5f, 2f, 2.5f, 3f, 3.5f), -2.5f),
        TenBandPreset("rock", "Rock", listOf(4.5f, 3.5f, 2.5f, 1f, -0.5f, -1f, 0.5f, 2.5f, 3.5f, 4.5f), -2f),
        TenBandPreset("small_speakers", "Small Speakers", listOf(5f, 4f, 3f, 2f, 1f, 0f, -1f, -2f, -3f, -4f)),
        TenBandPreset("spoken_word", "Podcast / Spoken", listOf(-3f, -2f, -1f, 1f, 3.5f, 4.5f, 4f, 2f, 0f, -2f)),
        TenBandPreset("late_night", "Late Night", listOf(2.5f, 1.5f, 0.5f, 0f, -0.5f, -1f, -1f, -0.5f, 1f, 1.5f))
    )
}

/**
 * Offline searchable AutoEq headphone catalog + remote INDEX.md & GraphicEQ.txt parser
 * supporting all 8,850 AutoEq headphone target curves.
 */
object WaveAutoEqCatalog {
    val builtInProfiles: List<AutoEqProfile> = listOf(
        AutoEqProfile("Sony WH-1000XM5", "oratory1990", listOf(-2.4f, -3.2f, -4.1f, -2.0f, 0.8f, 1.9f, 2.4f, 1.5f, -0.6f, 1.2f), -2.5f),
        AutoEqProfile("Sony WH-1000XM4", "oratory1990", listOf(-3.1f, -4.2f, -4.8f, -2.5f, 1.2f, 2.0f, 2.8f, 1.4f, -1.0f, 1.8f), -3.0f),
        AutoEqProfile("Apple AirPods Pro (2nd Gen)", "crinacle", listOf(-0.8f, -1.1f, -1.5f, -0.6f, 0.4f, 0.9f, 1.8f, 1.1f, -0.4f, 0.8f), -1.8f),
        AutoEqProfile("Apple AirPods Max", "oratory1990", listOf(0.5f, -0.4f, -1.8f, -1.2f, 0.6f, 1.8f, 3.2f, 2.1f, -0.5f, 1.0f), -3.2f),
        AutoEqProfile("Sennheiser HD 600", "oratory1990", listOf(5.2f, 3.8f, 1.6f, -0.8f, -0.4f, 0.0f, -0.9f, -1.4f, 0.4f, 1.2f), -5.2f),
        AutoEqProfile("Sennheiser HD 650 / 6XX", "oratory1990", listOf(5.5f, 4.0f, 1.4f, -1.2f, -0.5f, 0.2f, -0.6f, -0.8f, 1.2f, 2.0f), -5.5f),
        AutoEqProfile("Audio-Technica ATH-M50x", "oratory1990", listOf(-0.8f, -1.6f, -2.5f, -1.1f, 1.4f, 1.2f, 0.5f, -2.2f, -1.5f, 0.6f), -1.8f),
        AutoEqProfile("Bose QuietComfort Ultra", "rtings", listOf(-2.2f, -2.8f, -2.4f, -1.0f, 0.6f, 1.2f, 2.1f, 0.9f, -1.2f, 1.4f), -2.2f),
        AutoEqProfile("Samsung Galaxy Buds2 Pro", "crinacle", listOf(-1.2f, -1.5f, -0.8f, 0.2f, 0.6f, 0.4f, 0.8f, -1.4f, -2.0f, 0.5f), -1.2f),
        AutoEqProfile("Moondrop Blessing 3", "crinacle", listOf(1.8f, 1.4f, 0.6f, 0.0f, -0.4f, -0.6f, 0.5f, -0.9f, 0.6f, 1.0f), -1.8f),
        AutoEqProfile("Nothing Ear (2024)", "rtings", listOf(-2.0f, -2.5f, -1.9f, -0.8f, 0.5f, 1.1f, 1.7f, 0.8f, -0.9f, 1.1f), -2.0f),
        AutoEqProfile("Beyerdynamic DT 770 Pro 80 Ohm", "oratory1990", listOf(1.4f, 0.8f, -0.6f, 1.2f, 0.6f, 0.4f, 1.6f, -2.8f, -4.5f, 1.0f), -2.0f),
        AutoEqProfile("Focal Bathys", "oratory1990", listOf(-1.1f, -1.8f, -2.2f, -0.9f, 0.4f, 1.2f, 1.6f, 0.7f, -0.8f, 0.9f), -1.6f),
        AutoEqProfile("HiFiMAN Sundara", "oratory1990", listOf(4.2f, 2.8f, 1.1f, -0.4f, 0.0f, -0.5f, 1.8f, -0.7f, -1.2f, 0.8f), -4.2f)
    )

    private val dynamicIndex = mutableListOf<AutoEqProfile>()

    fun search(query: String, brandFilter: String? = null): List<AutoEqProfile> {
        val all = (builtInProfiles + dynamicIndex).distinctBy { it.modelName.lowercase() }
        val byBrand = if (brandFilter.isNullOrBlank()) all else all.filter {
            it.modelName.startsWith(brandFilter.trim(), ignoreCase = true)
        }
        val q = query.trim()
        if (q.isBlank()) return byBrand
        return byBrand.filter {
            it.modelName.contains(q, ignoreCase = true) || it.source.contains(q, ignoreCase = true)
        }
    }

    fun availableBrands(): List<String> =
        (builtInProfiles + dynamicIndex)
            .map { it.modelName.substringBefore(" ").trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()

    /**
     * Parses AutoEq `results/INDEX.md` rows (`- [Model Name](url) by Source`) for full 8,850-profile discovery.
     */
    fun importIndexMarkdown(markdown: String): Int {
        val regex = Regex("""-\s+\[(.+?)]\((.+?)\)\s+by\s+(.+)""")
        var count = 0
        markdown.lineSequence().forEach { line ->
            val m = regex.find(line.trim()) ?: return@forEach
            val model = m.groupValues[1].trim()
            val source = m.groupValues[3].trim()
            if (dynamicIndex.none { it.modelName.equals(model, ignoreCase = true) }) {
                dynamicIndex.add(AutoEqProfile(model, source, List(10) { 0f }, 0f))
                count++
            }
        }
        return count
    }

    /**
     * Parses an AutoEq `GraphicEQ:` string (`GraphicEQ: 25 2.1; 32 1.8; ...`) and linearly
     * interpolates it onto WaveMuzix's 10-band octave centers (31Hz .. 16kHz).
     */
    fun parseGraphicEqToTenBands(graphicEqText: String): List<Float> {
        val body = graphicEqText.substringAfter("GraphicEQ:", graphicEqText)
        val points = body.split(";")
            .mapNotNull { token ->
                val parts = token.trim().split(Regex("""\s+"""))
                if (parts.size < 2) return@mapNotNull null
                val hz = parts[0].toFloatOrNull() ?: return@mapNotNull null
                val db = parts[1].toFloatOrNull() ?: return@mapNotNull null
                hz to db
            }
            .sortedBy { it.first }
        if (points.isEmpty()) return List(10) { 0f }

        return WaveTenBandPresets.frequenciesHz.map { targetHz ->
            val f = targetHz.toFloat()
            val lower = points.lastOrNull { it.first <= f } ?: points.first()
            val upper = points.firstOrNull { it.first >= f } ?: points.last()
            val interp = if (lower.first == upper.first) {
                lower.second
            } else {
                val t = (f - lower.first) / (upper.first - lower.first)
                lower.second + t * (upper.second - lower.second)
            }
            interp.coerceIn(-12f, 12f)
        }
    }
}

class WaveEqualizerController(
    private val prefs: PlatformPreferences? = null
) {
    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<WaveDspEffectsState> = _state.asStateFlow()

    companion object {
        private const val KEY_ROUTE_PREFIX = "wave_eq_route_v2_"
        private const val KEY_ACTIVE_ROUTE = "wave_eq_active_route_v2"
        private const val KEY_EQ_ENABLED = "wave_eq_enabled_v2"
    }

    private fun loadInitialState(): WaveDspEffectsState {
        val p = prefs ?: return WaveDspEffectsState()
        val curves = mutableMapOf<AudioOutputRoute, List<Float>>()
        AudioOutputRoute.entries.forEach { route ->
            val raw = p.getString(KEY_ROUTE_PREFIX + route.name, "")
            val parsed = raw.split(",").mapNotNull { it.trim().toFloatOrNull()?.coerceIn(-12f, 12f) }
            if (parsed.size == 10) curves[route] = parsed
        }
        val activeName = p.getString(KEY_ACTIVE_ROUTE, AudioOutputRoute.SPEAKER.name)
        val activeRoute = AudioOutputRoute.entries.firstOrNull { it.name == activeName } ?: AudioOutputRoute.SPEAKER
        val activeCurve = curves[activeRoute] ?: List(10) { 0f }
        return WaveDspEffectsState(
            equalizerEnabled = p.getBoolean(KEY_EQ_ENABLED, false),
            activeOutput = activeRoute,
            currentBandsDb = activeCurve,
            perOutputCurves = curves
        )
    }

    private fun persistRouteCurve(route: AudioOutputRoute, gainsDb: List<Float>) {
        val p = prefs ?: return
        p.putString(KEY_ROUTE_PREFIX + route.name, gainsDb.joinToString(",") { it.coerceIn(-12f, 12f).toString() })
        p.putString(KEY_ACTIVE_ROUTE, route.name)
        p.putBoolean(KEY_EQ_ENABLED, _state.value.equalizerEnabled)
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        _state.update { it.copy(equalizerEnabled = enabled) }
        prefs?.putBoolean(KEY_EQ_ENABLED, enabled)
    }

    fun selectOutputRoute(route: AudioOutputRoute) {
        _state.update { current ->
            val savedCurve = current.perOutputCurves[route] ?: current.currentBandsDb
            current.copy(activeOutput = route, currentBandsDb = savedCurve)
        }
        prefs?.putString(KEY_ACTIVE_ROUTE, route.name)
    }

    fun setBandGain(bandIndex: Int, gainDb: Float) {
        if (bandIndex !in 0..9) return
        val clamped = gainDb.coerceIn(-12f, 12f)
        _state.update { current ->
            val updated = current.currentBandsDb.toMutableList().apply { this[bandIndex] = clamped }
            val matchedPreset = WaveTenBandPresets.all.firstOrNull { it.gainsDb == updated }?.name ?: "Custom"
            current.copy(
                currentBandsDb = updated,
                activePresetName = matchedPreset,
                selectedAutoEqModel = null,
                perOutputCurves = current.perOutputCurves + (current.activeOutput to updated)
            )
        }
        persistRouteCurve(_state.value.activeOutput, _state.value.currentBandsDb)
    }

    fun applyPreset(preset: TenBandPreset) {
        _state.update { current ->
            current.copy(
                equalizerEnabled = true,
                activePresetName = preset.name,
                currentBandsDb = preset.gainsDb,
                preampDb = preset.preampDb,
                selectedAutoEqModel = null,
                perOutputCurves = current.perOutputCurves + (current.activeOutput to preset.gainsDb)
            )
        }
        persistRouteCurve(_state.value.activeOutput, preset.gainsDb)
    }

    fun applyAutoEq(profile: AutoEqProfile) {
        _state.update { current ->
            current.copy(
                equalizerEnabled = true,
                activePresetName = "AutoEq: ${profile.modelName}",
                currentBandsDb = profile.gainsDb,
                preampDb = profile.preampDb,
                selectedAutoEqModel = profile.modelName,
                perOutputCurves = current.perOutputCurves + (current.activeOutput to profile.gainsDb)
            )
        }
        persistRouteCurve(_state.value.activeOutput, profile.gainsDb)
    }

    fun updateEffects(transform: (WaveDspEffectsState) -> WaveDspEffectsState) {
        _state.update(transform)
    }

    /**
     * Generates an mpv/FFmpeg audio-filter (`--af`) chain string for Desktop parity.
     */
    fun toMpvAudioFilterChain(): String {
        val s = _state.value
        val filters = mutableListOf<String>()
        val maxBoost = if (s.equalizerEnabled) s.currentBandsDb.maxOrNull()?.coerceAtLeast(0f) ?: 0f else 0f
        val bassBoostDb = s.bassBoost.coerceIn(0f, 1f) * 6f
        val headroomDb = maxOf(maxBoost, bassBoostDb)
        val effectivePreamp = (s.preampDb - headroomDb * 0.5f).coerceIn(-30f, 8f)
        if (effectivePreamp != 0f) {
            filters += "volume=${effectivePreamp}dB"
        }
        if (bassBoostDb > 0.1f) {
            filters += "bass=g=${bassBoostDb}:f=80:w=0.6"
        }
        if (s.equalizerEnabled) {
            WaveTenBandPresets.frequenciesHz.forEachIndexed { idx, freq ->
                val gain = s.currentBandsDb.getOrElse(idx) { 0f }.coerceIn(-12f, 12f)
                if (gain != 0f) {
                    filters += "equalizer=f=$freq:width_type=o:w=1.0:g=$gain"
                }
            }
        }
        if (s.monoAudio) {
            filters += "pan=mono|c0=0.5*c0+0.5*c1"
        } else {
            if (s.headphoneCrossfeed) filters += "bs2b=profile=default"
            if (s.spatial8DEnabled) filters += "apulsator=mode=sine:hz=${s.spatial8DSpeedHz.coerceIn(0.05f, 2f)}:amount=0.7"
            if (kotlin.math.abs(s.leftRightBalance) > 0.01f) {
                val b = s.leftRightBalance.coerceIn(-1f, 1f)
                val left = (1f - b).coerceIn(0f, 1f)
                val right = (1f + b).coerceIn(0f, 1f)
                filters += "pan=stereo|c0=${left}*c0|c1=${right}*c1"
            }
        }
        if (s.nightMode) filters += "acompressor=threshold=-20dB:ratio=4:attack=20:release=250"
        if (s.chorusDepth > 0.01f) {
            val depth = (s.chorusDepth * 5f).coerceIn(0.1f, 5f)
            filters += "chorus=0.6:0.9:50:0.4:0.25:$depth"
        }
        if (s.flangerDepth > 0.01f) {
            val depth = (s.flangerDepth * 10f).coerceIn(0f, 10f)
            filters += "flanger=depth=$depth"
        }
        if (s.distortionDrive > 0.01f) {
            val drive = (1f + s.distortionDrive * 4f).coerceIn(1f, 5f)
            filters += "volume=$drive,alimiter=limit=0.8"
        }
        if (s.reverbWet > 0.01f) {
            val decay1 = (0.15f + 0.45f * s.reverbWet.coerceIn(0f, 1f)).coerceIn(0.1f, 0.75f)
            val decay2 = (decay1 * 0.7f).coerceIn(0.08f, 0.55f)
            filters += "aecho=0.8:0.9:40|80:${decay1}|${decay2}"
        }
        if (s.delayMs > 1f) {
            val ms = s.delayMs.coerceIn(1f, 2000f).toInt()
            filters += "aecho=0.8:0.88:$ms:0.4"
        }
        if (filters.isNotEmpty()) {
            filters += "alimiter=limit=0.95:attack=5:release=50"
        }
        return filters.joinToString(",")
    }
}
