package com.tervixa.wavemuzix.data

import kotlin.math.roundToLong

/**
 * Loudness- and drop-aware AutoMix transition calculator (SimpMusic v2.6.0 #2849 / v2.7.0 #2966).
 *
 * Estimates the ideal outgoing fade-start point so the transition plays across the song's
 * outro without cutting the first half of the final chorus/drop, and calculates an incoming
 * entry offset and tempo-adaptive crossfade window.
 */
object AutoMixEngine {

    data class AutoMixPlan(
        val outgoingFadeStartMs: Long,
        val fadeDurationMs: Long,
        val incomingEntryOffsetMs: Long,
    )

    /**
     * Computes a safe AutoMix transition plan given track duration, optional loudness (dB),
     * and user-configured base crossfade duration.
     */
    fun computePlan(
        outgoingDurationMs: Long,
        outgoingLoudnessDb: Double?,
        incomingLoudnessDb: Double?,
        baseCrossfadeSeconds: Int,
        estimatedBpm: Float? = null,
    ): AutoMixPlan {
        if (outgoingDurationMs <= 30_000L) {
            return AutoMixPlan(
                outgoingFadeStartMs = (outgoingDurationMs - 3_000L).coerceAtLeast(0L),
                fadeDurationMs = 3_000L,
                incomingEntryOffsetMs = 0L,
            )
        }

        // Tempo-adaptive fade length: 8 beats (~2 bars) when BPM is known, otherwise user crossfade clamped 4–12s
        val tempoFadeMs = if (estimatedBpm != null && estimatedBpm in 60f..200f) {
            ((8.0 * 60_000.0) / estimatedBpm.toDouble()).roundToLong().coerceIn(4_000L, 12_000L)
        } else {
            (baseCrossfadeSeconds.coerceIn(4, 12) * 1000L)
        }

        // Loudness-aware outro estimation: louder/compressed tracks tend to have tighter outros,
        // while dynamic/quieter tracks benefit from a slightly earlier fade over their tail.
        val loudnessDelta = ((outgoingLoudnessDb ?: -7.0) - (incomingLoudnessDb ?: -7.0)).coerceIn(-6.0, 6.0)
        val outroTailMs = (tempoFadeMs + (loudnessDelta * 250.0).roundToLong()).coerceIn(4_000L, 14_000L)

        // Never start fading before 82% of the song so the final chorus/drop is always heard to completion
        val earliestSafeFadeStart = (outgoingDurationMs * 0.82).roundToLong()
        val idealFadeStart = (outgoingDurationMs - outroTailMs).coerceAtLeast(earliestSafeFadeStart)
        val actualFadeDuration = (outgoingDurationMs - idealFadeStart).coerceIn(3_000L, 14_000L)

        // Skip subtle leading silence on incoming track if loudness is high
        val incomingEntryMs = if ((incomingLoudnessDb ?: -10.0) > -6.0) 1_500L else 0L

        return AutoMixPlan(
            outgoingFadeStartMs = idealFadeStart,
            fadeDurationMs = actualFadeDuration,
            incomingEntryOffsetMs = incomingEntryMs,
        )
    }
}
